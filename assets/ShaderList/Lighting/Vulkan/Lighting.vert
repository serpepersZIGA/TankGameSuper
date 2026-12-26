#version 450

#define MAX_LIGHTS 100

layout(location = 0) in vec4 a_position;
layout(location = 1) in vec4 a_color;
layout(location = 2) in vec2 a_texCoord0;

layout(set = 0, binding = 0, std140) uniform CameraBlock {
    mat4 projTrans;
} camera;

struct Light {
    vec2 position;
    vec4 color;
    float intensity;
    float radius;
    float transparency;
};

layout(set = 0, binding = 2, std140) uniform LightingBlock {
    vec4 ambientColor;
    float minLightness;
    int activeLights;
    Light lights[MAX_LIGHTS];
} lighting;

layout(location = 0) out vec4 v_color;
layout(location = 1) out vec2 v_texCoords;
layout(location = 2) out vec3 v_lighting;

void main() {
    v_color = a_color;
    v_texCoords = a_texCoord0;

    // Позиции вершин и источников должны быть в одной системе координат.
    vec2 worldPos = a_position.xy;
    vec3 lightSum = vec3(0.0);

    int lightCount = clamp(lighting.activeLights, 0, MAX_LIGHTS);

    for (int i = 0; i < MAX_LIGHTS; ++i) {
        if (i >= lightCount) {
            break;
        }

        Light light = lighting.lights[i];
        float radius = max(light.radius, 0.0001);
        float dist = length(worldPos - light.position);

        if (dist >= radius) {
            continue;
        }

        float normalizedDist = clamp(dist / radius, 0.0, 1.0);
        float falloff = 1.0 - smoothstep(0.0, 1.0, normalizedDist);

        float centerBoost = mix(
            1.8,
            1.0,
            smoothstep(0.0, 0.5, normalizedDist)
        );

        float strength = max(light.intensity, 0.0)
                       * (1.0 - clamp(light.transparency, 0.0, 1.0))
                       * falloff
                       * centerBoost;

        lightSum += light.color.rgb * strength;
    }

    float minLightness = clamp(lighting.minLightness, 0.0, 1.0);
    vec3 ambient = max(
        lighting.ambientColor.rgb,
        vec3(minLightness)
    );

    v_lighting = clamp(
        ambient + lightSum,
        vec3(minLightness),
        vec3(1.8)
    );

    gl_Position = camera.projTrans * a_position;
}