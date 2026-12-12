package com.shashiyat.travellogbook;
import java.util.*;
public class TurnHintsTest {
 static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
 String route="<gpx><rte><rtept lat='19.01' lon='82'><extensions><turn>TL</turn><offset>1</offset></extensions></rtept><rtept lat='19.02' lon='82'><extensions><turn>TR</turn><offset>1</offset></extensions></rtept><rtept lat='19.02' lon='82'><extensions><turn>INVALID</turn><offset>2</offset></extensions></rtept></rte><trk><trkseg><trkpt lat='19' lon='82'/><trkpt lat='19.01' lon='82'/><trkpt lat='19.02' lon='82'/></trkseg></trk></gpx>";
 RoutingGpx.Result r=RoutingGpx.parseRoute(route);check(r.edges.size()==2,"geometry");check(r.hints.size()==1,"only verified known hint");check(r.hints.get(0).code.equals("TL"),"correct code");check(Math.abs(r.hints.get(0).along-1112)<4,"along");check(TurnHints.next(r.hints,1000)==0,"upcoming");check(TurnHints.next(r.hints,1120)==-1,"passed");check(TurnHints.hindi("RNLB3").contains("3"),"roundabout");check(TurnHints.hindi("BL")==null,"no beeline");check(RoutingGpx.parseRoute(route.replace("<rte>","<rte>").replace("<turn>TL</turn>","<turn>OFFR</turn>")).hints.isEmpty(),"unknown offroad suppressed");
 System.out.println("TurnHintsTest passed");
 }
}
