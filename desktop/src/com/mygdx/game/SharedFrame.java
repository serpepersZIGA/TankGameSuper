package com.mygdx.game;

import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import java.util.ArrayDeque;
import java.nio.LongBuffer;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.EXTMemoryObject.*;
import static org.lwjgl.opengl.EXTMemoryObjectWin32.*;
import static org.lwjgl.opengl.EXTSemaphore.*;
import static org.lwjgl.opengl.EXTSemaphoreWin32.glImportSemaphoreWin32HandleEXT;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK11.*;
import static org.lwjgl.vulkan.KHRExternalMemoryWin32.*;
import static org.lwjgl.vulkan.KHRExternalSemaphoreWin32.*;
import static com.mygdx.game.VulkanDevice.check;

/** Windows GPU interop. KMT handles borrow the lifetime of the exporting Vulkan object. */
final class SharedFrame {
    private static final int EXTERNAL = -2; // VK_QUEUE_FAMILY_EXTERNAL
    private static final int MEMORY = VK_EXTERNAL_MEMORY_HANDLE_TYPE_OPAQUE_WIN32_KMT_BIT;
    private static final int SYNC = VK_EXTERNAL_SEMAPHORE_HANDLE_TYPE_OPAQUE_WIN32_KMT_BIT;
    private final long[] semaphore=new long[2];
    private final int[] glSemaphore=new int[2];
    private VkDevice device;
    private int memory;
    private boolean returning;

    static boolean supported() {
        return !Boolean.getBoolean("tank.staging") && GL.getCapabilities().GL_EXT_memory_object_win32
            && GL.getCapabilities().GL_EXT_semaphore_win32;
    }

    private static void validate(String op) {
        int error=glGetError();
        if (error!=GL_NO_ERROR) throw new VulkanDriver.Failure(op+" GL error "+error);
    }

    void open(VkDevice device, ArrayDeque<Runnable> release) {
        this.device=device;
        try (MemoryStack s=MemoryStack.stackPush()) {
            for (int i=0;i<2;i++) {
                LongBuffer out=s.mallocLong(1);
                VkSemaphoreCreateInfo ci=VkSemaphoreCreateInfo.calloc(s).sType$Default()
                    .pNext(VkExportSemaphoreCreateInfo.calloc(s).sType$Default().handleTypes(SYNC));
                check(vkCreateSemaphore(device,ci,null,out),"external semaphore");
                long handle=out.get(0);
                semaphore[i]=handle;
                release.push(()->vkDestroySemaphore(device,handle,null));
                org.lwjgl.PointerBuffer ptr=s.mallocPointer(1);
                check(vkGetSemaphoreWin32HandleKHR(device,VkSemaphoreGetWin32HandleInfoKHR.calloc(s).sType$Default()
                    .semaphore(handle).handleType(SYNC),ptr),"export semaphore");
                int id=glGenSemaphoresEXT();
                glSemaphore[i]=id;
                release.push(()->glDeleteSemaphoresEXT(id));
                glImportSemaphoreWin32HandleEXT(id,GL_HANDLE_TYPE_OPAQUE_WIN32_KMT_EXT,ptr.get(0));
                validate("import semaphore");
            }
        }
    }

    void configure(VkImageCreateInfo image,MemoryStack s) {
        image.pNext(VkExternalMemoryImageCreateInfo.calloc(s).sType$Default().handleTypes(MEMORY));
    }

    void configure(VkMemoryAllocateInfo alloc,long image,MemoryStack s) {
        alloc.pNext(VkExportMemoryAllocateInfo.calloc(s).sType$Default().handleTypes(MEMORY))
             .pNext(VkMemoryDedicatedAllocateInfo.calloc(s).sType$Default().image(image));
    }

    void link(long allocation,long size,ArrayDeque<Runnable> release,MemoryStack s) {
        org.lwjgl.PointerBuffer ptr=s.mallocPointer(1);
        check(vkGetMemoryWin32HandleKHR(device,VkMemoryGetWin32HandleInfoKHR.calloc(s).sType$Default()
            .memory(allocation).handleType(MEMORY),ptr),"export memory");
        memory=glCreateMemoryObjectsEXT();
        release.push(()->glDeleteMemoryObjectsEXT(memory));
        glMemoryObjectParameteriEXT(memory,GL_DEDICATED_MEMORY_OBJECT_EXT,GL_TRUE);
        glImportMemoryWin32HandleEXT(memory,size,GL_HANDLE_TYPE_OPAQUE_WIN32_KMT_EXT,ptr.get(0));
        validate("import image");
    }

    void attach(int w,int h) {
        glTexStorageMem2DEXT(GL_TEXTURE_2D,1,GL_RGBA8,w,h,memory,0);
        validate("attach image");
        System.out.println("Vulkan presentation: shared Win32 image");
    }

    void transfer(VkImageMemoryBarrier barrier,int family) {
        if (barrier.newLayout()==VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL)
            barrier.srcQueueFamilyIndex(family).dstQueueFamilyIndex(EXTERNAL).dstAccessMask(0);
        else if (returning)
            barrier.srcQueueFamilyIndex(EXTERNAL).dstQueueFamilyIndex(family);
    }

    void sync(VkSubmitInfo submit,MemoryStack s) {
        submit.pSignalSemaphores(s.longs(semaphore[0]));
        if (returning) submit.waitSemaphoreCount(1).pWaitSemaphores(s.longs(semaphore[1]))
            .pWaitDstStageMask(s.ints(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT));
    }

    void await(int texture) {
        try (MemoryStack s=MemoryStack.stackPush()) {
            glWaitSemaphoreEXT(glSemaphore[0],s.mallocInt(0),s.ints(texture),s.ints(GL_LAYOUT_TRANSFER_SRC_EXT));
            validate("wait for Vulkan");
        }
    }

    void signal(int texture) {
        try (MemoryStack s=MemoryStack.stackPush()) {
            glSignalSemaphoreEXT(glSemaphore[1],s.mallocInt(0),s.ints(texture),s.ints(GL_LAYOUT_TRANSFER_SRC_EXT));
            glFlush();
            validate("signal Vulkan");
            returning=true;
        }
    }
}
