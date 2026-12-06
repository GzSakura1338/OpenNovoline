package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFirework$OverlayFX extends EntityFX {
   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      float f7 = 7.1F * MathHelper.sin((this.particleAge + f - 1.0F) * 0.25F * (float) Math.PI);
      this.particleAlpha = 0.6F - (this.particleAge + f - 1.0F) * 0.25F * 0.5F;
      float f8 = (float)(this.prevPosX + (this.posX - this.prevPosX) * f - EntityFX.interpPosX);
      float f9 = (float)(this.prevPosY + (this.posY - this.prevPosY) * f - EntityFX.interpPosY);
      float f10 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * f - EntityFX.interpPosZ);
      int n = this.getBrightnessForRender(f);
      int n2 = n >> 16 & 65535;
      int n3 = n & 65535;
      worldRenderer.pos(f8 - f2 * f7 - f5 * f7, f9 - f3 * f7, f10 - f4 * f7 - f6 * f7)
         .tex(0.5, 0.375)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f8 - f2 * f7 + f5 * f7, f9 + f3 * f7, f10 - f4 * f7 + f6 * f7)
         .tex(0.5, 0.125)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f8 + f2 * f7 + f5 * f7, f9 + f3 * f7, f10 + f4 * f7 + f6 * f7)
         .tex(0.25, 0.125)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f8 + f2 * f7 - f5 * f7, f9 - f3 * f7, f10 + f4 * f7 - f6 * f7)
         .tex(0.25, 0.375)
         .color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha)
         .lightmap(n2, n3)
         .endVertex();
   }

   public EntityFirework$OverlayFX(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
      this.particleMaxAge = 4;
   }
}
