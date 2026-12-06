package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;

public class ItemMap extends ItemMapBase {
   public MapData getMapData(ItemStack itemStack, World world) {
      String string = "map_" + itemStack.getMetadata();
      MapData mapData = (MapData)world.loadItemData(MapData.class, string);
      if (mapData == null && !world.isRemote) {
         itemStack.setItemDamage(world.getUniqueDataId("map"));
         string = "map_" + itemStack.getMetadata();
         mapData = new MapData(string);
         mapData.scale = 3;
         mapData.calculateMapCenter(world.getWorldInfo().getSpawnX(), world.getWorldInfo().getSpawnZ(), mapData.scale);
         mapData.dimension = (byte)world.provider.getDimensionId();
         mapData.markDirty();
         world.setItemData(string, mapData);
      }

      return mapData;
   }

   @Override
   public Packet createMapDataPacket(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      return this.getMapData(itemStack, world).getMapPacket(itemStack, world, entityPlayer);
   }

   public ItemMap() {
      this.setHasSubtypes(true);
   }

   public static MapData loadMapData(int n, World world) {
      String string = "map_" + n;
      MapData mapData = (MapData)world.loadItemData(MapData.class, string);
      if (mapData == null) {
         mapData = new MapData(string);
         world.setItemData(string, mapData);
      }

      return mapData;
   }

   @Override
   public void onCreated(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
      if (itemStack.hasTagCompound() && itemStack.getTagCompound().getBoolean("map_is_scaling")) {
         MapData mapData = Items.filled_map.getMapData(itemStack, world);
         itemStack.setItemDamage(world.getUniqueDataId("map"));
         MapData mapData2 = new MapData("map_" + itemStack.getMetadata());
         mapData2.scale = (byte)(mapData.scale + 1);
         if (mapData2.scale > 4) {
            mapData2.scale = 4;
         }

         mapData2.calculateMapCenter(mapData.xCenter, mapData.zCenter, mapData2.scale);
         mapData2.dimension = mapData.dimension;
         mapData2.markDirty();
         world.setItemData("map_" + itemStack.getMetadata(), mapData2);
      }
   }

   public void updateMapData(World world, Entity entity, MapData mapData) {
      if (world.provider.getDimensionId() == mapData.dimension && entity instanceof EntityPlayer) {
         int n = 1 << mapData.scale;
         int n2 = mapData.xCenter;
         int n3 = mapData.zCenter;
         int n4 = MathHelper.floor_double(entity.posX - n2) / n + 64;
         int n5 = MathHelper.floor_double(entity.posZ - n3) / n + 64;
         int n6 = 128 / n;
         if (world.provider.getHasNoSky()) {
            n6 /= 2;
         }

         MapData.MapInfo mapInfo = mapData.getMapInfo((EntityPlayer)entity);
         mapInfo.mapUpdateTick++;
         boolean flag = false;

         for (int i = n4 - n6 + 1; i < n4 + n6; i++) {
            if ((i & 15) == (mapInfo.mapUpdateTick & 15) || flag) {
               flag = false;
               double d = 0.0;

               for (int j = n5 - n6 - 1; j < n5 + n6; j++) {
                  if (i >= 0 && j >= -1 && i < 128 && j < 128) {
                     int n7 = i - n4;
                     int n8 = j - n5;
                     boolean flag2 = n7 * n7 + n8 * n8 > (n6 - 2) * (n6 - 2);
                     int n9 = (n2 / n + i - 64) * n;
                     int n10 = (n3 / n + j - 64) * n;
                     HashMultiset hashMultiset = HashMultiset.create();
                     Chunk chunk = world.getChunkFromBlockCoords(new BlockPos(n9, 0, n10));
                     if (!chunk.isEmpty()) {
                        int n11 = n9 & 15;
                        int n12 = n10 & 15;
                        int n13 = 0;
                        double d2 = 0.0;
                        if (world.provider.getHasNoSky()) {
                           int n14 = n9 + n10 * 231871;
                           n14 = n14 * n14 * 31287121 + n14 * 11;
                           if ((n14 >> 20 & 1) == 0) {
                              hashMultiset.add(Blocks.dirt.getMapColor(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT)), 10);
                           } else {
                              hashMultiset.add(
                                 Blocks.stone.getMapColor(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.STONE)), 100
                              );
                           }

                           d2 = 100.0;
                        } else {
                           BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                           for (int k = 0; k < n; k++) {
                              for (int l = 0; l < n; l++) {
                                 int n15 = chunk.getHeightValue(k + n11, l + n12) + 1;
                                 IBlockState defaultState = Blocks.air.getDefaultState();
                                 if (n15 > 1) {
                                    do {
                                       defaultState = chunk.getBlockState(mutableBlockPos.set(k + n11, --n15, l + n12));
                                    } while (defaultState.getBlock().getMapColor(defaultState) == MapColor.airColor && n15 > 0);

                                    if (n15 > 0 && defaultState.getBlock().getMaterial().isLiquid()) {
                                       int n16 = n15 - 1;

                                       Block block;
                                       do {
                                          block = chunk.getBlock(k + n11, n16--, l + n12);
                                          n13++;
                                       } while (n16 > 0 && block.getMaterial().isLiquid());
                                    }
                                 }

                                 d2 += (double)n15 / (n * n);
                                 hashMultiset.add(defaultState.getBlock().getMapColor(defaultState));
                              }
                           }
                        }

                        n13 /= n * n;
                        double d3 = (d2 - d) * 4.0 / (n + 4) + ((i + j & 1) - 0.5) * 0.4;
                        int n17 = 1;
                        if (d3 > 0.6) {
                           n17 = 2;
                        }

                        if (d3 < -0.6) {
                           n17 = 0;
                        }

                        MapColor mapColor = Iterables.getFirst(Multisets.copyHighestCountFirst(hashMultiset), MapColor.airColor);
                        if (mapColor == MapColor.waterColor) {
                           d3 = n13 * 0.1 + (i + j & 1) * 0.2;
                           n17 = 1;
                           if (d3 < 0.5) {
                              n17 = 2;
                           }

                           if (d3 > 0.9) {
                              n17 = 0;
                           }
                        }

                        d = d2;
                        if (j >= 0 && n7 * n7 + n8 * n8 < n6 * n6 && (!flag2 || (i + j & 1) != 0)) {
                           byte b = mapData.colors[i + j * 128];
                           byte b2 = (byte)(mapColor.colorIndex * 4 + n17);
                           if (b != b2) {
                              mapData.colors[i + j * 128] = b2;
                              mapData.updateMapData(i, j);
                              flag = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onUpdate(ItemStack itemStack, World world, Entity entity, int n, boolean flag) {
      if (!world.isRemote) {
         MapData mapData = this.getMapData(itemStack, world);
         if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            mapData.updateVisiblePlayers(entityPlayer, itemStack);
         }

         if (flag) {
            this.updateMapData(world, entity, mapData);
         }
      }
   }

   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      MapData mapData = this.getMapData(itemStack, entityPlayer.worldObj);
      if (flag) {
         if (mapData == null) {
            list.add("Unknown map");
         } else {
            list.add("Scaling at 1:" + (1 << mapData.scale));
            list.add("(Level " + mapData.scale + "/" + 4 + ")");
         }
      }
   }
}
