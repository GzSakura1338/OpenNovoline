package net.minecraft.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class RecipeBookCloning implements IRecipe {
   @Override
   public boolean matches(InventoryCrafting inventoryCrafting, World world) {
      int n = 0;
      ItemStack itemStack = null;

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
         if (itemStack2 != null) {
            if (itemStack2.getItem() == Items.written_book) {
               if (itemStack != null) {
                  return false;
               }

               itemStack = itemStack2;
            } else {
               if (itemStack2.getItem() != Items.writable_book) {
                  return false;
               }

               n++;
            }
         }
      }

      return itemStack != null && n > 0;
   }

   @Override
   public ItemStack[] getRemainingItems(InventoryCrafting inventoryCrafting) {
      ItemStack[] itemStackArray = new ItemStack[inventoryCrafting.getSizeInventory()];

      for (int i = 0; i < itemStackArray.length; i++) {
         ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
         if (itemStack != null && itemStack.getItem() instanceof ItemEditableBook) {
            itemStackArray[i] = itemStack;
            break;
         }
      }

      return itemStackArray;
   }

   @Override
   public int getRecipeSize() {
      return 9;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return null;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      int n = 0;
      ItemStack itemStack = null;

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
         if (itemStack2 != null) {
            if (itemStack2.getItem() == Items.written_book) {
               if (itemStack != null) {
                  return null;
               }

               itemStack = itemStack2;
            } else {
               if (itemStack2.getItem() != Items.writable_book) {
                  return null;
               }

               n++;
            }
         }
      }

      if (itemStack != null && n >= 1 && itemStack.getTagCompound().getInteger("generation") < 2) {
         ItemStack itemStack3 = new ItemStack(Items.written_book, n);
         itemStack3.setTagCompound((NBTTagCompound)itemStack.getTagCompound().copy());
         itemStack3.getTagCompound().setInteger("generation", itemStack.getTagCompound().getInteger("generation") + 1);
         if (itemStack.hasDisplayName()) {
            itemStack3.setStackDisplayName(itemStack.getDisplayName());
         }

         return itemStack3;
      } else {
         return null;
      }
   }
}
