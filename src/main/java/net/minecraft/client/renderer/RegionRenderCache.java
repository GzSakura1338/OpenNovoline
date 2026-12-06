package net.minecraft.client.renderer;

import java.util.ArrayDeque;
import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.optifine.DynamicLights;

public class RegionRenderCache extends ChunkCache {
   private static final IBlockState DEFAULT_STATE = Blocks.air.getDefaultState();
   private static ArrayDeque<int[]> cacheLights = new ArrayDeque();
   private static ArrayDeque<IBlockState[]> cacheStates = new ArrayDeque();
   private static int maxCacheSize = Config.limit(Runtime.getRuntime().availableProcessors(), 1, 32);
   private int[] combinedLights;
   private IBlockState[] blockStates;
   private final BlockPos position;

   @Override
   public TileEntity getTileEntity(BlockPos blockPos) {
      int n = (blockPos.getX() >> 4) - this.chunkX;
      int n2 = (blockPos.getZ() >> 4) - this.chunkZ;
      return this.chunkArray[n][n2].getTileEntity(blockPos, Chunk.EnumCreateEntityType.QUEUED);
   }

   private int getPositionIndex(BlockPos blockPos) {
      int n = blockPos.getX() - this.position.getX();
      int n2 = blockPos.getY() - this.position.getY();
      int n3 = blockPos.getZ() - this.position.getZ();
      return n * 400 + n3 * 20 + n2;
   }

   private IBlockState getBlockStateRaw(BlockPos blockPos) {
      if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
         int n = (blockPos.getX() >> 4) - this.chunkX;
         int n2 = (blockPos.getZ() >> 4) - this.chunkZ;
         return this.chunkArray[n][n2].getBlockState(blockPos);
      } else {
         return DEFAULT_STATE;
      }
   }

   public static void freeLights(int[] nArray) {
      synchronized (cacheLights) {
         if (cacheLights.size() < maxCacheSize) {
            cacheLights.add(nArray);
         }
      }
   }

   private static IBlockState[] allocateStates(int n) {
      synchronized (cacheStates) {
         IBlockState[] iBlockStateArray = (IBlockState[])cacheStates.pollLast();
         if (iBlockStateArray != null && iBlockStateArray.length >= n) {
            Arrays.fill(iBlockStateArray, null);
         } else {
            iBlockStateArray = new IBlockState[n];
         }

         return iBlockStateArray;
      }
   }

   public static void freeStates(IBlockState[] iBlockStateArray) {
      synchronized (cacheStates) {
         if (cacheStates.size() < maxCacheSize) {
            cacheStates.add(iBlockStateArray);
         }
      }
   }

   @Override
   public IBlockState getBlockState(BlockPos blockPos) {
      int n = this.getPositionIndex(blockPos);
      IBlockState iBlockState = this.blockStates[n];
      if (iBlockState == null) {
         iBlockState = this.getBlockStateRaw(blockPos);
         this.blockStates[n] = iBlockState;
      }

      return iBlockState;
   }

   @Override
   public int getCombinedLight(BlockPos blockPos, int n) {
      int n2 = this.getPositionIndex(blockPos);
      int n3 = this.combinedLights[n2];
      if (n3 == -1) {
         n3 = super.getCombinedLight(blockPos, n);
         if (Config.isDynamicLights() && !this.getBlockState(blockPos).getBlock().isOpaqueCube()) {
            n3 = DynamicLights.getCombinedLight(blockPos, n3);
         }

         this.combinedLights[n2] = n3;
      }

      return n3;
   }

   public void freeBuffers() {
      freeLights(this.combinedLights);
      freeStates(this.blockStates);
   }

   private static int[] allocateLights(int n) {
      synchronized (cacheLights) {
         int[] nArray = (int[])cacheLights.pollLast();
         if (nArray == null || nArray.length < n) {
            nArray = new int[n];
         }

         return nArray;
      }
   }

   public RegionRenderCache(World world, BlockPos blockPos, BlockPos blockPos2, int n) {
      super(world, blockPos, blockPos2, n);
      this.position = blockPos.subtract(new Vec3i(n, n, n));
      this.combinedLights = allocateLights(8000);
      Arrays.fill(this.combinedLights, -1);
      this.blockStates = allocateStates(8000);
   }
}
