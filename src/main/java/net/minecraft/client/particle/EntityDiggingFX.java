package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityDiggingFX extends EntityFX {
   private IBlockState sourceState;
   private BlockPos sourcePos;

   public EntityDiggingFX(World world, double d, double d2, double d3, double d4, double d5, double d6, IBlockState iBlockState) {
      super(world, d, d2, d3, d4, d5, d6);
      this.sourceState = iBlockState;
      this.setParticleIcon(Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(iBlockState));
      this.particleGravity = iBlockState.getBlock().blockParticleGravity;
      this.particleRed = this.particleGreen = this.particleBlue = 0.6F;
      this.particleScale /= 2.0F;
   }

   @Override
   public int getBrightnessForRender(float f) {
      int n = super.getBrightnessForRender(f);
      int n2 = 0;
      if (this.worldObj.isBlockLoaded(this.sourcePos)) {
         n2 = this.worldObj.getCombinedLight(this.sourcePos, 0);
      }

      return n == 0 ? n2 : n;
   }

   @Override
   public int getFXLayer() {
      return 1;
   }

   public EntityDiggingFX colorizeFromSourceBlock() {
      this.sourcePos = new BlockPos(this.posX, this.posY, this.posZ);
      Block block = this.sourceState.getBlock();
      if (block != Blocks.grass) {
         int n = block.getRenderColor(this.sourceState);
         this.particleRed *= (n >> 16 & 0xFF) / 255.0F;
         this.particleGreen *= (n >> 8 & 0xFF) / 255.0F;
         this.particleBlue *= (n & 0xFF) / 255.0F;
      }

      return this;
   }

   public EntityDiggingFX setBlockPos(BlockPos blockPos) {
      this.sourcePos = blockPos;
      if (this.sourceState.getBlock() == Blocks.grass) {
         return this;
      } else {
         int n = this.sourceState.getBlock().colorMultiplier(this.worldObj, blockPos);
         this.particleRed *= (n >> 16 & 0xFF) / 255.0F;
         this.particleGreen *= (n >> 8 & 0xFF) / 255.0F;
         this.particleBlue *= (n & 0xFF) / 255.0F;
         return this;
      }
   }

   @Override
   public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      float f7 = (this.particleTextureIndexX + this.particleTextureJitterX / 4.0F) / 16.0F;
      float f8 = f7 + 0.015609375F;
      float f9 = (this.particleTextureIndexY + this.particleTextureJitterY / 4.0F) / 16.0F;
      float f10 = f9 + 0.015609375F;
      float f11 = 0.1F * this.particleScale;
      if (this.particleIcon != null) {
         f7 = this.particleIcon.getInterpolatedU(this.particleTextureJitterX / 4.0F * 16.0F);
         f8 = this.particleIcon.getInterpolatedU((this.particleTextureJitterX + 1.0F) / 4.0F * 16.0F);
         f9 = this.particleIcon.getInterpolatedV(this.particleTextureJitterY / 4.0F * 16.0F);
         f10 = this.particleIcon.getInterpolatedV((this.particleTextureJitterY + 1.0F) / 4.0F * 16.0F);
      }

      float f12 = (float)(this.prevPosX + (this.posX - this.prevPosX) * f - EntityFX.interpPosX);
      float f13 = (float)(this.prevPosY + (this.posY - this.prevPosY) * f - EntityFX.interpPosY);
      float f14 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * f - EntityFX.interpPosZ);
      int n = this.getBrightnessForRender(f);
      int n2 = n >> 16 & 65535;
      int n3 = n & 65535;
      worldRenderer.pos(f12 - f2 * f11 - f5 * f11, f13 - f3 * f11, f14 - f4 * f11 - f6 * f11)
         .tex(f7, f10)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f12 - f2 * f11 + f5 * f11, f13 + f3 * f11, f14 - f4 * f11 + f6 * f11)
         .tex(f7, f9)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f12 + f2 * f11 + f5 * f11, f13 + f3 * f11, f14 + f4 * f11 + f6 * f11)
         .tex(f8, f9)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
      worldRenderer.pos(f12 + f2 * f11 - f5 * f11, f13 - f3 * f11, f14 + f4 * f11 - f6 * f11)
         .tex(f8, f10)
         .color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F)
         .lightmap(n2, n3)
         .endVertex();
   }

   public static class Factory implements IParticleFactory {
      @Override
      public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
         return new EntityDiggingFX(world, d, d2, d3, d4, d5, d6, Block.getStateById(nArray[0])).colorizeFromSourceBlock();
      }
   }
}
