package net.optifine.http;

import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
   private byte[] body;
   private Map<String, String> headers;
   private int status = 0;
   private String statusLine = null;

   public String getStatusLine() {
      return this.statusLine;
   }

   public int getStatus() {
      return this.status;
   }

   public Map getHeaders() {
      return this.headers;
   }

   public byte[] getBody() {
      return this.body;
   }

   public HttpResponse(int status, String statusLine, Map headers, byte[] body) {
      this.headers = new LinkedHashMap();
      this.body = null;
      this.status = status;
      this.statusLine = statusLine;
      this.headers = headers;
      this.body = body;
   }

   public String getHeader(String string) {
      return (String)this.headers.get(string);
   }
}
