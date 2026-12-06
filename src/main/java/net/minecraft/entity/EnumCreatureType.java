package net.minecraft.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.passive.IAnimals;

public enum EnumCreatureType {
   MONSTER(IMob.class, 70, Material.air, false, false),
   CREATURE(EntityAnimal.class, 10, Material.air, true, true),
   AMBIENT(EntityAmbientCreature.class, 15, Material.air, true, false),
   WATER_CREATURE(EntityWaterMob.class, 5, Material.water, true, false);

   private final boolean isAnimal;
   private final int maxNumberOfCreature;
   private final boolean isPeacefulCreature;
   private final Material creatureMaterial;
   private final Class<? extends IAnimals> creatureClass;

   public boolean getAnimal() {
      return this.isAnimal;
   }

   public boolean getPeacefulCreature() {
      return this.isPeacefulCreature;
   }

   public Class<? extends IAnimals> getCreatureClass() {
      return this.creatureClass;
   }

   private EnumCreatureType(Class<? extends IAnimals> creatureClass, int maxNumberOfCreature, Material creatureMaterial, boolean isPeacefulCreature, boolean isAnimal) {
      this.creatureClass = creatureClass;
      this.maxNumberOfCreature = maxNumberOfCreature;
      this.creatureMaterial = creatureMaterial;
      this.isPeacefulCreature = isPeacefulCreature;
      this.isAnimal = isAnimal;
   }

   public int getMaxNumberOfCreature() {
      return this.maxNumberOfCreature;
   }
}
