package wtf.novoline.event;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class ScriptBlockCollisionEvent extends CancellableEvent {
   private AxisAlignedBB axisAlignedBB;
   private Block block;
   private BlockPos blockPos;

   public AxisAlignedBB getAxisAlignedBB() {
      return this.axisAlignedBB;
   }

   public void setAxisAlignedBB(AxisAlignedBB axisAlignedBB) {
      this.axisAlignedBB = axisAlignedBB;
   }

   public void setBlock(Block block) {
      this.block = block;
   }

   public Block getBlock() {
      return this.block;
   }

   public void setBlockPos(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   public ScriptBlockCollisionEvent(Block block, BlockPos blockPos, AxisAlignedBB axisAlignedBB) {
      this.block = block;
      this.blockPos = blockPos;
      this.axisAlignedBB = axisAlignedBB;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }
}
