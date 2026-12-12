package com.shashiyat.travellogbook;
/** Emits a departure only on confirmed movement and a stop only after continuous stillness. */
final class PlaceEvents {
 static final long STOP_MS=180000;
 static final double STOP_RADIUS=60;
 static final class Event {final boolean departure;final long at;final double lat,lon;Event(boolean d,long t,double a,double b){departure=d;at=t;lat=a;lon=b;}}
 private boolean travelling=false; private long stillStart=-1,lastEnd=-1;private double a,b;
 Event accept(TrackMath.Edge e){
  if(lastEnd!=-1&&e.start!=lastEnd)reset();lastEnd=e.end;
  if("GAP".equals(e.kind)){reset();return null;}
  if("MOVE".equals(e.kind)){stillStart=-1;if(!travelling){travelling=true;return new Event(true,e.start,e.a,e.b);}return null;}
  if(!"STILL".equals(e.kind)||!travelling)return null;
  if(stillStart<0||TrackMath.meters(a,b,e.a,e.b)>STOP_RADIUS||TrackMath.meters(a,b,e.c,e.d)>STOP_RADIUS){stillStart=e.start;a=e.a;b=e.b;}
  if(TrackMath.meters(a,b,e.c,e.d)>STOP_RADIUS){stillStart=-1;return null;}
  if(e.end-stillStart>=STOP_MS){travelling=false;Event x=new Event(false,stillStart,a,b);stillStart=-1;return x;}return null;
 }
 void reset(){travelling=false;stillStart=-1;lastEnd=-1;}
}
