package com.github.biphqq3j.gara_weather;

import java.util.*;
import static com.github.biphqq3j.gara_weather.Weather.*;
import static com.github.biphqq3j.gara_weather.CornerKeys.Action.*;

public final class NavigationTest {
    static void check(boolean result){if(!result)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        check(CornerKeys.action(131)==MENU && CornerKeys.action(132)==PLACES);
        check(CornerKeys.action(133)==TODAY && CornerKeys.action(134)==TOMORROW);
        check(CornerKeys.action(82)==MENU && CornerKeys.action(23)==null);
        long now=time("2026-12-31T22:00:00+09:00");
        List<Slot> slots=new ArrayList<>();
        for(int i=0;i<11;i++){
            Slot s=new Slot();
            s.start=now+(3*i-4)*HOUR;
            slots.add(s);
        }
        ForecastDay today=new ForecastDay(slots,now,false,0);
        ForecastDay next=new ForecastDay(slots,now,true,0);
        check(today.key.equals("2026-12-31") && next.key.equals("2027-01-01"));
        check(today.slots.size()==2 && next.slots.size()==8);
        check(today.active==slots.get(1) && next.active==slots.get(6));
        long midnight=ForecastDay.step(slots,now,false,0,1);
        check(midnight==slots.get(2).start);
        check(new ForecastDay(slots,now,true,midnight).active==slots.get(2));
        check(ForecastDay.step(slots,now,true,midnight,-1)==slots.get(1).start);
        check(new ForecastDay(slots.subList(0,2),now,true,0).active==null);
        check(ForecastDay.step(Collections.emptyList(),now,true,0,1)==0);
        System.out.println("KYF33 corner actions, JST midnight, year change and missing forecasts passed");
    }
}
