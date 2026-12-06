package net.optifine.http;

import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Proxy;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class HttpPipelineConnection {
   private static final Pattern patternFullUrl = Pattern.compile("^[a-zA-Z]+://.*");
   private long timeLastActivityMs;
   private List<HttpPipelineRequest> listRequestsSend;
   private HttpPipelineSender httpPipelineSender;
   private boolean responseReceived;
   private OutputStream outputStream;
   private int countRequests;
   private int port;
   private Socket socket;
   private boolean terminated;
   private String host = null;
   private List<HttpPipelineRequest> listRequests;
   private int keepaliveMaxCount;
   public static final int CONSTANT_5000 = 5000;
   public static final int CONSTANT_50002 = 5000;
   private long keepaliveTimeoutMs;
   private static final String LF = "\n";
   private Proxy proxy;
   private HttpPipelineReceiver httpPipelineReceiver;
   private InputStream inputStream;

   private void addRequest(HttpPipelineRequest httpPipelineRequest, List<HttpPipelineRequest> list) {
      list.add(httpPipelineRequest);
      this.notifyAll();
   }

   public synchronized boolean hasActiveRequests() {
      return this.listRequests.size() > 0;
   }

   public synchronized void onRequestSent(HttpPipelineRequest httpPipelineRequest) {
      if (!this.terminated) {
         this.onActivity();
      }
   }

   public synchronized boolean isClosed() {
      return this.terminated ? true : this.countRequests >= this.keepaliveMaxCount;
   }

   private void checkTimeout() {
      if (this.socket != null) {
         long l = this.keepaliveTimeoutMs;
         if (this.listRequests.size() > 0) {
            l = 5000L;
         }

         long l2 = System.currentTimeMillis();
         if (l2 > this.timeLastActivityMs + l) {
            this.terminate(new InterruptedException("Timeout " + l));
         }
      }
   }

   public synchronized InputStream getInputStream() throws IOException, InterruptedException {
      while (this.inputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.inputStream;
   }

   public synchronized void onExceptionSend(HttpPipelineRequest httpPipelineRequest, Exception exception) {
      this.terminate(exception);
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   private void terminateRequests(Exception exception) {
      if (this.listRequests.size() > 0) {
         if (!this.responseReceived) {
            HttpPipelineRequest httpPipelineRequest = (HttpPipelineRequest)this.listRequests.remove(0);
            httpPipelineRequest.getHttpListener().failed(httpPipelineRequest.getHttpRequest(), exception);
            httpPipelineRequest.setClosed(true);
         }

         while (this.listRequests.size() > 0) {
            HttpPipelineRequest httpPipelineRequest2 = (HttpPipelineRequest)this.listRequests.remove(0);
            HttpPipeline.addRequest(httpPipelineRequest2);
         }
      }
   }

   public synchronized HttpPipelineRequest getNextRequestSend() throws InterruptedException, IOException {
      if (this.listRequestsSend.size() <= 0 && this.outputStream != null) {
         this.outputStream.flush();
      }

      return this.getNextRequest(this.listRequestsSend, true);
   }

   public int getCountRequests() {
      return this.countRequests;
   }

   private String[] split(String string, char c) {
      int n = string.indexOf(c);
      if (n < 0) {
         return new String[]{string};
      } else {
         String string2 = string.substring(0, n);
         String string3 = string.substring(n + 1);
         return new String[]{string2, string3};
      }
   }

   private HttpPipelineRequest getNextRequest(List<HttpPipelineRequest> list, boolean flag) throws InterruptedException {
      while (list.size() <= 0) {
         this.checkTimeout();
         this.wait(1000L);
      }

      this.onActivity();
      return flag ? (HttpPipelineRequest)list.remove(0) : (HttpPipelineRequest)list.get(0);
   }

   public synchronized void setSocket(Socket socket) throws IOException {
      if (!this.terminated) {
         if (this.socket != null) {
            throw new IllegalArgumentException("Already connected");
         }

         this.socket = socket;
         this.socket.setTcpNoDelay(true);
         this.inputStream = this.socket.getInputStream();
         this.outputStream = new BufferedOutputStream(this.socket.getOutputStream());
         this.onActivity();
         this.notifyAll();
      }
   }

   private String normalizeUrl(String string, HttpRequest httpRequest) {
      if (patternFullUrl.matcher(string).matches()) {
         return string;
      } else if (string.startsWith("//")) {
         return "http:" + string;
      } else {
         String host = httpRequest.getHost();
         if (httpRequest.getPort() != 80) {
            host = host + ":" + httpRequest.getPort();
         }

         if (string.startsWith("/")) {
            return "http://" + host + string;
         } else {
            String file = httpRequest.getFile();
            int n = file.lastIndexOf("/");
            return n >= 0 ? "http://" + host + file.substring(0, n + 1) + string : "http://" + host + "/" + string;
         }
      }
   }

   public String getHost() {
      return this.host;
   }

   public synchronized HttpPipelineRequest getNextRequestReceive() throws InterruptedException {
      return this.getNextRequest(this.listRequests, false);
   }

   public synchronized void onResponseReceived(HttpPipelineRequest httpPipelineRequest, HttpResponse httpResponse) {
      if (!this.terminated) {
         this.responseReceived = true;
         this.onActivity();
         if (this.listRequests.size() <= 0 || this.listRequests.get(0) != httpPipelineRequest) {
            throw new IllegalArgumentException("Response out of order: " + httpPipelineRequest);
         }

         this.listRequests.remove(0);
         httpPipelineRequest.setClosed(true);
         String string = httpResponse.getHeader("Location");
         if (httpResponse.getStatus() / 100 == 3 && string != null && httpPipelineRequest.getHttpRequest().getRedirects() < 5) {
            try {
               string = this.normalizeUrl(string, httpPipelineRequest.getHttpRequest());
               HttpRequest httpRequest = HttpPipeline.makeRequest(string, httpPipelineRequest.getHttpRequest().getProxy());
               httpRequest.setRedirects(httpPipelineRequest.getHttpRequest().getRedirects() + 1);
               HttpPipelineRequest httpPipelineRequest2 = new HttpPipelineRequest(httpRequest, httpPipelineRequest.getHttpListener());
               HttpPipeline.addRequest(httpPipelineRequest2);
            } catch (IOException ioException) {
               httpPipelineRequest.getHttpListener().failed(httpPipelineRequest.getHttpRequest(), ioException);
            }
         } else {
            HttpListener httpListener = httpPipelineRequest.getHttpListener();
            httpListener.finished(httpPipelineRequest.getHttpRequest(), httpResponse);
         }

         this.checkResponseHeader(httpResponse);
      }
   }

   public synchronized boolean addRequest(HttpPipelineRequest httpPipelineRequest) {
      if (this.isClosed()) {
         return false;
      } else {
         this.addRequest(httpPipelineRequest, this.listRequests);
         this.addRequest(httpPipelineRequest, this.listRequestsSend);
         this.countRequests++;
         return true;
      }
   }

   private void onActivity() {
      this.timeLastActivityMs = System.currentTimeMillis();
   }

   private synchronized void terminate(Exception exception) {
      if (!this.terminated) {
         this.terminated = true;
         this.terminateRequests(exception);
         if (this.httpPipelineSender != null) {
            this.httpPipelineSender.interrupt();
         }

         if (this.httpPipelineReceiver != null) {
            this.httpPipelineReceiver.interrupt();
         }

         try {
            if (this.socket != null) {
               this.socket.close();
            }
         } catch (IOException ioException) {
         }

         this.socket = null;
         this.inputStream = null;
         this.outputStream = null;
      }
   }

   public HttpPipelineConnection(String host, int port, Proxy proxy) {
      this.port = 0;
      this.proxy = Proxy.NO_PROXY;
      this.listRequests = new LinkedList();
      this.listRequestsSend = new LinkedList();
      this.socket = null;
      this.inputStream = null;
      this.outputStream = null;
      this.httpPipelineSender = null;
      this.httpPipelineReceiver = null;
      this.countRequests = 0;
      this.responseReceived = false;
      this.keepaliveTimeoutMs = 5000L;
      this.keepaliveMaxCount = 1000;
      this.timeLastActivityMs = System.currentTimeMillis();
      this.terminated = false;
      this.host = host;
      this.port = port;
      this.proxy = proxy;
      this.httpPipelineSender = new HttpPipelineSender(this);
      this.httpPipelineSender.start();
      this.httpPipelineReceiver = new HttpPipelineReceiver(this);
      this.httpPipelineReceiver.start();
   }

   public HttpPipelineConnection(String host, int port) {
      this(host, port, Proxy.NO_PROXY);
   }

   public synchronized OutputStream getOutputStream() throws IOException, InterruptedException {
      while (this.outputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.outputStream;
   }

   public synchronized void onExceptionReceive(HttpPipelineRequest httpPipelineRequest, Exception exception) {
      this.terminate(exception);
   }

   private void checkResponseHeader(HttpResponse httpResponse) {
      String string = httpResponse.getHeader("Connection");
      if (string != null && !string.toLowerCase().equals("keep-alive")) {
         this.terminate(new EOFException("Connection not keep-alive"));
      }

      String string2 = httpResponse.getHeader("Keep-Alive");
      if (string2 != null) {
         String[] stringArray = Config.tokenize(string2, ",;");

         for (int i = 0; i < stringArray.length; i++) {
            String string3 = stringArray[i];
            String[] stringArray2 = this.split(string3, '=');
            if (stringArray2.length >= 2) {
               if (stringArray2[0].equals("timeout")) {
                  int n = Config.parseInt(stringArray2[1], -1);
                  if (n > 0) {
                     this.keepaliveTimeoutMs = n * 1000;
                  }
               }

               if (stringArray2[0].equals("max")) {
                  int n2 = Config.parseInt(stringArray2[1], -1);
                  if (n2 > 0) {
                     this.keepaliveMaxCount = n2;
                  }
               }
            }
         }
      }
   }

   public int getPort() {
      return this.port;
   }
}
