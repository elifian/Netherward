#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform sampler2D Sampler0;
uniform sampler2D GlimpseData;

#moj_import <netherward:hell_mask.glsl>

uniform mat4 InvViewProj;
uniform mat4 ViewProj;
uniform vec3 GlimpseOrigin;
uniform vec3 VoidColor;

in vec2 texCoord;
out vec4 fragColor;

const vec3 EMBER = vec3(1.0, 0.42, 0.08);
// Cover bands: the ground ahead chars, embers smoulder in its last texels, the fresh edge of the spread stays dark.
const float SCORCH = 0.12;
const float EMBER_BAND = 0.025;
const float RIM = 0.08;
const vec3 CHAR = vec3(0.3, 0.2, 0.18);
// RiftGlimpse.SIZE, RiftGlimpse.CENTER_Y, the top of the glimpsed ground, and the face slots of GlimpseSurface.
const int SIZE = 16;
const int BASE = 6;
const int FACES = 3;
// Cells a ray crosses at most through the ground, and the ground blocks it may find outside the spread before giving up.
const int MARCH = 40;
const int CHECKS = 4;

vec3 position(float depth) {
    vec4 clip = InvViewProj * vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    return clip.xyz / clip.w;
}

vec3 faceNormal(vec3 position) {
    vec3 normal = cross(dFdx(position), dFdy(position));
    vec3 size = abs(normal);
    vec3 axis = size.x > size.y && size.x > size.z ? vec3(1.0, 0.0, 0.0) : size.y > size.z ? vec3(0.0, 1.0, 0.0) : vec3(0.0, 0.0, 1.0);
    return dot(axis, position) > 0.0 ? -axis : axis;
}

vec4 glimpse(ivec3 cell, int slot) {
    return texelFetch(GlimpseData, ivec2(cell.x + cell.z * SIZE, cell.y + slot * SIZE), 0);
}

float depthOf(vec3 position) {
    vec4 clip = ViewProj * vec4(position, 1.0);
    return clip.z / clip.w * 0.5 + 0.5;
}

