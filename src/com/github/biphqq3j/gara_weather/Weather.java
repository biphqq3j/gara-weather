package com.github.biphqq3j.gara_weather;

import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Weather {
    static final long HOUR=3600000L;
    static final TimeZone JST=TimeZone.getTimeZone("Asia/Tokyo");
    static String fmt(long ms,String pattern) {
        SimpleDateFormat f=new SimpleDateFormat(pattern,Locale.JAPAN);
        f.setTimeZone(JST);
        return f.format(new Date(ms));
    }
    static String day(long ms) { return fmt(ms,"yyyy-MM-dd"); }
    static String stamp(long ms) { return fmt(ms,"M/d HH:mm"); }
    static long time(String s) throws Exception {
        SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm",Locale.US);
        f.setTimeZone(JST);
        return f.parse(s.substring(0,16)).getTime();
    }
    static class Slot {
        long start;
        String sky, wind, temp, rain;
        String hour() {return fmt(start,"H時");}
    }
    static class Daily {
        String text="", high="", low="";
        String range() {
            if(high.isEmpty() && low.isEmpty()) return "";
            return (low.isEmpty()?"–":low)+" / "+(high.isEmpty()?"–":high)+"℃";
        }
    }
    final ArrayList<Slot> slots=new ArrayList<>();
    final HashMap<String,Daily> summary=new HashMap<>();
    final ArrayList<String> warnings=new ArrayList<>();
    final ArrayList<String> missingWarnings=new ArrayList<>();
    final ArrayList<String> details=new ArrayList<>();
    String point="";
    long forecastAt, reportAt, warningsAt, dailyAt;
    boolean warningComplete;
    JSONObject cache=new JSONObject();

    Daily daily(String key) {
        Daily d=summary.get(key);
        if(d==null) summary.put(key,d=new Daily());
        return d;
    }
    static String read(JSONArray arr,int i) {
        return arr==null || arr.isNull(i) ? "" : arr.optString(i,"");
    }
    static Weather parse(JSONObject data, Atlas.City city) throws Exception {
        Weather w=new Weather();
        w.cache=data;
        JSONObject vp=data.optJSONObject("vp");
        if(vp!=null) {
            if(!city.area.equals(vp.getString("firstAreaCode"))) throw new JSONException("area");
            w.reportAt=time(vp.getString("reportDateTime"));
            w.forecastAt=data.getLong("vpAt");
            JSONObject area=vp.getJSONObject("areaTimeSeries"), point=vp.getJSONObject("pointTimeSeries");
            w.point=point.getString("pointNameJP");
            HashMap<Long,String> temps=new HashMap<>();
            JSONArray times=point.getJSONArray("timeDefines");
            for(int i=0;i<times.length();i++){
                long ms=time(times.getJSONObject(i).getString("dateTime"));
                temps.put(ms,read(point.getJSONArray("temperature"),i));
                Daily d=w.daily(day(ms));
                String low=read(point.optJSONArray("minTemperature"),i);
                String high=read(point.optJSONArray("maxTemperature"),i);
                if(!low.isEmpty()) d.low=low;
                if(!high.isEmpty()) d.high=high;
            }
            times=area.getJSONArray("timeDefines");
            for(int i=0;i<times.length();i++) {
                Slot s=new Slot();
                s.start=time(times.getJSONObject(i).getString("dateTime"));
                s.sky=read(area.getJSONArray("weather"),i);
                JSONArray wind=area.optJSONArray("wind");
                JSONObject v=wind==null?null:wind.optJSONObject(i);
                s.wind=v==null?"":v.optString("direction","");
                s.temp=temps.get(s.start);
                if(s.temp==null) s.temp="";
                s.rain="";
                w.slots.add(s);
            }
            if(w.slots.isEmpty()) throw new JSONException("empty");
        }
        JSONArray fc=data.optJSONArray("daily");
        if(fc!=null) {
            JSONArray series=fc.getJSONObject(0).getJSONArray("timeSeries");
            for(int i=0;i<series.length();i++){
                JSONObject t=series.getJSONObject(i);
                JSONArray areas=t.getJSONArray("areas"),dates=t.getJSONArray("timeDefines");
                for(int j=0;j<areas.length();j++) {
                    JSONObject a=areas.getJSONObject(j);
                    if(!city.area.equals(a.getJSONObject("area").getString("code"))) continue;
                    for(int k=0;k<dates.length();k++) {
                        long ms=time(dates.getString(k));
                        if(a.has("weathers")) w.daily(day(ms)).text=read(a.optJSONArray("weathers"),k).replace("　","");
                        if(a.has("pops")) for(Slot s:w.slots)
                            if(s.start>=ms && s.start<ms+6*HOUR) s.rain=read(a.optJSONArray("pops"),k);
                    }
                }
            }
            w.dailyAt=data.getLong("dailyAt");
        }
        JSONArray alerts=data.optJSONArray("warnings");
        if(alerts!=null) w.parseWarnings(alerts,city,data.getLong("warningsAt"));
        return w;
    }

    static String title(String code) {
        switch(code){
            case "02":return "暴風雪警報"; case "03":return "レベル3 大雨警報";
            case "05":return "暴風警報"; case "06":return "大雪警報";
            case "07":return "波浪警報"; case "08":return "レベル3 高潮警報";
            case "09":return "レベル3 土砂災害警報"; case "10":return "レベル2 大雨注意報";
            case "12":return "大雪注意報"; case "13":return "風雪注意報";
            case "14":return "雷注意報"; case "15":return "強風注意報";
            case "16":return "波浪注意報"; case "17":return "融雪注意報";
            case "19":return "レベル2 高潮注意報"; case "20":return "濃霧注意報";
            case "21":return "乾燥注意報"; case "22":return "なだれ注意報";
            case "23":return "低温注意報"; case "24":return "霜注意報";
            case "25":return "着氷注意報"; case "26":return "着雪注意報";
            case "29":return "レベル2 土砂災害注意報";
            case "32":return "暴風雪特別警報"; case "33":return "レベル5 大雨特別警報";
            case "35":return "暴風特別警報"; case "36":return "大雪特別警報";
            case "37":return "波浪特別警報"; case "38":return "レベル5 高潮特別警報";
            case "39":return "レベル5 土砂災害特別警報"; case "43":return "レベル4 大雨危険警報";
            case "48":return "レベル4 高潮危険警報"; case "49":return "レベル4 土砂災害危険警報";
            default:return "未対応の警報等 "+code;
        }
    }
    private static String bulletinName(String type) {
        switch(type) {
            case "VPWW55":return "大雨";
            case "VPWW56":return "土砂災害";
            case "VPWW57":return "高潮";
            case "VPWW58":return "暴風・強風等";
            case "VPWW59":return "波浪";
            case "VPWW60":return "大雪";
            case "VPWW61":return "その他の注意報";
            default:return type;
        }
    }
    private void parseWarnings(JSONArray alerts,Atlas.City city,long at) throws Exception {
        // JMA keeps the latest bulletin of each type issued for an office.
        // Include newly published types as well as those known at build time.
        Set<String> expected=new LinkedHashSet<>(city.warningTypes);
        JSONArray previous=cache.optJSONArray("warningTypes");
        if(previous!=null)for(int i=0;i<previous.length();i++)expected.add(previous.getString(i));
        HashSet<String> seen=new HashSet<>();
        for(int i=0;i<alerts.length();i++){
            JSONObject item=alerts.getJSONObject(i);
            String type=item.getString("dataTypeCode");
            expected.add(type);
            if(item.optString("infoType").contains("取消")) continue;
            JSONArray areas=item.getJSONObject("warning").getJSONArray("class20Items");
            for(int j=0;j<areas.length();j++) {
                JSONObject a=areas.getJSONObject(j);
                if(!city.code.equals(a.getString("areaCode"))) continue;
                JSONArray kinds=a.getJSONArray("kinds");
                if(kinds.length()==0) continue;
                seen.add(type);
                for(int k=0;k<kinds.length();k++) {
                    JSONObject kind=kinds.getJSONObject(k);
                    String status=kind.getString("status");
                    if(status.contains("解除") || status.contains("なし") || status.contains("取消")) continue;
                    String name=title(kind.getString("code"));
                    if(name.contains("警報")) warnings.add(0,name); else warnings.add(name);
                    String detail=name+"　"+status+" "+stamp(time(item.getString("reportDatetime")));
                    JSONArray more=kind.optJSONArray("additions");
                    if(more!=null) for(int l=0;l<more.length();l++) detail+="　"+more.getString(l);
                    details.add(detail);
                    String msg=item.optString("headlineText","");
                    if(!msg.isEmpty() && !details.contains(msg)) details.add(msg);
                }
            }
        }
        if(seen.isEmpty()) throw new JSONException("missing city");
        for(String type:expected)if(!seen.contains(type))missingWarnings.add(bulletinName(type));
        warningComplete=missingWarnings.isEmpty();
        cache.put("warningTypes",new JSONArray(expected));
        warningsAt=at;
    }

    static final class Quake {
        String place, mag, intensity, type;
        long at;
    }
    static ArrayList<Quake> quakes(JSONArray list) throws Exception {
        ArrayList<Quake> events=new ArrayList<>();
        HashSet<String> seen=new HashSet<>();
        for(int i=0;i<list.length() && events.size()<40;i++){
            JSONObject obj=list.getJSONObject(i);
            String id=obj.optString("eid","");
            if(id.isEmpty() || seen.contains(id)) continue;
            String name=obj.optString("ttl","");
            if(!(name.contains("震源") || name.contains("震度速報") || name.contains("遠地地震"))) continue;
            seen.add(id);
            if(obj.optString("ift","").contains("取消")) continue;
            Quake q=new Quake();
            q.at=time(obj.optString("at","").isEmpty()?obj.getString("rdt"):obj.getString("at"));
            q.type=name;
            q.place=obj.optString("anm","");
            if(q.place.isEmpty()) q.place=name;
            q.mag=obj.optString("mag",""); if(q.mag.isEmpty()) q.mag="–";
            q.intensity=obj.optString("maxi","").replace("+","強").replace("-","弱");
            if(q.intensity.isEmpty()) q.intensity="–";
            events.add(q);
        }
        return events;
    }
}
