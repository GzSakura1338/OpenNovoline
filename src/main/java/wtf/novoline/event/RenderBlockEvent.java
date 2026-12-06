package wtf.novoline.event;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;

public class RenderBlockEvent implements Event {
   private final IBlockState iBlockState;
   private final BlockPos blockPos;

   public IBlockState getIBlockState() {
      return this.iBlockState;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public RenderBlockEvent(IBlockState iBlockState, BlockPos blockPos) {
      this.iBlockState = iBlockState;
      this.blockPos = blockPos;
   }
}
