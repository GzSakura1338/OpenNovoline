package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesXDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      structureOceanMonumentPieces$RoomDefinition.claimed = true;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].claimed = true;
      return new StructureOceanMonumentPiecesDoubleXRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition, random);
   }

   public StructureOceanMonumentPiecesXDoubleRoomFitHelper() {
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      return structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.EAST.getIndex()] && !structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.EAST.getIndex()].claimed;
   }
}
