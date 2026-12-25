#version 330
uniform sampler2D InSampler;
layout(std140) uniform BlurData { vec4 BlurStep; vec4 Taps[8]; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec2 stepUV = BlurStep.xy;
    vec3 color = texture(InSampler,texCoord).rgb * Taps[0].x;
    for(int i=1;i<8;i++) {
        if(Taps[i].x<=0.0) continue;
        vec2 offsetUV=stepUV*Taps[i].y;
        color += (texture(InSampler,texCoord+offsetUV).rgb
                 +texture(InSampler,texCoord-offsetUV).rgb) * Taps[i].x;
    }
    fragColor = vec4(color,0.0);
}
