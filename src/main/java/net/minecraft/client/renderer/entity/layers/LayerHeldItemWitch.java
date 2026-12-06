package net.minecraft.client.renderer.entity.layers;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderWitch;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class LayerHeldItemWitch implements LayerRenderer<EntityWitch> {
   private final RenderWitch witchRenderer;

   public LayerHeldItemWitch(RenderWitch witchRenderer) {
      this.witchRenderer = witchRenderer;
   }

   public void doRenderLayer(EntityWitch entityWitch, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      ItemStack heldItem = entityWitch.getHeldItem();
      if (heldItem != null) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPushMatrix();
         if (this.witchRenderer.getMainModel().isChild) {
            GL11.glTranslatef(0.0F, 0.625F, 0.0F);
            GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
            float f8 = 0.5F;
            GL11.glScalef(f8, f8, f8);
         }

         ((ModelWitch)this.witchRenderer.getMainModel()).villagerNose.postRender(0.0625F);
         GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
         Item item = heldItem.getItem();
         Minecraft minecraft = Minecraft.getMinecraft();
         if (item instanceof ItemBlock && minecraft.getBlockRendererDispatcher().isRenderTypeChest(Block.getBlockFromItem(item), heldItem.getMetadata())) {
            GL11.glTranslatef(0.0F, 0.0625F, -0.25F);
            GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-5.0F, 0.0F, 1.0F, 0.0F);
            float f9 = 0.375F;
            GL11.glScalef(f9, -f9, f9);
         } else if (item == Items.bow) {
            GL11.glTranslatef(0.0F, 0.125F, -0.125F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            float f10 = 0.625F;
            GL11.glScalef(f10, -f10, f10);
            GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
         } else if (item.isFull3D()) {
            if (item.shouldRotateAroundWhenRendering()) {
               GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, -0.0625F, 0.0F);
            }

            this.witchRenderer.transformHeldFull3DItemLayer();
            GL11.glTranslatef(0.0625F, -0.125F, 0.0F);
            float f11 = 0.625F;
            GL11.glScalef(f11, -f11, f11);
            GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
         } else {
            GL11.glTranslatef(0.1875F, 0.1875F, 0.0F);
            float f12 = 0.875F;
            GL11.glScalef(f12, f12, f12);
            GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-60.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-30.0F, 0.0F, 0.0F, 1.0F);
         }

         GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
         minecraft.getItemRenderer().renderItem(entityWitch, heldItem, ItemCameraTransforms.TransformType.THIRD_PERSON);
         GL11.glPopMatrix();
      }
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }
}
