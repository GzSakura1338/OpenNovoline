package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemEnchantedBook extends Item {
   public void addEnchantment(ItemStack itemStack, EnchantmentData enchantmentData) {
      NBTTagList nbtTagList = this.getEnchantments(itemStack);
      boolean flag = true;

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound = nbtTagList.getCompoundTagAt(i);
         if (nbtTagCompound.getShort("id") == enchantmentData.enchantmentobj.effectId) {
            if (nbtTagCompound.getShort("lvl") < enchantmentData.enchantmentLevel) {
               nbtTagCompound.setShort("lvl", (short)enchantmentData.enchantmentLevel);
            }

            flag = false;
            break;
         }
      }

      if (flag) {
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         nbtTagCompound2.setShort("id", (short)enchantmentData.enchantmentobj.effectId);
         nbtTagCompound2.setShort("lvl", (short)enchantmentData.enchantmentLevel);
         nbtTagList.appendTag(nbtTagCompound2);
      }

      if (!itemStack.hasTagCompound()) {
         itemStack.setTagCompound(new NBTTagCompound());
      }

      itemStack.getTagCompound().setTag("StoredEnchantments", nbtTagList);
   }

   @Override
   public EnumRarity getRarity(ItemStack itemStack) {
      return this.getEnchantments(itemStack).tagCount() > 0 ? EnumRarity.UNCOMMON : super.getRarity(itemStack);
   }

   @Override
   public boolean isItemTool(ItemStack itemStack) {
      return false;
   }

   public ItemStack getEnchantedItemStack(EnchantmentData enchantmentData) {
      ItemStack itemStack = new ItemStack(this);
      this.addEnchantment(itemStack, enchantmentData);
      return itemStack;
   }

   @Override
   public boolean hasEffect(ItemStack itemStack) {
      return true;
   }

   public NBTTagList getEnchantments(ItemStack itemStack) {
      NBTTagCompound tagCompound = itemStack.getTagCompound();
      return tagCompound != null && tagCompound.hasKey("StoredEnchantments", 9) ? (NBTTagList)tagCompound.getTag("StoredEnchantments") : new NBTTagList();
   }

   public WeightedRandomChestContent getRandom(Random random) {
      return this.getRandom(random, 1, 1, 1);
   }

   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      super.addInformation(itemStack, entityPlayer, list, flag);
      NBTTagList nbtTagList = this.getEnchantments(itemStack);
      if (nbtTagList != null) {
         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            short s = nbtTagList.getCompoundTagAt(i).getShort("id");
            short s2 = nbtTagList.getCompoundTagAt(i).getShort("lvl");
            if (Enchantment.getEnchantmentById(s) != null) {
               list.add(Enchantment.getEnchantmentById(s).getTranslatedName(s2));
            }
         }
      }
   }

   public WeightedRandomChestContent getRandom(Random random, int n, int n2, int n3) {
      ItemStack itemStack = new ItemStack(Items.book, 1, 0);
      EnchantmentHelper.addRandomEnchantment(random, itemStack, 30);
      return new WeightedRandomChestContent(itemStack, n, n2, n3);
   }

   public void getAll(Enchantment enchantment, List<ItemStack> list) {
      for (int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); i++) {
         list.add(this.getEnchantedItemStack(new EnchantmentData(enchantment, i)));
      }
   }
}
