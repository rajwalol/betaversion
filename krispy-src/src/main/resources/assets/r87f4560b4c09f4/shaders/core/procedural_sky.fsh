#version 330
layout(std140) uniform SkyData {
    vec4 CameraRight;vec4 CameraUp;vec4 CameraForward;
    vec4 ColorA;vec4 ColorB;vec4 Horizon;vec4 Params;vec4 Resolution;
};
in vec2 texCoord;
out vec4 fragColor;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}
float fbm(vec2 p){float v=0.0,a=0.5;for(int i=0;i<4;i++){v+=a*noise(p);p=mat2(1.6,1.2,-1.2,1.6)*p+7.0;a*=.5;}return v;}
void main(){
    vec2 screen=texCoord*2.0-1.0;
    vec3 ray=normalize(CameraForward.xyz+CameraRight.xyz*screen.x*CameraRight.w*CameraUp.w+CameraUp.xyz*screen.y*CameraRight.w);
    float time=CameraForward.w;
    float a=time*Params.w*.025;ray.xz=mat2(cos(a),-sin(a),sin(a),cos(a))*ray.xz;
    vec2 uv=vec2(atan(ray.z,ray.x)/6.2831853+.5,asin(clamp(ray.y,-1.0,1.0))/3.14159265+.5);
    vec3 col=mix(Horizon.rgb,ColorB.rgb*.07,smoothstep(0.0,.85,max(ray.y,0.0)));
    col*=mix(.45,1.0,smoothstep(-.5,.05,ray.y));

    vec2 p=(ray.xz*6.0+vec2(ray.y*2.0,ray.y))*Params.y;
    int preset=int(Params.x+.5);float intensity=ColorB.w;
    if(preset==0||preset==8){
        float wave=sin(uv.x*18.8495559+fbm(p*.8+time*.025)*7.0+time*.12)*.055;
        float curtain=exp(-abs(ray.y-(.22+wave))*16.0)*smoothstep(-.05,.12,ray.y);
        float folds=.35+.65*fbm(p*vec2(1.8,.4)+vec2(time*.07,0));
        col+=mix(ColorA.rgb,ColorB.rgb,smoothstep(.15,.65,ray.y))*curtain*folds*intensity;
    }else if(preset==1||preset==4){
        float band=exp(-pow((ray.y-sin(uv.x*6.2831853)*.16)/.24,2.0));
        float cloud=fbm(p+vec2(time*.012,-time*.008));
        col+=mix(ColorA.rgb,ColorB.rgb,cloud)*pow(cloud,2.0)*band*intensity*(preset==1?1.3:2.1);
    }else if(preset==2){
        vec2 q=vec2(cos(uv.x*6.2831853),ray.y-.34);float ring=abs(length(q*vec2(.22,1.0))-.19);
        float disk=exp(-ring*65.0)*(.5+.5*sin(uv.x*50.2654824+time*.12));
        col=col*.22+mix(ColorA.rgb,ColorB.rgb,ray.y+.5)*disk*intensity;
    }else if(preset==3){
        float clouds=fbm(p*.9+vec2(time*.015,0));
        float flash=pow(max(0.0,sin(time*.37)*sin(time*.63)),30.0);
        col=mix(Horizon.rgb*.45,ColorB.rgb*.3,clouds)+ColorA.rgb*flash*.5*intensity;
    }else if(preset==5){
        float sun=exp(-length((uv-vec2(.5,.62))*vec2(2.0,1.0))*18.0);
        float bands=.7+.3*step(.4,fract(uv.y*80.0));
        col+=ColorA.rgb*sun*bands*intensity;col+=ColorB.rgb*exp(-abs(ray.y)*20.0)*.7;
    }else if(preset==6){
        float moon=1.0-smoothstep(.075,.08,length((uv-vec2(.5,.64))*vec2(2.0,1.0)));
        col+=ColorA.rgb*moon*intensity;col+=ColorB.rgb*fbm(p*.7+time*.005)*.16;
    }else{
        float mist=fbm(p*.6+vec2(time*.012,time*.006));
        col=mix(Horizon.rgb, mix(ColorA.rgb,ColorB.rgb,mist),smoothstep(-.25,.65,ray.y))*(.35+.45*mist)*intensity;
    }
    vec2 stars=uv*vec2(800.0,400.0);vec2 cell=floor(stars);cell.x=mod(cell.x,800.0);float rnd=hash(cell);
    float star=(1.0-smoothstep(.025,.12,length(fract(stars)-.5)))*step(.998,rnd);
    float twinkle=.7+.3*sin(time*.7+rnd*50.0);
    col+=vec3(star*twinkle*Params.z)*smoothstep(-.03,.12,ray.y)*(preset==4?.2:1.0);
    float blend=exp(-abs(ray.y)*mix(3.0,18.0,Horizon.w));col=mix(col,Horizon.rgb,blend*Horizon.w*.8);
    fragColor=vec4(clamp(col*ColorA.w,0.0,1.0),1.0);
}
