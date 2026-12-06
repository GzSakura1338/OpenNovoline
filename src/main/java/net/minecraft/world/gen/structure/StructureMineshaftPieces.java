package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureMineshaftPieces {
   private static final List<WeightedRandomChestContent> CHEST_CONTENT_WEIGHT_LIST = Lists.<WeightedRandomChestContent>newArrayList(
      new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
      new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
      new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
      new WeightedRandomChestContent(Items.dye, EnumDyeColor.BLUE.getDyeDamage(), 4, 9, 5),
      new WeightedRandomChestContent(Items.diamond, 0, 1, 2, 3),
      new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10),
      new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
      new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1),
      new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.rail), 0, 4, 8, 1),
      new WeightedRandomChestContent(Items.melon_seeds, 0, 2, 4, 10),
      new WeightedRandomChestContent(Items.pumpkin_seeds, 0, 2, 4, 10),
      new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
      new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1)
   );

   private static StructureComponent generateAndAddPiece(
      StructureComponent structureComponent, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      if (n4 > 8) {
         return null;
      } else if (Math.abs(n - structureComponent.getBoundingBox().minX) <= 80 && Math.abs(n3 - structureComponent.getBoundingBox().minZ) <= 80) {
         StructureComponent structureComponent2 = createRandomShaftPiece(list, random, n, n2, n3, enumFacing, n4 + 1);
         if (structureComponent2 != null) {
            list.add(structureComponent2);
            structureComponent2.buildComponent(structureComponent, list, random);
         }

         return structureComponent2;
      } else {
         return null;
      }
   }

   public static List getCHEST_CONTENT_WEIGHT_LIST() {
      return CHEST_CONTENT_WEIGHT_LIST;
   }

   public static StructureComponent createStructureComponent(
      StructureComponent structureComponent, List list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4
   ) {
      return generateAndAddPiece(structureComponent, list, random, n, n2, n3, enumFacing, n4);
   }

   private static StructureComponent createRandomShaftPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      int n5 = random.nextInt(100);
      if (n5 >= 80) {
         StructureBoundingBox structureBoundingBox = StructureMineshaftPieces.Cross.findCrossingBoundingBox(list, random, n, n2, n3, enumFacing);
         if (structureBoundingBox != null) {
            return new StructureMineshaftPieces.Cross(n4, random, structureBoundingBox, enumFacing);
         }
      } else if (n5 >= 70) {
         StructureBoundingBox structureBoundingBox2 = StructureMineshaftPieces.Stairs.findStairsBoundingBox(list, random, n, n2, n3, enumFacing);
         if (structureBoundingBox2 != null) {
            return new StructureMineshaftPieces.Stairs(n4, random, structureBoundingBox2, enumFacing);
         }
      } else {
         StructureBoundingBox structureBoundingBox3 = StructureMineshaftPieces.Corridor.findCorridorBoundingBox(list, random, n, n2, n3, enumFacing);
         if (structureBoundingBox3 != null) {
            return new StructureMineshaftPieces.Corridor(n4, random, structureBoundingBox3, enumFacing);
         }
      }

      return null;
   }

   public static class Corridor extends StructureComponent {
      private boolean spawnerPlaced;
      private int sectionCount;
      private boolean hasRails;
      private boolean hasSpiders;

      @Override
      public boolean generateChestContents(
         World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, List<WeightedRandomChestContent> list, int n4
      ) {
         BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
         if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock().getMaterial() == Material.air) {
            int n5 = random.nextBoolean() ? 1 : 0;
            world.setBlockState(blockPos, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, n5)), 2);
            EntityMinecartChest entityMinecartChest = new EntityMinecartChest(world, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F);
            WeightedRandomChestContent.generateChestContents(random, list, entityMinecartChest, n4);
            world.spawnEntityInWorld(entityMinecartChest);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         nbtTagCompound.setBoolean("hr", this.hasRails);
         nbtTagCompound.setBoolean("sc", this.hasSpiders);
         nbtTagCompound.setBoolean("hps", this.spawnerPlaced);
         nbtTagCompound.setInteger("Num", this.sectionCount);
      }

      public Corridor() {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         this.hasRails = nbtTagCompound.getBoolean("hr");
         this.hasSpiders = nbtTagCompound.getBoolean("sc");
         this.spawnerPlaced = nbtTagCompound.getBoolean("hps");
         this.sectionCount = nbtTagCompound.getInteger("Num");
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         int componentType = this.getComponentType();
         int n = random.nextInt(4);
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  if (n <= 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.minX,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.minZ - 1,
                        this.coordBaseMode,
                        componentType
                     );
                  } else if (n == 2) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, EnumFacing.WEST, componentType
                     );
                  } else {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, EnumFacing.EAST, componentType
                     );
                  }
                  break;
               case SOUTH:
                  if (n <= 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.minX,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.maxZ + 1,
                        this.coordBaseMode,
                        componentType
                     );
                  } else if (n == 2) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.maxZ - 3,
                        EnumFacing.WEST,
                        componentType
                     );
                  } else {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.maxZ - 3,
                        EnumFacing.EAST,
                        componentType
                     );
                  }
                  break;
               case WEST:
                  if (n <= 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.minZ,
                        this.coordBaseMode,
                        componentType
                     );
                  } else if (n == 2) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
                     );
                  } else {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
                     );
                  }
                  break;
               case EAST:
                  if (n <= 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.minZ,
                        this.coordBaseMode,
                        componentType
                     );
                  } else if (n == 2) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.maxX - 3,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.minZ - 1,
                        EnumFacing.NORTH,
                        componentType
                     );
                  } else {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent,
                        list,
                        random,
                        this.boundingBox.maxX - 3,
                        this.boundingBox.minY - 1 + random.nextInt(3),
                        this.boundingBox.maxZ + 1,
                        EnumFacing.SOUTH,
                        componentType
                     );
                  }
            }
         }

         if (componentType < 8) {
            if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.SOUTH) {
               for (int i = this.boundingBox.minX + 3; i + 3 <= this.boundingBox.maxX; i += 5) {
                  int n3 = random.nextInt(5);
                  if (n3 == 0) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, i, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType + 1
                     );
                  } else if (n3 == 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, i, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType + 1
                     );
                  }
               }
            } else {
               for (int j = this.boundingBox.minZ + 3; j + 3 <= this.boundingBox.maxZ; j += 5) {
                  int n4 = random.nextInt(5);
                  if (n4 == 0) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, j, EnumFacing.WEST, componentType + 1
                     );
                  } else if (n4 == 1) {
                     StructureMineshaftPieces.createStructureComponent(
                        structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, j, EnumFacing.EAST, componentType + 1
                     );
                  }
               }
            }
         }
      }

      public static StructureBoundingBox findCorridorBoundingBox(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
         StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2, n3, n, n2 + 2, n3);

         int n4;
         for (n4 = random.nextInt(3) + 2; n4 > 0; n4--) {
            int n5 = n4 * 5;
            switch (enumFacing) {
               case NORTH:
                  structureBoundingBox.maxX = n + 2;
                  structureBoundingBox.minZ = n3 - (n5 - 1);
                  break;
               case SOUTH:
                  structureBoundingBox.maxX = n + 2;
                  structureBoundingBox.maxZ = n3 + n5 - 1;
                  break;
               case WEST:
                  structureBoundingBox.minX = n - (n5 - 1);
                  structureBoundingBox.maxZ = n3 + 2;
                  break;
               case EAST:
                  structureBoundingBox.maxX = n + n5 - 1;
                  structureBoundingBox.maxZ = n3 + 2;
            }

            if (StructureComponent.findIntersecting(list, structureBoundingBox) == null) {
               break;
            }
         }

         return n4 > 0 ? structureBoundingBox : null;
      }

      public Corridor(int componentType, Random random, StructureBoundingBox structureBoundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = structureBoundingBox;
         this.hasRails = random.nextInt(3) == 0;
         this.hasSpiders = !this.hasRails && random.nextInt(23) == 0;
         if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.SOUTH) {
            this.sectionCount = structureBoundingBox.getXSize() / 5;
         } else {
            this.sectionCount = structureBoundingBox.getZSize() / 5;
         }
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            int n = this.sectionCount * 5 - 1;
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 2, 1, n, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.handleWorld(world, structureBoundingBox, random, 0.8F, 0, 2, 0, 2, 2, n, Blocks.air.getDefaultState(), Blocks.air.getDefaultState());
            if (this.hasSpiders) {
               this.handleWorld(world, structureBoundingBox, random, 0.6F, 0, 0, 0, 2, 1, n, Blocks.web.getDefaultState(), Blocks.air.getDefaultState());
            }

            for (int i = 0; i < this.sectionCount; i++) {
               int n2 = 2 + i * 5;
               this.fillWithBlocks(world, structureBoundingBox, 0, 0, n2, 0, 1, n2, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
               this.fillWithBlocks(world, structureBoundingBox, 2, 0, n2, 2, 1, n2, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
               if (random.nextInt(4) == 0) {
                  this.fillWithBlocks(world, structureBoundingBox, 0, 2, n2, 0, 2, n2, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
                  this.fillWithBlocks(world, structureBoundingBox, 2, 2, n2, 2, 2, n2, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
               } else {
                  this.fillWithBlocks(world, structureBoundingBox, 0, 2, n2, 2, 2, n2, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
               }

               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 0, 2, n2 - 1, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 2, 2, n2 - 1, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 0, 2, n2 + 1, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1F, 2, 2, n2 + 1, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 0, 2, n2 - 2, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 2, 2, n2 - 2, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 0, 2, n2 + 2, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 2, 2, n2 + 2, Blocks.web.getDefaultState());
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 1, 2, n2 - 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
               this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05F, 1, 2, n2 + 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
               if (random.nextInt(100) == 0) {
                  this.generateChestContents(
                     world,
                     structureBoundingBox,
                     random,
                     2,
                     0,
                     n2 - 1,
                     WeightedRandomChestContent.copyWithAddition(StructureMineshaftPieces.getCHEST_CONTENT_WEIGHT_LIST(), Items.enchanted_book.getRandom(random)),
                     3 + random.nextInt(4)
                  );
               }

               if (random.nextInt(100) == 0) {
                  this.generateChestContents(
                     world,
                     structureBoundingBox,
                     random,
                     0,
                     0,
                     n2 + 1,
                     WeightedRandomChestContent.copyWithAddition(StructureMineshaftPieces.getCHEST_CONTENT_WEIGHT_LIST(), Items.enchanted_book.getRandom(random)),
                     3 + random.nextInt(4)
                  );
               }

               if (this.hasSpiders && !this.spawnerPlaced) {
                  int n3 = this.getYWithOffset(0);
                  int n4 = n2 - 1 + random.nextInt(3);
                  int n5 = this.getXWithOffset(1, n4);
                  n4 = this.getZWithOffset(1, n4);
                  BlockPos blockPos = new BlockPos(n5, n3, n4);
                  if (structureBoundingBox.isVecInside(blockPos)) {
                     this.spawnerPlaced = true;
                     world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
                     TileEntity tileEntity = world.getTileEntity(blockPos);
                     if (tileEntity instanceof TileEntityMobSpawner) {
                        ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic().setEntityName("CaveSpider");
                     }
                  }
               }
            }

            for (int j = 0; j <= 2; j++) {
               for (int k = 0; k <= n; k++) {
                  int n6 = -1;
                  IBlockState iBlockState = this.getBlockStateFromPos(world, j, n6, k, structureBoundingBox);
                  if (iBlockState.getBlock().getMaterial() == Material.air) {
                     int n7 = -1;
                     this.setBlockState(world, Blocks.planks.getDefaultState(), j, n7, k, structureBoundingBox);
                  }
               }
            }

            if (this.hasRails) {
               for (int l = 0; l <= n; l++) {
                  IBlockState iBlockState2 = this.getBlockStateFromPos(world, 1, -1, l, structureBoundingBox);
                  if (iBlockState2.getBlock().getMaterial() != Material.air && iBlockState2.getBlock().isFullBlock()) {
                     this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.7F, 1, 0, l, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, 0)));
                  }
               }
            }

            return true;
         }
      }
   }

   public static class Cross extends StructureComponent {
      private EnumFacing corridorDirection;
      private boolean isMultipleFloors;

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         nbtTagCompound.setBoolean("tf", this.isMultipleFloors);
         nbtTagCompound.setInteger("D", this.corridorDirection.getHorizontalIndex());
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         int componentType = this.getComponentType();
         switch (this.corridorDirection) {
            case NORTH:
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, componentType
               );
               break;
            case SOUTH:
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, componentType
               );
               break;
            case WEST:
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, componentType
               );
               break;
            case EAST:
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
               );
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, componentType
               );
         }

         if (this.isMultipleFloors) {
            if (random.nextBoolean()) {
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
               );
            }

            if (random.nextBoolean()) {
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.WEST, componentType
               );
            }

            if (random.nextBoolean()) {
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.EAST, componentType
               );
            }

            if (random.nextBoolean()) {
               StructureMineshaftPieces.createStructureComponent(
                  structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
               );
            }
         }
      }

      public Cross(int componentType, Random random, StructureBoundingBox structureBoundingBox, EnumFacing corridorDirection) {
         super(componentType);
         this.corridorDirection = corridorDirection;
         this.boundingBox = structureBoundingBox;
         this.isMultipleFloors = structureBoundingBox.getYSize() > 3;
      }

      public Cross() {
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            if (this.isMultipleFloors) {
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.minY + 3 - 1,
                  this.boundingBox.maxZ,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.minY + 3 - 1,
                  this.boundingBox.maxZ - 1,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX + 1,
                  this.boundingBox.maxY - 2,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX,
                  this.boundingBox.maxY - 2,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ - 1,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY + 3,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.minY + 3,
                  this.boundingBox.maxZ - 1,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
            } else {
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ - 1,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
            }

            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.minX + 1,
               this.boundingBox.minY,
               this.boundingBox.minZ + 1,
               this.boundingBox.minX + 1,
               this.boundingBox.maxY,
               this.boundingBox.minZ + 1,
               Blocks.planks.getDefaultState(),
               Blocks.air.getDefaultState(),
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.minX + 1,
               this.boundingBox.minY,
               this.boundingBox.maxZ - 1,
               this.boundingBox.minX + 1,
               this.boundingBox.maxY,
               this.boundingBox.maxZ - 1,
               Blocks.planks.getDefaultState(),
               Blocks.air.getDefaultState(),
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.maxX - 1,
               this.boundingBox.minY,
               this.boundingBox.minZ + 1,
               this.boundingBox.maxX - 1,
               this.boundingBox.maxY,
               this.boundingBox.minZ + 1,
               Blocks.planks.getDefaultState(),
               Blocks.air.getDefaultState(),
               false
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.maxX - 1,
               this.boundingBox.minY,
               this.boundingBox.maxZ - 1,
               this.boundingBox.maxX - 1,
               this.boundingBox.maxY,
               this.boundingBox.maxZ - 1,
               Blocks.planks.getDefaultState(),
               Blocks.air.getDefaultState(),
               false
            );

            for (int i = this.boundingBox.minX; i <= this.boundingBox.maxX; i++) {
               for (int j = this.boundingBox.minZ; j <= this.boundingBox.maxZ; j++) {
                  if (this.getBlockStateFromPos(world, i, this.boundingBox.minY - 1, j, structureBoundingBox).getBlock().getMaterial() == Material.air) {
                     this.setBlockState(world, Blocks.planks.getDefaultState(), i, this.boundingBox.minY - 1, j, structureBoundingBox);
                  }
               }
            }

            return true;
         }
      }

      public static StructureBoundingBox findCrossingBoundingBox(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
         StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2, n3, n, n2 + 2, n3);
         if (random.nextInt(4) == 0) {
            structureBoundingBox.maxY += 4;
         }

         switch (enumFacing) {
            case NORTH:
               structureBoundingBox.minX = n - 1;
               structureBoundingBox.maxX = n + 3;
               structureBoundingBox.minZ = n3 - 4;
               break;
            case SOUTH:
               structureBoundingBox.minX = n - 1;
               structureBoundingBox.maxX = n + 3;
               structureBoundingBox.maxZ = n3 + 4;
               break;
            case WEST:
               structureBoundingBox.minX = n - 4;
               structureBoundingBox.minZ = n3 - 1;
               structureBoundingBox.maxZ = n3 + 3;
               break;
            case EAST:
               structureBoundingBox.maxX = n + 4;
               structureBoundingBox.minZ = n3 - 1;
               structureBoundingBox.maxZ = n3 + 3;
         }

         return StructureComponent.findIntersecting(list, structureBoundingBox) != null ? null : structureBoundingBox;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         this.isMultipleFloors = nbtTagCompound.getBoolean("tf");
         this.corridorDirection = EnumFacing.getHorizontal(nbtTagCompound.getInteger("D"));
      }
   }

   public static class Room extends StructureComponent {
      private List<StructureBoundingBox> roomsLinkedToTheRoom = Lists.<StructureBoundingBox>newLinkedList();

      public Room() {
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.minX,
               this.boundingBox.minY,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               this.boundingBox.minY,
               this.boundingBox.maxZ,
               Blocks.dirt.getDefaultState(),
               Blocks.air.getDefaultState(),
               true
            );
            this.fillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.minX,
               this.boundingBox.minY + 1,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               Math.min(this.boundingBox.minY + 3, this.boundingBox.maxY),
               this.boundingBox.maxZ,
               Blocks.air.getDefaultState(),
               Blocks.air.getDefaultState(),
               false
            );

            for (StructureBoundingBox structureBoundingBox2 : this.roomsLinkedToTheRoom) {
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  structureBoundingBox2.minX,
                  structureBoundingBox2.maxY - 2,
                  structureBoundingBox2.minZ,
                  structureBoundingBox2.maxX,
                  structureBoundingBox2.maxY,
                  structureBoundingBox2.maxZ,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
            }

            this.randomlyRareFillWithBlocks(
               world,
               structureBoundingBox,
               this.boundingBox.minX,
               this.boundingBox.minY + 4,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               this.boundingBox.maxY,
               this.boundingBox.maxZ,
               Blocks.air.getDefaultState(),
               false
            );
            return true;
         }
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         int componentType = this.getComponentType();
         int n2 = this.boundingBox.getYSize() - 3 - 1;
         if (n2 <= 0) {
            n2 = 1;
         }

         int n = 0;

         while (n < this.boundingBox.getXSize()) {
            n += random.nextInt(this.boundingBox.getXSize());
            if (n + 3 > this.boundingBox.getXSize()) {
               break;
            }

            StructureComponent structureComponent2 = StructureMineshaftPieces.createStructureComponent(
               structureComponent,
               list,
               random,
               this.boundingBox.minX + n,
               this.boundingBox.minY + random.nextInt(n2) + 1,
               this.boundingBox.minZ - 1,
               EnumFacing.NORTH,
               componentType
            );
            if (structureComponent2 != null) {
               StructureBoundingBox structureBoundingBox = structureComponent2.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(structureBoundingBox.minX, structureBoundingBox.minY, this.boundingBox.minZ, structureBoundingBox.maxX, structureBoundingBox.maxY, this.boundingBox.minZ + 1));
            }

            n += 4;
         }

         n = 0;

         while (n < this.boundingBox.getXSize()) {
            n += random.nextInt(this.boundingBox.getXSize());
            if (n + 3 > this.boundingBox.getXSize()) {
               break;
            }

            StructureComponent structureComponent3 = StructureMineshaftPieces.createStructureComponent(
               structureComponent,
               list,
               random,
               this.boundingBox.minX + n,
               this.boundingBox.minY + random.nextInt(n2) + 1,
               this.boundingBox.maxZ + 1,
               EnumFacing.SOUTH,
               componentType
            );
            if (structureComponent3 != null) {
               StructureBoundingBox structureBoundingBox2 = structureComponent3.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(structureBoundingBox2.minX, structureBoundingBox2.minY, this.boundingBox.maxZ - 1, structureBoundingBox2.maxX, structureBoundingBox2.maxY, this.boundingBox.maxZ));
            }

            n += 4;
         }

         n = 0;

         while (n < this.boundingBox.getZSize()) {
            n += random.nextInt(this.boundingBox.getZSize());
            if (n + 3 > this.boundingBox.getZSize()) {
               break;
            }

            StructureComponent structureComponent4 = StructureMineshaftPieces.createStructureComponent(
               structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + random.nextInt(n2) + 1, this.boundingBox.minZ + n, EnumFacing.WEST, componentType
            );
            if (structureComponent4 != null) {
               StructureBoundingBox boundingBox = structureComponent4.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(this.boundingBox.minX, boundingBox.minY, boundingBox.minZ, this.boundingBox.minX + 1, boundingBox.maxY, boundingBox.maxZ));
            }

            n += 4;
         }

         n = 0;

         while (n < this.boundingBox.getZSize()) {
            n += random.nextInt(this.boundingBox.getZSize());
            if (n + 3 > this.boundingBox.getZSize()) {
               break;
            }

            StructureComponent structureComponent5 = StructureMineshaftPieces.createStructureComponent(
               structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + random.nextInt(n2) + 1, this.boundingBox.minZ + n, EnumFacing.EAST, componentType
            );
            if (structureComponent5 != null) {
               StructureBoundingBox structureBoundingBox4 = structureComponent5.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(this.boundingBox.maxX - 1, structureBoundingBox4.minY, structureBoundingBox4.minZ, this.boundingBox.maxX, structureBoundingBox4.maxY, structureBoundingBox4.maxZ));
            }

            n += 4;
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
         NBTTagList nbtTagList = new NBTTagList();

         for (StructureBoundingBox structureBoundingBox : this.roomsLinkedToTheRoom) {
            nbtTagList.appendTag(structureBoundingBox.toNBTTagIntArray());
         }

         nbtTagCompound.setTag("Entrances", nbtTagList);
      }

      @Override
      public void offset(int n, int n2, int n3) {
         super.offset(n, n2, n3);

         for (StructureBoundingBox structureBoundingBox : this.roomsLinkedToTheRoom) {
            structureBoundingBox.offset(n, n2, n3);
         }
      }

      public Room(int componentType, Random random, int n2, int n) {
         super(componentType);
         this.boundingBox = new StructureBoundingBox(n2, 50, n, n2 + 7 + random.nextInt(6), 54 + random.nextInt(6), n + 7 + random.nextInt(6));
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Entrances", 11);

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(nbtTagList.getIntArrayAt(i)));
         }
      }
   }

   public static class Stairs extends StructureComponent {
      @Override
      public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      }

      @Override
      public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
         int componentType = this.getComponentType();
         if (this.coordBaseMode != null) {
            switch (this.coordBaseMode) {
               case NORTH:
                  StructureMineshaftPieces.createStructureComponent(
                     structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, componentType
                  );
                  break;
               case SOUTH:
                  StructureMineshaftPieces.createStructureComponent(
                     structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, componentType
                  );
                  break;
               case WEST:
                  StructureMineshaftPieces.createStructureComponent(
                     structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.WEST, componentType
                  );
                  break;
               case EAST:
                  StructureMineshaftPieces.createStructureComponent(
                     structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.EAST, componentType
                  );
            }
         }
      }

      public Stairs() {
      }

      @Override
      public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
         if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
            return false;
         } else {
            this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 2, 7, 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 7, 2, 2, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);

            for (int i = 0; i < 5; i++) {
               this.fillWithBlocks(
                  world,
                  structureBoundingBox,
                  0,
                  5 - i - (i < 4 ? 1 : 0),
                  2 + i,
                  2,
                  7 - i,
                  2 + i,
                  Blocks.air.getDefaultState(),
                  Blocks.air.getDefaultState(),
                  false
               );
            }

            return true;
         }
      }

      public Stairs(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
         super(componentType);
         this.coordBaseMode = coordBaseMode;
         this.boundingBox = boundingBox;
      }

      public static StructureBoundingBox findStairsBoundingBox(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
         StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2 - 5, n3, n, n2 + 2, n3);
         switch (enumFacing) {
            case NORTH:
               structureBoundingBox.maxX = n + 2;
               structureBoundingBox.minZ = n3 - 8;
               break;
            case SOUTH:
               structureBoundingBox.maxX = n + 2;
               structureBoundingBox.maxZ = n3 + 8;
               break;
            case WEST:
               structureBoundingBox.minX = n - 8;
               structureBoundingBox.maxZ = n3 + 2;
               break;
            case EAST:
               structureBoundingBox.maxX = n + 8;
               structureBoundingBox.maxZ = n3 + 2;
         }

         return StructureComponent.findIntersecting(list, structureBoundingBox) != null ? null : structureBoundingBox;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      }
   }
}
