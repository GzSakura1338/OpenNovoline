package net.minecraft.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.LockCode;

public abstract class TileEntityLockable extends TileEntity implements IInteractionObject, ILockableContainer {
   private LockCode code = LockCode.EMPTY_CODE;

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      if (this.code != null) {
         this.code.toNBT(nbtTagCompound);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.code = LockCode.fromNBT(nbtTagCompound);
   }

   @Override
   public void setLockCode(LockCode lockCode) {
      this.code = lockCode;
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   @Override
   public boolean isLocked() {
      return this.code != null && !this.code.isEmpty();
   }

   @Override
   public LockCode getLockCode() {
      return this.code;
   }
}
