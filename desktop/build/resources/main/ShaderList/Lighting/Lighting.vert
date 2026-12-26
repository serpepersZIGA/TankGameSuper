#version 300 es
precision highp float;

#define MAX_LIGHTS 100

in vec4 a_position;
in vec4 a_color;
in vec2 a_texCoord0;

uniform mat4 u_projTrans;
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

out vec4 v_color;
out vec2 v_texCoords;
out vec3 v_lighting;

void main() {
    v_color = a_color;
    v_texCoords = a_texCoord0;

    // Координаты вершин и источников света должны быть в одной системе.
    vec2 worldPos = a_position.xy;
    vec3 lightSum = vec3(0.0);

    int lightCount = clamp(u_activeLights, 0, MAX_LIGHTS);

    for (int i = 0; i < MAX_LIGHTS; ++i) {
        if (i >= lightCount) {
            break;
        }

        Light light = u_lights[i];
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

    float minLightness = clamp(u_minLightness, 0.0, 1.0);
    vec3 ambient = max(u_ambientColor.rgb, vec3(minLightness));

    v_lighting = clamp(
        ambient + lightSum,
        vec3(minLightness),
        vec3(1.8)
    );

    gl_Position = u_projTrans * a_position;
}