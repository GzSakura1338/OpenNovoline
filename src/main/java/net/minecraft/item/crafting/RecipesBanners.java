package net.minecraft.item.crafting;

import cc.novoline.synthetic.RecipesBannersAccess;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.world.World;

public class RecipesBanners {
   public void addRecipes(CraftingManager craftingManager) {
      for (EnumDyeColor enumDyeColor : EnumDyeColor.values()) {
         craftingManager.addRecipe(
            new ItemStack(Items.banner, 1, enumDyeColor.getDyeDamage()), "###", "###", " | ", '#', new ItemStack(Blocks.wool, 1, enumDyeColor.getMetadata()), '|', Items.stick
         );
      }

      craftingManager.addRecipe(new RecipesBanners.RecipeDuplicatePattern(null));
      craftingManager.addRecipe(new RecipesBanners.RecipeAddPattern(null));
   }

   public static class RecipeAddPattern implements IRecipe {
      public RecipeAddPattern(RecipesBannersAccess recipesBannersAccess) {
         this();
      }

      @Override
      public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
         ItemStack itemStack = null;

         for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
            ItemStack itemStack2 = inventoryCrafting.getStackInSlot(i);
            if (itemStack2 != null && itemStack2.getItem() == Items.banner) {
               itemStack = itemStack2.copy();
               itemStack.stackSize = 1;
               break;
            }
         }

         TileEntityBanner.EnumBannerPattern enumBannerPattern = this.findMatchingPattern(inventoryCrafting);
         if (enumBannerPattern != null) {
            int n = 0;

            for (int j = 0; j < inventoryCrafting.getSizeInventory(); j++) {
               ItemStack itemStack3 = inventoryCrafting.getStackInSlot(j);
               if (itemStack3 != null && itemStack3.getItem() == Items.dye) {
                  n = itemStack3.getMetadata();
                  break;
               }
            }

            NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", true);
            NBTTagList nbtTagList;
            if (nbtTagCompound.hasKey("Patterns", 9)) {
               nbtTagList = nbtTagCompound.getTagList("Patterns", 10);
            } else {
               nbtTagList = new NBTTagList();
               nbtTagCompound.setTag("Patterns", nbtTagList);
            }

            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setString("Pattern", enumBannerPattern.getPatternID());
            nbtTagCompound2.setInteger("Color", n);
            nbtTagList.appendTag(nbtTagCompound2);
         }

