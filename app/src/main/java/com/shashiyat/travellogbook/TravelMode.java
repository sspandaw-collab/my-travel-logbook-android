package com.shashiyat.travellogbook;
final class TravelMode {
 static final String OWN="अपनी कार • CG 17 KS 8857", OTHER="दूसरी कार", BIKE="बाइक", WALK="पैदल", BUS="बस", TRAIN="ट्रेन", UNKNOWN="Automatic";
 static final String[] ALL={UNKNOWN,OWN,OTHER,BIKE,WALK,BUS,TRAIN,"अन्य वाहन"};
 static boolean own(String m){return OWN.equals(m);}
 static double minSpeed(String m){return WALK.equals(m)||UNKNOWN.equals(m)?0.65:1.4;}
 static double maxSpeed(String m){return WALK.equals(m)?8:TRAIN.equals(m)?110:70;}
}
