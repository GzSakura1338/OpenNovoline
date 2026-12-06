package cc.novoline.misc;

import java.awt.image.BufferedImage;
import java.lang.ref.WeakReference;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.util.ResourceLocation;
import net.optifine.player.CapeUtils;

public class IImageBufferImpl implements IImageBuffer {
   public final WeakReference weakReference;
   public final ResourceLocation resourceLocation;
   public ImageBufferDownload imageBufferDownload;

   @Override
   public BufferedImage parseUserSkin(BufferedImage bufferedImage) {
      return null;
   }

   @Override
   public void skinAvailable() {
   }

   public IImageBufferImpl(AbstractClientPlayer abstractClientPlayer, ResourceLocation resourceLocation) {
      this.weakReference = new WeakReference(abstractClientPlayer);
      this.resourceLocation = resourceLocation;
      this.imageBufferDownload = new ImageBufferDownload();
   }

   public BufferedImage computeBufferedImage(BufferedImage bufferedImage) {
      return CapeUtils.parseCape(bufferedImage);
   }

   public void run() {
      AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)this.weakReference.get();
      if (abstractClientPlayer != null) {
         abstractClientPlayer.setLocationOfCape(this.resourceLocation);
      }
   }
}
