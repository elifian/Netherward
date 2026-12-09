#version 150

// The reach of the spread around a rift, shared by the ground swap and the relief. Positions are relative to the camera.
uniform vec3 CameraBlock;
uniform vec3 CameraFract;
uniform vec3 RootRel;
uniform float Radius;
uniform float Time;
uniform float Seed;

const vec3 SQUASH = vec3(1.0, 1.6, 1.0);
// The spread reaches this many radii from the rift, thinning out on the way; the core stays solid.
const float REACH = 1.8;
// Past the reach by this much not even the scorch of hell_spread shows, so the noise is skipped there; it must exceed SCORCH plus the texel grain.
const float BEYOND = 0.15;
const float CORE = 0.3;
const float FLOW = 0.35;

float hash(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973) + Seed);
    p += dot(p, p.yxz + 33.33);
    return fract((p.x + p.y) * p.z);
}

float noise(vec3 p) {
    vec3 cell = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float bottom = mix(mix(hash(cell), hash(cell + vec3(1.0, 0.0, 0.0)), f.x), mix(hash(cell + vec3(0.0, 1.0, 0.0)), hash(cell + vec3(1.0, 1.0, 0.0)), f.x), f.y);
    float top = mix(mix(hash(cell + vec3(0.0, 0.0, 1.0)), hash(cell + vec3(1.0, 0.0, 1.0)), f.x), mix(hash(cell + vec3(0.0, 1.0, 1.0)), hash(cell + vec3(1.0, 1.0, 1.0)), f.x), f.y);
    return mix(bottom, top, f.z);
}

float fbm(vec3 p) {
    return noise(p) * 0.55 + noise(p * 2.03 + 17.0) * 0.3 + noise(p * 4.01 + 41.0) * 0.15;
}

// Positive where the spread has taken the texel: ink at the given flow time, its edge thinning out with distance from the rift.
float coverAt(vec3 position, vec3 normal, float time) {
    vec3 texel = floor((CameraBlock + CameraFract + position) * 16.0 - normal * 0.1);
    vec3 world = (texel + 0.5) / 16.0;
    float reach = length((world - CameraBlock - CameraFract - RootRel) * SQUASH) / Radius;
    if (reach > REACH + BEYOND) return REACH - reach;
    vec3 warp = vec3(fbm(world * 0.4 + vec3(0.0, time, 5.0)), fbm(world * 0.4 + vec3(9.0, 0.0, time)), fbm(world * 0.4 + vec3(time, 3.0, 0.0))) - 0.5;
    vec3 flowing = world * 0.7 + warp * 3.0;
    float ink = fbm(flowing - time * 0.6);
    float tendril = 1.0 - abs(noise(flowing * 0.8 + time * 0.4) * 2.0 - 1.0);
    float body = max(ink, tendril * 0.9);
    float threshold = mix(0.2, 0.92, clamp((reach - CORE) / (REACH - CORE), 0.0, 1.0));
    return min(body - threshold, REACH - reach) + (hash(texel) - 0.5) * 0.04;
}

// The ink keeps flowing over the ground.
float cover(vec3 position, vec3 normal) {
    return coverAt(position, normal, Time * FLOW);
}

// The same ink held still: its edge moves only as the spread grows or recedes, so whatever follows it never bounces.
float stillCover(vec3 position, vec3 normal) {
    return coverAt(position, normal, 0.0);
}
