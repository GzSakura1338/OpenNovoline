package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDoor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public abstract class StructureComponent {
   public EnumFacing coordBaseMode;
   public StructureBoundingBox boundingBox;
   public int componentType;

   public abstract void writeStructureToNBT(NBTTagCompound nbtTagCompound);

   public BlockPos getBoundingBoxCenter() {
      return new BlockPos(this.boundingBox.getCenter());
   }

   public boolean isLiquidInStructureBoundingBox(World world, StructureBoundingBox structureBoundingBox) {
      int n = Math.max(this.boundingBox.minX - 1, structureBoundingBox.minX);
      int n2 = Math.max(this.boundingBox.minY - 1, structureBoundingBox.minY);
      int n3 = Math.max(this.boundingBox.minZ - 1, structureBoundingBox.minZ);
      int n4 = Math.min(this.boundingBox.maxX + 1, structureBoundingBox.maxX);
      int n5 = Math.min(this.boundingBox.maxY + 1, structureBoundingBox.maxY);
      int n6 = Math.min(this.boundingBox.maxZ + 1, structureBoundingBox.maxZ);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i <= n4; i++) {
         for (int j = n3; j <= n6; j++) {
            if (world.getBlockState(mutableBlockPos.set(i, n2, j)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (world.getBlockState(mutableBlockPos.set(i, n5, j)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int k = n; k <= n4; k++) {
         for (int l = n2; l <= n5; l++) {
            if (world.getBlockState(mutableBlockPos.set(k, l, n3)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (world.getBlockState(mutableBlockPos.set(k, l, n6)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int m = n3; m <= n6; m++) {
         for (int index = n2; index <= n5; index++) {
            if (world.getBlockState(mutableBlockPos.set(n, index, m)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (world.getBlockState(mutableBlockPos.set(n4, index, m)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean generateChestContents(
      World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, List<WeightedRandomChestContent> list, int n4
   ) {
      BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
      if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.chest) {
         IBlockState defaultState = Blocks.chest.getDefaultState();
         world.setBlockState(blockPos, Blocks.chest.correctFacing(world, blockPos, defaultState), 2);
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityChest) {
            WeightedRandomChestContent.generateChestContents(random, list, (TileEntityChest)tileEntity, n4);
         }

         return true;
      } else {
         return false;
      }
   }

   public void handleWorld(
      World world,
      StructureBoundingBox structureBoundingBox,
      Random random,
      float f,
      int n,
      int n2,
      int n3,
      int n4,
      int n5,
      int n6,
      IBlockState iBlockState,
      IBlockState iBlockState2
   ) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               if (random.nextFloat() <= f) {
                  if (i != n2 && i != n5 && j != n && j != n4 && k != n3 && k != n6) {
                     this.setBlockState(world, iBlockState2, j, i, k, structureBoundingBox);
                  } else {
                     this.setBlockState(world, iBlockState, j, i, k, structureBoundingBox);
                  }
               }
            }
         }
      }
   }

   public void placeDoorCurrentPosition(World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
      BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
      if (structureBoundingBox.isVecInside(blockPos)) {
         ItemDoor.placeDoor(world, blockPos, enumFacing.rotateYCCW(), Blocks.oak_door);
      }
   }

   public void offset(int n, int n2, int n3) {
      this.boundingBox.offset(n, n2, n3);
   }

   public void randomlyPlaceBlock(World world, StructureBoundingBox structureBoundingBox, Random random, float f, int n, int n2, int n3, IBlockState iBlockState) {
      if (random.nextFloat() < f) {
         this.setBlockState(world, iBlockState, n, n2, n3, structureBoundingBox);
      }
   }

   public static StructureComponent findIntersecting(List<StructureComponent> list, StructureBoundingBox structureBoundingBox) {
      for (StructureComponent structureComponent : list) {
         if (structureComponent.getBoundingBox() != null && structureComponent.getBoundingBox().intersectsWith(structureBoundingBox)) {
            return structureComponent;
         }
      }

      return null;
   }

   public IBlockState getBlockStateFromPos(World world, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
      int n4 = this.getXWithOffset(n, n3);
      int n5 = this.getYWithOffset(n2);
      int n6 = this.getZWithOffset(n, n3);
      BlockPos blockPos = new BlockPos(n4, n5, n6);
      return !structureBoundingBox.isVecInside(blockPos) ? Blocks.air.getDefaultState() : world.getBlockState(blockPos);
   }

   public void randomlyRareFillWithBlocks(
      World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, boolean flag
   ) {
      float f = n4 - n + 1;
      float f2 = n5 - n2 + 1;
      float f3 = n6 - n3 + 1;
      float f4 = n + f / 2.0F;
      float f5 = n3 + f3 / 2.0F;

      for (int i = n2; i <= n5; i++) {
         float f6 = (i - n2) / f2;

         for (int j = n; j <= n4; j++) {
            float f7 = (j - f4) / (f * 0.5F);

            for (int k = n3; k <= n6; k++) {
               float f8 = (k - f5) / (f3 * 0.5F);
               if (!flag || this.getBlockStateFromPos(world, j, i, k, structureBoundingBox).getBlock().getMaterial() != Material.air) {
                  float f9 = f7 * f7 + f6 * f6 + f8 * f8;
                  if (f9 <= 1.05F) {
                     this.setBlockState(world, iBlockState, j, i, k, structureBoundingBox);
                  }
               }
            }
         }
      }
   }

   public void readStructureBaseNBT(World world, NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(nbtTagCompound.getIntArray("BB"));
      }

      int n = nbtTagCompound.getInteger("O");
      this.coordBaseMode = n == -1 ? null : EnumFacing.getHorizontal(n);
      this.componentType = nbtTagCompound.getInteger("GD");
      this.readStructureFromNBT(nbtTagCompound);
   }

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public abstract boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox);

   public int getComponentType() {
      return this.componentType;
   }

   public abstract void readStructureFromNBT(NBTTagCompound nbtTagCompound);

   public void replaceAirAndLiquidDownwards(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
      int n4 = this.getXWithOffset(n, n3);
      int n5 = this.getYWithOffset(n2);
      int n6 = this.getZWithOffset(n, n3);
      if (structureBoundingBox.isVecInside(new BlockPos(n4, n5, n6))) {
         while (
            (world.isAirBlock(new BlockPos(n4, n5, n6)) || world.getBlockState(new BlockPos(n4, n5, n6)).getBlock().getMaterial().isLiquid())
               && n5 > 1
         ) {
            world.setBlockState(new BlockPos(n4, n5, n6), iBlockState, 2);
            n5--;
         }
      }
   }

   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
   }

   public boolean generateDispenserContents(
      World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, int n4, List<WeightedRandomChestContent> list, int n5
   ) {
      BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
      if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.dispenser) {
         world.setBlockState(blockPos, Blocks.dispenser.getStateFromMeta(this.getMetadataWithOffset(Blocks.dispenser, n4)), 2);
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityDispenser) {
            WeightedRandomChestContent.generateDispenserContents(random, list, (TileEntityDispenser)tileEntity, n5);
         }

         return true;
      } else {
         return false;
      }
   }

   public void fillWithBlocks(
      World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, IBlockState iBlockState2, boolean flag
   ) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               if (!flag || this.getBlockStateFromPos(world, j, i, k, structureBoundingBox).getBlock().getMaterial() != Material.air) {
                  if (i != n2 && i != n5 && j != n && j != n4 && k != n3 && k != n6) {
                     this.setBlockState(world, iBlockState2, j, i, k, structureBoundingBox);
                  } else {
                     this.setBlockState(world, iBlockState, j, i, k, structureBoundingBox);
                  }
               }
            }
         }
      }
   }

   public void setBlockState(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
      BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
      if (structureBoundingBox.isVecInside(blockPos)) {
         world.setBlockState(blockPos, iBlockState, 2);
      }
   }

   public int getZWithOffset(int n, int n2) {
      if (this.coordBaseMode == null) {
         return n2;
      } else {
         switch (this.coordBaseMode) {
            case NORTH:
               return this.boundingBox.maxZ - n2;
            case SOUTH:
               return this.boundingBox.minZ + n2;
            case WEST:
            case EAST:
               return this.boundingBox.minZ + n;
            default:
               return n2;
         }
      }
   }

   public int getXWithOffset(int n, int n2) {
      if (this.coordBaseMode == null) {
         return n;
      } else {
         switch (this.coordBaseMode) {
            case NORTH:
            case SOUTH:
               return this.boundingBox.minX + n;
            case WEST:
               return this.boundingBox.maxX - n2;
            case EAST:
               return this.boundingBox.minX + n2;
            default:
               return n;
         }
      }
   }

   public void clearCurrentPositionBlocksUpwards(World world, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
      BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
      if (structureBoundingBox.isVecInside(blockPos)) {
         while (!world.isAirBlock(blockPos) && blockPos.getY() < 255) {
            world.setBlockState(blockPos, Blocks.air.getDefaultState(), 2);
            blockPos = blockPos.up();
         }
      }
   }

   public StructureComponent(int componentType) {
      this.componentType = componentType;
   }

   public StructureComponent() {
   }

   public int getMetadataWithOffset(Block block, int n) {
      if (block == Blocks.rail) {
         if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.EAST) {
            if (n == 1) {
               return 0;
            }

            return 1;
         }
      } else if (block instanceof BlockDoor) {
         if (this.coordBaseMode == EnumFacing.SOUTH) {
            if (n == 0) {
               return 2;
            }

            if (n == 2) {
               return 0;
            }
         } else {
            if (this.coordBaseMode == EnumFacing.WEST) {
               return n + 1 & 3;
            }

            if (this.coordBaseMode == EnumFacing.EAST) {
               return n + 3 & 3;
            }
         }
      } else if (block != Blocks.stone_stairs
         && block != Blocks.oak_stairs
         && block != Blocks.nether_brick_stairs
         && block != Blocks.stone_brick_stairs
         && block != Blocks.sandstone_stairs) {
         if (block == Blocks.ladder) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (n == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }

               if (n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (n == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (n == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (n == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (n == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (n == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (n == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            }
         } else if (block == Blocks.stone_button) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (n == 3) {
                  return 4;
               }

               if (n == 4) {
                  return 3;
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (n == 3) {
                  return 1;
               }

               if (n == 4) {
                  return 2;
               }

               if (n == 2) {
                  return 3;
               }

               if (n == 1) {
                  return 4;
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (n == 3) {
                  return 2;
               }

               if (n == 4) {
                  return 1;
               }

               if (n == 2) {
                  return 3;
               }

               if (n == 1) {
                  return 4;
               }
            }
         } else if (block == Blocks.tripwire_hook || block instanceof BlockDirectional) {
            EnumFacing enumFacing = EnumFacing.getHorizontal(n);
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (enumFacing == EnumFacing.SOUTH || enumFacing == EnumFacing.NORTH) {
                  return enumFacing.getOpposite().getHorizontalIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (enumFacing == EnumFacing.NORTH) {
                  return EnumFacing.WEST.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.SOUTH) {
                  return EnumFacing.EAST.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.WEST) {
                  return EnumFacing.NORTH.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.EAST) {
                  return EnumFacing.SOUTH.getHorizontalIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (enumFacing == EnumFacing.NORTH) {
                  return EnumFacing.EAST.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.SOUTH) {
                  return EnumFacing.WEST.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.WEST) {
                  return EnumFacing.NORTH.getHorizontalIndex();
               }

               if (enumFacing == EnumFacing.EAST) {
                  return EnumFacing.SOUTH.getHorizontalIndex();
               }
            }
         } else if (block == Blocks.piston || block == Blocks.sticky_piston || block == Blocks.lever || block == Blocks.dispenser) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (n == EnumFacing.NORTH.getIndex() || n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.getFront(n).getOpposite().getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (n == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (n == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (n == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (n == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (n == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (n == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (n == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            }
         }
      } else if (this.coordBaseMode == EnumFacing.SOUTH) {
         if (n == 2) {
            return 3;
         }

         if (n == 3) {
            return 2;
         }
      } else if (this.coordBaseMode == EnumFacing.WEST) {
         if (n == 0) {
            return 2;
         }

         if (n == 1) {
            return 3;
         }

         if (n == 2) {
            return 0;
         }

         if (n == 3) {
            return 1;
         }
      } else if (this.coordBaseMode == EnumFacing.EAST) {
         if (n == 0) {
            return 2;
         }

         if (n == 1) {
            return 3;
         }

         if (n == 2) {
            return 1;
         }

         if (n == 3) {
            return 0;
         }
      }

      return n;
   }

   public void fillWithRandomizedBlocks(
      World world,
      StructureBoundingBox structureBoundingBox,
      int n,
      int n2,
      int n3,
      int n4,
      int n5,
      int n6,
      boolean flag,
      Random random,
      StructureComponent.BlockSelector blockSelector
   ) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               if (!flag || this.getBlockStateFromPos(world, j, i, k, structureBoundingBox).getBlock().getMaterial() != Material.air) {
                  blockSelector.selectBlocks(
                     random, j, i, k, i == n2 || i == n5 || j == n || j == n4 || k == n3 || k == n6
                  );
                  this.setBlockState(world, blockSelector.getBlockState(), j, i, k, structureBoundingBox);
               }
            }
         }
      }
   }

   public int getYWithOffset(int n) {
      return this.coordBaseMode == null ? n : n + this.boundingBox.minY;
   }

   public NBTTagCompound createStructureBaseNBT() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setString("id", MapGenStructureIO.getStructureComponentName(this));
      nbtTagCompound.setTag("BB", this.boundingBox.toNBTTagIntArray());
      nbtTagCompound.setInteger("O", this.coordBaseMode == null ? -1 : this.coordBaseMode.getHorizontalIndex());
      nbtTagCompound.setInteger("GD", this.componentType);
      this.writeStructureToNBT(nbtTagCompound);
      return nbtTagCompound;
   }

   public void fillWithAir(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               this.setBlockState(world, Blocks.air.getDefaultState(), j, i, k, structureBoundingBox);
            }
         }
      }
   }

   public abstract static class BlockSelector {
      public IBlockState blockstate = Blocks.air.getDefaultState();

      public abstract void selectBlocks(Random random, int n, int n2, int n3, boolean flag);

      public IBlockState getBlockState() {
         return this.blockstate;
      }
   }
}
