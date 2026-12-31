package com.github.biphqq3j.gara_weather;

import android.graphics.*;
import org.json.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

final class Radar {
    static final int SIZE=640;
    static final double WORLD=256*256, SCALE=SIZE/248.0;
    static final String ROOT="jmatile/data/nowc/";
    final Bitmap image;
    final long at;
    long strikesAt;
    int ground, cloud;
    boolean hasLayer, hasStrikes;
    final double cx,cy,km;
    final String code;
    private final Canvas canvas;
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static double x(double lon) {return WORLD*(lon+180)/360;}
    private static double y(double lat) {return WORLD*(0.5-Math.log(Math.tan(Math.toRadians(45+lat/2)))/(2*Math.PI));}
    private float sx(double lon){return (float)((x(lon)-cx)*SCALE+SIZE/2);}
    private float sy(double lat){return (float)((y(lat)-cy)*SCALE+SIZE/2);}
    private Radar(Atlas.City city, double lat,double lon,long time) {
        cx=x(lon);cy=y(lat);at=time;code=city.code;
        km=40075*Math.cos(Math.toRadians(lat))*248/WORLD;
        image=Bitmap.createBitmap(SIZE,SIZE,Bitmap.Config.ARGB_8888);
        canvas=new Canvas(image);
        canvas.drawColor(0xffa5d4e6);
    }
    private void land(Atlas atlas,double lat,double lon) {
        Path path=new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        atlas.visit(lon-0.7,lat-0.7,lon+0.7,lat+0.7,(id,x,y)->{
            path.moveTo(sx(x[0]),sy(y[0]));
            float px=sx(x[0]),py=sy(y[0]);
            for(int i=1;i<x.length;i++) {
                float a=sx(x[i]),b=sy(y[i]);
                if(Math.abs(px-a)+Math.abs(py-b)<1.4) continue;
                path.lineTo(a,b);px=a;py=b;
            }
            path.close();
        });
        pen.setColor(0xffe8edd8);
        canvas.drawPath(path,pen);
        pen.setColor(0xff8fafab);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.3f);
        canvas.drawPath(path,pen);
        pen.setStyle(Paint.Style.FILL);
    }
    static final class Label {
        final String name;
        final float x,y;
        Label(String name,float x,float y){this.name=name;this.x=x;this.y=y;}
    }
    final ArrayList<Label> labels=new ArrayList<>();
    private void labels(Atlas atlas) {
        ArrayList<RectF> used=new ArrayList<>();
        used.add(new RectF(220,245,420,395));

        for(Atlas.City c:atlas.cities.values()){
            if(c.code.equals(code) || !(c.name.endsWith("市") || c.name.endsWith("区") || c.name.endsWith("町"))) continue;
            float x=sx(c.lon),y=sy(c.lat),w=c.name.length()*14;
            if(x<w+5 || x>SIZE-w-5 || y<28 || y>SIZE-30) continue;
            RectF box=new RectF(x-w-22,y-36,x+w+22,y+36);
            boolean ok=true;
            for(RectF prev:used) if(RectF.intersects(prev,box)) {ok=false;break;}
            if(!ok)continue;
            used.add(box);
            labels.add(new Label(c.name,x,y));
        }
        pen.setColor(0xff26364b);canvas.drawCircle(320,320,13,pen);
        pen.setColor(Color.WHITE);canvas.drawCircle(320,320,10,pen);
        pen.setColor(0xffec5254);canvas.drawCircle(320,320,7,pen);
    }
    static String latest(JSONArray times,String element) throws Exception {
        String best="";
        for(int i=0;i<times.length();i++){
            JSONObject t=times.getJSONObject(i);
            String base=t.getString("basetime");
            if(!base.equals(t.getString("validtime")) || !base.matches("[0-9]{14}") || best.compareTo(base)>=0) continue;
            JSONArray elements=t.getJSONArray("elements");
            for(int j=0;j<elements.length();j++) if(element.equals(elements.getString(j))) best=base;
        }
        if(best.isEmpty())throw new IOException("No data");
        return best;
    }
    static long utc(String t) throws Exception {
        SimpleDateFormat f=new SimpleDateFormat("yyyyMMddHHmmss",Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));return f.parse(t).getTime();
    }
    static String path(String t,String layer){return ROOT+t+"/none/"+t+"/surf/"+layer+"/";}
    private void overlay(Session s,String prefix) throws Exception {
        int x0=(int)((cx-124)/256), y0=(int)((cy-124)/256);
        int x1=(int)((cx+124)/256), y1=(int)((cy+124)/256);
        Bitmap layer=Bitmap.createBitmap(SIZE,SIZE,Bitmap.Config.ARGB_8888);
        Canvas tiles=new Canvas(layer);
        for(int x=x0;x<=x1;x++) for(int y=y0;y<=y1;y++){
            byte[] buf=s.get(prefix+"8/"+x+"/"+y+".png");
            Bitmap tile=BitmapFactory.decodeByteArray(buf,0,buf.length);
            if(tile==null) throw new IOException("tile");
            float left=(float)((x*256-cx)*SCALE+320),top=(float)((y*256-cy)*SCALE+320);
            tiles.drawBitmap(tile,null,new RectF(left,top,left+(float)(256*SCALE),top+(float)(256*SCALE)),null);
            tile.recycle();
        }
        pen.setAlpha(200);canvas.drawBitmap(layer,0,0,pen);pen.setAlpha(255);
        layer.recycle();
        hasLayer=true;
    }
    private void lightning(Session s,String t) throws Exception {
        JSONObject geo=new JSONObject(s.text(path(t,"liden")+"data.geojson"));
        if("NoData".equals(geo.optString("notes")))return;
        JSONArray list=geo.getJSONArray("features");
        strikesAt=utc(t);
        for(int i=0;i<list.length();i++){
            JSONObject feature=list.getJSONObject(i);
            JSONArray xy=feature.getJSONObject("geometry").getJSONArray("coordinates");
            float px=sx(xy.getDouble(0)),py=sy(xy.getDouble(1));
            if(px<0 || px>=SIZE || py<0 || py>=SIZE)continue;
            boolean cg=feature.getJSONObject("properties").getInt("type")==4;
            if(cg)ground++;else cloud++;
            for(int k=0;k<2;k++) {
                pen.setColor(k==0?0xff312641:0xfffff500);
                pen.setStrokeWidth(k==0?9:4);
                int w=k==0?11:7;
                if(cg)canvas.drawRect(px-w,py-w,px+w,py+w,pen);
                else {
                    canvas.drawLine(px-8,py-8,px+8,py+8,pen);
                    canvas.drawLine(px+8,py-8,px-8,py+8,pen);
                }
            }
        }
        hasStrikes=true;
    }
    static Radar fetch(Session s,Atlas atlas,Atlas.City city,double lat,double lon,boolean thunder) throws Exception {
        JSONArray times=new JSONArray(s.text(ROOT+"targetTimes_N"+(thunder?3:1)+".json"));
        String layer=thunder?"thns":"hrpns",t=latest(times,layer);
        Radar map=new Radar(city,lat,lon,utc(t));
        map.land(atlas,lat,lon);
        try {map.overlay(s,path(t,layer));} catch(IOException e){if(!thunder)throw e;}
        map.labels(atlas);
        if(thunder) {
            try {map.lightning(s,latest(times,"liden"));}
            catch(Exception e){if(!map.hasLayer) throw e;}
        }
        s.check();
        if(!map.hasLayer && !map.hasStrikes)throw new IOException("No data");
        return map;
    }
}
