package com.shashiyat.travellogbook;
import android.content.*;import android.location.*;import java.util.*;import org.json.*;
final class PlaceBook {
 static JSONArray list(Context c){try{return new JSONArray(c.getSharedPreferences("places",0).getString("items","[]"));}catch(Exception ex){return new JSONArray();}}
 static int nearest(JSONArray l,double a,double b){int idx=-1;double best=Double.MAX_VALUE;for(int i=0;i<l.length();i++){JSONObject x=l.optJSONObject(i);if(x==null)continue;double d=TrackMath.meters(a,b,x.optDouble("lat"),x.optDouble("lon"));if(d<=x.optDouble("radius",100)&&d<best){best=d;idx=i;}}return idx;}
 static String coord(double a,double b){return String.format(Locale.US,"%.5f, %.5f",a,b);}
 static String key(double a,double b){return String.format(Locale.US,"%.4f,%.4f",a,b);}
 static String known(Context c,double a,double b){JSONArray l=list(c);int i=nearest(l,a,b);return i<0?"":l.optJSONObject(i).optString("name");}
 static String cached(Context c,double a,double b){String n=known(c,a,b);return n.isEmpty()?c.getSharedPreferences("placecache",0).getString(key(a,b),""):n;}
 static boolean online(Context c){return c.getSharedPreferences("settings",0).getBoolean("autoNames",false);}
 @SuppressWarnings("deprecation") static String lookup(Context c,double a,double b){String n=cached(c,a,b);if(!n.isEmpty()||!online(c))return n;try{List<Address> l=new Geocoder(c,Locale.getDefault()).getFromLocation(a,b,1);if(l!=null&&!l.isEmpty()){Address x=l.get(0);String sub=x.getSubLocality(),town=x.getLocality();n=sub!=null&&town!=null&&!sub.equals(town)?sub+", "+town:town!=null?town:sub!=null?sub:x.getAddressLine(0);if(n!=null&&!n.trim().isEmpty()){c.getSharedPreferences("placecache",0).edit().putString(key(a,b),n).apply();return n;}}}catch(Exception ignored){}return "";}
 static synchronized void save(Context c,double a,double b,String name,boolean separate)throws JSONException{JSONArray l=list(c);int idx=separate?-1:nearest(l,a,b);JSONObject x=idx<0?new JSONObject():l.getJSONObject(idx);if(idx<0){x.put("lat",a);x.put("lon",b);x.put("radius",50);}x.put("name",name);if(idx<0)l.put(x);else l.put(idx,x);if(!c.getSharedPreferences("places",0).edit().putString("items",l.toString()).commit())throw new JSONException("स्थान सेव नहीं हुआ");}
}
