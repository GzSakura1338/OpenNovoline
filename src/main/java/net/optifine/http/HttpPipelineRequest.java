package net.optifine.http;

public class HttpPipelineRequest {
   private HttpListener httpListener;
   private HttpRequest httpRequest = null;
   private boolean closed;

   public HttpPipelineRequest(HttpRequest httpRequest, HttpListener httpListener) {
      this.httpListener = null;
      this.closed = false;
      this.httpRequest = httpRequest;
      this.httpListener = httpListener;
   }

   public void setClosed(boolean flag) {
      this.closed = flag;
   }

   public HttpListener getHttpListener() {
      return this.httpListener;
   }

   public boolean isClosed() {
      return this.closed;
   }

   public HttpRequest getHttpRequest() {
      return this.httpRequest;
   }
}
