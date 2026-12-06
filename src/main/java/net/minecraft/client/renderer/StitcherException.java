package net.minecraft.client.renderer;

import net.minecraft.client.renderer.texture.Stitcher;

public class StitcherException extends RuntimeException {
   private final Stitcher.Holder holder;

   public StitcherException(Stitcher.Holder holder, String arg0) {
      super(arg0);
      this.holder = holder;
   }
}
