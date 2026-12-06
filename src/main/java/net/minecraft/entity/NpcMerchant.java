package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public class NpcMerchant implements IMerchant {
   private IChatComponent displayName;
   private MerchantRecipeList recipeList;
   private InventoryMerchant theMerchantInventory;
   private EntityPlayer customer;

   @Override
   public void verifySellingItem(ItemStack itemStack) {
   }

   @Override
   public void setRecipes(MerchantRecipeList merchantRecipeList) {
      this.recipeList = merchantRecipeList;
   }

   @Override
   public MerchantRecipeList getRecipes(EntityPlayer entityPlayer) {
      return this.recipeList;
   }

   @Override
   public EntityPlayer getCustomer() {
      return this.customer;
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.displayName != null ? this.displayName : new ChatComponentTranslation("entity.Villager.name"));
   }

   @Override
   public void setCustomer(EntityPlayer entityPlayer) {
   }

   @Override
   public void useRecipe(MerchantRecipe merchantRecipe) {
      merchantRecipe.incrementToolUses();
   }

   public NpcMerchant(EntityPlayer entityPlayer, IChatComponent displayName) {
      this.customer = entityPlayer;
      this.displayName = displayName;
      this.theMerchantInventory = new InventoryMerchant(entityPlayer, this);
   }
}
