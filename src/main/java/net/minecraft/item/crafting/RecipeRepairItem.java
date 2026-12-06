package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RecipeRepairItem implements IRecipe {
   @Override
   public boolean matches(InventoryCrafting inventoryCrafting, World world) {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
         if (itemStack != null) {
            arrayList.add(itemStack);
            if (arrayList.size() > 1) {
               ItemStack itemStack2 = (ItemStack)arrayList.get(0);
               if (itemStack.getItem() != itemStack2.getItem() || itemStack2.stackSize != 1 || itemStack.stackSize != 1 || !itemStack2.getItem().isDamageable()) {
                  return false;
               }
            }
         }
      }

      return arrayList.size() == 2;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return null;
   }

   @Override
   public int getRecipeSize() {
      return 4;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
         if (itemStack != null) {
            arrayList.add(itemStack);
            if (arrayList.size() > 1) {
               ItemStack itemStack2 = (ItemStack)arrayList.get(0);
               if (itemStack.getItem() != itemStack2.getItem() || itemStack2.stackSize != 1 || itemStack.stackSize != 1 || !itemStack2.getItem().isDamageable()) {
                  return null;
               }
            }
         }
      }

      if (arrayList.size() == 2) {
         ItemStack itemStack3 = (ItemStack)arrayList.get(0);
         ItemStack itemStack4 = (ItemStack)arrayList.get(1);
         if (itemStack3.getItem() == itemStack4.getItem() && itemStack3.stackSize == 1 && itemStack4.stackSize == 1 && itemStack3.getItem().isDamageable()) {
            Item item = itemStack3.getItem();
            int n = item.getMaxDamage() - itemStack3.getItemDamage();
            int n2 = item.getMaxDamage() - itemStack4.getItemDamage();
            int n3 = n + n2 + item.getMaxDamage() * 5 / 100;
            int n4 = item.getMaxDamage() - n3;
            if (n4 < 0) {
               n4 = 0;
            }

            return new ItemStack(itemStack3.getItem(), 1, n4);
         }
      }

      return null;
   }

   @Override
   public ItemStack[] getRemainingItems(InventoryCrafting inventoryCrafting) {
      ItemStack[] itemStackArray = new ItemStack[inventoryCrafting.getSizeInventory()];

      for (int i = 0; i < itemStackArray.length; i++) {
         ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
         if (itemStack != null && itemStack.getItem().hasContainerItem()) {
            itemStackArray[i] = new ItemStack(itemStack.getItem().getContainerItem());
         }
      }

      return itemStackArray;
   }
}
