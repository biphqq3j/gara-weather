package com.github.biphqq3j.gara_weather;

/** Local appearance settings only. Samples never enter the forecast or its cache. */
final class Theme {
    static final int CAT=0, TRIP=1, BOY=2;
    static final int[] ACCENT={0xff087a77,0xffa34523,0xff484998};
    static final int[] TINT={0xffd9f3ed,0xffffead3,0xffe6e6ff};
    // The six cells of drawable-nodpi/nagi.png. Rain and snow take priority over temperature.
    static int outfit(int sky,int temp,boolean night){
        if(sky==3)return 3;
        if(sky==2)return 2;
        if(temp<=3)return 3;
        if(night)return 4;
        if(temp>=28)return 1;
        return temp<15?5:0;
    }
    static final class Sample {
        final String sky;
        final int temp;
        final boolean night;
        final int region;
        Sample(String sky,int temp,boolean night,int region){
            this.sky=sky;this.temp=temp;this.night=night;this.region=region;
        }
    }
    static final Sample[] SAMPLES={
        new Sample("晴れ",21,false,13),new Sample("晴れ",33,false,47),
        new Sample("雨",16,false,26),new Sample("雪",-3,false,1),
        new Sample("晴れ",8,true,14),new Sample("くもり",12,false,22)
    };
    static int restore(int value){return value>=0 && value<ACCENT.length?value:CAT;}
    // JMA municipality codes start with the prefecture number, even in split forecast areas.
    static int region(Atlas.City city){return city==null?0:Integer.parseInt(city.code.substring(0,2));}

}
