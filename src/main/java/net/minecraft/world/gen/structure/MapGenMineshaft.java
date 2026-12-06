package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.MathHelper;

public class MapGenMineshaft extends MapGenStructure {
   private double chance = 0.004;

   @Override
   public StructureStart getStructureStart(int n, int n2) {
      return new StructureMineshaftStart(this.worldObj, this.rand, n, n2);
   }

   public MapGenMineshaft(Map<String, String> map) {
      for (Entry entry : map.entrySet()) {
         if (((String)entry.getKey()).equals("chance")) {
            this.chance = MathHelper.parseDoubleWithDefault((String)entry.getValue(), this.chance);
         }
      }
   }

   @Override
   public String getStructureName() {
      return "Mineshaft";
   }

   public MapGenMineshaft() {
   }

   @Override
   public boolean canSpawnStructureAtCoords(int n, int n2) {
      return this.rand.nextDouble() < this.chance && this.rand.nextInt(80) < Math.max(Math.abs(n), Math.abs(n2));
   }
}
