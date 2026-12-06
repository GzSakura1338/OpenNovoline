package net.minecraft.client.renderer;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.optifine.CustomColors;
import net.optifine.render.RenderEnv;

public class BlockFluidRenderer {
   private TextureAtlasSprite[] atlasSpritesLava = new TextureAtlasSprite[2];
   private TextureAtlasSprite[] atlasSpritesWater = new TextureAtlasSprite[2];

   public BlockFluidRenderer() {
      this.initAtlasSprites();
   }

   private float getFluidHeight(IBlockAccess iBlockAccess, BlockPos blockPos, Material material) {
      int n = 0;
      float f = 0.0F;

      for (int i = 0; i < 4; i++) {
         BlockPos blockPos2 = blockPos.add(-(i & 1), 0, -(i >> 1 & 1));
         if (iBlockAccess.getBlockState(blockPos2.up()).getBlock().getMaterial() == material) {
            return 1.0F;
         }

         IBlockState iBlockState = iBlockAccess.getBlockState(blockPos2);
         Material material2 = iBlockState.getBlock().getMaterial();
         if (material2 != material) {
            if (!material2.isSolid()) {
               f++;
               n++;
            }
         } else {
            int n2 = (Integer)iBlockState.getValue(BlockLiquid.LEVEL);
            if (n2 >= 8 || n2 == 0) {
               f += BlockLiquid.getLiquidHeightPercent(n2) * 10.0F;
               n += 10;
            }

            f += BlockLiquid.getLiquidHeightPercent(n2);
            n++;
         }
      }

      return 1.0F - f / n;
   }

