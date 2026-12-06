package net.minecraft.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldType;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.SVertexBuilder;
import net.optifine.shaders.Shaders;

public class BlockRendererDispatcher implements IResourceManagerReloadListener {
   private final GameSettings gameSettings;
   private final BlockFluidRenderer fluidRenderer;
   private final BlockModelRenderer blockModelRenderer = new BlockModelRenderer();
   private BlockModelShapes blockModelShapes;
   private final ChestRenderer chestRenderer = new ChestRenderer();

   public boolean isRenderTypeChest(Block block, int n) {
      if (block == null) {
         return false;
      } else {
         int renderType = block.getRenderType();
         return renderType != 3 && renderType == 2;
      }
   }

   public void renderBlockDamage(IBlockState iBlockState, BlockPos blockPos, TextureAtlasSprite textureAtlasSprite, IBlockAccess iBlockAccess) {
      Block block = iBlockState.getBlock();
      int renderType = block.getRenderType();
      if (renderType == 3) {
         iBlockState = block.getActualState(iBlockState, iBlockAccess, blockPos);
         IBakedModel iBakedModel = this.blockModelShapes.getModelForState(iBlockState);
         if (Reflector.reflectorClass24.checkObject(iBakedModel)) {
            IBlockState iBlockState2 = (IBlockState)Reflector.createObject4(block, Reflector.reflectorMethod24, iBlockState, iBlockAccess, blockPos);

            for (EnumWorldBlockLayer enumWorldBlockLayer : EnumWorldBlockLayer.values()) {
               if (Reflector.checkObject(block, Reflector.reflectorMethod21, enumWorldBlockLayer)) {
                  Reflector.handleReflectorMethod(Reflector.reflectorMethod72, enumWorldBlockLayer);
                  IBakedModel iBakedModel2 = (IBakedModel)Reflector.createObject4(iBakedModel, Reflector.reflectorClass34, iBlockState2);
                  IBakedModel iBakedModel3 = new SimpleBakedModel.Builder(iBakedModel2, textureAtlasSprite).makeBakedModel();
                  this.blockModelRenderer.renderModel(iBlockAccess, iBakedModel3, iBlockState, blockPos, Tessellator.getInstance().getWorldRenderer());
               }
            }

            return;
         }

         IBakedModel iBakedModel4 = new SimpleBakedModel.Builder(iBakedModel, textureAtlasSprite).makeBakedModel();
         this.blockModelRenderer.renderModel(iBlockAccess, iBakedModel4, iBlockState, blockPos, Tessellator.getInstance().getWorldRenderer());
      }
   }

   public boolean renderBlock(IBlockState iBlockState, BlockPos blockPos, IBlockAccess iBlockAccess, WorldRenderer worldRenderer) {
      try {
         int renderType = iBlockState.getBlock().getRenderType();
         if (renderType == -1) {
            return false;
         } else {
            switch (renderType) {
               case 1:
                  if (Shaders.shaderPackLoaded) {
                     SVertexBuilder.pushEntity(iBlockState, blockPos, iBlockAccess, worldRenderer);
                  }

                  boolean flag = this.fluidRenderer.renderFluid(iBlockAccess, iBlockState, blockPos, worldRenderer);
                  if (Shaders.shaderPackLoaded) {
                     worldRenderer.sVertexBuilder.popEntity();
                  }

                  return flag;
               case 2:
                  return false;
               case 3:
                  IBakedModel iBakedModel = this.getModelFromBlockState(iBlockState, iBlockAccess, blockPos);
                  if (Shaders.shaderPackLoaded) {
                     SVertexBuilder.pushEntity(iBlockState, blockPos, iBlockAccess, worldRenderer);
                  }

                  boolean flag2 = this.blockModelRenderer.renderModel(iBlockAccess, iBakedModel, iBlockState, blockPos, worldRenderer);
                  if (Shaders.shaderPackLoaded) {
                     worldRenderer.sVertexBuilder.popEntity();
                  }

                  return flag2;
               default:
                  return false;
            }
         }
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Tesselating block in world");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Block being tesselated");
         CrashReportCategory.addBlockInfo(crashReportCategory, blockPos, iBlockState.getBlock(), iBlockState.getBlock().getMetaFromState(iBlockState));
         throw new ReportedException(crashReport);
      }
   }

   public BlockRendererDispatcher(BlockModelShapes blockModelShapes, GameSettings gameSettings) {
      this.fluidRenderer = new BlockFluidRenderer();
      this.blockModelShapes = blockModelShapes;
      this.gameSettings = gameSettings;
   }

   private IBakedModel getBakedModel(IBlockState iBlockState, BlockPos blockPos) {
      IBakedModel iBakedModel = this.blockModelShapes.getModelForState(iBlockState);
      if (blockPos != null && this.gameSettings.allowBlockAlternatives && iBakedModel instanceof WeightedBakedModel) {
         iBakedModel = ((WeightedBakedModel)iBakedModel).getAlternativeModel(MathHelper.getPositionRandom(blockPos));
      }

      return iBakedModel;
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      this.fluidRenderer.initAtlasSprites();
   }

   public void renderBlockBrightness(IBlockState iBlockState, float f) {
      int renderType = iBlockState.getBlock().getRenderType();
      if (renderType != -1) {
         switch (renderType) {
            case 1:
            default:
               break;
            case 2:
               this.chestRenderer.renderChestBrightness(iBlockState.getBlock(), f);
               break;
            case 3:
               IBakedModel iBakedModel = this.getBakedModel(iBlockState, null);
               this.blockModelRenderer.handleIBakedModel(iBakedModel, iBlockState, f);
         }
      }
   }

   public IBakedModel getModelFromBlockState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      Block block = iBlockState.getBlock();
      if (iBlockAccess.getWorldType() != WorldType.DEBUG_WORLD) {
         try {
            iBlockState = block.getActualState(iBlockState, iBlockAccess, blockPos);
         } catch (Exception exception) {
         }
      }

      IBakedModel iBakedModel = this.blockModelShapes.getModelForState(iBlockState);
      if (blockPos != null && this.gameSettings.allowBlockAlternatives && iBakedModel instanceof WeightedBakedModel) {
         iBakedModel = ((WeightedBakedModel)iBakedModel).getAlternativeModel(MathHelper.getPositionRandom(blockPos));
      }

      if (Reflector.reflectorClass24.checkObject(iBakedModel)) {
         IBlockState iBlockState2 = (IBlockState)Reflector.createObject4(block, Reflector.reflectorMethod24, iBlockState, iBlockAccess, blockPos);
         iBakedModel = (IBakedModel)Reflector.createObject4(iBakedModel, Reflector.reflectorClass34, iBlockState2);
      }

      return iBakedModel;
   }

   public BlockModelRenderer getBlockModelRenderer() {
      return this.blockModelRenderer;
   }

   public BlockModelShapes getBlockModelShapes() {
      return this.blockModelShapes;
   }
}
