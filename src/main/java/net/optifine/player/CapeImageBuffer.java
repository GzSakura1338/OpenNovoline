package net.optifine.player;

import java.awt.image.BufferedImage;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.util.ResourceLocation;

public final class CapeImageBuffer implements IImageBuffer {
   public final ResourceLocation resourceLocation;
   public final AbstractClientPlayer player;
   public ImageBufferDownload imageBufferDownload;

   public CapeImageBuffer(AbstractClientPlayer player, ResourceLocation resourceLocation) {
      this.player = player;
      this.resourceLocation = resourceLocation;
      this.imageBufferDownload = new ImageBufferDownload();
   }

   @Override
   public void skinAvailable() {
      this.player.setLocationOfCape(this.resourceLocation);
   }

   @Override
   public BufferedImage parseUserSkin(BufferedImage bufferedImage) {
      return CapeUtils.parseCape(bufferedImage);
   }
}
