package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonDeath;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonEyes;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDragon extends RenderLiving<EntityDragon> {
   private static final ResourceLocation enderDragonCrystalBeamTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
   private static final ResourceLocation enderDragonExplodingTextures = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
   private static final ResourceLocation enderDragonTextures = new ResourceLocation("textures/entity/enderdragon/dragon.png");
   public ModelDragon modelDragon = (ModelDragon)this.mainModel;

   public RenderDragon(RenderManager renderManager) {
      super(renderManager, new ModelDragon(0.0F), 0.5F);
      this.addLayer(new LayerEnderDragonEyes(this));
      this.addLayer(new LayerEnderDragonDeath());
   }

   public void rotateCorpse(EntityDragon entityDragon, float f, float f2, float f3) {
      float f4 = (float)entityDragon.getMovementOffsets(7, f3)[0];
      float f5 = (float)(entityDragon.getMovementOffsets(5, f3)[1] - entityDragon.getMovementOffsets(10, f3)[1]);
      GL11.glRotatef(-f4, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f5 * 10.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, 1.0F);
      if (entityDragon.deathTime > 0) {
         float f6 = (entityDragon.deathTime + f3 - 1.0F) / 20.0F * 1.6F;
         f6 = (float)Math.sqrt(f6);
         if (f6 > 1.0F) {
            f6 = 1.0F;
         }

         GL11.glRotatef(f6 * this.getDeathMaxRotation(entityDragon), 0.0F, 0.0F, 1.0F);
      }
   }

   public ResourceLocation getEntityTexture(EntityDragon entityDragon) {
      return enderDragonTextures;
   }

   public void doRender(EntityDragon entityDragon, double d, double d2, double d3, float f, float f2) {
      BossStatus.setBossStatus(entityDragon, false);
      super.doRender((EntityDragon)entityDragon, d, d2, d3, f, f2);
      if (entityDragon.healingEnderCrystal != null) {
         this.drawRechargeRay(entityDragon, d, d2, d3, f2);
      }
   }

   public void drawRechargeRay(EntityDragon entityDragon, double d, double d2, double d3, float f) {
      float f2 = entityDragon.healingEnderCrystal.innerRotation + f;
      float f3 = MathHelper.sin(f2 * 0.2F) / 2.0F + 0.5F;
      f3 = (f3 * f3 + f3) * 0.2F;
      float f4 = (float)(entityDragon.healingEnderCrystal.posX - entityDragon.posX - (entityDragon.prevPosX - entityDragon.posX) * (1.0F - f));
      float f5 = (float)(f3 + entityDragon.healingEnderCrystal.posY - 1.0 - entityDragon.posY - (entityDragon.prevPosY - entityDragon.posY) * (1.0F - f));
      float f6 = (float)(entityDragon.healingEnderCrystal.posZ - entityDragon.posZ - (entityDragon.prevPosZ - entityDragon.posZ) * (1.0F - f));
      float f7 = (float)Math.sqrt(f4 * f4 + f6 * f6);
      float f8 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2 + 2.0F, (float)d3);
      GL11.glRotatef((float)(-Math.atan2(f6, f4)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)(-Math.atan2(f7, f5)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableCull();
      this.bindTexture(enderDragonCrystalBeamTextures);
      GlStateManager.shadeModel(7425);
      float f9 = 0.0F - (entityDragon.ticksExisted + f) * 0.01F;
      float f10 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6) / 32.0F - (entityDragon.ticksExisted + f) * 0.01F;
      worldRenderer.begin(5, DefaultVertexFormats.POSITION_TEX_COLOR);

      for (int i = 0; i <= 8; i++) {
         float f11 = MathHelper.sin(i % 8 * (float) Math.PI * 2.0F / 8.0F) * 0.75F;
         float f12 = MathHelper.cos(i % 8 * (float) Math.PI * 2.0F / 8.0F) * 0.75F;
         float f13 = i % 8 * 1.0F / 8.0F;
         worldRenderer.pos(f11 * 0.2F, f12 * 0.2F, 0.0).tex(f13, f10).color(0, 0, 0, 255).endVertex();
         worldRenderer.pos(f11, f12, f8).tex(f13, f9).color(255, 255, 255, 255).endVertex();
      }

      tessellator.draw();
      GlStateManager.enableCull();
      GlStateManager.shadeModel(7424);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
   }

   public void renderModel(EntityDragon entityDragon, float f, float f2, float f3, float f4, float f5, float f6) {
      if (entityDragon.deathTicks > 0) {
         float f7 = entityDragon.deathTicks / 200.0F;
         GlStateManager.depthFunc(515);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, f7);
         this.bindTexture(enderDragonExplodingTextures);
         this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
         GlStateManager.alphaFunc(516, 0.1F);
         GlStateManager.depthFunc(514);
      }

      this.bindEntityTexture(entityDragon);
      this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
      if (entityDragon.hurtTime > 0) {
         GlStateManager.depthFunc(514);
         GlStateManager.disableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.color(1.0F, 0.0F, 0.0F, 0.5F);
         this.mainModel.render(entityDragon, f, f2, f3, f4, f5, f6);
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         GlStateManager.depthFunc(515);
      }
   }
}
