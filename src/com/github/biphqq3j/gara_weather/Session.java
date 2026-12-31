package com.github.biphqq3j.gara_weather;

import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;

// One explicit key press owns a single serial worker. No scheduling or retries.
final class Session {
    private volatile HttpsURLConnection connection;
    private volatile boolean stopped;
    private volatile Thread worker;

    void run(Runnable body) {
        worker=new Thread(body,"Joyner-update");
        worker.start();
    }
    void stop() {
        stopped=true;
        Thread t=worker;
        if(t!=null) t.interrupt();
        HttpsURLConnection active=connection;
        if(active!=null) new Thread(active::disconnect,"Joyner-close").start();
    }
    void check() throws InterruptedIOException {
        if(stopped) throw new InterruptedIOException();
    }
    String text(String path) throws IOException { return new String(get(path),"UTF-8"); }
    byte[] get(String path) throws IOException {
        check();
        HttpsURLConnection c=(HttpsURLConnection)new URL("https://www.jma.go.jp/bosai/"+path).openConnection();
        connection=c;
        try {
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestProperty("User-Agent","Joyner (Android; manual refresh)");
            c.setConnectTimeout(10000);
            c.setReadTimeout(12000);
            check();
            int response=c.getResponseCode();
            if(response!=200) throw new IOException("HTTP "+response);
            check();
            try (InputStream in=c.getInputStream()) {
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buf=new byte[8192];
                for(int n;(n=in.read(buf))!=-1;) {
                    check();
                    if(out.size()+n>6*1024*1024) throw new IOException("Too large");
                    out.write(buf,0,n);
                }
                return out.toByteArray();
            }
        } finally {
            connection=null;
            c.disconnect();
        }
    }
}
