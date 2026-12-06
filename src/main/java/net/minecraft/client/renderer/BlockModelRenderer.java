package net.minecraft.client.renderer;

import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import cc.novoline.synthetic.AmbientOcclusionCall;
import java.util.BitSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3i;
import net.minecraft.world.IBlockAccess;
import net.optifine.BetterGrass;
import net.optifine.BetterSnow;
import net.optifine.ConnectedTextures;
import net.optifine.CustomColors;
import net.optifine.NaturalTextures;
import net.optifine.SmartLeaves;
import net.optifine.reflect.Reflector;
import net.optifine.render.RenderEnv;
import org.lwjgl.opengl.GL11;
import wtf.novoline.event.RenderBlockEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.visuals.XRay;

public class BlockModelRenderer {
   private static float aoLightValueOpaque = 0.2F;
   public static CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();

   public void handleIBakedModel(IBakedModel iBakedModel, IBlockState iBlockState, float f) {
      Block block = iBlockState.getBlock();
      block.setBlockBoundsForItemRender();
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      int n = block.getRenderColor(block.getStateForEntityRender(iBlockState));
      if (EntityRenderer.anaglyphEnable) {
         n = TextureUtil.anaglyphColor(n);
      }

      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      this.renderModelBrightnessColor(iBakedModel, f, f2, f3, f4);
   }

   public boolean checkIBlockAccess2(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer, boolean flag) {
      boolean flag2 = false;
      RenderEnv renderEnv = null;

      for (EnumFacing enumFacing : EnumFacing.VALUES) {
         List list = iBakedModel.getFaceQuads(enumFacing);
         if (!list.isEmpty()) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (!flag || block.shouldSideBeRendered2(iBlockAccess, blockPos2, enumFacing)) {
               if (renderEnv == null) {
                  renderEnv = RenderEnv.createRenderEnv(iBlockAccess, iBlockState, blockPos);
               }

               if (!renderEnv.isBreakingAnimation(list) && Config.isEnabled9()) {
                  list = BetterGrass.createList(iBlockAccess, block, blockPos, enumFacing, list);
               }

               int n = block.getMixedBrightnessForBlock(iBlockAccess, blockPos2);
               this.handleIBlockAccess(iBlockAccess, block, blockPos, enumFacing, n, false, worldRenderer, list, renderEnv);
               flag2 = true;
            }
         }
      }

      List generalQuads = iBakedModel.getGeneralQuads();
      if (!generalQuads.isEmpty()) {
         if (renderEnv == null) {
            renderEnv = RenderEnv.createRenderEnv(iBlockAccess, iBlockState, blockPos);
         }

         this.handleIBlockAccess(iBlockAccess, block, blockPos, null, -1, true, worldRenderer, generalQuads, renderEnv);
         flag2 = true;
      }

      if (renderEnv != null
         && Config.isBetterSnow()
         && !renderEnv.isBreakingAnimation()
         && BetterSnow.checkIBlockAccess(iBlockAccess, block, iBlockState, blockPos)
         && BetterSnow.checkIBlockAccess(iBlockAccess, block, iBlockState, blockPos)) {
         IBakedModel modelSnowLayer = BetterSnow.getModelSnowLayer();
         IBlockState defaultState = Blocks.snow_layer.getDefaultState();
         this.checkIBlockAccess2(iBlockAccess, modelSnowLayer, defaultState.getBlock(), defaultState, blockPos, worldRenderer, true);
      }

