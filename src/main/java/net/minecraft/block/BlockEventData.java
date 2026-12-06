package net.minecraft.block;

import net.minecraft.util.BlockPos;

public class BlockEventData {
   private final int eventParameter;
   private final BlockPos position;
   private final Block blockType;
   private final int eventID;

   public BlockEventData(BlockPos position, Block blockType, int eventID, int eventParameter) {
      this.position = position;
      this.eventID = eventID;
      this.eventParameter = eventParameter;
      this.blockType = blockType;
   }

   public String toString() {
      return "TE(" + this.position + ")," + this.eventID + "," + this.eventParameter + "," + this.blockType;
   }

   public int getEventParameter() {
      return this.eventParameter;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public boolean equals(Object object) {
      if (!(object instanceof BlockEventData)) {
         return false;
      } else {
         BlockEventData blockEventData = (BlockEventData)object;
         return this.position.equals(blockEventData.position)
            && this.eventID == blockEventData.eventID
            && this.eventParameter == blockEventData.eventParameter
            && this.blockType == blockEventData.blockType;
      }
   }

   public int getEventID() {
      return this.eventID;
   }

   public Block getBlock() {
      return this.blockType;
   }
}
