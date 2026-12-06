package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ItemTool extends Item {
   public float efficiencyOnProperMaterial = 4.0F;
   public Item.ToolMaterial toolMaterial;
   private Set<Block> effectiveBlocks;
   private float damageVsEntity;

   @Override
   public boolean hitEntity(ItemStack itemStack, EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2) {
      itemStack.damageItem(2, entityLivingBase2);
      return true;
   }

   @Override
   public int getItemEnchantability() {
      return this.toolMaterial.getEnchantability();
   }

   public Item.ToolMaterial getToolMaterial() {
      return this.toolMaterial;
   }

   public float getDamageVsEntity() {
      return this.damageVsEntity;
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   public String getToolMaterialName() {
      return this.toolMaterial.toString();
   }

   @Override
   public boolean onBlockDestroyed(ItemStack itemStack, World world, Block block, BlockPos blockPos, EntityLivingBase entityLivingBase) {
      if (block.getBlockHardness(world, blockPos) != 0.0) {
         itemStack.damageItem(1, entityLivingBase);
      }

      return true;
   }

   public float getDamageVsEntity2() {
      return this.damageVsEntity;
   }

   public void setToolMaterial(Item.ToolMaterial toolMaterial) {
      this.toolMaterial = toolMaterial;
   }

   @Override
   public boolean getIsRepairable(ItemStack itemStack, ItemStack itemStack2) {
      return this.toolMaterial.getRepairItem() == itemStack2.getItem() || super.getIsRepairable(itemStack, itemStack2);
   }

   public ItemTool(float f, Item.ToolMaterial toolMaterial, Set<Block> effectiveBlocks) {
      this.toolMaterial = toolMaterial;
      this.effectiveBlocks = effectiveBlocks;
      this.maxStackSize = 1;
      this.setMaxDamage(toolMaterial.getMaxUses());
      this.efficiencyOnProperMaterial = toolMaterial.getEfficiencyOnProperMaterial();
      this.damageVsEntity = f + toolMaterial.getDamageVsEntity();
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public float getStrVsBlock(ItemStack itemStack, Block block) {
      return this.effectiveBlocks.contains(block) ? this.efficiencyOnProperMaterial : 1.0F;
   }

   @Override
   public Multimap<String, AttributeModifier> getItemAttributeModifiers() {
      Multimap itemAttributeModifiers = super.getItemAttributeModifiers();
      itemAttributeModifiers.put(
         SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
         new AttributeModifier(Item.itemModifierUUID, "Tool modifier", this.damageVsEntity, 0)
      );
      return itemAttributeModifiers;
   }
}
