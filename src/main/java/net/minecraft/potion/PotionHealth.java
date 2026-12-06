package net.minecraft.potion;

import net.minecraft.util.ResourceLocation;

public class PotionHealth extends Potion {
   public PotionHealth(int n, ResourceLocation resourceLocation, boolean flag, int liquidColor) {
      super(n, resourceLocation, flag, liquidColor);
   }

   @Override
   public boolean isReady(int n, int n2) {
      return n >= 1;
   }

   @Override
   public boolean isInstant() {
      return true;
   }
}
