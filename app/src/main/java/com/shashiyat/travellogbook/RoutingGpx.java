package com.shashiyat.travellogbook;
import java.io.*;import java.util.*;import java.util.zip.GZIPInputStream;import javax.xml.parsers.*;import org.xml.sax.*;import org.xml.sax.helpers.DefaultHandler;
/** Parse only actual GPX track geometry, not waypoints, and never bridge segments. */
final class RoutingGpx {
 static List<double[]> parse(String raw)throws Exception{
  if(raw==null||raw.trim().isEmpty())throw new IOException("BRouter returned no route");
  raw=raw.trim();if(!raw.startsWith("<")){byte[] packed=null;try{packed=Base64.getMimeDecoder().decode(raw);}catch(IllegalArgumentException ignored){}if(packed!=null&&packed.length>3&&packed[0]=='z'&&packed[1]=='6'&&packed[2]=='4'){try(InputStream in=new GZIPInputStream(new ByteArrayInputStream(packed,3,packed.length-3));ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>32*1024*1024)throw new IOException("Route too large");out.write(b,0,n);}raw=out.toString("UTF-8").trim();}}}
  if(!raw.startsWith("<"))throw new IOException(raw.substring(0,Math.min(500,raw.length())));
  if(raw.length()>32*1024*1024||raw.toUpperCase(Locale.ROOT).contains("<!DOCTYPE")||raw.toUpperCase(Locale.ROOT).contains("<!ENTITY"))throw new IOException("Unsupported GPX");
  List<double[]> result=new ArrayList<>();SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(true);
  XMLReader reader=f.newSAXParser().getXMLReader();reader.setEntityResolver((p,s)->{throw new SAXException("External entities disabled");});
  reader.setContentHandler(new DefaultHandler(){boolean segment=false;double[] last=null;public void startElement(String u,String l,String q,Attributes a)throws SAXException{String tag=l.isEmpty()?q:l;if(tag.equals("trkseg")){segment=true;last=null;}if(segment&&tag.equals("trkpt")){try{double lat=Double.parseDouble(a.getValue("lat")),lon=Double.parseDouble(a.getValue("lon"));if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)throw new Exception();if(last!=null&&(last[0]!=lat||last[1]!=lon)){if(result.size()>=100000)throw new Exception();result.add(new double[]{last[0],last[1],lat,lon});}last=new double[]{lat,lon};}catch(Exception ex){throw new SAXException("Invalid track coordinate");}}}public void endElement(String u,String l,String q){if((l.isEmpty()?q:l).equals("trkseg")){segment=false;last=null;}}});
  reader.parse(new InputSource(new StringReader(raw)));if(result.isEmpty())throw new IOException("No track geometry returned");return result;
 }
}
