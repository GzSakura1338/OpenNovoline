package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockStoneBrick;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.structure.StructureComponent;

public class StructureStrongholdPiecesStones extends StructureComponent.BlockSelector {

   public StructureStrongholdPiecesStones() {
   }

   @Override
   public void selectBlocks(Random random, int n, int n2, int n3, boolean flag) {
      if (flag) {
         float f = random.nextFloat();
         if (f < 0.2F) {
            this.blockstate = Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CRACKED_META);
         } else if (f < 0.5F) {
            this.blockstate = Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.MOSSY_META);
         } else if (f < 0.55F) {
            this.blockstate = Blocks.monster_egg.getStateFromMeta(BlockSilverfish.EnumType.STONEBRICK.getMetadata());
         } else {
            this.blockstate = Blocks.stonebrick.getDefaultState();
         }
      } else {
         this.blockstate = Blocks.air.getDefaultState();
      }
   }
}
