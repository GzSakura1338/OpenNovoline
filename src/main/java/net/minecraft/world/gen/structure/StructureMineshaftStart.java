package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;

public class StructureMineshaftStart extends StructureStart {
   public StructureMineshaftStart(World world, Random random, int chunkPosX, int chunkPosZ) {
      super(chunkPosX, chunkPosZ);
      StructureMineshaftPieces.Room room = new StructureMineshaftPieces.Room(0, random, (chunkPosX << 4) + 2, (chunkPosZ << 4) + 2);
      this.components.add(room);
      room.buildComponent(room, this.components, random);
      this.updateBoundingBox();
      this.markAvailableHeight(world, random, 10);
   }

   public StructureMineshaftStart() {
   }
}
