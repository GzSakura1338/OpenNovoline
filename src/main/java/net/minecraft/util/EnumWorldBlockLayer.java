package net.minecraft.util;

public enum EnumWorldBlockLayer {
   SOLID("Solid"),
   CUTOUT_MIPPED("Mipped Cutout"),
   CUTOUT("Cutout"),
   TRANSLUCENT("Translucent");

   private final String layerName;

   private EnumWorldBlockLayer(String layerName) {
      this.layerName = layerName;
   }

   public String toString() {
      return this.layerName;
   }
}
