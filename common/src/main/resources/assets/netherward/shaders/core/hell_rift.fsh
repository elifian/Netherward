#version 150

#moj_import <fog.glsl>

uniform vec4 FogColor;
uniform float FogStart;
uniform float FogEnd;
uniform float Time;
uniform float Open;
uniform float Radius;
uniform float Seed;
uniform float Pass;

in vec2 texCoord;
in float vertexDistance;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7)) + Seed * 91.7) * 43758.5453);
}

float noise(vec2 p) {
    vec2 cell = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(cell), hash(cell + vec2(1.0, 0.0)), u.x), mix(hash(cell + vec2(0.0, 1.0)), hash(cell + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amplitude * noise(p);
        p = p * 2.03 + vec2(1.7, 9.2);
        amplitude *= 0.5;
    }
    return value;
}

void main() {
    float r = length(texCoord);
    float angle = atan(texCoord.y, texCoord.x);
    // Angular noise is sampled on a circle so the rim has no seam where atan wraps.
    vec2 around = vec2(cos(angle), sin(angle));
    float edge = Radius * Open * (0.8 + 0.34 * fbm(around * 2.6 + vec2(Time * 0.35, Seed)));

    if (Pass < 0.5) {
        if (r > edge) discard;
        float depth = r / max(edge, 0.001);
        float spiral = angle + Time * 1.7 + (1.0 - depth) * 5.5;
        vec2 swirl = vec2(cos(spiral), sin(spiral)) * (1.4 + depth * 2.2);
        float flow = fbm(swirl * 1.3 + vec2(0.0, -Time * 1.3));
        vec3 color = mix(vec3(0.012, 0.0, 0.004), vec3(0.5, 0.03, 0.02), smoothstep(0.3, 1.0, depth) * (0.45 + flow));
        color = mix(color, vec3(1.0, 0.38, 0.05), smoothstep(0.56, 0.72, flow) * smoothstep(0.2, 0.95, depth) * 0.85);
        float souls = step(0.975, hash(floor(swirl * 9.0 + vec2(0.0, floor(Time * 6.0))))) * (1.0 - depth);
        color += vec3(0.25, 0.85, 1.0) * souls;
        float rim = smoothstep(0.8, 0.98, depth);
        color = mix(color, vec3(1.0, 0.75, 0.3), rim * (0.72 + 0.28 * sin(Time * 9.0 + angle * 7.0)));
        fragColor = linear_fog(vec4(color, 1.0), vertexDistance, FogStart, FogEnd, FogColor);
        return;
    }

    float outside = r - edge;
    if (outside < 0.0) discard;
    float reach = Radius * 0.9;
    float halo = exp(-outside / (Radius * 0.12)) * (0.75 + 0.25 * sin(Time * 13.0 + angle * 3.0));
    float crack = pow(1.0 - abs(noise(around * 5.0 + vec2(Seed * 3.0, 0.0)) * 2.0 - 1.0), 14.0);
    crack *= smoothstep(reach, 0.0, outside) * (0.7 + 0.3 * noise(vec2(r * 9.0 - Time * 3.0, angle)));
    vec3 color = vec3(1.0, 0.3, 0.04) * halo + vec3(1.0, 0.55, 0.12) * crack;
    float alpha = clamp(max(halo, crack), 0.0, 1.0) * Open * linear_fog_fade(vertexDistance, FogStart, FogEnd);
    fragColor = vec4(color, alpha);
}
