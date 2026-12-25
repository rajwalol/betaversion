#version 330
uniform sampler2D InSampler;
uniform sampler2D GlassSampler;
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
float rounded(vec2 p,vec4 rect,float radius) {
    vec2 q=abs(p-rect.xy-rect.zw*.5)-rect.zw*.5+radius;
    return length(max(q,0.0))+min(max(q.x,q.y),0.0)-radius;
}
float segment(vec2 p,vec2 a,vec2 b) {
    vec2 pa=p-a,ba=b-a;
    return length(pa-ba*clamp(dot(pa,ba)/dot(ba,ba),0.0,1.0));
}

float menuIcon(vec2 p,int icon) {
    if(icon==0) return min(segment(p,vec2(-4.5,-7),vec2(-4.5,7)),min(segment(p,vec2(-4.5,-7),vec2(6,0)),segment(p,vec2(6,0),vec2(-4.5,7))))-.78;
    if(icon==1) {
        float circle=abs(length(p)-7.5);
        float meridian=abs(length(p/vec2(.47,1))-7.5)*.47;
        return min(circle,min(meridian,segment(p,vec2(-7.4,0),vec2(7.4,0))))-.72;
    }
    if(icon==2) {
        float cloud=min(length(p-vec2(-5,1))-3.8,min(length(p-vec2(0,-2))-5.1,length(p-vec2(5,1))-3.8));
        cloud=min(cloud,rounded(p,vec4(-5,-.4,10,5.2),1.1));
        return abs(cloud)-.75;
    }
    if(icon==3) {
        float angle=atan(p.y,p.x),r=length(p);
        float gear=abs(r-(7.0+.85*cos(8.0*angle)))*.79;
        return min(gear,abs(r-2.55))-.72;
    }
    if(icon==5||icon==7) {
        float body=abs(length(p-vec2(0,7))-6.0);
        if(p.y>7.0||p.y<1.0)body=100.0;
        body=min(body,segment(p,vec2(-6,7),vec2(6,7)));
        return min(abs(length(p-vec2(0,-4))-3.0),body)-.75;
    }
    if(icon==6) {
        float box=abs(rounded(p,vec4(-8,-4,16,11),1.5));
        float tab=min(segment(p,vec2(-7,-4),vec2(-7,-7)),min(segment(p,vec2(-7,-7),vec2(-2,-7)),segment(p,vec2(-2,-7),vec2(1,-4))));
        return min(box,tab)-.72;
    }
    if(icon==8) {
        float hook=abs(length(p-vec2(1,-4))-2.3);if(p.y>-4.0)hook=100.0;
        float stem=segment(p,vec2(-1,-4),vec2(0,0));
        return min(min(hook,stem),min(segment(p,vec2(-8,5),vec2(0,0)),min(segment(p,vec2(0,0),vec2(8,5)),segment(p,vec2(8,5),vec2(-8,5)))))-.75;
    }
    if(icon==9) {
        float body=abs(rounded(p,vec4(-8,-5,16,11),1.8));
        float top=min(segment(p,vec2(-4,-5),vec2(-3,-7)),min(segment(p,vec2(-3,-7),vec2(3,-7)),segment(p,vec2(3,-7),vec2(4,-5))));
        return min(body,min(top,abs(length(p)-3.0)))-.72;
    }
    float ring=abs(length(p)-7.1);
    if(p.y<-4.4&&abs(p.x)<4.5)ring=100.0;
    ring=min(ring,min(length(p-vec2(-4.55,-5.45)),length(p-vec2(4.55,-5.45))));
    return min(ring,segment(p,vec2(0,-8.5),vec2(0,-.8)))-.8;
}
void main() {
    vec2 resolution=ViewportTime.xy;
    vec2 p=vec2(texCoord.x*resolution.x,(1.0-texCoord.y)*resolution.y);
    float scale=max(.01,min(resolution.x/1280.0,resolution.y/720.0));
    float shown=ViewportTime.w;
    vec3 color=background(texCoord);
    for(int i=0;i<17;i++) {
        vec4 r=Rects[i],state=States[i];
        if(r.z<.5||r.w<.5)continue;
        float radius=min(state.z,min(r.z,r.w)*.5);
        float d=rounded(p,r,radius);
        float alpha=(1.0-smoothstep(-.7,.7,d))*shown;
        float shadow=exp(-max(d,0.0)/(14.0*scale))*smoothstep(0.0,2.0*scale,d)*.12*shown;
        color*=1.0-shadow;
        if(d>max(20.0*scale,1.0))continue;
        vec2 local=p-r.xy-r.zw*.5;
        vec2 q=abs(local)-r.zw*.5+radius;
        vec2 grad=max(q,vec2(0.0));
        if(dot(grad,grad)<.0001) grad=q.x>q.y?vec2(1,0):vec2(0,1);
        vec2 normal=sign(local)*normalize(grad);
        float rim=1.0-smoothstep(0.0,11.0*scale,max(-d,0.0));
        vec2 lensUV=texCoord+vec2(normal.x,-normal.y)*rim*3.0*scale/resolution;
        vec3 blurred=texture(GlassSampler,lensUV).rgb;
        float button=state.w>0.0?1.0:0.0;
        vec3 glass=mix(blurred,vec3(.20),.22+button*.23);
        float vertical=clamp((p.y-r.y)/max(r.w,.001),0.0,1.0);
        glass+=vec3(.055*pow(1.0-vertical,3.0)+state.x*.045-state.y*.025);
        vec2 light=(p-VideoInfo.zw)/max(r.zw,vec2(1.0));
        glass+=vec3(exp(-dot(light,light)*8.0)*state.x*.025);
        float diagonal=(p.x-r.x)/r.z*.35+(p.y-r.y)/r.w;
        float reflection=exp(-pow((diagonal-.16-.018*sin(ViewportTime.z*.23))/.20,2.0))*.035;
        float topLight=max(dot(normal,normalize(vec2(-.35,-.94))),0.0);
        glass+=vec3(reflection+rim*topLight*.09);
        color=mix(color,glass,alpha);
        float border=(1.0-smoothstep(.35,1.25,abs(d)))*shown;
        color=mix(color,vec3(.88+.12*topLight),border*(.14+.10*button+.12*state.x));
        float glow=exp(-abs(d)/(3.0*scale))*state.x*.025*shown;
        color+=vec3(glow);
    }
    float aa=max(.45,.65/scale);
    for(int i=0;i<6;i++) {
        vec4 r=Rects[i+1],state=States[i+1];
        float compact=i>=3?.8:1.0;
        vec2 center=vec2(r.x+(i>=3?18.0:28.0)*scale,r.y+r.w*.5+(-.7*state.x+1.1*state.y)*scale);
        vec2 q=(p-center)/(scale*compact*(1.0+.055*state.x));
        if(max(abs(q.x),abs(q.y))>13.0)continue;
        float d=menuIcon(q,i);
        float coverage=1.0-smoothstep(-aa,aa,d);
        float glow=exp(-max(d,0.0)*1.7)*state.x*.055;
        color+=vec3(glow)*shown;
        color=mix(color,vec3(.965,.974,.99),coverage*shown);
    }
    for(int i=0;i<8;i++) {
        vec4 r=Rects[9+i],state=States[9+i];if(r.z<.5)continue;
        vec2 center=vec2(r.x+22.0*scale,r.y+r.w*.5-.6*state.x*scale);
        vec2 q=(p-center)/(scale*.9*(1.0+.04*state.x));if(max(abs(q.x),abs(q.y))>13.0)continue;
        float d=menuIcon(q,int(state.w)-2);
        color=mix(color,vec3(.965,.974,.99),(1.0-smoothstep(-aa,aa,d))*shown);
    }
    fragColor=vec4(color,1.0);
}
