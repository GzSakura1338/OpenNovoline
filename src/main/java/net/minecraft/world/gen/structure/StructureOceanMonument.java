package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class StructureOceanMonument extends MapGenStructure {
   public static final List<BiomeGenBase> MONUMENT_SPAWN_BIOMES = Arrays.asList(
      BiomeGenBase.ocean, BiomeGenBase.deepOcean, BiomeGenBase.river, BiomeGenBase.frozenOcean, BiomeGenBase.frozenRiver
   );
   private static final List<BiomeGenBase.SpawnListEntry> GUARDIAN_SPAWN_LIST = Lists.<BiomeGenBase.SpawnListEntry>newArrayList();
   private int separation;
   private int spacing = 32;

   @Override
   public boolean canSpawnStructureAtCoords(int n, int n2) {
      int n3 = n;
      int n4 = n2;
      if (n < 0) {
         n -= this.spacing - 1;
      }

      if (n2 < 0) {
         n2 -= this.spacing - 1;
      }

      int n5 = n / this.spacing;
      int n6 = n2 / this.spacing;
      Random random = this.worldObj.setRandomSeed(n5, n6, 10387313);
      n5 *= this.spacing;
      n6 *= this.spacing;
      n5 += (random.nextInt(this.spacing - this.separation) + random.nextInt(this.spacing - this.separation)) / 2;
      n6 += (random.nextInt(this.spacing - this.separation) + random.nextInt(this.spacing - this.separation)) / 2;
      if (n3 == n5 && n4 == n6) {
         return this.worldObj.getWorldChunkManager().getBiomeGenerator(new BlockPos(n3 * 16 + 8, 64, n4 * 16 + 8), (BiomeGenBase)null)
               != BiomeGenBase.deepOcean
            ? false
            : this.worldObj.getWorldChunkManager().areBiomesViable(n3 * 16 + 8, n4 * 16 + 8, 29, MONUMENT_SPAWN_BIOMES);
      } else {
         return false;
      }
   }

   public List<BiomeGenBase.SpawnListEntry> getScatteredFeatureSpawnList() {
      return GUARDIAN_SPAWN_LIST;
   }

   @Override
   public String getStructureName() {
      return "Monument";
   }

   static {
      GUARDIAN_SPAWN_LIST.add(new BiomeGenBase.SpawnListEntry(EntityGuardian.class, 1, 2, 4));
   }

   public StructureOceanMonument() {
      this.separation = 5;
   }

   public StructureOceanMonument(Map<String, String> map) {
      this();

      for (Entry entry : map.entrySet()) {
         if (((String)entry.getKey()).equals("spacing")) {
            this.spacing = MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.spacing, 1);
         } else if (((String)entry.getKey()).equals("separation")) {
            this.separation = MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.separation, 1);
         }
      }
   }

   @Override
   public StructureStart getStructureStart(int n, int n2) {
      return new StructureOceanMonument.StartMonument(this.worldObj, this.rand, n, n2);
   }

   public static class StartMonument extends StructureStart {
      private Set<ChunkCoordIntPair> processedChunks = Sets.<ChunkCoordIntPair>newHashSet();
      private boolean hasGenerated;

      @Override
      public boolean isValidForPostProcess(ChunkCoordIntPair chunkCoordIntPair) {
         return !this.processedChunks.contains(chunkCoordIntPair) && super.isValidForPostProcess(chunkCoordIntPair);
      }

      public StartMonument() {
      }

      private void create(World world, Random random, int n, int n2) {
         random.setSeed(world.getSeed());
         long l = random.nextLong();
         long l2 = random.nextLong();
         long l3 = n * l;
         long l4 = n2 * l2;
         random.setSeed(l3 ^ l4 ^ world.getSeed());
         int n3 = n * 16 + 8 - 29;
         int n4 = n2 * 16 + 8 - 29;
         EnumFacing enumFacing = EnumFacing.Plane.HORIZONTAL.random(random);
         this.components.add(new StructureOceanMonumentPieces$MonumentBuilding(random, n3, n4, enumFacing));
         this.updateBoundingBox();
         this.hasGenerated = true;
      }

      @Override
      public void setChunkProcessed(ChunkCoordIntPair chunkCoordIntPair) {
         super.setChunkProcessed(chunkCoordIntPair);
         this.processedChunks.add(chunkCoordIntPair);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbtTagCompound) {
         super.readFromNBT(nbtTagCompound);
         if (nbtTagCompound.hasKey("Processed", 9)) {
            NBTTagList nbtTagList = nbtTagCompound.getTagList("Processed", 10);

            for (int i = 0; i < nbtTagList.tagCount(); i++) {
               NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
               this.processedChunks.add(new ChunkCoordIntPair(nbtTagCompound2.getInteger("X"), nbtTagCompound2.getInteger("Z")));
            }
         }
      }

      @Override
      public void writeToNBT(NBTTagCompound nbtTagCompound) {
         super.writeToNBT(nbtTagCompound);
         NBTTagList nbtTagList = new NBTTagList();

         for (ChunkCoordIntPair chunkCoordIntPair : this.processedChunks) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setInteger("X", chunkCoordIntPair.chunkXPos);
            nbtTagCompound2.setInteger("Z", chunkCoordIntPair.chunkZPos);
            nbtTagList.appendTag(nbtTagCompound2);
         }

         nbtTagCompound.setTag("Processed", nbtTagList);
      }

      public StartMonument(World world, Random random, int chunkPosX, int chunkPosZ) {
         super(chunkPosX, chunkPosZ);
         this.create(world, random, chunkPosX, chunkPosZ);
      }

      @Override
      public void generateStructure(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (!this.hasGenerated) {
            this.components.clear();
            this.create(world, random, this.getChunkPosX(), this.getChunkPosZ());
         }

         super.generateStructure(world, random, structureBoundingBox);
      }
   }
}
