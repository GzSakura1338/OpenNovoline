package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;

public class ItemSaddle extends Item {
   @Override
   public boolean hitEntity(ItemStack itemStack, EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2) {
      this.itemInteractionForEntity(itemStack, (EntityPlayer)null, entityLivingBase);
      return true;
   }

   @Override
   public boolean itemInteractionForEntity(ItemStack itemStack, EntityPlayer entityPlayer, EntityLivingBase entityLivingBase) {
      if (entityLivingBase instanceof EntityPig) {
         EntityPig entityPig = (EntityPig)entityLivingBase;
         if (!entityPig.getSaddled() && !entityPig.isChild()) {
            entityPig.setSaddled(true);
            entityPig.worldObj.playSoundAtEntity(entityPig, "mob.horse.leather", 0.5F, 1.0F);
            itemStack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   public ItemSaddle() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }
}
