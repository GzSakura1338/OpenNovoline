package net.minecraft.client.particle;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityFirework$SparkFX extends EntityFX {
   private final EffectRenderer effectRenderer;
   private float fadeColourGreen;
   private boolean twinkle;
   private float fadeColourBlue;
   private boolean trail;
   private boolean hasFadeColour;
   private float fadeColourRed;

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      if (this.particleAge > this.particleMaxAge / 2) {
         this.setAlphaF(1.0F - ((float)this.particleAge - this.particleMaxAge / 2) / this.particleMaxAge);
         if (this.hasFadeColour) {
            this.particleRed = this.particleRed + (this.fadeColourRed - this.particleRed) * 0.2F;
            this.particleGreen = this.particleGreen + (this.fadeColourGreen - this.particleGreen) * 0.2F;
            this.particleBlue = this.particleBlue + (this.fadeColourBlue - this.particleBlue) * 0.2F;
         }
      }

      this.setParticleTextureIndex(167 - this.particleAge * 8 / this.particleMaxAge);
      this.motionY -= 0.004;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.91F;
      this.motionY *= 0.91F;
      this.motionZ *= 0.91F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
      }

      if (this.trail && this.particleAge < this.particleMaxAge / 2 && (this.particleAge + this.particleMaxAge) % 2 == 0) {
         EntityFirework$SparkFX entityFirework$SparkFX = new EntityFirework$SparkFX(this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, this.effectRenderer);
         entityFirework$SparkFX.setAlphaF(0.99F);
         entityFirework$SparkFX.setRBGColorF(this.particleRed, this.particleGreen, this.particleBlue);
         entityFirework$SparkFX.particleAge = entityFirework$SparkFX.particleMaxAge / 2;
         if (this.hasFadeColour) {
            entityFirework$SparkFX.hasFadeColour = true;
            entityFirework$SparkFX.fadeColourRed = this.fadeColourRed;
            entityFirework$SparkFX.fadeColourGreen = this.fadeColourGreen;
            entityFirework$SparkFX.fadeColourBlue = this.fadeColourBlue;
         }

         entityFirework$SparkFX.twinkle = this.twinkle;
         this.effectRenderer.addEffect(entityFirework$SparkFX);
      }
   }

   @Override
   public int getBrightnessForRender(float f) {
      return 15728880;
   }

   public void setTwinkle(boolean flag) {
      this.twinkle = flag;
   }

   @Override
   public float getBrightness(float f) {
      return 1.0F;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox() {
      return null;
   }

   public void setColour(int n) {
      float f = ((n & 0xFF0000) >> 16) / 255.0F;
      float f2 = ((n & 0xFF00) >> 8) / 255.0F;
      float f3 = (n & 0xFF) / 255.0F;
      float f4 = 1.0F;
      this.setRBGColorF(f * f4, f2 * f4, f3 * f4);
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      if (!this.twinkle || this.particleAge < this.particleMaxAge / 3 || (this.particleAge + this.particleMaxAge) / 3 % 2 == 0) {
         super.renderParticle(worldRenderer, entity, f, f2, f3, f4, f5, f6);
      }
   }

   public EntityFirework$SparkFX(World world, double d, double d2, double d3, double motionX, double motionY, double motionZ, EffectRenderer effectRenderer) {
      super(world, d, d2, d3);
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.effectRenderer = effectRenderer;
      this.particleScale *= 0.75F;
      this.particleMaxAge = 48 + this.rand.nextInt(12);
      this.noClip = false;
   }

   public void setFadeColour(int n) {
      this.fadeColourRed = ((n & 0xFF0000) >> 16) / 255.0F;
      this.fadeColourGreen = ((n & 0xFF00) >> 8) / 255.0F;
      this.fadeColourBlue = (n & 0xFF) / 255.0F;
      this.hasFadeColour = true;
   }

   public void setTrail(boolean flag) {
      this.trail = flag;
   }
}
