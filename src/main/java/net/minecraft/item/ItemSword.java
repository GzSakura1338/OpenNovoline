package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ItemSword extends Item {
   private final Item.ToolMaterial material;
   private float attackDamage;

   public ItemSword(Item.ToolMaterial toolMaterial) {
      this.material = toolMaterial;
      this.maxStackSize = 1;
      this.setMaxDamage(toolMaterial.getMaxUses());
      this.setCreativeTab(CreativeTabs.tabCombat);
      this.attackDamage = 4.0F + toolMaterial.getDamageVsEntity();
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      entityPlayer.setItemInUse(itemStack, this.getMaxItemUseDuration(itemStack));
      return itemStack;
   }

   public float getDamageVsEntity() {
      return this.material.getDamageVsEntity();
   }

   @Override
   public boolean canHarvestBlock(Block block) {
      return block == Blocks.web;
   }

   @Override
   public Multimap<String, AttributeModifier> getItemAttributeModifiers() {
      Multimap itemAttributeModifiers = super.getItemAttributeModifiers();
      itemAttributeModifiers.put(
         SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
         new AttributeModifier(Item.itemModifierUUID, "Weapon modifier", this.attackDamage, 0)
      );
      return itemAttributeModifiers;
   }

   public String getToolMaterialName() {
      return this.material.toString();
   }

   @Override
   public EnumAction getItemUseAction(ItemStack itemStack) {
      return EnumAction.BLOCK;
   }

   @Override
   public int getItemEnchantability() {
      return this.material.getEnchantability();
   }

   @Override
   public float getStrVsBlock(ItemStack itemStack, Block block) {
      if (block == Blocks.web) {
         return 15.0F;
      } else {
         Material material = block.getMaterial();
         return material != Material.plants && material != Material.vine && material != Material.coral && material != Material.leaves && material != Material.gourd ? 1.0F : 1.5F;
      }
   }

   @Override
   public boolean getIsRepairable(ItemStack itemStack, ItemStack itemStack2) {
      return this.material.getRepairItem() == itemStack2.getItem() || super.getIsRepairable(itemStack, itemStack2);
   }

   @Override
   public int getMaxItemUseDuration(ItemStack itemStack) {
      return 72000;
   }

   @Override
   public boolean hitEntity(ItemStack itemStack, EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2) {
      itemStack.damageItem(1, entityLivingBase2);
      return true;
   }

   public float getAttackDamage() {
      return this.attackDamage;
   }

   @Override
   public boolean onBlockDestroyed(ItemStack itemStack, World world, Block block, BlockPos blockPos, EntityLivingBase entityLivingBase) {
      if (block.getBlockHardness(world, blockPos) != 0.0) {
         itemStack.damageItem(2, entityLivingBase);
      }

      return true;
   }
}
