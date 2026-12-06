package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$MonumentRoomFitHelper;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$Piece;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$RoomDefinition;
import net.minecraft.world.gen.structure.StructureOceanMonumentPieces$SimpleRoom;

public class StructureOceanMonumentPiecesFitSimpleRoomHelper implements StructureOceanMonumentPieces$MonumentRoomFitHelper {
   @Override
   public StructureOceanMonumentPieces$Piece createPiece(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition, Random random) {
      structureOceanMonumentPieces$RoomDefinition.claimed = true;
      return new StructureOceanMonumentPieces$SimpleRoom(enumFacing, structureOceanMonumentPieces$RoomDefinition, random);
   }

   public StructureOceanMonumentPiecesFitSimpleRoomHelper() {
   }

   @Override
   public boolean canFit(StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      return true;
   }
}
