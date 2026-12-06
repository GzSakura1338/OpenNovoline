package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;

public class NextTickListEntry implements Comparable<NextTickListEntry> {
   private final Block block;
   public long scheduledTime;
   public final BlockPos position;
   private static long nextTickEntryID;
   public int priority;
   private long tickEntryID;

   public Block getBlock() {
      return this.block;
   }

   public void setPriority(int n) {
      this.priority = n;
   }

   public int hashCode() {
      return this.position.hashCode();
   }

   public NextTickListEntry(BlockPos position, Block block) {
      this.tickEntryID = nextTickEntryID++;
      this.position = position;
      this.block = block;
   }

   public NextTickListEntry setScheduledTime(long l) {
      this.scheduledTime = l;
      return this;
   }

   public boolean equals(Object object) {
      if (!(object instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry nextTickListEntry = (NextTickListEntry)object;
         return this.position.equals(nextTickListEntry.position) && Block.isEqualTo(this.block, nextTickListEntry.block);
      }
   }

   public int compareTo(NextTickListEntry nextTickListEntry) {
      return this.scheduledTime < nextTickListEntry.scheduledTime
         ? -1
         : (
            this.scheduledTime > nextTickListEntry.scheduledTime
               ? 1
               : (
                  this.priority != nextTickListEntry.priority
                     ? this.priority - nextTickListEntry.priority
                     : (this.tickEntryID < nextTickListEntry.tickEntryID ? -1 : (this.tickEntryID > nextTickListEntry.tickEntryID ? 1 : 0))
               )
         );
   }

   public String toString() {
      return Block.getIdFromBlock(this.block) + ": " + this.position + ", " + this.scheduledTime + ", " + this.priority + ", " + this.tickEntryID;
   }
}
