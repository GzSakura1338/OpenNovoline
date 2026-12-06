package wtf.novoline.utils.pathfinding;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.utils.Point;

public final class PathFinder {
   private static int intValue;
   private static int intValue2;

   public static boolean checkBlockPos(BlockPos blockPos) {
      Block block = Minecraft.getMinecraft().theWorld.getBlockState(new BlockPos(blockPos.getX(), blockPos.getY(), blockPos.getZ())).getBlock();
      return block.getMaterial() == Material.air
         || block.getMaterial() == Material.plants
         || block.getMaterial() == Material.vine
         || block == Blocks.ladder
         || block == Blocks.water
         || block == Blocks.flowing_water
         || block == Blocks.wall_sign
         || block == Blocks.standing_sign;
   }

   private static int calculateNumber(BlockPos blockPos, BlockPos blockPos2) {
      return blockPos.getX() - blockPos2.getX();
   }

   private static int calculateNumber2(@NonNull Entity entity, @NonNull Entity entity2) {
      return (int)Math.abs(entity.posZ - entity2.posZ);
   }

   private static int calculateNumber2(BlockPos blockPos, BlockPos blockPos2) {
      return blockPos.getY() - blockPos2.getY();
   }

   public static List<Point> createList(BlockPos blockPos, BlockPos blockPos2) {
      ObjectArrayList objectArrayList = new ObjectArrayList();
      double d = 10.0;
      if (calculateNumber(blockPos, blockPos2) > 0) {
         for (int i = 0; i <= calculateNumber(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ())); i++) {
            if (i % d == 0.0) {
               objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ()));
               if (i == calculateNumber(blockPos, blockPos2) - (calculateNumber(blockPos, blockPos2) - (int)(calculateNumber(blockPos, blockPos2) / d) * d)) {
                  if (calculateNumber3(blockPos, blockPos2) > 0) {
                     for (int j = 0;
                        j <= calculateNumber3(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ() - j));
                        j++
                     ) {
                        if (j % d == 0.0) {
                           objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ() - j));
                           if (j == calculateNumber3(blockPos, blockPos2) - (calculateNumber3(blockPos, blockPos2) - (int)(calculateNumber3(blockPos, blockPos2) / d) * d)) {
                              if (calculateNumber2(blockPos, blockPos2) > 0) {
                                 for (int k = 0;
                                    k <= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY() - k, blockPos.getZ() - j));
                                    k++
                                 ) {
                                    if (k % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY() - k, blockPos.getZ() - j));
                                    }
                                 }
                              } else {
                                 for (int l = 0;
                                    l >= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY() - l, blockPos.getZ() - j));
                                    l--
                                 ) {
                                    if (l % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY() - l, blockPos.getZ() - j));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     for (int m = 0;
                        m >= calculateNumber3(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ() - m));
                        m--
                     ) {
                        if (m % d == 0.0) {
                           objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY(), blockPos.getZ() - m));
                           if (m == calculateNumber3(blockPos, blockPos2) - (calculateNumber3(blockPos, blockPos2) - (int)(calculateNumber3(blockPos, blockPos2) / d) * d)) {
                              if (calculateNumber2(blockPos, blockPos2) > 0) {
                                 for (int index = 0;
                                    index <= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY() - index, blockPos.getZ() - m));
                                    index++
                                 ) {
                                    if (index % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY() - index, blockPos.getZ() - m));
                                    }
                                 }
                              } else {
                                 for (int index2 = 0;
                                    index2 >= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - i, blockPos.getY() - index2, blockPos.getZ() - m));
                                    index2--
                                 ) {
                                    if (index2 % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - i, blockPos.getY() - index2, blockPos.getZ() - m));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         for (int index3 = 0; index3 >= calculateNumber(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ())); index3--) {
            if (index3 % d == 0.0) {
               objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ()));
               if (index3 == calculateNumber(blockPos, blockPos2) - (calculateNumber(blockPos, blockPos2) - (int)(calculateNumber(blockPos, blockPos2) / d) * d)) {
                  if (calculateNumber3(blockPos, blockPos2) > 0) {
                     for (int index4 = 0;
                        index4 <= calculateNumber3(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ() - index4));
                        index4++
                     ) {
                        if (index4 % d == 0.0) {
                           objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ() - index4));
                           if (index4 == calculateNumber3(blockPos, blockPos2) - (calculateNumber3(blockPos, blockPos2) - (int)(calculateNumber3(blockPos, blockPos2) / d) * d)) {
                              if (calculateNumber2(blockPos, blockPos2) > 0) {
                                 for (int index5 = 0;
                                    index5 <= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY() - index5, blockPos.getZ() - index4));
                                    index5++
                                 ) {
                                    if (index5 % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY() - index5, blockPos.getZ() - index4));
                                    }
                                 }
                              } else {
                                 for (int index6 = 0;
                                    index6 >= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY() - index6, blockPos.getZ() - index4));
                                    index6--
                                 ) {
                                    if (index6 % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY() - index6, blockPos.getZ() - index4));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     for (int index7 = 0;
                        index7 >= calculateNumber3(blockPos, blockPos2) && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ() - index7));
                        index7--
                     ) {
                        if (index7 % d == 0.0) {
                           objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY(), blockPos.getZ() - index7));
                           if (index7 == calculateNumber3(blockPos, blockPos2) - (calculateNumber3(blockPos, blockPos2) - (int)(calculateNumber3(blockPos, blockPos2) / d) * d)) {
                              if (calculateNumber2(blockPos, blockPos2) > 0) {
                                 for (int index8 = 0;
                                    index8 <= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY() - index8, blockPos.getZ() - index7));
                                    index8++
                                 ) {
                                    if (index8 % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY() - index8, blockPos.getZ() - index7));
                                    }
                                 }
                              } else {
                                 for (int index9 = 0;
                                    index9 >= calculateNumber2(blockPos, blockPos2)
                                       && !checkPoint(new Point(blockPos.getX() - index3, blockPos.getY() - index9, blockPos.getZ() - index7));
                                    index9--
                                 ) {
                                    if (index9 % 2 == 0) {
                                       objectArrayList.add(new Point(blockPos.getX() - index3, blockPos.getY() - index9, blockPos.getZ() - index7));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return (List<Point>)objectArrayList.stream().distinct().collect(Collectors.toCollection(ObjectArrayList::new));
   }

   private static int calculateNumber(@NonNull Entity entity, @NonNull Entity entity2) {
      return (int)Math.abs(entity.posX - entity2.posX);
   }

   public static List<Point> createList(Entity entity, Entity entity2) {
      ObjectArrayList objectArrayList = new ObjectArrayList();
      double d = 2.0;
      double d2 = Math.pow(Math.pow(entity2.posX - entity.posX, 2.0) + Math.pow(entity2.posY - entity.posY, 2.0) + Math.pow(entity2.posZ - entity.posZ, 2.0), 0.5);
      double d3 = d2 / d;
      double d4 = (entity2.posX - entity.posX) / d3;
      double d5 = (entity2.posY - entity.posY) / d3;
      double d6 = (entity2.posZ - entity.posZ) / d3;
      double d7 = 0.0;
      double d8 = 0.0;
      double d9 = 0.0;

      while (true) {
         double d10 = d3--;
         if (d10 <= 0.0) {
            return (List<Point>)objectArrayList.stream().distinct().collect(Collectors.toCollection(ObjectArrayList::new));
         }

         Point point = new Point((int)(entity.posX + (d7 += d4)), (int)(entity.posY + (d8 += d5)), (int)(entity.posZ + (d9 += d6)));
         objectArrayList.add(point);
      }
   }

   public static ArrayList<PathVec3> createArrayList(PathVec3 pathVec3, PathVec3 pathVec32) {
      if (!checkBlockPos(new BlockPos(pathVec3.getVec3d()))) {
         pathVec3 = pathVec3.computePathVec3(0.0, 1.0, 0.0);
      }

      AStarPathFinder aStarPathFinder = new AStarPathFinder(pathVec3, pathVec32);
      aStarPathFinder.run();
      int n = 0;
      PathVec3 pathVec33 = null;
      PathVec3 pathVec34 = null;
      ArrayList arrayList = new ArrayList();
      ArrayList arrayList2 = aStarPathFinder.getArrayList();

      for (PathVec3 pathVec35 : (Iterable<PathVec3>) (arrayList2)) {
         if (n != 0 && n != arrayList2.size() - 1) {
            boolean flag = true;
            if (pathVec35.calculateAmount(pathVec34) > 25.0) {
               flag = false;
            } else {
               double d = Math.min(pathVec34.getAmount2(), pathVec35.getAmount2());
               double d2 = Math.min(pathVec34.getAmount(), pathVec35.getAmount());
               double d3 = Math.min(pathVec34.getAmount3(), pathVec35.getAmount3());
               double d4 = Math.max(pathVec34.getAmount2(), pathVec35.getAmount2());
               double d5 = Math.max(pathVec34.getAmount(), pathVec35.getAmount());
               double d6 = Math.max(pathVec34.getAmount3(), pathVec35.getAmount3());

               label54:
               for (int i = (int)d; i <= d4; i++) {
                  for (int j = (int)d2; j <= d5; j++) {
                     for (int k = (int)d3; k <= d6; k++) {
                        if (!AStarPathFinder.checkNumber(i, j, k, false)) {
                           flag = false;
                           break label54;
                        }
                     }
                  }
               }
            }

            if (!flag) {
               arrayList.add(pathVec33.computePathVec3(0.5, 0.0, 0.5));
               pathVec34 = pathVec33;
            }
         } else {
            if (pathVec33 != null) {
               arrayList.add(pathVec33.computePathVec3(0.5, 0.0, 0.5));
            }

            arrayList.add(pathVec35.computePathVec3(0.5, 0.0, 0.5));
            pathVec34 = pathVec35;
         }

         pathVec33 = pathVec35;
         n++;
      }

      return arrayList;
   }

   private static int calculateNumber3(BlockPos blockPos, BlockPos blockPos2) {
      return blockPos.getZ() - blockPos2.getZ();
   }

   private static boolean checkPoint(Point point) {
      Block block = Minecraft.getMinecraft().theWorld.computeBlock(point.getPosX(), point.getPosY(), point.getPosZ());
      return !(block instanceof BlockAir) && !(block instanceof BlockGrass) && !(block instanceof BlockTallGrass);
   }
}
