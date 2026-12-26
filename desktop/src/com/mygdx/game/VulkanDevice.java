package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import java.nio.*;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.MemoryUtil.*;
import static org.lwjgl.util.shaderc.Shaderc.*;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK13.*;

/**
 * Single in-flight Vulkan 1.3 frame. The GL window remains owned by libGDX.
 * Textures are imported once on demand. Use a shared GPU image when available, otherwise a readback buffer.
 * All resources belong to the render thread and are released in reverse creation order.
 */
final class VulkanDevice implements AutoCloseable {
    private static final int RGBA=VK_FORMAT_R8G8B8A8_UNORM, MAX_QUADS=65536, MAX_IMAGES=1024;
    private static final int LIGHT_BYTES=32+100*48;
    final ByteBuffer pendingLights=ByteBuffer.allocateDirect(LIGHT_BYTES).order(ByteOrder.nativeOrder());
    private final ArrayDeque<Runnable> release=new ArrayDeque<>();
    private final IdentityHashMap<Texture,Long> images=new IdentityHashMap<>();
    private final long[] pipelines=new long[5], sets=new long[MAX_QUADS];
    private final int[] effects=new int[MAX_QUADS], first=new int[MAX_QUADS];
    private final float[] times=new float[MAX_QUADS];
    private int groups, quads, width, height;
    private VkDevice device;
    private VkPhysicalDevice physical;
    private VkQueue queue;
    private VkCommandBuffer cmd;
    private long fence, setLayout, layout, pool;
    private final long[] samplers=new long[2];
    private Image target;
    private Buffer vertices, indices, lights, pixels;
    private FloatBuffer stream;
    private int presentTexture, readFbo, graphicsFamily;
    private SharedFrame shared;

    private static final class Buffer {
        long handle, memory;
        ByteBuffer data;
    }
    private static final class Image { long handle, view; }

    static void check(int result,String op) {
        if (result!=VK_SUCCESS) throw new VulkanDriver.Failure(op+" failed: VkResult "+result);
    }

