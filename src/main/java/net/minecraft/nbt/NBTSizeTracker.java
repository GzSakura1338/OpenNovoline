package net.minecraft.nbt;

public class NBTSizeTracker {
   public static final NBTSizeTracker INFINITE = new NBTSizeTracker(0L) {
      @Override
      public void read(long l) {
      }
   };
   private long read;
   private final long max;

   public void read(long l) {
      this.read += l / 8L;
      if (this.read > this.max) {
         throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + this.read + "bytes where max allowed: " + this.max);
      }
   }

   public NBTSizeTracker(long max) {
      this.max = max;
   }
}
