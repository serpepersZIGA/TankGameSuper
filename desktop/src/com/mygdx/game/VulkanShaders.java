package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import java.nio.LongBuffer;
import static org.lwjgl.util.shaderc.Shaderc.*;
import static org.lwjgl.vulkan.VK10.*;

/** Share effect math with OpenGL. Compile once per activation, never in the render loop. */
final class VulkanShaders {
    private static final String[] EFFECTS = {"Sprite","Lighting","Fire","Rain","Ripple"};
    private static final String HEADER =
        "#version 450\nlayout(push_constant) uniform Frame { vec2 u_resolution; float u_time; mat4 u_projTrans; };\n";
    // Negative viewport + flipped blit preserve GL edge coverage on half-pixel sprites.
    static String vertex(int effect) {
        return HEADER +
            "layout(location=0) in vec2 pos;\nlayout(location=1) in vec4 color;\n" +
            "layout(location=2) in vec2 uv;\nlayout(location=0) out vec4 v_color;\n" +
            "layout(location=1) out vec2 coords;\nlayout(location=2) out vec2 world;\n" +
            "void main(){v_color=color; coords=uv; world=pos;\n" +
            (effect==0 ? "v_color.a *= 255.0/254.0;\n" : "") +
            (effect==3 ? "gl_Position=vec4(2.0*pos/u_resolution-1.0,0.0,1.0);}" :
                         "gl_Position=u_projTrans * vec4(pos,0.0,1.0); gl_Position.z=0.0;}");
    }

    static String fragment(int effect) {
        if (effect==0) return HEADER +
            "layout(location=0) in vec4 color; layout(location=1) in vec2 uv;\n" +
            "layout(set=0,binding=0) uniform sampler2D tex;\n" +
            "layout(location=0) out vec4 result; void main(){result=color*texture(tex,uv);}";
        String name=EFFECTS[effect];
        String s=Gdx.files.internal("ShaderList/"+name+"/"+name+".frag").readString("UTF-8");
        s=s.replaceFirst("#version 300 es", "")
           .replaceAll("(?m)^precision [^;]*;", "")
           .replaceAll("(?m)^uniform (vec2 u_resolution|float u_time);", "")
           .replace("uniform sampler2D u_texture;", "layout(set=0,binding=0) uniform sampler2D u_texture;")
           .replace("in vec4 v_color;", "layout(location=0) in vec4 v_color;")
           .replace("in vec2 v_texCoord", "layout(location=1) in vec2 v_texCoord")
           .replace("in vec2 v_worldPos;", "layout(location=2) in vec2 v_worldPos;")
           .replace("out vec4 fragColor;", "layout(location=0) out vec4 fragColor;");
        if (effect==1) {
            s=s.replace("uniform vec4 u_ambientColor;", "")
               .replace("uniform float u_minLightness;", "")
               .replace("uniform int u_activeLights;", "")
               .replace("uniform Light u_lights[MAX_LIGHTS];",
                   "layout(std140,set=0,binding=1) uniform Lights { vec4 u_ambientColor; "+
                   "float u_minLightness; int u_activeLights; Light u_lights[MAX_LIGHTS]; };");
        }
        return HEADER+s;
    }

    static long module(VkDevice device, long compiler, int effect, boolean vertex, MemoryStack stack) {
        long result=shaderc_compile_into_spv(compiler, vertex ? vertex(effect) : fragment(effect),
            vertex ? shaderc_vertex_shader : shaderc_fragment_shader, EFFECTS[effect], "main", 0);
        if (result==0) throw new VulkanDriver.Failure("shaderc failed");
        try {
            if (shaderc_result_get_compilation_status(result)!=shaderc_compilation_status_success)
                throw new VulkanDriver.Failure(shaderc_result_get_error_message(result));
            VkShaderModuleCreateInfo info=VkShaderModuleCreateInfo.calloc(stack).sType$Default()
                .pCode(shaderc_result_get_bytes(result));
            LongBuffer out=stack.mallocLong(1);
            VulkanDevice.check(vkCreateShaderModule(device,info,null,out),"shader module");
            return out.get(0);
        } finally { shaderc_result_release(result); }
    }
}
