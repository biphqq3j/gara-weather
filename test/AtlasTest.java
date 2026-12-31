package com.github.biphqq3j.gara_weather;

import java.io.*;

public class AtlasTest {
    public static void main(String[] args)throws Exception {
        Atlas atlas=new Atlas(new FileInputStream("assets/cities.tsv"),new FileInputStream("assets/districts.bin"),
                new FileInputStream("assets/warning_types.tsv"));
        if(atlas.cities.size()!=1805 || atlas.offices.size()!=58)throw new AssertionError("incomplete atlas");
        String[] ids={"1310100","0110000","2710000","4720100","4013000","0410001","0120700","2310000","1410012","3410100"};
        double[][] coords={{35.6812,139.7671},{43.0686,141.3508},{34.702,135.495},{26.212,127.679},
            {33.590,130.420},{38.260,140.882},{42.918,143.202},{35.17,136.88},{35.465,139.622},{34.395,132.455}};
        for(int i=0;i<ids.length;i++){
            Atlas.City c=atlas.locate(coords[i][0],coords[i][1]);
            if(c==null || !ids[i].equals(c.code))throw new AssertionError(ids[i]+" != "+(c==null?"null":c.code));
        }
        if(atlas.locate(0,0)!=null || atlas.locate(35.1,145.0)!=null)throw new AssertionError("foreign/sea point");
        System.out.println("Atlas: "+atlas.cities.size()+" areas, "+ids.length+" cities + 2 outside passed");
    }
}
