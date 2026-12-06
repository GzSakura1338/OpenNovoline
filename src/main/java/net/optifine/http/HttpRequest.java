package net.optifine.http;

import java.net.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpRequest {
   private int redirects;
   private String method;
   private Proxy proxy;
   private String file;
   private byte[] body;
   private String host = null;
   private Map<String, String> headers;
   private int port = 0;
   private String http;

   public String getHttp() {
      return this.http;
   }

   public Map<String, String> getHeaders() {
      return this.headers;
   }

   public byte[] getBody() {
      return this.body;
   }

   public HttpRequest(String host, int port, Proxy proxy, String method, String file, String http, Map<String, String> headers, byte[] body) {
      this.proxy = Proxy.NO_PROXY;
      this.method = null;
      this.file = null;
      this.http = null;
      this.headers = new LinkedHashMap();
      this.body = null;
      this.redirects = 0;
      this.host = host;
      this.port = port;
      this.proxy = proxy;
      this.method = method;
      this.file = file;
      this.http = http;
      this.headers = headers;
      this.body = body;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public String getFile() {
      return this.file;
   }

   public int getPort() {
      return this.port;
   }

   public void setRedirects(int n) {
      this.redirects = n;
   }

   public String getHost() {
      return this.host;
   }

   public String getMethod() {
      return this.method;
   }

   public int getRedirects() {
      return this.redirects;
   }
}
