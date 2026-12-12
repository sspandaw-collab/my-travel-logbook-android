package com.shashiyat.travellogbook;
import java.time.*;
import java.util.*;
final class TrackMath {
    static final ZoneId ZONE=ZoneId.of("Asia/Kolkata");
    static String duration(long ms){long sec=Math.max(0,ms)/1000;return String.format(Locale.US,"%d h %02d min %02d sec",sec/3600,(sec/60)%60,sec%60);}
    static String day(long t){return Instant.ofEpochMilli(t).atZone(ZONE).toLocalDate().toString();}
    static long midnightAfter(long t){return Instant.ofEpochMilli(t).atZone(ZONE).toLocalDate().plusDays(1).atStartOfDay(ZONE).toInstant().toEpochMilli();}
    static double meters(double a,double b,double c,double d){double x=Math.toRadians(c-a), y=Math.toRadians(d-b); double h=Math.pow(Math.sin(x/2),2)+Math.cos(Math.toRadians(a))*Math.cos(Math.toRadians(c))*Math.pow(Math.sin(y/2),2);return 6371000*2*Math.asin(Math.sqrt(Math.min(1,h)));}
    static class Edge {long start,end;double a,b,c,d,m;String kind,mode; Edge(long s,long e,double a,double b,double c,double d,double m,String k,String mode){start=s;end=e;this.a=a;this.b=b;this.c=c;this.d=d;this.m=m;kind=k;this.mode=mode;}}
    static Edge clip(Edge e,long start,long end){long s=Math.max(start,e.start),t=Math.min(end,e.end);if(t<=s||e.end<=e.start)return null;double f=(s-e.start)/(double)(e.end-e.start),g=(t-e.start)/(double)(e.end-e.start);return new Edge(s,t,e.a+(e.c-e.a)*f,e.b+(e.d-e.b)*f,e.a+(e.c-e.a)*g,e.b+(e.d-e.b)*g,"MOVE".equals(e.kind)?e.m*(g-f):0,e.kind,e.mode);}
    static List<Edge> split(Edge e){List<Edge> list=new ArrayList<>();long s=e.start; if(e.end<=s)return list;while(s<e.end){long end=Math.min(e.end,midnightAfter(s));double f=(s-e.start)/(double)(e.end-e.start),g=(end-e.start)/(double)(e.end-e.start);list.add(new Edge(s,end,e.a+(e.c-e.a)*f,e.b+(e.d-e.b)*f,e.a+(e.c-e.a)*g,e.b+(e.d-e.b)*g,e.m*(g-f),e.kind,e.mode));s=end;}return list;}
}
