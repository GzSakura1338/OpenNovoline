package net.optifine.player;

import wtf.novoline.irc.CapeUser;
import wtf.novoline.Novoline;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FilenameUtils;

public class CapeUtils {
   public static void downloadCape(AbstractClientPlayer abstractClientPlayer) {
      String nameClear = abstractClientPlayer.getNameClear();
      if (nameClear != null && !nameClear.isEmpty()) {
         String string = "http://s.optifine.net/capes/" + nameClear + ".png";

         for (CapeUser capeUser : Novoline.getInstance().getIrcClient().getCapeUsers()) {
            if (capeUser.getPlayerName().equals(nameClear)) {
               string = "http://novoline.lol/flow/cape?id=" + capeUser.getCapeId();
               System.out.println(capeUser.getPlayerName());
               break;
            }
         }

         String string3 = FilenameUtils.getBaseName(string);
         ResourceLocation resourceLocation = new ResourceLocation("capeof/" + string3);
         TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
         ITextureObject iTextureObject = textureManager.getTexture(resourceLocation);
         if (iTextureObject instanceof ThreadDownloadImageData) {
            ThreadDownloadImageData threadDownloadImageData = (ThreadDownloadImageData)iTextureObject;
            if (threadDownloadImageData.imageFound != null) {
               if (threadDownloadImageData.imageFound) {
                  abstractClientPlayer.setLocationOfCape(resourceLocation);
               }

               return;
            }
         }

         CapeImageBuffer capeImageBuffer = new CapeImageBuffer(abstractClientPlayer, resourceLocation);
         ThreadDownloadImageData threadDownloadImageData2 = new ThreadDownloadImageData(null, string, null, capeImageBuffer);
         threadDownloadImageData2.pipeline = true;
         textureManager.loadTexture(resourceLocation, threadDownloadImageData2);
      }
   }

   public static BufferedImage parseCape(BufferedImage bufferedImage) {
      int n = 64;
      int n2 = 32;
      int width = bufferedImage.getWidth();

      for (int i = bufferedImage.getHeight(); n < width || n2 < i; n2 *= 2) {
         n *= 2;
      }

      BufferedImage bufferedImage2 = new BufferedImage(n, n2, 2);
      Graphics graphics = bufferedImage2.getGraphics();
      graphics.drawImage(bufferedImage, 0, 0, null);
      graphics.dispose();
      return bufferedImage2;
   }
}
