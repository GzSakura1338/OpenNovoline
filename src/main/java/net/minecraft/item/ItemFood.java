package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemFood extends Item {
   private final int healAmount;
   public final int itemUseDuration = 32;
   private final boolean isWolfsFavoriteMeat;
   private final float saturationModifier;
   private float potionEffectProbability;
   private int potionId;
   private int potionAmplifier;
   private int potionDuration;
   private boolean alwaysEdible;

   @Override
   public EnumAction getItemUseAction(ItemStack itemStack) {
      return EnumAction.EAT;
   }

   public int getHealAmount(ItemStack itemStack) {
      return this.healAmount;
   }

   public ItemFood setAlwaysEdible() {
      this.alwaysEdible = true;
      return this;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack itemStack) {
      return 32;
   }

   public void onFoodEaten(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (!world.isRemote && this.potionId > 0 && world.rand.nextFloat() < this.potionEffectProbability) {
         entityPlayer.addPotionEffect(new PotionEffect(this.potionId, this.potionDuration * 20, this.potionAmplifier));
      }
   }

   public float getSaturationModifier(ItemStack itemStack) {
      return this.saturationModifier;
   }

   public ItemFood setPotionEffect(int n, int n2, int n3, float f) {
      this.potionId = n;
      this.potionDuration = n2;
      this.potionAmplifier = n3;
      this.potionEffectProbability = f;
      return this;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (entityPlayer.canEat(this.alwaysEdible)) {
         entityPlayer.setItemInUse(itemStack, this.getMaxItemUseDuration(itemStack));
      }

      return itemStack;
   }

   public ItemFood(int healAmount, float saturationModifier, boolean isWolfsFavoriteMeat) {
      this.healAmount = healAmount;
      this.isWolfsFavoriteMeat = isWolfsFavoriteMeat;
      this.saturationModifier = saturationModifier;
      this.setCreativeTab(CreativeTabs.tabFood);
   }

   @Override
   public ItemStack onItemUseFinish(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      itemStack.stackSize--;
      entityPlayer.getFoodStats().addStats(this, itemStack);
      world.playSoundAtEntity(entityPlayer, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
      this.onFoodEaten(itemStack, world, entityPlayer);
      entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      return itemStack;
   }

   public ItemFood(int healAmount, boolean isWolfsFavoriteMeat) {
      this(healAmount, 0.6F, isWolfsFavoriteMeat);
   }

   public boolean isWolfsFavoriteMeat() {
      return this.isWolfsFavoriteMeat;
   }
}
