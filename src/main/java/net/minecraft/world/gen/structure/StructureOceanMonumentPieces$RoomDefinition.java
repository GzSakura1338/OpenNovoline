package net.minecraft.world.gen.structure;

import net.minecraft.util.EnumFacing;

public class StructureOceanMonumentPieces$RoomDefinition {
   public int index;
   public StructureOceanMonumentPieces$RoomDefinition[] adjacentRooms = new StructureOceanMonumentPieces$RoomDefinition[6];
   public int scanIndex;
   public boolean claimed;
   public boolean[] connections = new boolean[6];
   public boolean sourceRoom;

   public boolean isSpecialRoom() {
      return this.index >= 75;
   }

   public void updateOpenings() {
      for (int i = 0; i < 6; i++) {
         this.connections[i] = this.adjacentRooms[i] != null;
      }
   }

   public void connectRooms(EnumFacing enumFacing, StructureOceanMonumentPieces$RoomDefinition structureOceanMonumentPieces$RoomDefinition) {
      this.adjacentRooms[enumFacing.getIndex()] = structureOceanMonumentPieces$RoomDefinition;
      structureOceanMonumentPieces$RoomDefinition.adjacentRooms[enumFacing.getOpposite().getIndex()] = this;
   }

   public int getOpenCount() {
      int n = 0;

      for (int i = 0; i < 6; i++) {
         if (this.connections[i]) {
            n++;
         }
      }

      return n;
   }

   public StructureOceanMonumentPieces$RoomDefinition(int index) {
      this.index = index;
   }

   public boolean findSourcePath(int n) {
      if (this.sourceRoom) {
         return true;
      } else {
         this.scanIndex = n;

         for (int i = 0; i < 6; i++) {
            if (this.adjacentRooms[i] != null
               && this.connections[i]
               && this.adjacentRooms[i].scanIndex != n
               && this.adjacentRooms[i].findSourcePath(n)) {
               return true;
            }
         }

         return false;
      }
   }
}
