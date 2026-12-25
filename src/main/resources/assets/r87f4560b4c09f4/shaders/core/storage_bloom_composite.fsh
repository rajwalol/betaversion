#version 330
uniform sampler2D InSampler;
layout(std140) uniform BloomData { vec4 BloomSettings; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec3 halo = texture(InSampler,texCoord).rgb * BloomSettings.x * 4.2;
    fragColor = vec4(min(halo,vec3(0.6)),0.0);
}
