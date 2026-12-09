#version 150

uniform sampler2D RuneSampler;
uniform sampler2D DecodedSampler;
uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform vec2 TexelSize;
uniform vec2 ShadowOffset;
uniform float DistortionStrength;
uniform float GlowIntensity;
uniform float DissolveWidth;
uniform float Seed;

in vec2 texCoord;
out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32 + Seed * 17.0);
    return fract(p.x * p.y);
}

float valueNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x), mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0)), f.x), f.y);
}

float alphaAround(sampler2D layer, vec2 uv) {
    vec2 px = TexelSize * 2.0;
    float a = 0.0;
    a += texture(layer, uv + vec2(px.x, 0.0)).a;
    a += texture(layer, uv - vec2(px.x, 0.0)).a;
    a += texture(layer, uv + vec2(0.0, px.y)).a;
    a += texture(layer, uv - vec2(0.0, px.y)).a;
    a += texture(layer, uv + px).a;
    a += texture(layer, uv - px).a;
    a += texture(layer, uv + vec2(px.x, -px.y)).a;
    a += texture(layer, uv + vec2(-px.x, px.y)).a;
    return a * 0.125;
}

vec4 title(vec2 uv) {
    float spatialNoise = valueNoise(vec2(uv.x * 9.0, uv.y * 4.0) + vec2(Time * 0.18, -Time * 0.11));
    float front = mix(-0.12, 1.12, Progress);
    float unevenFront = front + (spatialNoise - 0.5) * 0.075;
    float distanceToFront = abs(uv.x - unevenFront);
    float frontBand = 1.0 - smoothstep(DissolveWidth * 0.35, DissolveWidth, distanceToFront);

    float awakening = 1.0 - smoothstep(0.0, 0.25, Time);
    float wave = sin(uv.y * 42.0 + Time * 11.0 + spatialNoise * 3.0);
    float distortionBand = max(frontBand, awakening * 0.18);
    vec2 distortedUv = uv + vec2(wave * TexelSize.x * DistortionStrength * distortionBand, sin(uv.x * 29.0 - Time * 8.0) * TexelSize.y * 0.35 * distortionBand);

    float decodedMask = 1.0 - smoothstep(unevenFront - 0.055, unevenFront + 0.055, uv.x);
    float fragmentNoise = valueNoise(floor(uv / (TexelSize * 2.2)) * 0.31 + Seed * 13.0);
    float dissolve = smoothstep(0.28, 0.72, fragmentNoise + (distanceToFront / max(DissolveWidth, 0.001)) * 0.38);

    vec4 rune = texture(RuneSampler, distortedUv);
    vec4 decoded = texture(DecodedSampler, distortedUv);
    float runeKeep = (1.0 - decodedMask) * mix(1.0, dissolve, frontBand);
    float decodedKeep = decodedMask;

    vec3 runeColor = mix(vec3(0.30, 0.005, 0.0), vec3(0.92, 0.15, 0.018), 0.45 + 0.25 * sin(Time * 6.0 + uv.x * 13.0));
    vec3 decodedColor = mix(vec3(0.40, 0.0, 0.0), vec3(1.0, 0.31, 0.055), smoothstep(0.0, 1.0, uv.x));

    vec2 chroma = vec2(TexelSize.x * 0.65 * frontBand, 0.0);
    float redAlpha = texture(DecodedSampler, distortedUv + chroma).a;
    decodedColor.r *= mix(1.0, redAlpha / max(decoded.a, 0.08), frontBand * 0.16);

    float edge = frontBand * rune.a * (1.0 - dissolve);
    vec3 edgeEmission = vec3(1.0, 0.24, 0.025) * edge * 1.35;
    float layerAlpha = max(rune.a * runeKeep, decoded.a * decodedKeep);
    vec3 color = runeColor * rune.a * runeKeep + decodedColor * decoded.a * decodedKeep + edgeEmission;

    float glowMask = max(alphaAround(RuneSampler, distortedUv) * (1.0 - decodedMask), alphaAround(DecodedSampler, distortedUv) * decodedMask);
    float localizedGlow = glowMask * (0.16 * awakening + 0.68 * frontBand) * GlowIntensity;
    color += mix(vec3(0.28, 0.0, 0.0), vec3(1.0, 0.28, 0.035), frontBand) * localizedGlow;
    layerAlpha = max(layerAlpha, localizedGlow * 0.55);

    float pulseTime = clamp((Time - 1.30) / 0.30, 0.0, 1.0);
    float pulseCenter = mix(-0.12, 1.12, pulseTime);
    float pulse = (1.0 - smoothstep(0.0, 0.09, abs(uv.x - pulseCenter))) * decoded.a;
    color += vec3(1.0, 0.56, 0.20) * pulse * (1.0 - pulseTime) * 0.48;
    layerAlpha = max(layerAlpha, pulse * 0.35);

    return vec4(color / max(layerAlpha, 0.16), layerAlpha);
}

void main() {
    vec4 text = title(texCoord);
    vec4 shadow = title(texCoord + vec2(-ShadowOffset.x, ShadowOffset.y));
    shadow.rgb *= 0.25;
    float alpha = text.a + shadow.a * (1.0 - text.a);
    if (alpha < 0.004) discard;
    vec3 color = (text.rgb * text.a + shadow.rgb * shadow.a * (1.0 - text.a)) / alpha;
    fragColor = vec4(color, alpha) * ColorModulator;
}
