package net.minecraft.village;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class MerchantRecipe {
   private ItemStack secondItemToBuy;
   private ItemStack itemToBuy;
   private ItemStack itemToSell;
   private int maxTradeUses;
   private int toolUses;
   private boolean rewardsExp;

   public int getMaxTradeUses() {
      return this.maxTradeUses;
   }

   public void compensateToolUses() {
      this.toolUses = this.maxTradeUses;
   }

   public void increaseMaxTradeUses(int n) {
      this.maxTradeUses += n;
   }

   public boolean hasSecondItemToBuy() {
      return this.secondItemToBuy != null;
   }

   public void readFromTags(NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("buy");
      this.itemToBuy = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
      NBTTagCompound nbtTagCompound3 = nbtTagCompound.getCompoundTag("sell");
      this.itemToSell = ItemStack.loadItemStackFromNBT(nbtTagCompound3);
      if (nbtTagCompound.hasKey("buyB", 10)) {
         this.secondItemToBuy = ItemStack.loadItemStackFromNBT(nbtTagCompound.getCompoundTag("buyB"));
      }

      if (nbtTagCompound.hasKey("uses", 99)) {
         this.toolUses = nbtTagCompound.getInteger("uses");
      }

      if (nbtTagCompound.hasKey("maxUses", 99)) {
         this.maxTradeUses = nbtTagCompound.getInteger("maxUses");
      } else {
         this.maxTradeUses = 7;
      }

      if (nbtTagCompound.hasKey("rewardExp", 1)) {
         this.rewardsExp = nbtTagCompound.getBoolean("rewardExp");
      } else {
         this.rewardsExp = true;
      }
   }

   public MerchantRecipe(ItemStack itemToBuy, ItemStack secondItemToBuy, ItemStack itemToSell, int toolUses, int maxTradeUses) {
      this.itemToBuy = itemToBuy;
      this.secondItemToBuy = secondItemToBuy;
      this.itemToSell = itemToSell;
      this.toolUses = toolUses;
      this.maxTradeUses = maxTradeUses;
      this.rewardsExp = true;
   }

   public MerchantRecipe(ItemStack itemToBuy, ItemStack itemToSell) {
      this(itemToBuy, (ItemStack)null, itemToSell);
   }

   public int getToolUses() {
      return this.toolUses;
   }

   public MerchantRecipe(ItemStack itemToBuy, ItemStack secondItemToBuy, ItemStack itemToSell) {
      this(itemToBuy, secondItemToBuy, itemToSell, 0, 7);
   }

   public ItemStack getSecondItemToBuy() {
      return this.secondItemToBuy;
   }

   public ItemStack getItemToBuy() {
      return this.itemToBuy;
   }

   public void incrementToolUses() {
      this.toolUses++;
   }

   public NBTTagCompound writeToTags() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setTag("buy", this.itemToBuy.writeToNBT(new NBTTagCompound()));
      nbtTagCompound.setTag("sell", this.itemToSell.writeToNBT(new NBTTagCompound()));
      if (this.secondItemToBuy != null) {
         nbtTagCompound.setTag("buyB", this.secondItemToBuy.writeToNBT(new NBTTagCompound()));
      }

      nbtTagCompound.setInteger("uses", this.toolUses);
      nbtTagCompound.setInteger("maxUses", this.maxTradeUses);
      nbtTagCompound.setBoolean("rewardExp", this.rewardsExp);
      return nbtTagCompound;
   }

   public boolean isRecipeDisabled() {
      return this.toolUses >= this.maxTradeUses;
   }

   public ItemStack getItemToSell() {
      return this.itemToSell;
   }

   public MerchantRecipe(ItemStack itemToBuy, Item item) {
      this(itemToBuy, new ItemStack(item));
   }

   public boolean getRewardsExp() {
      return this.rewardsExp;
   }

   public MerchantRecipe(NBTTagCompound nbtTagCompound) {
      this.readFromTags(nbtTagCompound);
   }
}
