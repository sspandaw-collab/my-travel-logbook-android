package com.shashiyat.travellogbook;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.location.*;import android.os.*;
public class TrackService extends Service implements LocationListener {
 static volatile Location liveFix;static volatile boolean running=false;static volatile String status="Stopped";static final String STOP="stop";LocationManager lm;Store db;Location prev,pendingStart,pendingEnd;String lastMode,activeSource;boolean moving;boolean requested=false;PowerManager.WakeLock wake;
 final PlaceEvents placeEvents=new PlaceEvents();
 Handler monitor=new Handler(Looper.getMainLooper());long lastFix=0,lastCallback=0,lastRequest=0;String gpsInfo="no fix",fusedInfo="no fix",networkInfo="no fix",requestInfo="";
 final LocationListener gpsListener=new LocationListener(){public void onLocationChanged(Location l){receive(l,"GPS");}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){gpsInfo="disabled";}public void onStatusChanged(String p,int s,Bundle b){}};
 final LocationListener fusedListener=new LocationListener(){public void onLocationChanged(Location l){receive(l,"Fused");}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){fusedInfo="disabled";}public void onStatusChanged(String p,int s,Bundle b){}};
 final LocationListener networkListener=new LocationListener(){public void onLocationChanged(Location l){receive(l,"Network");}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){networkInfo="disabled";}public void onStatusChanged(String p,int s,Bundle b){}};
 void removeRequests(){for(LocationListener listener:new LocationListener[]{gpsListener,fusedListener,networkListener})try{lm.removeUpdates(listener);}catch(Exception ignored){}}
 boolean request(String provider,LocationListener listener,boolean high){try{if(!lm.getAllProviders().contains(provider))return false;if(Build.VERSION.SDK_INT>=31&&high){LocationRequest req=new LocationRequest.Builder(5000L).setMinUpdateIntervalMillis(5000L).setQuality(LocationRequest.QUALITY_HIGH_ACCURACY).build();lm.requestLocationUpdates(provider,req,getMainExecutor(),listener);}else lm.requestLocationUpdates(provider,high?5000L:15000L,0f,listener,Looper.getMainLooper());return true;}catch(Exception e){requestInfo+=provider+":"+e.getClass().getSimpleName()+" ";return false;}}
 void requestProviders(){lastRequest=SystemClock.elapsedRealtime();requestInfo="";boolean gps=request(LocationManager.GPS_PROVIDER,gpsListener,true);boolean fused=Build.VERSION.SDK_INT>=31&&request(LocationManager.FUSED_PROVIDER,fusedListener,true);boolean net=request(LocationManager.NETWORK_PROVIDER,networkListener,false);if(!gps)gpsInfo="unavailable";if(!fused)fusedInfo="unavailable";if(!net)networkInfo="unavailable";requested=gps||fused||net;}
 String diagnostics(){return "GPS: "+gpsInfo+" | Fused: "+fusedInfo+" | Network: "+networkInfo+(requestInfo.isEmpty()?"":" | "+requestInfo);}
 void waiting(){status="Waiting for accurate GPS / signal gap\n"+diagnostics();}
 final Runnable watchdog=new Runnable(){public void run(){if(!running)return;long now=SystemClock.elapsedRealtime();if(lastFix==0||now-lastFix>30000)waiting();if(now-Math.max(lastCallback,lastRequest)>120000){removeRequests();requestProviders();waiting();}monitor.postDelayed(this,30000);}};

 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();db=new Store(this);PlaceAlerts.channel(this);lm=(LocationManager)getSystemService(LOCATION_SERVICE);NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("tracking","GPS tracking",NotificationManager.IMPORTANCE_LOW));}
 public int onStartCommand(Intent i,int flags,int id){if(i!=null&&STOP.equals(i.getAction())){getSharedPreferences("settings",0).edit().putBoolean("gpsWanted",false).apply();stopSelf();return START_NOT_STICKY;}Intent open=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,1,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,TrackService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(this,"tracking").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("My Travel Logbook").setContentText("GPS recording • tap to open").setContentIntent(pi).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();try{if(Build.VERSION.SDK_INT>=29)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);else startForeground(1,n);if(!requested){requestProviders();}running=true;if(lastFix==0||SystemClock.elapsedRealtime()-lastFix>30000)waiting();if(wake==null){wake=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"TravelLogbook:GPS");wake.setReferenceCounted(false);wake.acquire();}monitor.removeCallbacks(watchdog);monitor.postDelayed(watchdog,30000);}catch(Exception ex){status="Tracking unavailable: "+ex.getClass().getSimpleName();stopSelf();}return START_NOT_STICKY;}
 MotionFilter.Fix fix(Location l){return new MotionFilter.Fix(l.getTime(),l.getLatitude(),l.getLongitude(),l.getAccuracy(),l.hasSpeed()?l.getSpeed():Double.NaN,l.hasSpeedAccuracy()?l.getSpeedAccuracyMetersPerSecond():Double.NaN);}
 void record(Location a,Location b,String kind,String mode){double meters="MOVE".equals(kind)?a.distanceTo(b):0;TrackMath.Edge edge=new TrackMath.Edge(a.getTime(),b.getTime(),a.getLatitude(),a.getLongitude(),b.getLatitude(),b.getLongitude(),meters,kind,mode);db.add(edge);PlaceEvents.Event event=placeEvents.accept(edge);if(event!=null)PlaceAlerts.add(this,event);}
 void flushPending(){if(pendingStart!=null){record(pendingStart,pendingEnd,"STILL",lastMode);pendingStart=null;pendingEnd=null;}}
 public void onLocationChanged(Location loc){receive(loc,"GPS");}
 void receive(Location raw,String source){long now=SystemClock.elapsedRealtime();long age=(SystemClock.elapsedRealtimeNanos()-raw.getElapsedRealtimeNanos())/1000000L;boolean fresh=age>=0&&age<=30000;boolean accurate=raw.hasAccuracy()&&Float.isFinite(raw.getAccuracy())&&raw.getAccuracy()>0&&raw.getAccuracy()<=35;
 String info=(raw.hasAccuracy()?Math.round(raw.getAccuracy())+" m":"no accuracy")+" / "+Math.max(0,age/1000)+"s"+(!fresh?" stale":!accurate?" weak":"");
 if(source.equals("GPS"))gpsInfo=info;else if(source.equals("Fused"))fusedInfo=info;else networkInfo=info;
 if(!source.equals("Network"))lastCallback=now;
 // Network-only fixes are diagnostic, never counted as travel.
 if(source.equals("Network")||!fresh||!accurate){if(lastFix==0||now-lastFix>30000)waiting();return;}
 // Keep a single active source until it becomes stale. Never add a cross-source jump.
 boolean switched=activeSource!=null&&!source.equals(activeSource);
 if(switched&&lastFix>0&&now-lastFix<=20000)return;
 Location loc=new Location(raw);long t=System.currentTimeMillis()-age;loc.setTime(t);
 if(prev!=null&&t<=prev.getTime())return;
 if(prev!=null&&loc.getElapsedRealtimeNanos()<=prev.getElapsedRealtimeNanos())return;
 lastFix=now;activeSource=source;liveFix=new Location(loc);
 String mode=getSharedPreferences("settings",0).getString("mode",TravelMode.UNKNOWN);String base="GPS active ("+source+") • "+Math.round(loc.getAccuracy())+" m • ";
 if(prev==null){prev=loc;lastMode=mode;status=base+"checking motion";return;}
 if(switched){flushPending();record(prev,loc,"GAP",lastMode);moving=false;prev=loc;lastMode=mode;status=base+"source changed / checking motion";return;}
 long dt=t-prev.getTime();if(dt<=0)return;
 if(dt>90000||prev.distanceTo(loc)/(dt/1000.0)>TravelMode.maxSpeed(lastMode)||!mode.equals(lastMode)){flushPending();record(prev,loc,"GAP",lastMode);moving=false;status=base+"gap / mode change";}
 else if(MotionFilter.evidence(fix(prev),fix(loc),mode)){
   if(moving){record(prev,loc,"MOVE",mode);status=base+"moving";}
   else if(pendingStart!=null&&MotionFilter.coherent(fix(pendingStart),fix(prev),fix(loc))){record(pendingStart,pendingEnd,"MOVE",mode);pendingStart=null;pendingEnd=null;record(prev,loc,"MOVE",mode);moving=true;status=base+"moving";}
   else{flushPending();pendingStart=prev;pendingEnd=loc;status=base+"confirming motion";}
 }else{flushPending();record(prev,loc,"STILL",mode);moving=false;status=base+"stationary / unconfirmed";}
 prev=loc;lastMode=mode;}
 public void onProviderDisabled(String provider){status="GPS disabled — no new fixes";}
 public void onProviderEnabled(String provider){status="Waiting for GPS";}
 public void onStatusChanged(String p,int s,Bundle b){}
 public void onDestroy(){running=false;liveFix=null;monitor.removeCallbacks(watchdog);if(wake!=null&&wake.isHeld())wake.release();status="Stopped";if(lm!=null)removeRequests();if(db!=null){flushPending();db.close();}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
