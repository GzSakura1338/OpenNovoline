package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemFishFood extends ItemFood {
   private final boolean cooked;

   @Override
   public void onFoodEaten(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      ItemFishFood.FishType fishType = ItemFishFood.FishType.byItemStack(itemStack);
      if (fishType == ItemFishFood.FishType.PUFFERFISH) {
         entityPlayer.addPotionEffect(new PotionEffect(Potion.poison.getId(), 1200, 3));
         entityPlayer.addPotionEffect(new PotionEffect(Potion.hunger.getId(), 300, 2));
         entityPlayer.addPotionEffect(new PotionEffect(Potion.confusion.getId(), 300, 1));
      }

      super.onFoodEaten(itemStack, world, entityPlayer);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (ItemFishFood.FishType fishType : ItemFishFood.FishType.values()) {
         if (!this.cooked || fishType.canCook()) {
            list.add(new ItemStack(this, 1, fishType.getMetadata()));
         }
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      ItemFishFood.FishType fishType = ItemFishFood.FishType.byItemStack(itemStack);
      return this.getUnlocalizedName() + "." + fishType.getUnlocalizedName() + "." + (this.cooked && fishType.canCook() ? "cooked" : "raw");
   }

   public ItemFishFood(boolean cooked) {
      super(0, 0.0F, false);
      this.cooked = cooked;
   }

   @Override
   public int getHealAmount(ItemStack itemStack) {
      ItemFishFood.FishType fishType = ItemFishFood.FishType.byItemStack(itemStack);
      return this.cooked && fishType.canCook() ? fishType.getCookedHealAmount() : fishType.getUncookedHealAmount();
   }

   @Override
   public float getSaturationModifier(ItemStack itemStack) {
      ItemFishFood.FishType fishType = ItemFishFood.FishType.byItemStack(itemStack);
      return this.cooked && fishType.canCook() ? fishType.getCookedSaturationModifier() : fishType.getUncookedSaturationModifier();
   }

   @Override
   public String getPotionEffect(ItemStack itemStack) {
      return ItemFishFood.FishType.byItemStack(itemStack) == ItemFishFood.FishType.PUFFERFISH ? "+0-1+2+3+13&4-4" : null;
   }

   public static enum FishType {
      COD(0, "cod", 2, 0.1F, 5, 0.6F),
      SALMON(1, "salmon", 2, 0.1F, 6, 0.8F),
      CLOWNFISH(2, "clownfish", 1, 0.1F),
      PUFFERFISH(3, "pufferfish", 1, 0.1F);

      private static final Map<Integer, ItemFishFood.FishType> META_LOOKUP = Maps.<Integer, ItemFishFood.FishType>newHashMap();
      private final String unlocalizedName;
      private final int uncookedHealAmount;
      private boolean cookable = false;
      private final float cookedSaturationModifier;
      private final float uncookedSaturationModifier;
      private final int meta;
      private final int cookedHealAmount;

      public int getCookedHealAmount() {
         return this.cookedHealAmount;
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      public static ItemFishFood.FishType byMetadata(int n) {
         ItemFishFood.FishType fishType = (ItemFishFood.FishType)META_LOOKUP.get(n);
         return fishType == null ? COD : fishType;
      }

      public static ItemFishFood.FishType byItemStack(ItemStack itemStack) {
         return itemStack.getItem() instanceof ItemFishFood ? byMetadata(itemStack.getMetadata()) : COD;
      }

      private FishType(int meta, String unlocalizedName, int uncookedHealAmount, float uncookedSaturationModifier) {
         this.meta = meta;
         this.unlocalizedName = unlocalizedName;
         this.uncookedHealAmount = uncookedHealAmount;
         this.uncookedSaturationModifier = uncookedSaturationModifier;
         this.cookedHealAmount = 0;
         this.cookedSaturationModifier = 0.0F;
         this.cookable = false;
      }

      public float getUncookedSaturationModifier() {
         return this.uncookedSaturationModifier;
      }

      public int getMetadata() {
         return this.meta;
      }

      public boolean canCook() {
         return this.cookable;
      }

      static {
         for (ItemFishFood.FishType fishType : values()) {
            META_LOOKUP.put(fishType.getMetadata(), fishType);
         }
      }

      public float getCookedSaturationModifier() {
         return this.cookedSaturationModifier;
      }

      private FishType(int meta, String unlocalizedName, int uncookedHealAmount, float uncookedSaturationModifier, int cookedHealAmount, float cookedSaturationModifier) {
         this.meta = meta;
         this.unlocalizedName = unlocalizedName;
         this.uncookedHealAmount = uncookedHealAmount;
         this.uncookedSaturationModifier = uncookedSaturationModifier;
         this.cookedHealAmount = cookedHealAmount;
         this.cookedSaturationModifier = cookedSaturationModifier;
         this.cookable = true;
      }

      public int getUncookedHealAmount() {
         return this.uncookedHealAmount;
      }
   }
}
