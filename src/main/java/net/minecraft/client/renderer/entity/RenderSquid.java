package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSquid extends RenderLiving<EntitySquid> {
   private static final ResourceLocation squidTextures = new ResourceLocation("textures/entity/squid.png");

   public RenderSquid(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
   }

   public void rotateCorpse(EntitySquid entitySquid, float f, float f2, float f3) {
      float f4 = entitySquid.prevSquidPitch + (entitySquid.squidPitch - entitySquid.prevSquidPitch) * f3;
      float f5 = entitySquid.prevSquidYaw + (entitySquid.squidYaw - entitySquid.prevSquidYaw) * f3;
      GL11.glTranslatef(0.0F, 0.5F, 0.0F);
      GL11.glRotatef(180.0F - f2, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f4, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(f5, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, -1.2F, 0.0F);
   }

   public ResourceLocation getEntityTexture(EntitySquid entitySquid) {
      return squidTextures;
   }

   public float handleRotationFloat(EntitySquid entitySquid, float f) {
      return entitySquid.lastTentacleAngle + (entitySquid.tentacleAngle - entitySquid.lastTentacleAngle) * f;
   }
}
