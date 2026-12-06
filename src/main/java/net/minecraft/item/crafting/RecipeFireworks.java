package net.minecraft.item.crafting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class RecipeFireworks implements IRecipe {
   private ItemStack recipeOutput;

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
   public boolean matches(InventoryCrafting inventoryCrafting, World world) {
      this.recipeOutput = null;
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      int n4 = 0;
      int n5 = 0;
      int n6 = 0;

      for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
         ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
         if (itemStack != null) {
            if (itemStack.getItem() == Items.gunpowder) {
               n2++;
            } else if (itemStack.getItem() == Items.firework_charge) {
               n4++;
            } else if (itemStack.getItem() == Items.dye) {
               n3++;
            } else if (itemStack.getItem() == Items.paper) {
               n++;
            } else if (itemStack.getItem() == Items.glowstone_dust) {
               n5++;
            } else if (itemStack.getItem() == Items.diamond) {
               n5++;
            } else if (itemStack.getItem() == Items.fire_charge) {
               n6++;
            } else if (itemStack.getItem() == Items.feather) {
               n6++;
            } else if (itemStack.getItem() == Items.gold_nugget) {
               n6++;
            } else {
               if (itemStack.getItem() != Items.skull) {
                  return false;
               }

               n6++;
            }
         }
      }

      n5 = n5 + n3 + n6;
      if (n2 > 3 || n > 1) {
         return false;
      } else if (n2 >= 1 && n == 1 && n5 == 0) {
         this.recipeOutput = new ItemStack(Items.fireworks);
         if (n4 > 0) {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            NBTTagList nbtTagList = new NBTTagList();

            for (int j = 0; j < inventoryCrafting.getSizeInventory(); j++) {
               ItemStack itemStack2 = inventoryCrafting.getStackInSlot(j);
               if (itemStack2 != null && itemStack2.getItem() == Items.firework_charge && itemStack2.hasTagCompound() && itemStack2.getTagCompound().hasKey("Explosion", 10)) {
                  nbtTagList.appendTag(itemStack2.getTagCompound().getCompoundTag("Explosion"));
               }
            }

            nbtTagCompound2.setTag("Explosions", nbtTagList);
            nbtTagCompound2.setByte("Flight", (byte)n2);
            nbtTagCompound.setTag("Fireworks", nbtTagCompound2);
            this.recipeOutput.setTagCompound(nbtTagCompound);
         }

         return true;
      } else if (n2 == 1 && n == 0 && n4 == 0 && n3 > 0 && n6 <= 1) {
         this.recipeOutput = new ItemStack(Items.firework_charge);
         NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
         NBTTagCompound nbtTagCompound4 = new NBTTagCompound();
         int n7 = 0;
         ArrayList arrayList = Lists.newArrayList();

         for (int k = 0; k < inventoryCrafting.getSizeInventory(); k++) {
            ItemStack itemStack3 = inventoryCrafting.getStackInSlot(k);
            if (itemStack3 != null) {
               if (itemStack3.getItem() == Items.dye) {
                  arrayList.add(ItemDye.dyeColors[itemStack3.getMetadata() & 15]);
               } else if (itemStack3.getItem() == Items.glowstone_dust) {
                  nbtTagCompound4.setBoolean("Flicker", true);
               } else if (itemStack3.getItem() == Items.diamond) {
                  nbtTagCompound4.setBoolean("Trail", true);
               } else if (itemStack3.getItem() == Items.fire_charge) {
                  n7 = 1;
               } else if (itemStack3.getItem() == Items.feather) {
                  n7 = 4;
               } else if (itemStack3.getItem() == Items.gold_nugget) {
                  n7 = 2;
               } else if (itemStack3.getItem() == Items.skull) {
                  n7 = 3;
               }
            }
         }

         int[] nArray = new int[arrayList.size()];

         for (int l = 0; l < nArray.length; l++) {
            nArray[l] = (Integer)arrayList.get(l);
         }

         nbtTagCompound4.setIntArray("Colors", nArray);
         nbtTagCompound4.setByte("Type", (byte) n7);
         nbtTagCompound3.setTag("Explosion", nbtTagCompound4);
         this.recipeOutput.setTagCompound(nbtTagCompound3);
         return true;
      } else if (n2 == 0 && n == 0 && n4 == 1 && n3 > 0 && n3 == n5) {
         ArrayList arrayList2 = Lists.newArrayList();

         for (int m = 0; m < inventoryCrafting.getSizeInventory(); m++) {
            ItemStack itemStack4 = inventoryCrafting.getStackInSlot(m);
            if (itemStack4 != null) {
               if (itemStack4.getItem() == Items.dye) {
                  arrayList2.add(ItemDye.dyeColors[itemStack4.getMetadata() & 15]);
               } else if (itemStack4.getItem() == Items.firework_charge) {
                  this.recipeOutput = itemStack4.copy();
                  this.recipeOutput.stackSize = 1;
               }
            }
         }

         int[] nArray2 = new int[arrayList2.size()];

         for (int index = 0; index < nArray2.length; index++) {
            nArray2[index] = (Integer)arrayList2.get(index);
         }

         if (this.recipeOutput != null && this.recipeOutput.hasTagCompound()) {
            NBTTagCompound nbtTagCompound5 = this.recipeOutput.getTagCompound().getCompoundTag("Explosion");
            if (nbtTagCompound5 == null) {
               return false;
            } else {
               nbtTagCompound5.setIntArray("FadeColors", nArray2);
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public int getRecipeSize() {
      return 10;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      return this.recipeOutput.copy();
   }

   @Override
   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
   }
}
