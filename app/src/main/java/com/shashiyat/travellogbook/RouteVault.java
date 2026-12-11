package com.shashiyat.travellogbook;
import android.content.Context;import android.util.AtomicFile;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import org.json.*;
/** Separate local file: existing travel.db schema and record IDs remain intact. */
final class RouteVault {
 final AtomicFile file;
 RouteVault(Context c){file=new AtomicFile(new File(c.getFilesDir(),"saved-routes.json"));}
 JSONArray read() throws Exception {try{return new JSONArray(new String(file.readFully(),StandardCharsets.UTF_8));}catch(FileNotFoundException e){return new JSONArray();}}
 void write(JSONArray a)throws Exception{validate(a);FileOutputStream out=file.startWrite();try{out.write(a.toString().getBytes(StandardCharsets.UTF_8));file.finishWrite(out);}catch(Exception e){file.failWrite(out);throw e;}}
 static void validate(JSONArray a)throws JSONException{Set<String> ids=new HashSet<>();for(int i=0;i<a.length();i++){JSONObject r=a.getJSONObject(i);if(r.getString("name").trim().isEmpty()||!ids.add(r.getString("id")))throw new JSONException("Invalid route");r.getString("day");double m=r.getDouble("meters");if(!Double.isFinite(m)||m<0)throw new JSONException("Invalid distance");JSONArray es=r.getJSONArray("edges");if(es.length()==0)throw new JSONException("Empty route");for(int j=0;j<es.length();j++){JSONArray e=es.getJSONArray(j);if(e.length()!=4)throw new JSONException("Invalid edge");for(int k=0;k<4;k++){double n=e.getDouble(k);if(!Double.isFinite(n)||Math.abs(n)>(k%2==0?90:180))throw new JSONException("Invalid coordinates");}}}}
 JSONObject get(String id)throws Exception{JSONArray a=read();for(int i=0;i<a.length();i++){JSONObject r=a.getJSONObject(i);if(r.getString("id").equals(id))return r;}throw new IOException("Route not found");}
 void save(String name,String day,List<TrackMath.Edge> edges)throws Exception{if(edges.isEmpty())throw new IOException("No travel");JSONArray a=read(),es=new JSONArray();double m=0;for(TrackMath.Edge e:edges){es.put(new JSONArray().put(e.a).put(e.b).put(e.c).put(e.d));m+=e.m;}JSONObject r=new JSONObject().put("id",UUID.randomUUID().toString()).put("name",name.trim()).put("day",day).put("meters",m).put("edges",es);a.put(r);write(a);}
 void remove(String id)throws Exception{JSONArray a=read();for(int i=0;i<a.length();i++){if(a.getJSONObject(i).getString("id").equals(id)){a.remove(i);write(a);return;}}}
 static List<double[]> edges(JSONObject r,boolean reverse)throws JSONException{List<double[]> a=new ArrayList<>();JSONArray es=r.getJSONArray("edges");for(int i=0;i<es.length();i++){JSONArray e=es.getJSONArray(reverse?es.length()-1-i:i);a.add(reverse?new double[]{e.getDouble(2),e.getDouble(3),e.getDouble(0),e.getDouble(1)}:new double[]{e.getDouble(0),e.getDouble(1),e.getDouble(2),e.getDouble(3)});}return a;}
}
