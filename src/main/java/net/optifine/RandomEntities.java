package net.optifine;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class RandomEntities {
   private static final String[] DEPENDANT_SUFFIXES = new String[]{
      "_armor", "_eyes", "_exploding", "_shooting", "_fur", "_eyes", "_invulnerable", "_angry", "_tame", "_collar"
   };
   private static Map mapProperties = new HashMap();
   private static RenderGlobal renderGlobal = null;
   private static boolean active = false;
   private static Random random = new Random();
   private static boolean working = false;

   public static void update() {
      mapProperties.clear();
      if (Config.isRandomEntities()) {
         initialize();
      }
   }

   public static ResourceLocation getLocationIndexed(ResourceLocation resourceLocation, int n) {
      if (resourceLocation == null) {
         return null;
      } else {
         String resourcePath = resourceLocation.getResourcePath();
         int n2 = resourcePath.lastIndexOf(46);
         if (n2 < 0) {
            return null;
         } else {
            String string2 = resourcePath.substring(0, n2);
            String string = resourcePath.substring(n2);
            String string4 = string2 + n + string;
            return new ResourceLocation(resourceLocation.getResourceDomain(), string4);
         }
      }
   }

   private static RandomEntityProperties parseProperties(ResourceLocation resourceLocation, ResourceLocation resourceLocation2) {
      try {
         String resourcePath = resourceLocation.getResourcePath();
         Config.handleText("RandomMobs: " + resourceLocation2.getResourcePath() + ", variants: " + resourcePath);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            Config.warn("RandomMobs properties not found: " + resourcePath);
            return null;
         } else {
            Properties properties = new Properties();
            properties.load(inputStream);
            inputStream.close();
            RandomEntityProperties randomEntityProperties = new RandomEntityProperties(properties, resourcePath, resourceLocation2);
            return !randomEntityProperties.isValid(resourcePath) ? null : randomEntityProperties;
         }
      } catch (FileNotFoundException fileNotFoundException) {
         Config.warn("RandomMobs file not found: " + resourceLocation2.getResourcePath());
         return null;
      } catch (IOException ioException) {
         ioException.printStackTrace();
         return null;
      }
   }

   private static ResourceLocation createResourceLocation(ResourceLocation resourceLocation) {
      ResourceLocation resourceLocation2 = createResourceLocation2(resourceLocation);
      if (resourceLocation2 == null) {
         return null;
      } else {
         String resourceDomain = resourceLocation2.getResourceDomain();
         String resourcePath = resourceLocation2.getResourcePath();
         String string3 = resourcePath;
         if (resourcePath.endsWith(".png")) {
            string3 = resourcePath.substring(0, resourcePath.length() - ".png".length());
         }

         String string = string3 + ".properties";
         ResourceLocation resourceLocation3 = new ResourceLocation(resourceDomain, string);
         if (Config.hasResource(resourceLocation3)) {
            return resourceLocation3;
         } else {
            String string5 = getParentTexturePath(string3);
            if (string5 == null) {
               return null;
            } else {
               ResourceLocation resourceLocation4 = new ResourceLocation(resourceDomain, string5 + ".properties");
               return Config.hasResource(resourceLocation4) ? resourceLocation4 : null;
            }
         }
      }
   }

   private static RandomEntityProperties createRandomEntityProperties(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      RandomEntityProperties randomEntityProperties = (RandomEntityProperties)mapProperties.get(resourcePath);
      if (randomEntityProperties == null) {
         randomEntityProperties = createRandomEntityProperties2(resourceLocation);
         mapProperties.put(resourcePath, randomEntityProperties);
      }

      return randomEntityProperties;
   }

   public static ResourceLocation createResourceLocation2(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      if (!resourcePath.startsWith("textures/entity/")) {
         return null;
      } else {
         String string = "mcpatcher/mob/" + resourcePath.substring("textures/entity/".length());
         return new ResourceLocation(resourceLocation.getResourceDomain(), string);
      }
   }

   private static RandomEntityProperties createRandomEntityProperties2(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      ResourceLocation resourceLocation2 = createResourceLocation(resourceLocation);
      if (resourceLocation2 != null) {
         RandomEntityProperties randomEntityProperties = parseProperties(resourceLocation2, resourceLocation);
         if (randomEntityProperties != null) {
            return randomEntityProperties;
         }
      }

      ResourceLocation[] resourceLocationArray = createResourceLocationArray(resourceLocation);
      return new RandomEntityProperties(resourcePath, resourceLocationArray);
   }

   private static ResourceLocation[] createResourceLocationArray(ResourceLocation resourceLocation) {
      ArrayList arrayList = new ArrayList();
      arrayList.add(resourceLocation);
      ResourceLocation resourceLocation2 = createResourceLocation2(resourceLocation);
      if (resourceLocation2 == null) {
         return null;
      } else {
         for (int i = 1; i < arrayList.size() + 10; i++) {
            int n = i + 1;
            ResourceLocation resourceLocation3 = getLocationIndexed(resourceLocation2, n);
            if (Config.hasResource(resourceLocation3)) {
               arrayList.add(resourceLocation3);
            }
         }

         if (arrayList.size() <= 1) {
            return null;
         } else {
            ResourceLocation[] resourceLocationArray = (ResourceLocation[])arrayList.toArray(new ResourceLocation[arrayList.size()]);
            Config.handleText("RandomMobs: " + resourceLocation.getResourcePath() + ", variants: " + resourceLocationArray.length);
            return resourceLocationArray;
         }
      }
   }

   private static String getParentTexturePath(String string) {
      for (int i = 0; i < DEPENDANT_SUFFIXES.length; i++) {
         String string2 = DEPENDANT_SUFFIXES[i];
         if (string.endsWith(string2)) {
            return string.substring(0, string.length() - string2.length());
         }
      }

      return null;
   }

   private static void initialize() {
      renderGlobal = Config.getRenderGlobal();
      if (renderGlobal != null) {
         active = true;
         ArrayList arrayList = new ArrayList();
         arrayList.add("bat");
         arrayList.add("blaze");
         arrayList.add("cat/black");
         arrayList.add("cat/ocelot");
         arrayList.add("cat/red");
         arrayList.add("cat/siamese");
         arrayList.add("chicken");
         arrayList.add("cow/cow");
         arrayList.add("cow/mooshroom");
         arrayList.add("creeper/creeper");
         arrayList.add("enderman/enderman");
         arrayList.add("enderman/enderman_eyes");
         arrayList.add("ghast/ghast");
         arrayList.add("ghast/ghast_shooting");
         arrayList.add("iron_golem");
         arrayList.add("pig/pig");
         arrayList.add("sheep/sheep");
         arrayList.add("sheep/sheep_fur");
         arrayList.add("silverfish");
         arrayList.add("skeleton/skeleton");
         arrayList.add("skeleton/wither_skeleton");
         arrayList.add("slime/slime");
         arrayList.add("slime/magmacube");
         arrayList.add("snowman");
         arrayList.add("spider/cave_spider");
         arrayList.add("spider/spider");
         arrayList.add("spider_eyes");
         arrayList.add("squid");
         arrayList.add("villager/villager");
         arrayList.add("villager/butcher");
         arrayList.add("villager/farmer");
         arrayList.add("villager/librarian");
         arrayList.add("villager/priest");
         arrayList.add("villager/smith");
         arrayList.add("wither/wither");
         arrayList.add("wither/wither_armor");
         arrayList.add("wither/wither_invulnerable");
         arrayList.add("wolf/wolf");
         arrayList.add("wolf/wolf_angry");
         arrayList.add("wolf/wolf_collar");
         arrayList.add("wolf/wolf_tame");
         arrayList.add("zombie_pigman");
         arrayList.add("zombie/zombie");
         arrayList.add("zombie/zombie_villager");

         for (int i = 0; i < arrayList.size(); i++) {
            String string = (String)arrayList.get(i);
            String string2 = "textures/entity/" + string + ".png";
            ResourceLocation resourceLocation = new ResourceLocation(string2);
            if (!Config.hasResource(resourceLocation)) {
               Config.warn("Not found: " + resourceLocation);
            }

            createRandomEntityProperties(resourceLocation);
         }
      }
   }

   public static void entityLoaded(Entity entity, World world) {
      if (entity instanceof EntityLiving && world != null) {
         EntityLiving entityLiving = (EntityLiving)entity;
         entityLiving.blockPos = entityLiving.getPosition();
         entityLiving.biomeGenBase = world.getBiomeGenForCoords(entityLiving.blockPos);
         WorldServer worldServer = Config.createWorldServer();
         if (worldServer != null) {
            Entity entity2 = worldServer.getEntityByID(entity.getEntityId());
            if (entity2 instanceof EntityLiving) {
               EntityLiving entityLiving2 = (EntityLiving)entity2;
               UUID uuid = entityLiving2.getUUID();
               long leastSignificantBits = uuid.getLeastSignificantBits();
               int n = (int)(leastSignificantBits & 2147483647L);
               entityLiving.intValue4 = n;
            }
         }
      }
   }

   public static ResourceLocation getTextureLocation(ResourceLocation resourceLocation) {
      if (working) {
         return resourceLocation;
      } else {
         ResourceLocation resourceLocation2;
         try {
            working = true;
            if (!active) {
               initialize();
            }

            if (renderGlobal == null) {
               return resourceLocation;
            }

            Entity entity = renderGlobal.renderedEntity;
            if (!(entity instanceof EntityLiving)) {
               return resourceLocation;
            }

            EntityLiving entityLiving = (EntityLiving)entity;
            String resourcePath = resourceLocation.getResourcePath();
            if (!resourcePath.startsWith("textures/entity/")) {
               return resourceLocation;
            }

            RandomEntityProperties randomEntityProperties = createRandomEntityProperties(resourceLocation);
            if (randomEntityProperties != null) {
               return randomEntityProperties.computeResourceLocation(resourceLocation, entityLiving);
            }

            resourceLocation2 = resourceLocation;
         } finally {
            working = false;
         }

         return resourceLocation2;
      }
   }

   public static void worldChanged(World world, World world2) {
      if (world2 != null) {
         List loadedEntityList = world2.getLoadedEntityList();

         for (int i = 0; i < loadedEntityList.size(); i++) {
            Entity entity = (Entity)loadedEntityList.get(i);
            entityLoaded(entity, world2);
         }
      }
   }
}
