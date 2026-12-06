package net.optifine.http;

import java.util.Map;

public class FileUploadThread extends Thread {
   private Map headers;
   private byte[] content;
   private IFileUploadListener listener;
   private String urlString;

   public void run() {
      try {
         HttpUtils.post(this.urlString, this.headers, this.content);
         this.listener.fileUploadFinished(this.urlString, this.content, (Throwable)null);
      } catch (Exception exception) {
         this.listener.fileUploadFinished(this.urlString, this.content, exception);
      }
   }

   public byte[] getContent() {
      return this.content;
   }

   public IFileUploadListener getListener() {
      return this.listener;
   }

   public FileUploadThread(String urlString, Map headers, byte[] content, IFileUploadListener listener) {
      this.urlString = urlString;
      this.headers = headers;
      this.content = content;
      this.listener = listener;
   }

   public String getUrlString() {
      return this.urlString;
   }
}
