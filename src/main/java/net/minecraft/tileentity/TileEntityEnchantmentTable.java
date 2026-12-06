package net.minecraft.tileentity;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IInteractionObject;

public class TileEntityEnchantmentTable extends TileEntity implements ITickable, IInteractionObject {
   private static Random rand = new Random();
   public float bookSpread;
   public float pageFlipPrev;
   public float bookSpreadPrev;
   private String customName;
   public float pageFlipTarget;
   public float targetBookRotation;
   public int tickCount;
   public float bookRotationPrev;
   public float pageFlip;
   public float bookRotation;
   public float pageFlipSpeed;

   @Override
   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   @Override
   public String getGuiID() {
      return "minecraft:enchanting_table";
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerEnchantment(inventoryPlayer, this.worldObj, this.pos);
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.enchant";
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.customName);
      }
   }

   public void setCustomName(String string) {
      this.customName = string;
   }

   @Override
   public void update() {
      this.bookSpreadPrev = this.bookSpread;
      this.bookRotationPrev = this.bookRotation;
      EntityPlayer entityPlayer = this.worldObj.getClosestPlayer(this.pos.getX() + 0.5F, this.pos.getY() + 0.5F, this.pos.getZ() + 0.5F, 3.0);
      if (entityPlayer != null) {
         double d = entityPlayer.posX - (this.pos.getX() + 0.5F);
         double d2 = entityPlayer.posZ - (this.pos.getZ() + 0.5F);
         this.targetBookRotation = (float)MathHelper.atan2(d2, d);
         this.bookSpread += 0.1F;
         if (this.bookSpread < 0.5F || rand.nextInt(40) == 0) {
            float f = this.pageFlipTarget;

            do {
               this.pageFlipTarget = this.pageFlipTarget + (rand.nextInt(4) - rand.nextInt(4));
            } while (f == this.pageFlipTarget);
         }
      } else {
         this.targetBookRotation += 0.02F;
         this.bookSpread -= 0.1F;
      }

      while (this.bookRotation >= (float) Math.PI) {
         this.bookRotation -= (float) (Math.PI * 2);
      }

      while (this.bookRotation < (float) -Math.PI) {
         this.bookRotation += (float) (Math.PI * 2);
      }

      while (this.targetBookRotation >= (float) Math.PI) {
         this.targetBookRotation -= (float) (Math.PI * 2);
      }

      while (this.targetBookRotation < (float) -Math.PI) {
         this.targetBookRotation += (float) (Math.PI * 2);
      }

      float f2 = this.targetBookRotation - this.bookRotation;

      while (f2 >= (float) Math.PI) {
         f2 -= (float) (Math.PI * 2);
      }

      while (f2 < (float) -Math.PI) {
         f2 += (float) (Math.PI * 2);
      }

      this.bookRotation += f2 * 0.4F;
      this.bookSpread = MathHelper.clamp_float(this.bookSpread, 0.0F, 1.0F);
      this.tickCount++;
      this.pageFlipPrev = this.pageFlip;
      float f3 = (this.pageFlipTarget - this.pageFlip) * 0.4F;
      float f4 = 0.2F;
      f3 = MathHelper.clamp_float(f3, -f4, f4);
      this.pageFlipSpeed = this.pageFlipSpeed + (f3 - this.pageFlipSpeed) * 0.9F;
      this.pageFlip = this.pageFlip + this.pageFlipSpeed;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }
   }
}
