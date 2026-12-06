package net.minecraft.client.renderer;

import net.minecraft.util.ResourceLocation;

public class BannerTextures {
   public static final ResourceLocation SHIELD_BASE_TEXTURE = new ResourceLocation("novoline/textures/white.png");
   private static String text;

   public static void handleText(String string) {
      text = string;
   }

   static {
      handleText("E923U");
   }
}
