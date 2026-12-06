package net.optifine;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IntegerCache;

public class DynamicLights {
   private static Map<Integer, DynamicLight> mapEntityLightLevels = new HashMap();
   private static long timeUpdateMs = 0L;
   private static final int CONSTANT_15 = 15;
   private static final int CONSTANT_8 = 8;
   private static final int LIGHT_LEVEL_BLAZE = 10;
   private static final int CONSTANT_82 = 8;
   private static final int LIGHT_LEVEL_MAGMA_CUBE_CORE = 13;
   private static final int CONSTANT_152 = 15;
   private static final double MAX_DIST = 7.5;
   private static final double MAX_DIST_SQ = 56.25;
   private static final int CONSTANT_83 = 8;

   public static int getCount() {
      synchronized (mapEntityLightLevels) {
         return mapEntityLightLevels.size();
      }
   }

   public static int getCombinedLight(Entity entity, int n) {
      double d = getLightLevel(entity);
      return getCombinedLight(d, n);
   }

   public static void removeLights(RenderGlobal renderGlobal) {
      synchronized (mapEntityLightLevels) {
         Collection collection = mapEntityLightLevels.values();
         Iterator iterator = collection.iterator();

         while (iterator.hasNext()) {
            DynamicLight dynamicLight = (DynamicLight)iterator.next();
            iterator.remove();
            dynamicLight.updateLitChunks(renderGlobal);
         }
      }
   }

   public static int getCombinedLight(BlockPos blockPos, int n) {
      double d = getLightLevel(blockPos);
      return getCombinedLight(d, n);
   }

   public static double getLightLevel(BlockPos blockPos) {
      double d = 0.0;
      synchronized (mapEntityLightLevels) {
         for (DynamicLight dynamicLight : mapEntityLightLevels.values()) {
            int lastLightLevel = dynamicLight.getLastLightLevel();
            if (lastLightLevel > 0) {
               double lastPosX = dynamicLight.getLastPosX();
               double lastPosY = dynamicLight.getLastPosY();
               double lastPosZ = dynamicLight.getLastPosZ();
               double d5 = blockPos.getX() - lastPosX;
               double d6 = blockPos.getY() - lastPosY;
               double d7 = blockPos.getZ() - lastPosZ;
               double d8 = d5 * d5 + d6 * d6 + d7 * d7;
               if (dynamicLight.isUnderwater() && !Config.isClearWater()) {
                  lastLightLevel = Config.limit(lastLightLevel - 2, 0, 15);
                  d8 *= 2.0;
               }

               if (d8 <= 56.25) {
                  double d9 = Math.sqrt(d8);
                  double d10 = 1.0 - d9 / 7.5;
                  double d11 = d10 * lastLightLevel;
                  if (d11 > d) {
                     d = d11;
                  }
               }
            }
         }
      }

      return Config.limit(d, 0.0, 15.0);
   }

   public static int getLightLevel(ItemStack itemStack) {
      if (itemStack == null) {
         return 0;
      } else {
         Item item = itemStack.getItem();
         if (item instanceof ItemBlock) {
            ItemBlock itemBlock = (ItemBlock)item;
            Block block = itemBlock.getBlock();
            if (block != null) {
               return block.getLightValue();
            }
         }

         return item == Items.lava_bucket
            ? Blocks.lava.getLightValue()
            : (
               item == Items.blaze_rod || item == Items.blaze_powder
                  ? 10
                  : (
                     item == Items.glowstone_dust
                        ? 8
                        : (
                           item == Items.prismarine_crystals
                              ? 8
                              : (item == Items.magma_cream ? 8 : (item == Items.nether_star ? Blocks.beacon.getLightValue() / 2 : 0))
                        )
                  )
            );
      }
   }

   public static int getCombinedLight(double d, int n) {
      if (d > 0.0) {
         int n2 = (int)(d * 16.0);
         int n3 = n & 0xFF;
         if (n2 > n3) {
            n &= -256;
            n |= n2;
         }
      }

      return n;
   }

