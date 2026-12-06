package net.minecraft.client.renderer;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.net.Proxy.Type;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.http.HttpPipeline;
import net.optifine.http.HttpRequest;
import net.optifine.http.HttpResponse;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadDownloadImageData extends SimpleTexture {
   private static final Logger logger = LogManager.getLogger();
   private static final AtomicInteger threadDownloadCounter = new AtomicInteger(0);
   private final IImageBuffer imageBuffer;
   private boolean textureUploaded;
   private final String imageUrl;
   private BufferedImage bufferedImage;
   public boolean pipeline;
   private final File cacheFile;
   private Thread imageThread;
   public Boolean imageFound = null;

   public static String imageUrlOf(ThreadDownloadImageData threadDownloadImageData) {
      return threadDownloadImageData.imageUrl;
   }

   @Override
   public int getGlTextureId() {
      this.checkTextureUploaded();
      return super.getGlTextureId();
   }

   public static BufferedImage bufferedImageOf(ThreadDownloadImageData threadDownloadImageData) {
      return threadDownloadImageData.bufferedImage;
   }

   public static boolean checkThreadDownloadImageData(ThreadDownloadImageData threadDownloadImageData) {
      return threadDownloadImageData.shouldPipeline();
   }

   private boolean shouldPipeline() {
      if (!this.pipeline) {
         return false;
      } else {
         Proxy proxy = Minecraft.getMinecraft().getProxy();
         return (proxy.type() == Type.DIRECT || proxy.type() == Type.SOCKS) && this.imageUrl.startsWith("http://");
      }
   }

   public void loadTextureFromServer() {
      this.imageThread = new Thread("Texture Downloader #" + threadDownloadCounter.incrementAndGet()) {
         public void run() {
            HttpURLConnection httpURLConnection = null;
            ThreadDownloadImageData.createLogger()
               .info(
                  "Downloading http texture from {} to {}",
                  ThreadDownloadImageData.imageUrlOf(ThreadDownloadImageData.this),
                  ThreadDownloadImageData.cacheFileOf(ThreadDownloadImageData.this)
               );
            if (ThreadDownloadImageData.checkThreadDownloadImageData(ThreadDownloadImageData.this)) {
               ThreadDownloadImageData.handleThreadDownloadImageData(ThreadDownloadImageData.this);
            } else {
               try {
                  httpURLConnection = (HttpURLConnection)new URL(ThreadDownloadImageData.imageUrlOf(ThreadDownloadImageData.this))
                     .openConnection(Minecraft.getMinecraft().getProxy());
                  httpURLConnection.setRequestProperty("User-Agent", "Novoline-Networking/1.0");
                  httpURLConnection.setDoInput(true);
                  httpURLConnection.setDoOutput(false);
                  httpURLConnection.connect();
                  if (httpURLConnection.getResponseCode() / 100 == 2) {
                     BufferedImage bufferedImage;
                     if (ThreadDownloadImageData.cacheFileOf(ThreadDownloadImageData.this) != null) {
                        FileUtils.copyInputStreamToFile(httpURLConnection.getInputStream(), ThreadDownloadImageData.cacheFileOf(ThreadDownloadImageData.this));
                        bufferedImage = ImageIO.read(ThreadDownloadImageData.cacheFileOf(ThreadDownloadImageData.this));
                     } else {
                        bufferedImage = TextureUtil.readBufferedImage(httpURLConnection.getInputStream());
                     }

                     if (ThreadDownloadImageData.imageBufferOf(ThreadDownloadImageData.this) != null) {
                        bufferedImage = ThreadDownloadImageData.imageBufferOf(ThreadDownloadImageData.this).parseUserSkin(bufferedImage);
                     }

                     ThreadDownloadImageData.this.setBufferedImage(bufferedImage);
                     return;
                  }

                  if (httpURLConnection.getErrorStream() != null) {
                     Config.handleInputStream(httpURLConnection.getErrorStream());
                  }
               } catch (Exception exception) {
                  ThreadDownloadImageData.createLogger().error("Couldn't download http texture: " + exception.getClass().getName() + ": " + exception.getMessage());
                  return;
               } finally {
                  if (httpURLConnection != null) {
                     httpURLConnection.disconnect();
                  }

                  ThreadDownloadImageData.this.imageFound = ThreadDownloadImageData.bufferedImageOf(ThreadDownloadImageData.this) != null;
               }
            }
         }
      };
      this.imageThread.setDaemon(true);
      this.imageThread.start();
   }

   public void setBufferedImage(BufferedImage bufferedImage) {
      this.bufferedImage = bufferedImage;
      if (this.imageBuffer != null) {
         this.imageBuffer.skinAvailable();
      }

      this.imageFound = this.bufferedImage != null;
   }

   public static File cacheFileOf(ThreadDownloadImageData threadDownloadImageData) {
      return threadDownloadImageData.cacheFile;
   }

   public static Logger createLogger() {
      return logger;
   }

   public ThreadDownloadImageData(File cacheFile, String imageUrl, ResourceLocation textureLocation, IImageBuffer imageBuffer) {
      super(textureLocation);
      this.pipeline = false;
      this.cacheFile = cacheFile;
      this.imageUrl = imageUrl;
      this.imageBuffer = imageBuffer;
   }

   private void checkTextureUploaded() {
      if (!this.textureUploaded && this.bufferedImage != null) {
         this.textureUploaded = true;
         if (this.textureLocation != null) {
            this.deleteGlTexture();
         }

         TextureUtil.uploadTextureImageAllocate(super.getGlTextureId(), this.bufferedImage, false, false);
      }
   }

   public static void handleThreadDownloadImageData(ThreadDownloadImageData threadDownloadImageData) {
      threadDownloadImageData.loadPipelined();
   }

   @Override
   public void loadTexture(IResourceManager iResourceManager) throws IOException {
      if (this.bufferedImage == null && this.textureLocation != null) {
         super.loadTexture(iResourceManager);
      }

      if (this.imageThread == null) {
         if (this.cacheFile != null && this.cacheFile.isFile()) {
            logger.debug("Loading http texture from local cache ({})", this.cacheFile);

            try {
               this.bufferedImage = ImageIO.read(this.cacheFile);
               if (this.imageBuffer != null) {
                  this.setBufferedImage(this.imageBuffer.parseUserSkin(this.bufferedImage));
               }

               this.imageFound = this.bufferedImage != null;
            } catch (IOException ioException) {
               logger.error("Couldn't load skin " + this.cacheFile, ioException);
               this.loadTextureFromServer();
            }
         } else {
            this.loadTextureFromServer();
         }
      }
   }

   public static IImageBuffer imageBufferOf(ThreadDownloadImageData threadDownloadImageData) {
      return threadDownloadImageData.imageBuffer;
   }

   private void loadPipelined() {
      try {
         HttpRequest httpRequest = HttpPipeline.makeRequest(this.imageUrl, Minecraft.getMinecraft().getProxy());
         httpRequest.getHeaders().put("User-Agent", "Novoline-Networking/1.0");
         HttpResponse httpResponse = HttpPipeline.executeRequest(httpRequest);
         if (httpResponse.getStatus() / 100 == 2) {
            byte[] body = httpResponse.getBody();
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);
            BufferedImage bufferedImage;
            if (this.cacheFile != null) {
               FileUtils.copyInputStreamToFile(byteArrayInputStream, this.cacheFile);
               bufferedImage = ImageIO.read(this.cacheFile);
            } else {
               bufferedImage = TextureUtil.readBufferedImage(byteArrayInputStream);
            }

            if (this.imageBuffer != null) {
               bufferedImage = this.imageBuffer.parseUserSkin(bufferedImage);
            }

            this.setBufferedImage(bufferedImage);
            return;
         }
      } catch (Exception exception) {
         logger.error("Couldn't download http texture: " + exception.getClass().getName() + ": " + exception.getMessage());
         return;
      } finally {
         this.imageFound = this.bufferedImage != null;
      }
   }
}
