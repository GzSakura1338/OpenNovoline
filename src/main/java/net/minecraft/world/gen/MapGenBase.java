package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class MapGenBase {
   public Random rand;
   public int range = 8;
   public World worldObj;

   public void recursiveGenerate(World world, int n, int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
   }

   public MapGenBase() {
      this.rand = new Random();
   }

   public void generate(IChunkProvider iChunkProvider, World world, int n, int n2, ChunkPrimer chunkPrimer) {
      int n3 = this.range;
      this.worldObj = world;
      this.rand.setSeed(world.getSeed());
      long l = this.rand.nextLong();
      long l2 = this.rand.nextLong();

      for (int i = n - n3; i <= n + n3; i++) {
         for (int j = n2 - n3; j <= n2 + n3; j++) {
            long l3 = i * l;
            long l4 = j * l2;
            this.rand.setSeed(l3 ^ l4 ^ world.getSeed());
            this.recursiveGenerate(world, i, j, n, n2, chunkPrimer);
         }
      }
   }
}
