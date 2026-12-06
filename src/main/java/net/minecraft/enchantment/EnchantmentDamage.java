package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

public class EnchantmentDamage extends Enchantment {
   private static final String[] protectionName = new String[]{"all", "undead", "arthropods"};
   private static final int[] baseEnchantability = new int[]{1, 5, 5};
   private static final int[] levelEnchantability = new int[]{11, 8, 8};
   private static final int[] thresholdEnchantability = new int[]{20, 20, 20};
   public final int damageType;

   @Override
   public int getMaxLevel() {
      return 5;
   }

   @Override
   public boolean canApplyTogether(Enchantment enchantment) {
      return !(enchantment instanceof EnchantmentDamage);
   }

   @Override
   public float calcDamageByCreature(int n, EnumCreatureAttribute enumCreatureAttribute) {
      return this.damageType == 0
         ? n * 1.25F
         : (
            this.damageType == 1 && enumCreatureAttribute == EnumCreatureAttribute.UNDEAD
               ? n * 2.5F
               : (this.damageType == 2 && enumCreatureAttribute == EnumCreatureAttribute.ARTHROPOD ? n * 2.5F : 0.0F)
         );
   }

   public EnchantmentDamage(int n, ResourceLocation resourceLocation, int weight, int damageType) {
      super(n, resourceLocation, weight, EnumEnchantmentType.WEAPON);
      this.damageType = damageType;
   }

   @Override
   public boolean canApply(ItemStack itemStack) {
      return itemStack.getItem() instanceof ItemAxe || super.canApply(itemStack);
   }

   @Override
   public int getMaxEnchantability(int n) {
      return this.getMinEnchantability(n) + thresholdEnchantability[this.damageType];
   }

   @Override
   public int getMinEnchantability(int n) {
      return baseEnchantability[this.damageType] + (n - 1) * levelEnchantability[this.damageType];
   }

   @Override
   public void onEntityDamaged(EntityLivingBase entityLivingBase, Entity entity, int n) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase entityLivingBase2 = (EntityLivingBase)entity;
         if (this.damageType == 2 && entityLivingBase2.getCreatureAttribute() == EnumCreatureAttribute.ARTHROPOD) {
            int n2 = 20 + entityLivingBase.getRNG().nextInt(10 * n);
            entityLivingBase2.addPotionEffect(new PotionEffect(Potion.moveSlowdown.getId(), n2, 3));
         }
      }
   }

   @Override
   public String getName() {
      return "enchantment.damage." + protectionName[this.damageType];
   }
}
