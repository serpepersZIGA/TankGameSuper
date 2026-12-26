#version 300 es
precision mediump float;

uniform sampler2D u_texture;

in vec4 v_color;
in vec2 v_texCoords;
in vec3 v_lighting;

out vec4 fragColor;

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