package net.minecraft.world.chunk;

import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public interface IChunkProvider {
   boolean unloadQueuedChunks();

   Chunk provideChunk(BlockPos blockPos);

   BlockPos getStrongholdGen(World world, String string, BlockPos blockPos);

   List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos);

   Chunk provideChunk(int n, int n2);

   boolean saveChunks(boolean flag, IProgressUpdate iProgressUpdate);

   void saveExtraData();

   void recreateStructures(Chunk chunk, int n, int n2);

   int getLoadedChunkCount();

   boolean chunkExists(int n, int n2);

   boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2);

   void populate(IChunkProvider iChunkProvider, int n, int n2);

   String makeString();

   boolean canSave();
}
