package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$SimpleRoom extends StructureOceanMonumentPieces$Piece {
   private int roomType;

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.roomDefinition.index / 25 > 0) {
         this.generateDefaultFloor(world, structureBoundingBox, 0, 0, this.roomDefinition.connections[EnumFacing.DOWN.getIndex()]);
      }

      if (this.roomDefinition.adjacentRooms[EnumFacing.UP.getIndex()] == null) {
         this.fillIfWater(world, structureBoundingBox, 1, 4, 1, 6, 4, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE);
      }

      boolean flag = this.roomType != 0
         && random.nextBoolean()
         && !this.roomDefinition.connections[EnumFacing.DOWN.getIndex()]
         && !this.roomDefinition.connections[EnumFacing.UP.getIndex()]
         && this.roomDefinition.getOpenCount() > 1;
      if (this.roomType == 0) {
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 0, 2, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 3, 0, 2, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 2, 0, 0, 2, 2, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 2, 0, 2, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 1, 2, 1, structureBoundingBox);
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 1, 0, 7, 1, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 3, 0, 7, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 2, 0, 7, 2, 2, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 2, 0, 6, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 6, 2, 1, structureBoundingBox);
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 5, 2, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 3, 5, 2, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 2, 5, 0, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 2, 7, 2, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 1, 2, 6, structureBoundingBox);
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 1, 5, 7, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 3, 5, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 2, 5, 7, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 2, 7, 6, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 6, 2, 6, structureBoundingBox);
         if (this.roomDefinition.connections[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 3, 0, 4, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         } else {
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 3, 0, 4, 3, 1, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 2, 0, 4, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 1, 0, 4, 1, 1, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (this.roomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 3, 7, 4, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         } else {
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 3, 6, 4, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 2, 7, 4, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 3, 1, 6, 4, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (this.roomDefinition.connections[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 3, 3, 0, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         } else {
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 3, 3, 1, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 2, 3, 0, 2, 4, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 1, 3, 1, 1, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (this.roomDefinition.connections[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 7, 3, 3, 7, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         } else {
            this.fillWithBlocks(
               world, structureBoundingBox, 6, 3, 3, 7, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 7, 2, 3, 7, 2, 4, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 6, 1, 3, 7, 1, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }
      } else if (this.roomType == 1) {
         this.fillWithBlocks(
            world, structureBoundingBox, 2, 1, 2, 2, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 2, 1, 5, 2, 3, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 1, 5, 5, 3, 5, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 5, 1, 2, 5, 3, 2, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 2, 2, 2, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 2, 2, 5, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 2, 5, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.SEA_LANTERN, 5, 2, 2, structureBoundingBox);
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 0, 1, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 1, 0, 3, 1, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 7, 1, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 6, 0, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 7, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 6, 7, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 6, 1, 0, 7, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 1, 7, 3, 1, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 1, 2, 0, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 0, 2, 1, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 1, 2, 7, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 0, 2, 6, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 6, 2, 7, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 7, 2, 6, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 6, 2, 0, structureBoundingBox);
         this.setBlockState(world, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, 7, 2, 1, structureBoundingBox);
         if (!this.roomDefinition.connections[EnumFacing.SOUTH.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 3, 0, 6, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 2, 0, 6, 2, 0, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 1, 0, 6, 1, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (!this.roomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 3, 7, 6, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 2, 7, 6, 2, 7, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 1, 1, 7, 6, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (!this.roomDefinition.connections[EnumFacing.WEST.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 3, 1, 0, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 2, 1, 0, 2, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 0, 1, 1, 0, 1, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }

         if (!this.roomDefinition.connections[EnumFacing.EAST.getIndex()]) {
            this.fillWithBlocks(
               world, structureBoundingBox, 7, 3, 1, 7, 3, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 7, 2, 1, 7, 2, 6, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
            );
            this.fillWithBlocks(
               world, structureBoundingBox, 7, 1, 1, 7, 1, 6, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
            );
         }
      } else if (this.roomType == 2) {
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 0, 0, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 0, 7, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 0, 6, 1, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 1, 7, 6, 1, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 2, 0, 0, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 2, 0, 7, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 2, 0, 6, 2, 0, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 2, 7, 6, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 3, 0, 0, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 3, 0, 7, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 3, 0, 6, 3, 0, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 1, 3, 7, 6, 3, 7, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 0, 1, 3, 0, 2, 4, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 7, 1, 3, 7, 2, 4, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 3, 1, 0, 4, 2, 0, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 3, 1, 7, 4, 2, 7, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, StructureOceanMonumentPieces$Piece.DARK_PRISMARINE, false
         );
         if (this.roomDefinition.connections[EnumFacing.SOUTH.getIndex()]) {
            this.generateWaterBox(world, structureBoundingBox, 3, 1, 0, 4, 2, 0, false);
         }

         if (this.roomDefinition.connections[EnumFacing.NORTH.getIndex()]) {
            this.generateWaterBox(world, structureBoundingBox, 3, 1, 7, 4, 2, 7, false);
         }

         if (this.roomDefinition.connections[EnumFacing.WEST.getIndex()]) {
            this.generateWaterBox(world, structureBoundingBox, 0, 1, 3, 0, 2, 4, false);
         }

         if (this.roomDefinition.connections[EnumFacing.EAST.getIndex()]) {
            this.generateWaterBox(world, structureBoundingBox, 7, 1, 3, 7, 2, 4, false);
         }
      }

      if (flag) {
         this.fillWithBlocks(
            world, structureBoundingBox, 3, 1, 3, 4, 1, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 3, 2, 3, 4, 2, 4, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, StructureOceanMonumentPieces$Piece.BASE_PRISMARINE, false
         );
         this.fillWithBlocks(
            world, structureBoundingBox, 3, 3, 3, 4, 3, 4, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, StructureOceanMonumentPieces$Piece.BRICKS_PRISMARINE, false
         );
      }

      return true;
   }

   public StructureOceanMonumentPieces$SimpleRoom(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      super(1, enumFacing, structureOceanMonumentPieces$RoomDefinition, 1, 1, 1);
      this.roomType = random.nextInt(3);
   }

   public StructureOceanMonumentPieces$SimpleRoom() {
   }
}
