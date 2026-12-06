package net.optifine;

import net.minecraft.entity.EntityLiving;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.config.Matches;
import net.optifine.config.RangeListInt;
import net.optifine.util.MathUtils;

public class RandomEntityRule {
   public int[] sumWeights;
   private ResourceLocation baseResLoc = null;
   private ResourceLocation[] resourceLocations;
   private BiomeGenBase[] biomes;
   private int[] weights;
   private RangeListInt rangeListInt;
   private int[] textures = null;
   public int sumAllWeights;

   public ResourceLocation getTextureLocation(ResourceLocation resourceLocation, int n) {
      int n2 = 0;
      if (this.weights == null) {
         n2 = n % this.resourceLocations.length;
      } else {
         int n3 = n % this.sumAllWeights;

         for (int i = 0; i < this.sumWeights.length; i++) {
            if (this.sumWeights[i] > n3) {
               n2 = i;
               break;
            }
         }
      }

      return this.resourceLocations[n2];
   }

   public RandomEntityRule(ResourceLocation baseResLoc, int[] textures, int[] weights, BiomeGenBase[] biomes, RangeListInt rangeListInt) {
      this.resourceLocations = null;
      this.weights = null;
      this.biomes = null;
      this.rangeListInt = null;
      this.sumWeights = null;
      this.sumAllWeights = 1;
      this.baseResLoc = baseResLoc;
      this.textures = textures;
      this.weights = weights;
      this.biomes = biomes;
      this.rangeListInt = rangeListInt;
   }

   public boolean checkEntityLiving(EntityLiving entityLiving) {
      return !Matches.biome(entityLiving.biomeGenBase, this.biomes)
         ? false
         : (this.rangeListInt != null && entityLiving.blockPos != null ? this.rangeListInt.isInRange(entityLiving.blockPos.getY()) : true);
   }

   public boolean isValid(String string) {
      this.resourceLocations = new ResourceLocation[this.textures.length];
      ResourceLocation resourceLocation = RandomEntities.createResourceLocation2(this.baseResLoc);
      if (resourceLocation == null) {
         Config.warn("Invalid path: " + this.baseResLoc.getResourcePath());
         return false;
      } else {
         for (int i = 0; i < this.resourceLocations.length; i++) {
            int n = this.textures[i];
            if (n <= 1) {
               this.resourceLocations[i] = this.baseResLoc;
            } else {
               ResourceLocation resourceLocation2 = RandomEntities.getLocationIndexed(resourceLocation, n);
               if (resourceLocation2 == null) {
                  Config.warn("Invalid path: " + this.baseResLoc.getResourcePath());
                  return false;
               }

               if (!Config.hasResource(resourceLocation2)) {
                  Config.warn("Texture not found: " + resourceLocation2.getResourcePath());
                  return false;
               }

               this.resourceLocations[i] = resourceLocation2;
            }
         }

         if (this.weights != null) {
            if (this.weights.length > this.resourceLocations.length) {
               Config.warn("More weights defined than skins, trimming weights: " + string);
               int[] nArray = new int[this.resourceLocations.length];
               System.arraycopy(this.weights, 0, nArray, 0, nArray.length);
               this.weights = nArray;
            }

            if (this.weights.length < this.resourceLocations.length) {
               Config.warn("Less weights defined than skins, expanding weights: " + string);
               int[] nArray2 = new int[this.resourceLocations.length];
               System.arraycopy(this.weights, 0, nArray2, 0, this.weights.length);
               int n2 = MathUtils.getSum(this.weights);

               for (int j = this.weights.length; j < nArray2.length; j++) {
                  nArray2[j] = n2;
               }

               this.weights = nArray2;
            }

            this.sumWeights = new int[this.weights.length];
            int n3 = 0;

            for (int k = 0; k < this.weights.length; k++) {
               if (this.weights[k] < 0) {
                  Config.warn("Invalid weight: " + this.weights[k]);
                  return false;
               }

               n3 += this.weights[k];
               this.sumWeights[k] = n3;
            }

            this.sumAllWeights = n3;
            if (this.sumAllWeights <= 0) {
               Config.warn("Invalid sum of all weights: " + n3);
               this.sumAllWeights = 1;
            }
         }

         return true;
      }
   }
}
