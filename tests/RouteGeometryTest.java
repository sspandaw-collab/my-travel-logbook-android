package com.shashiyat.travellogbook;
import java.util.*;
public class RouteGeometryTest {public static void main(String[] args){double[] a={19,82,19.01,82},b={19.02,82,19.03,82};List<double[]> edges=Arrays.asList(a,b);if(RouteGeometry.nearest(19.005,82,edges)>0.01)throw new AssertionError("on track");if(RouteGeometry.nearest(19.015,82,edges)<500)throw new AssertionError("gap must not connect");if(!RouteGeometry.gap(a,b))throw new AssertionError("gap");if(RouteGeometry.gap(a,new double[]{19.01,82,19.02,82}))throw new AssertionError("continuous");System.out.println("Route geometry OK");}}
