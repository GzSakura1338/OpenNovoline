package net.minecraft.client.renderer.entity.layers;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class LayerHeldItem implements LayerRenderer<EntityLivingBase> {
   private final RendererLivingEntity<?> livingEntityRenderer;

   @Override
   public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      ItemStack heldItem = entityLivingBase.getHeldItem();
      if (heldItem != null) {
         GL11.glPushMatrix();
         if (this.livingEntityRenderer.getMainModel().isChild) {
            float f8 = 0.5F;
            GL11.glTranslatef(0.0F, 0.625F, 0.0F);
            GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
            GL11.glScalef(f8, f8, f8);
         }

         ((ModelBiped)this.livingEntityRenderer.getMainModel()).postRenderArm(0.0625F);
         GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
         if (entityLivingBase instanceof EntityPlayer && ((EntityPlayer)entityLivingBase).fishEntity != null) {
            heldItem = new ItemStack(Items.fishing_rod, 0);
         }

         Item item = heldItem.getItem();
         Minecraft minecraft = Minecraft.getMinecraft();
         if (item instanceof ItemBlock && Block.getBlockFromItem(item).getRenderType() == 2) {
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            float f9 = 0.375F;
            GL11.glScalef(-f9, -f9, f9);
         }

         if (entityLivingBase.isSneaking()) {
            GL11.glTranslatef(0.0F, 0.203125F, 0.0F);
         }

         minecraft.getItemRenderer().renderItem(entityLivingBase, heldItem, ItemCameraTransforms.TransformType.THIRD_PERSON);
         GL11.glPopMatrix();
      }
   }

   public LayerHeldItem(RendererLivingEntity<?> livingEntityRenderer) {
      this.livingEntityRenderer = livingEntityRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }
}
