package com.shashiyat.travellogbook;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.location.Location;
import android.util.AtomicFile;
import java.io.*;

/** A local-only photo and a direction indicator, independent of distance recording. */
final class VehicleMarker {
 static final int PICK=34;
 static AtomicFile file(Context c){return new AtomicFile(new File(c.getFilesDir(),"own-car-marker.png"));}
 static boolean showPlate(Context c){return c.getSharedPreferences("settings",0).getBoolean("markerPlate",true);}
 static Bitmap load(Context c){try(InputStream in=file(c).openRead()){return BitmapFactory.decodeStream(in);}catch(Exception e){return null;}}
 static void remove(Context c){file(c).delete();}
 static void save(Context c,Uri uri)throws IOException{
  if(uri==null)throw new IOException("No image selected");
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  try(InputStream in=c.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
  if(o.outWidth<1||o.outHeight<1)throw new IOException("Unsupported photo");
  int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>1024)sample*=2;
  o.inJustDecodeBounds=false;o.inSampleSize=sample;
  Bitmap src;try(InputStream in=c.getContentResolver().openInputStream(uri)){src=BitmapFactory.decodeStream(in,null,o);}
  if(src==null)throw new IOException("Cannot decode photo");
  int orient=1;try(InputStream in=c.getContentResolver().openInputStream(uri)){orient=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);}catch(Exception ignored){}
  Matrix transform=new Matrix();switch(orient){case 2:transform.setScale(-1,1);break;case 3:transform.setRotate(180);break;case 4:transform.setScale(1,-1);break;case 5:transform.setRotate(90);transform.postScale(-1,1);break;case 6:transform.setRotate(90);break;case 7:transform.setRotate(270);transform.postScale(-1,1);break;case 8:transform.setRotate(270);break;default:break;}
  if(!transform.isIdentity())src=Bitmap.createBitmap(src,0,0,src.getWidth(),src.getHeight(),transform,true);
  int side=Math.min(src.getWidth(),src.getHeight());Bitmap crop=Bitmap.createBitmap(src,(src.getWidth()-side)/2,(src.getHeight()-side)/2,side,side);
  Bitmap thumb=Bitmap.createScaledBitmap(crop,256,256,true);AtomicFile target=file(c);FileOutputStream out=null;
  try{out=target.startWrite();if(!thumb.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Photo save failed");target.finishWrite(out);out=null;}finally{if(out!=null)target.failWrite(out);}
 }
 static int heading(Location loc,String mode){if(!loc.hasBearing()||!loc.hasSpeed()||!Float.isFinite(loc.getBearing())||!Float.isFinite(loc.getSpeed())||loc.getSpeed()<TravelMode.minSpeed(mode)||!loc.hasBearingAccuracy()||!Float.isFinite(loc.getBearingAccuracyDegrees())||loc.getBearingAccuracyDegrees()>35)return -1;return Math.floorMod(Math.round(loc.getBearing()/10)*10,360);}
 static String glyph(String mode){if(TravelMode.BIKE.equals(mode))return "🏍";if(TravelMode.WALK.equals(mode))return "🚶";if(TravelMode.BUS.equals(mode))return "🚌";if(TravelMode.TRAIN.equals(mode))return "🚆";if(TravelMode.UNKNOWN.equals(mode))return "•";if(TravelMode.OTHER.equals(mode))return "🚙";return "🚚";}
 static BitmapDrawable icon(Context ctx,String mode,Bitmap photo,int heading,boolean plate){
  int size=Math.max(72,Math.round(80*ctx.getResources().getDisplayMetrics().density));Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(size/80f,size/80f);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);boolean own=TravelMode.own(mode);
  // The center of the circle is the real GPS position; direction is independent of photo orientation.
  if(heading>=0){c.save();c.rotate(heading,40,40);Path a=new Path();a.moveTo(40,1);a.lineTo(32,14);a.lineTo(40,11);a.lineTo(48,14);a.close();p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawPath(a,p);p.setStyle(Paint.Style.FILL);p.setColor(0xff1266cb);c.drawPath(a,p);c.restore();}
  p.setColor(0x44000000);c.drawCircle(40,42,27,p);p.setColor(Color.WHITE);c.drawCircle(40,40,26,p);p.setColor(0xff1266cb);c.drawCircle(40,40,23,p);
  if(own&&photo!=null){c.save();Path clip=new Path();clip.addCircle(40,40,22,Path.Direction.CW);c.clipPath(clip);c.drawBitmap(photo,null,new RectF(18,18,62,62),p);c.restore();}
  else if(own){p.setColor(Color.WHITE);c.drawRoundRect(27,29,53,52,5,5,p);c.drawRoundRect(30,24,50,43,7,7,p);p.setColor(0xff285578);c.drawRoundRect(32,28,48,36,3,3,p);p.setColor(0xffc5e3ff);c.drawRoundRect(32,40,48,47,2,2,p);p.setColor(Color.WHITE);c.drawRect(27,44,31,49,p);c.drawRect(49,44,53,49,p);}
  else{p.setColor(Color.WHITE);p.setTextSize(29);p.setTextAlign(Paint.Align.CENTER);c.drawText(glyph(mode),40,40-(p.ascent()+p.descent())/2,p);}
  if(own&&plate){p.setColor(Color.WHITE);c.drawRoundRect(6,64,74,78,4,4,p);p.setColor(0xff12324c);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(7.5f);p.setTextAlign(Paint.Align.CENTER);c.drawText("CG 17 KS 8857",40,73.5f,p);}
  return new BitmapDrawable(ctx.getResources(),b);
 }
}
