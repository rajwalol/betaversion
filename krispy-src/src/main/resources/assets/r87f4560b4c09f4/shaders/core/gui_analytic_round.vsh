#version 330
layout(std140) uniform DynamicTransforms { mat4 ModelViewMat; vec4 ColorModulator; vec3 ModelOffset; mat4 TextureMat; };
layout(std140) uniform Projection { mat4 ProjMat; };
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
out vec2 localPosition;
flat out vec2 shapeSize;
flat out vec2 shapeParams;
out vec4 vertexColor;
void main(){
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);
    shapeSize=vec2(UV1)*0.25;
    shapeParams=vec2(UV2)/64.0;
    localPosition=(UV0-0.5)*shapeSize;
    vertexColor=Color*ColorModulator;
}
