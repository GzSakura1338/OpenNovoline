package net.optifine.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.Proxy;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpPipeline {
   private static Map mapConnections = new HashMap();

   private static synchronized void removeConnection(String string, int n, Proxy proxy, HttpPipelineConnection httpPipelineConnection) {
      String string2 = makeConnectionKey(string, n, proxy);
      HttpPipelineConnection httpPipelineConnection2 = (HttpPipelineConnection)mapConnections.get(string2);
      if (httpPipelineConnection2 == httpPipelineConnection) {
         mapConnections.remove(string2);
      }
   }

   public static HttpRequest makeRequest(String string, Proxy proxy) throws IOException {
      URL url = new URL(string);
      if (!url.getProtocol().equals("http")) {
         throw new IOException("Only protocol http is supported: " + url);
      } else {
         String file = url.getFile();
         String host = url.getHost();
         int port = url.getPort();
         if (port <= 0) {
            port = 80;
         }

         String string4 = "GET";
         String string5 = "HTTP/1.1";
         LinkedHashMap linkedHashMap = new LinkedHashMap();
         linkedHashMap.put("User-Agent", "Java/" + System.getProperty("java.version"));
         linkedHashMap.put("Host", host);
         linkedHashMap.put("Accept", "text/html, image/gif, image/png");
         linkedHashMap.put("Connection", "keep-alive");
         byte[] bArray = new byte[0];
         return new HttpRequest(host, port, proxy, string4, file, string5, linkedHashMap, bArray);
      }
   }

   public static void addRequest(HttpPipelineRequest httpPipelineRequest) {
      HttpRequest httpRequest = httpPipelineRequest.getHttpRequest();

      for (HttpPipelineConnection httpPipelineConnection = getConnection(httpRequest.getHost(), httpRequest.getPort(), httpRequest.getProxy());
         !httpPipelineConnection.addRequest(httpPipelineRequest);
         httpPipelineConnection = getConnection(httpRequest.getHost(), httpRequest.getPort(), httpRequest.getProxy())
      ) {
         removeConnection(httpRequest.getHost(), httpRequest.getPort(), httpRequest.getProxy(), httpPipelineConnection);
      }
   }

   private static synchronized HttpPipelineConnection getConnection(String string, int n, Proxy proxy) {
      String string2 = makeConnectionKey(string, n, proxy);
      HttpPipelineConnection httpPipelineConnection = (HttpPipelineConnection)mapConnections.get(string2);
      if (httpPipelineConnection == null) {
         httpPipelineConnection = new HttpPipelineConnection(string, n, proxy);
         mapConnections.put(string2, httpPipelineConnection);
      }

      return httpPipelineConnection;
   }

   public static byte[] get(String string, Proxy proxy) throws IOException {
      HttpRequest httpRequest = makeRequest(string, proxy);
      HttpResponse httpResponse = executeRequest(httpRequest);
      if (httpResponse.getStatus() / 100 != 2) {
         throw new IOException("HTTP response: " + httpResponse.getStatus());
      } else {
         return httpResponse.getBody();
      }
   }

   public static boolean hasActiveRequests() {
      for (Object object : mapConnections.values()) {
         if (((HttpPipelineConnection)object).hasActiveRequests()) {
            return true;
         }
      }

      return false;
   }

   public static HttpResponse executeRequest(HttpRequest httpRequest) throws IOException {
      final HashMap hashMap = new HashMap();
      HttpListener httpListener = new HttpListener() {
         @Override
         public void finished(HttpRequest httpRequest2, HttpResponse httpResponse) {
            synchronized (hashMap) {
               hashMap.put("Response", httpResponse);
               hashMap.notifyAll();
            }
         }

         @Override
         public void failed(HttpRequest httpRequest3, Exception exception) {
            synchronized (hashMap) {
               hashMap.put("Exception", exception);
               hashMap.notifyAll();
            }
         }
      };
      synchronized (hashMap) {
         HttpPipelineRequest httpPipelineRequest = new HttpPipelineRequest(httpRequest, httpListener);
         addRequest(httpPipelineRequest);

         try {
            hashMap.wait();
         } catch (InterruptedException interruptedException) {
            throw new InterruptedIOException("Interrupted");
         }

         Exception exception2 = (Exception)hashMap.get("Exception");
         if (exception2 != null) {
            if (exception2 instanceof IOException) {
               throw (IOException)exception2;
            } else if (exception2 instanceof RuntimeException) {
               throw (RuntimeException)exception2;
            } else {
               throw new RuntimeException(exception2.getMessage(), exception2);
            }
         } else {
            HttpResponse httpResponse2 = (HttpResponse)hashMap.get("Response");
            if (httpResponse2 == null) {
               throw new IOException("Response is null");
            } else {
               return httpResponse2;
            }
         }
      }
   }

   public static void addRequest(String string, HttpListener httpListener, Proxy proxy) throws IOException {
      HttpRequest httpRequest = makeRequest(string, proxy);
      HttpPipelineRequest httpPipelineRequest = new HttpPipelineRequest(httpRequest, httpListener);
      addRequest(httpPipelineRequest);
   }

   private static String makeConnectionKey(String string, int n, Proxy proxy) {
      return string + ":" + n + "-" + proxy;
   }
}
