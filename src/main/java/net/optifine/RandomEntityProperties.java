package net.optifine;

import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.entity.EntityLiving;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.config.ConnectedParser;
import net.optifine.config.RangeInt;
import net.optifine.config.RangeListInt;

public class RandomEntityProperties {
   public String name = null;
   public String basePath = null;
   public RandomEntityRule[] rules;
   public ResourceLocation[] resourceLocations = null;

   public boolean isValid(String string) {
      if (this.resourceLocations == null && this.rules == null) {
         Config.warn("No skins specified: " + string);
         return false;
      } else {
         if (this.rules != null) {
            for (int i = 0; i < this.rules.length; i++) {
               RandomEntityRule randomEntityRule = this.rules[i];
               if (!randomEntityRule.isValid(string)) {
                  return false;
               }
            }
         }

         if (this.resourceLocations != null) {
            for (int j = 0; j < this.resourceLocations.length; j++) {
               ResourceLocation resourceLocation = this.resourceLocations[j];
               if (!Config.hasResource(resourceLocation)) {
                  Config.warn("Texture not found: " + resourceLocation.getResourcePath());
                  return false;
               }
            }
         }

         return true;
      }
   }

   public RandomEntityProperties(String string, ResourceLocation[] resourceLocations) {
      this.rules = null;
      ConnectedParser connectedParser = new ConnectedParser("RandomMobs");
      this.name = connectedParser.parseName(string);
      this.basePath = connectedParser.parseBasePath(string);
      this.resourceLocations = resourceLocations;
   }

   public RandomEntityProperties(Properties properties, String string, ResourceLocation resourceLocation) {
      this.rules = null;
      ConnectedParser connectedParser = new ConnectedParser("RandomMobs");
      this.name = connectedParser.parseName(string);
      this.basePath = connectedParser.parseBasePath(string);
      this.rules = this.computeRandomEntityRuleArray(properties, resourceLocation, connectedParser);
   }

   private RandomEntityRule[] computeRandomEntityRuleArray(Properties properties, ResourceLocation resourceLocation, ConnectedParser connectedParser) {
      ArrayList arrayList = new ArrayList();
      int n = properties.size();

      for (int i = 0; i < n; i++) {
         int n2 = i + 1;
         String string = properties.getProperty("skins." + n2);
         if (string != null) {
            int[] nArray = connectedParser.parseIntList(string);
            int[] nArray2 = connectedParser.parseIntList(properties.getProperty("weights." + n2));
            BiomeGenBase[] biomeGenBaseArray = connectedParser.parseBiomes(properties.getProperty("biomes." + n2));
            RangeListInt rangeListInt = connectedParser.parseRangeListInt(properties.getProperty("heights." + n2));
            if (rangeListInt == null) {
               rangeListInt = this.computeRangeListInt(properties, n2);
            }

            RandomEntityRule randomEntityRule = new RandomEntityRule(resourceLocation, nArray, nArray2, biomeGenBaseArray, rangeListInt);
            arrayList.add(randomEntityRule);
         }
      }

      return (RandomEntityRule[])arrayList.toArray(new RandomEntityRule[arrayList.size()]);
   }

   private RangeListInt computeRangeListInt(Properties properties, int n) {
      String string = properties.getProperty("minHeight." + n);
      String string2 = properties.getProperty("maxHeight." + n);
      if (string == null && string2 == null) {
         return null;
      } else {
         int n2 = Config.parseInt(string, -1);
         if (n2 < 0) {
            Config.warn("Invalid minHeight: " + string);
            return null;
         } else {
            int n3 = 256;
            if (string2 != null) {
               n3 = Config.parseInt(string2, -1);
               if (n3 < 0) {
                  Config.warn("Invalid maxHeight: " + string2);
                  return null;
               }
            }

            if (n3 < 0) {
               Config.warn("Invalid minHeight, maxHeight: " + string + ", " + string2);
               return null;
            } else {
               RangeListInt rangeListInt = new RangeListInt();
               rangeListInt.addRange(new RangeInt(n2, n3));
               return rangeListInt;
            }
         }
      }
   }

   public ResourceLocation computeResourceLocation(ResourceLocation resourceLocation, EntityLiving entityLiving) {
      if (this.rules != null) {
         for (int i = 0; i < this.rules.length; i++) {
            RandomEntityRule randomEntityRule = this.rules[i];
            if (randomEntityRule.checkEntityLiving(entityLiving)) {
               return randomEntityRule.getTextureLocation(resourceLocation, entityLiving.intValue4);
            }
         }
      }

      if (this.resourceLocations != null) {
         int n = entityLiving.intValue4;
         int n2 = n % this.resourceLocations.length;
         return this.resourceLocations[n2];
      } else {
         return resourceLocation;
      }
   }
}
