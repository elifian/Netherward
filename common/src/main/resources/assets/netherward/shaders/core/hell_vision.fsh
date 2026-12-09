#version 150

uniform vec2 GuiSize;
uniform float Time;
uniform float Strength;
uniform float Cover;
uniform float Flash;
uniform float Heartbeat;
uniform float Seed;
uniform vec4 Sigil;
uniform float Pass;

in vec2 texCoord;
out vec4 fragColor;

const float TAU = 6.28318530718;

const vec3 SHADOW = vec3(0.10, 0.01, 0.01);
const vec3 LAVA = vec3(0.99, 0.42, 0.08);
const vec3 EMBER = vec3(1.00, 0.80, 0.30);

float hash(vec2 p) {
    p = fract(p * vec2(233.34, 851.73) + Seed);
    p += dot(p, p + 23.45);
    return fract(p.x * p.y);
}

float segment(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    return length(pa - ba * clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0));
}

float sigilDistance(vec2 p) {
    float radius = Sigil.z;
    float distanceToCenter = length(p);
    float d = min(abs(distanceToCenter - radius), abs(distanceToCenter - radius * 0.86));
    vec2 points[5];
    for (int i = 0; i < 5; i++) {
        float angle = Sigil.w + TAU * (float(i) / 5.0 + 0.25);
        points[i] = vec2(cos(angle), sin(angle)) * radius * 0.86;
    }
    for (int i = 0; i < 5; i++) d = min(d, segment(p, points[i], points[(i + 2) % 5]));
    return d;
}

vec4 over(vec4 top, vec4 bottom) {
    return vec4(top.rgb * top.a + bottom.rgb * (1.0 - top.a), top.a + bottom.a * (1.0 - top.a));
}

void main() {
    vec2 pixel = floor(texCoord * GuiSize);
    float frame = floor(Time * 12.0);

    if (Pass < 0.5) {
        float stutter = step(hash(vec2(frame, 3.1)), 0.06 + 0.16 * Strength) * Strength;
        float red = clamp(Strength * 1.1 + Flash, 0.0, 1.0);
        vec3 tint = mix(vec3(1.0), mix(vec3(1.0, 0.16, 0.10), vec3(1.0, 0.04, 0.02), Flash), red);
        float light = (1.0 - Strength * 0.2) * (1.0 - stutter * 0.35) * (0.85 + 0.15 * Heartbeat);
        fragColor = vec4(tint * light, 1.0);
        return;
    }

    vec4 color = vec4(0.0, 0.0, 0.0, Cover);

    float d = sigilDistance(pixel + 0.5 - Sigil.xy);
    color = over(vec4(SHADOW, Flash * step(d, 1.25)), color);
    color = over(vec4(mix(LAVA, EMBER, step(hash(pixel + frame), 0.2)), Flash * step(d, 0.5)), color);

    float band = floor(pixel.y / 2.0);
    float run = floor((pixel.x + hash(vec2(band, frame)) * 64.0) / (8.0 + 16.0 * hash(vec2(band, frame + 7.0))));
    float tear = step(1.0 - (0.02 + 0.06 * Flash) * Strength, hash(vec2(band, frame))) * step(0.45, hash(vec2(run, band + frame)));
    color = over(vec4(SHADOW, tear * 0.6), color);

    if (color.a < 0.002) discard;
    fragColor = vec4(max(color.rgb, 0.0) / color.a, color.a);
}
