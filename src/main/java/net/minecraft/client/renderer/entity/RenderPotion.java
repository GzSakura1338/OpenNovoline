package net.minecraft.client.renderer.entity;

import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class RenderPotion extends RenderSnowball<EntityPotion> {
   public RenderPotion(RenderManager renderManager, RenderItem itemRenderer) {
      super(renderManager, Items.potionitem, itemRenderer);
   }

   public ItemStack getStackToRender(EntityPotion entityPotion) {
      return new ItemStack(this.item, 1, entityPotion.getPotionDamage());
   }
}
