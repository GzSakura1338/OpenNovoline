package net.minecraft.block.material;

public class MaterialLogic extends Material {
   @Override
   public boolean blocksMovement() {
      return false;
   }

   @Override
   public boolean isSolid() {
      return false;
   }

   public MaterialLogic(MapColor materialMapColor) {
      super(materialMapColor);
      this.setAdventureModeExempt();
   }

   @Override
   public boolean blocksLight() {
      return false;
   }
}
