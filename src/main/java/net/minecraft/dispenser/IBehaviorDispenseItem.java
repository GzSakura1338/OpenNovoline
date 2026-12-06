package net.minecraft.dispenser;

import net.minecraft.item.ItemStack;

public interface IBehaviorDispenseItem {
   IBehaviorDispenseItem itemDispenseBehaviorProvider = new IBehaviorDispenseItem() {
      @Override
      public ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
         return itemStack;
      }
   };

   ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);
}
