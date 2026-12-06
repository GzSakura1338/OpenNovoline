package net.minecraft.util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ScreenShotHelper;

public final class ScreenshotSaveThread extends Thread {
   public final Framebuffer framebuffer;
   public final String text;
   public final File file;

   public ScreenshotSaveThread(String arg0, Framebuffer framebuffer, String text, File file) {
      super(arg0);
      this.framebuffer = framebuffer;
      this.text = text;
      this.file = file;
   }

   public void run() {
      ScreenShotHelper.getPixelBuffer().get(ScreenShotHelper.getPixelValues());
      TextureUtil.processPixelValues(ScreenShotHelper.getPixelValues(), this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight);
      BufferedImage bufferedImage;
      if (OpenGlHelper.isFramebufferEnabled()) {
         bufferedImage = new BufferedImage(this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight, 1);
         int n = this.framebuffer.framebufferTextureHeight - this.framebuffer.framebufferHeight;

         for (int i = n; i < this.framebuffer.framebufferTextureHeight; i++) {
            for (int j = 0; j < this.framebuffer.framebufferWidth; j++) {
               bufferedImage.setRGB(j, i - n, ScreenShotHelper.getPixelValues()[i * this.framebuffer.framebufferTextureWidth + j]);
            }
         }
      } else {
         bufferedImage = new BufferedImage(this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight, 1);
         bufferedImage.setRGB(
            0,
            0,
            this.framebuffer.framebufferWidth,
            this.framebuffer.framebufferHeight,
            ScreenShotHelper.getPixelValues(),
            0,
            this.framebuffer.framebufferWidth
         );
      }

      File file;
      if (this.text == null) {
         file = ScreenShotHelper.createFile(this.file);
      } else {
         file = new File(this.file, this.text);
      }

      try {
         ImageIO.write(bufferedImage, "png", file);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }

      super.run();
   }
}
