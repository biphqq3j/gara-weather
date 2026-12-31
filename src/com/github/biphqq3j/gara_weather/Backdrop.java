package com.github.biphqq3j.gara_weather;

import android.graphics.*;
import java.util.ArrayList;

/** The background is purely graphical. Text is always laid out separately by Screen. */
final class Backdrop {
    private final ArrayList<Runnable> commands=new ArrayList<>();
    private final Art art;
    Backdrop(android.content.res.Resources resources){art=new Art(resources);}
    void emptyIcon(int page,int color){commands.add(()->art.emptyIcon(page,color));}
    void clear(){commands.clear();}
    void draw(Canvas canvas,float sx,float sy){
        canvas.save();
        canvas.scale(sx,sy);
        art.c=canvas;
        art.aspect=sy/sx;
        for(Runnable command:commands)command.run();
        art.c=null;
        canvas.restore();
    }
    void line(float x,float y,float a,float b,float w,int color){
        commands.add(()->art.line(x,y,a,b,w,color));
    }
    void box(float x,float y,float a,float b,float r,int color){
        commands.add(()->art.box(x,y,a,b,r,color));
    }
    void dot(float x,float y,float r,int color){commands.add(()->art.dot(x,y,r,color));}
    void emblem(int mode,float x,float y,float r,int color){commands.add(()->art.emblem(mode,x,y,r,color));}
    void icon(float x,float y,String sky,boolean night){commands.add(()->art.icon(x,y,sky,night));}
    void scene(String sky,int temp,boolean night,int mode,int region){
        commands.add(()->art.scene(sky,temp,night,mode,region));
    }
    void map(Bitmap image,int z,RectF bounds){
        commands.add(()->art.c.drawBitmap(image,new Rect(z,z,640-z,640-z),bounds,new Paint(Paint.FILTER_BITMAP_FLAG)));
    }
}
