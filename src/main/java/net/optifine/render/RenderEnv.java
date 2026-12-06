package net.optifine.render;

import java.util.BitSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BreakingFour;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.optifine.BlockPosM;

public class RenderEnv {
   private static ThreadLocal threadLocal = new ThreadLocal();
   private BlockModelRenderer.AmbientOcclusionFace aoFace;
   private IBlockAccess iBlockAccess;
   private BlockPos blockPos;
   private boolean[] borderFlags;
   private int metadata;
   private BlockPosM colorizerBlockPosM;
   private int blockId = -1;
   private int breakingAnimation;
   private BitSet boundsFlags;
   private IBlockState blockState;
   private GameSettings gameSettings;
   private float[] quadBounds;

   public boolean isBreakingAnimation(List list) {
      if (this.breakingAnimation < 0 && list.size() > 0) {
         if (list.get(0) instanceof BreakingFour) {
            this.breakingAnimation = 1;
         } else {
            this.breakingAnimation = 0;
         }
      }

      return this.breakingAnimation == 1;
   }

   public BlockModelRenderer.AmbientOcclusionFace getAoFace() {
      return this.aoFace;
   }

   public int getBlockId() {
      if (this.blockId < 0) {
         if (this.blockState instanceof BlockStateBase) {
            BlockStateBase blockStateBase = (BlockStateBase)this.blockState;
            this.blockId = blockStateBase.getBlockId();
         } else {
            this.blockId = Block.getIdFromBlock(this.blockState.getBlock());
         }
      }

      return this.blockId;
   }

   public int getMetadata() {
      if (this.metadata < 0) {
         if (this.blockState instanceof BlockStateBase) {
            BlockStateBase blockStateBase = (BlockStateBase)this.blockState;
            this.metadata = blockStateBase.getMetadata();
         } else {
            this.metadata = this.blockState.getBlock().getMetaFromState(this.blockState);
         }
      }

      return this.metadata;
   }

   public boolean[] getBorderFlags() {
      if (this.borderFlags == null) {
         this.borderFlags = new boolean[4];
      }

      return this.borderFlags;
   }

   public static RenderEnv createRenderEnv(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos) {
      RenderEnv renderEnv = (RenderEnv)threadLocal.get();
      if (renderEnv == null) {
         renderEnv = new RenderEnv(iBlockAccess, iBlockState, blockPos);
         threadLocal.set(renderEnv);
         return renderEnv;
      } else {
         renderEnv.handleIBlockAccess(iBlockAccess, iBlockState, blockPos);
         return renderEnv;
      }
   }

   public IBlockState getBlockState() {
      return this.blockState;
   }

   public BlockPosM getColorizerBlockPosM() {
      if (this.colorizerBlockPosM == null) {
         this.colorizerBlockPosM = new BlockPosM(0, 0, 0);
      }

      return this.colorizerBlockPosM;
   }

   private void handleIBlockAccess(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos) {
      this.iBlockAccess = iBlockAccess;
      this.blockState = iBlockState;
      this.blockPos = blockPos;
      this.blockId = -1;
      this.metadata = -1;
      this.breakingAnimation = -1;
      this.boundsFlags.clear();
   }

   private RenderEnv(IBlockAccess iBlockAccess, IBlockState blockState, BlockPos blockPos) {
      this.metadata = -1;
      this.breakingAnimation = -1;
      this.quadBounds = new float[EnumFacing.VALUES.length * 2];
      this.boundsFlags = new BitSet(3);
      this.aoFace = new BlockModelRenderer.AmbientOcclusionFace();
      this.colorizerBlockPosM = null;
      this.borderFlags = null;
      this.iBlockAccess = iBlockAccess;
      this.blockState = blockState;
      this.blockPos = blockPos;
      this.gameSettings = Config.getGameSettings();
   }

   public BitSet getBoundsFlags() {
      return this.boundsFlags;
   }

   public float[] getQuadBounds() {
      return this.quadBounds;
   }

   public boolean isBreakingAnimation(BakedQuad bakedQuad) {
      if (this.breakingAnimation < 0) {
         if (bakedQuad instanceof BreakingFour) {
            this.breakingAnimation = 1;
         } else {
            this.breakingAnimation = 0;
         }
      }

      return this.breakingAnimation == 1;
   }

   public boolean isBreakingAnimation() {
      return this.breakingAnimation == 1;
   }
}
