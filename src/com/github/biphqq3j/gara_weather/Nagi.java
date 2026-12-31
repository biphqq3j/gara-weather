package com.github.biphqq3j.gara_weather;

import android.content.res.Resources;
import android.graphics.*;

/** Six cells in reading order. Decode at half size only when the mode is used. */
final class Nagi extends Brush {
    private final Resources resources;
    private final Paint portrait=new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private Bitmap sheet;
    private final Rect source=new Rect();
    private final RectF target=new RectF();

    Nagi(Resources resources){this.resources=resources;}

    void draw(Canvas canvas,float aspect,int kind,int temp,boolean night){
        if(sheet==null){
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inSampleSize=2;
            sheet=BitmapFactory.decodeResource(resources,R.drawable.nagi,options);
        }
        if(sheet==null)return;
        c=canvas;
        int cell=Theme.outfit(kind,temp,night);
        int w=sheet.getWidth()/3,h=sheet.getHeight()/2;
        int x=cell%3*w,y=cell/3*h;
        source.set(x+4,y+1,x+w-4,y+h-4);
        // Keep the portrait clear of both the forecast column and the location heading.
        float width=Math.min(184,210*aspect);
        target.set(359-width,300-width/aspect,359,300);
        if(cell==1){
            box(0,238,360,250,0,WHITE);
            for(int i=0;i<18;i++)box(i*20,240,i*20+19,248,0,0xff60a3d5);
            gradient(248,296,0xff1eadd6,0xff96f6f3);box(0,248,360,296,0,SKY);solid();
            for(int i=0;i<25;i++)oval((i*43)%360,252+i*13%43,4+i%10,1.4f,0x99ffffff);
            for(int i=0;i<2;i++){
                int left=35+43*i;
                arc(left,276,left-8,218,left+17,240,6,0xff6581a2);
                arc(left-1,274,left-9,216,left+16,238,3,WHITE);
            }
        }
        if(cell==3)penguin();
        if(cell==4){
            begin(142,264,.78f);
            line(0,0,-18,42,5,CAT);line(0,0,18,42,5,CAT);
            c.rotate(-32);box(-31,-10,37,10,3,0xff314864);box(27,-13,40,13,2,GOLD);
            box(-39,-5,-28,5,1,CAT);line(-21,-5,19,-5,2,SKY);end();
        }
        c.drawBitmap(sheet,source,target,portrait);
        c=null;
    }
    private void penguin(){
        begin(139,269,.78f);
        oval(0,25,28,4,0x3383aed6);
        for(int i:new int[]{-1,1}){
            line(i*15,-2,i*27,8,8,0xff293f67);oval(i*10,23,9,4,0xffffa53e);
        }
        oval(0,-1,22,26,0xff293f67);oval(0,7,17,16,WHITE);
        for(int i:new int[]{-1,1}){
            dot(i*7,-8,9,WHITE);dot(i*7,-8,2.8f,CAT);
        }
        poly(0xffffac32,-6,-3,0,-6,6,-3,0,1);
        line(-17,4,17,4,6,RED);line(9,5,14,15,6,RED);end();
    }
}
