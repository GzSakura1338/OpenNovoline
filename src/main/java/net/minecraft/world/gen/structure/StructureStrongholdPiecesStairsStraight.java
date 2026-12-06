package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;

public class StructureStrongholdPiecesStairsStraight extends StructureStrongholdPieces.Stronghold {
   public static StructureStrongholdPiecesStairsStraight createPiece(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
      StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -7, 0, 5, 11, 8, enumFacing);
      return StructureStrongholdPieces.Stronghold.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null
         ? new StructureStrongholdPiecesStairsStraight(n4, random, structureBoundingBox, enumFacing)
         : null;
   }

   public StructureStrongholdPiecesStairsStraight() {
   }

   @Override
   public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
      this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)structureComponent, list, random, 1, 1);
   }

   public StructureStrongholdPiecesStairsStraight(int componentType, Random random, StructureBoundingBox boundingBox, EnumFacing coordBaseMode) {
      super(componentType);
      this.coordBaseMode = coordBaseMode;
      this.entryDoor = this.getRandomDoor(random);
      this.boundingBox = boundingBox;
   }

   @Override
   public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
      if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
         return false;
      } else {
         this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 10, 7, true, random, StructureStrongholdPieces.getStrongholdStones());
         this.placeDoor(world, random, structureBoundingBox, this.entryDoor, 1, 7, 0);
         this.placeDoor(world, random, structureBoundingBox, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 7);
         int n = this.getMetadataWithOffset(Blocks.stone_stairs, 2);

         for (int i = 0; i < 6; i++) {
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 1, 6 - i, 1 + i, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 2, 6 - i, 1 + i, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 3, 6 - i, 1 + i, structureBoundingBox);
            if (i < 5) {
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5 - i, 1 + i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 5 - i, 1 + i, structureBoundingBox);
               this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 5 - i, 1 + i, structureBoundingBox);
            }
         }

         return true;
      }
   }
}
