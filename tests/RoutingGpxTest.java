package com.shashiyat.travellogbook;
import java.util.*;import java.io.*;import java.util.zip.*;import java.nio.charset.StandardCharsets;
public class RoutingGpxTest {
 public static void main(String[] args)throws Exception{
 String g="<?xml version='1.0'?><gpx xmlns='http://www.topografix.com/GPX/1/1'><wpt lat='1' lon='2'/><trk><trkseg><trkpt lat='19' lon='82'/><trkpt lat='19.01' lon='82.01'/></trkseg><trkseg><trkpt lat='20' lon='83'/><trkpt lat='20.01' lon='83.01'/></trkseg></trk></gpx>";
 List<double[]> e=RoutingGpx.parse(g);if(e.size()!=2||e.get(1)[0]!=20)throw new AssertionError("segments bridged");
 ByteArrayOutputStream out=new ByteArrayOutputStream();out.write("z64".getBytes(StandardCharsets.UTF_8));try(GZIPOutputStream gz=new GZIPOutputStream(out)){gz.write(g.getBytes(StandardCharsets.UTF_8));}if(RoutingGpx.parse(Base64.getMimeEncoder().encodeToString(out.toByteArray())).size()!=2)throw new AssertionError("compression");
 for(String x:new String[]{"segment data missing","<gpx/>","<!DOCTYPE gpx SYSTEM 'file:///tmp/test'><gpx/>","<gpx><trkseg><trkpt lat='NaN' lon='82'/></trkseg></gpx>"}){boolean failed=false;try{RoutingGpx.parse(x);}catch(Exception ex){failed=true;}if(!failed)throw new AssertionError("invalid route accepted");}
 System.out.println("RoutingGpxTest passed");
 }
}
