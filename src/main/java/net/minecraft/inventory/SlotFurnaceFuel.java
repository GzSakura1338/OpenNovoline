package net.minecraft.inventory;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

public class SlotFurnaceFuel extends Slot {
   @Override
   public int getItemStackLimit(ItemStack itemStack) {
      return isBucket(itemStack) ? 1 : super.getItemStackLimit(itemStack);
   }

   public static boolean isBucket(ItemStack itemStack) {
      return itemStack != null && itemStack.getItem() != null && itemStack.getItem() == Items.bucket;
   }

   public SlotFurnaceFuel(IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
      super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
   }

   @Override
   public boolean isItemValid(ItemStack itemStack) {
      return TileEntityFurnace.isItemFuel(itemStack) || isBucket(itemStack);
   }
}
