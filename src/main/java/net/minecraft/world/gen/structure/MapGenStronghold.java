package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenStronghold extends MapGenStructure {
   private boolean ranBiomeCheck;
   private int spread;
   private List<BiomeGenBase> allowedBiomes;
   private double distance;
   private ChunkCoordIntPair[] structureCoords = new ChunkCoordIntPair[3];

   @Override
   public String getStructureName() {
      return "Stronghold";
   }

   public MapGenStronghold() {
      this.distance = 32.0;
      this.spread = 3;
      this.allowedBiomes = Lists.<BiomeGenBase>newArrayList();

      for (BiomeGenBase biomeGenBase : BiomeGenBase.getBiomeGenArray()) {
         if (biomeGenBase != null && biomeGenBase.minHeight > 0.0F) {
            this.allowedBiomes.add(biomeGenBase);
         }
      }
   }

   @Override
   public boolean canSpawnStructureAtCoords(int n, int n2) {
      if (!this.ranBiomeCheck) {
         Random random = new Random();
         random.setSeed(this.worldObj.getSeed());
         double d = random.nextDouble() * Math.PI * 2.0;
         int n3 = 1;

         for (int i = 0; i < this.structureCoords.length; i++) {
            double d2 = (1.25 * n3 + random.nextDouble()) * this.distance * n3;
            int n4 = (int)Math.round(MathHelper.calculateAmount2(d) * d2);
            int n5 = (int)Math.round(MathHelper.calculateAmount(d) * d2);
            BlockPos blockPos = this.worldObj.getWorldChunkManager().findBiomePosition((n4 << 4) + 8, (n5 << 4) + 8, 112, this.allowedBiomes, random);
            if (blockPos != null) {
               n4 = blockPos.getX() >> 4;
               n5 = blockPos.getZ() >> 4;
            }

            this.structureCoords[i] = new ChunkCoordIntPair(n4, n5);
            d += (Math.PI * 2) * n3 / this.spread;
            if (i == this.spread) {
               n3 += 2 + random.nextInt(5);
               this.spread = this.spread + 1 + random.nextInt(2);
            }
         }

         this.ranBiomeCheck = true;
      }

      for (ChunkCoordIntPair chunkCoordIntPair : this.structureCoords) {
         if (n == chunkCoordIntPair.chunkXPos && n2 == chunkCoordIntPair.chunkZPos) {
            return true;
         }
      }

      return false;
   }

   @Override
   public List<BlockPos> getCoordList() {
      ArrayList arrayList = Lists.newArrayList();

      for (ChunkCoordIntPair chunkCoordIntPair : this.structureCoords) {
         if (chunkCoordIntPair != null) {
            arrayList.add(chunkCoordIntPair.getCenterBlock(64));
         }
      }

      return arrayList;
   }

   @Override
   public StructureStart getStructureStart(int n, int n2) {
      MapGenStronghold.Start start = new MapGenStronghold.Start(this.worldObj, this.rand, n, n2);

      while (start.getComponents().isEmpty() || ((StructureStrongholdPieces.Stairs2)start.getComponents().get(0)).strongholdPortalRoom == null) {
         start = new MapGenStronghold.Start(this.worldObj, this.rand, n, n2);
      }

      return start;
   }

   public MapGenStronghold(Map<String, String> map) {
      this();

      for (Entry entry : map.entrySet()) {
         if (((String)entry.getKey()).equals("distance")) {
            this.distance = MathHelper.parseDoubleWithDefaultAndMax((String)entry.getValue(), this.distance, 1.0);
         } else if (((String)entry.getKey()).equals("count")) {
            this.structureCoords = new ChunkCoordIntPair[MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.structureCoords.length, 1)];
         } else if (((String)entry.getKey()).equals("spread")) {
            this.spread = MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.spread, 1);
         }
      }
   }

   public static class Start extends StructureStart {
      public Start() {
      }

      public Start(World world, Random random, int chunkPosX, int chunkPosZ) {
         super(chunkPosX, chunkPosZ);
         StructureStrongholdPieces.prepareStructurePieces();
         StructureStrongholdPieces.Stairs2 stairs2 = new StructureStrongholdPieces.Stairs2(random, (chunkPosX << 4) + 2, (chunkPosZ << 4) + 2);
         this.components.add(stairs2);
         stairs2.buildComponent(stairs2, this.components, random);
         List list = stairs2.pendingChildren;

         while (!list.isEmpty()) {
            int n = random.nextInt(list.size());
            StructureComponent structureComponent = (StructureComponent)list.remove(n);
            structureComponent.buildComponent(stairs2, this.components, random);
         }

         this.updateBoundingBox();
         this.markAvailableHeight(world, random, 10);
      }
   }
}
