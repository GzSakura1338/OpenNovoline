package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerWorkbench extends Container {
   private World worldObj;
   private BlockPos pos;
   public IInventory craftResult;
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 3, 3);

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.worldObj.getBlockState(this.pos).getBlock() == Blocks.crafting_table
         && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 9; i++) {
            ItemStack itemStack = this.craftMatrix.removeStackFromSlot(i);
            if (itemStack != null) {
               entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
            }
         }
      }
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n == 0) {
            if (!this.mergeItemStack(stack, 10, 46, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
         } else if (n >= 10 && n < 37) {
            if (!this.mergeItemStack(stack, 37, 46, false)) {
               return null;
            }
         } else if (n >= 37 && n < 46) {
            if (!this.mergeItemStack(stack, 10, 37, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 10, 46, false)) {
            return null;
         }

         if (stack.stackSize == 0) {
            slot.putStack(null);
         } else {
            slot.onSlotChanged();
         }

         if (stack.stackSize == itemStack.stackSize) {
            return null;
         }

         slot.onPickupFromSlot(entityPlayer, stack);
      }

      return itemStack;
   }

   public ContainerWorkbench(InventoryPlayer inventoryPlayer, World worldObj, BlockPos pos) {
      this.craftResult = new InventoryCraftResult();
      this.worldObj = worldObj;
      this.pos = pos;
      this.addSlotToContainer(new SlotCrafting(inventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 124, 35));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            this.addSlotToContainer(new Slot(this.craftMatrix, j + i * 3, 30 + j * 18, 17 + i * 18));
         }
      }

      for (int k = 0; k < 3; k++) {
         for (int l = 0; l < 9; l++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, l + k * 9 + 9, 8 + l * 18, 84 + k * 18));
         }
      }

      for (int m = 0; m < 9; m++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, m, 8 + m * 18, 142));
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }

   @Override
   public void onCraftMatrixChanged(IInventory iInventory) {
      this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.worldObj));
   }

   @Override
   public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
      return slot.inventory != this.craftResult && super.canMergeSlot(itemStack, slot);
   }
}
