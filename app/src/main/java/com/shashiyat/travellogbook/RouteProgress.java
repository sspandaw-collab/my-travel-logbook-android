package com.shashiyat.travellogbook;
import java.util.*;
/** Route distance uses cumulative geometry, not straight-line distance to destination.
 * Suppress estimates when off route, at ambiguous overlapping segments, or across a gap. */
final class RouteProgress {
 final List<double[]> edges; final double[] cumulative; final boolean continuous;
 RouteProgress(List<double[]> e){edges=e;cumulative=new double[e.size()+1];boolean ok=!e.isEmpty();for(int i=0;i<e.size();i++){double[] a=e.get(i);cumulative[i+1]=cumulative[i]+TrackMath.meters(a[0],a[1],a[2],a[3]);if(i>0&&RouteGeometry.gap(e.get(i-1),a))ok=false;}continuous=ok;}
 static final class Match {final boolean reliable;final double remaining;Match(boolean r,double m){reliable=r;remaining=m;}}
 Match match(double lat,double lon,double accuracy){if(!continuous||!Double.isFinite(accuracy)||accuracy<=0||accuracy>35)return new Match(false,0);double best=Double.POSITIVE_INFINITY,along=0;double[] ds=new double[edges.size()],as=new double[edges.size()];double cos=Math.cos(Math.toRadians(lat)),scale=111195;for(int i=0;i<edges.size();i++){double[] e=edges.get(i);double ax=(e[1]-lon)*scale*cos,ay=(e[0]-lat)*scale,bx=(e[3]-lon)*scale*cos,by=(e[2]-lat)*scale,dx=bx-ax,dy=by-ay,den=dx*dx+dy*dy;double t=den==0?0:Math.max(0,Math.min(1,-(ax*dx+ay*dy)/den));double d=Math.hypot(ax+t*dx,ay+t*dy),a=cumulative[i]+t*(cumulative[i+1]-cumulative[i]);ds[i]=d;as[i]=a;if(d<best){best=d;along=a;}}
 if(best>Math.max(40,accuracy*2))return new Match(false,0);for(int i=0;i<ds.length;i++)if(ds[i]<=best+Math.max(10,accuracy)&&Math.abs(as[i]-along)>200)return new Match(false,0);return new Match(true,Math.max(0,cumulative[edges.size()]-along));}
 static long minutes(double meters,int kmh){return (long)Math.ceil(Math.max(0,meters)*.06/Math.max(1,kmh));}
}
