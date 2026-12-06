package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemDye;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFirework$StarterFX extends EntityFX {
   public boolean twinkle;
   private NBTTagList fireworkExplosions;
   private final EffectRenderer theEffectRenderer;
   private int fireworkAge;

   public EntityFirework$StarterFX(
      World world, double d, double d2, double d3, double motionX, double motionY, double motionZ, EffectRenderer theEffectRenderer, NBTTagCompound nbtTagCompound
   ) {
      super(world, d, d2, d3, 0.0, 0.0, 0.0);
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.theEffectRenderer = theEffectRenderer;
      this.particleMaxAge = 8;
      if (nbtTagCompound != null) {
         this.fireworkExplosions = nbtTagCompound.getTagList("Explosions", 10);
         if (this.fireworkExplosions.tagCount() == 0) {
            this.fireworkExplosions = null;
         } else {
            this.particleMaxAge = this.fireworkExplosions.tagCount() * 2 - 1;

            for (int i = 0; i < this.fireworkExplosions.tagCount(); i++) {
               NBTTagCompound nbtTagCompound2 = this.fireworkExplosions.getCompoundTagAt(i);
               if (nbtTagCompound2.getBoolean("Flicker")) {
                  this.twinkle = true;
                  this.particleMaxAge += 15;
                  break;
               }
            }
         }
      }
   }

   @Override
   public int getFXLayer() {
      return 0;
   }

   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
   }

   @Override
   public void onUpdate() {
      if (this.fireworkAge == 0 && this.fireworkExplosions != null) {
         boolean flag3 = this.isFarAwayFromPlayer();
         boolean flag4 = false;
         if (this.fireworkExplosions.tagCount() >= 3) {
            flag4 = true;
         } else {
            for (int i = 0; i < this.fireworkExplosions.tagCount(); i++) {
               NBTTagCompound nbtTagCompound = this.fireworkExplosions.getCompoundTagAt(i);
               if (nbtTagCompound.getByte("Type") == 1) {
                  flag4 = true;
                  break;
               }
            }
         }

         String string = "fireworks." + (flag4 ? "largeBlast" : "blast") + (flag3 ? "_far" : "");
         this.worldObj.playSound(this.posX, this.posY, this.posZ, string, 20.0F, 0.95F + this.rand.nextFloat() * 0.1F, true);
      }

      if (this.fireworkAge % 2 == 0 && this.fireworkExplosions != null && this.fireworkAge / 2 < this.fireworkExplosions.tagCount()) {
         int n = this.fireworkAge / 2;
         NBTTagCompound nbtTagCompound2 = this.fireworkExplosions.getCompoundTagAt(n);
         byte b = nbtTagCompound2.getByte("Type");
         boolean flag5 = nbtTagCompound2.getBoolean("Trail");
         boolean flag = nbtTagCompound2.getBoolean("Flicker");
         int[] nArray = nbtTagCompound2.getIntArray("Colors");
         int[] nArray2 = nbtTagCompound2.getIntArray("FadeColors");
         if (nArray.length == 0) {
            nArray = new int[]{ItemDye.dyeColors[0]};
         }

         if (b == 1) {
            this.createBall(0.5, 4, nArray, nArray2, flag5, flag);
         } else if (b == 2) {
            this.createShaped(
               0.5,
               new double[][]{
                  {0.0, 1.0},
                  {0.3455, 0.309},
                  {0.9511, 0.309},
                  {0.3795918367346939, -0.12653061224489795},
                  {0.6122448979591837, -0.8040816326530612},
                  {0.0, -0.35918367346938773}
               },
               nArray,
               nArray2,
               flag5,
               flag,
               false
            );
         } else if (b == 3) {
            this.createShaped(
               0.5,
               new double[][]{
                  {0.0, 0.2},
                  {0.2, 0.2},
                  {0.2, 0.6},
                  {0.6, 0.6},
                  {0.6, 0.2},
                  {0.2, 0.2},
                  {0.2, 0.0},
                  {0.4, 0.0},
                  {0.4, -0.6},
                  {0.2, -0.6},
                  {0.2, -0.4},
                  {0.0, -0.4}
               },
               nArray,
               nArray2,
               flag5,
               flag,
               true
            );
         } else if (b == 4) {
            this.createBurst(nArray, nArray2, flag5, flag);
         } else {
            this.createBall(0.25, 2, nArray, nArray2, flag5, flag);
         }

         int n2 = nArray[0];
         float f = ((n2 & 0xFF0000) >> 16) / 255.0F;
         float f2 = ((n2 & 0xFF00) >> 8) / 255.0F;
         float f3 = (n2 & 0xFF) / 255.0F;
         EntityFirework$OverlayFX entityFirework$OverlayFX = new EntityFirework$OverlayFX(this.worldObj, this.posX, this.posY, this.posZ);
         entityFirework$OverlayFX.setRBGColorF(f, f2, f3);
         this.theEffectRenderer.addEffect(entityFirework$OverlayFX);
      }

      this.fireworkAge++;
      if (this.fireworkAge > this.particleMaxAge) {
         if (this.twinkle) {
            boolean farAwayFromPlayer = this.isFarAwayFromPlayer();
            String string2 = "fireworks." + (farAwayFromPlayer ? "twinkle_far" : "twinkle");
            this.worldObj.playSound(this.posX, this.posY, this.posZ, string2, 20.0F, 0.9F + this.rand.nextFloat() * 0.15F, true);
         }

         this.setDead();
      }
   }

   private void createBurst(int[] nArray, int[] nArray2, boolean flag, boolean flag4) {
      double d = this.rand.nextGaussian() * 0.05;
      double d2 = this.rand.nextGaussian() * 0.05;

      for (int i = 0; i < 70; i++) {
         double d3 = this.motionX * 0.5 + this.rand.nextGaussian() * 0.15 + d;
         double d4 = this.motionZ * 0.5 + this.rand.nextGaussian() * 0.15 + d2;
         double d5 = this.motionY * 0.5 + this.rand.nextDouble() * 0.5;
         this.createParticle(this.posX, this.posY, this.posZ, d3, d5, d4, nArray, nArray2, flag, flag4);
      }
   }

   private boolean isFarAwayFromPlayer() {
      Minecraft minecraft = Minecraft.getMinecraft();
      return minecraft == null || minecraft.getRenderViewEntity() == null || minecraft.getRenderViewEntity().getDistanceSq(this.posX, this.posY, this.posZ) >= 256.0;
   }

   private void createParticle(
      double d, double d2, double d3, double d4, double d5, double d6, int[] nArray, int[] nArray2, boolean flag3, boolean flag
   ) {
      EntityFirework$SparkFX entityFirework$SparkFX = new EntityFirework$SparkFX(this.worldObj, d, d2, d3, d4, d5, d6, this.theEffectRenderer);
      entityFirework$SparkFX.setAlphaF(0.99F);
      entityFirework$SparkFX.setTrail(flag3);
      entityFirework$SparkFX.setTwinkle(flag);
      int n = this.rand.nextInt(nArray.length);
      entityFirework$SparkFX.setColour(nArray[n]);
      if (nArray2 != null && nArray2.length > 0) {
         entityFirework$SparkFX.setFadeColour(nArray2[this.rand.nextInt(nArray2.length)]);
      }

      this.theEffectRenderer.addEffect(entityFirework$SparkFX);
   }

   private void createShaped(double d, double[][] dArrayArray, int[] nArray, int[] nArray2, boolean flag, boolean flag4, boolean flag5) {
      double d2 = dArrayArray[0][0];
      double d3 = dArrayArray[0][1];
      this.createParticle(this.posX, this.posY, this.posZ, d2 * d, d3 * d, 0.0, nArray, nArray2, flag, flag4);
      float f = this.rand.nextFloat() * (float) Math.PI;
      double d4 = flag5 ? 0.034 : 0.34;

      for (int i = 0; i < 3; i++) {
         double d5 = f + i * (float) Math.PI * d4;
         double d6 = d2;
         double d7 = d3;

         for (int j = 1; j < dArrayArray.length; j++) {
            double d8 = dArrayArray[j][0];
            double d9 = dArrayArray[j][1];

            for (double d10 = 0.25; d10 <= 1.0; d10 += 0.25) {
               double d11 = (d6 + (d8 - d6) * d10) * d;
               double d12 = (d7 + (d9 - d7) * d10) * d;
               double d13 = d11 * MathHelper.calculateAmount(d5);
               d11 *= MathHelper.calculateAmount2(d5);

               for (double d14 = -1.0; d14 <= 1.0; d14 += 2.0) {
                  this.createParticle(this.posX, this.posY, this.posZ, d11 * d14, d12, d13 * d14, nArray, nArray2, flag, flag4);
               }
            }

            d6 = d8;
            d7 = d9;
         }
      }
   }

   private void createBall(double d, int n, int[] nArray, int[] nArray2, boolean flag, boolean flag4) {
      double d2 = this.posX;
      double d3 = this.posY;
      double d4 = this.posZ;

      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            for (int k = -n; k <= n; k++) {
               double d5 = j + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
               double d6 = i + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
               double d7 = k + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
               double d8 = (float)Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7) / d + this.rand.nextGaussian() * 0.05;
               this.createParticle(d2, d3, d4, d5 / d8, d6 / d8, d7 / d8, nArray, nArray2, flag, flag4);
               if (i != -n && i != n && j != -n && j != n) {
                  k += n * 2 - 1;
               }
            }
         }
      }
   }
}