// Inside the spread the other world replaces this one: the ray marches through the glimpsed ground, so its pits and ledges keep their shape, and whatever of this world stood in the way is gone.
void main() {
    float worldDepth = texture(DepthSampler, texCoord).r;
    vec3 worldPosition = position(worldDepth);
    vec3 worldNormal = faceNormal(worldPosition);
    float worldCover = worldDepth < 1.0 ? cover(worldPosition, worldNormal) : -1.0;
    float limit = worldDepth < 1.0 && worldCover <= 0.0 ? length(worldPosition) : 1.0e9;
    vec3 ray = normalize(position(1.0));
    vec3 dir = mix(ray, vec3(1.0e-5), lessThan(abs(ray), vec3(1.0e-5)));
    vec3 camera = mod(CameraBlock - GlimpseOrigin + 512.0, 1024.0) - 512.0 + CameraFract;
    vec3 inverse = 1.0 / dir;
    vec3 near = (vec3(0.0) - camera) * inverse;
    vec3 far = (vec3(SIZE, BASE, SIZE) - camera) * inverse;
    vec3 entry = min(near, far);
    vec3 exit = max(near, far);
    float t = max(max(entry.x, entry.y), entry.z);
    float leave = min(min(exit.x, exit.y), exit.z);
    vec3 normal = t == entry.x ? vec3(-sign(dir.x), 0.0, 0.0) : t == entry.y ? vec3(0.0, -sign(dir.y), 0.0) : vec3(0.0, 0.0, -sign(dir.z));
    t = max(t, 0.0);
    vec3 stride = sign(dir);
    vec3 delta = abs(inverse);
    ivec3 cell = ivec3(floor(camera + dir * (t + 1.0e-4)));
    vec3 boundary = t + ((vec3(cell) + max(stride, 0.0)) - camera - dir * t) * inverse;
    bool found = false;
    bool passed = false;
    float hitCover = 0.0;
    int checks = 0;
    for (int i = 0; i < MARCH && t < leave && t < limit; i++) {
        if (all(greaterThanEqual(cell, ivec3(0))) && all(lessThan(cell, ivec3(SIZE, BASE, SIZE))) && glimpse(cell, 0).z > 0.0) {
            hitCover = cover(ray * t, normal);
            if (hitCover > 0.0) {
                found = true;
                break;
            }
            passed = true;
            if (++checks == CHECKS) break;
        }
        if (boundary.x < boundary.y && boundary.x < boundary.z) {
            t = boundary.x;
            boundary.x += delta.x;
            cell.x += int(stride.x);
            normal = vec3(-stride.x, 0.0, 0.0);
        } else if (boundary.y < boundary.z) {
            t = boundary.y;
            boundary.y += delta.y;
            cell.y += int(stride.y);
            normal = vec3(0.0, -stride.y, 0.0);
        } else {
            t = boundary.z;
            boundary.z += delta.z;
            cell.z += int(stride.z);
            normal = vec3(0.0, 0.0, -stride.z);
        }
    }
    vec3 hit = camera + dir * t;
    vec2 plane = normal.x != 0.0 ? hit.zy : normal.y != 0.0 ? hit.xz : hit.xy;
    vec2 planeDx = dFdx(plane);
    vec2 planeDy = dFdy(plane);
    // Neighbours on another face or block give no footprint; sampling the top mip there would smear the atlas.
    if (dot(planeDx, planeDx) + dot(planeDy, planeDy) > 0.25) {
        planeDx = vec2(0.0);
        planeDy = vec2(0.0);
    }
    vec3 original = texture(DiffuseSampler, texCoord).rgb;
    if (found) {
        int slot = normal.y > 0.5 ? 0 : normal.y < -0.5 ? 1 : 2;
        vec4 sprite = glimpse(cell, slot);
        vec4 tint = glimpse(cell, slot + FACES);
        vec2 size = sprite.zw - sprite.xy;
        vec2 face = fract(plane);
        if (normal.y == 0.0) face.y = 1.0 - face.y;
        vec4 albedo = textureGrad(Sampler0, sprite.xy + face * size, planeDx * size, planeDy * size);
        float shade = normal.y > 0.5 ? 1.0 : normal.y < -0.5 ? 0.5 : normal.z != 0.0 ? 0.8 : 0.6;
        float depth = mix(1.0, 0.45, clamp((BASE - hit.y) / BASE, 0.0, 1.0));
        float light = max(clamp(dot(original, vec3(0.299, 0.587, 0.114)) * 1.5, 0.3, 0.85) * shade * depth, tint.a);
        float rim = mix(0.5 + 0.2 * hash(floor(hit * 16.0) + 7.0), 1.0, smoothstep(0.0, RIM, hitCover));
        fragColor = vec4(albedo.rgb * tint.rgb * light * rim, 1.0);
        gl_FragDepth = depthOf(ray * t);
        return;
    }
    // What this world kept in front of ground the spread has not reached stays as it is; a covered hole deeper than the glimpse is the void.
    if (worldDepth >= 1.0 || worldCover < -SCORCH || worldCover > 0.0 && passed) discard;
    gl_FragDepth = worldDepth;
    if (worldCover > 0.0) {
        fragColor = vec4(VoidColor, 1.0);
        return;
    }
    vec3 local = CameraBlock + CameraFract + worldPosition;
    vec3 texel = floor(local * 16.0);
    float grain = hash(texel + 7.0);
    float heat = smoothstep(-SCORCH, 0.0, worldCover);
    vec3 charred = mix(original, original * CHAR, heat * (0.5 + 0.5 * grain));
    float flicker = 0.6 + 0.4 * sin(Time * 7.0 + hash(texel) * 6.2832);
    fragColor = vec4(worldCover > -EMBER_BAND && grain > 0.4 ? mix(charred, EMBER * flicker, 0.8) : charred, 1.0);
}
