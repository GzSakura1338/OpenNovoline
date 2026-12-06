package net.minecraft.world.gen.structure;

import net.minecraft.block.BlockPrismarine;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class StructureOceanMonumentPieces$Piece extends StructureComponent {
   public static final IBlockState BASE_PRISMARINE = Blocks.prismarine.getStateFromMeta(BlockPrismarine.ROUGH_META);
   public static final IBlockState BRICKS_PRISMARINE = Blocks.prismarine.getStateFromMeta(BlockPrismarine.BRICKS_META);
   public static final IBlockState DARK_PRISMARINE = Blocks.prismarine.getStateFromMeta(BlockPrismarine.DARK_META);
   public static final IBlockState ACCENT_PRISMARINE = BRICKS_PRISMARINE;
   public static final IBlockState SEA_LANTERN = Blocks.sea_lantern.getDefaultState();
   public static final IBlockState WATER_BLOCK = Blocks.water.getDefaultState();
   public static final int ENTRY_ROOM_INDEX = getRoomIndex(2, 0, 0);
   public static final int PENTHOUSE_ROOM_INDEX = getRoomIndex(2, 2, 0);
   public static final int LEFT_WING_ROOM_INDEX = getRoomIndex(0, 1, 0);
   public static final int RIGHT_WING_ROOM_INDEX = getRoomIndex(4, 1, 0);
   public StructureOceanMonumentPieces$RoomDefinition roomDefinition;

   public StructureOceanMonumentPieces$Piece() {
      super(0);
   }

   public static final int getRoomIndex(int n, int n2, int n3) {
      return n2 * 25 + n3 * 5 + n;
   }

   public void fillIfWater(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               if (this.getBlockStateFromPos(world, j, i, k, structureBoundingBox) == WATER_BLOCK) {
                  this.setBlockState(world, iBlockState, j, i, k, structureBoundingBox);
               }
            }
         }
      }
   }

   public void generateDefaultFloor(World world, StructureBoundingBox structureBoundingBox, int n, int n2, boolean flag) {
      if (flag) {
         this.fillWithBlocks(world, structureBoundingBox, n + 0, 0, n2 + 0, n + 2, 0, n2 + 8 - 1, BASE_PRISMARINE, BASE_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 5, 0, n2 + 0, n + 8 - 1, 0, n2 + 8 - 1, BASE_PRISMARINE, BASE_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 3, 0, n2 + 0, n + 4, 0, n2 + 2, BASE_PRISMARINE, BASE_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 3, 0, n2 + 5, n + 4, 0, n2 + 8 - 1, BASE_PRISMARINE, BASE_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 3, 0, n2 + 2, n + 4, 0, n2 + 2, BRICKS_PRISMARINE, BRICKS_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 3, 0, n2 + 5, n + 4, 0, n2 + 5, BRICKS_PRISMARINE, BRICKS_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 2, 0, n2 + 3, n + 2, 0, n2 + 4, BRICKS_PRISMARINE, BRICKS_PRISMARINE, false);
         this.fillWithBlocks(world, structureBoundingBox, n + 5, 0, n2 + 3, n + 5, 0, n2 + 4, BRICKS_PRISMARINE, BRICKS_PRISMARINE, false);
      } else {
         this.fillWithBlocks(world, structureBoundingBox, n + 0, 0, n2 + 0, n + 8 - 1, 0, n2 + 8 - 1, BASE_PRISMARINE, BASE_PRISMARINE, false);
      }
   }

   public boolean spawnElderGuardian(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3) {
      int n4 = this.getXWithOffset(n, n3);
      int n5 = this.getYWithOffset(n2);
      int n6 = this.getZWithOffset(n, n3);
      if (structureBoundingBox.isVecInside(new BlockPos(n4, n5, n6))) {
         EntityGuardian entityGuardian = new EntityGuardian(world);
         entityGuardian.setElder(true);
         entityGuardian.heal(entityGuardian.getMaxHealth());
         entityGuardian.setLocationAndAngles(n4 + 0.5, n5, n6 + 0.5, 0.0F, 0.0F);
         entityGuardian.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityGuardian)), (IEntityLivingData)null);
         world.spawnEntityInWorld(entityGuardian);
         return true;
      } else {
         return false;
      }
   }

   public StructureOceanMonumentPieces$Piece(EnumFacing coordBaseMode, StructureBoundingBox boundingBox) {
      super(1);
      this.coordBaseMode = coordBaseMode;
      this.boundingBox = boundingBox;
   }

   public StructureOceanMonumentPieces$Piece(int componentType, EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, int n2, int n3, int n4) {
      super(componentType);
      this.coordBaseMode = enumFacing;
      this.roomDefinition = structureOceanMonumentPieces$RoomDefinition;
      int n = structureOceanMonumentPieces$RoomDefinition.index;
      int n6 = n % 5;
      int n7 = n / 5 % 5;
      int n8 = n / 25;
      if (enumFacing != EnumFacing.NORTH && enumFacing != EnumFacing.SOUTH) {
         this.boundingBox = new StructureBoundingBox(0, 0, 0, n4 * 8 - 1, n3 * 4 - 1, n2 * 8 - 1);
      } else {
         this.boundingBox = new StructureBoundingBox(0, 0, 0, n2 * 8 - 1, n3 * 4 - 1, n4 * 8 - 1);
      }

      switch (enumFacing) {
         case NORTH:
            this.boundingBox.offset(n6 * 8, n8 * 4, -(n7 + n4) * 8 + 1);
            break;
         case SOUTH:
            this.boundingBox.offset(n6 * 8, n8 * 4, n7 * 8);
            break;
         case WEST:
            this.boundingBox.offset(-(n7 + n4) * 8 + 1, n8 * 4, n6 * 8);
            break;
         default:
            this.boundingBox.offset(n7 * 8, n8 * 4, n6 * 8);
      }
   }

   public boolean chunkIntersects(StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4) {
      int n5 = this.getXWithOffset(n, n2);
      int n6 = this.getZWithOffset(n, n2);
      int n7 = this.getXWithOffset(n3, n4);
      int n8 = this.getZWithOffset(n3, n4);
      return structureBoundingBox.intersectsWith(Math.min(n5, n7), Math.min(n6, n8), Math.max(n5, n7), Math.max(n6, n8));
   }

   public void generateWaterBox(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, boolean flag) {
      for (int i = n2; i <= n5; i++) {
         for (int j = n; j <= n4; j++) {
            for (int k = n3; k <= n6; k++) {
               if (!flag || this.getBlockStateFromPos(world, j, i, k, structureBoundingBox).getBlock().getMaterial() != Material.air) {
                  if (this.getYWithOffset(i) >= world.getSeaLevel()) {
                     this.setBlockState(world, Blocks.air.getDefaultState(), j, i, k, structureBoundingBox);
                  } else {
                     this.setBlockState(world, WATER_BLOCK, j, i, k, structureBoundingBox);
                  }
               }
            }
         }
      }
   }

   public StructureOceanMonumentPieces$Piece(int componentType) {
      super(componentType);
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
   }
}
