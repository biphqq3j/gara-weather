package com.github.biphqq3j.gara_weather;

import android.graphics.*;
import android.view.*;
import android.widget.TextView;
import android.util.TypedValue;
import android.text.TextUtils;
import java.util.*;
import static com.github.biphqq3j.gara_weather.Main.*;
import static com.github.biphqq3j.gara_weather.Weather.*;

final class Screen extends ViewGroup {
    static final int INK=0xff20364b,MUTED=0xff50697a,CREAM=0xfffffcf3,
        WHITE=0xffffffff,CORAL=0xffc54535,LINE=0xffd7e3df,BLUE=0xff1b689b;
    private final Main a;
    private int accent,tint;
    private final Paint text=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Backdrop art;
    private final String[] pages,notes,sights,samples;
    static final int[] HELP_PAGES={R.array.help_keys,R.array.help_corners,R.array.help_themes,
        R.array.help_places,R.array.help_forecast,R.array.help_safety,R.array.help_sources,
        R.array.help_map,R.array.help_license};
    private String str(int id){return a.getString(id);}
    private String str(int id,Object... args){return a.getString(id,args);}
    private float sx,sy,unit;
    private int used;
    private boolean dirty=true;

    private static final class Label extends TextView {
        int x,y;
        Label(Main app) {
            super(app);
            setIncludeFontPadding(false);
            setMaxLines(1);
            setEllipsize(TextUtils.TruncateAt.END);
            setPadding(0,0,0,0);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        }
    }
    private long now;
    Screen(Main main){
        super(main);a=main;
        art=new Backdrop(getResources());
        pages=getResources().getStringArray(R.array.pages);
        notes=getResources().getStringArray(R.array.theme_notes);
        sights=getResources().getStringArray(R.array.sights);
        samples=getResources().getStringArray(R.array.sample_weather);
        setWillNotDraw(false);
        setFocusable(true);
        setBackgroundColor(CREAM);
    }
    void refresh(){dirty=true;requestLayout();invalidate();}
    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        int width=MeasureSpec.getSize(widthSpec),height=MeasureSpec.getSize(heightSpec);
        if(width!=getMeasuredWidth() || height!=getMeasuredHeight())dirty=true;
        setMeasuredDimension(width,height);
        if(!dirty || width==0 || height==0)return;
        dirty=false;
        sx=width/360f;sy=height/640f;
        unit=Math.min(sx,sy*1.09f);
        used=0;
        art.clear();
        compose();
        if(getChildCount()>used)removeViewsInLayout(used,getChildCount()-used);
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        for(int i=0;i<used;i++){
            Label v=(Label)getChildAt(i);
            v.layout(v.x,v.y,v.x+v.getMeasuredWidth(),v.y+v.getMeasuredHeight());
        }
    }
    @Override protected void onDraw(Canvas canvas){art.draw(canvas,sx,sy);}

    // Native TextViews at device pixel coordinates. Neither labels nor their parents are scaled.
    private void write(String s,float x,float y,float size,int color,float w,boolean bold,Paint.Align align){
        if(s==null || s.isEmpty())return;
        Label v;
        if(used==getChildCount()){
            v=new Label(a);
            addViewInLayout(v,-1,new LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT),true);
        }else v=(Label)getChildAt(used);
        used++;
        v.setText(s);
        v.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        v.setTextColor(color);
        v.setShadowLayer(0,0,0,Color.TRANSPARENT);
        int maxWidth=Math.round(w*sx);
        float pixels=Math.round(size*unit);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX,pixels);
        float measured=v.getPaint().measureText(s);
        if(measured>maxWidth-2){
            float fit=Math.max(Math.min(size,12)*unit,(float)Math.floor(pixels*(maxWidth-2)/measured));
            v.setTextSize(TypedValue.COMPLEX_UNIT_PX,fit);
        }
        v.measure(MeasureSpec.makeMeasureSpec(maxWidth,MeasureSpec.AT_MOST),
                  MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
        int width=v.getMeasuredWidth();
        v.x=Math.round(x*sx)-(align==Paint.Align.LEFT?0:align==Paint.Align.RIGHT?width:width/2);
        v.y=Math.round(y*sy)-v.getBaseline();
    }
    private void left(String s,float x,float y,float size,int color,float w,boolean bold){
        write(s,x,y,size,color,w,bold,Paint.Align.LEFT);
    }
    private void mid(String s,float x,float y,float size,int color,float w,boolean bold){
        write(s,x,y,size,color,w,bold,Paint.Align.CENTER);
    }
    private void right(String s,float x,float y,float size,int color,float w,boolean bold){
        write(s,x,y,size,color,w,bold,Paint.Align.RIGHT);
    }
    private void row(float y){art.line(18,y,342,y,1,LINE);}
    private ArrayList<String> wrap(String s,float size,float width) {
        text.setTextSize(Math.round(size*unit));width*=sx;ArrayList<String> lines=new ArrayList<>();
        while(!s.isEmpty()){
            int n=Math.max(1,text.breakText(s,true,width,null));
            lines.add(s.substring(0,n));s=s.substring(n);
        }
        return lines;
    }
    private boolean old(long t){return t!=0 && now-t>HOUR;}
    private String updated(long t){return t==0?str(R.string.not_fetched):str(old(t)?R.string.from_cache:R.string.downloaded,stamp(t));}

    private void compose(){
        now=System.currentTimeMillis();
        int theme=a.mode==STYLES?a.index:a.theme;
        accent=Theme.ACCENT[theme];
        tint=Theme.TINT[theme];
        if(a.mode==STYLES)styles();
        else if(a.mode==Main.HELP)help();
        else if(a.mode!=NORMAL)menu();
        else {
            if(a.page==HOME)home();
            else if(a.page==TIME)timeline();
            else if(a.page==WARN)warnings();
            else if(a.page==QUAKE)quakes();
            else radar();
            tabs();
        }
        if(!a.status.isEmpty() || !a.notice.isEmpty()){
            boolean busy=!a.status.isEmpty();
            art.box(8,548,352,602,12,busy?INK:0xff8f3b33);
            mid(busy?a.status:a.notice,180,581,17,WHITE,322,true);
        }

    }
    private void brand(int color,String stamp){
        art.emblem(a.theme,24,22,1,color);
        left(str(R.string.app_name),40,28,16,color,108,true);
        right(stamp,342,28,14,color,188,false);
    }
    private void location(int color){
        mid(a.placeName(),180,71,26,color,276,true);
        for(int i:new int[]{-1,1}){
            int x=180+i*155;
            art.line(x,60,x-6*i,53,2.6f,color);art.line(x,60,x-6*i,67,2.6f,color);
        }
    }
    private void home(){
        Weather w=a.wx;
        ForecastDay forecast=new ForecastDay(w.slots,now,a.tomorrow,a.preview);
        Slot s=forecast.active;
        int hour=Integer.parseInt(fmt(s==null?now:s.start,"H"));
        boolean night=hour<6 || hour>=18;
        int ink=night?WHITE:INK;
        int temp=18;
        try{if(s!=null)temp=Integer.parseInt(s.temp);}catch(Exception ignored){}
        int region=Theme.region(a.city);
        if(s==null){
            ink=INK;
            art.box(0,0,360,296,0,tint);
            left(str(R.string.app_name),16,28,16,ink,125,true);
            right(updated(w.forecastAt),342,28,14,ink,190,false);
        }else{
            art.scene(s.sky,temp,night,a.theme,region);
            if(a.theme==Theme.TRIP)landmark(region);
            brand(ink,updated(w.forecastAt));
        }
        location(ink);
        int dayColor=dayColor();
        String dayLabel=str(a.tomorrow?R.string.tomorrow:R.string.today);
        String date=fmt(forecast.date,"M/d（E）");
        art.box(12,85,178,121,9,dayColor);
        mid(dayLabel,46,111,22,WHITE,64,true);
        art.line(78,92,78,114,1,0x90ffffff);
        mid(date,128,110,17,WHITE,93,true);
        if(s==null){
            mid(str(R.string.refresh_prompt),180,194,25,ink,308,true);
            mid(str(a.selected==0?R.string.gps_refresh:R.string.weather_source),180,235,17,ink,316,false);
        }else{
            left(s.sky,16,157,29,ink,104,true);
            right(s.hour(),174,156,19,ink,54,true);
            left(str(R.string.degrees,s.temp.isEmpty()?"–":s.temp),15,209,48,ink,154,true);
            left(str(R.string.station,w.point),17,231,14,ink,143,true);
        }
        alertBar(w);
        if(s==null){
            forecastPrompt();
            return;
        }
        hourCards(forecast);
    }
    private void alertBar(Weather w){
        boolean clear=w.warnings.isEmpty() && w.warningComplete;
        art.box(0,296,360,338,0,clear?0xffe2f3ec:0xffffe2ca);
        int warnColor=clear?0xff087a77:CORAL;
        String alert=str(R.string.alert_unknown);
        if(w.warningsAt>0) {
            if(clear)alert=str(R.string.alert_none);
            else if(w.warnings.isEmpty())alert=str(R.string.alert_incomplete,join(w.missingWarnings));
            else alert=join(w.warnings)+(w.warningComplete?"":str(R.string.alert_partial));
            if(old(w.warningsAt) || w.warningsAt<w.forecastAt-60000)alert=str(R.string.alert_saved,alert);
        }
        art.dot(24,317,10,warnColor);
        if(clear){
            art.line(19,317,23,321,2,WHITE);art.line(23,321,29,313,2,WHITE);
        }else mid("!",24,323,16,WHITE,20,true);
        if(a.tomorrow && w.warningsAt>0){
            left(str(R.string.alert_as_of,stamp(w.warningsAt)),43,312,13,INK,257,true);
            left(alert,43,332,15,warnColor,257,true);
        }else left(alert,43,323,16,warnColor,257,true);
        right("3  ›",342,323,15,warnColor,40,true);
    }
    private void forecastPrompt(){
        mid(a.tomorrow?str(R.string.forecast_missing):str(R.string.forecast_start),180,392,19,INK,325,true);
        mid(str(R.string.network_hint),180,428,16,MUTED,315,false);
        mid(str(R.string.shortcuts),180,469,16,accent,320,true);
        row(491);mid(str(R.string.day_hint),180,526,16,INK,320,false);
    }
    private int dayColor(){return a.tomorrow?0xff913717:0xff124c71;}
    private void hourCards(ForecastDay forecast){
        int dayColor=dayColor();
        String dayLabel=str(a.tomorrow?R.string.tomorrow:R.string.today);
        Weather w=a.wx;
        Slot s=forecast.active;
        left(str(R.string.slot_title),16,363,15,INK,177,true);
        right(str(R.string.rain_interval),342,363,12,MUTED,151,false);
        // Never label tomorrow's hours as today's, including the 21:00 / 00:00 boundary.
        List<Slot> slots=forecast.slots;
        int start=Math.min(slots.indexOf(s),Math.max(0,slots.size()-4));
        int n=Math.min(4,slots.size()-start);
        for(int i=0;i<n;i++){
            Slot slot=slots.get(start+i);
            int h=Integer.parseInt(fmt(slot.start,"H"));
            float x=15+(i+0.5f)*330/n;
            if(s==slot)art.box(x-37,370,x+37,482,9,tint);
            if(i>0)art.line(15+i*330f/n,380,15+i*330f/n,474,1,LINE);
            mid(slot.hour(),x,388,15,s==slot?dayColor:MUTED,78,true);
            art.icon(x,411,slot.sky,h>=18 || h<6);
            mid(slot.temp.isEmpty()?"–":str(R.string.degrees,slot.temp),x,451,20,INK,77,true);
            mid(slot.rain.isEmpty()?"–":slot.rain+"%",x,473,15,BLUE,77,false);
        }
        row(488);
        Daily d=w.daily(forecast.key);
        left(dayLabel,18,513,16,dayColor,40,true);
        left(d.text.isEmpty()?a.city.zone():d.text,62,513,16,INK,274,true);
        left(str(R.string.date_switch),18,535,13,MUTED,136,false);
        right(d.range().isEmpty()?a.city.zone():str(R.string.temp_range,d.range()),342,535,15,INK,190,false);
    }
    private static String join(List<String> list){
        StringBuilder res=new StringBuilder();
        for(String s:list){if(res.length()!=0)res.append("・");res.append(s);}
        return res.toString();
    }
    private void heading(String title,String stamp){
        art.box(0,0,360,92,0,tint);
        left(title,16,30,21,INK,188,true);
        right(stamp,344,28,13,MUTED,152,false);
        if(a.page==QUAKE)left(str(R.string.quake_scope),17,72,21,INK,320,true);
        else location(INK);
    }
    private void empty(String what){
        art.dot(180,207,58,tint);
        art.emptyIcon(a.page,accent);
        mid(str(R.string.empty_action,what),180,303,22,INK,328,true);
        mid(a.selected==0 && a.page!=QUAKE?str(R.string.empty_gps):str(R.string.empty_network),180,335,16,MUTED,330,false);
        row(375);
        mid(getResources().getStringArray(R.array.empty_hints)[a.page],180,417,16,INK,330,true);
        mid(str(R.string.help_shortcut),180,479,15,accent,319,true);
    }
    private void position(int count,int rows){
        a.limit=Math.max(0,count-rows);a.scroll=Math.max(0,Math.min(a.limit,a.scroll));
    }
    private void timeline(){
        Weather w=a.wx;
        heading(str(R.string.timeline_title),updated(w.forecastAt));
        if(w.slots.isEmpty()){empty(str(R.string.timeline_name));return;}
        left(str(R.string.area_station,a.city.zone(),w.point),15,117,16,INK,330,true);
        left(str(R.string.datetime),18,146,14,MUTED,72,true);
        mid(str(R.string.sky),124,146,14,MUTED,54,true);
        mid(str(R.string.temperature),195,146,14,MUTED,48,true);
        mid(str(R.string.precipitation),254,146,14,MUTED,50,true);
        mid(str(R.string.wind),317,146,14,MUTED,53,true);
        position(w.slots.size(),8);
        for(int i=0;i<8 && i+a.scroll<w.slots.size();i++){
            Slot s=w.slots.get(i+a.scroll);float y=178+i*42;
            if(now>=s.start && now<s.start+3*HOUR)art.box(8,y-26,352,y+12,8,0xffffe9bf);
            else if(i>0)row(y-27);
            left(fmt(s.start,"d日 H時"),17,y,15,INK,76,true);
            mid(s.sky,124,y,17,INK,66,true);
            mid(s.temp.isEmpty()?"–":str(R.string.degrees,s.temp),195,y,17,INK,54,true);
            mid(s.rain.isEmpty()?"–":s.rain+"%",254,y,16,BLUE,53,true);
            mid(s.wind,317,y,15,MUTED,59,false);
        }
        left(str(R.string.report_at,stamp(w.reportAt)),16,509,14,MUTED,327,false);
        left(str(R.string.scroll),16,534,15,accent,192,true);
        right((a.scroll+1)+"–"+Math.min(a.scroll+8,w.slots.size())+" / "+w.slots.size(),343,534,15,MUTED,123,true);
    }
    private void warnings(){
        Weather w=a.wx;
        heading(str(R.string.alert_heading),updated(w.warningsAt));
        if(w.warningsAt==0){empty(str(R.string.alert_heading));return;}
        boolean none=w.warnings.isEmpty();
        int color=none && w.warningComplete?accent:CORAL;
        art.box(15,110,345,167,12,none && w.warningComplete?tint:0xffffe3cf);
        mid(none?(w.warningComplete?str(R.string.alert_none):str(R.string.alert_check)):str(R.string.alert_count,w.warnings.size()),180,146,22,color,303,true);
        ArrayList<String> lines=new ArrayList<>();
        if(old(w.warningsAt))lines.add(str(R.string.alert_stale));
        if(!w.warningComplete){
            lines.addAll(wrap(str(R.string.alert_missing,join(w.missingWarnings)),17,316));
            lines.add(str(R.string.alert_retry));
        }
        for(String d:w.details)lines.addAll(wrap(d,17,316));
        if(none)lines.add(str(R.string.warning_at,a.city.name,stamp(w.warningsAt)));
        position(lines.size(),10);
        for(int i=0;i<10 && i+a.scroll<lines.size();i++){
            String t=lines.get(i+a.scroll);
            boolean title=t.contains("注意報") || t.contains("警報") || (!w.warningComplete && i+a.scroll==(old(w.warningsAt)?1:0));
            left(t,18,203+i*30,17,title?CORAL:INK,323,title);
        }
        row(490);
        mid(str(R.string.alert_limit),180,513,14,MUTED,334,false);
        mid(a.limit>0?str(R.string.scroll)+"　"+(a.scroll+1)+" / "+(a.limit+1):str(R.string.alert_manual),180,535,14,accent,330,true);
    }
    private void quakes(){
        heading(str(R.string.quake_title),updated(a.quakeAt));
        if(a.events==null){empty(str(R.string.quake_title));return;}
        position(a.events.size(),5);
        if(a.events.isEmpty())mid(str(R.string.quake_empty),180,250,18,MUTED,330,true);
        for(int i=0;i<5 && i+a.scroll<a.events.size();i++){
            Quake q=a.events.get(i+a.scroll);int y=126+i*78;
            boolean strong="4567".contains(q.intensity.substring(0,1));
            art.box(15,y-21,80,y+37,10,strong?0xffffddca:tint);
            mid(str(R.string.intensity),47,y-3,12,INK,60,true);
            mid(q.intensity,47,y+26,24,strong?CORAL:accent,56,true);
            left(stamp(q.at),96,y,16,MUTED,145,false);
            right("M"+q.mag,342,y,17,INK,94,true);
            left(q.place,96,y+28,21,INK,244,true);row(y+48);
        }
        mid(str(R.string.quake_scroll),180,510,15,accent,330,true);
        mid(str(R.string.quake_limit),180,535,14,MUTED,335,false);
    }
    private void radar(){
        boolean bolt=a.page==BOLT;
        Radar m=a.maps[a.page-RAIN];
        heading(bolt?str(R.string.lightning_title):str(R.string.radar_title),m==null?str(R.string.not_fetched):m.hasLayer?str(R.string.analysis_time,stamp(m.at)):str(R.string.layer_unknown));
        if(m==null){empty(bolt?str(R.string.lightning):str(R.string.rain));return;}
        int z=a.zoomed?160:0;
        float half=Math.min(166,166*sy/sx);
        art.map(m.image,z,new RectF(180-half,102,180+half,434));
        for(Radar.Label label:m.labels){
            float x=180+(label.x-320)*2*half/(640-2*z),y=268+(label.y-320)*332/(640-2*z);
            if(Math.abs(x-180)+label.name.length()*7>half || y<114 || y>423 || y>388 && x<220)continue;
            mid(label.name,x,y+5,13,INK,label.name.length()*14,true);
            ((Label)getChildAt(used-1)).setShadowLayer(3,0,0,WHITE);
        }
        art.box(20,399,183,429,6,0xe920364b);
        mid(str(R.string.radar_scale,Math.round(m.km/(a.zoomed?2:1)),a.zoomed?str(R.string.zoom_out):str(R.string.zoom_in)),101,419,13,WHITE,158,true);
        if(bolt){
            int[] colors={0xfffff500,0xffffaa00,0xffff2800,0xffc800ff};
            left(str(R.string.activity_level),15,460,16,INK,72,true);
            for(int i=0;i<4;i++){
                art.box(94+i*64,446,110+i*64,462,3,colors[i]);
                left(""+(i+1),115+i*64,460,15,INK,25,true);
            }
            mid(m.hasStrikes?str(R.string.strikes,m.ground,m.cloud):str(R.string.strikes_missing),180,489,17,m.hasStrikes?INK:CORAL,330,true);
            if(m.hasStrikes)mid(str(R.string.strike_window,stamp(m.strikesAt)),180,512,15,MUTED,335,false);
        }else{
            int[] colors={0xffe0e0ee,0xffa0d2ff,0xff218cff,0xff0041ff,0xfffff500,0xffff9900,0xffff2800,0xffb40068};
            String[] values={"0","1","5","10","20","30","50","80"};
            for(int i=0;i<8;i++){
                art.box(16+41*i,446,56+41*i,460,2,colors[i]);
                left(values[i],16+41*i,478,14,INK,38,true);
            }
            mid(str(R.string.rain_units),180,508,16,INK,316,true);
        }
        mid(str(R.string.map_credit),180,535,13,MUTED,330,false);
    }
    private void tabs(){
        if(!a.status.isEmpty() || !a.notice.isEmpty()){
            if(a.status.isEmpty())footer(str(R.string.menu_title),str(R.string.update_key),str(R.string.short_places));
            else footer(str(R.string.menu_title),str(R.string.cancel_update),str(R.string.back));
            return;
        }
        art.box(0,546,360,586,0,0xffe9efeb);
        if(a.failed.isEmpty()){
            for(int i=0;i<pages.length;i++){
                int x=30+60*i;
                boolean on=i==a.page;
                if(on)art.box(x-28,549,x+28,583,7,accent);
                mid((i+1)+" "+pages[i],x,572,15,on?WHITE:INK,54,true);
            }
        }else{
            art.box(0,546,360,586,0,0xffa34732);
            mid(str(R.string.update_failed,a.failed),180,572,15,WHITE,342,true);
        }
        // Mirror the four physical buttons around the centre key.
        art.box(0,586,360,640,0,INK);
        left(str(R.string.menu_title),14,607,15,WHITE,98,true);
        right(str(R.string.locations),346,607,15,WHITE,98,true);
        left(str(R.string.today),14,631,16,WHITE,94,true);
        right(str(R.string.tomorrow),346,631,16,WHITE,94,true);
        art.line(12,614,86,614,1,0xff687983);
        art.line(274,614,348,614,1,0xff687983);
        mid(str(R.string.update_key),180,620,17,0xffffdf89,145,true);
    }
    private void footer(String l,String center,String r){
        art.box(0,604,360,640,0,INK);
        left(l,13,628,16,WHITE,99,true);mid(center,180,628,17,0xffffdf89,125,true);right(r,347,628,16,WHITE,105,true);
    }
    private void landmark(int region){
        art.box(12,246,182,281,17,0xeefff9e9);
        art.emblem(Theme.TRIP,29,263,.84f,Theme.ACCENT[Theme.TRIP]);
        left(sights[region],44,269,15,INK,130,true);
    }
    private void styles(){
        Theme.Sample s=Theme.SAMPLES[a.sample];
        int ink=s.night?WHITE:INK;
        int region=a.sample==0 && a.city!=null?Theme.region(a.city):s.region;
        art.scene(s.sky,s.temp,s.night,a.index,region);
        left(str(R.string.styles_title),17,34,21,ink,164,true);
        right(str(R.string.example_number,a.sample+1,Theme.SAMPLES.length),342,32,16,ink,156,true);
        left(a.themeNames[a.index],18,116,28,ink,151,true);
        left(s.night?str(R.string.sample_night,samples[a.sample]):samples[a.sample],20,165,21,ink,148,true);
        left(str(R.string.degrees,s.temp),18,215,37,ink,148,true);
        if(a.index==Theme.TRIP)landmark(region);
        for(int i=0;i<a.themeNames.length;i++){
            boolean on=i==a.index;
            int y=339+i*79,fg=on?WHITE:INK;
            if(on)art.box(11,y-35,349,y+38,13,accent);
            else if(i>0)row(y-38);
            art.emblem(i,42,y,1.53f,on?WHITE:Theme.ACCENT[i]);
            left(a.themeNames[i],72,y-3,20,fg,166,true);
            left(notes[i],72,y+22,15,on?WHITE:MUTED,261,false);
            if(i==a.theme){
                art.box(259,y-24,334,y+1,12,on?WHITE:Theme.TINT[i]);
                mid(str(R.string.in_use),296,y-6,14,Theme.ACCENT[i],65,true);
            }
        }
        mid(str(R.string.sample_keys),180,566,17,accent,332,true);
        mid(str(R.string.sample_notice),180,590,14,MUTED,319,false);
        footer(str(R.string.menu_title),str(R.string.save_key),str(R.string.back_cancel));
    }
    private void menu(){
        String[] titles={"",str(R.string.menu_title),str(R.string.place_title),str(R.string.area_title),a.pref,str(R.string.delete_title)};
        art.box(0,0,360,91,0,tint);brand(INK,"");
        left(titles[a.mode],18,72,23,INK,262,true);
        right((a.index+1)+" / "+a.options.size(),342,70,15,MUTED,75,true);
        int rows=a.mode==MENU?9:8,step=a.mode==MENU?49:55;
        int top=a.index/rows*rows;
        for(int i=0;i<rows && i+top<a.options.size();i++){
            boolean on=a.index==i+top;int y=126+i*step;
            if(on)art.box(12,y-28,348,y+16,10,accent);
            else if(i>0)row(y-30);
            left(a.options.get(i+top),26,y+2,19,on?WHITE:INK,284,true);
            if(on)right("›",330,y+3,25,WHITE,21,true);
        }
        if(a.notice.isEmpty())mid(a.mode==PLACES?str(R.string.place_hint):a.mode==DELETE?str(R.string.confirm_hint):a.mode==MENU?str(R.string.menu_hint):str(R.string.move_hint),180,570,16,MUTED,327,true);
        footer(a.mode==MENU?str(R.string.close):str(R.string.menu_title),str(R.string.select_key),str(R.string.help_key));
    }
    private String version(){
        try{return a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;}
        catch(android.content.pm.PackageManager.NameNotFoundException ignored){return "";}
    }
    private void help(){
        String[] data=getResources().getStringArray(HELP_PAGES[a.helpPage]);
        art.box(0,0,360,91,0,tint);brand(INK,(a.helpPage+1)+" / "+HELP_PAGES.length);
        left(data[0],18,72,23,INK,324,true);
        for(int i=1;i<data.length;i++){
            String line=data[i];
            if(i==1 && HELP_PAGES[a.helpPage]==R.array.help_sources)
                line=str(R.string.app_version,line,version());
            left(line,18,131+44*(i-1),17,INK,325,false);
        }
        footer(str(R.string.menu_title),str(R.string.change_key),str(R.string.next_key));
    }
}
