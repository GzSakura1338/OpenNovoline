package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesYZDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPiecesYZDoubleRoomFitHelper() {
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      if (structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed
         && structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.UP.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()].claimed) {
         StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition2 = structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()];
         return structureOceanMonumentPieces$RoomDefinition2.connections[EnumFacing.UP.getIndex()] && !structureOceanMonumentPieces$RoomDefinition2.adjacentRooms[EnumFacing.UP.getIndex()].claimed;
      } else {
         return false;
      }
   }

   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      structureOceanMonumentPieces$RoomDefinition.claimed = true;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].claimed = true;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.NORTH.getIndex()].adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
      return new StructureOceanMonumentPiecesDoubleYZRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition, random);
   }
}
