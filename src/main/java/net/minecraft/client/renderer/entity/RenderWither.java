package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelWither;
import net.minecraft.client.renderer.entity.layers.LayerWitherAura;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWither extends RenderLiving<EntityWither> {
   private static final ResourceLocation invulnerableWitherTextures = new ResourceLocation("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation witherTextures = new ResourceLocation("textures/entity/wither/wither.png");

   public ResourceLocation getEntityTexture(EntityWither entityWither) {
      int invulTime = entityWither.getInvulTime();
      return invulTime <= 0 || invulTime <= 80 && invulTime / 5 % 2 == 1 ? witherTextures : invulnerableWitherTextures;
   }

   public void doRender(EntityWither entityWither, double d, double d2, double d3, float f, float f2) {
      BossStatus.setBossStatus(entityWither, true);
      super.doRender((EntityWither)entityWither, d, d2, d3, f, f2);
   }

   public void preRenderCallback(EntityWither entityWither, float f) {
      float f2 = 2.0F;
      int invulTime = entityWither.getInvulTime();
      if (invulTime > 0) {
         f2 -= (invulTime - f) / 220.0F * 0.5F;
      }

      GL11.glScalef(f2, f2, f2);
   }

   public RenderWither(RenderManager renderManager) {
      super(renderManager, new ModelWither(0.0F), 1.0F);
      this.addLayer(new LayerWitherAura(this));
   }
}
