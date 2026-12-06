package net.minecraft.entity.player;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public enum EnumPlayerModelParts {
   CAPE(0, "cape"),
   JACKET(1, "jacket"),
   LEFT_SLEEVE(2, "left_sleeve"),
   RIGHT_SLEEVE(3, "right_sleeve"),
   LEFT_PANTS_LEG(4, "left_pants_leg"),
   RIGHT_PANTS_LEG(5, "right_pants_leg"),
   HAT(6, "hat");

   private final int partId;
   private final String partName;
   private final int partMask;
   private final IChatComponent nameComponent;

   public String getPartName() {
      return this.partName;
   }

   private EnumPlayerModelParts(int n, String string) {
      this.partId = n;
      this.partMask = 1 << n;
      this.partName = string;
      this.nameComponent = new ChatComponentTranslation("options.modelPart." + string);
   }

   public int getPartId() {
      return this.partId;
   }

   public IChatComponent getNameComponent() {
      return this.nameComponent;
   }

   public int getPartMask() {
      return this.partMask;
   }
}
