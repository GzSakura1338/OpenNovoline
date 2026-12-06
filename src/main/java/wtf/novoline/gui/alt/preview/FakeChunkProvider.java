package wtf.novoline.gui.alt.preview;

import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

public class FakeChunkProvider implements IChunkProvider {
   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public Chunk provideChunk(int n, int n2) {
      return null;
   }

   @Override
   public Chunk provideChunk(BlockPos blockPos) {
      return null;
   }

   @Override
   public void recreateStructures(Chunk chunk, int n, int n2) {
   }

   @Override
   public boolean canSave() {
      return false;
   }

   @Override
   public void saveExtraData() {
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   @Override
   public void populate(IChunkProvider iChunkProvider, int n, int n2) {
   }

   @Override
   public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
      return null;
   }

   @Override
   public String makeString() {
      return null;
   }

   @Override
   public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
      return null;
   }

   @Override
   public boolean saveChunks(boolean flag, IProgressUpdate iProgressUpdate) {
      return false;
   }

   @Override
   public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
      return false;
   }

   @Override
   public boolean chunkExists(int n, int n2) {
      return false;
   }
}
