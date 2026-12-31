package com.github.biphqq3j.gara_weather;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;

final class Atlas {
    static final class City {
        final String code, name, area, region, office, pref;
        final double lat, lon;
        final List<String> warningTypes;
        City(String row,Map<String,List<String>> types) throws IOException {
            String[] a = row.split("\t");
            code=a[0]; name=a[1]; area=a[2]; region=a[3]; office=a[4]; pref=a[5];
            lat=Double.parseDouble(a[6]); lon=Double.parseDouble(a[7]);
            warningTypes=types.get(office);
            if(warningTypes==null)throw new IOException("Missing warning types for "+office);
        }
        String zone() {
            return pref.endsWith("地方") || pref.equals(region) || region.endsWith("地方")
                    ? region : pref.replace("（奄美地方除く）","") + " " + region;
        }
    }
    final LinkedHashMap<String,City> cities = new LinkedHashMap<>();
    final ArrayList<String> offices = new ArrayList<>();
    private final HashMap<Integer,City> ids = new HashMap<>();
    private final byte[] shapes;
    Atlas(InputStream tsv, InputStream data, InputStream warnings) throws IOException {
        Map<String,List<String>> types=new HashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(warnings,"UTF-8"))) {
            String line;
            while ((line=r.readLine())!=null) {
                String[] fields=line.split("\t");
                types.put(fields[0],Arrays.asList(fields[1].split(",")));
            }
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(tsv,"UTF-8"))) {
            String row;
            while ((row = r.readLine()) != null) {
                City c = new City(row,types);
                cities.put(c.code,c);
                ids.put(Integer.valueOf(c.code),c);
                if (!offices.contains(c.pref)) offices.add(c.pref);
            }
        }
        Collections.sort(offices, (a,b) -> officeId(a).compareTo(officeId(b)));
        try (InputStream s = data) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[32768];
            for(int n; (n=s.read(buf))!=-1;) out.write(buf,0,n);
            shapes=out.toByteArray();
        }
    }
    String officeId(String name) {
        for (City c:cities.values()) if (c.pref.equals(name)) return c.office;
        return "";
    }
    interface Ring { void visit(int id, double[] x, double[] y); }
    // Read only rings intersecting the viewport. Hole rings use even-odd fill.
    void visit(double west,double south,double east,double north,Ring visitor) {
        ByteBuffer b=ByteBuffer.wrap(shapes);
        for(int id;(id=b.getInt())!=0;) {
            int x=b.getInt(),y=b.getInt(),x2=b.getInt(),y2=b.getInt(),n=b.getInt();
            if(x>east*10000 || y>north*10000 || x2<west*10000 || y2<south*10000) {
                b.position(b.position()+4*n);
                continue;
            }
            double[] xs=new double[n],ys=new double[n];
            for(int i=0;i<n;i++) {
                xs[i]=(x+b.getChar())/10000.0;
                ys[i]=(y+b.getChar())/10000.0;
            }
            visitor.visit(id,xs,ys);
        }
    }
    City locate(double lat,double lon) {
        HashSet<Integer> inside=new HashSet<>();
        visit(lon,lat,lon,lat,(id,x,y)->{
            boolean hit=false;
            for (int i=0,j=x.length-1;i<x.length;j=i++)
                if ((y[i]>lat)!=(y[j]>lat) && lon<(x[j]-x[i])*(lat-y[i])/(y[j]-y[i])+x[i]) hit=!hit;
            if (hit && !inside.add(id)) inside.remove(id);
        });
        return inside.size()==1 ? ids.get(inside.iterator().next()) : null;
    }
}
