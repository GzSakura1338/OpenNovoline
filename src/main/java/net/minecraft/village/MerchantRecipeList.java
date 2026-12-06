package net.minecraft.village;

import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.PacketBuffer;

public class MerchantRecipeList extends ArrayList<MerchantRecipe> {
   public NBTTagCompound getRecipiesAsTags() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      NBTTagList nbtTagList = new NBTTagList();

      for (MerchantRecipe merchantRecipe : this) {
         nbtTagList.appendTag(merchantRecipe.writeToTags());
      }

      nbtTagCompound.setTag("Recipes", nbtTagList);
      return nbtTagCompound;
   }

   public void writeToBuf(PacketBuffer packetBuffer) {
      packetBuffer.writeByte((byte)(this.size() & 0xFF));

      for (MerchantRecipe merchantRecipe : this) {
         packetBuffer.computePacketBuffer(merchantRecipe.getItemToBuy());
         packetBuffer.computePacketBuffer(merchantRecipe.getItemToSell());
         ItemStack secondItemToBuy = merchantRecipe.getSecondItemToBuy();
         packetBuffer.writeBoolean(secondItemToBuy != null);
         if (secondItemToBuy != null) {
            packetBuffer.computePacketBuffer(secondItemToBuy);
         }

         packetBuffer.writeBoolean(merchantRecipe.isRecipeDisabled());
         packetBuffer.writeInt(merchantRecipe.getToolUses());
         packetBuffer.writeInt(merchantRecipe.getMaxTradeUses());
      }
   }

   private boolean areItemsEqual(ItemStack itemStack, ItemStack itemStack2) {
      return ItemStack.areItemsEqual(itemStack, itemStack2)
         && (!itemStack2.hasTagCompound() || itemStack.hasTagCompound() && NBTUtil.areNBTEquals(itemStack2.getTagCompound(), itemStack.getTagCompound(), false));
   }

   public MerchantRecipeList(NBTTagCompound nbtTagCompound) {
      this.readRecipiesFromTags(nbtTagCompound);
   }

   public void readRecipiesFromTags(NBTTagCompound nbtTagCompound) {
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Recipes", 10);

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         this.add(new MerchantRecipe(nbtTagCompound2));
      }
   }

   public MerchantRecipeList() {
   }

   public MerchantRecipe canRecipeBeUsed(ItemStack itemStack, ItemStack itemStack2, int n) {
      if (n > 0 && n < this.size()) {
         MerchantRecipe merchantRecipe = (MerchantRecipe)this.get(n);
         return this.areItemsEqual(itemStack, merchantRecipe.getItemToBuy())
               && (itemStack2 == null && !merchantRecipe.hasSecondItemToBuy() || merchantRecipe.hasSecondItemToBuy() && this.areItemsEqual(itemStack2, merchantRecipe.getSecondItemToBuy()))
               && itemStack.stackSize >= merchantRecipe.getItemToBuy().stackSize
               && (!merchantRecipe.hasSecondItemToBuy() || itemStack2.stackSize >= merchantRecipe.getSecondItemToBuy().stackSize)
            ? merchantRecipe
            : null;
      } else {
         for (int i = 0; i < this.size(); i++) {
            MerchantRecipe merchantRecipe2 = (MerchantRecipe)this.get(i);
            if (this.areItemsEqual(itemStack, merchantRecipe2.getItemToBuy())
               && itemStack.stackSize >= merchantRecipe2.getItemToBuy().stackSize
               && (
                  !merchantRecipe2.hasSecondItemToBuy() && itemStack2 == null
                     || merchantRecipe2.hasSecondItemToBuy()
                        && this.areItemsEqual(itemStack2, merchantRecipe2.getSecondItemToBuy())
                        && itemStack2.stackSize >= merchantRecipe2.getSecondItemToBuy().stackSize
               )) {
               return merchantRecipe2;
            }
         }

         return null;
      }
   }

   public static MerchantRecipeList readFromBuf(PacketBuffer packetBuffer) throws IOException {
      MerchantRecipeList merchantRecipeList = new MerchantRecipeList();
      int n = packetBuffer.readByte() & 255;

      for (int i = 0; i < n; i++) {
         ItemStack itemStack = packetBuffer.readItemStackFromBuffer();
         ItemStack itemStack2 = packetBuffer.readItemStackFromBuffer();
         ItemStack itemStack3 = null;
         if (packetBuffer.readBoolean()) {
            itemStack3 = packetBuffer.readItemStackFromBuffer();
         }

         boolean flag = packetBuffer.readBoolean();
         int n2 = packetBuffer.readInt();
         int n3 = packetBuffer.readInt();
         MerchantRecipe merchantRecipe = new MerchantRecipe(itemStack, itemStack3, itemStack2, n2, n3);
         if (flag) {
            merchantRecipe.compensateToolUses();
         }

         merchantRecipeList.add(merchantRecipe);
      }

      return merchantRecipeList;
   }
}
