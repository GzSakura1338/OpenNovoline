package net.optifine.http;

import net.minecraft.client.Minecraft;

public class FileDownloadThread extends Thread {
   private IFileDownloadListener listener;
   private String urlString = null;

   public String getUrlString() {
      return this.urlString;
   }

   public FileDownloadThread(String urlString, IFileDownloadListener listener) {
      this.listener = null;
      this.urlString = urlString;
      this.listener = listener;
   }

   public IFileDownloadListener getListener() {
      return this.listener;
   }

   public void run() {
      try {
         byte[] bArray = HttpPipeline.get(this.urlString, Minecraft.getMinecraft().getProxy());
         this.listener.fileDownloadFinished(this.urlString, bArray, (Throwable)null);
      } catch (Exception exception) {
         this.listener.fileDownloadFinished(this.urlString, (byte[])null, exception);
      }
   }
}
