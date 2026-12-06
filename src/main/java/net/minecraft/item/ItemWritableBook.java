package net.minecraft.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemWritableBook extends Item {
   public static boolean isNBTValid(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound == null) {
         return false;
      } else if (!nbtTagCompound.hasKey("pages", 9)) {
         return false;
      } else {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("pages", 8);

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            String string = nbtTagList.getStringTagAt(i);
            if (string == null) {
               return false;
            }

            if (string.length() > 32767) {
               return false;
            }
         }

         return true;
      }
   }

   public ItemWritableBook() {
      this.setMaxStackSize(1);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      entityPlayer.displayGUIBook(itemStack);
      entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      return itemStack;
   }
}
