package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

public class EnchantmentThorns extends Enchantment {
   @Override
   public int getMaxEnchantability(int n) {
      return super.getMinEnchantability(n) + 50;
   }

   public static boolean shouldHit(int n, Random random) {
      return n > 0 && random.nextFloat() < 0.15F * n;
   }

   public EnchantmentThorns(int n, ResourceLocation resourceLocation, int weight) {
      super(n, resourceLocation, weight, EnumEnchantmentType.ARMOR_TORSO);
      this.setName("thorns");
   }

   @Override
   public int getMinEnchantability(int n) {
      return 10 + 20 * (n - 1);
   }

   @Override
   public boolean canApply(ItemStack itemStack) {
      return itemStack.getItem() instanceof ItemArmor || super.canApply(itemStack);
   }

   public static int getDamage(int n, Random random) {
      return n > 10 ? n - 10 : 1 + random.nextInt(4);
   }

   @Override
   public void onUserHurt(EntityLivingBase entityLivingBase, Entity entity, int n) {
      Random rng = entityLivingBase.getRNG();
      ItemStack itemStack = EnchantmentHelper.getEnchantedItem(Enchantment.thorns, entityLivingBase);
      if (shouldHit(n, rng)) {
         if (entity != null) {
            entity.attackEntityFrom(DamageSource.causeThornsDamage(entityLivingBase), getDamage(n, rng));
            entity.playSound("damage.thorns", 0.5F, 1.0F);
         }

         if (itemStack != null) {
            itemStack.damageItem(3, entityLivingBase);
         }
      } else if (itemStack != null) {
         itemStack.damageItem(1, entityLivingBase);
      }
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
