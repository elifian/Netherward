#version 150

#moj_import <light.glsl>
#moj_import <netherward:hell_mask.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ReliefOffset;

out vec4 vertexColor;
out vec2 texCoord0;
out float rise;
out float height;

// RiftGlimpse.CENTER_Y; the normal carries the column of the block and the height of its stack in fifteenths, see GlimpseRelief.
const float BASE = 6.0;
const float ENCODING = 15.0;
const float RISE_BAND = 0.3;

void main() {
    vec3 column = floor(Normal * ENCODING + 0.5);
    vec3 ground = ReliefOffset + vec3(column.x + 0.5, BASE, column.y + 0.5);
    rise = smoothstep(0.0, RISE_BAND, stillCover(ground, vec3(0.0, 1.0, 0.0)));
    vec3 position = ReliefOffset + Position - vec3(0.0, (1.0 - rise) * (column.z + 0.1), 0.0);
    height = position.y - ReliefOffset.y - BASE;
    gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
    vertexColor = Color * minecraft_sample_lightmap(Sampler2, UV2);
    texCoord0 = UV0;
}
