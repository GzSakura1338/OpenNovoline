package net.minecraft.client.renderer.entity.layers;

import java.util.Random;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import org.lwjgl.opengl.GL11;

public class LayerArrow implements LayerRenderer<EntityLivingBase> {
   private final RendererLivingEntity renderer;

   public LayerArrow(RendererLivingEntity renderer) {
      this.renderer = renderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   @Override
   public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      int arrowCountInEntity = entityLivingBase.getArrowCountInEntity();
      if (arrowCountInEntity > 0) {
         EntityArrow entityArrow = new EntityArrow(entityLivingBase.worldObj, entityLivingBase.posX, entityLivingBase.posY, entityLivingBase.posZ);
         Random random = new Random(entityLivingBase.getEntityId());
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();

         for (int i = 0; i < arrowCountInEntity; i++) {
            GL11.glPushMatrix();
            ModelRenderer modelRenderer = this.renderer.getMainModel().getRandomModelBox(random);
            ModelBox modelBox = (ModelBox)modelRenderer.cubeList.get(random.nextInt(modelRenderer.cubeList.size()));
            modelRenderer.postRender(0.0625F);
            float f8 = random.nextFloat();
            float f9 = random.nextFloat();
            float f10 = random.nextFloat();
            float f11 = (modelBox.posX1 + (modelBox.posX2 - modelBox.posX1) * f8) / 16.0F;
            float f12 = (modelBox.posY1 + (modelBox.posY2 - modelBox.posY1) * f9) / 16.0F;
            float f13 = (modelBox.posZ1 + (modelBox.posZ2 - modelBox.posZ1) * f10) / 16.0F;
            GL11.glTranslatef(f11, f12, f13);
            f8 = f8 * 2.0F - 1.0F;
            f9 = f9 * 2.0F - 1.0F;
            f10 = f10 * 2.0F - 1.0F;
            f8 *= -1.0F;
            f9 *= -1.0F;
            f10 *= -1.0F;
            float f14 = (float)Math.sqrt(f8 * f8 + f10 * f10);
            entityArrow.prevRotationYaw = entityArrow.rotationYaw = (float)(Math.atan2(f8, f10) * 180.0 / Math.PI);
            entityArrow.prevRotationPitch = entityArrow.rotationPitch = (float)(Math.atan2(f9, f14) * 180.0 / Math.PI);
            double d = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            this.renderer.getRenderManager().handleEntity(entityArrow, d, d2, d3, 0.0F, f3);
            GL11.glPopMatrix();
         }

         RenderHelper.enableStandardItemLighting();
      }
   }
}
