package net.minecraft.block;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.block.material.Material;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;

public class BlockLeavesBase extends Block {
   private static final Map<Block, Integer> MAP = new IdentityHashMap();
   public boolean fancyGraphics;

   public static void handleBlock(Block block, int n) {
      if (!MAP.containsKey(block)) {
         MAP.put(block, block.getLightOpacity());
      }

      block.setLightOpacity(n);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public BlockLeavesBase(Material material, boolean fancyGraphics) {
      super(material);
      this.fancyGraphics = fancyGraphics;
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return (!Config.isCullFacesLeaves() || iBlockAccess.getBlockState(blockPos).getBlock() != this) && super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
   }

   public static void handleBlock(Block block) {
      if (MAP.containsKey(block)) {
         int n = (Integer)MAP.get(block);
         handleBlock(block, n);
      }
   }
}
