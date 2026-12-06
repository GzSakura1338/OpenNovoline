package wtf.novoline.event;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class BlockCollisionEvent extends CancellableEvent {
   private Block block;
   private AxisAlignedBB axisAlignedBB;
   private BlockPos blockPos;

   public BlockCollisionEvent(Block block, BlockPos blockPos, AxisAlignedBB axisAlignedBB) {
      ScriptBlockCollisionEvent scriptBlockCollisionEvent = new ScriptBlockCollisionEvent(block, blockPos, axisAlignedBB);
      EventBus.post(scriptBlockCollisionEvent);
      this.block = scriptBlockCollisionEvent.getBlock();
      this.blockPos = scriptBlockCollisionEvent.getBlockPos();
      this.axisAlignedBB = scriptBlockCollisionEvent.getAxisAlignedBB();
   }

   @ScriptApi
   public void setBoundingBox(AxisAlignedBB axisAlignedBB) {
      this.axisAlignedBB = axisAlignedBB;
   }

   @ScriptApi
   public AxisAlignedBB getBoundingBox() {
      return this.axisAlignedBB;
   }

   @ScriptApi
   public Block getBlock() {
      return this.block;
   }

   @ScriptApi
   public BlockPos getPos() {
      return this.blockPos;
   }

   @ScriptApi
   public void setBlockPos(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   @ScriptApi
   public void setBlock(Block block) {
      this.block = block;
   }
}
