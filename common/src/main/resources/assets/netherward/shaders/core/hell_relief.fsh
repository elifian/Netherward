#version 150

uniform sampler2D Sampler0;

in vec4 vertexColor;
in vec2 texCoord0;
in float rise;
in float height;

out vec4 fragColor;

const vec3 EMBER = vec3(1.0, 0.42, 0.08);

// Blocks push up through the ground: nothing shows below it, and what breaks the surface glows hot until it has fully risen.
void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor;
    if (height < 0.0 || color.a < 0.1) discard;
    float heat = (1.0 - rise) * (1.0 - smoothstep(0.0, 0.6, height));
    fragColor = vec4(mix(color.rgb * mix(0.45, 1.0, rise), EMBER, heat * 0.7), 1.0);
}
