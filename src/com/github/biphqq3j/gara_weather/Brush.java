package com.github.biphqq3j.gara_weather;

import android.graphics.*;

// Original vector illustrations. Coordinates are in the 360 x 640 design grid.
abstract class Brush {
    static final int CAT=0xff23243a,FUR=0xff33344b,ROSE=0xffff9991,
        GOLD=0xffffcf50,RED=0xffe85143,WHITE=0xfffffcf0,SKY=0xff72c7d9;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    Canvas c;
    float aspect=1;
    final Path shape=new Path();
    void oval(float x,float y,float rx,float ry,int color){
        p.setColor(color);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);
    }
    void dot(float x,float y,float r,int color){oval(x,y,r,r,color);}
    void box(float l,float t,float r,float b,float rad,int color){
        p.setColor(color);c.drawRoundRect(l,t,r,b,rad,rad,p);
    }
    void line(float x,float y,float a,float b,float w,int color){
        p.setColor(color);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,a,b,p);
    }
    void arc(float x,float y,float u,float v,float a,float b,float w,int color){
        shape.reset();shape.moveTo(x,y);shape.quadTo(u,v,a,b);stroke(w,color);
    }
    void stroke(float w,int color){
        p.setStrokeWidth(w);p.setStyle(Paint.Style.STROKE);p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);c.drawPath(shape,p);p.setStyle(Paint.Style.FILL);
    }
    void fill(int color){p.setColor(color);c.drawPath(shape,p);}
    void poly(int color,float... q){
        shape.reset();shape.moveTo(q[0],q[1]);for(int i=2;i<q.length;i+=2)shape.lineTo(q[i],q[i+1]);
        shape.close();fill(color);
    }
    void paw(float x,float y,float size,int color){
        c.save();c.translate(x,y);c.scale(size,size);c.rotate(-14);
        oval(0,3,6,4,color);dot(0,0,3.5f,color);
        oval(-7,-3,2,2.7f,color);oval(7,-3,2,2.7f,color);
        oval(-2.6f,-6,2,2.7f,color);oval(2.6f,-6,2,2.7f,color);c.restore();
    }
    void sun(float x,float y,float r){
        c.save();c.translate(x,y);c.scale(r/16,r/16);
        for(int i=0;i<10;i++){line(0,-18,0,-22,3,0xffffac39);c.rotate(36);}
        dot(0,0,15,0xffffb134);dot(-1,-1,13.5f,GOLD);
        arc(-10,-4,-9,-8,-5,-9,2,0xffffefac);c.restore();
    }
    void moon(float x,float y,float r,int color){
        c.save();c.translate(x,y);c.scale(r/16,r/16);
        shape.reset();shape.moveTo(6,-15);shape.cubicTo(-17,-22,-24,11,-4,15);
        shape.quadTo(12,19,16,4);shape.cubicTo(-1,11,-7,-11,6,-15);fill(color);c.restore();
    }
    void cloud(float x,float y,float size,int color){
        c.save();c.translate(x,y);c.scale(size,size);
        dot(-13,0,9,color);dot(-2,-6,15,color);dot(13,-1,10,color);
        box(-14,-1,14,9,3,color);c.restore();
    }
    void star(float x,float y,float r,int color){
        poly(color,x-r,y,x-r*.25f,y-r*.25f,x,y-r*1.4f,x+r*.25f,y-r*.25f,x+r,y,x+r*.25f,y+r*.25f,x,y+r*1.4f,x-r*.25f,y+r*.25f);
    }
    void flower(float x,float y,int color){
        c.save();c.translate(x,y);
        for(int j=0;j<5;j++){oval(0,-3,2,2.7f,color);c.rotate(72);}
        dot(0,0,2.2f,0xffffb329);c.restore();
    }

    void begin(float x,float y,float scale){
        c.save();c.translate(x,y);c.scale(scale,scale);
    }
    void end(){c.restore();}
    void gradient(float y,float bottom,int top,int low){
        p.setShader(new LinearGradient(0,y,0,bottom,top,low,Shader.TileMode.CLAMP));
    }
    void solid(){p.setShader(null);}
    void fivePoint(float x,float y,float r,int color){
        shape.reset();
        for(int i=0;i<10;i++){
            double a=i*Math.PI/5;
            float d=i%2==0?r:r*.47f;
            float xx=x+d*(float)Math.sin(a), yy=y-d*(float)Math.cos(a);
            if(i==0)shape.moveTo(xx,yy);else shape.lineTo(xx,yy);
        }
        shape.close();fill(color);
    }
    void emblem(int mode,float x,float y,float size,int color){
        if(mode==Theme.CAT){paw(x,y,size,color);return;}
        if(mode==Theme.BOY){fivePoint(x,y,size*11,color);return;}
        begin(x,y,size);
        // A teardrop map pin with a hollow centre.
        shape.reset();shape.moveTo(0,10);shape.cubicTo(-21,-13,21,-13,0,10);stroke(2.6f,color);
        dot(0,-3,2.6f,color);end();
    }
}