         return itemStack;
      }

      private RecipeAddPattern() {
      }

      @Override
      public ItemStack getRecipeOutput() {
         return null;
      }

      private TileEntityBanner.EnumBannerPattern findMatchingPattern(InventoryCrafting inventoryCrafting) {
         for (TileEntityBanner.EnumBannerPattern enumBannerPattern : TileEntityBanner.EnumBannerPattern.values()) {
            if (enumBannerPattern.hasValidCrafting()) {
               boolean flag = true;
               if (enumBannerPattern.hasCraftingStack()) {
                  boolean flag2 = false;
                  boolean flag3 = false;

                  for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
                     ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
                     if (itemStack != null && itemStack.getItem() != Items.banner) {
                        if (itemStack.getItem() == Items.dye) {
                           if (flag3) {
                              flag = false;
                              break;
                           }

                           flag3 = true;
                        } else {
                           if (flag2 || !itemStack.isItemEqual(enumBannerPattern.getCraftingStack())) {
                              flag = false;
                              break;
                           }

                           flag2 = true;
                        }
                     }
                  }

                  if (!flag2) {
                     flag = false;
                  }
               } else if (inventoryCrafting.getSizeInventory() == enumBannerPattern.getCraftingLayers().length * enumBannerPattern.getCraftingLayers()[0].length()) {
                  int n = -1;

                  for (int j = 0; j < inventoryCrafting.getSizeInventory(); j++) {
                     int n2 = j / 3;
                     int n3 = j % 3;
                     ItemStack itemStack2 = inventoryCrafting.getStackInSlot(j);
                     if (itemStack2 != null && itemStack2.getItem() != Items.banner) {
                        if (itemStack2.getItem() != Items.dye) {
                           flag = false;
                           break;
                        }

                        if (n != -1 && n != itemStack2.getMetadata()) {
                           flag = false;
                           break;
                        }

                        if (enumBannerPattern.getCraftingLayers()[n2].charAt(n3) == ' ') {
                           flag = false;
                           break;
                        }

                        n = itemStack2.getMetadata();
                     } else if (enumBannerPattern.getCraftingLayers()[n2].charAt(n3) != ' ') {
                        flag = false;
                        break;
                     }
                  }
               } else {
                  flag = false;
               }

               if (flag) {
                  return enumBannerPattern;
               }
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

      @Override
      public int getRecipeSize() {
         return 10;
      }

      @Override
      public boolean matches(InventoryCrafting inventoryCrafting, World world) {
         boolean flag = false;

         for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack != null && itemStack.getItem() == Items.banner) {
               if (flag) {
                  return false;
               }

               if (TileEntityBanner.getPatterns(itemStack) >= 6) {
                  return false;
               }

               flag = true;
            }
         }

         return !flag ? false : this.findMatchingPattern(inventoryCrafting) != null;
      }
   }

   public static class RecipeDuplicatePattern implements IRecipe {
      @Override
      public ItemStack[] getRemainingItems(InventoryCrafting inventoryCrafting) {
         ItemStack[] itemStackArray = new ItemStack[inventoryCrafting.getSizeInventory()];

         for (int i = 0; i < itemStackArray.length; i++) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack != null) {
               if (itemStack.getItem().hasContainerItem()) {
                  itemStackArray[i] = new ItemStack(itemStack.getItem().getContainerItem());
               } else if (itemStack.hasTagCompound() && TileEntityBanner.getPatterns(itemStack) > 0) {
                  itemStackArray[i] = itemStack.copy();
                  itemStackArray[i].stackSize = 1;
               }
            }
         }

         return itemStackArray;
      }

      private RecipeDuplicatePattern() {
      }

      @Override
      public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
         for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
            ItemStack itemStack = inventoryCrafting.getStackInSlot(i);
            if (itemStack != null && TileEntityBanner.getPatterns(itemStack) > 0) {
               ItemStack itemStack2 = itemStack.copy();
               itemStack2.stackSize = 1;
               return itemStack2;
            }
         }

         return null;
      }

      @Override
      public int getRecipeSize() {
         return 2;
      }

      @Override
      public ItemStack getRecipeOutput() {
         return null;
      }

      @Override
      public boolean matches(InventoryCrafting inventoryCrafting, World world) {
         ItemStack itemStack = null;
         ItemStack itemStack2 = null;

         for (int i = 0; i < inventoryCrafting.getSizeInventory(); i++) {
            ItemStack itemStack3 = inventoryCrafting.getStackInSlot(i);
            if (itemStack3 != null) {
               if (itemStack3.getItem() != Items.banner) {
                  return false;
               }

               if (itemStack != null && itemStack2 != null) {
                  return false;
               }

               int n = TileEntityBanner.getBaseColor(itemStack3);
               boolean flag = TileEntityBanner.getPatterns(itemStack3) > 0;
               if (itemStack != null) {
                  if (flag) {
                     return false;
                  }

                  if (n != TileEntityBanner.getBaseColor(itemStack)) {
                     return false;
                  }

                  itemStack2 = itemStack3;
               } else if (itemStack2 != null) {
                  if (!flag) {
                     return false;
                  }

                  if (n != TileEntityBanner.getBaseColor(itemStack2)) {
                     return false;
                  }

                  itemStack = itemStack3;
               } else if (flag) {
                  itemStack = itemStack3;
               } else {
                  itemStack2 = itemStack3;
               }
            }
         }

         return itemStack != null && itemStack2 != null;
      }

      public RecipeDuplicatePattern(RecipesBannersAccess recipesBannersAccess) {
         this();
      }
   }
}
