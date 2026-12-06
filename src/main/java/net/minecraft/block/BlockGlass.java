package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.EnumWorldBlockLayer;

public class BlockGlass extends BlockBreakable {
   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   public BlockGlass(Material material, boolean ignoreSimilarity) {
      super(material, ignoreSimilarity);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }
}
