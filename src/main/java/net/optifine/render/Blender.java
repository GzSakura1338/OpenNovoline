package net.optifine.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.src.Config;

public class Blender {
   public static final int BLEND_ALPHA = 0;
   public static final int BLEND_REPLACE = 8;
   public static final int BLEND_OVERLAY = 7;
   public static final int BLEND_MULTIPLY = 3;
   public static final int BLEND_SCREEN = 6;
   public static final int CONSTANT_1 = 1;
   public static final int BLEND_BURN = 5;
   public static final int BLEND_DODGE = 4;
   public static final int BLEND_SUBSTRACT = 2;
   public static final int CONSTANT_12 = 1;

   public static void setupBlend(int n, float f) {
      switch (n) {
         case 0:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1.0F, 1.0F, 1.0F, f);
            break;
         case 1:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            GlStateManager.color(1.0F, 1.0F, 1.0F, f);
            break;
         case 2:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(775, 0);
            GlStateManager.color(f, f, f, 1.0F);
            break;
         case 3:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(774, 771);
            GlStateManager.color(f, f, f, f);
            break;
         case 4:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(1, 1);
            GlStateManager.color(f, f, f, 1.0F);
            break;
         case 5:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(0, 769);
            GlStateManager.color(f, f, f, 1.0F);
            break;
         case 6:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(1, 769);
            GlStateManager.color(f, f, f, 1.0F);
            break;
         case 7:
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(774, 768);
            GlStateManager.color(f, f, f, 1.0F);
            break;
         case 8:
            GlStateManager.enableAlpha();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, f);
      }

      GlStateManager.enableTexture2D();
   }

   public static void clearBlend(float f) {
      GlStateManager.disableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 1);
      GlStateManager.color(1.0F, 1.0F, 1.0F, f);
   }

   public static int parseBlend(String string) {
      if (string == null) {
         return 1;
      } else {
         string = string.toLowerCase().trim();
         if (string.equals("alpha")) {
            return 0;
         } else if (string.equals("add")) {
            return 1;
         } else if (string.equals("subtract")) {
            return 2;
         } else if (string.equals("multiply")) {
            return 3;
         } else if (string.equals("dodge")) {
            return 4;
         } else if (string.equals("burn")) {
            return 5;
         } else if (string.equals("screen")) {
            return 6;
         } else if (string.equals("overlay")) {
            return 7;
         } else if (string.equals("replace")) {
            return 8;
         } else {
            Config.warn("Unknown blend: " + string);
            return 1;
         }
      }
   }
}
