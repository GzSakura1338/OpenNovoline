package net.minecraft.item;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemArmor extends Item {
   private static final int[] maxDamageArray = new int[]{11, 16, 15, 13};
   public static final String[] EMPTY_SLOT_NAMES = new String[]{
      "minecraft:items/empty_armor_slot_helmet",
      "minecraft:items/empty_armor_slot_chestplate",
      "minecraft:items/empty_armor_slot_leggings",
      "minecraft:items/empty_armor_slot_boots"
   };
   private static final IBehaviorDispenseItem dispenserBehavior = new BehaviorDefaultDispenseItem() {
      @Override
      public ItemStack dispenseStack(IBlockSource iBlockSource, ItemStack itemStack) {
         BlockPos blockPos = iBlockSource.getBlockPos().offset(EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7));
         int n = blockPos.getX();
         int n2 = blockPos.getY();
         int n3 = blockPos.getZ();
         AxisAlignedBB axisAlignedBB = new AxisAlignedBB(n, n2, n3, n + 1, n2 + 1, n3 + 1);
         List list = iBlockSource.getWorld()
            .getEntitiesWithinAABB(EntityLivingBase.class, axisAlignedBB, Predicates.and(EntitySelectors.NOT_SPECTATING, new EntitySelectors.ArmoredMob(itemStack)));
         if (!list.isEmpty()) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)list.get(0);
            int n4 = entityLivingBase instanceof EntityPlayer ? 1 : 0;
            int n5 = EntityLiving.getArmorPosition(itemStack);
            ItemStack itemStack2 = itemStack.copy();
            itemStack2.stackSize = 1;
            entityLivingBase.setCurrentItemOrArmor(n5 - n4, itemStack2);
            if (entityLivingBase instanceof EntityLiving) {
               ((EntityLiving)entityLivingBase).setEquipmentDropChance(n5, 2.0F);
            }

            itemStack.stackSize--;
            return itemStack;
         } else {
            return super.dispenseStack(iBlockSource, itemStack);
         }
      }
   };
   private final ItemArmor.ArmorMaterial material;
   public final int renderIndex;
   public final int armorType;
   public final int damageReduceAmount;

   @Override
   public boolean getIsRepairable(ItemStack itemStack, ItemStack itemStack2) {
      return this.material.getRepairItem() == itemStack2.getItem() || super.getIsRepairable(itemStack, itemStack2);
   }

   public ItemArmor.ArmorMaterial getArmorMaterial() {
      return this.material;
   }

   @Override
   public int getColorFromItemStack(ItemStack itemStack, int n) {
      if (n > 0) {
         return 16777215;
      } else {
         int n2 = this.getColor(itemStack);
         if (n2 < 0) {
            n2 = 16777215;
         }

         return n2;
      }
   }

   public static int[] getMaxDamageArray() {
      return maxDamageArray;
   }

   public void removeColor(ItemStack itemStack) {
      if (this.material == ItemArmor.ArmorMaterial.LEATHER) {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         if (tagCompound != null) {
            NBTTagCompound nbtTagCompound = tagCompound.getCompoundTag("display");
            if (nbtTagCompound.hasKey("color")) {
               nbtTagCompound.removeTag("color");
            }
         }
      }
   }

   @Override
   public int getItemEnchantability() {
      return this.material.getEnchantability();
   }

   public void setColor(ItemStack itemStack, int n) {
      if (this.material != ItemArmor.ArmorMaterial.LEATHER) {
         throw new UnsupportedOperationException("Can't dye non-leather!");
      } else {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         if (tagCompound == null) {
            tagCompound = new NBTTagCompound();
            itemStack.setTagCompound(tagCompound);
         }

         NBTTagCompound nbtTagCompound = tagCompound.getCompoundTag("display");
         if (!tagCompound.hasKey("display", 10)) {
            tagCompound.setTag("display", nbtTagCompound);
         }

         nbtTagCompound.setInteger("color", n);
      }
   }

   public int getColor(ItemStack itemStack) {
      if (this.material != ItemArmor.ArmorMaterial.LEATHER) {
         return -1;
      } else {
         NBTTagCompound tagCompound = itemStack.getTagCompound();
         if (tagCompound != null) {
            NBTTagCompound nbtTagCompound = tagCompound.getCompoundTag("display");
            if (nbtTagCompound != null && nbtTagCompound.hasKey("color", 3)) {
               return nbtTagCompound.getInteger("color");
            }
         }

         return 10511680;
      }
   }

   public ItemArmor(ItemArmor.ArmorMaterial armorMaterial, int renderIndex, int n) {
      this.material = armorMaterial;
      this.armorType = n;
      this.renderIndex = renderIndex;
      this.damageReduceAmount = armorMaterial.getDamageReductionAmount(n);
      this.setMaxDamage(armorMaterial.getDurability(n));
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabCombat);
      BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserBehavior);
   }

   public boolean hasColor(ItemStack itemStack) {
      return this.material == ItemArmor.ArmorMaterial.LEATHER
         && itemStack.hasTagCompound()
         && itemStack.getTagCompound().hasKey("display", 10)
         && itemStack.getTagCompound().getCompoundTag("display").hasKey("color", 3);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      int n = EntityLiving.getArmorPosition(itemStack) - 1;
      ItemStack itemStack2 = entityPlayer.getCurrentArmor(n);
      if (itemStack2 == null) {
         entityPlayer.setCurrentItemOrArmor(n, itemStack.copy());
         itemStack.stackSize = 0;
      }

      return itemStack;
   }

   public static enum ArmorMaterial {
      LEATHER("leather", 5, new int[]{1, 3, 2, 1}, 15),
      CHAIN("chainmail", 15, new int[]{2, 5, 4, 1}, 12),
      IRON("iron", 15, new int[]{2, 6, 5, 2}, 9),
      GOLD("gold", 7, new int[]{2, 5, 3, 1}, 25),
      DIAMOND("diamond", 33, new int[]{3, 8, 6, 3}, 10);

      private final String name2;
      private final int maxDamageFactor;
      private final int[] damageReductionAmountArray;
      private final int enchantability;

      public int getEnchantability() {
         return this.enchantability;
      }

      public String getName() {
         return this.name2;
      }

      private ArmorMaterial(String name2, int maxDamageFactor, int[] damageReductionAmountArray, int enchantability) {
         this.name2 = name2;
         this.maxDamageFactor = maxDamageFactor;
         this.damageReductionAmountArray = damageReductionAmountArray;
         this.enchantability = enchantability;
      }

      public Item getRepairItem() {
         return this == LEATHER
            ? Items.leather
            : (
               this == CHAIN
                  ? Items.iron_ingot
                  : (this == GOLD ? Items.gold_ingot : (this == IRON ? Items.iron_ingot : (this == DIAMOND ? Items.diamond : null)))
            );
      }

      public int getDurability(int n) {
         return ItemArmor.getMaxDamageArray()[n] * this.maxDamageFactor;
      }

      public int getDamageReductionAmount(int n) {
         return this.damageReductionAmountArray[n];
      }
   }
}