   public boolean renderFluid(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer) {
      BlockLiquid blockLiquid = (BlockLiquid)iBlockState.getBlock();
      blockLiquid.setBlockBoundsBasedOnState(iBlockAccess, blockPos);
      TextureAtlasSprite[] textureAtlasSpriteArray = blockLiquid.getMaterial() == Material.lava ? this.atlasSpritesLava : this.atlasSpritesWater;
      RenderEnv renderEnv = RenderEnv.createRenderEnv(iBlockAccess, iBlockState, blockPos);
      int n = CustomColors.getFluidColor(iBlockAccess, iBlockState, blockPos, renderEnv);
      float f = (n >> 16 & 0xFF) / 255.0F;
      float f2 = (n >> 8 & 0xFF) / 255.0F;
      float f3 = (n & 0xFF) / 255.0F;
      boolean flag = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.up(), EnumFacing.UP);
      boolean flag2 = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.down(), EnumFacing.DOWN);
      boolean[] borderFlags = renderEnv.getBorderFlags();
      borderFlags[0] = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.north(), EnumFacing.NORTH);
      borderFlags[1] = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.south(), EnumFacing.SOUTH);
      borderFlags[2] = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.west(), EnumFacing.WEST);
      borderFlags[3] = blockLiquid.shouldSideBeRendered2(iBlockAccess, blockPos.east(), EnumFacing.EAST);
      if (!flag && !flag2 && !borderFlags[0] && !borderFlags[1] && !borderFlags[2] && !borderFlags[3]) {
         return false;
      } else {
         boolean flag3 = false;
         float f4 = 0.5F;
         float f5 = 1.0F;
         float f6 = 0.8F;
         float f7 = 0.6F;
         Material material = blockLiquid.getMaterial();
         float f8 = this.getFluidHeight(iBlockAccess, blockPos, material);
         float f9 = this.getFluidHeight(iBlockAccess, blockPos.south(), material);
         float f10 = this.getFluidHeight(iBlockAccess, blockPos.east().south(), material);
         float f11 = this.getFluidHeight(iBlockAccess, blockPos.east(), material);
         double d = blockPos.getX();
         double d2 = blockPos.getY();
         double d3 = blockPos.getZ();
         float f12 = 0.001F;
         if (flag) {
            flag3 = true;
            TextureAtlasSprite textureAtlasSprite = textureAtlasSpriteArray[0];
            float f13 = (float)BlockLiquid.getFlowDirection(iBlockAccess, blockPos, material);
            if (f13 > -999.0F) {
               textureAtlasSprite = textureAtlasSpriteArray[1];
            }

            worldRenderer.setSprite(textureAtlasSprite);
            f8 -= f12;
            f9 -= f12;
            f10 -= f12;
            f11 -= f12;
            float f14;
            float f15;
            float f16;
            float f17;
            float f18;
            float f19;
            float f20;
            float f21;
            if (f13 < -999.0F) {
               f14 = textureAtlasSprite.getInterpolatedU(0.0);
               f18 = textureAtlasSprite.getInterpolatedV(0.0);
               f15 = f14;
               f19 = textureAtlasSprite.getInterpolatedV(16.0);
               f16 = textureAtlasSprite.getInterpolatedU(16.0);
               f20 = f19;
               f17 = f16;
               f21 = f18;
            } else {
               float f22 = MathHelper.sin(f13) * 0.25F;
               float f23 = MathHelper.cos(f13) * 0.25F;
               f14 = textureAtlasSprite.getInterpolatedU(8.0F + (-f23 - f22) * 16.0F);
               f18 = textureAtlasSprite.getInterpolatedV(8.0F + (-f23 + f22) * 16.0F);
               f15 = textureAtlasSprite.getInterpolatedU(8.0F + (-f23 + f22) * 16.0F);
               f19 = textureAtlasSprite.getInterpolatedV(8.0F + (f23 + f22) * 16.0F);
               f16 = textureAtlasSprite.getInterpolatedU(8.0F + (f23 + f22) * 16.0F);
               f20 = textureAtlasSprite.getInterpolatedV(8.0F + (f23 - f22) * 16.0F);
               f17 = textureAtlasSprite.getInterpolatedU(8.0F + (f23 - f22) * 16.0F);
               f21 = textureAtlasSprite.getInterpolatedV(8.0F + (-f23 - f22) * 16.0F);
            }

            int n2 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, blockPos);
            int n3 = n2 >> 16 & 65535;
            int n4 = n2 & 65535;
            float f24 = f5 * f;
            float f25 = f5 * f2;
            float f26 = f5 * f3;
            worldRenderer.pos(d + 0.0, d2 + f8, d3 + 0.0).color(f24, f25, f26, 1.0F).tex(f14, f18).lightmap(n3, n4).endVertex();
            worldRenderer.pos(d + 0.0, d2 + f9, d3 + 1.0).color(f24, f25, f26, 1.0F).tex(f15, f19).lightmap(n3, n4).endVertex();
            worldRenderer.pos(d + 1.0, d2 + f10, d3 + 1.0).color(f24, f25, f26, 1.0F).tex(f16, f20).lightmap(n3, n4).endVertex();
            worldRenderer.pos(d + 1.0, d2 + f11, d3 + 0.0).color(f24, f25, f26, 1.0F).tex(f17, f21).lightmap(n3, n4).endVertex();
            if (blockLiquid.shouldRenderSides(iBlockAccess, blockPos.up())) {
               worldRenderer.pos(d + 0.0, d2 + f8, d3 + 0.0).color(f24, f25, f26, 1.0F).tex(f14, f18).lightmap(n3, n4).endVertex();
               worldRenderer.pos(d + 1.0, d2 + f11, d3 + 0.0).color(f24, f25, f26, 1.0F).tex(f17, f21).lightmap(n3, n4).endVertex();
               worldRenderer.pos(d + 1.0, d2 + f10, d3 + 1.0).color(f24, f25, f26, 1.0F).tex(f16, f20).lightmap(n3, n4).endVertex();
               worldRenderer.pos(d + 0.0, d2 + f9, d3 + 1.0).color(f24, f25, f26, 1.0F).tex(f15, f19).lightmap(n3, n4).endVertex();
            }
         }

         if (flag2) {
            float minU = textureAtlasSpriteArray[0].getMinU();
            float maxU = textureAtlasSpriteArray[0].getMaxU();
            float minV = textureAtlasSpriteArray[0].getMinV();
            float maxV = textureAtlasSpriteArray[0].getMaxV();
            int n5 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, blockPos.down());
            int n6 = n5 >> 16 & 65535;
            int n7 = n5 & 65535;
            worldRenderer.pos(d, d2, d3 + 1.0).color(f4, f4, f4, 1.0F).tex(minU, maxV).lightmap(n6, n7).endVertex();
            worldRenderer.pos(d, d2, d3).color(f4, f4, f4, 1.0F).tex(minU, minV).lightmap(n6, n7).endVertex();
            worldRenderer.pos(d + 1.0, d2, d3).color(f4, f4, f4, 1.0F).tex(maxU, minV).lightmap(n6, n7).endVertex();
            worldRenderer.pos(d + 1.0, d2, d3 + 1.0).color(f4, f4, f4, 1.0F).tex(maxU, maxV).lightmap(n6, n7).endVertex();
            flag3 = true;
         }

         for (int i = 0; i < 4; i++) {
            int n8 = 0;
            int n9 = 0;
            if (i == 0) {
               n9--;
            }

            if (i == 1) {
               n9++;
            }

            if (i == 2) {
               n8--;
            }

            if (i == 3) {
               n8++;
            }

            BlockPos blockPos2 = blockPos.add(n8, 0, n9);
            TextureAtlasSprite textureAtlasSprite2 = textureAtlasSpriteArray[1];
            worldRenderer.setSprite(textureAtlasSprite2);
            if (borderFlags[i]) {
               double d4;
               double d5;
               float f31;
               float f32;
               double d6;
               double d7;
               if (i == 0) {
                  f31 = f8;
                  f32 = f11;
                  d6 = d;
                  d4 = d + 1.0;
                  d7 = d3 + f12;
                  d5 = d3 + f12;
               } else if (i == 1) {
                  f31 = f10;
                  f32 = f9;
                  d6 = d + 1.0;
                  d4 = d;
                  d7 = d3 + 1.0 - f12;
                  d5 = d3 + 1.0 - f12;
               } else if (i == 2) {
                  f31 = f9;
                  f32 = f8;
                  d6 = d + f12;
                  d4 = d + f12;
                  d7 = d3 + 1.0;
                  d5 = d3;
               } else {
                  f31 = f11;
                  f32 = f10;
                  d6 = d + 1.0 - f12;
                  d4 = d + 1.0 - f12;
                  d7 = d3;
                  d5 = d3 + 1.0;
               }

               flag3 = true;
               float f33 = textureAtlasSprite2.getInterpolatedU(0.0);
               float f34 = textureAtlasSprite2.getInterpolatedU(8.0);
               float f35 = textureAtlasSprite2.getInterpolatedV((1.0F - f31) * 16.0F * 0.5F);
               float f36 = textureAtlasSprite2.getInterpolatedV((1.0F - f32) * 16.0F * 0.5F);
               float f37 = textureAtlasSprite2.getInterpolatedV(8.0);
               int n10 = blockLiquid.getMixedBrightnessForBlock(iBlockAccess, blockPos2);
               int n11 = n10 >> 16 & 65535;
               int n12 = n10 & 65535;
               float f38 = i < 2 ? f6 : f7;
               float f39 = f5 * f38 * f;
               float f40 = f5 * f38 * f2;
               float f41 = f5 * f38 * f3;
               worldRenderer.pos(d6, d2 + f31, d7).color(f39, f40, f41, 1.0F).tex(f33, f35).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d4, d2 + f32, d5).color(f39, f40, f41, 1.0F).tex(f34, f36).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d4, d2 + 0.0, d5).color(f39, f40, f41, 1.0F).tex(f34, f37).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d6, d2 + 0.0, d7).color(f39, f40, f41, 1.0F).tex(f33, f37).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d6, d2 + 0.0, d7).color(f39, f40, f41, 1.0F).tex(f33, f37).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d4, d2 + 0.0, d5).color(f39, f40, f41, 1.0F).tex(f34, f37).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d4, d2 + f32, d5).color(f39, f40, f41, 1.0F).tex(f34, f36).lightmap(n11, n12).endVertex();
               worldRenderer.pos(d6, d2 + f31, d7).color(f39, f40, f41, 1.0F).tex(f33, f35).lightmap(n11, n12).endVertex();
            }
         }

         worldRenderer.setSprite((TextureAtlasSprite)null);
         return flag3;
      }
   }

   public void initAtlasSprites() {
      TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();
      this.atlasSpritesLava[0] = textureMapBlocks.getAtlasSprite("minecraft:blocks/lava_still");
      this.atlasSpritesLava[1] = textureMapBlocks.getAtlasSprite("minecraft:blocks/lava_flow");
      this.atlasSpritesWater[0] = textureMapBlocks.getAtlasSprite("minecraft:blocks/water_still");
      this.atlasSpritesWater[1] = textureMapBlocks.getAtlasSprite("minecraft:blocks/water_flow");
   }
}
