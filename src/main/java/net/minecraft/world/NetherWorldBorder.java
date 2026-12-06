package net.minecraft.world;

import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.border.WorldBorder;

public class NetherWorldBorder extends WorldBorder {
   public final WorldProviderHell worldProviderHell;

   public NetherWorldBorder(WorldProviderHell worldProviderHell) {
      this.worldProviderHell = worldProviderHell;
   }

   @Override
   public double getCenterZ() {
      return super.getCenterZ() / 8.0;
   }

   @Override
   public double getCenterX() {
      return super.getCenterX() / 8.0;
   }
}
