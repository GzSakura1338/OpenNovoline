package net.minecraft.world.gen.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenVillage extends MapGenStructure {
   public static final List<BiomeGenBase> villageSpawnBiomes = Arrays.asList(BiomeGenBase.plains, BiomeGenBase.desert, BiomeGenBase.savanna);
   private int size;
   private int distance = 32;
   private int minDistance = 8;

   public MapGenVillage(Map<String, String> map) {
      this();

      for (Entry entry : map.entrySet()) {
         if (((String)entry.getKey()).equals("size")) {
            this.size = MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.size, 0);
         } else if (((String)entry.getKey()).equals("distance")) {
            this.distance = MathHelper.parseIntWithDefaultAndMax((String)entry.getValue(), this.distance, this.minDistance + 1);
         }
      }
   }

   @Override
   public StructureStart getStructureStart(int n, int n2) {
      return new MapGenVillage.Start(this.worldObj, this.rand, n, n2, this.size);
   }

   @Override
   public boolean canSpawnStructureAtCoords(int n, int n2) {
      int n3 = n;
      int n4 = n2;
      if (n < 0) {
         n -= this.distance - 1;
      }

      if (n2 < 0) {
         n2 -= this.distance - 1;
      }

      int n5 = n / this.distance;
      int n6 = n2 / this.distance;
      Random random = this.worldObj.setRandomSeed(n5, n6, 10387312);
      n5 *= this.distance;
      n6 *= this.distance;
      n5 += random.nextInt(this.distance - this.minDistance);
      n6 += random.nextInt(this.distance - this.minDistance);
      return n3 == n5 && n4 == n6 ? this.worldObj.getWorldChunkManager().areBiomesViable(n3 * 16 + 8, n4 * 16 + 8, 0, villageSpawnBiomes) : false;
   }

   public MapGenVillage() {
   }

   @Override
   public String getStructureName() {
      return "Village";
   }

   public static class Start extends StructureStart {
      private boolean hasMoreThanTwoComponents;

      public Start(World world, Random random, int chunkPosX, int chunkPosZ, int n3) {
         super(chunkPosX, chunkPosZ);
         List list = StructureVillagePieces.getStructureVillageWeightedPieceList(random, n3);
         StructureVillagePieces.Start start = new StructureVillagePieces.Start(world.getWorldChunkManager(), random, (chunkPosX << 4) + 2, (chunkPosZ << 4) + 2, list, n3);
         this.components.add(start);
         start.buildComponent(start, this.components, random);
         List list2 = start.villageRoads;
         List list3 = start.villageComponents;

         while (!list2.isEmpty() || !list3.isEmpty()) {
            if (list2.isEmpty()) {
               int n4 = random.nextInt(list3.size());
               StructureComponent structureComponent = (StructureComponent)list3.remove(n4);
               structureComponent.buildComponent(start, this.components, random);
            } else {
               int n5 = random.nextInt(list2.size());
               StructureComponent structureComponent2 = (StructureComponent)list2.remove(n5);
               structureComponent2.buildComponent(start, this.components, random);
            }
         }

         this.updateBoundingBox();
         int n = 0;

         for (StructureComponent structureComponent3 : this.components) {
            if (!(structureComponent3 instanceof StructureVillagePieces.Road)) {
               n++;
            }
         }

         this.hasMoreThanTwoComponents = n > 2;
      }

      @Override
      public void readFromNBT(NBTTagCompound nbtTagCompound) {
         super.readFromNBT(nbtTagCompound);
         this.hasMoreThanTwoComponents = nbtTagCompound.getBoolean("Valid");
      }

      @Override
      public boolean isSizeableStructure() {
         return this.hasMoreThanTwoComponents;
      }

      @Override
      public void writeToNBT(NBTTagCompound nbtTagCompound) {
         super.writeToNBT(nbtTagCompound);
         nbtTagCompound.setBoolean("Valid", this.hasMoreThanTwoComponents);
      }

      public Start() {
      }
   }
}
