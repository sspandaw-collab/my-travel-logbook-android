package com.shashiyat.travellogbook;
import android.content.*;import android.os.*;import btools.routingapp.IBRouterService;import java.util.concurrent.*;
/** One local request per instance. No persistent route edits or network calls. */
final class AutoRouteRequest {
 interface Done {void result(RoutingGpx.Result result,String error);}
 final Context context;final Handler main=new Handler(Looper.getMainLooper());final ExecutorService worker=Executors.newSingleThreadExecutor();final double[] from,to;final Done done;boolean bound=false,finished=false,started=false;
 AutoRouteRequest(Context c,double[] f,double[] t,Done d){context=c;from=f;to=t;done=d;}
 final Runnable timeout=()->finish(null,"गणना समय सीमा पार");
 final ServiceConnection connection=new ServiceConnection(){public void onServiceConnected(ComponentName n,IBinder binder){if(finished||started)return;started=true;IBRouterService service=IBRouterService.Stub.asInterface(binder);worker.submit(()->{try{Bundle p=new Bundle();p.putDoubleArray("lats",new double[]{from[0],to[0]});p.putDoubleArray("lons",new double[]{from[1],to[1]});p.putString("profile","car-fast");p.putString("v","motorcar");p.putString("fast","1");p.putString("trackFormat","gpx");p.putString("turnInstructionFormat","osmand");p.putString("timode","3");p.putString("maxRunningTime","60");p.putString("acceptCompressedResult","true");RoutingGpx.Result r=RoutingGpx.parseRoute(service.getTrackFromParams(p));main.post(()->finish(r,null));}catch(Exception ex){main.post(()->finish(null,"BRouter से नया मार्ग नहीं मिला"));}});}public void onServiceDisconnected(ComponentName n){finish(null,"BRouter सेवा बंद हुई");}};
 void start(){try{Intent i=new Intent();i.setClassName("btools.routingapp","btools.routingapp.BRouterService");bound=context.bindService(i,connection,Context.BIND_AUTO_CREATE);if(!bound){finish(null,"BRouter उपलब्ध नहीं");return;}main.postDelayed(timeout,75000);}catch(Exception ex){finish(null,"BRouter उपलब्ध नहीं");}}
 void finish(RoutingGpx.Result r,String e){if(finished)return;cancel();done.result(r,e);}
 void cancel(){if(finished)return;finished=true;main.removeCallbacks(timeout);if(bound){bound=false;try{context.unbindService(connection);}catch(Exception ignored){}}worker.shutdownNow();}
}
