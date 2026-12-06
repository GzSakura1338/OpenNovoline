package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderDebug implements IChunkProvider {
   private static final List<IBlockState> blockStates = Lists.<IBlockState>newArrayList();
   private static final int gridWidth;
   private static final int gridHeight;
   private final World world;

   @Override
   public boolean saveChunks(boolean flag, IProgressUpdate iProgressUpdate) {
      return true;
   }

   public ChunkProviderDebug(World world) {
      this.world = world;
   }

   public static IBlockState getDebugBlockState(int n, int n2) {
      IBlockState iBlockState = null;
      if (n > 0 && n2 > 0 && n % 2 != 0 && n2 % 2 != 0) {
         n /= 2;
         n2 /= 2;
         if (n <= gridWidth && n2 <= gridHeight) {
            int n3 = MathHelper.abs_int(n * gridWidth + n2);
            if (n3 < blockStates.size()) {
               iBlockState = (IBlockState)blockStates.get(n3);
            }
         }
      }

      return iBlockState;
   }

   @Override
   public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
      return false;
   }

   @Override
   public Chunk provideChunk(int n, int n2) {
      ChunkPrimer chunkPrimer = new ChunkPrimer();

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            int n3 = n * 16 + i;
            int n4 = n2 * 16 + j;
            chunkPrimer.setBlockState(i, 60, j, Blocks.barrier.getDefaultState());
            IBlockState iBlockState = getDebugBlockState(n3, n4);
            if (iBlockState != null) {
               chunkPrimer.setBlockState(i, 70, j, iBlockState);
            }
         }
      }

      Chunk chunk = new Chunk(this.world, chunkPrimer, n, n2);
      chunk.generateSkylightMap();
      BiomeGenBase[] biomeGenBaseArray = this.world.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, n * 16, n2 * 16, 16, 16);
      byte[] biomeArray = chunk.getBiomeArray();

      for (int k = 0; k < biomeArray.length; k++) {
         biomeArray[k] = (byte)biomeGenBaseArray[k].biomeID;
      }

      chunk.generateSkylightMap();
      return chunk;
   }

   @Override
   public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
      BiomeGenBase biomeGenBase = this.world.getBiomeGenForCoords(blockPos);
      return biomeGenBase.getSpawnableList(enumCreatureType);
   }

   @Override
   public String makeString() {
      return "DebugLevelSource";
   }

   @Override
   public boolean canSave() {
      return true;
   }

   @Override
   public void saveExtraData() {
   }

   @Override
   public boolean chunkExists(int n, int n2) {
      return true;
   }

   @Override
   public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
      return null;
   }

   @Override
   public Chunk provideChunk(BlockPos blockPos) {
      return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   static {
      for (Block block : Block.blockRegistry) {
         blockStates.addAll(block.getBlockState().getValidStates());
      }

      gridWidth = MathHelper.ceiling_float_int((float)Math.sqrt(blockStates.size()));
      gridHeight = MathHelper.ceiling_float_int((float)blockStates.size() / gridWidth);
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public void populate(IChunkProvider iChunkProvider, int n, int n2) {
   }

   @Override
   public void recreateStructures(Chunk chunk, int n, int n2) {
   }
}
