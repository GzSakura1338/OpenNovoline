package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.util.StatCollector;

public class ItemFireworkCharge extends Item {
   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      if (itemStack.hasTagCompound()) {
         NBTTagCompound nbtTagCompound = itemStack.getTagCompound().getCompoundTag("Explosion");
         if (nbtTagCompound != null) {
            addExplosionInfo(nbtTagCompound, list);
         }
      }
   }

   @Override
   public int getColorFromItemStack(ItemStack itemStack, int n) {
      if (n != 1) {
         return super.getColorFromItemStack(itemStack, n);
      } else {
         NBTBase nbtBase = getExplosionTag(itemStack, "Colors");
         if (!(nbtBase instanceof NBTTagIntArray)) {
            return 9079434;
         } else {
            NBTTagIntArray nbtTagIntArray = (NBTTagIntArray)nbtBase;
            int[] intArray = nbtTagIntArray.getIntArray();
            if (intArray.length == 1) {
               return intArray[0];
            } else {
               int n2 = 0;
               int n3 = 0;
               int n4 = 0;

               for (int n5 : intArray) {
                  n2 += (n5 & 0xFF0000) >> 16;
                  n3 += (n5 & 0xFF00) >> 8;
                  n4 += n5 & 0xFF;
               }

               n2 /= intArray.length;
               n3 /= intArray.length;
               n4 /= intArray.length;
               return n2 << 16 | n3 << 8 | n4;
            }
         }
      }
   }

   public static void addExplosionInfo(NBTTagCompound nbtTagCompound, List<String> list) {
      byte b = nbtTagCompound.getByte("Type");
      if (b >= 0 && b <= 4) {
         list.add(StatCollector.translateToLocal("item.fireworksCharge.type." + b).trim());
      } else {
         list.add(StatCollector.translateToLocal("item.fireworksCharge.type").trim());
      }

      int[] nArray = nbtTagCompound.getIntArray("Colors");
      if (nArray.length > 0) {
         boolean flag = true;
         String string = "";

         for (int n : nArray) {
            if (!flag) {
               string = string + ", ";
            }

            flag = false;
            boolean flag2 = false;

            for (int i = 0; i < ItemDye.dyeColors.length; i++) {
               if (n == ItemDye.dyeColors[i]) {
                  flag2 = true;
                  string = string + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(i).getUnlocalizedName());
                  break;
               }
            }

            if (!flag2) {
               string = string + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         list.add(string);
      }

      int[] nArray2 = nbtTagCompound.getIntArray("FadeColors");
      if (nArray2.length > 0) {
         boolean flag3 = true;
         String string2 = StatCollector.translateToLocal("item.fireworksCharge.fadeTo") + " ";

         for (int n2 : nArray2) {
            if (!flag3) {
               string2 = string2 + ", ";
            }

            flag3 = false;
            boolean flag4 = false;

            for (int j = 0; j < 16; j++) {
               if (n2 == ItemDye.dyeColors[j]) {
                  flag4 = true;
                  string2 = string2 + StatCollector.translateToLocal("item.fireworksCharge." + EnumDyeColor.byDyeDamage(j).getUnlocalizedName());
                  break;
               }
            }

            if (!flag4) {
               string2 = string2 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         list.add(string2);
      }

      boolean flag5 = nbtTagCompound.getBoolean("Trail");
      if (flag5) {
         list.add(StatCollector.translateToLocal("item.fireworksCharge.trail"));
      }

      boolean flag6 = nbtTagCompound.getBoolean("Flicker");
      if (flag6) {
         list.add(StatCollector.translateToLocal("item.fireworksCharge.flicker"));
      }
   }

   public static NBTBase getExplosionTag(ItemStack itemStack, String string) {
      if (itemStack.hasTagCompound()) {
         NBTTagCompound nbtTagCompound = itemStack.getTagCompound().getCompoundTag("Explosion");
         if (nbtTagCompound != null) {
            return nbtTagCompound.getTag(string);
         }
      }

      return null;
   }
}
