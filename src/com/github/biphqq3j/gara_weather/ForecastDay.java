package com.github.biphqq3j.gara_weather;

import java.util.ArrayList;
import java.util.List;
import static com.github.biphqq3j.gara_weather.Weather.*;

/** The selected Japan-time date owns its heading, active slot and all visible hourly cards. */
final class ForecastDay {
    final long date;
    final String key;
    final List<Slot> slots=new ArrayList<>();
    final Slot active;

    ForecastDay(List<Slot> all,long now,boolean tomorrow,long preview){
        date=now+(tomorrow?24*HOUR:0);
        key=day(date);
        Slot first=null,preferred=null,chosen=null;
        for(Slot slot:all){
            if(!day(slot.start).equals(key))continue;
            slots.add(slot);
            if(first==null && (tomorrow || slot.start+3*HOUR>now))first=slot;
            if(tomorrow && "12".equals(fmt(slot.start,"H")))preferred=slot;
            if(preview!=0 && preview==slot.start)chosen=slot;
        }
        active=chosen!=null?chosen:preferred!=null?preferred:first;
    }

    /** Keep # and * in date order and let the user deliberately cross midnight. */
    static long step(List<Slot> all,long now,boolean tomorrow,long preview,int direction){
        ForecastDay current=new ForecastDay(all,now,tomorrow,preview);
        ForecastDay other=new ForecastDay(all,now,!tomorrow,0);
        List<Slot> both=new ArrayList<>(tomorrow?other.slots:current.slots);
        both.addAll(tomorrow?current.slots:other.slots);
        if(both.isEmpty())return 0;
        int index=both.indexOf(current.active);
        if(index<0)return both.get(direction>0?0:both.size()-1).start;
        return both.get((index+direction+both.size())%both.size()).start;
    }
}
