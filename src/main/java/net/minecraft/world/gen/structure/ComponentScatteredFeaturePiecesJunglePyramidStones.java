package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.structure.StructureComponent;

public class ComponentScatteredFeaturePiecesJunglePyramidStones extends StructureComponent.BlockSelector {
   @Override
   public void selectBlocks(Random random, int n, int n2, int n3, boolean flag) {
      if (random.nextFloat() < 0.4F) {
         this.blockstate = Blocks.cobblestone.getDefaultState();
      } else {
         this.blockstate = Blocks.mossy_cobblestone.getDefaultState();
      }
   }

   public ComponentScatteredFeaturePiecesJunglePyramidStones() {
   }
}
