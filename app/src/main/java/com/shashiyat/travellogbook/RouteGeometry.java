package com.shashiyat.travellogbook;
import java.util.*;
/** Local geometry only; never synthesizes roads or fills missing GPS records. */
final class RouteGeometry {
 static double distance(double lat,double lon,double[] e){
  double scale=111195.0, cos=Math.cos(Math.toRadians(lat));
  double ax=(e[1]-lon)*scale*cos,ay=(e[0]-lat)*scale,bx=(e[3]-lon)*scale*cos,by=(e[2]-lat)*scale;
  double dx=bx-ax,dy=by-ay,den=dx*dx+dy*dy;
  double t=den==0?0:Math.max(0,Math.min(1,-(ax*dx+ay*dy)/den));
  return Math.hypot(ax+t*dx,ay+t*dy);
 }
 static double nearest(double lat,double lon,List<double[]> edges){double min=Double.POSITIVE_INFINITY;for(double[] e:edges)min=Math.min(min,distance(lat,lon,e));return min;}
 static boolean gap(double[] a,double[] b){return TrackMath.meters(a[2],a[3],b[0],b[1])>30;}
}
