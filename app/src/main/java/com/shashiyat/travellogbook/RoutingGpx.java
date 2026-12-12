package com.shashiyat.travellogbook;
import java.io.*;import java.util.*;import java.util.zip.GZIPInputStream;import javax.xml.parsers.*;import org.xml.sax.*;import org.xml.sax.helpers.DefaultHandler;
/** Parse only actual GPX track geometry, not waypoints, and never bridge segments. */
final class RoutingGpx {
 static List<double[]> parse(String raw)throws Exception{return parseRoute(raw).edges;}
 static final class Result {final List<double[]> edges;final List<TurnHints.Hint> hints;Result(List<double[]> e,List<TurnHints.Hint> h){edges=e;hints=h;}}
 static Result parseRoute(String raw)throws Exception{
  if(raw==null||raw.trim().isEmpty())throw new IOException("BRouter returned no route");
  raw=raw.trim();if(!raw.startsWith("<")){byte[] packed=null;try{packed=Base64.getMimeDecoder().decode(raw);}catch(IllegalArgumentException ignored){}if(packed!=null&&packed.length>3&&packed[0]=='z'&&packed[1]=='6'&&packed[2]=='4'){try(InputStream in=new GZIPInputStream(new ByteArrayInputStream(packed,3,packed.length-3));ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>32*1024*1024)throw new IOException("Route too large");out.write(b,0,n);}raw=out.toString("UTF-8").trim();}}}
  if(!raw.startsWith("<"))throw new IOException(raw.substring(0,Math.min(500,raw.length())));
  if(raw.length()>32*1024*1024||raw.toUpperCase(Locale.ROOT).contains("<!DOCTYPE")||raw.toUpperCase(Locale.ROOT).contains("<!ENTITY"))throw new IOException("Unsupported GPX");
  List<double[]> result=new ArrayList<>();SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(true);
  XMLReader reader=f.newSAXParser().getXMLReader();reader.setEntityResolver((p,s)->{throw new SAXException("External entities disabled");});
  List<double[]> vertices=new ArrayList<>();List<TurnHints.Raw> hints=new ArrayList<>();
  reader.setContentHandler(new DefaultHandler(){boolean segment=false,rte=false,rtept=false;double[] last=null,coord=null;String capture="",cmd="",offset="";StringBuilder text=new StringBuilder();
   double[] coord(Attributes a)throws SAXException{try{double lat=Double.parseDouble(a.getValue("lat")),lon=Double.parseDouble(a.getValue("lon"));if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)throw new Exception();return new double[]{lat,lon};}catch(Exception ex){throw new SAXException("Invalid track coordinate");}}
   public void startElement(String u,String l,String q,Attributes a)throws SAXException{String tag=l.isEmpty()?q:l;if(tag.equals("trkseg")){segment=true;last=null;}if(segment&&tag.equals("trkpt")){double[] pt=coord(a);if(vertices.size()>=100001)throw new SAXException("Route too large");vertices.add(pt);if(last!=null&&(last[0]!=pt[0]||last[1]!=pt[1]))result.add(new double[]{last[0],last[1],pt[0],pt[1]});last=pt;}if(tag.equals("rte"))rte=true;if(rte&&tag.equals("rtept")){rtept=true;coord=coord(a);cmd="";offset="";}if(rtept&&(tag.equals("turn")||tag.equals("offset"))){capture=tag;text.setLength(0);}}
   public void characters(char[] a,int start,int len){if(!capture.isEmpty()&&text.length()+len<=64)text.append(a,start,len);}
   public void endElement(String u,String l,String q){String tag=l.isEmpty()?q:l;if(tag.equals(capture)){if(tag.equals("turn"))cmd=text.toString().trim();else offset=text.toString().trim();capture="";}if(tag.equals("rtept")&&rtept){try{if(hints.size()<10000&&!cmd.isEmpty())hints.add(new TurnHints.Raw(Integer.parseInt(offset),coord[0],coord[1],cmd));}catch(Exception ignored){}rtept=false;}if(tag.equals("rte"))rte=false;if(tag.equals("trkseg")){segment=false;last=null;}}
  });
  reader.parse(new InputSource(new StringReader(raw)));if(result.isEmpty())throw new IOException("No track geometry returned");return new Result(result,TurnHints.resolve(vertices,result,hints));
 }
}