   public static void update(RenderGlobal renderGlobal) {
      long l = System.currentTimeMillis();
      if (l >= timeUpdateMs + 50L) {
         timeUpdateMs = l;
         synchronized (mapEntityLightLevels) {
            updateMapDynamicLights(renderGlobal);
            if (mapEntityLightLevels.size() > 0) {
               for (DynamicLight dynamicLight : mapEntityLightLevels.values()) {
                  dynamicLight.update(renderGlobal);
               }
            }
         }
      }
   }

   private static void updateMapDynamicLights(RenderGlobal renderGlobal) {
      WorldClient world = renderGlobal.getWorld();
      if (world != null) {
         for (Entity entity : world.getLoadedEntityList()) {
            int n = getLightLevel(entity);
            if (n > 0) {
               Integer integer = IntegerCache.getInteger(entity.getEntityId());
               DynamicLight dynamicLight = (DynamicLight)mapEntityLightLevels.get(integer);
               if (dynamicLight == null) {
                  dynamicLight = new DynamicLight(entity);
                  mapEntityLightLevels.put(integer, dynamicLight);
               }
            } else {
               Integer integer2 = IntegerCache.getInteger(entity.getEntityId());
               DynamicLight dynamicLight2 = (DynamicLight)mapEntityLightLevels.remove(integer2);
               if (dynamicLight2 != null) {
                  dynamicLight2.updateLitChunks(renderGlobal);
               }
            }
         }
      }
   }

   public static int getLightLevel(Entity entity) {
      if (entity == Config.getMinecraft().getRenderViewEntity() && !Config.isDynamicHandLight()) {
         return 0;
      } else {
         if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            if (entityPlayer.isSpectator()) {
               return 0;
            }
         }

         if (entity.isBurning()) {
            return 15;
         } else if (entity instanceof EntityFireball) {
            return 15;
         } else if (entity instanceof EntityTNTPrimed) {
            return 15;
         } else if (entity instanceof EntityBlaze) {
            EntityBlaze entityBlaze = (EntityBlaze)entity;
            return entityBlaze.isCharged() ? 15 : 10;
         } else if (entity instanceof EntityMagmaCube) {
            EntityMagmaCube entityMagmaCube = (EntityMagmaCube)entity;
            return entityMagmaCube.squishFactor > 0.6 ? 13 : 8;
         } else {
            if (entity instanceof EntityCreeper) {
               EntityCreeper entityCreeper = (EntityCreeper)entity;
               if (entityCreeper.getCreeperFlashIntensity(0.0F) > 0.001) {
                  return 15;
               }
            }

            if (entity instanceof EntityLivingBase) {
               EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
               ItemStack heldItem = entityLivingBase.getHeldItem();
               int n = getLightLevel(heldItem);
               ItemStack itemStack = entityLivingBase.getEquipmentInSlot(4);
               int n2 = getLightLevel(itemStack);
               return Math.max(n, n2);
            } else if (entity instanceof EntityItem) {
               EntityItem entityItem = (EntityItem)entity;
               ItemStack itemStack3 = getItemStack(entityItem);
               return getLightLevel(itemStack3);
            } else {
               return 0;
            }
         }
      }
   }

   public static void entityAdded(Entity entity, RenderGlobal renderGlobal) {
   }

   public static void entityRemoved(Entity entity, RenderGlobal renderGlobal) {
      synchronized (mapEntityLightLevels) {
         DynamicLight dynamicLight = (DynamicLight)mapEntityLightLevels.remove(IntegerCache.getInteger(entity.getEntityId()));
         if (dynamicLight != null) {
            dynamicLight.updateLitChunks(renderGlobal);
         }
      }
   }

   public static void clear() {
      synchronized (mapEntityLightLevels) {
         mapEntityLightLevels.clear();
      }
   }

   public static ItemStack getItemStack(EntityItem entityItem) {
      return entityItem.getDataWatcher().getWatchableObjectItemStack(10);
   }
}
