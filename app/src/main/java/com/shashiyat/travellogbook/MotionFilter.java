package com.shashiyat.travellogbook;
/** Conservative two-fix motion confirmation; no API or sensors beyond GNSS. */
final class MotionFilter {
 static final class Fix {
  final long t; final double lat,lon,acc,speed,speedAcc;
  Fix(long t,double lat,double lon,double acc,double speed,double speedAcc){this.t=t;this.lat=lat;this.lon=lon;this.acc=acc;this.speed=speed;this.speedAcc=speedAcc;}
 }
 static boolean evidence(Fix a,Fix b,String mode){
  double sec=(b.t-a.t)/1000.0, d=TrackMath.meters(a.lat,a.lon,b.lat,b.lon);
  if(sec<=0||sec>90||d/sec>TravelMode.maxSpeed(mode))return false;
  double min=TravelMode.minSpeed(mode);
  // A precise low GNSS speed vetoes positional jitter.
  if(Double.isFinite(b.speed)&&Double.isFinite(b.speedAcc)&&b.speed+b.speedAcc<min)return false;
  if(Double.isFinite(b.speed)&&Double.isFinite(b.speedAcc)&&b.speed-b.speedAcc>=min)
   return d>=Math.max(2,Math.min(7,(a.acc+b.acc)*0.25))&&d/sec>=min*0.45;
  // Fallback when speed accuracy is unavailable: require strong spatial separation.
  return d>=Math.max(12,1.5*Math.hypot(a.acc,b.acc))&&d/sec>=min;
 }
 static boolean coherent(Fix a,Fix b,Fix c){
  double x=TrackMath.meters(a.lat,a.lon,b.lat,b.lon),y=TrackMath.meters(b.lat,b.lon,c.lat,c.lon),z=TrackMath.meters(a.lat,a.lon,c.lat,c.lon);
  return x>0&&y>0&&z>=0.65*(x+y);
 }
}
