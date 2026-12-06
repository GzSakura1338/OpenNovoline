package net.minecraft.block.material;

public class MaterialPortal extends Material {
   @Override
   public boolean blocksMovement() {
      return false;
   }

   public MaterialPortal(MapColor materialMapColor) {
      super(materialMapColor);
   }

   @Override
   public boolean isSolid() {
      return false;
   }

   @Override
   public boolean blocksLight() {
      return false;
   }
}
