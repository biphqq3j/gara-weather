package com.github.biphqq3j.gara_weather;
import java.io.*;
import java.nio.file.*;
import org.json.*;

public class DataTest {
    static String sample(String name)throws IOException{
        return new String(Files.readAllBytes(Paths.get("test/fixtures/"+name+".json")),"UTF-8");
    }
    static Weather check(Atlas atlas,String code)throws Exception{
        Atlas.City city=atlas.cities.get(code);
        JSONObject input=new JSONObject();
        input.put("vp",new JSONObject(sample("jmatile_data_wdist_VPFD_"+city.area)));
        input.put("daily",new JSONArray(sample("forecast_data_forecast_"+(city.office.equals("014030")?"014100":city.office))));
        input.put("warnings",new JSONArray(sample("warning_data_r8_"+city.office)));
        input.put("vpAt",1L).put("warningsAt",1L).put("dailyAt",1L);
        Weather w=Weather.parse(input,city);
        if(!w.warningComplete || w.slots.size()<8 || w.point.isEmpty())throw new AssertionError(code);
        for(int i=1;i<w.slots.size();i++){
            Weather.Slot s=w.slots.get(i);
            if(s.start-w.slots.get(i-1).start!=10800000L || s.sky.isEmpty() || s.temp.isEmpty()) throw new AssertionError("slot");
        }
        System.out.println(city.name+" "+w.point+" "+w.slots.size()+" slots "+w.warnings);
        return w;
    }
    static JSONObject warnings(JSONArray items)throws Exception{
        return new JSONObject().put("warningsAt",1L).put("warnings",items);
    }
    static void checkCoverage(Atlas atlas)throws Exception{
        for(String code:new String[]{"2020111","1110000","1210000","2310000","4720100","4735700"}){
            JSONArray items=new JSONArray(sample("bulletins_"+code));
            Weather w=Weather.parse(warnings(items),atlas.cities.get(code));
            String expected=code.equals("1210000")?"乾燥注意報":code.equals("2310000")?"雷注意報":"";
            if(!w.warningComplete || !String.join(",",w.warnings).equals(expected))
                throw new AssertionError(code+" "+w.warnings+" "+w.missingWarnings);
        }
        Atlas.City nagano=atlas.cities.get("2020111");
        JSONArray items=new JSONArray(sample("bulletins_2020111"));
        JSONArray partial=new JSONArray();
        for(int i=0;i<items.length();i++){
            JSONObject entry=items.getJSONObject(i);
            if(!entry.getString("dataTypeCode").equals("VPWW55"))partial.put(entry);
        }
        Weather w=Weather.parse(warnings(partial),nagano);
        if(w.warningComplete || !w.missingWarnings.equals(java.util.Arrays.asList("大雨")))
            throw new AssertionError("missing rainfall bulletin");
        // A type not present in the packaged baseline appears later in the season.
        Atlas.City chiba=atlas.cities.get("1210000");
        JSONArray normal=new JSONArray(sample("bulletins_1210000"));
        JSONArray expanded=new JSONArray(normal.toString());
        JSONObject snow=new JSONObject(items.getJSONObject(0).toString()).put("dataTypeCode","VPWW60");
        JSONObject area=snow.getJSONObject("warning").getJSONArray("class20Items").getJSONObject(0);
        area.put("areaCode",chiba.code).put("kinds",new JSONArray().put(new JSONObject().put("status","発表").put("code","12")));
        w=Weather.parse(warnings(expanded.put(snow)),chiba);
        if(!w.warningComplete || !w.warnings.contains("大雪注意報"))throw new AssertionError("new bulletin ignored");
        w=Weather.parse(w.cache.put("warnings",normal),chiba);
        if(w.warningComplete || !w.missingWarnings.contains("大雪"))throw new AssertionError("new type missing");
        System.out.println("Six regional feeds, missing and newly issued warnings passed");

        Path map=Paths.get("build/samples/warning_data_r8_map.json");
        if(!Files.isRegularFile(map))return;
        JSONArray all=new JSONArray(new String(Files.readAllBytes(map),"UTF-8"));
        java.util.Map<String,JSONArray> feeds=new java.util.HashMap<>();
        for(int i=0;i<all.length();i++){
            JSONObject entry=all.getJSONObject(i);
            String first=entry.getJSONObject("warning").getJSONArray("class20Items").getJSONObject(0).getString("areaCode");
            feeds.computeIfAbsent(atlas.cities.get(first).office,k->new JSONArray()).put(entry);
        }
        for(Atlas.City city:atlas.cities.values()){
            w=Weather.parse(warnings(feeds.get(city.office)),city);
            if(!w.warningComplete)throw new AssertionError(city.name+" "+w.missingWarnings);
        }
        System.out.println("Nationwide warning check: "+atlas.cities.size()+" areas passed");
    }
    public static void main(String[] args)throws Exception{
        Atlas atlas=new Atlas(new FileInputStream("assets/cities.tsv"),new FileInputStream("assets/districts.bin"),
                new FileInputStream("assets/warning_types.tsv"));
        checkCoverage(atlas);
        Weather w=check(atlas,"1310100");
        if(!w.warnings.isEmpty() || w.slots.get(0).rain.isEmpty())throw new AssertionError("Tokyo");
        check(atlas,"0110000");
        if(!check(atlas,"0120900").warnings.contains("なだれ注意報"))throw new AssertionError("Yubari warning");
        check(atlas,"0120700");
        if(!"レベル4 土砂災害危険警報".equals(Weather.title("49")))throw new AssertionError("new warning");
        JSONArray list=new JSONArray(sample("quake_data_list"));
        if(Weather.quakes(list).size()<5)throw new AssertionError("quake");
        String now=Radar.latest(new JSONArray(sample("jmatile_data_nowc_targetTimes_N3")),"liden");
        if(!"20261229014000".equals(now) || !"12/29 10:40".equals(Weather.stamp(Radar.utc(now))))throw new AssertionError("UTC");
        System.out.println("Forecast, warnings, quake, radar timestamps passed");
    }
}
