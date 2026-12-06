package net.minecraft.item.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ShapedRecipes implements IRecipe {
   private final int recipeWidth;
   private final ItemStack recipeOutput;
   private boolean copyIngredientNBT;
   private final ItemStack[] recipeItems;
   private final int recipeHeight;

   public ShapedRecipes(int recipeWidth, int recipeHeight, ItemStack[] recipeItems, ItemStack recipeOutput) {
      this.recipeWidth = recipeWidth;
      this.recipeHeight = recipeHeight;
      this.recipeItems = recipeItems;
      this.recipeOutput = recipeOutput;
   }

   @Override
   public boolean matches(InventoryCrafting inventoryCrafting, World world) {
      for (int i = 0; i <= 3 - this.recipeWidth; i++) {
         for (int j = 0; j <= 3 - this.recipeHeight; j++) {
            if (this.checkMatch(inventoryCrafting, i, j, true)) {
               return true;
            }

            if (this.checkMatch(inventoryCrafting, i, j, false)) {
               return true;
            }
         }
      }

      return false;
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

   @Override
   public int getRecipeSize() {
      return this.recipeWidth * this.recipeHeight;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      ItemStack itemStack = this.getRecipeOutput().copy();
      if (this.copyIngredientNBT) {
         for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
            ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
            if (itemStack2 != null && itemStack2.hasTagCompound()) {
               itemStack.setTagCompound((NBTTagCompound)itemStack2.getTagCompound().copy());
            }
         }
      }

      return itemStack;
   }

   private boolean checkMatch(InventoryCrafting inventoryCrafting, int n, int n2, boolean flag) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            int n3 = i - n;
            int n4 = j - n2;
            ItemStack itemStack = null;
            if (n3 >= 0 && n4 >= 0 && n3 < this.recipeWidth && n4 < this.recipeHeight) {
               if (flag) {
                  itemStack = this.recipeItems[this.recipeWidth - n3 - 1 + n4 * this.recipeWidth];
               } else {
                  itemStack = this.recipeItems[n3 + n4 * this.recipeWidth];
               }
            }

            ItemStack itemStack2 = inventoryCrafting.getStackInRowAndColumn(i, j);
            if (itemStack2 != null || itemStack != null) {
               if (itemStack2 == null && itemStack != null || itemStack2 != null && itemStack == null) {
                  return false;
               }

               if (itemStack.getItem() != itemStack2.getItem()) {
                  return false;
               }

               if (itemStack.getMetadata() != 32767 && itemStack.getMetadata() != itemStack2.getMetadata()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
   }
}
