#version 300 es
precision mediump float;

#define MAX_LIGHTS 100

uniform sampler2D u_texture;
uniform vec4 u_ambientColor;
uniform float u_minLightness;
uniform int u_activeLights;

struct Light {
    vec2 position;
    vec4 color;
    float intensity;
    float radius;
    float transparency;
};

uniform Light u_lights[MAX_LIGHTS];

in vec4 v_color;
in vec2 v_texCoords;
in vec2 v_worldPos;

out vec4 fragColor;

void main() {
    vec4 texColor = texture(u_texture, v_texCoords) * v_color;

    if (texColor.a <= 0.0) {
        discard;
    }

    vec3 lightSum = vec3(0.0);
    int lightCount = clamp(u_activeLights, 0, MAX_LIGHTS);

    for (int i = 0; i < MAX_LIGHTS; ++i) {
        if (i >= lightCount) {
            break;
        }

        Light light = u_lights[i];
        float radius = max(light.radius, 0.0001);
        float dist = length(v_worldPos - light.position);

        if (dist >= radius) {
            continue;
        }

        float normalizedDist = clamp(dist / radius, 0.0, 1.0);

        // Плавное затухание к краю радиуса.
        float falloff = 1.0 - smoothstep(0.0, 1.0, normalizedDist);
        falloff = pow(max(falloff, 0.0), 1.0);

        // Усиливаем свет рядом с центром источника.
        float centerBoost = mix(
            1.8,
            1.0,
            smoothstep(0.0, 0.5, normalizedDist)
        );

        float strength = max(light.intensity, 0.0)
                       * (1.0 - clamp(light.transparency, 0.0, 1.0))
                       * falloff
                       * centerBoost;

        // Цвета перекрывающихся источников складываются.
        lightSum += light.color.rgb * strength;
    }

    float minLightness = clamp(u_minLightness, 0.0, 1.0);

    vec3 ambient = max(
        u_ambientColor.rgb,
        vec3(minLightness)
    );

    // Верхний предел выше 1.0, чтобы не обрезать усиление в центре.
    vec3 lighting = clamp(
        ambient + lightSum,
        vec3(minLightness),
        vec3(1.8)
    );

    vec3 resultColor = texColor.rgb * lighting;

    fragColor = vec4(
        clamp(resultColor, 0.0, 1.0),
        clamp(texColor.a, 0.0, 1.0)
    );
}