#version 330
uniform sampler2D InSampler;
uniform sampler2D GlassSampler;
layout(std140) uniform MenuData { vec4 ViewportTime; vec4 VideoInfo; vec4 Settings; vec4 Rects[17]; vec4 States[17]; };
in vec2 texCoord;
out vec4 fragColor;
void main(){
 vec3 c=texture(GlassSampler,texCoord).rgb;
 float y=1.0-texCoord.y;
 float gradient=.25+.11*sin(y*3.14159);
 c=mix(c,vec3(.085,.089,.10),gradient);
 float light=exp(-pow((texCoord.x-.22-.05*sin(ViewportTime.z*.12))/.55,2.0))*.018;
 c+=vec3(light);

 c*=1.0-.22*(pow(abs(y-.5)*2.0,5.0));
 fragColor=vec4(c,1.0);
}
