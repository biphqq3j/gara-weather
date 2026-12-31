package com.github.biphqq3j.gara_weather;

import android.graphics.Canvas;

/** Postcard landmarks. The caption is a native label supplied by Screen. */
final class Travel extends Brush {
    private static final int INK=0xff334256,TILE=0xff35616a,CEDAR=0xff9e4932,
        WOOD=0xff784535,PEARL=0xffffefd0,SEA=0xff47b9c9,VERMILION=0xffdf4530;
    private int glass,green,roof,water;
    private boolean snow,night;
    void draw(Canvas canvas,float aspect,int region,int kind,int temp,boolean dark){
        c=canvas;
        snow=kind==3;night=dark;
        boolean beach=!night && temp>=28 && kind<2;
        glass=night?0xffffcc68:0xff497497;
        green=snow?0xff95b8ca:night?0xff2d526a:0xff479681;
        roof=snow?0xff8baac5:TILE;
        water=night?0xff315486:snow?0xff96cde1:SEA;
        oval(163,306,238,73,night?0xff535786:snow?0xffc3dcec:0xff99c5ad);
        oval(325,283,174,98,night?0xff505583:snow?0xffdaedf6:0xff83bda9);
        boolean shore=beach || waterfront(region);
        if(shore){
            box(0,239,360,296,0,water);
            for(int i=0;i<27;i++)oval(i*109%360,244+i*23%54,4+i%12,1.3f,0x71ffffff);
        }else{
            oval(192,333,296,104,night?0xff39466c:kind==2?0xff82b7a1:0xffa8d082);
            shape.reset();shape.moveTo(224,240);shape.quadTo(275,268,181,298);
            shape.lineTo(290,298);shape.quadTo(300,265,253,240);fill(night?0xff867da4:0xfff9dcab);
            for(int i=0;i<34;i++){
                int x=17+i*83%352,y=254+i*37%41;
                if(x<190 || x>290)line(x,y,x-3,y-5,2,green);
            }
        }
        begin(262,241,.86f);
        c.scale(Math.min(1,aspect/.89f),1);
        for(int i=0;i<13;i++){
            float x=-91+i*16;
            dot(x,-11,12+i*11%20,green);
            if(snow)oval(x,-22-i*11%20,12,5,WHITE);
        }
        oval(6,0,113,8,green);
        sight(region);
        end();
        if(snow)festival();
        else if(beach)swimming();
        else if(kind==2)wet();
        else{
            if(region==29)deer();
            else if(region==15)sail(235,268,true);
            else if(shore && region!=36 && region!=35 && region!=42 && region!=5)sail(212,270,false);
            else if(!shore && region!=31)flowers();
            if(night)lanterns();
            else if(region!=31 && region!=36){
                for(int i=0;i<9;i++){
                    int x=298+i*9,y=289-i*3;
                    dot(x,y,10,green);flower(x,y-7,i%2==1?WHITE:0xfffea290);
                }
            }
        }
        c=null;
    }
    private static boolean waterfront(int id){
        switch(id){
            case 4:case 5:case 12:case 13:case 14:case 15:case 18:case 19:case 24:case 25:
            case 34:case 35:case 36:case 37:case 39:case 40:case 42:case 45:case 46:
                return true;
            default:return false;
        }
    }
    private void flowers(){
        for(int i=0;i<4;i++){
            int x=191+i*14,y=280-i%2*12;
            line(x-3,y,x-5,y+10,2,green);
            flower(x-3,y,i%2==0?0xffff8765:WHITE);
        }
    }
    private void sight(int id){
        switch(id){
            case 1: clock();break;
            case 2:case 7:case 20:case 23:case 27:case 28:case 41:case 43:castle(id);break;
            case 3:case 8:case 16:case 19:case 22:case 46:mountains(id);break;
            case 4: islands();break;
            case 5: mountains(16);oval(0,-16,101,29,water);sail(24,-5,false);break;
            case 6:case 10:case 33:case 38:case 44: inns(id);break;
            case 9:case 30:falls(id==30);break;
            case 11: towerBell();break;
            case 12: lighthouse();break;
            case 13: tower();break;
            case 14: skyline();wheel(-44,-60,42);break;
            case 15:islands();break;
            case 17: pine(30,-36,1.3f);lantern(-45,2);break;
            case 18:case 24:case 39:case 45:cliffs(id);break;
            case 21:hut(-44,0,.73f);hut(31,4,1);break;
            case 25:case 34: gate(id==34);break;
            case 26:case 29:pagoda(0,0,1);break;
            case 31:dunes();break;
            case 32: shrine();break;
            case 35:case 37:case 42:bridge(id);break;
            case 36:bridge(37);whirl();break;
            case 40:skyline();spire();break;
            case 47:palace();break;
            default:mountains(22);pagoda(48,0,.77f);
        }
    }
    private void windows(int x,int y,int n,int step){
        for(int i=0;i<n;i++)box(x+i*step,y,x+i*step+step*.57f,y+9,1,glass);
    }
    private void eaves(float x,float y,float w,float h,int color){
        shape.reset();shape.moveTo(x-w,y);shape.quadTo(x-w*.54f,y-3,x-w*.34f,y-h);
        shape.lineTo(x+w*.34f,y-h);shape.quadTo(x+w*.54f,y-3,x+w,y);
        shape.quadTo(x,y+11,x-w,y);fill(color);
        arc(x-w,y,x,y+10,x+w,y,snow?5:2,snow?WHITE:0xff699899);
    }
    private void clock(){
        box(-73,-56,73,0,0,PEARL);box(-65,-66,65,-42,1,0xffdd5643);
        poly(0xffc34333,-82,-49,-61,-82,60,-82,82,-49);
        line(-81,-49,81,-49,5,WHITE);windows(-66,-40,9,16);windows(-66,-21,9,16);
        box(-26,-104,26,1,0,WHITE);poly(WHITE,-31,-54,0,-85,31,-54);
        for(int i=0;i<4;i++)line(i*11-16,-51,i*11-16,-73,4,WOOD);
        line(0,-141,0,-172,3,INK);dot(0,-160,4,GOLD);
        poly(VERMILION,-36,-104,-14,-128,0,-154,14,-128,36,-104);
        line(-36,-104,36,-104,4,WHITE);
        dot(0,-89,16,INK);dot(0,-89,13,PEARL);
        line(0,-89,0,-100,2.7f,INK);line(0,-89,9,-86,3,INK);
        box(-10,-28,10,0,1,WOOD);poly(VERMILION,-25,-29,0,-47,25,-29);
        for(int i=-1;i<=1;i+=2)line(i*19,-29,i*19,0,4,WOOD);
    }
    private void castle(int id){
        boolean black=id==20 || id==43;
        int tiles=id==2 || id==7?0xffac4940:id==23 || id==27?0xff328f83:roof;
        poly(0xff677383,-85,1,-63,-36,63,-36,85,1);
        for(int j=0;j<3;j++)for(int i=0;i<8;i++)box(i*17-68+j*2,-10-j*10,i*17-53+j*2,-2-j*10,2,0xff89929a);
        int floors=id==2?3:id==28 || id==27?5:4;
        for(int i=0;i<floors;i++){
            int y=-33-23*i,w=60-9*i;
            box(-w,y-23,w,y,0,black?INK:WHITE);
            for(int x=0;x<w-5;x+=15)for(int d:new int[]{-1,1})
                box(x*d-3,y-16,x*d+3,y-5,0,black?PEARL:glass);
            eaves(0,y-24,w+17,i==floors-1?21:14,tiles);
            if(i%2==0){
                poly(black?INK:PEARL,-20,y-19,0,y-40,20,y-19);
                line(-23,y-20,0,y-41,4,tiles);line(0,y-41,23,y-20,4,tiles);
            }
        }
        for(int d:new int[]{-1,1})arc(12*d,-52-floors*23,19*d,-51-floors*23,19*d,-61-floors*23,4,GOLD);
        if(id==28 || id==20){
            box(-95,-42,-47,0,0,WHITE);windows(-89,-30,3,14);eaves(-72,-44,33,16,tiles);
        }
    }
    private void mountains(int id){
        if(id==8){
            poly(0xff448578,-113,3,-56,-97,-28,-121,0,-99,30,-130,63,-97,113,2);
            poly(0xff69ad89,-113,3,-28,-121,-40,-42,30,-130,-15,3);
            cloud(-44,-32,1,0x82ffffff);return;
        }
        if(id==16){
            for(int i=-1;i<=1;i++){
                begin(i*57,-5,i==0?1:.76f);poly(0xff617fa8,-73,0,1,-150,78,0);
                poly(WHITE,-42,-86,1,-150,43,-82,13,-100,3,-81,-6,-105);end();
            }
        }else{
            int blue=night?0xff364478:id==46?0xff867584:0xff477eb5;
            shape.reset();shape.moveTo(-116,2);shape.quadTo(-36,-68,-17,-132);
            shape.lineTo(13,-132);shape.quadTo(44,-63,115,2);fill(blue);
            if(id==46){
                for(int i=0;i<5;i++)dot(i*11,-135-i*7,10+i,0xffc0c0cb);
            }else if(id==3){
                poly(WHITE,-28,-102,-16,-132,14,-132,33,-89,6,-110,-13,-100);
                pine(73,-4,.78f);
            }else poly(WHITE,-44,-78,-16,-133,14,-133,46,-76,20,-98,25,-83,6,-103,-6,-78,-7,-104,-23,-91,-22,-104);
            poly(0x44aeefff,-105,-1,-8,-100,-31,-34,0,-61,-26,-2);
        }
        cloud(-59,-61,.87f,0x93ffffff);cloud(59,-36,1.4f,0x98ffffff);
        if(id==22)for(int i=0;i<4;i++)arc(-92,-21+i*10,6,-57+i*10,99,-12+i*10,11,i%2==0?0xff4f9056:0xffa4ce4f);
    }
    private void islands(){
        for(int i=-1;i<=1;i++){
            begin(58*i,i==0?-20:0,i==0?1:.73f);
            oval(0,-7,44,19,0xffdbb683);oval(5,4,8,14,water);oval(0,-20,41,12,green);
            pine(1,-18,.67f);end();
        }
    }
    private void pine(int x,int y,float scale){
        begin(x,y,scale);
        arc(0,0,15,-25,0,-78,7,WOOD);
        for(int i=0;i<4;i++){
            int dx=(i%2==0?1:-1)*(27-3*i);
            line(6,-21-i*12,dx,-30-i*12,5,WOOD);
            oval(dx,-34-i*12,23,11,green);
            if(snow)oval(dx,-40-i*12,21,6,WHITE);
        }
        oval(0,-76,27,11,green);end();
    }
    private void lantern(int x,int y){
        begin(x,y,1);
        for(int i:new int[]{-1,1})line(i*8,-40,i*30,0,10,INK);
        box(-31,-49,31,-39,2,INK);box(-15,-74,15,-49,0,PEARL);windows(-11,-68,2,13);
        eaves(0,-74,38,19,INK);dot(0,-99,7,INK);end();
    }
    private void inns(int id){
        for(int i=-1;i<=1;i++){
            int n=i==0?4:2;
            begin(i*63,0,1);
            for(int j=0;j<n;j++){
                int y=-30*j;
                box(-30,y-30,31,y,0,id==33?WHITE:WOOD);windows(-25,y-20,5,11);
                line(-27,y-8,28,y-8,3,CEDAR);eaves(0,y-31,39,13,roof);
            }
            end();
        }
        if(id==38){box(-12,-141,12,-116,1,CEDAR);eaves(0,-140,27,15,roof);dot(0,-158,4,GOLD);}
        if(id==6 || id==38)for(int i=-3;i<=3;i++){
            int x=i*25;line(x,-43,x,-29,2,INK);oval(x,-27,6,8,RED);dot(x,-27,4,GOLD);
        }
        if(id==10 || id==44)for(int i=-1;i<=1;i++){
            arc(i*52,-9,i*52-24,-35,i*52,-59,11,0xc5ffffff);
            arc(i*52,-59,i*52+21,-78,i*52,-95,10,0xaaffffff);
        }
        if(id==10)for(int i=0;i<4;i++)line(i*28-74,5,i*21-60,-28,5,WOOD);
    }
    private void falls(boolean temple){
        box(-87,-132,78,0,18,0xff648384);
        for(int i=0;i<10;i++)dot(-80+17*i,-127,14+i%4*3,green);
        for(int i=0;i<8;i++)line(i*5-41,-127,i*6-47,0,7,i%2==0?WHITE:0xffa0e8ff);
        cloud(-22,-7,1.3f,WHITE);
        if(temple)pagoda(43,3,.8f);
    }
    private void towerBell(){
        box(-78,-49,76,0,0,PEARL);windows(-70,-25,10,14);eaves(0,-50,89,28,INK);
        for(int i=0;i<3;i++){
            int y=-i*44;
            box(-24,y-40,24,y,0,WOOD);box(-16,y-34,16,y-6,0,INK);
            eaves(0,y-42,35,12,WOOD);
        }
        dot(0,-111,10,GOLD);
    }
    private void lighthouse(){
        poly(WHITE,-37,0,-19,-101,19,-101,37,0);
        for(int i=0;i<3;i++)box(-5,-30*i-24,5,-30*i-11,2,glass);
        box(-28,-105,28,-96,2,INK);box(-17,-129,17,-104,1,WHITE);windows(-13,-122,3,10);
        poly(INK,-24,-129,0,-146,24,-129);line(0,-141,0,-160,3,INK);
    }
    private void skyline(){
        for(int i=0;i<9;i++){
            int x=i*21-92,h=24+(i*73)%53;
            box(x,-h,x+20,2,0,i%2==0?0xff739eb7:0xff9ab9c8);
            for(int j=0;j<h-16;j+=18)windows(x+3,j-h+6,2,8);
        }
    }
    private void tower(){
        skyline();line(0,-119,0,-179,4,RED);
        for(int j=0;j<3;j++)line(0,-132-j*17,0,-139-j*17,4,WHITE);
        for(int d:new int[]{-1,1}){
            arc(59*d,0,13*d,-44,6*d,-125,11,VERMILION);
            line(d*40,-24,d*34,-34,11,WHITE);
        }
        for(int j=0;j<5;j++){
            int w=42-j*8,y=-20-j*20;
            for(int d:new int[]{-1,1})line(d*w,y,-d*(w-8),y-21,4,j==2?WHITE:VERMILION);
        }
        arc(-53,-4,0,-83,53,-4,8,VERMILION);
        box(-32,-66,32,-49,3,WHITE);box(-31,-62,31,-54,0,glass);
        box(-14,-128,14,-116,2,WHITE);box(-12,-126,12,-120,1,glass);
        dot(0,-180,4,GOLD);
    }
    private void spire(){
        line(0,-126,0,-172,3,INK);poly(0xff406687,-21,2,-18,-143,19,-143,24,2);
        poly(0xff89cee8,-21,0,-18,-143,3,-134,0,1);
        for(int j=0;j<6;j++)line(-18,-134+j*22,16,-116+j*22,1,WHITE);
        box(-20,-117,21,-107,1,PEARL);
    }
    private void wheel(int x,int y,int radius){
        begin(x,y,1);dot(0,0,radius+2,RED);dot(0,0,radius-2,0xffa4e1ee);
        for(int i=0;i<14;i++){line(0,0,radius,0,2,WHITE);dot(radius,0,5,i%2==0?RED:GOLD);c.rotate(360f/14);}
        end();for(int d:new int[]{-1,1})line(x,y,x+d*22,0,6,INK);
        dot(x,y,9,RED);
        box(34,-125,68,0,0,0xff6d8daa);windows(38,-117,3,10);
    }
    private void cliffs(int id){
        int rock=0xff6f686c;
        if(id==24){
            poly(rock,-89,1,-67,-66,-47,-86,-22,-66,5,1);poly(rock,29,1,51,-40,68,-38,86,1);
            arc(-44,-62,7,-21,50,-36,5,PEARL);
            line(-53,-79,-53,-96,4,INK);line(-62,-93,-45,-93,3,INK);
        }else{
            if(id==45){
                oval(10,-10,99,22,0xffd2b17a);oval(11,-22,82,22,green);
                for(int x:new int[]{-47,34,71}){
                    int y=x==34?-114:-85;
                    arc(x,-20,x-15,y+34,x,y,6,WOOD);
                    for(int i=-2;i<=2;i++)arc(x,y,x+i*8,y-24,x+i*16,y+5,7,green);
                }
            }else{
                for(int i=0;i<8;i++){
                    int x=i*25-100,y=-26-i*37%58;
                    poly(i%2==0?rock:INK,x,3,x+5,y,x+25,y-6,x+30,4);
                    poly(0xff9f9a96,x+5,y,x+17,y-9,x+25,y-6,x+13,y+6);
                    line(x+13,y+7,x+10,-3,4,0xff81838e);
                }
                if(id==39)pine(45,-72,.9f);
                for(int i=0;i<8;i++)oval(-82+i*25,i%2*3,14,3,WHITE);
            }
        }
    }
    private void hut(int x,int y,float scale){
        begin(x,y,scale);
        box(-48,-63,48,0,0,WOOD);windows(-41,-27,6,15);windows(-41,-53,6,15);
        poly(CEDAR,-55,-59,0,-148,55,-59);windows(-18,-87,3,14);
        for(int i:new int[]{-1,1})line(0,-145,i*64,-48,16,snow?WHITE:0xffb18259);
        end();
    }
    private void gate(boolean side){
        oval(2,-9,104,23,water);
        for(int i:new int[]{-1,1}){
            line(42*i,1,38*i,-102,15,VERMILION);line(42*i,0,42*i,-11,15,INK);
            if(side){line(i*62,0,i*55,-54,8,VERMILION);line(i*32,-47,i*70,-47,6,VERMILION);}
        }
        line(-68,-77,68,-77,10,VERMILION);line(0,-106,0,-79,10,VERMILION);
        arc(-89,-109,0,-96,89,-109,12,VERMILION);arc(-92,-118,0,-101,92,-118,8,INK);
        box(-7,-101,7,-80,0,GOLD);box(-5,-99,5,-81,0,INK);
    }
    private void pagoda(int x,int y,float scale){
        begin(x,y,scale);
        line(0,-126,0,-178,3,INK);
        for(int i=0;i<7;i++)dot(0,-134-i*5,4,GOLD);
        for(int i=0;i<5;i++){
            int w=39-i*5,t=-i*24;
            box(-w,t-23,w,t,0,CEDAR);
            for(int j=-2;j<=2;j++)box(j*w*.36f-2,t-19,j*w*.36f+2,t-6,0,PEARL);
            eaves(0,t-22,w+23,17,roof);
        }
        end();
    }
    private void dunes(){
        oval(0,43,141,117,0xffd99756);oval(68,48,165,104,0xffffdd96);
        for(int i=0;i<3;i++)arc(-67,17+i*13,-18,-34+i*6,118,-42+i*8,3,0xfff1b973);
        for(int i=0;i<6;i++)oval(65-i*13,-18+i*i*2,3+i*.42f,2+i*.45f,0xffd8a169);
    }
    private void shrine(){
        box(-63,-73,63,0,1,WOOD);box(-27,-63,27,0,0,INK);
        poly(0xff905a3a,-82,-68,0,-135,82,-68);
        for(int i:new int[]{-1,1})line(i*91,-66,-i*24,-157,9,INK);
        arc(-60,-58,0,-25,60,-58,16,0xffd4a552);
        for(int i=-1;i<=1;i++)line(i*29,-44,i*29,-23,12,0xffc59a56);
    }
    private void palace(){
        box(-79,-57,79,0,0,VERMILION);box(-58,-94,58,-50,0,VERMILION);
        eaves(0,-95,82,25,CEDAR);windows(-49,-82,8,13);eaves(0,-57,101,20,0xffda572e);
        for(int i=-3;i<=3;i++)line(i*22,-48,i*22,-4,6,GOLD);
        box(-17,-44,17,0,0,INK);arc(-40,-54,0,-91,40,-54,8,GOLD);
        for(int i=0;i<3;i++)line(-80-i*6,i*5,80+i*6,i*5,5,PEARL);
    }
    private void bridge(int id){
        if(id==37){
            for(int i:new int[]{-1,1}){
                line(i*62,-108,i*62,0,9,PEARL);
                arc(i*62,-100,i*90,-61,i*115,-48,3,WHITE);
            }
            arc(-62,-100,0,8,62,-100,3,WHITE);
            for(int i=-5;i<=5;i++)line(i*11,-38,i*11,-46-i*i*1.7f,2,WHITE);
            line(-120,-37,120,-37,9,PEARL);
        }else{
            int step=id==42?95:64;
            for(int i=0;i<(id==42?2:3);i++){
                int x=-96+i*step;
                arc(x,-4,x+step/2,-108,x+step,-4,15,id==42?INK:WOOD);
                arc(x,-16,x+step/2,-120,x+step,-16,4,PEARL);
                arc(x,3,x+step/2,77,x+step,3,7,0x55753532);
            }
        }
    }
    private void whirl(){
        for(int i=0;i<5;i++){
            oval(0,24,93-i*17,27-i*5,WHITE);
            oval(3,23,87-i*17,24-i*5,0xff3681bc);
        }
    }
    private void sail(int x,int y,boolean tub){
        begin(x,y,1);
        if(tub){
            line(-23,-22,41,10,4,WOOD);oval(0,-5,32,14,WOOD);
            arc(-29,-5,0,12,29,-5,6,0xffce8a45);
        }else{
            poly(VERMILION,-22,-3,22,-3,14,5,-15,5);line(0,-37,0,-4,2,WOOD);
            poly(WHITE,-2,-36,-2,-6,-21,-6);poly(GOLD,3,-29,16,-7,3,-7);
        }
        end();
    }
    private void deer(){
        begin(218,255,.74f);
        for(int i:new int[]{-1,1}){
            line(i*12,-29,i*24,-55,5,WOOD);line(i*19,-43,i*31,-46,4,WOOD);
            oval(i*23,-20,12,7,0xffa25d38);
        }
        oval(0,33,22,19,0xffac673e);oval(0,-1,24,27,0xffc4844b);
        for(int i:new int[]{-1,1})dot(i*11,-3,4,INK);
        oval(0,12,14,10,PEARL);oval(0,8,5,4,INK);end();
    }
    private void lanterns(){
        arc(0,232,83,253,164,209,2,INK);
        for(int i=0;i<8;i++){
            float x=8+i*19,y=239+(.24f*x-.00235f*x*x);
            dot(x,y,10,0x45ffca64);dot(x,y,5,i%2==0?GOLD:WHITE);
        }
    }
    private void festival(){
        oval(182,318,258,69,0xfff9fcff);
        lanterns();
        for(int i=0;i<5;i++){
            int x=265+i*20,y=273-i*13%22;
            box(x,y,x+17,y+30,4,0xffbfdeee);oval(x+8,y,8,4,WHITE);
            oval(x+8,y+9,5,6,i%2==0?GOLD:0xfff8957a);
        }
        begin(218,251,1);oval(0,33,31,6,0xffc9e4f3);
        for(int i:new int[]{-1,1})line(i*14,14,i*34,0,3,WOOD);
        dot(0,12,25,0xffb4cfe5);dot(-1,11,24,WHITE);dot(0,12,3,INK);dot(0,24,3,INK);
        box(-20,-7,20,4,5,RED);box(9,0,17,18,3,RED);
        dot(0,-19,20,0xffb4cfe5);dot(-1,-20,19,WHITE);
        for(int i:new int[]{-1,1}){dot(i*8,-19,2.7f,INK);oval(i*12,-12,4,2,ROSE);}
        poly(0xffff8934,0,-16,0,-10,-12,-11);box(-15,-41,15,-32,4,SEA);box(-10,-48,10,-39,4,SEA);dot(0,-49,5,GOLD);end();
    }
    private void swimming(){
        oval(46,304,210,35,0xffffde9e);oval(333,303,81,41,0xffffe1a9);
        begin(302,265,1);c.rotate(13);
        line(0,-51,0,20,4,WOOD);
        for(int i=0;i<5;i++){
            shape.reset();shape.moveTo(0,-65);shape.quadTo((i-2)*20,-59,i*18-45,-38);
            shape.quadTo(i*18-36,-31,i*18-27,-38);shape.quadTo((i-1)*19,-59,0,-65);
            fill(i%2==0?RED:WHITE);
        }
        end();begin(222,265,1);
        for(int i:new int[]{-1,1})line(11*i,-5,25*i,-13,7,0xffc0794f);
        oval(0,0,29,10,0xffec6939);oval(0,-2,19,6,GOLD);dot(0,-17,13,0xffc0794f);
        oval(0,-24,14,9,SEA);box(-13,-22,13,-15,3,INK);
        for(int i:new int[]{-1,1})oval(6*i,-19,4,2,0xff96f0fa);
        arc(-4,-12,0,-8,4,-12,2,WHITE);end();
        for(int i=0;i<4;i++)oval(195+i*18,275+i%2*4,11,2,WHITE);
        dot(325,281,13,WHITE);arc(318,274,335,278,326,290,7,RED);
    }
    private void wet(){
        for(int i=0;i<3;i++){
            int x=208+51*i,y=278-i%2*13;
            arc(x,y-26,x,y+17,x+10,y+5,3,WOOD);
            int color=i==0?RED:i==1?GOLD:0xff8862bb;
            shape.reset();shape.moveTo(x-26,y-10);shape.quadTo(x,y-56,x+26,y-10);fill(color);
            for(int j=-1;j<=1;j++)dot(x+11*j,y-16,2,WHITE);
        }
    }
}
