package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesYDoubleRoomFitHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   public StructureOceanMonumentPiecesYDoubleRoomFitHelper() {
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      return structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.UP.getIndex()] && !structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()].claimed;
   }

   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      structureOceanMonumentPieces$RoomDefinition.claimed = true;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[EnumFacing.UP.getIndex()].claimed = true;
      return new StructureOceanMonumentPiecesDoubleYRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition, random);
   }
}
