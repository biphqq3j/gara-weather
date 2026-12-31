package com.github.biphqq3j.gara_weather;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.view.*;
import android.util.Log;
import org.json.*;
import java.util.*;
import java.net.UnknownHostException;
import javax.net.ssl.SSLException;

public final class Main extends Activity implements LocationListener {
    static final int HOME=0,TIME=1,WARN=2,RAIN=3,BOLT=4,QUAKE=5;
    static final int NORMAL=0,MENU=1,PLACES=2,PREFS=3,TOWNS=4,DELETE=5,HELP=6,STYLES=7;
    String[] themeNames;
    final Handler ui=new Handler(Looper.getMainLooper());
    final ArrayList<String> saved=new ArrayList<>();
    final ArrayList<Atlas.City> choices=new ArrayList<>();
    final ArrayList<String> options=new ArrayList<>();
    final Radar[] maps=new Radar[2];
    ArrayList<Weather.Quake> events;
    long quakeAt;
    Atlas atlas;
    Atlas.City city,located;
    Weather wx=new Weather();
    private Weather gpsCache=new Weather();
    long preview;
    Screen screen;
    private SharedPreferences settings;
    int theme,sample;
    int page,mode,selected,index,scroll,limit,helpPage;
    boolean tomorrow,active,locating,zoomed,waitingPermission;
    double lat,lon;
    String status="",notice="",failed="",pref="";
    private Session session;
    private LocationManager location;
    private long started;
    private final Runnable hide=()->{notice="";screen.refresh();};
    private final Runnable timeout=()->{cancel();message(getString(R.string.gps_timeout));};
    private final BroadcastReceiver off=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){cancel();}
    };
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        themeNames=getResources().getStringArray(R.array.theme_names);
        try {atlas=new Atlas(getAssets().open("cities.tsv"),getAssets().open("districts.bin"),
                getAssets().open("warning_types.tsv"));}
        catch(Exception e){throw new IllegalStateException(e);}
        settings=getSharedPreferences("sora",MODE_PRIVATE);
        theme=Theme.restore(settings.getInt("theme",Theme.CAT));
        saved.add("gps");
        for(String c:settings.getString("cities","1310100").split(","))
            if(atlas.cities.containsKey(c) && saved.size()<=5 && !saved.contains(c))saved.add(c);
        selected=Math.max(0,saved.indexOf(settings.getString("selected","1310100")));
        screen=new Screen(this);
        location=(LocationManager)getSystemService(LOCATION_SERVICE);
        setContentView(screen);
        select(selected);
        registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF));
    }
    @Override public void onResume(){super.onResume();active=true;screen.refresh();}
    @Override public void onPause(){active=false;cancel();super.onPause();}
    @Override public void onDestroy(){unregisterReceiver(off);ui.removeCallbacksAndMessages(null);super.onDestroy();}

    private void cancel(){
        if(session!=null)session.stop();
        session=null;
        stopLocation();
        status="";
        screen.refresh();
    }
    void message(String msg){
        ui.removeCallbacks(hide);notice=msg;
        ui.postDelayed(hide,4400);
        screen.refresh();
    }
    void select(int i){
        cancel();
        selected=(i+saved.size())%saved.size();
        city=selected==0?located:atlas.cities.get(saved.get(selected));
        settings.edit().putString("selected",saved.get(selected)).apply();
        reload();
    }
    private void reload(){
        scroll=0;preview=0;zoomed=false;failed="";
        maps[0]=maps[1]=null;
        wx=selected==0?gpsCache:new Weather();
        if(city!=null && selected>0) {
            try {wx=Weather.parse(new JSONObject(settings.getString("wx"+city.code,"{}")),city);}
            catch(Exception ignored){failed=getString(R.string.cache_error);}
        }
        screen.refresh();
    }
    private void save(){
        StringBuilder codes=new StringBuilder();
        for(int i=1;i<saved.size();i++) {
            if(i>1)codes.append(',');
            codes.append(saved.get(i));
        }
        settings.edit().putString("cities",codes.toString()).apply();
    }
    String cityLabel(Atlas.City c){
        return c.code.equals("1310100")?getString(R.string.tokyo_chiyoda):c.name;
    }
    String placeName(){
        if(selected!=0)return cityLabel(city);
        return city==null?getString(R.string.current):getString(R.string.current_city,city.name);
    }
    private void refresh(){
        if(!active || !status.isEmpty())return;
        failed="";
        if(page==QUAKE || selected!=0){download();return;}
        if(Build.VERSION.SDK_INT>=23 && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED) {
            waitingPermission=true;
            requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},11);
            return;
        }
        startLocation();
    }
    @Override public void onRequestPermissionsResult(int request,String[] keys,int[] grants){
        if(request==11 && waitingPermission){
            waitingPermission=false;
            if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)
                ui.post(()->{if(active && selected==0) startLocation();});
            else message(getString(R.string.gps_permission));
        }
    }
    private void startLocation(){
        try {
            if(location==null || !location.isProviderEnabled(LocationManager.GPS_PROVIDER)){
                message(getString(R.string.gps_enable));return;
            }
            started=SystemClock.elapsedRealtimeNanos();
            locating=true;
            status=getString(R.string.gps_busy);
            location.requestLocationUpdates(LocationManager.GPS_PROVIDER,1000,0,this,Looper.getMainLooper());
            ui.postDelayed(timeout,45000);
            screen.refresh();
        }catch(RuntimeException e){cancel();message(getString(R.string.gps_error));}
    }
    private void stopLocation(){
        ui.removeCallbacks(timeout);
        if(locating)try{location.removeUpdates(this);}catch(RuntimeException ignored){}
        locating=false;
    }
    @Override public void onLocationChanged(Location p){
        if(!active || !locating || p.getElapsedRealtimeNanos()<started || !p.hasAccuracy() || p.getAccuracy()>250)return;
        stopLocation();
        Atlas.City found=atlas.locate(p.getLatitude(),p.getLongitude());
        if(found==null){cancel();message(getString(R.string.gps_area));return;}
        lat=p.getLatitude();lon=p.getLongitude();
        if(city!=found){city=located=found;gpsCache=new Weather();reload();}
        download();
    }
    @Override public void onProviderDisabled(String provider){if(locating){cancel();message(getString(R.string.gps_disabled));}}
    @Override public void onProviderEnabled(String provider){}
    @Override public void onStatusChanged(String provider,int value,Bundle extras){}

    private void progress(Session job,String label){
        ui.post(()->{if(active && session==job){status=label;screen.refresh();}});
    }
    private String issue(Exception e){
        Log.w("Joyner","Update: "+e.getClass().getSimpleName());
        if(e instanceof UnknownHostException)return getString(R.string.network_error);
        if(e instanceof SSLException)return getString(R.string.https_error);
        if(e instanceof JSONException)return getString(R.string.parse_error);
        return getString(R.string.fetch_error);
    }
    private Weather fetchWeather(Session job,Atlas.City c,String old,StringBuilder errors)throws Exception{
        JSONObject data=new JSONObject(old);
        String office=c.office.equals("014030")?"014100":c.office.equals("460040")?"460100":c.office;
        String[] paths={"warning/data/r8/"+c.office+".json","jmatile/data/wdist/VPFD/"+c.area+".json","forecast/data/forecast/"+office+".json"};
        String[] names={"warnings","vp","daily"},labels=getResources().getStringArray(R.array.download_steps);
        for(int i=0;i<paths.length;i++){
            job.check();
            progress(job,getString(R.string.progress,labels[i],i+1));
            try{
                String raw=job.text(paths[i]);
                JSONObject candidate=new JSONObject(data.toString());
                candidate.put(names[i],i==1?new JSONObject(raw):new JSONArray(raw));
                candidate.put(names[i]+"At",System.currentTimeMillis());
                Weather.parse(candidate,c);
                data=candidate;
            }catch(Exception e){
                job.check();
                if(errors.length()==0) errors.append(issue(e)).append("　");
                errors.append(labels[i]).append(" ");
                if(e instanceof UnknownHostException || e instanceof SSLException) {
                    errors.append(getString(R.string.remaining_skipped)); break;
                }
            }
        }
        return Weather.parse(data,c);
    }
    private void download(){
        final int target=page;
        final Atlas.City c=city;
        final String old=wx.cache.toString();
        final double latitude=selected==0?lat:c.lat,longitude=selected==0?lon:c.lon;
        final Session job=session=new Session();
        status=getString(R.string.downloading);
        screen.refresh();
        job.run(()->{
            try {
                if(target==QUAKE) {
                    ArrayList<Weather.Quake> result=Weather.quakes(new JSONArray(job.text("quake/data/list.json")));
                    finishJob(job,"",()->{events=result;quakeAt=System.currentTimeMillis();scroll=0;});
                } else if(target==RAIN || target==BOLT) {
                    Radar result=Radar.fetch(job,atlas,c,latitude,longitude,target==BOLT);
                    finishJob(job,"",()->{maps[target-RAIN]=result;zoomed=false;});
                } else {
                    StringBuilder errors=new StringBuilder();
                    Weather result=fetchWeather(job,c,old,errors);
                    finishJob(job,errors.toString(),()->{
                        wx=result;
                        if(selected==0)gpsCache=result;
                        else settings.edit().putString("wx"+c.code,result.cache.toString()).apply();
                        scroll=0;preview=0;
                    });
                }
            } catch(Exception e){finishJob(job,issue(e),()->{});}
        });
    }
    private void finishJob(Session job,String err,Runnable apply){
        ui.post(()->{
            if(!active || session!=job)return;
            session=null;status="";
            apply.run();failed=err;
            if(!err.isEmpty())message(err);
            screen.refresh();
        });
    }
    private void previewHour(int step) {
        long now=System.currentTimeMillis();
        long next=ForecastDay.step(wx.slots,now,tomorrow,preview,step);
        if(next==0){message(getString(R.string.refresh_first));return;}
        preview=next;
        tomorrow=!Weather.day(preview).equals(Weather.day(now));
    }
    private void show(int p) {
        mode=NORMAL;page=p;scroll=0;preview=0;tomorrow=false;zoomed=false;screen.refresh();
    }
    private void list(int type,int focus){
        mode=type;options.clear();
        if(mode==MENU){
            String[] menu=getResources().getStringArray(R.array.menu);
            Collections.addAll(options,menu);
            options.set(8,menu[8]+"　"+themeNames[theme]);
        }
        if(mode==STYLES)Collections.addAll(options,themeNames);
        if(mode==PLACES){
            options.add(getString(R.string.gps_option));
            for(int i=1;i<saved.size();i++)options.add(cityLabel(atlas.cities.get(saved.get(i))));
            if(saved.size()<6)options.add(getString(R.string.place_add));
            else options.add(getString(R.string.place_full));
        }
        if(mode==PREFS)options.addAll(atlas.offices);
        if(mode==TOWNS){
            choices.clear();
            for(Atlas.City c:atlas.cities.values()) if(c.pref.equals(pref)){
                choices.add(c);options.add(saved.contains(c.code)?getString(R.string.registered,cityLabel(c)):cityLabel(c));
            }
        }
        if(mode==DELETE){options.add(getString(R.string.cancel));options.add(getString(R.string.delete_city,atlas.cities.get(saved.get(deleting)).name));}
        index=Math.min(focus,options.size()-1);screen.refresh();
    }
    private int deleting,returnMode,returnIndex;
    private boolean styleFromMenu;
    private void styles(boolean fromMenu){
        styleFromMenu=fromMenu;
        sample=0;
        list(STYLES,theme);
    }
    private void toggleMenu(){
        notice="";
        if(mode==MENU){
            if(returnMode==NORMAL || returnMode==HELP){
                mode=returnMode;
                screen.refresh();
            }else list(returnMode,returnIndex);
            return;
        }
        if(!status.isEmpty())cancel();
        returnMode=mode;
        returnIndex=index;
        list(MENU,mode==STYLES?8:mode==HELP?7:mode==NORMAL?page:6);
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        CornerKeys.Action action=CornerKeys.action(event.getKeyCode());
        if(action==null)return super.dispatchKeyEvent(event);
        if(!active || event.getAction()!=KeyEvent.ACTION_DOWN || event.getRepeatCount()!=0)return true;
        if(action==CornerKeys.Action.MENU){toggleMenu();return true;}
        if(!status.isEmpty())return true;
        notice="";
        if(action==CornerKeys.Action.PLACES){
            list(PLACES,selected);
        }else{
            show(HOME);
            tomorrow=action==CornerKeys.Action.TOMORROW;
            screen.refresh();
        }
        return true;
    }
    private void choose(){
        switch(mode){
            case MENU:
                if(index<6)show(index);
                else if(index==6) list(PLACES,selected);
                else if(index==7){mode=HELP;helpPage=0;}
                else styles(true);
                break;
            case STYLES:
                theme=index;
                settings.edit().putInt("theme",theme).apply();
                // Keep the forecast slot on screen when comparing the different illustrations.
                mode=NORMAL;
                if(page!=HOME)show(HOME);
                break;
            case PLACES:
                if(index<saved.size()){select(index);show(HOME);}
                else if(saved.size()<6)list(PREFS,0);
                else message(getString(R.string.delete_hint));
                break;
            case PREFS:pref=options.get(index);list(TOWNS,0);break;
            case TOWNS:
                String code=choices.get(index).code;
                if(!saved.contains(code) && saved.size()<6){saved.add(code);save();}
                select(saved.indexOf(code));show(HOME);break;
            case DELETE:
                if(index==1) {
                    String prev=saved.get(selected);
                    String removed=saved.remove(deleting);
                    settings.edit().remove("wx"+removed).apply();
                    save();select(saved.contains(prev)?saved.indexOf(prev):Math.min(deleting,saved.size()-1));
                }
                list(PLACES,selected);break;
        }
    }
    @Override public void onBackPressed(){
        if(!status.isEmpty()){cancel();message(getString(R.string.stopped));return;}
        switch(mode){
            case MENU:toggleMenu();return;
            case STYLES:
                if(styleFromMenu){returnMode=NORMAL;list(MENU,8);}
                else {mode=NORMAL;screen.refresh();}
                return;
            case TOWNS:list(PREFS,atlas.offices.indexOf(pref));return;
            case PREFS:case DELETE:list(PLACES,selected);return;
            case NORMAL:if(page==HOME && !tomorrow && preview==0){super.onBackPressed();return;}break;
        }
        show(mode==NORMAL?HOME:page);
    }
    @Override public boolean onKeyDown(int key,KeyEvent event){
        boolean ok=key==KeyEvent.KEYCODE_DPAD_CENTER || key==KeyEvent.KEYCODE_ENTER || key==KeyEvent.KEYCODE_NUMPAD_ENTER;
        int digit=key>=KeyEvent.KEYCODE_0 && key<=KeyEvent.KEYCODE_9?key-KeyEvent.KEYCODE_0:-1;
        int dx=key==KeyEvent.KEYCODE_DPAD_LEFT?-1:key==KeyEvent.KEYCODE_DPAD_RIGHT?1:0;
        int dy=key==KeyEvent.KEYCODE_DPAD_UP?-1:key==KeyEvent.KEYCODE_DPAD_DOWN?1:0;
        if(key==KeyEvent.KEYCODE_BACK || key==KeyEvent.KEYCODE_CLEAR || key==KeyEvent.KEYCODE_DEL){
            if(event.getRepeatCount()==0)onBackPressed();return true;
        }
        if(!ok && digit<0 && dx==0 && dy==0 && key!=KeyEvent.KEYCODE_POUND && key!=KeyEvent.KEYCODE_STAR)
            return super.onKeyDown(key,event);
        if(digit==7){
            if(active && event.getRepeatCount()==0)toggleMenu();
            return true;
        }
        if(!active || !status.isEmpty() || (event.getRepeatCount()>0 && dx==0 && dy==0))return true;
        notice="";
        if(digit==0){list(PLACES,selected);}
        else if(digit==9){if(mode!=STYLES)styles(mode==MENU);}
        else if(digit==8){mode=HELP;helpPage=0;}
        else if(digit>=1 && digit<=6){show(digit-1);}
        else if(mode==HELP) {
            helpPage=(helpPage+dx+dy+(ok?1:0)+Screen.HELP_PAGES.length)%Screen.HELP_PAGES.length;
        }else if(mode!=NORMAL){
            if(ok)choose();
            else if(mode==PLACES && key==KeyEvent.KEYCODE_POUND && index>0 && index<saved.size()){
                deleting=index;list(DELETE,0);
            }else if(dy!=0)index=(index+dy+options.size())%options.size();
            else if(dx!=0 && mode==STYLES)sample=(sample+dx+Theme.SAMPLES.length)%Theme.SAMPLES.length;
            else if(dx!=0)index=Math.max(0,Math.min(options.size()-1,index+dx*8));
        }else if(ok)refresh();
        else if(dx!=0 && page!=QUAKE)select(selected+dx);
        else if(page==HOME && dy!=0){preview=0;tomorrow=!tomorrow;}
        else if(page==HOME && (key==KeyEvent.KEYCODE_POUND || key==KeyEvent.KEYCODE_STAR))
            previewHour(key==KeyEvent.KEYCODE_POUND?1:-1);
        else if((page==RAIN || page==BOLT) && dy!=0)zoomed=!zoomed;
        else scroll=Math.max(0,Math.min(limit,scroll+dy+dx*5));
        screen.refresh();
        return true;
    }
}
