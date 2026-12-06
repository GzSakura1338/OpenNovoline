package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesZDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPiecesZDoubleRoomFitHelper() {
   }

   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = structureOceanMonumentPieces$RoomDefinition;
      if (!structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()] || structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed) {
         structureOceanMonumentPieces$RoomDefinition2 = structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.SOUTH.getIndex()];
      }

      structureOceanMonumentPieces$RoomDefinition2.claimed = true;
      structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed = true;
      return new StructureOceanMonumentPiecesDoubleXYRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition2, random);
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      return structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()] && !structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed;
   }
}
