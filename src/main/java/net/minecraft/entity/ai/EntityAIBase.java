package net.minecraft.entity.ai;

public abstract class EntityAIBase {
   private int mutexBits;

   public void startExecuting() {
   }

   public boolean isInterruptible() {
      return true;
   }

   public int getMutexBits() {
      return this.mutexBits;
   }

   public abstract boolean shouldExecute();

   public void setMutexBits(int n) {
      this.mutexBits = n;
   }

   public void resetTask() {
   }

   public boolean continueExecuting() {
      return this.shouldExecute();
   }

   public void updateTask() {
   }
}
