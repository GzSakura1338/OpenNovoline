package net.minecraft.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEntity extends Render<Entity> {
   @Override
   public ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   @Override
   public void doRender(Entity entity, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      Render.renderOffsetAABB(entity.getEntityBoundingBox(), d - entity.lastTickPosX, d2 - entity.lastTickPosY, d3 - entity.lastTickPosZ);
      GL11.glPopMatrix();
      super.doRender(entity, d, d2, d3, f, f2);
   }

   public RenderEntity(RenderManager renderManager) {
      super(renderManager);
   }
}
