package com.github.biphqq3j.gara_weather;

import java.io.*;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.NodeList;

public final class ThemeTest {
    private static String[] sights() throws Exception{
        NodeList items=DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(new File("res/values/sights.xml")).getElementsByTagName("item");
        String[] values=new String[items.getLength()];
        for(int i=0;i<values.length;i++)values[i]=items.item(i).getTextContent();
        return values;
    }
    public static void main(String[] args)throws Exception{
        for(int mode=0;mode<3;mode++){
            if(Theme.restore(mode)!=mode || Theme.ACCENT[mode]==0 || Theme.TINT[mode]==0)
                throw new AssertionError("mode "+mode);
        }
        if(Theme.restore(-1)!=Theme.CAT || Theme.restore(3)!=Theme.CAT || Theme.region(null)!=0)
            throw new AssertionError("invalid preference or no GPS fix");
        Atlas atlas=new Atlas(new FileInputStream("assets/cities.tsv"),new FileInputStream("assets/districts.bin"),
                new FileInputStream("assets/warning_types.tsv"));
        String[] names=sights();
        Set<Integer> used=new HashSet<>();
        for(Atlas.City city:atlas.cities.values()){
            int region=Theme.region(city);
            if(region<1 || region>47 || names[region].isEmpty())throw new AssertionError(city.name);
            used.add(region);
        }
        if(used.size()!=47 || names.length!=48)throw new AssertionError("landmarks");
        int[] regions={1,13,20,27,47};
        String[] ids={"0110000","1310100","2020111","2710000","4720100"};
        for(int i=0;i<ids.length;i++)
            if(Theme.region(atlas.cities.get(ids[i]))!=regions[i])throw new AssertionError(ids[i]);
        int[] kinds={0,0,2,3,0,1};
        for(int i=0;i<kinds.length;i++){
            Theme.Sample sample=Theme.SAMPLES[i];
            if(sample.region<1 || sample.region>47 || sample.sky.isEmpty()
                    || Theme.outfit(kinds[i],sample.temp,sample.night)!=i)throw new AssertionError("sample "+i);
        }
        if(Theme.outfit(2,31,false)!=2 || Theme.outfit(0,31,true)!=4 || Theme.outfit(3,8,true)!=3)
            throw new AssertionError("weather priority");
        System.out.println("3 modes, 6 outfits, 47 sights across "+atlas.cities.size()+" areas");
    }
}
