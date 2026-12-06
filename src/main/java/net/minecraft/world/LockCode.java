package net.minecraft.world;

import net.minecraft.nbt.NBTTagCompound;

public class LockCode {
   public static final LockCode EMPTY_CODE = new LockCode("");
   private final String lock;

   public String getLock() {
      return this.lock;
   }

   public boolean isEmpty() {
      return this.lock == null || this.lock.isEmpty();
   }

   public static LockCode fromNBT(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.hasKey("Lock", 8)) {
         String string = nbtTagCompound.getString("Lock");
         return new LockCode(string);
      } else {
         return EMPTY_CODE;
      }
   }

   public LockCode(String lock) {
      this.lock = lock;
   }

   public void toNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setString("Lock", this.lock);
   }
}
