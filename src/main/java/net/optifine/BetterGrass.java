package net.optifine;

import net.optifine.model.BlockModelUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockMycelium;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;

public class BetterGrass {
   private static IBakedModel modelCubeGrass = new SimpleBakedModel(
      new ArrayList(), new ArrayList(), false, false, (TextureAtlasSprite)null, (ItemCameraTransforms)null
   );
   private static IBakedModel modelCubeMycelium = null;
   private static IBakedModel modelCubePodzol = null;
   private static IBakedModel modelCubeSnow = null;

   public static List createList(IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, List list) {
      if (enumFacing == EnumFacing.UP || enumFacing == EnumFacing.DOWN) {
         return list;
      } else if (block instanceof BlockMycelium) {
         return Config.isEnabled3()
            ? (getBlockAt(blockPos.down(), enumFacing, iBlockAccess) == Blocks.mycelium ? modelCubeMycelium.getFaceQuads(enumFacing) : list)
            : modelCubeMycelium.getFaceQuads(enumFacing);
      } else {
         if (block instanceof BlockGrass) {
            Block block2 = iBlockAccess.getBlockState(blockPos.up()).getBlock();
            boolean flag = block2 == Blocks.snow || block2 == Blocks.snow_layer;
            if (!Config.isEnabled3()) {
               if (flag) {
                  return modelCubePodzol.getFaceQuads(enumFacing);
               }

               return modelCubeSnow.getFaceQuads(enumFacing);
            }

            if (flag) {
               if (getBlockAt(blockPos, enumFacing, iBlockAccess) == Blocks.snow_layer) {
                  return modelCubePodzol.getFaceQuads(enumFacing);
               }
            } else if (getBlockAt(blockPos.down(), enumFacing, iBlockAccess) == Blocks.grass) {
               return modelCubeSnow.getFaceQuads(enumFacing);
            }
         }

         return list;
      }
   }

   private static Block getBlockAt(BlockPos blockPos, EnumFacing enumFacing, IBlockAccess iBlockAccess) {
      BlockPos blockPos2 = blockPos.offset(enumFacing);
      return iBlockAccess.getBlockState(blockPos2).getBlock();
   }

   public static void update() {
      modelCubeSnow = BlockModelUtils.makeModelCube("minecraft:blocks/grass_top", 0);
      modelCubePodzol = BlockModelUtils.makeModelCube("minecraft:blocks/snow", -1);
      modelCubeMycelium = BlockModelUtils.makeModelCube("minecraft:blocks/mycelium_top", -1);
   }
}