      return flag2;
   }

   private void renderModelBrightnessColorQuads(float f, float f2, float f3, float f4, List list) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();

      for (Object object : list) {
         BakedQuad bakedQuad = (BakedQuad)object;
         worldRenderer.begin(7, DefaultVertexFormats.ITEM);
         worldRenderer.addVertexData(bakedQuad.getVertexData());
         if (bakedQuad.hasTintIndex()) {
            worldRenderer.putColorRGB_F4(f2 * f, f3 * f, f4 * f);
         } else {
            worldRenderer.putColorRGB_F4(f, f, f);
         }

         Vec3i directionVec = bakedQuad.getFace().getDirectionVec();
         worldRenderer.putNormal(directionVec.getX(), directionVec.getY(), directionVec.getZ());
         tessellator.draw();
      }
   }

   public boolean renderModel(IBlockAccess iBlockAccess, IBakedModel iBakedModel, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer, boolean flag) {
      boolean flag2 = Minecraft.isAmbientOcclusionEnabled() && iBlockState.getBlock().getLightValue() == 0 && iBakedModel.isAmbientOcclusion();

      try {
         Block block = iBlockState.getBlock();
         if (Modules.XRAY.<Module>getModule().isEnabled()) {
            return this.checkIBlockAccess(iBlockAccess, iBakedModel, block, iBlockState, blockPos, worldRenderer, flag);
         } else {
            if (Config.isShaders() && iBlockState.getBlock() instanceof BlockLeavesBase) {
               iBakedModel = SmartLeaves.createIBakedModel(iBakedModel);
            }

            return flag2 ? this.checkIBlockAccess(iBlockAccess, iBakedModel, block, iBlockState, blockPos, worldRenderer, flag) : this.checkIBlockAccess2(iBlockAccess, iBakedModel, block, iBlockState, blockPos, worldRenderer, flag);
         }
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Tesselating block model");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Block model being tesselated");
         CrashReportCategory.addBlockInfo(crashReportCategory, blockPos, iBlockState);
         crashReportCategory.addCrashSection("Using AO", flag2);
         throw new ReportedException(crashReport);
      }
   }

   public boolean checkIBlockAccess(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer, boolean flag) {
      boolean flag2 = false;
      RenderEnv renderEnv = null;

      for (EnumFacing enumFacing : EnumFacing.VALUES) {
         List list = iBakedModel.getFaceQuads(enumFacing);
         if (!list.isEmpty()) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (!flag || block.shouldSideBeRendered2(iBlockAccess, blockPos2, enumFacing)) {
               if (Modules.XRAY.<Module>getModule().isEnabled()) {
                  XRay module = Modules.XRAY.getModule();
                  if (module.isEnabled2()) {
                     Block block2 = Minecraft.getMinecraft().theWorld.getBlockState(blockPos).getBlock();
                     if (block2 instanceof BlockOre || block2 instanceof BlockRedstoneOre) {
                        double d = blockPos.getX();
                        double d2 = blockPos.getY();
                        double d3 = blockPos.getZ();
                        double d4 = Minecraft.getMinecraft().thePlayer.horizontalDistanceTo(d, d3);
                        if ((module.getMode().checkText2("Basic") || d4 > 7.0) && d4 <= module.getDistance()) {
                           BlockPos blockPos3 = new BlockPos(d, d2, d3);
                           if (!module.getOreBlocks().contains(blockPos3)) {
                              module.getOreBlocks().add(blockPos3);
                           }
                        }
                     }
                  }
               }

               if (renderEnv == null) {
                  renderEnv = RenderEnv.createRenderEnv(iBlockAccess, iBlockState, blockPos);
               }

               if (!renderEnv.isBreakingAnimation(list) && Config.isEnabled9()) {
                  list = BetterGrass.createList(iBlockAccess, block, blockPos, enumFacing, list);
               }

               this.handleIBlockAccess(iBlockAccess, block, blockPos, worldRenderer, list, renderEnv);
               flag2 = true;
            }
         }
      }

      List generalQuads = iBakedModel.getGeneralQuads();
      if (!generalQuads.isEmpty()) {
         if (renderEnv == null) {
            renderEnv = RenderEnv.createRenderEnv(iBlockAccess, iBlockState, blockPos);
         }

         this.handleIBlockAccess(iBlockAccess, block, blockPos, worldRenderer, generalQuads, renderEnv);
         flag2 = true;
      }

      if (renderEnv != null && Config.isBetterSnow() && !renderEnv.isBreakingAnimation() && BetterSnow.checkIBlockAccess(iBlockAccess, block, iBlockState, blockPos)) {
         IBakedModel modelSnowLayer = BetterSnow.getModelSnowLayer();
         IBlockState defaultState = Blocks.snow_layer.getDefaultState();
         this.checkIBlockAccess(iBlockAccess, modelSnowLayer, defaultState.getBlock(), defaultState, blockPos, worldRenderer, true);
      }

      return flag2;
   }

   private void handleIBlockAccess(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, WorldRenderer worldRenderer, List list, RenderEnv renderEnv) {
      float[] quadBounds = renderEnv.getQuadBounds();
      BitSet boundsFlags = renderEnv.getBoundsFlags();
      BlockModelRenderer.AmbientOcclusionFace aoFace = renderEnv.getAoFace();
      IBlockState blockState = renderEnv.getBlockState();
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      Block.EnumOffsetType offsetType = block.getOffsetType();
      EventBus.post(new RenderBlockEvent(blockState, blockPos));
      if (offsetType != Block.EnumOffsetType.NONE) {
         long l = MathHelper.getPositionRandom(blockPos);
         d += ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5;
         d3 += ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5;
         if (offsetType == Block.EnumOffsetType.XYZ) {
            d2 += ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2;
         }
      }

      for (Object object : list) {
         BakedQuad bakedQuad = (BakedQuad)object;
         if (!renderEnv.isBreakingAnimation(bakedQuad)) {
            BakedQuad bakedQuad2 = bakedQuad;
            if (Config.isConnectedTextures()) {
               bakedQuad = ConnectedTextures.createBakedQuad(iBlockAccess, blockState, blockPos, bakedQuad, renderEnv);
            }

            if (bakedQuad == bakedQuad2 && Config.isNaturalTextures()) {
               bakedQuad = NaturalTextures.getNaturalTexture(blockPos, bakedQuad);
            }
         }

         this.fillQuadBounds(block, bakedQuad.getVertexData(), bakedQuad.getFace(), quadBounds, boundsFlags);
         AmbientOcclusionCall.handleAmbientOcclusionFace(aoFace, iBlockAccess, block, blockPos, bakedQuad.getFace(), quadBounds, boundsFlags);
         if (worldRenderer.isMultiTexture()) {
            worldRenderer.addVertexData(bakedQuad.getVertexDataSingle());
            worldRenderer.putSprite(bakedQuad.getSprite());
         } else {
            worldRenderer.addVertexData(bakedQuad.getVertexData());
         }

         worldRenderer.putBrightness4(aoFace.vertexBrightness[0], aoFace.vertexBrightness[1], aoFace.vertexBrightness[2], aoFace.vertexBrightness[3]);
         int n = CustomColors.calculateNumber(bakedQuad, block, iBlockAccess, blockPos, renderEnv);
         if (!bakedQuad.hasTintIndex() && n == -1) {
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[0], aoFace.vertexColorMultiplier[0], aoFace.vertexColorMultiplier[0], 4);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[1], aoFace.vertexColorMultiplier[1], aoFace.vertexColorMultiplier[1], 3);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[2], aoFace.vertexColorMultiplier[2], aoFace.vertexColorMultiplier[2], 2);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[3], aoFace.vertexColorMultiplier[3], aoFace.vertexColorMultiplier[3], 1);
         } else {
            int n2;
            if (n != -1) {
               n2 = n;
            } else {
               n2 = block.colorMultiplier(iBlockAccess, blockPos, bakedQuad.getTintIndex());
            }

            if (EntityRenderer.anaglyphEnable) {
               n2 = TextureUtil.anaglyphColor(n2);
            }

            float f = (n2 >> 16 & 0xFF) / 255.0F;
            float f2 = (n2 >> 8 & 0xFF) / 255.0F;
            float f3 = (n2 & 0xFF) / 255.0F;
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[0] * f, aoFace.vertexColorMultiplier[0] * f2, aoFace.vertexColorMultiplier[0] * f3, 4);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[1] * f, aoFace.vertexColorMultiplier[1] * f2, aoFace.vertexColorMultiplier[1] * f3, 3);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[2] * f, aoFace.vertexColorMultiplier[2] * f2, aoFace.vertexColorMultiplier[2] * f3, 2);
            worldRenderer.putColorMultiplier(aoFace.vertexColorMultiplier[3] * f, aoFace.vertexColorMultiplier[3] * f2, aoFace.vertexColorMultiplier[3] * f3, 1);
         }

         worldRenderer.putPosition(d, d2, d3);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void fillQuadBounds(Block block, int[] nArray, EnumFacing enumFacing, float[] fArray, BitSet bitSet) {
      float f = 32.0F;
      float f2 = 32.0F;
      float f3 = 32.0F;
      float f4 = -32.0F;
      float f5 = -32.0F;
      float f6 = -32.0F;
      int n = nArray.length / 4;

      for (int i = 0; i < 4; i++) {
         float f7 = Float.intBitsToFloat(nArray[i * n]);
         float f8 = Float.intBitsToFloat(nArray[i * n + 1]);
         float f9 = Float.intBitsToFloat(nArray[i * n + 2]);
         f = Math.min(f, f7);
         f2 = Math.min(f2, f8);
         f3 = Math.min(f3, f9);
         f4 = Math.max(f4, f7);
         f5 = Math.max(f5, f8);
         f6 = Math.max(f6, f9);
      }

      if (fArray != null) {
         fArray[EnumFacing.WEST.getIndex()] = f;
         fArray[EnumFacing.EAST.getIndex()] = f4;
         fArray[EnumFacing.DOWN.getIndex()] = f2;
         fArray[EnumFacing.UP.getIndex()] = f5;
         fArray[EnumFacing.NORTH.getIndex()] = f3;
         fArray[EnumFacing.SOUTH.getIndex()] = f6;
         fArray[EnumFacing.WEST.getIndex() + EnumFacing.VALUES.length] = 1.0F - f;
         fArray[EnumFacing.EAST.getIndex() + EnumFacing.VALUES.length] = 1.0F - f4;
         fArray[EnumFacing.DOWN.getIndex() + EnumFacing.VALUES.length] = 1.0F - f2;
         fArray[EnumFacing.UP.getIndex() + EnumFacing.VALUES.length] = 1.0F - f5;
         fArray[EnumFacing.NORTH.getIndex() + EnumFacing.VALUES.length] = 1.0F - f3;
         fArray[EnumFacing.SOUTH.getIndex() + EnumFacing.VALUES.length] = 1.0F - f6;
      }

      switch (enumFacing) {
         case DOWN:
            bitSet.set(1, f >= 1.0E-4F || f3 >= 1.0E-4F || f4 <= 0.9999F || f6 <= 0.9999F);
            bitSet.set(0, (f2 < 1.0E-4F || block.isFullCube()) && f2 == f5);
            break;
         case UP:
            bitSet.set(1, f >= 1.0E-4F || f3 >= 1.0E-4F || f4 <= 0.9999F || f6 <= 0.9999F);
            bitSet.set(0, (f5 > 0.9999F || block.isFullCube()) && f2 == f5);
            break;
         case NORTH:
            bitSet.set(1, f >= 1.0E-4F || f2 >= 1.0E-4F || f4 <= 0.9999F || f5 <= 0.9999F);
            bitSet.set(0, (f3 < 1.0E-4F || block.isFullCube()) && f3 == f6);
            break;
         case SOUTH:
            bitSet.set(1, f >= 1.0E-4F || f2 >= 1.0E-4F || f4 <= 0.9999F || f5 <= 0.9999F);
            bitSet.set(0, (f6 > 0.9999F || block.isFullCube()) && f3 == f6);
            break;
         case WEST:
            bitSet.set(1, f2 >= 1.0E-4F || f3 >= 1.0E-4F || f5 <= 0.9999F || f6 <= 0.9999F);
            bitSet.set(0, (f < 1.0E-4F || block.isFullCube()) && f == f4);
            break;
         case EAST:
            bitSet.set(1, f2 >= 1.0E-4F || f3 >= 1.0E-4F || f5 <= 0.9999F || f6 <= 0.9999F);
            bitSet.set(0, (f4 > 0.9999F || block.isFullCube()) && f == f4);
      }
   }

   public boolean checkIBlockAccess(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, BlockPos blockPos, WorldRenderer worldRenderer, boolean flag) {
      return this.checkIBlockAccess2(iBlockAccess, iBakedModel, block, iBlockAccess.getBlockState(blockPos), blockPos, worldRenderer, flag);
   }

   public void renderModelBrightnessColor(IBakedModel iBakedModel, float f, float f2, float f3, float f4) {
      for (EnumFacing enumFacing : EnumFacing.VALUES) {
         this.renderModelBrightnessColorQuads(f, f2, f3, f4, iBakedModel.getFaceQuads(enumFacing));
      }

      this.renderModelBrightnessColorQuads(f, f2, f3, f4, iBakedModel.getGeneralQuads());
   }

   public static float fixAoLightValue(float f) {
      return f == 0.2F ? aoLightValueOpaque : f;
   }

   public boolean renderModel(IBlockAccess iBlockAccess, IBakedModel iBakedModel, IBlockState iBlockState, BlockPos blockPos, WorldRenderer worldRenderer) {
      Block block = iBlockState.getBlock();
      block.setBlockBoundsBasedOnState(iBlockAccess, blockPos);
      return this.renderModel(iBlockAccess, iBakedModel, iBlockState, blockPos, worldRenderer, true);
   }

   private void handleIBlockAccess(
      IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, int n, boolean flag, WorldRenderer worldRenderer, List list, RenderEnv renderEnv
   ) {
      BitSet boundsFlags = renderEnv.getBoundsFlags();
      IBlockState blockState = renderEnv.getBlockState();
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      Block.EnumOffsetType offsetType = block.getOffsetType();
      if (offsetType != Block.EnumOffsetType.NONE) {
         int n2 = blockPos.getX();
         int n3 = blockPos.getZ();
         long l = n2 * 3129871L ^ n3 * 116129781L;
         l = l * l * 42317861L + l * 11L;
         d += ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5;
         d3 += ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5;
         if (offsetType == Block.EnumOffsetType.XYZ) {
            d2 += ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2;
         }
      }

      for (Object object : list) {
         BakedQuad bakedQuad = (BakedQuad)object;
         if (!renderEnv.isBreakingAnimation(bakedQuad)) {
            BakedQuad bakedQuad2 = bakedQuad;
            if (Config.isConnectedTextures()) {
               bakedQuad = ConnectedTextures.createBakedQuad(iBlockAccess, blockState, blockPos, bakedQuad, renderEnv);
            }

            if (bakedQuad == bakedQuad2 && Config.isNaturalTextures()) {
               bakedQuad = NaturalTextures.getNaturalTexture(blockPos, bakedQuad);
            }
         }

         if (flag) {
            this.fillQuadBounds(block, bakedQuad.getVertexData(), bakedQuad.getFace(), null, boundsFlags);
            n = boundsFlags.get(0) ? block.getMixedBrightnessForBlock(iBlockAccess, blockPos.offset(bakedQuad.getFace())) : block.getMixedBrightnessForBlock(iBlockAccess, blockPos);
         }

         if (worldRenderer.isMultiTexture()) {
            worldRenderer.addVertexData(bakedQuad.getVertexDataSingle());
            worldRenderer.putSprite(bakedQuad.getSprite());
         } else {
            worldRenderer.addVertexData(bakedQuad.getVertexData());
         }

         worldRenderer.putBrightness4(n, n, n, n);
         int n4 = CustomColors.calculateNumber(bakedQuad, block, iBlockAccess, blockPos, renderEnv);
         if (bakedQuad.hasTintIndex() || n4 != -1) {
            int n5;
            if (n4 != -1) {
               n5 = n4;
            } else {
               n5 = block.colorMultiplier(iBlockAccess, blockPos, bakedQuad.getTintIndex());
            }

            if (EntityRenderer.anaglyphEnable) {
               n5 = TextureUtil.anaglyphColor(n5);
            }

            float f = (n5 >> 16 & 0xFF) / 255.0F;
            float f2 = (n5 >> 8 & 0xFF) / 255.0F;
            float f3 = (n5 & 0xFF) / 255.0F;
            worldRenderer.putColorMultiplier(f, f2, f3, 4);
            worldRenderer.putColorMultiplier(f, f2, f3, 3);
            worldRenderer.putColorMultiplier(f, f2, f3, 2);
            worldRenderer.putColorMultiplier(f, f2, f3, 1);
         }

         worldRenderer.putPosition(d, d2, d3);
      }
   }

   public BlockModelRenderer() {
      if (Reflector.reflectorField13.isActive()) {
         Reflector.checkReflectorField(Reflector.reflectorField13, Boolean.FALSE);
      }
   }

   public boolean checkIBlockAccess2(IBlockAccess iBlockAccess, IBakedModel iBakedModel, Block block, BlockPos blockPos, WorldRenderer worldRenderer, boolean flag) {
      return this.checkIBlockAccess(iBlockAccess, iBakedModel, block, iBlockAccess.getBlockState(blockPos), blockPos, worldRenderer, flag);
   }

   public static void updateAoLightValue() {
      aoLightValueOpaque = 1.0F - Config.getAmbientOcclusionLevel() * 0.8F;
   }

   public static class AmbientOcclusionFace {
      private final int[] vertexBrightness;
      private final float[] vertexColorMultiplier = new float[4];

      public AmbientOcclusionFace() {
         this.vertexBrightness = new int[4];
      }

      private int getAoBrightness(int n, int n2, int n3, int n4) {
         if (n == 0) {
            n = n4;
         }

         if (n2 == 0) {
            n2 = n4;
         }

         if (n3 == 0) {
            n3 = n4;
         }

         return n + n2 + n3 + n4 >> 2 & 16711935;
      }

      private int getVertexBrightness(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4) {
         int n5 = (int)((n >> 16 & 0xFF) * f + (n2 >> 16 & 0xFF) * f2 + (n3 >> 16 & 0xFF) * f3 + (n4 >> 16 & 0xFF) * f4) & 0xFF;
         int n6 = (int)((n & 0xFF) * f + (n2 & 0xFF) * f2 + (n3 & 0xFF) * f3 + (n4 & 0xFF) * f4) & 0xFF;
         return n5 << 16 | n6;
      }

      public void updateVertexBrightness(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, float[] fArray, BitSet bitSet) {
         BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(enumFacing) : blockPos;
         BlockModelRenderer.EnumNeighborInfo enumNeighborInfo = BlockModelRenderer.EnumNeighborInfo.getNeighbourInfo(enumFacing);
         BlockPos blockPos3 = blockPos2.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[0]);
         BlockPos blockPos4 = blockPos2.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[1]);
         BlockPos blockPos5 = blockPos2.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[2]);
         BlockPos blockPos6 = blockPos2.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[3]);
         int n = block.getMixedBrightnessForBlock(iBlockAccess, blockPos3);
         int n2 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos4);
         int n3 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos5);
         int n4 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos6);
         float f = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos3).getBlock().getAmbientOcclusionLightValue());
         float f2 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos4).getBlock().getAmbientOcclusionLightValue());
         float f3 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos5).getBlock().getAmbientOcclusionLightValue());
         float f4 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos6).getBlock().getAmbientOcclusionLightValue());
         boolean translucent = iBlockAccess.getBlockState(blockPos3.offset(enumFacing)).getBlock().isTranslucent();
         boolean flag2 = iBlockAccess.getBlockState(blockPos4.offset(enumFacing)).getBlock().isTranslucent();
         boolean flag3 = iBlockAccess.getBlockState(blockPos5.offset(enumFacing)).getBlock().isTranslucent();
         boolean flag = iBlockAccess.getBlockState(blockPos6.offset(enumFacing)).getBlock().isTranslucent();
         float f5;
         int n5;
         if (!flag3 && !translucent) {
            f5 = f;
            n5 = n;
         } else {
            BlockPos blockPos7 = blockPos3.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[2]);
            f5 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos7).getBlock().getAmbientOcclusionLightValue());
            n5 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos7);
         }

         int n6;
         float f6;
         if (!flag && !translucent) {
            f6 = f;
            n6 = n;
         } else {
            BlockPos blockPos8 = blockPos3.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[3]);
            f6 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos8).getBlock().getAmbientOcclusionLightValue());
            n6 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos8);
         }

         int n7;
         float f7;
         if (!flag3 && !flag2) {
            f7 = f2;
            n7 = n2;
         } else {
            BlockPos blockPos9 = blockPos4.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[2]);
            f7 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos9).getBlock().getAmbientOcclusionLightValue());
            n7 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos9);
         }

         int n8;
         float f8;
         if (!flag && !flag2) {
            f8 = f2;
            n8 = n2;
         } else {
            BlockPos blockPos10 = blockPos4.offset(BlockModelRenderer.EnumNeighborInfo.neighborFacingsOf(enumNeighborInfo)[3]);
            f8 = BlockModelRenderer.fixAoLightValue(iBlockAccess.getBlockState(blockPos10).getBlock().getAmbientOcclusionLightValue());
            n8 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos10);
         }

         int n9 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos);
         if (bitSet.get(0) || !iBlockAccess.getBlockState(blockPos.offset(enumFacing)).getBlock().isOpaqueCube()) {
            n9 = block.getMixedBrightnessForBlock(iBlockAccess, blockPos.offset(enumFacing));
         }

         float f9 = bitSet.get(0)
            ? iBlockAccess.getBlockState(blockPos2).getBlock().getAmbientOcclusionLightValue()
            : iBlockAccess.getBlockState(blockPos).getBlock().getAmbientOcclusionLightValue();
         f9 = BlockModelRenderer.fixAoLightValue(f9);
         BlockModelRenderer.VertexTranslations vertexTranslations = BlockModelRenderer.VertexTranslations.getVertexTranslations(enumFacing);
         float f10 = (f4 + f + f6 + f9) * 0.25F;
         float f11 = (f3 + f + f5 + f9) * 0.25F;
         float f12 = (f3 + f2 + f7 + f9) * 0.25F;
         float f13 = (f4 + f2 + f8 + f9) * 0.25F;
         if (bitSet.get(1) && BlockModelRenderer.EnumNeighborInfo.useShapeOf(enumNeighborInfo)) {
            float f14 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[0])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[1])];
            float f15 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[2])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[3])];
            float f16 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[4])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[5])];
            float f17 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[6])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup0Of(enumNeighborInfo)[7])];
            float f18 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[0])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[1])];
            float f19 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[2])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[3])];
            float f20 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[4])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[5])];
            float f21 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[6])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup1Of(enumNeighborInfo)[7])];
            float f22 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[0])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[1])];
            float f23 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[2])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[3])];
            float f24 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[4])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[5])];
            float f25 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[6])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup2Of(enumNeighborInfo)[7])];
            float f26 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[0])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[1])];
            float f27 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[2])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[3])];
            float f28 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[4])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[5])];
            float f29 = fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[6])]
               * fArray[BlockModelRenderer.Orientation.boundsIndexOf(BlockModelRenderer.EnumNeighborInfo.orientationLookup3Of(enumNeighborInfo)[7])];
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex0IndexOf(vertexTranslations)] = f10 * f14
               + f11 * f15
               + f12 * f16
               + f13 * f17;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex1IndexOf(vertexTranslations)] = f10 * f18
               + f11 * f19
               + f12 * f20
               + f13 * f21;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex2IndexOf(vertexTranslations)] = f10 * f22
               + f11 * f23
               + f12 * f24
               + f13 * f25;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex3IndexOf(vertexTranslations)] = f10 * f26
               + f11 * f27
               + f12 * f28
               + f13 * f29;
            int n10 = this.getAoBrightness(n4, n, n6, n9);
            int n11 = this.getAoBrightness(n3, n, n5, n9);
            int n12 = this.getAoBrightness(n3, n2, n7, n9);
            int n13 = this.getAoBrightness(n4, n2, n8, n9);
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex0IndexOf(vertexTranslations)] = this.getVertexBrightness(
               n10, n11, n12, n13, f14, f15, f16, f17
            );
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex1IndexOf(vertexTranslations)] = this.getVertexBrightness(
               n10, n11, n12, n13, f18, f19, f20, f21
            );
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex2IndexOf(vertexTranslations)] = this.getVertexBrightness(
               n10, n11, n12, n13, f22, f23, f24, f25
            );
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex3IndexOf(vertexTranslations)] = this.getVertexBrightness(
               n10, n11, n12, n13, f26, f27, f28, f29
            );
         } else {
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex0IndexOf(vertexTranslations)] = this.getAoBrightness(n4, n, n6, n9);
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex1IndexOf(vertexTranslations)] = this.getAoBrightness(n3, n, n5, n9);
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex2IndexOf(vertexTranslations)] = this.getAoBrightness(n3, n2, n7, n9);
            this.vertexBrightness[BlockModelRenderer.VertexTranslations.vertex3IndexOf(vertexTranslations)] = this.getAoBrightness(n4, n2, n8, n9);
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex0IndexOf(vertexTranslations)] = f10;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex1IndexOf(vertexTranslations)] = f11;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex2IndexOf(vertexTranslations)] = f12;
            this.vertexColorMultiplier[BlockModelRenderer.VertexTranslations.vertex3IndexOf(vertexTranslations)] = f13;
         }
      }

      public AmbientOcclusionFace(BlockModelRenderer blockModelRenderer) {
         this.vertexBrightness = new int[4];
      }
   }

   public static enum EnumNeighborInfo {
      DOWN(
         "DOWN",
         new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH},
         0.5F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.SOUTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.SOUTH
         }
      ),
      UP(
         "UP",
         new EnumFacing[]{EnumFacing.EAST, EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.SOUTH},
         1.0F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.SOUTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.SOUTH
         }
      ),
      NORTH(
         "NORTH",
         new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.EAST, EnumFacing.WEST},
         0.8F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_WEST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_EAST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_EAST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_WEST
         }
      ),
      SOUTH(
         "SOUTH",
         new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.DOWN, EnumFacing.UP},
         0.8F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.WEST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_WEST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.WEST,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.WEST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.EAST
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_EAST,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.EAST,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.EAST
         }
      ),
      WEST(
         "WEST",
         new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH},
         0.6F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.SOUTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.SOUTH
         }
      ),
      EAST(
         "EAST",
         new EnumFacing[]{EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH},
         0.6F,
         true,
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.SOUTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.FLIP_DOWN,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.DOWN,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.NORTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_NORTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.NORTH
         },
         new BlockModelRenderer.Orientation[]{
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.SOUTH,
            BlockModelRenderer.Orientation.FLIP_UP,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.FLIP_SOUTH,
            BlockModelRenderer.Orientation.UP,
            BlockModelRenderer.Orientation.SOUTH
         }
      );

      private static final BlockModelRenderer.EnumNeighborInfo[] $VALUES2 = new BlockModelRenderer.EnumNeighborInfo[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
      private static final BlockModelRenderer.EnumNeighborInfo[] VALUES = new BlockModelRenderer.EnumNeighborInfo[6];
      private final boolean useShape;
      private final BlockModelRenderer.Orientation[] orientationLookup2;
      private final EnumFacing[] neighborFacings;
      private final float shadeWeight;
      private final BlockModelRenderer.Orientation[] orientationLookup0;
      private final BlockModelRenderer.Orientation[] orientationLookup1;
      private final BlockModelRenderer.Orientation[] orientationLookup3;

      static {
         VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
         VALUES[EnumFacing.UP.getIndex()] = UP;
         VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
         VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
         VALUES[EnumFacing.WEST.getIndex()] = WEST;
         VALUES[EnumFacing.EAST.getIndex()] = EAST;
      }

      public static BlockModelRenderer.Orientation[] orientationLookup3Of(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.orientationLookup3;
      }

      private EnumNeighborInfo(
         String string,
         EnumFacing[] neighborFacings,
         float shadeWeight,
         boolean useShape,
         BlockModelRenderer.Orientation[] orientationLookup0,
         BlockModelRenderer.Orientation[] orientationLookup1,
         BlockModelRenderer.Orientation[] orientationLookup2,
         BlockModelRenderer.Orientation[] orientationLookup3
      ) {
         this.neighborFacings = neighborFacings;
         this.shadeWeight = shadeWeight;
         this.useShape = useShape;
         this.orientationLookup0 = orientationLookup0;
         this.orientationLookup1 = orientationLookup1;
         this.orientationLookup2 = orientationLookup2;
         this.orientationLookup3 = orientationLookup3;
      }

      public static boolean useShapeOf(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.useShape;
      }

      public static BlockModelRenderer.Orientation[] orientationLookup1Of(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.orientationLookup1;
      }

      public static EnumFacing[] neighborFacingsOf(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.neighborFacings;
      }

      public static BlockModelRenderer.Orientation[] orientationLookup2Of(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.orientationLookup2;
      }

      public static BlockModelRenderer.EnumNeighborInfo getNeighbourInfo(EnumFacing enumFacing) {
         return VALUES[enumFacing.getIndex()];
      }

      public static BlockModelRenderer.Orientation[] orientationLookup0Of(BlockModelRenderer.EnumNeighborInfo enumNeighborInfo) {
         return enumNeighborInfo.orientationLookup0;
      }
   }

   public static enum Orientation {
      DOWN("DOWN", EnumFacing.DOWN, false),
      UP("UP", EnumFacing.UP, false),
      NORTH("NORTH", EnumFacing.NORTH, false),
      SOUTH("SOUTH", EnumFacing.SOUTH, false),
      WEST("WEST", EnumFacing.WEST, false),
      EAST("EAST", EnumFacing.EAST, false),
      FLIP_DOWN("FLIP_DOWN", EnumFacing.DOWN, true),
      FLIP_UP("FLIP_UP", EnumFacing.UP, true),
      FLIP_NORTH("FLIP_NORTH", EnumFacing.NORTH, true),
      FLIP_SOUTH("FLIP_SOUTH", EnumFacing.SOUTH, true),
      FLIP_WEST("FLIP_WEST", EnumFacing.WEST, true),
      FLIP_EAST("FLIP_EAST", EnumFacing.EAST, true);

      private static final BlockModelRenderer.Orientation[] $VALUES2 = new BlockModelRenderer.Orientation[]{
         DOWN, UP, NORTH, SOUTH, WEST, EAST, FLIP_DOWN, FLIP_UP, FLIP_NORTH, FLIP_SOUTH, FLIP_WEST, FLIP_EAST
      };
      private final int boundsIndex;

      private Orientation(String string, EnumFacing enumFacing, boolean flag) {
         this.boundsIndex = enumFacing.getIndex() + (flag ? EnumFacing.values().length : 0);
      }

      public static int boundsIndexOf(BlockModelRenderer.Orientation orientation) {
         return orientation.boundsIndex;
      }
   }

   public static enum VertexTranslations {
      DOWN("DOWN", 0, 1, 2, 3),
      UP("UP", 2, 3, 0, 1),
      NORTH("NORTH", 3, 0, 1, 2),
      SOUTH("SOUTH", 0, 1, 2, 3),
      WEST("WEST", 3, 0, 1, 2),
      EAST("EAST", 1, 2, 3, 0);

      private static final BlockModelRenderer.VertexTranslations[] $VALUES2 = new BlockModelRenderer.VertexTranslations[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
      private static final BlockModelRenderer.VertexTranslations[] VALUES = new BlockModelRenderer.VertexTranslations[6];
      private final int vertex0Index;
      private final int vertex2Index;
      private final int vertex1Index;
      private final int vertex3Index;

      public static int vertex2IndexOf(BlockModelRenderer.VertexTranslations vertexTranslations) {
         return vertexTranslations.vertex2Index;
      }

      private VertexTranslations(String string, int vertex0Index, int vertex1Index, int vertex2Index, int vertex3Index) {
         this.vertex0Index = vertex0Index;
         this.vertex1Index = vertex1Index;
         this.vertex2Index = vertex2Index;
         this.vertex3Index = vertex3Index;
      }

      public static BlockModelRenderer.VertexTranslations getVertexTranslations(EnumFacing enumFacing) {
         return VALUES[enumFacing.getIndex()];
      }

      public static int vertex3IndexOf(BlockModelRenderer.VertexTranslations vertexTranslations) {
         return vertexTranslations.vertex3Index;
      }

      public static int vertex1IndexOf(BlockModelRenderer.VertexTranslations vertexTranslations) {
         return vertexTranslations.vertex1Index;
      }

      public static int vertex0IndexOf(BlockModelRenderer.VertexTranslations vertexTranslations) {
         return vertexTranslations.vertex0Index;
      }

      static {
         VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
         VALUES[EnumFacing.UP.getIndex()] = UP;
         VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
         VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
         VALUES[EnumFacing.WEST.getIndex()] = WEST;
         VALUES[EnumFacing.EAST.getIndex()] = EAST;
      }
   }
}
