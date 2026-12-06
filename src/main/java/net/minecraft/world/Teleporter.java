package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;

public class Teleporter {
   private final List<Long> destinationCoordinateKeys;
   private final LongHashMap destinationCoordinateCache = new LongHashMap();
   private final WorldServer worldServerInstance;
   private final Random random;

   public void placeInPortal(Entity entity, float f) {
      if (this.worldServerInstance.provider.getDimensionId() != 1) {
         if (!this.placeInExistingPortal(entity, f)) {
            this.makePortal(entity);
            this.placeInExistingPortal(entity, f);
         }
      } else {
         int n = MathHelper.floor_double(entity.posX);
         int n2 = MathHelper.floor_double(entity.posY) - 1;
         int n3 = MathHelper.floor_double(entity.posZ);
         int n4 = 1;
         int n5 = 0;

         for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
               for (int k = -1; k < 3; k++) {
                  int n6 = n + j * n4 + i * n5;
                  int n7 = n2 + k;
                  int n8 = n3 + j * n5 - i * n4;
                  boolean flag = k < 0;
                  this.worldServerInstance
                     .setBlockState(new BlockPos(n6, n7, n8), flag ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
               }
            }
         }

         entity.setLocationAndAngles(n, n2, n3, entity.rotationYaw, 0.0F);
         entity.motionX = entity.motionY = entity.motionZ = 0.0;
      }
   }

   public void removeStalePortalLocations(long l) {
      if (l % 100L == 0L) {
         Iterator iterator = this.destinationCoordinateKeys.iterator();
         long l2 = l - 300L;

         while (iterator.hasNext()) {
            Long longValue = (Long)iterator.next();
            Teleporter.PortalPosition portalPosition = (Teleporter.PortalPosition)this.destinationCoordinateCache.getValueByKey(longValue);
            if (portalPosition == null || portalPosition.lastUpdateTime < l2) {
               iterator.remove();
               this.destinationCoordinateCache.remove(longValue);
            }
         }
      }
   }

   public boolean makePortal(Entity entity) {
      int n = 16;
      double d = -1.0;
      int n2 = MathHelper.floor_double(entity.posX);
      int n3 = MathHelper.floor_double(entity.posY);
      int n4 = MathHelper.floor_double(entity.posZ);
      int n5 = n2;
      int n6 = n3;
      int n7 = n4;
      int n8 = 0;
      int n9 = this.random.nextInt(4);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n2 - n; i <= n2 + n; i++) {
         double d2 = i + 0.5 - entity.posX;

         for (int j = n4 - n; j <= n4 + n; j++) {
            double d3 = j + 0.5 - entity.posZ;

            label294:
            for (int k = this.worldServerInstance.getActualHeight() - 1; k >= 0; k--) {
               if (this.worldServerInstance.isAirBlock(mutableBlockPos.set(i, k, j))) {
                  while (k > 0 && this.worldServerInstance.isAirBlock(mutableBlockPos.set(i, k - 1, j))) {
                     k--;
                  }

                  for (int l = n9; l < n9 + 4; l++) {
                     int n10 = l % 2;
                     int n11 = 1 - n10;
                     if (l % 4 >= 2) {
                        n10 = -n10;
                        n11 = -n11;
                     }

                     for (int m = 0; m < 3; m++) {
                        for (int index = 0; index < 4; index++) {
                           for (int index2 = -1; index2 < 4; index2++) {
                              int n12 = i + (index - 1) * n10 + m * n11;
                              int n13 = k + index2;
                              int n14 = j + (index - 1) * n11 - m * n10;
                              mutableBlockPos.set(n12, n13, n14);
                              if (index2 < 0 && !this.worldServerInstance.getBlockState(mutableBlockPos).getBlock().getMaterial().isSolid()
                                 || index2 >= 0 && !this.worldServerInstance.isAirBlock(mutableBlockPos)) {
                                 continue label294;
                              }
                           }
                        }
                     }

                     double d4 = k + 0.5 - entity.posY;
                     double d5 = d2 * d2 + d4 * d4 + d3 * d3;
                     if (d < 0.0 || d5 < d) {
                        d = d5;
                        n5 = i;
                        n6 = k;
                        n7 = j;
                        n8 = l % 4;
                     }
                  }
               }
            }
         }
      }

      if (d < 0.0) {
         for (int index3 = n2 - n; index3 <= n2 + n; index3++) {
            double d6 = index3 + 0.5 - entity.posX;

            for (int index4 = n4 - n; index4 <= n4 + n; index4++) {
               double d7 = index4 + 0.5 - entity.posZ;

               label231:
               for (int index5 = this.worldServerInstance.getActualHeight() - 1; index5 >= 0; index5--) {
                  if (this.worldServerInstance.isAirBlock(mutableBlockPos.set(index3, index5, index4))) {
                     while (index5 > 0 && this.worldServerInstance.isAirBlock(mutableBlockPos.set(index3, index5 - 1, index4))) {
                        index5--;
                     }

                     for (int index6 = n9; index6 < n9 + 2; index6++) {
                        int n15 = index6 % 2;
                        int n16 = 1 - n15;

                        for (int index7 = 0; index7 < 4; index7++) {
                           for (int index8 = -1; index8 < 4; index8++) {
                              int n17 = index3 + (index7 - 1) * n15;
                              int n18 = index5 + index8;
                              int n19 = index4 + (index7 - 1) * n16;
                              mutableBlockPos.set(n17, n18, n19);
                              if (index8 < 0 && !this.worldServerInstance.getBlockState(mutableBlockPos).getBlock().getMaterial().isSolid()
                                 || index8 >= 0 && !this.worldServerInstance.isAirBlock(mutableBlockPos)) {
                                 continue label231;
                              }
                           }
                        }

                        double d8 = index5 + 0.5 - entity.posY;
                        double d9 = d6 * d6 + d8 * d8 + d7 * d7;
                        if (d < 0.0 || d9 < d) {
                           d = d9;
                           n5 = index3;
                           n6 = index5;
                           n7 = index4;
                           n8 = index6 % 2;
                        }
                     }
                  }
               }
            }
         }
      }

      int n20 = n5;
      int n21 = n6;
      int n22 = n7;
      int n23 = n8 % 2;
      int n24 = 1 - n23;
      if (n8 % 4 >= 2) {
         n23 = -n23;
         n24 = -n24;
      }

      if (d < 0.0) {
         n6 = MathHelper.clamp_int(n6, 70, this.worldServerInstance.getActualHeight() - 10);
         n21 = n6;

         for (int index9 = -1; index9 <= 1; index9++) {
            for (int index10 = 1; index10 < 3; index10++) {
               for (int index11 = -1; index11 < 3; index11++) {
                  int n25 = n20 + (index10 - 1) * n23 + index9 * n24;
                  int n26 = n21 + index11;
                  int n27 = n22 + (index10 - 1) * n24 - index9 * n23;
                  boolean flag = index11 < 0;
                  this.worldServerInstance
                     .setBlockState(new BlockPos(n25, n26, n27), flag ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
               }
            }
         }
      }

      IBlockState iBlockState = Blocks.portal.getDefaultState().withProperty(BlockPortal.AXIS, n23 != 0 ? EnumFacing.Axis.X : EnumFacing.Axis.Z);

      for (int index12 = 0; index12 < 4; index12++) {
         for (int index13 = 0; index13 < 4; index13++) {
            for (int index14 = -1; index14 < 4; index14++) {
               int n28 = n20 + (index13 - 1) * n23;
               int n29 = n21 + index14;
               int n30 = n22 + (index13 - 1) * n24;
               boolean flag2 = index13 == 0 || index13 == 3 || index14 == -1 || index14 == 3;
               this.worldServerInstance.setBlockState(new BlockPos(n28, n29, n30), flag2 ? Blocks.obsidian.getDefaultState() : iBlockState, 2);
            }
         }

         for (int index15 = 0; index15 < 4; index15++) {
            for (int index16 = -1; index16 < 4; index16++) {
               int n31 = n20 + (index15 - 1) * n23;
               int n32 = n21 + index16;
               int n33 = n22 + (index15 - 1) * n24;
               BlockPos blockPos = new BlockPos(n31, n32, n33);
               this.worldServerInstance.notifyNeighborsOfStateChange(blockPos, this.worldServerInstance.getBlockState(blockPos).getBlock());
            }
         }
      }

      return true;
   }

   public boolean placeInExistingPortal(Entity entity, float f) {
      double d = -1.0;
      int n = MathHelper.floor_double(entity.posX);
      int n2 = MathHelper.floor_double(entity.posZ);
      boolean flag = true;
      Object object = BlockPos.ORIGIN;
      long l = ChunkCoordIntPair.chunkXZ2Int(n, n2);
      if (this.destinationCoordinateCache.containsItem(l)) {
         Teleporter.PortalPosition portalPosition = (Teleporter.PortalPosition)this.destinationCoordinateCache.getValueByKey(l);
         d = 0.0;
         object = portalPosition;
         portalPosition.lastUpdateTime = this.worldServerInstance.getTotalWorldTime();
         flag = false;
      } else {
         BlockPos blockPos = new BlockPos(entity);

         for (int i = -128; i <= 128; i++) {
            for (int j = -128; j <= 128; j++) {
               BlockPos blockPos2 = blockPos.add(i, this.worldServerInstance.getActualHeight() - 1 - blockPos.getY(), j);

               while (blockPos2.getY() >= 0) {
                  BlockPos blockPos3 = blockPos2.down();
                  if (this.worldServerInstance.getBlockState(blockPos2).getBlock() == Blocks.portal) {
                     while (this.worldServerInstance.getBlockState(blockPos3 = blockPos2.down()).getBlock() == Blocks.portal) {
                        blockPos2 = blockPos3;
                     }

                     double d2 = blockPos2.distanceSq(blockPos);
                     if (d < 0.0 || d2 < d) {
                        d = d2;
                        object = blockPos2;
                     }
                  }

                  blockPos2 = blockPos3;
               }
            }
         }
      }

      if (d >= 0.0) {
         if (flag) {
            this.destinationCoordinateCache.add(l, new Teleporter.PortalPosition((BlockPos)object, this.worldServerInstance.getTotalWorldTime()));
            this.destinationCoordinateKeys.add(l);
         }

         double d3 = ((BlockPos)object).getX() + 0.5;
         ((BlockPos)object).getY();
         double d4 = ((BlockPos)object).getZ() + 0.5;
         BlockPattern.PatternHelper patternHelper = Blocks.portal.getPortalPattern(this.worldServerInstance, (BlockPos)object);
         boolean flag2 = patternHelper.getFinger().rotateY().getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE;
         double d5 = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? patternHelper.getPos().getZ() : patternHelper.getPos().getX();
         double d6 = patternHelper.getPos().getY() + 1 - entity.getLastPortalVec().doubleValue3 * patternHelper.getThumbLength();
         if (flag2) {
            d5++;
         }

         if (patternHelper.getFinger().getAxis() == EnumFacing.Axis.X) {
            d4 = d5 + (1.0 - entity.getLastPortalVec().doubleValue) * patternHelper.getPalmLength() * patternHelper.getFinger().rotateY().getAxisDirection().getOffset();
         } else {
            d3 = d5 + (1.0 - entity.getLastPortalVec().doubleValue) * patternHelper.getPalmLength() * patternHelper.getFinger().rotateY().getAxisDirection().getOffset();
         }

         float f2 = 0.0F;
         float f3 = 0.0F;
         float f4 = 0.0F;
         float f5 = 0.0F;
         if (patternHelper.getFinger().getOpposite() == entity.getTeleportDirection()) {
            f2 = 1.0F;
            f3 = 1.0F;
         } else if (patternHelper.getFinger().getOpposite() == entity.getTeleportDirection().getOpposite()) {
            f2 = -1.0F;
            f3 = -1.0F;
         } else if (patternHelper.getFinger().getOpposite() == entity.getTeleportDirection().rotateY()) {
            f4 = 1.0F;
            f5 = -1.0F;
         } else {
            f4 = -1.0F;
            f5 = 1.0F;
         }

         double d7 = entity.motionX;
         double d8 = entity.motionZ;
         entity.motionX = d7 * f2 + d8 * f5;
         entity.motionZ = d7 * f4 + d8 * f3;
         entity.rotationYaw = f - entity.getTeleportDirection().getOpposite().getHorizontalIndex() * 90 + patternHelper.getFinger().getHorizontalIndex() * 90;
         entity.setLocationAndAngles(d3, d6, d4, entity.rotationYaw, entity.rotationPitch);
         return true;
      } else {
         return false;
      }
   }

   public Teleporter(WorldServer worldServer) {
      this.destinationCoordinateKeys = Lists.<Long>newArrayList();
      this.worldServerInstance = worldServer;
      this.random = new Random(worldServer.getSeed());
   }

   public class PortalPosition extends BlockPos {
      public long lastUpdateTime;

      public PortalPosition(BlockPos blockPos, long lastUpdateTime) {
         super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
         this.lastUpdateTime = lastUpdateTime;
      }
   }
}
