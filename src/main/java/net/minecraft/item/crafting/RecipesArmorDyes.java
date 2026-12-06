package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RecipesArmorDyes implements IRecipe {
   @Override
   public boolean matches(InventoryCrafting inventoryCrafting, World world) {
      ItemStack itemStack = null;
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
         if (itemStack2 != null) {
            if (itemStack2.getItem() instanceof ItemArmor) {
               ItemArmor itemArmor = (ItemArmor)itemStack2.getItem();
               if (itemArmor.getArmorMaterial() != ItemArmor.ArmorMaterial.LEATHER || itemStack != null) {
                  return false;
               }

               itemStack = itemStack2;
            } else {
               if (itemStack2.getItem() != Items.dye) {
                  return false;
               }

               arrayList.add(itemStack2);
            }
         }
      }

      return itemStack != null && !arrayList.isEmpty();
   }

   @Override
   public int getRecipeSize() {
      return 10;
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
   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      ItemStack itemStack = null;
      int[] nArray = new int[3];
      int n = 0;
      int n2 = 0;
      ItemArmor itemArmor = null;

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
         if (itemStack2 != null) {
            if (itemStack2.getItem() instanceof ItemArmor) {
               itemArmor = (ItemArmor)itemStack2.getItem();
               if (itemArmor.getArmorMaterial() != ItemArmor.ArmorMaterial.LEATHER || itemStack != null) {
                  return null;
               }

               itemStack = itemStack2.copy();
               itemStack.stackSize = 1;
               if (itemArmor.hasColor(itemStack2)) {
                  int n3 = itemArmor.getColor(itemStack);
                  float f = (n3 >> 16 & 0xFF) / 255.0F;
                  float f2 = (n3 >> 8 & 0xFF) / 255.0F;
                  float f3 = (n3 & 0xFF) / 255.0F;
                  n = (int)(n + Math.max(f, Math.max(f2, f3)) * 255.0F);
                  nArray[0] = (int)(nArray[0] + f * 255.0F);
                  nArray[1] = (int)(nArray[1] + f2 * 255.0F);
                  nArray[2] = (int)(nArray[2] + f3 * 255.0F);
                  n2++;
               }
            } else {
               if (itemStack2.getItem() != Items.dye) {
                  return null;
               }

               float[] fArray = EntitySheep.getDyeRgb(EnumDyeColor.byDyeDamage(itemStack2.getMetadata()));
               int n4 = (int)(fArray[0] * 255.0F);
               int n5 = (int)(fArray[1] * 255.0F);
               int n6 = (int)(fArray[2] * 255.0F);
               n += Math.max(n4, Math.max(n5, n6));
               nArray[0] += n4;
               nArray[1] += n5;
               nArray[2] += n6;
               n2++;
            }
         }
      }

      if (itemArmor == null) {
         return null;
      } else {
         int n7 = nArray[0] / n2;
         int n8 = nArray[1] / n2;
         int n9 = nArray[2] / n2;
         float f4 = (float)n / n2;
         float f5 = Math.max(n7, Math.max(n8, n9));
         n7 = (int)(n7 * f4 / f5);
         n8 = (int)(n8 * f4 / f5);
         n9 = (int)(n9 * f4 / f5);
         int n10 = (n7 << 8) + n8;
         n10 = (n10 << 8) + n9;
         itemArmor.setColor(itemStack, n10);
         return itemStack;
      }
   }

   @Override
   public ItemStack getRecipeOutput() {
      return null;
   }
}