    void init(int width,int height) {
        this.width=width;
        this.height=height;
        int bytes=Math.multiplyExact(Math.multiplyExact(width,height),4);
        openDevice();
        descriptors();
        vertices=buffer(MAX_QUADS*80,VK_BUFFER_USAGE_VERTEX_BUFFER_BIT);
        stream=vertices.data.asFloatBuffer();
        indices=buffer(MAX_QUADS*24,VK_BUFFER_USAGE_INDEX_BUFFER_BIT);
        IntBuffer ib=indices.data.asIntBuffer();
        for (int i=0;i<MAX_QUADS*4;i+=4)
            ib.put(i).put(i+1).put(i+2).put(i+2).put(i+3).put(i);
        lights=buffer(LIGHT_BYTES,VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT);
        if (shared==null) {
            System.out.println("Vulkan presentation: host staging");
            pixels=buffer(bytes,VK_BUFFER_USAGE_TRANSFER_DST_BIT);
        }
        target=image(width,height,VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT|VK_IMAGE_USAGE_TRANSFER_SRC_BIT);
        long compiler=shaderc_compiler_initialize();
        if (compiler==0) throw new VulkanDriver.Failure("shaderc unavailable");
        try {
            for (int i=0;i<pipelines.length;i++) {
                long handle=pipeline(compiler,i);
                pipelines[i]=handle;
                release.push(()->vkDestroyPipeline(device,handle,null));
            }
        } finally { shaderc_compiler_release(compiler); }
        presentTexture=glGenTextures();
        release.push(()->glDeleteTextures(presentTexture));
        glBindTexture(GL_TEXTURE_2D,presentTexture);
        if (shared==null) glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,width,height,0,GL_RGBA,GL_UNSIGNED_BYTE,0L);
        else shared.attach(width,height);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
        readFbo=glGenFramebuffers();
        release.push(()->glDeleteFramebuffers(readFbo));
        glBindFramebuffer(GL_READ_FRAMEBUFFER,readFbo);
        glFramebufferTexture2D(GL_READ_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,presentTexture,0);
        int status=glCheckFramebufferStatus(GL_READ_FRAMEBUFFER);
        glBindFramebuffer(GL_READ_FRAMEBUFFER,0);
        if (status!=GL_FRAMEBUFFER_COMPLETE) throw new VulkanDriver.Failure("Presentation framebuffer "+status);
    }

    private void openDevice() {
        try (MemoryStack s=stackPush()) {
            VkApplicationInfo app=VkApplicationInfo.calloc(s).sType$Default()
                .pApplicationName(s.UTF8("TankSimulator")).apiVersion(VK_API_VERSION_1_3);
            VkInstanceCreateInfo ci=VkInstanceCreateInfo.calloc(s).sType$Default().pApplicationInfo(app);
            org.lwjgl.PointerBuffer ptr=s.mallocPointer(1);
            check(vkCreateInstance(ci,null,ptr),"instance");
            VkInstance instance=new VkInstance(ptr.get(0),ci);
            release.push(()->vkDestroyInstance(instance,null));
            IntBuffer count=s.ints(0);
            check(vkEnumeratePhysicalDevices(instance,count,null),"GPU count");
            org.lwjgl.PointerBuffer list=s.mallocPointer(count.get(0));
            check(vkEnumeratePhysicalDevices(instance,count,list),"GPU list");
            int family=-1;
            VkPhysicalDeviceProperties props=VkPhysicalDeviceProperties.calloc(s);
            VkPhysicalDeviceDynamicRenderingFeatures dyn=VkPhysicalDeviceDynamicRenderingFeatures.calloc(s)
                .sType$Default();
            VkPhysicalDeviceFeatures2 features=VkPhysicalDeviceFeatures2.calloc(s).sType$Default().pNext(dyn);
            for (int i=0;i<list.capacity();i++) {
                VkPhysicalDevice candidate=new VkPhysicalDevice(list.get(i),instance);
                vkGetPhysicalDeviceProperties(candidate,props);
                if (props.apiVersion()<VK_API_VERSION_1_3) continue;
                org.lwjgl.vulkan.VK11.vkGetPhysicalDeviceFeatures2(candidate,features);
                if (!dyn.dynamicRendering()) continue;
                vkGetPhysicalDeviceQueueFamilyProperties(candidate,count,null);
                VkQueueFamilyProperties.Buffer queues=VkQueueFamilyProperties.calloc(count.get(0),s);
                vkGetPhysicalDeviceQueueFamilyProperties(candidate,count,queues);
                for (int j=0;j<queues.capacity();j++) {
                    if ((queues.get(j).queueFlags()&VK_QUEUE_GRAPHICS_BIT)!=0) {
                        physical=candidate; family=j; break;
                    }
                }
                if (physical!=null && props.deviceType()==VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU) break;
            }
            if (family<0) throw new VulkanDriver.Failure("Vulkan 1.3 with dynamic rendering required");
            vkGetPhysicalDeviceProperties(physical,props);
            System.out.println("Vulkan GPU: "+props.deviceNameString());
            VkDeviceQueueCreateInfo.Buffer q=VkDeviceQueueCreateInfo.calloc(1,s);
            q.get(0).sType$Default().queueFamilyIndex(family).pQueuePriorities(s.floats(1f));
            VkDeviceCreateInfo dc=VkDeviceCreateInfo.calloc(s).sType$Default()
                .pQueueCreateInfos(q).pNext(dyn.dynamicRendering(true));
            graphicsFamily=family;
            if (SharedFrame.supported()) {
                shared=new SharedFrame();
                dc.ppEnabledExtensionNames(s.pointers(s.UTF8("VK_KHR_external_memory_win32"),
                    s.UTF8("VK_KHR_external_semaphore_win32")));
            }
            check(vkCreateDevice(physical,dc,null,ptr),"device");
            device=new VkDevice(ptr.get(0),physical,dc);
            release.push(()->vkDestroyDevice(device,null));
            if (shared!=null) shared.open(device,release);
            vkGetDeviceQueue(device,family,0,ptr);
            queue=new VkQueue(ptr.get(0),device);
            LongBuffer out=s.mallocLong(1);
            check(vkCreateCommandPool(device,VkCommandPoolCreateInfo.calloc(s).sType$Default()
                .flags(VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT).queueFamilyIndex(family),null,out),"commands");
            long cp=out.get(0);
            release.push(()->vkDestroyCommandPool(device,cp,null));
            check(vkAllocateCommandBuffers(device,VkCommandBufferAllocateInfo.calloc(s).sType$Default()
                .commandPool(cp).level(VK_COMMAND_BUFFER_LEVEL_PRIMARY).commandBufferCount(1),ptr),"command buffer");
            cmd=new VkCommandBuffer(ptr.get(0),device);
            check(vkCreateFence(device,VkFenceCreateInfo.calloc(s).sType$Default(),null,out),"fence");
            fence=out.get(0);
            release.push(()->vkDestroyFence(device,fence,null));
        }
    }

    private long allocate(VkMemoryRequirements req,int flags,MemoryStack s,long exportedImage) {
        VkPhysicalDeviceMemoryProperties props=VkPhysicalDeviceMemoryProperties.malloc(s);
        vkGetPhysicalDeviceMemoryProperties(physical,props);
        for (int i=0;i<props.memoryTypeCount();i++) {
            if ((req.memoryTypeBits()&(1<<i))==0 || (props.memoryTypes(i).propertyFlags()&flags)!=flags) continue;
            LongBuffer out=s.mallocLong(1);
            VkMemoryAllocateInfo alloc=VkMemoryAllocateInfo.calloc(s).sType$Default()
                .allocationSize(req.size()).memoryTypeIndex(i);
            if (exportedImage!=0) shared.configure(alloc,exportedImage,s);
            check(vkAllocateMemory(device,alloc,null,out),"memory");
            long memory=out.get(0);
            release.push(()->vkFreeMemory(device,memory,null));
            return memory;
        }
        if ((flags&VK_MEMORY_PROPERTY_HOST_CACHED_BIT)!=0)
            return allocate(req,flags&~VK_MEMORY_PROPERTY_HOST_CACHED_BIT,s,exportedImage);
        throw new VulkanDriver.Failure("No memory type "+flags);
    }

    private Buffer buffer(int size,int usage) {
        try (MemoryStack s=stackPush()) {
            LongBuffer out=s.mallocLong(1);
            check(vkCreateBuffer(device,VkBufferCreateInfo.calloc(s).sType$Default().size(size)
                .usage(usage).sharingMode(VK_SHARING_MODE_EXCLUSIVE),null,out),"buffer");
            Buffer b=new Buffer();
            b.handle=out.get(0);
            VkMemoryRequirements req=VkMemoryRequirements.malloc(s);
            vkGetBufferMemoryRequirements(device,b.handle,req);
            int flags=VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT;
            // Present reads every byte on the CPU. Avoid write-combined memory for readback.
            if (usage==VK_BUFFER_USAGE_TRANSFER_DST_BIT) flags|=VK_MEMORY_PROPERTY_HOST_CACHED_BIT;
            try { b.memory=allocate(req,flags,s,0); }
            finally { release.push(()->vkDestroyBuffer(device,b.handle,null)); }
            check(vkBindBufferMemory(device,b.handle,b.memory,0),"bind buffer");
            org.lwjgl.PointerBuffer ptr=s.mallocPointer(1);
            check(vkMapMemory(device,b.memory,0,size,0,ptr),"map");
            release.push(()->vkUnmapMemory(device,b.memory));
            b.data=memByteBuffer(ptr.get(0),size);
            return b;
        }
    }

    private Image image(int w,int h,int usage) {
        try (MemoryStack s=stackPush()) {
            VkImageCreateInfo ci=VkImageCreateInfo.calloc(s).sType$Default()
                .imageType(VK_IMAGE_TYPE_2D).format(RGBA).mipLevels(1).arrayLayers(1)
                .samples(VK_SAMPLE_COUNT_1_BIT).tiling(VK_IMAGE_TILING_OPTIMAL).usage(usage);
            boolean export=shared!=null && (usage&VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)!=0;
            if (export) shared.configure(ci,s);
            ci.extent().set(w,h,1);
            LongBuffer out=s.mallocLong(1);
            check(vkCreateImage(device,ci,null,out),"image");
            Image im=new Image();
            im.handle=out.get(0);
            VkMemoryRequirements req=VkMemoryRequirements.malloc(s);
            vkGetImageMemoryRequirements(device,im.handle,req);
            long memory;
            try { memory=allocate(req,VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT,s,export ? im.handle : 0); }
            finally { release.push(()->vkDestroyImage(device,im.handle,null)); }
            check(vkBindImageMemory(device,im.handle,memory,0),"bind image");
            if (export) shared.link(memory,req.size(),release,s);
            VkImageViewCreateInfo view=VkImageViewCreateInfo.calloc(s).sType$Default()
                .image(im.handle).viewType(VK_IMAGE_VIEW_TYPE_2D).format(RGBA);
            view.subresourceRange().set(VK_IMAGE_ASPECT_COLOR_BIT,0,1,0,1);
            check(vkCreateImageView(device,view,null,out),"view");
            im.view=out.get(0);
            release.push(()->vkDestroyImageView(device,im.view,null));
            return im;
        }
    }

    private void descriptors() {
        try (MemoryStack s=stackPush()) {
            LongBuffer out=s.mallocLong(1);
            VkDescriptorSetLayoutBinding.Buffer bindings=VkDescriptorSetLayoutBinding.calloc(2,s);
            VkDescriptorPoolSize.Buffer sizes=VkDescriptorPoolSize.calloc(2,s);
            for (int i=0;i<2;i++) {
                int type=i==0 ? VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER : VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
                bindings.get(i).binding(i).descriptorCount(1).descriptorType(type).stageFlags(VK_SHADER_STAGE_FRAGMENT_BIT);
                sizes.get(i).type(type).descriptorCount(MAX_IMAGES);
                int filter=i==0 ? VK_FILTER_NEAREST : VK_FILTER_LINEAR;
                check(vkCreateSampler(device,VkSamplerCreateInfo.calloc(s).sType$Default()
                    .minFilter(filter).magFilter(filter).addressModeU(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE)
                    .addressModeV(VK_SAMPLER_ADDRESS_MODE_CLAMP_TO_EDGE),null,out),"sampler");
                long sampler=out.get(0);
                samplers[i]=sampler;
                release.push(()->vkDestroySampler(device,sampler,null));
            }
            check(vkCreateDescriptorSetLayout(device,VkDescriptorSetLayoutCreateInfo.calloc(s).sType$Default()
                .pBindings(bindings),null,out),"descriptor layout");
            setLayout=out.get(0);
            release.push(()->vkDestroyDescriptorSetLayout(device,setLayout,null));
            VkPushConstantRange.Buffer range=VkPushConstantRange.calloc(1,s);
            range.get(0).stageFlags(VK_SHADER_STAGE_VERTEX_BIT|VK_SHADER_STAGE_FRAGMENT_BIT).size(80);
            check(vkCreatePipelineLayout(device,VkPipelineLayoutCreateInfo.calloc(s).sType$Default()
                .pSetLayouts(s.longs(setLayout)).pPushConstantRanges(range),null,out),"pipeline layout");
            layout=out.get(0);
            release.push(()->vkDestroyPipelineLayout(device,layout,null));
            check(vkCreateDescriptorPool(device,VkDescriptorPoolCreateInfo.calloc(s).sType$Default()
                .maxSets(MAX_IMAGES).pPoolSizes(sizes),null,out),"descriptor pool");
            pool=out.get(0);
            release.push(()->vkDestroyDescriptorPool(device,pool,null));
        }
    }

    private long pipeline(long compiler,int effect) {
        try (MemoryStack s=stackPush()) {
            long vert=VulkanShaders.module(device,compiler,effect,true,s), frag=0;
            try {
                frag=VulkanShaders.module(device,compiler,effect,false,s);
                VkPipelineShaderStageCreateInfo.Buffer stages=VkPipelineShaderStageCreateInfo.calloc(2,s);
                stages.get(0).sType$Default().stage(VK_SHADER_STAGE_VERTEX_BIT).module(vert).pName(s.UTF8("main"));
                stages.get(1).sType$Default().stage(VK_SHADER_STAGE_FRAGMENT_BIT).module(frag).pName(s.UTF8("main"));
                VkVertexInputBindingDescription.Buffer binding=VkVertexInputBindingDescription.calloc(1,s);
                binding.get(0).stride(20);
                VkVertexInputAttributeDescription.Buffer attrs=VkVertexInputAttributeDescription.calloc(3,s);
                attrs.get(0).location(0).format(VK_FORMAT_R32G32_SFLOAT);
                attrs.get(1).location(1).format(RGBA).offset(8);
                attrs.get(2).location(2).format(VK_FORMAT_R32G32_SFLOAT).offset(12);
                VkViewport.Buffer vp=VkViewport.calloc(1,s);
                vp.get(0).y(height).width(width).height(-height).maxDepth(1);
                VkRect2D.Buffer rect=VkRect2D.calloc(1,s);
                rect.get(0).extent().set(width,height);
                VkPipelineColorBlendAttachmentState.Buffer blend=VkPipelineColorBlendAttachmentState.calloc(1,s);
                blend.get(0).blendEnable(true).colorWriteMask(15)
                    .srcColorBlendFactor(VK_BLEND_FACTOR_SRC_ALPHA).dstColorBlendFactor(VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA)
                    .srcAlphaBlendFactor(VK_BLEND_FACTOR_SRC_ALPHA).dstAlphaBlendFactor(VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA);
                VkPipelineRenderingCreateInfo rendering=VkPipelineRenderingCreateInfo.calloc(s)
                    .sType$Default().pColorAttachmentFormats(s.ints(RGBA));
                VkGraphicsPipelineCreateInfo.Buffer p=VkGraphicsPipelineCreateInfo.calloc(1,s);
                p.get(0).sType$Default().pNext(rendering).layout(layout).pStages(stages)
                    .pVertexInputState(VkPipelineVertexInputStateCreateInfo.calloc(s).sType$Default()
                        .pVertexBindingDescriptions(binding).pVertexAttributeDescriptions(attrs))
                    .pInputAssemblyState(VkPipelineInputAssemblyStateCreateInfo.calloc(s).sType$Default()
                        .topology(VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST))
                    .pViewportState(VkPipelineViewportStateCreateInfo.calloc(s).sType$Default().pViewports(vp).pScissors(rect))
                    .pRasterizationState(VkPipelineRasterizationStateCreateInfo.calloc(s).sType$Default().lineWidth(1))
                    .pMultisampleState(VkPipelineMultisampleStateCreateInfo.calloc(s).sType$Default()
                        .rasterizationSamples(VK_SAMPLE_COUNT_1_BIT))
                    .pColorBlendState(VkPipelineColorBlendStateCreateInfo.calloc(s).sType$Default().pAttachments(blend));
                LongBuffer out=s.mallocLong(1);
                check(vkCreateGraphicsPipelines(device,0,p,null,out),"graphics pipeline "+effect);
                return out.get(0);
            } finally {
                vkDestroyShaderModule(device,vert,null);
                if (frag!=0) vkDestroyShaderModule(device,frag,null);
            }
        }
    }

    private void begin(MemoryStack s) {
        check(vkResetCommandBuffer(cmd,0),"reset");
        check(vkBeginCommandBuffer(cmd,VkCommandBufferBeginInfo.calloc(s).sType$Default()
            .flags(VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT)),"begin");
    }

    private void execute(MemoryStack s, boolean present) {
        check(vkEndCommandBuffer(cmd),"end");
        VkSubmitInfo info=VkSubmitInfo.calloc(s).sType$Default().pCommandBuffers(s.pointers(cmd));
        if (present && shared!=null) shared.sync(info,s);
        check(vkQueueSubmit(queue,info,fence),"submit");
        check(vkWaitForFences(device,fence,true,5_000_000_000L),"fence wait");
        check(vkResetFences(device,fence),"fence reset");
    }

    private void transition(MemoryStack s,Image image,int oldLayout,int next,int from,int to,int read,int write) {
        VkImageMemoryBarrier.Buffer b=VkImageMemoryBarrier.calloc(1,s);
        b.get(0).sType$Default().image(image.handle).oldLayout(oldLayout).newLayout(next)
            .srcAccessMask(read).dstAccessMask(write)
            .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED).dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
            .subresourceRange().set(VK_IMAGE_ASPECT_COLOR_BIT,0,1,0,1);
        if (shared!=null && image==target) shared.transfer(b.get(0),graphicsFamily);
        vkCmdPipelineBarrier(cmd,from,to,0,null,null,b);
    }

    private VkBufferImageCopy.Buffer region(MemoryStack s,int w,int h) {
        VkBufferImageCopy.Buffer copy=VkBufferImageCopy.calloc(1,s);
        copy.get(0).imageSubresource().set(VK_IMAGE_ASPECT_COLOR_BIT,0,0,1);
        copy.get(0).imageExtent().set(w,h,1);
        return copy;
    }

    private long importTexture(Texture texture) {
        int w=texture.getWidth(),h=texture.getHeight();
        Image im=image(w,h,VK_IMAGE_USAGE_TRANSFER_DST_BIT|VK_IMAGE_USAGE_SAMPLED_BIT);
        try (MemoryStack s=stackPush()) {
            // Immutable project sprites and font pages. Drop staging memory after upload.
            int checkpoint=release.size();
            try {
                Buffer staging=buffer(Math.multiplyExact(Math.multiplyExact(w,h),4),VK_BUFFER_USAGE_TRANSFER_SRC_BIT);
                int previous=glGetInteger(GL_TEXTURE_BINDING_2D);
                glBindTexture(GL_TEXTURE_2D,texture.getTextureObjectHandle());
                glGetTexImage(GL_TEXTURE_2D,0,GL_RGBA,GL_UNSIGNED_BYTE,staging.data);
                glBindTexture(GL_TEXTURE_2D,previous);
                begin(s);
                transition(s,im,VK_IMAGE_LAYOUT_UNDEFINED,VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
                    VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,VK_PIPELINE_STAGE_TRANSFER_BIT,0,VK_ACCESS_TRANSFER_WRITE_BIT);
                vkCmdCopyBufferToImage(cmd,staging.handle,im.handle,VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,region(s,w,h));
                transition(s,im,VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                    VK_PIPELINE_STAGE_TRANSFER_BIT,VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT,
                    VK_ACCESS_TRANSFER_WRITE_BIT,VK_ACCESS_SHADER_READ_BIT);
                execute(s,false);
            } catch (RuntimeException e) {
                vkDeviceWaitIdle(device);
                throw e;
            } finally { while (release.size()>checkpoint) release.pop().run(); }

            LongBuffer out=s.mallocLong(1);
            check(vkAllocateDescriptorSets(device,VkDescriptorSetAllocateInfo.calloc(s).sType$Default()
                .descriptorPool(pool).pSetLayouts(s.longs(setLayout)),out),"texture descriptor");
            long set=out.get(0);
            VkDescriptorImageInfo.Buffer tex=VkDescriptorImageInfo.calloc(1,s);
            tex.get(0).imageView(im.view).imageLayout(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL)
                .sampler(samplers[texture.getMagFilter()==Texture.TextureFilter.Linear ? 1 : 0]);
            VkDescriptorBufferInfo.Buffer light=VkDescriptorBufferInfo.calloc(1,s);
            light.get(0).buffer(lights.handle).range(LIGHT_BYTES);
            VkWriteDescriptorSet.Buffer writes=VkWriteDescriptorSet.calloc(2,s);
            writes.get(0).sType$Default().dstSet(set).dstBinding(0).descriptorCount(1)
                .descriptorType(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).pImageInfo(tex);
            writes.get(1).sType$Default().dstSet(set).dstBinding(1).descriptorCount(1)
                .descriptorType(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER).pBufferInfo(light);
            vkUpdateDescriptorSets(device,writes,null);
            images.put(texture,set);
            return set;
        }
    }

    boolean append(Texture texture,float[] data,int offset,int count,int effect,float time) {
        if (count==0) return false;
        if (count%20!=0 || count>stream.remaining()) throw new VulkanDriver.Failure("Invalid sprite count or frame too large");
        Long cached=images.get(texture);
        long set=cached==null ? importTexture(texture) : cached;
        if (quads==0) {
            // LightSystem.begin can run after drawing, preparing the following frame.
            lights.data.clear();
            lights.data.put(pendingLights);
            pendingLights.clear();
        }
        boolean split=groups==0 || sets[groups-1]!=set || effects[groups-1]!=effect || times[groups-1]!=time;
        if (split) {
            first[groups]=quads;
            effects[groups]=effect;
            sets[groups]=set;
            times[groups]=time;
            groups++;
        }
        stream.put(data,offset,count);
        quads+=count/20;
        return split;
    }

    void submit() {
        if (quads==0) return;
        try (MemoryStack s=stackPush()) {
            begin(s);
            transition(s,target,VK_IMAGE_LAYOUT_UNDEFINED,VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL,
                VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT,
                0,VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT);
            VkRenderingAttachmentInfo.Buffer color=VkRenderingAttachmentInfo.calloc(1,s);
            color.get(0).sType$Default().imageView(target.view).imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR).storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            VkRenderingInfo rendering=VkRenderingInfo.calloc(s).sType$Default().layerCount(1).pColorAttachments(color);
            rendering.renderArea().extent().set(width,height);
            vkCmdBeginRendering(cmd,rendering);
            vkCmdBindVertexBuffers(cmd,0,s.longs(vertices.handle),s.longs(0));
            vkCmdBindIndexBuffer(cmd,indices.handle,0,VK_INDEX_TYPE_UINT32);
            LongBuffer set=s.mallocLong(1);
            FloatBuffer params=s.mallocFloat(20);
            params.put(width).put(height).put(0).put(0);
            params.put(com.mygdx.game.main.Main.Batch.getProjectionMatrix().val).flip();
            for (int i=0;i<groups;i++) {
                if (i==0 || effects[i]!=effects[i-1])
                    vkCmdBindPipeline(cmd,VK_PIPELINE_BIND_POINT_GRAPHICS,pipelines[effects[i]]);
                if (i==0 || times[i]!=times[i-1])
                    vkCmdPushConstants(cmd,layout,VK_SHADER_STAGE_VERTEX_BIT|VK_SHADER_STAGE_FRAGMENT_BIT,0,
                        params.put(2,times[i]));
                vkCmdBindDescriptorSets(cmd,VK_PIPELINE_BIND_POINT_GRAPHICS,layout,0,set.put(0,sets[i]),null);
                int end=i+1<groups ? first[i+1] : quads;
                vkCmdDrawIndexed(cmd,6*(end-first[i]),1,6*first[i],0,0);
            }
            vkCmdEndRendering(cmd);
            transition(s,target,VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL,VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT,VK_PIPELINE_STAGE_TRANSFER_BIT,
                VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT,VK_ACCESS_TRANSFER_READ_BIT);
            if (shared==null) {
                vkCmdCopyImageToBuffer(cmd,target.handle,VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,pixels.handle,region(s,width,height));
                VkMemoryBarrier.Buffer barrier=VkMemoryBarrier.calloc(1,s);
                barrier.get(0).sType$Default().srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT).dstAccessMask(VK_ACCESS_HOST_READ_BIT);
                vkCmdPipelineBarrier(cmd,VK_PIPELINE_STAGE_TRANSFER_BIT,VK_PIPELINE_STAGE_HOST_BIT,0,barrier,null,null);
            }
            execute(s,true);
        }
        if (shared!=null) shared.await(presentTexture);
        else {
            glBindTexture(GL_TEXTURE_2D,presentTexture);
            glTexSubImage2D(GL_TEXTURE_2D,0,0,0,width,height,GL_RGBA,GL_UNSIGNED_BYTE,pixels.data);
        }
        glBindFramebuffer(GL_READ_FRAMEBUFFER,readFbo);
        glBlitFramebuffer(0,height,width,0,0,0,Gdx.graphics.getBackBufferWidth(),Gdx.graphics.getBackBufferHeight(),
            GL_COLOR_BUFFER_BIT,GL_NEAREST);
        glBindFramebuffer(GL_READ_FRAMEBUFFER,0);
        if (shared!=null) shared.signal(presentTexture);
        stream.clear();
        quads=groups=0;
    }

    @Override public void close() {
        if (shared!=null) glFinish();
        if (device!=null) vkDeviceWaitIdle(device);
        while (!release.isEmpty()) release.pop().run();
        device=null;
        images.clear();
    }
}