package net.minecraft.client.renderer.entity;

import wtf.novoline.utils.Vec3d;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMinecart<T extends EntityMinecart> extends Render<T> {
   private static final ResourceLocation minecartTextures = new ResourceLocation("textures/entity/minecart.png");
   public ModelBase modelMinecart = new ModelMinecart();

   public RenderMinecart(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize = 0.5F;
   }

   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      this.bindEntityTexture((T)t);
      long l = t.getEntityId() * 493286711L;
      l = l * l * 4392167121L + l * 98761L;
      float f3 = (((float)(l >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      float f4 = (((float)(l >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      float f5 = (((float)(l >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      GL11.glTranslatef(f3, f4, f5);
      double d4 = t.lastTickPosX + (t.posX - t.lastTickPosX) * f2;
      double d5 = t.lastTickPosY + (t.posY - t.lastTickPosY) * f2;
      double d6 = t.lastTickPosZ + (t.posZ - t.lastTickPosZ) * f2;
      Vec3d vec3d = t.getPos(d4, d5, d6);
      float f6 = t.prevRotationPitch + (t.rotationPitch - t.prevRotationPitch) * f2;
      if (vec3d != null) {
         Vec3d vec3d2 = t.getPosOffset(d4, d5, d6, 0.3F);
         Vec3d vec3d3 = t.getPosOffset(d4, d5, d6, -0.3F);
         if (vec3d2 == null) {
            vec3d2 = vec3d;
         }

         if (vec3d3 == null) {
            vec3d3 = vec3d;
         }

         d += vec3d.doubleValue - d4;
         d2 += (vec3d2.doubleValue3 + vec3d3.doubleValue3) / 2.0 - d5;
         d3 += vec3d.doubleValue2 - d6;
         Vec3d vec3d4 = vec3d3.computeVec3d2(-vec3d2.doubleValue, -vec3d2.doubleValue3, -vec3d2.doubleValue2);
         if (vec3d4.getAmount4() != 0.0) {
            vec3d4 = vec3d4.getVec3d();
            f = (float)(Math.atan2(vec3d4.doubleValue2, vec3d4.doubleValue) * 180.0 / Math.PI);
            f6 = (float)(Math.atan(vec3d4.doubleValue3) * 73.0);
         }
      }

      GL11.glTranslatef((float)d, (float)d2 + 0.375F, (float)d3);
      GL11.glRotatef(180.0F - f, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-f6, 0.0F, 0.0F, 1.0F);
      float f7 = t.getRollingAmplitude() - f2;
      float f8 = t.getDamage() - f2;
      if (f8 < 0.0F) {
         f8 = 0.0F;
      }

      if (f7 > 0.0F) {
         GL11.glRotatef(MathHelper.sin(f7) * f7 * f8 / 10.0F * t.getRollingDirection(), 1.0F, 0.0F, 0.0F);
      }

      int displayTileOffset = t.getDisplayTileOffset();
      IBlockState displayTile = t.getDisplayTile();
      if (displayTile.getBlock().getRenderType() != -1) {
         GL11.glPushMatrix();
         this.bindTexture(TextureMap.locationBlocksTexture);
         GL11.glScalef(0.75F, 0.75F, 0.75F);
         GL11.glTranslatef(-0.5F, (displayTileOffset - 8) / 16.0F, 0.5F);
         this.renderMinecartBlock((T)t, f2, displayTile);
         GL11.glPopMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindEntityTexture((T)t);
      }

      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      this.modelMinecart.render(t, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
      GL11.glPopMatrix();
      super.doRender((T)t, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(T t) {
      return minecartTextures;
   }

   public void renderMinecartBlock(T t, float f, IBlockState iBlockState) {
      GL11.glPushMatrix();
      Minecraft.getMinecraft().getBlockRendererDispatcher().renderBlockBrightness(iBlockState, t.getBrightness(f));
      GL11.glPopMatrix();
   }
}
