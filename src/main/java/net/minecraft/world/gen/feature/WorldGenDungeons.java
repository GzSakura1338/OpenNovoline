package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenDungeons extends WorldGenerator {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final String[] SPAWNERTYPES = new String[]{"Skeleton", "Zombie", "Zombie", "Spider"};
   private static final List<WeightedRandomChestContent> CHESTCONTENT = Lists.<WeightedRandomChestContent>newArrayList(
      new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.bread, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.wheat, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.gunpowder, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.string, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.bucket, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1),
      new WeightedRandomChestContent(Items.redstone, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.record_13, 0, 1, 1, 4),
      new WeightedRandomChestContent(Items.record_cat, 0, 1, 1, 4),
      new WeightedRandomChestContent(Items.name_tag, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 2),
      new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
      new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)
   );

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(2) + 2;
      int n2 = -n - 1;
      int n3 = n + 1;
      int n4 = random.nextInt(2) + 2;
      int n5 = -n4 - 1;
      int n6 = n4 + 1;
      int n7 = 0;

      for (int i = n2; i <= n3; i++) {
         for (int j = -1; j <= 4; j++) {
            for (int k = n5; k <= n6; k++) {
               BlockPos blockPos2 = blockPos.add(i, j, k);
               Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
               boolean solid = material.isSolid();
               if (j == -1 && !solid) {
                  return false;
               }

               if (j == 4 && !solid) {
                  return false;
               }

               if ((i == n2 || i == n3 || k == n5 || k == n6) && j == 0 && world.isAirBlock(blockPos2) && world.isAirBlock(blockPos2.up())) {
                  n7++;
               }
            }
         }
      }

      if (n7 >= 1 && n7 <= 5) {
         for (int l = n2; l <= n3; l++) {
            for (int m = 3; m >= -1; m--) {
               for (int index = n5; index <= n6; index++) {
                  BlockPos blockPos3 = blockPos.add(l, m, index);
                  if (l != n2 && m != -1 && index != n5 && l != n3 && m != 4 && index != n6) {
                     if (world.getBlockState(blockPos3).getBlock() != Blocks.chest) {
                        world.setBlockToAir(blockPos3);
                     }
                  } else if (blockPos3.getY() >= 0 && !world.getBlockState(blockPos3.down()).getBlock().getMaterial().isSolid()) {
                     world.setBlockToAir(blockPos3);
                  } else if (world.getBlockState(blockPos3).getBlock().getMaterial().isSolid() && world.getBlockState(blockPos3).getBlock() != Blocks.chest) {
                     if (m == -1 && random.nextInt(4) != 0) {
                        world.setBlockState(blockPos3, Blocks.mossy_cobblestone.getDefaultState(), 2);
                     } else {
                        world.setBlockState(blockPos3, Blocks.cobblestone.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         for (int index2 = 0; index2 < 2; index2++) {
            for (int index3 = 0; index3 < 3; index3++) {
               int n8 = blockPos.getX() + random.nextInt(n * 2 + 1) - n;
               int n9 = blockPos.getY();
               int n10 = blockPos.getZ() + random.nextInt(n4 * 2 + 1) - n4;
               BlockPos blockPos4 = new BlockPos(n8, n9, n10);
               if (world.isAirBlock(blockPos4)) {
                  int n11 = 0;

                  for (Object object : EnumFacing.Plane.HORIZONTAL) {
                     if (world.getBlockState(blockPos4.offset((EnumFacing)object)).getBlock().getMaterial().isSolid()) {
                        n11++;
                     }
                  }

                  if (n11 == 1) {
                     world.setBlockState(blockPos4, Blocks.chest.correctFacing(world, blockPos4, Blocks.chest.getDefaultState()), 2);
                     List list = WeightedRandomChestContent.copyWithAddition(CHESTCONTENT, Items.enchanted_book.getRandom(random));
                     TileEntity tileEntity = world.getTileEntity(blockPos4);
                     if (tileEntity instanceof TileEntityChest) {
                        WeightedRandomChestContent.generateChestContents(random, list, (TileEntityChest)tileEntity, 8);
                     }
                     break;
                  }
               }
            }
         }

         world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
         TileEntity tileEntity2 = world.getTileEntity(blockPos);
         if (tileEntity2 instanceof TileEntityMobSpawner) {
            ((TileEntityMobSpawner)tileEntity2).getSpawnerBaseLogic().setEntityName(this.pickMobSpawner(random));
         } else {
            LOGGER.error("Failed to fetch mob spawner entity at (" + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ() + ")");
         }

         return true;
      } else {
         return false;
      }
   }

   private String pickMobSpawner(Random random) {
      return SPAWNERTYPES[random.nextInt(SPAWNERTYPES.length)];
   }
}
