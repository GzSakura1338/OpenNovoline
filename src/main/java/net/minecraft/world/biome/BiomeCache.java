package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.util.LongHashMap;

public class BiomeCache {
   private List<BiomeCache.Block> cache;
   private final WorldChunkManager chunkManager;
   private long lastCleanupTime;
   private LongHashMap cacheMap = new LongHashMap();

   public BiomeGenBase[] getCachedBiomes(int n, int n2) {
      return this.getBiomeCacheBlock(n, n2).biomes;
   }

   public static WorldChunkManager chunkManagerOf(BiomeCache biomeCache) {
      return biomeCache.chunkManager;
   }

   public BiomeCache(WorldChunkManager chunkManager) {
      this.cache = Lists.<BiomeCache.Block>newArrayList();
      this.chunkManager = chunkManager;
   }

   public BiomeGenBase getBiomeAt(int n, int n2, BiomeGenBase biomeGenBase) {
      BiomeGenBase biomeGenBase2 = this.getBiomeCacheBlock(n, n2).getBiomeGenAt(n, n2);
      return biomeGenBase2 == null ? biomeGenBase : biomeGenBase2;
   }

   public void cleanupCache() {
      long l = System.currentTimeMillis();
      long l2 = l - this.lastCleanupTime;
      if (l2 > 7500L || l2 < 0L) {
         this.lastCleanupTime = l;

         for (int i = 0; i < this.cache.size(); i++) {
            BiomeCache.Block block = (BiomeCache.Block)this.cache.get(i);
            long l3 = l - block.lastAccessTime;
            if (l3 > 30000L || l3 < 0L) {
               this.cache.remove(i--);
               long l4 = block.xPosition & 4294967295L | (block.zPosition & 4294967295L) << 32;
               this.cacheMap.remove(l4);
            }
         }
      }
   }

   public BiomeCache.Block getBiomeCacheBlock(int n, int n2) {
      n >>= 4;
      n2 >>= 4;
      long l = n & 4294967295L | (n2 & 4294967295L) << 32;
      BiomeCache.Block block = (BiomeCache.Block)this.cacheMap.getValueByKey(l);
      if (block == null) {
         block = new BiomeCache.Block(n, n2);
         this.cacheMap.add(l, block);
         this.cache.add(block);
      }

      block.lastAccessTime = System.currentTimeMillis();
      return block;
   }

   public class Block {
      public float[] rainfallValues = new float[256];
      public BiomeGenBase[] biomes = new BiomeGenBase[256];
      public int zPosition;
      public long lastAccessTime;
      public int xPosition;

      public Block(int n, int n2) {
         this.xPosition = n;
         this.zPosition = n2;
         BiomeCache.chunkManagerOf(BiomeCache.this).getRainfall(this.rainfallValues, n << 4, n2 << 4, 16, 16);
         BiomeCache.chunkManagerOf(BiomeCache.this).getBiomeGenAt(this.biomes, n << 4, n2 << 4, 16, 16, false);
      }

      public BiomeGenBase getBiomeGenAt(int n, int n2) {
         return this.biomes[n & 15 | (n2 & 15) << 4];
      }
   }
}
