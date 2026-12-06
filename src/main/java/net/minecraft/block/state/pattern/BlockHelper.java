package net.minecraft.block.state.pattern;

import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;

public class BlockHelper implements Predicate<IBlockState> {
   private final Block block;
   private static Minecraft minecraft;

   private BlockHelper(Block block) {
      this.block = block;
   }

   public static BlockHelper forBlock(Block block) {
      return new BlockHelper(block);
   }

   public boolean apply(IBlockState iBlockState) {
      return iBlockState != null && iBlockState.getBlock() == this.block;
   }
}
