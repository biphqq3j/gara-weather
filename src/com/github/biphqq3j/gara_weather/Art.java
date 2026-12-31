package com.github.biphqq3j.gara_weather;

import android.graphics.*;

final class Art extends Brush {
    private final Nagi boy;
    Art(android.content.res.Resources resources){boy=new Nagi(resources);}
    private final Travel travel=new Travel();

    /** A neutral topic illustration, never a weather condition or a GPS/alert status. */
    void emptyIcon(int page,int color){
        begin(180,207,1);
        c.scale(aspect,1);
        if(page==Main.TIME){
            dot(0,0,34,color);dot(0,0,29,WHITE);
            line(0,-18,0,0,4,color);line(0,0,13,8,4,color);
            dot(0,0,4,color);
        }else if(page==Main.WARN){
            box(-26,-31,26,31,5,color);box(-22,-27,22,27,3,WHITE);
            for(int i=0;i<3;i++)line(-13,-15+i*15,i==2?5:13,-15+i*15,4,color);
        }else if(page==Main.QUAKE){
            line(-39,1,-24,1,4,color);line(-24,1,-15,-9,4,color);
            line(-15,-9,-6,24,4,color);line(-6,24,4,-29,4,color);
            line(4,-29,15,10,4,color);line(15,10,24,1,4,color);line(24,1,39,1,4,color);
        }else{
            cloud(0,-7,1.5f,color);
            if(page==Main.BOLT)poly(color,-4,10,11,10,1,21,12,21,-9,42,-3,27,-14,27);
            else for(int i=-1;i<=1;i++)line(3+i*18,15,-3+i*18,30,5,color);
        }
        end();
    }
    static int type(String sky){
        if(sky.contains("雪") || sky.contains("みぞれ"))return 3;
        if(sky.contains("雨"))return 2;
        if(sky.contains("曇") || sky.contains("くもり"))return 1;
        return 0;
    }
    void icon(float x,float y,String sky,boolean night){
        int type=type(sky);
        if(sky.isEmpty()){line(x-5,y,x+5,y,2,0xff79979a);return;}
        if(type==0){if(night)moon(x,y,13,0xff6979b9);else sun(x,y,11);return;}
        if(type==1)cloud(x,y+4,0.75f,0xff889eb0);
        else {
            cloud(x,y-2,0.72f,type==2?0xff5487ae:0xff8abdd5);
            for(int i=-1;i<=1;i++) if(type==2)line(x+i*8+1,y+8,x+i*8-1,y+13,2.8f,0xff399bf4);
            else star(x+i*9,y+10,4,0xff55abc4);
        }
    }
    void scene(String sky,int temp,boolean night,int mode,int region) {
        int kind=type(sky);
        boolean snow=kind==3, rain=kind==2, frost=snow || (!rain && temp<=3);
        int top=night?0xff293357:snow?0xffa6cde6:rain?0xff83bacf:kind==1?0xffb4d2da:0xff85d9ec;
        int low=night?0xff807caa:snow?0xffeef8fd:rain?0xffddebed:0xfffff6d5;
        p.setShader(new LinearGradient(0,0,0,272,top,low,Shader.TileMode.CLAMP));
        c.drawRect(0,0,360,296,p);p.setShader(null);
        c.save();c.clipRect(0,0,360,296);
        if(night){
            for(int i=0;i<23;i++)star((i*137)%358,39+(i*79)%175,1+i%2,0x99fff7bb);
            if(kind==0)moon(302,97,27,0xffffdf80);
        }else if(kind==0){
            dot(304,101,46,0x36fffee2);sun(304,101,25);
        }
        int col=night?0x22676fa4:0x73ffffff;
        cloud(27,51,1.14f,col);cloud(336,150,1.7f,col);
        cloud(198,105,1.1f,col);cloud(74,187,1.55f,0x25ffffff);
        if(kind==1)cloud(299,102,1.6f,night?0x805d7192:0xcaf7faf9);
        for(int i=0;i<45;i++){
            float x=(i*127+81)%366,y=39+(i*53)%212;
            if(y<80 && x>50 && x<310 || x<176 && y>83)continue;
            if(snow)dot(x,y,1.5f+i%3,0xeefeffff);
            if(rain)line(x,y,x-4,y+10,2,0x9bffffff);
        }
        if(mode==Theme.TRIP){
            travel.draw(c,aspect,region,kind,temp,night);
            c.restore();return;
        }
        oval(42,306,177,81,night?0xff525d82:snow?0xffbfd8ec:0xff9ecbc1);
        oval(327,281,188,85,night?0xff465777:snow?0xffd5e6f2:0xff89bfab);
        oval(149,324,211,88,night?0xff394563:snow?0xffeaf5f8:0xff77ac93);
        for(int i=0;i<6;i++){
            float x=new float[]{-10,14,135,157,334,355}[i], y=i<2?264:254-i%2*13;
            if(frost) {
                poly(0xff9abacd,x-16,y+12,x,y-45,x+16,y+12);
                poly(0xffffffff,x-13,y-2,x,y-45,x+13,y-2,x,y-8);
            }else{
                oval(x,y-5,15,25+i%2*8,night?0xff31405b:0xff609d85);
                line(x,y-13,x,y+18,2,night?0xff8483a1:0xff43816f);
                line(x,y-3,x+7,y-9,2,night?0xff8483a1:0xff43816f);
            }
        }
        int ground=night?0xff576386:frost?0xfff9fcff:rain?0xff99c7ae:0xffc1df8b;
        oval(185,333,295,84,ground);
        for(int i=0;i<38;i++){
            int x=(i*61+11)%360,y=262+(i*23)%32;
            if(frost || rain)oval(x,y,5+i%9,1.9f,0x83ffffff);
            else if(i%4==1)flower(x,y,night?0xffffdc95:i%3==0?0xffffa584:WHITE);
            else if(i%2==0){line(x,y,x-3,y-5,1.8f,0x79438068);line(x+1,y,x+3,y-4,2,0x79438068);}
        }
        if(mode==Theme.BOY){
            boy.draw(c,aspect,kind,temp,night);
            c.restore();return;
        }
        kitten(frost,rain,night);
        oval(259,269,74,10,0x34223b41);
        c.save();c.translate(255,187);c.scale(aspect,1);
        if(frost)kotatsu();
        else cat(rain,temp,night);
        c.restore();c.restore();
    }
    // A small calico companion follows the black cat through the seasons.
    private void kitten(boolean cold,boolean rain,boolean night){
        int ink=0xff563f46, ginger=0xffed9652;
        begin(144,255,1);c.scale(aspect,1);
        oval(-2,26,33,5,0x3320364b);
        arc(-15,22,-44,31,-37,6,8,ginger);arc(-37,6,-35,1,-31,3,8,WHITE);
        oval(0,15,19,13,0xffffe6c4);
        for(int i:new int[]{-1,1}){
            oval(i*10,23,7,4,WHITE);
            poly(i<0?ginger:CAT,i*21,1,i*20,-22,i*5,-10);
            poly(ROSE,i*18,-9,i*17,-17,i*10,-10);
        }
        box(-14,9,14,16,3,0xff16998c);
        dot(0,16,3,GOLD);
        oval(0,-1,22,16,WHITE);
        shape.reset();shape.moveTo(-22,0);shape.quadTo(-22,-15,-4,-17);shape.quadTo(-7,0,-22,0);fill(ginger);
        shape.reset();shape.moveTo(22,1);shape.quadTo(21,-16,7,-16);shape.quadTo(9,0,22,1);fill(CAT);
        for(int i:new int[]{-1,1}){
            if(cold || night)arc(i*5,1,i*10,6,i*14,0,1.8f,ink);
            else{oval(i*9,1,2.7f,3.1f,ink);dot(i*9-1,0,1,WHITE);}
            oval(i*15,6,3,1.6f,ROSE);
            line(i*18,4,i*25,3,1.1f,ink);line(i*18,7,i*24,9,1.1f,ink);
            arc(0,6,2*i,9,4*i,7,1.2f,ink);
        }
        poly(0xffa55958,-2,4,2,4,0,6);
        if(rain){
            oval(0,-12,26,5,0xffeda43c);box(-17,-23,17,-12,7,GOLD);dot(-7,-19,2,WHITE);
        }else if(cold){
            box(-19,-20,19,-10,5,RED);oval(0,-19,16,8,RED);dot(0,-28,5,WHITE);
            box(-21,-16,21,-10,3,0xffffb379);
        }
        end();
        if(cold || rain){
            for(int j=0;j<4;j++)paw(13+24*j,260+(j%2)*16,.66f,night?0xffb5c4e0:cold?0xff91b6d7:0xff478976);
        }else{
            arc(28,280,37,268,48,279,2,0xffdb5256);arc(48,279,62,292,73,272,2,0xffdb5256);
            dot(78,270,13,0xffdf5159);
            for(int i=-1;i<=1;i++)arc(68+i*3,265-i*3,78+i*4,266-i*3,83+i*3,280-i*3,2,0xffffa082);
            arc(70,279,75,281,84,272,2,0xffb83b51);
            paw(23,262,.66f,0xff679c75);
        }
    }
    private void head(boolean sleep,boolean hot) {
        shape.reset();shape.moveTo(-44,2);
        shape.quadTo(-45,-49,-40,-50);shape.quadTo(-36,-53,-15,-33);
        shape.quadTo(0,-36,15,-33);shape.quadTo(37,-53,40,-50);
        shape.quadTo(44,-47,44,2);shape.cubicTo(52,51,-52,51,-44,2);
        fill(CAT);
        for(int i:new int[]{-1,1}){
            poly(0xffb66a78,36*i,-40,37*i,-23,24*i,-30);
            if(sleep)arc(10*i,5,19*i,13,28*i,4,3,WHITE);
            else {
                oval(i*19,3,9.8f,12.7f,0xffffe1a0);
                oval(i*19-1.4f,3,6.1f,10.1f,0xff181928);
                dot(i*19-3.4f,-1.7f,2.7f,WHITE);dot(i*19+1,7,1.2f,WHITE);
            }
            oval(31*i,16,5.2f,2.6f,0xffd77d82);
            line(38*i,9,52*i,6,1.6f,CAT);line(39*i,14,51*i,17,1.6f,CAT);
        }
        if(hot)oval(0,22,4,5,ROSE);
        poly(ROSE,-4,12,4,12,0,16);
        arc(0,16,-3,22,-7,18,1.6f,WHITE);arc(0,16,3,22,7,18,1.6f,WHITE);
        arc(-15,-28,-11,-29,-7,-29,3,0xff404158);
    }
    private void cat(boolean rain,int temp,boolean night){
        boolean hot=temp>=28 && !rain;
        shape.reset();shape.moveTo(29,72);shape.cubicTo(88,81,88,18,69,29);shape.quadTo(62,32,66,42);stroke(12,CAT);
        arc(72,28,65,29,66,39,6,FUR);
        oval(4,51,34,32,CAT);oval(27,65,18,16,CAT);
        for(int i:new int[]{-1,1}){
            oval(16*i,68,11,16,FUR);oval(16*i-2,78,12,6,CAT);
            line(16*i-5,81,16*i-5,78,1.5f,0xff606076);
        }
        if(rain)line(-39,-72,-39,62,4,0xff986555);
        box(-31,26,32,42,8,RED);
        if(temp<14 || rain){
            poly(RED,18,37,46,42,58,57,38,61);
            line(40,46,33,52,4,0xffffae79);
        }
        dot(0,44,7,0xffed9632);dot(-1,43,6,GOLD);
        dot(-3,41,1.6f,WHITE);line(-2,46,2,46,1.5f,0xff8a483e);
        head(night && !rain,hot);
        if(!rain && !night){
            c.save();c.translate(-38,53);c.rotate(-18);
            oval(0,0,13,14,CAT);paw(0,0,1,ROSE);c.restore();
        }
        if(rain){
            oval(-38,54,9,8,FUR);arc(-39,61,-40,84,-54,68,4,0xff986555);
            c.save();c.translate(-4,-48);c.rotate(-9);
            line(0,-39,0,-48,4,CAT);
            shape.reset();shape.moveTo(-73,5);shape.cubicTo(-64,-55,56,-61,73,5);
            shape.quadTo(50,-7,26,5);shape.quadTo(0,-7,-26,5);shape.quadTo(-49,-7,-73,5);fill(0xffe65f59);
            shape.reset();shape.moveTo(-26,5);shape.quadTo(-23,-37,0,-42);
            shape.quadTo(23,-37,26,5);shape.quadTo(0,-7,-26,5);fill(0xffffae73);
            paw(-43,-16,.66f,WHITE);paw(43,-16,.66f,WHITE);paw(0,-17,.76f,WHITE);c.restore();
        }else if(hot){
            oval(0,-34,54,10,0xffdf963a);box(-27,-59,27,-36,10,0xffffcf61);
            box(-28,-44,28,-36,2,0xffe75948);flower(24,-42,WHITE);
        }else if(!night){
            star(57,-16,6,WHITE);star(69,-25,3,WHITE);
        }
    }
    private void kotatsu(){
        arc(41,72,88,95,84,50,9,CAT);arc(84,50,84,39,76,44,9,CAT);
        box(-76,78,76,87,4,0xff956044);
        poly(0xffec694c,-51,30,51,30,73,79,-73,79);
        for(int i=-2;i<=2;i++)line(i*21,37,i*26,77,7,0xffff9872);
        line(-57,52,57,52,6,0xffff9872);line(-65,69,65,69,6,0xffff9872);
        box(-63,24,63,14+24,4,0xffa45e3f);box(-64,20,64,32,4,0xffe09a5e);
        c.save();c.translate(4,-3);c.rotate(5);head(true,false);c.restore();
        oval(-21,30,13,7,FUR);oval(19,31,13,7,FUR);
        oval(-52,15,12,10,0xffff9b25);oval(-55,10,4,2,0xffffd357);
        oval(-49,5,6,2.6f,0xff60985a);paw(0,57,1,WHITE);
    }
}
