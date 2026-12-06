package net.minecraft.world.gen;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;

public class FlatLayerInfo {
   private final int version;
   private int layerMinimumY;
   private int layerCount = 1;
   private IBlockState layerMaterial;

   public int getLayerCount() {
      return this.layerCount;
   }

   private Block getLayerMaterialBlock() {
      return this.layerMaterial.getBlock();
   }

   public String toString() {
      String string;
      if (this.version >= 3) {
         ResourceLocation resourceLocation = Block.blockRegistry.getNameForObject(this.getLayerMaterialBlock());
         string = resourceLocation == null ? "null" : resourceLocation.toString();
         if (this.layerCount > 1) {
            string = this.layerCount + "*" + string;
         }
      } else {
         string = Integer.toString(Block.getIdFromBlock(this.getLayerMaterialBlock()));
         if (this.layerCount > 1) {
            string = this.layerCount + "x" + string;
         }
      }

      int fillBlockMeta = this.getFillBlockMeta();
      if (fillBlockMeta > 0) {
         string = string + ":" + fillBlockMeta;
      }

      return string;
   }

   private int getFillBlockMeta() {
      return this.layerMaterial.getBlock().getMetaFromState(this.layerMaterial);
   }

   public int getMinY() {
      return this.layerMinimumY;
   }

   public FlatLayerInfo(int layerCount, Block block) {
      this(3, layerCount, block);
   }

   public FlatLayerInfo(int version, int layerCount, Block block) {
      this.version = version;
      this.layerCount = layerCount;
      this.layerMaterial = block.getDefaultState();
   }

   public FlatLayerInfo(int version, int layerCount, Block block, int n) {
      this(version, layerCount, block);
      this.layerMaterial = block.getStateFromMeta(n);
   }

   public IBlockState getLayerMaterial() {
      return this.layerMaterial;
   }

   public void setMinY(int n) {
      this.layerMinimumY = n;
   }
}
