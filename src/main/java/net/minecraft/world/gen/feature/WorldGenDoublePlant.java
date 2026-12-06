package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenDoublePlant extends WorldGenerator {
   private BlockDoublePlant.EnumPlantType plantType;

   public void setPlantType(BlockDoublePlant.EnumPlantType enumPlantType) {
      this.plantType = enumPlantType;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      boolean flag = false;

      for (int i = 0; i < 64; i++) {
         BlockPos blockPos2 = blockPos.add(random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8));
         if (world.isAirBlock(blockPos2) && (!world.provider.getHasNoSky() || blockPos2.getY() < 254) && Blocks.double_plant.canPlaceBlockAt(world, blockPos2)) {
            Blocks.double_plant.placeAt(world, blockPos2, this.plantType, 2);
            flag = true;
         }
      }

      return flag;
   }
}
