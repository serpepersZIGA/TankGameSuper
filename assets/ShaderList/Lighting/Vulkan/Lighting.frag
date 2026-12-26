#version 450

layout(set = 0, binding = 1) uniform sampler2D u_texture;

layout(location = 0) in vec4 v_color;
layout(location = 1) in vec2 v_texCoords;
layout(location = 2) in vec3 v_lighting;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 texColor = texture(u_texture, v_texCoords) * v_color;

    if (texColor.a <= 0.0) {
        discard;
    }

    vec3 resultColor = texColor.rgb * v_lighting;

    fragColor = vec4(
        clamp(resultColor, 0.0, 1.0),
        clamp(texColor.a, 0.0, 1.0)
    );
}