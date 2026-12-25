#version 330
in vec2 localPosition;
flat in vec2 shapeSize;
flat in vec2 shapeParams;
in vec4 vertexColor;
out vec4 fragColor;
void main(){
    float radius=min(shapeParams.x,min(shapeSize.x,shapeSize.y)*0.5);
    vec2 q=abs(localPosition)-shapeSize*0.5+radius;
    float distanceToEdge=length(max(q,0.0))+min(max(q.x,q.y),0.0)-radius;
    float aa=max(fwidth(distanceToEdge),0.0001);
    float coverage=1.0-smoothstep(-aa*0.5,aa*0.5,distanceToEdge);
    if(shapeParams.y>0.0)coverage*=smoothstep(-aa*0.5,aa*0.5,distanceToEdge+shapeParams.y);
    if(coverage*vertexColor.a<=0.001)discard;
    fragColor=vec4(vertexColor.rgb,vertexColor.a*coverage);
}
