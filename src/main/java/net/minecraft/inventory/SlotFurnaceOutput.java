package net.minecraft.inventory;

import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.MathHelper;

public class SlotFurnaceOutput extends Slot {
   private EntityPlayer thePlayer;
   private int amountCrafted;

   public SlotFurnaceOutput(EntityPlayer thePlayer, IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
      super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
      this.thePlayer = thePlayer;
   }

   @Override
   public boolean isItemValid(ItemStack itemStack) {
      return false;
   }

   @Override
   public void onCrafting(ItemStack itemStack) {
      itemStack.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.amountCrafted);
      if (!this.thePlayer.worldObj.isRemote) {
         int n = this.amountCrafted;
         float f = FurnaceRecipes.instance().getSmeltingExperience(itemStack);
         if (f == 0.0F) {
            n = 0;
         } else if (f < 1.0F) {
            int n2 = MathHelper.floor_float(n * f);
            if (n2 < MathHelper.ceiling_float_int(n * f) && Math.random() < n * f - n2) {
               n2++;
            }

            n = n2;
         }

         while (n > 0) {
            int n3 = EntityXPOrb.getXPSplit(n);
            n -= n3;
            this.thePlayer
               .worldObj
               .spawnEntityInWorld(new EntityXPOrb(this.thePlayer.worldObj, this.thePlayer.posX, this.thePlayer.posY + 0.5, this.thePlayer.posZ + 0.5, n3));
         }
      }

      this.amountCrafted = 0;
      if (itemStack.getItem() == Items.iron_ingot) {
         this.thePlayer.triggerAchievement(AchievementList.acquireIron);
      }

      if (itemStack.getItem() == Items.cooked_fish) {
         this.thePlayer.triggerAchievement(AchievementList.cookFish);
      }
   }

   @Override
   public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
      this.onCrafting(itemStack);
      super.onPickupFromSlot(entityPlayer, itemStack);
   }

   @Override
   public ItemStack decrStackSize(int n) {
      if (this.getHasStack()) {
         this.amountCrafted = this.amountCrafted + Math.min(n, this.getStack().stackSize);
      }

      return super.decrStackSize(n);
   }

   @Override
   public void onCrafting(ItemStack itemStack, int n) {
      this.amountCrafted += n;
      this.onCrafting(itemStack);
   }
}
