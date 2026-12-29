#version 300 es
precision highp float;

in vec2 v_texCoord;
out vec4 fragColor;

uniform float u_time;

// Регион Buffer в pack7.png (2048x512): xy = 1,53, size = 200,200
const vec2 UV_MIN = vec2(0.00048828125, 0.103515625);
const vec2 UV_MAX = vec2(0.09814453125, 0.494140625);

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), u.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    float frequency = 1.0;
    for (int i = 0; i < 8; ++i) {
        value += amplitude * noise(p * frequency);
        amplitude *= 0.5;
        frequency *= 2.01;
    }
    return value;
}

// Радиальный слой: sectors лучей из центра, в каждом — layers частиц,
// летящих наружу вдоль своего луча.
float sparkLayerRadial(vec2 st, float time, float sectors, float speed, float seed, float layers) {
    vec2 c = st - vec2(0.5);
    float ang = atan(c.y, c.x); // -PI..PI

    // квантуем угол — у каждого сектора свой луч
    float sectorId = floor((ang + 3.14159265359) / 6.28318530718 * sectors);
    float sectorAng = (sectorId + 0.5) / sectors * 6.28318530718 - 3.14159265359;
    vec2 dir = vec2(cos(sectorAng), sin(sectorAng));

    float result = 0.0;
    for (int i = 0; i < 4; ++i) {
        if (float(i) >= layers) break;

        float r1 = hash(vec2(sectorId + seed, float(i) * 13.7));
        float r2 = hash(vec2(sectorId * 7.1 + seed, float(i) * 3.3 + 1.7));

        // фаза жизни 0..1, индивидуальная скорость
        float t = fract(time * speed * (0.5 + r2) + r1);

        // расстояние от центра (0 — центр, 0.2..0.5 — у краёв)
        float travelR = 0.22 + r2 * 0.28;
        float particleR = t * travelR;

        vec2 pPos = vec2(0.5) + dir * particleR;

        float size = 0.012 + r1 * 0.012;
        float d = length(st - pPos);
        float dotv = smoothstep(size, 0.0, d);

        // плавное появление/исчезновение, без «щелчков»
        float fade = smoothstep(0.0, 0.10, t) * (1.0 - smoothstep(0.70, 1.0, t));

        // лёгкое мерцание
        float flicker = 0.75 + 0.25 * sin(time * 30.0 + r1 * 50.0);

        result += dotv * fade * flicker * (0.6 + 0.4 * r2);
    }
    return result;
}

void main() {
    vec2 st = (v_texCoord - UV_MIN) / (UV_MAX - UV_MIN);

    vec2 center = vec2(0.5, 0.5);
    float dist = length(st - center);

    // --- Основной огонь (не трогаем) ---
    float time = u_time * 12.0;
    vec2 noiseUV = st * 8.0 + vec2(0.0, time);
    float n = fbm(noiseUV);

    float intensity = n * (1.0 - dist * n * 4.0) + 0.4;

    vec3 fireCol;
    if (intensity < 0.3) {
        fireCol = vec3(0.1, 0.1, 0.2);
    } else if (intensity < 0.5) {
        fireCol = mix(vec3(0.0, 0.0, 0.2), vec3(1.0, 0.3, 0.0), (intensity - 0.3) * 5.0);
    } else if (intensity < 0.7) {
        fireCol = mix(vec3(1.0, 0.3, 0.0), vec3(1.0, 0.6, 0.0), (intensity - 0.5) * 5.0);
    } else {
        fireCol = mix(vec3(1.0, 0.6, 0.0), vec3(1.0, 1.0, 0.5), (intensity - 0.7) * 3.3);
    }

    float alpha = clamp(intensity, 0.0, 1.0) * (1.0 - dist * 1.8);

    // --- Искры: два слоя с разной плотностью/скоростью ---
    float sparks = 0.0;
    sparks += sparkLayerRadial(st, u_time, 24.0, 1.4,  0.0, 3.0) * 1.0;  // крупные редкие
    sparks += sparkLayerRadial(st, u_time, 40.0, 2.4, 17.3, 2.0) * 0.7;  // мелкие частые

    // у краёв искр меньше (не выходят за «пламя»)
    sparks *= (1.0 - smoothstep(0.40, 0.75, dist));

    vec3 sparkCol = vec3(1.0, 0.85, 0.45);

    vec3 finalCol = fireCol + sparkCol * sparks * 1.3;
    float finalAlpha = clamp(alpha + sparks * 1.1, 0.0, 1.0);

    fragColor = vec4(finalCol, finalAlpha * 1.9);
}