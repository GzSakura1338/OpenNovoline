package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenScatteredFeature extends MapGenStructure {
   private static final List<BiomeGenBase> biomelist = Arrays.asList(
      BiomeGenBase.desert, BiomeGenBase.desertHills, BiomeGenBase.jungle, BiomeGenBase.jungleHills, BiomeGenBase.swampland
   );
   private int minDistanceBetweenScatteredFeatures;
   private int maxDistanceBetweenScatteredFeatures;
   private List<BiomeGenBase.SpawnListEntry> scatteredFeatureSpawnList = Lists.<BiomeGenBase.SpawnListEntry>newArrayList();

   public MapGenScatteredFeature() {
      this.maxDistanceBetweenScatteredFeatures = 32;
      this.minDistanceBetweenScatteredFeatures = 8;
      this.scatteredFeatureSpawnList.add(new BiomeGenBase.SpawnListEntry(EntityWitch.class, 1, 1, 1));
   }

   public MapGenScatteredFeature(Map<String, String> map) {
      this();

      for (Entry entry : map.entrySet()) {
         if (((String)entry.getKey()).equals("distance")) {
            this.maxDistanceBetweenScatteredFeatures = MathHelper.parseIntWithDefaultAndMax(
               (String)entry.getValue(), this.maxDistanceBetweenScatteredFeatures, this.minDistanceBetweenScatteredFeatures + 1
            );
         }
      }
   }

   @Override
   public StructureStart getStructureStart(int n, int n2) {
      return new MapGenScatteredFeature.Start(this.worldObj, this.rand, n, n2);
   }

   public boolean isSwampHut(BlockPos blockPos) {
      StructureStart structureStart = this.getStructureAt(blockPos);
      if (structureStart != null && structureStart instanceof MapGenScatteredFeature.Start && !structureStart.components.isEmpty()) {
         StructureComponent structureComponent = (StructureComponent)structureStart.components.getFirst();
         return structureComponent instanceof ComponentScatteredFeaturePieces$SwampHut;
      } else {
         return false;
      }
   }

   @Override
   public String getStructureName() {
      return "Temple";
   }

   @Override
   public boolean canSpawnStructureAtCoords(int n, int n2) {
      int n3 = n;
      int n4 = n2;
      if (n < 0) {
         n -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      if (n2 < 0) {
         n2 -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      int n5 = n / this.maxDistanceBetweenScatteredFeatures;
      int n6 = n2 / this.maxDistanceBetweenScatteredFeatures;
      Random random = this.worldObj.setRandomSeed(n5, n6, 14357617);
      n5 *= this.maxDistanceBetweenScatteredFeatures;
      n6 *= this.maxDistanceBetweenScatteredFeatures;
      n5 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      n6 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      if (n3 == n5 && n4 == n6) {
         BiomeGenBase biomeGenBase = this.worldObj.getWorldChunkManager().getBiomeGenerator(new BlockPos(n3 * 16 + 8, 0, n4 * 16 + 8));
         if (biomeGenBase == null) {
            return false;
         }

         for (BiomeGenBase biomeGenBase2 : biomelist) {
            if (biomeGenBase == biomeGenBase2) {
               return true;
            }
         }
      }

      return false;
   }

   public List<BiomeGenBase.SpawnListEntry> getScatteredFeatureSpawnList() {
      return this.scatteredFeatureSpawnList;
   }

   public static class Start extends StructureStart {
      public Start(World world, Random random, int chunkPosX, int chunkPosZ) {
         super(chunkPosX, chunkPosZ);
         BiomeGenBase biomeGenBase = world.getBiomeGenForCoords(new BlockPos(chunkPosX * 16 + 8, 0, chunkPosZ * 16 + 8));
         if (biomeGenBase == BiomeGenBase.jungle || biomeGenBase == BiomeGenBase.jungleHills) {
            ComponentScatteredFeaturePieces$JunglePyramid componentScatteredFeaturePieces$JunglePyramid = new ComponentScatteredFeaturePieces$JunglePyramid(random, chunkPosX * 16, chunkPosZ * 16);
            this.components.add(componentScatteredFeaturePieces$JunglePyramid);
         } else if (biomeGenBase == BiomeGenBase.swampland) {
            ComponentScatteredFeaturePieces$SwampHut componentScatteredFeaturePieces$SwampHut = new ComponentScatteredFeaturePieces$SwampHut(random, chunkPosX * 16, chunkPosZ * 16);
            this.components.add(componentScatteredFeaturePieces$SwampHut);
         } else if (biomeGenBase == BiomeGenBase.desert || biomeGenBase == BiomeGenBase.desertHills) {
            ComponentScatteredFeaturePieces$DesertPyramid componentScatteredFeaturePieces$DesertPyramid = new ComponentScatteredFeaturePieces$DesertPyramid(random, chunkPosX * 16, chunkPosZ * 16);
            this.components.add(componentScatteredFeaturePieces$DesertPyramid);
         }

         this.updateBoundingBox();
      }

      public Start() {
      }
   }
}
