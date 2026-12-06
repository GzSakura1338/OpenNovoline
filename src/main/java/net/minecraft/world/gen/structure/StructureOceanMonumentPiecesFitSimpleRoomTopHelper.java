package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;

public class StructureOceanMonumentPiecesFitSimpleRoomTopHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      structureOceanMonumentPieces$RoomDefinition.claimed = true;
      return new StructureOceanMonumentPiecesSimpleTopRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition, random);
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      return !structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.WEST.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.EAST.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.NORTH.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.SOUTH.getIndex()]
         && !structureOceanMonumentPieces$RoomDefinition.connections[EnumFacing.UP.getIndex()];
   }

   public StructureOceanMonumentPiecesFitSimpleRoomTopHelper() {
   }
}
