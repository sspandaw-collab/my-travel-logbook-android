package com.shashiyat.travellogbook;
import java.util.*;
/** Use BRouter-provided commands only; verify the offset against the track coordinate. */
final class TurnHints {
 static final class Raw {final int index;final double lat,lon;final String code;Raw(int i,double a,double b,String c){index=i;lat=a;lon=b;code=c;}}
 static final class Hint {final double along;final String code;Hint(double a,String c){along=a;code=c;}}
 static String hindi(String c){switch(c){case "TL":return "बाएं मुड़ें";case "TR":return "दाएं मुड़ें";case "TSHL":return "तेज बाएं मोड़";case "TSHR":return "तेज दाएं मोड़";case "TSLL":return "हल्का बाएं मुड़ें";case "TSLR":return "हल्का दाएं मुड़ें";case "KL":case "EL":return "बाईं ओर रहें";case "KR":case "ER":return "दाईं ओर रहें";case "C":return "सीधे चलें";case "TU":case "TLU":case "TRU":return "जहां अनुमति हो यू-टर्न लें";default:if(c.matches("RN[DL]B[1-9][0-9]?"))return "गोलचक्कर से निकास संख्या "+c.substring(4)+" लें";return null;}}
 static List<Hint> resolve(List<double[]> points,List<double[]> edges,List<Raw> raw){List<Hint> out=new ArrayList<>();if(points.size()<2)return out;double[] cum=new double[points.size()];for(int i=1;i<points.size();i++){double[] a=points.get(i-1),b=points.get(i);cum[i]=cum[i-1]+TrackMath.meters(a[0],a[1],b[0],b[1]);}RouteProgress p=new RouteProgress(edges);if(!p.continuous||Math.abs(cum[cum.length-1]-p.cumulative[edges.size()])>1)return out;for(Raw r:raw){if(r.index<0||r.index>=points.size()||hindi(r.code)==null)continue;double[] pt=points.get(r.index);if(TrackMath.meters(pt[0],pt[1],r.lat,r.lon)>5)continue;out.add(new Hint(cum[r.index],r.code));}out.sort(Comparator.comparingDouble(h->h.along));return out;}
 static int next(List<Hint> hints,double along){for(int i=0;i<hints.size();i++)if(hints.get(i).along>=along+8)return i;return -1;}
 static String distance(double m){return m>=1000?String.format(Locale.US,"%.1f किलोमीटर",m/1000):Math.max(10,Math.round(m/10)*10)+" मीटर";}
}
