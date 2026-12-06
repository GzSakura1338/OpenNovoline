package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class Barrier extends EntityFX {
   public Barrier(World world, double d, double d2, double d3, Item item) {
      super(world, d, d2, d3, 0.0, 0.0, 0.0);
      this.setParticleIcon(Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getParticleIcon(item));
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.motionX = this.motionY = this.motionZ = 0.0;
      this.particleGravity = 0.0F;
      this.particleMaxAge = 80;
   }

   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      float minU = this.particleIcon.getMinU();
      float maxU = this.particleIcon.getMaxU();
      float minV = this.particleIcon.getMinV();
      float maxV = this.particleIcon.getMaxV();
      float f11 = (float)(this.prevPosX + (this.posX - this.prevPosX) * f - EntityFX.interpPosX);
      float f12 = (float)(this.prevPosY + (this.posY - this.prevPosY) * f - EntityFX.interpPosY);
      float f13 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * f - EntityFX.interpPosZ);
      int n = this.getBrightnessForRender(f);
      int n2 = n >> 16 & 65535;
      int n3 = n & 65535;
      worldRenderer.pos(f11 - f2 * 0.5F - f5 * 0.5F, f12 - f3 * 0.5F, f13 - f4 * 0.5F - f6 * 0.5F)
         .tex(maxU, maxV)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f11 - f2 * 0.5F + f5 * 0.5F, f12 + f3 * 0.5F, f13 - f4 * 0.5F + f6 * 0.5F)
         .tex(maxU, minV)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f11 + f2 * 0.5F + f5 * 0.5F, f12 + f3 * 0.5F, f13 + f4 * 0.5F + f6 * 0.5F)
         .tex(minU, minV)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f11 + f2 * 0.5F - f5 * 0.5F, f12 - f3 * 0.5F, f13 + f4 * 0.5F - f6 * 0.5F)
         .tex(minU, maxV)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
   }

   @Override
   public int getFXLayer() {
      return 1;
   }

   public static class Factory implements IParticleFactory {
      @Override
      public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
         return new Barrier(world, d, d2, d3, Item.getItemFromBlock(Blocks.barrier));
      }
   }
}
