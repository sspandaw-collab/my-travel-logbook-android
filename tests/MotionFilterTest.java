package com.shashiyat.travellogbook;
public class MotionFilterTest {
 static MotionFilter.Fix f(long t,double x,double acc,double speed,double sa){return new MotionFilter.Fix(t,19,x/105000,acc,speed,sa);}
 static void check(boolean c){if(!c)throw new AssertionError();}
 public static void main(String[] args){
  MotionFilter.Fix a=f(0,0,9,0,.2), b=f(5000,15,9,0,.2), c=f(10000,0,9,0,.2);
  check(!MotionFilter.evidence(a,b,TravelMode.OWN));check(!MotionFilter.evidence(b,c,TravelMode.WALK));check(!MotionFilter.coherent(a,b,c));
  b=f(5000,40,6,8,.5);c=f(10000,80,6,8,.5);check(MotionFilter.evidence(a,b,TravelMode.OWN));check(MotionFilter.evidence(b,c,TravelMode.OWN));check(MotionFilter.coherent(a,b,c));
  b=f(5000,5,5,1.2,.2);check(MotionFilter.evidence(a,b,TravelMode.WALK));check(!MotionFilter.evidence(a,b,TravelMode.OWN));
  b=f(100000,50,6,10,.2);check(!MotionFilter.evidence(a,b,TravelMode.OWN));
  b=f(5000,9,12,Double.NaN,Double.NaN);check(!MotionFilter.evidence(a,b,TravelMode.OWN));
  check(TravelMode.own(TravelMode.OWN)&&!TravelMode.own("Vehicle")&&!TravelMode.own(TravelMode.OTHER));
  System.out.println("MotionFilter tests passed");
 }
}
