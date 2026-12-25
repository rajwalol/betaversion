#version 330
uniform sampler2D InSampler;
layout(std140) uniform MenuData {
    vec4 ViewportTime;
    vec4 VideoInfo;
    vec4 Settings;
    vec4 Rects[17];
    vec4 States[17];
};
in vec2 texCoord;
out vec4 fragColor;
vec3 background(vec2 uv) {
    vec2 source=vec2(uv.x,1.0-uv.y);
    float screenAspect=ViewportTime.x/ViewportTime.y;
    float videoAspect=VideoInfo.x/VideoInfo.y;
    if(screenAspect>videoAspect) source.y=(source.y-.5)*videoAspect/screenAspect+.5;
    else source.x=(source.x-.5)*screenAspect/videoAspect+.5;
    vec3 color=texture(InSampler,source).rgb;
    color=mix(vec3(dot(color,vec3(.2126,.7152,.0722))),color,.93);
    float vignette=smoothstep(.20,.75,length(uv-.5));
    return color*mix(.97,.72,vignette);
}
void main(){fragColor=vec4(background(texCoord),1.0);}
