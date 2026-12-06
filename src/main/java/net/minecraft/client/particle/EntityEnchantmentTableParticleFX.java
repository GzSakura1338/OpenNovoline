package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityEnchantmentTableParticleFX extends EntityFX {
   private double coordX;
   private double coordY;
   private double coordZ;
   private float initialScale;

   @Override
   public int getBrightnessForRender(float f) {
      int n = super.getBrightnessForRender(f);
      float f2 = (float)this.particleAge / this.particleMaxAge;
      f2 *= f2;
      f2 *= f2;
      int n2 = n & 0xFF;
      int n3 = n >> 16 & 0xFF;
      n3 += (int)(f2 * 15.0F * 16.0F);
      if (n3 > 240) {
         n3 = 240;
      }

      return n2 | n3 << 16;
   }

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float f = (float)this.particleAge / this.particleMaxAge;
      f = 1.0F - f;
      float f2 = 1.0F - f;
      f2 *= f2;
      f2 *= f2;
      this.posX = this.coordX + this.motionX * f;
      this.posY = this.coordY + this.motionY * f - f2 * 1.2F;
      this.posZ = this.coordZ + this.motionZ * f;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }
   }

   @Override
   public float getBrightness(float f) {
      float f2 = super.getBrightness(f);
      float f3 = (float)this.particleAge / this.particleMaxAge;
      f3 *= f3;
      f3 *= f3;
      return f2 * (1.0F - f3) + f3;
   }

   public EntityEnchantmentTableParticleFX(World world, double d, double d2, double d3, double d4, double d5, double d6) {
      super(world, d, d2, d3, d4, d5, d6);
      this.motionX = d4;
      this.motionY = d5;
      this.motionZ = d6;
      this.coordX = d;
      this.coordY = d2;
      this.coordZ = d3;
      this.posX = this.prevPosX = d + d4;
      this.posY = this.prevPosY = d2 + d5;
      this.posZ = this.prevPosZ = d3 + d6;
      float f = this.rand.nextFloat() * 0.6F + 0.4F;
      this.initialScale = this.particleScale = this.rand.nextFloat() * 0.5F + 0.2F;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F * f;
      this.particleGreen *= 0.9F;
      this.particleRed *= 0.9F;
      this.particleMaxAge = (int)(Math.random() * 10.0) + 30;
      this.noClip = true;
      this.setParticleTextureIndex((int)(Math.random() * 26.0 + 1.0 + 224.0));
   }

   public static class EnchantmentTable implements IParticleFactory {
      @Override
      public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
         return new EntityEnchantmentTableParticleFX(world, d, d2, d3, d4, d5, d6);
      }
   }
}
