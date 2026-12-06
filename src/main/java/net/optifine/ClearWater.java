package net.optifine;

import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;

public class ClearWater {
   public static void updateWaterOpacity(GameSettings gameSettings, World world) {
      if (gameSettings != null) {
         int n = 3;
         if (gameSettings.ofClearWater) {
            n = 1;
         }

         BlockLeavesBase.handleBlock(Blocks.water, n);
         BlockLeavesBase.handleBlock(Blocks.flowing_water, n);
      }

      if (world != null) {
         IChunkProvider chunkProvider = world.getChunkProvider();
         if (chunkProvider != null) {
            Entity renderViewEntity = Config.getMinecraft().getRenderViewEntity();
            if (renderViewEntity != null) {
               int n2 = (int)renderViewEntity.posX / 16;
               int n3 = (int)renderViewEntity.posZ / 16;
               int n4 = n2 - 512;
               int n5 = n2 + 512;
               int n6 = n3 - 512;
               int n7 = n3 + 512;
               int n8 = 0;

               for (int i = n4; i < n5; i++) {
                  for (int j = n6; j < n7; j++) {
                     if (chunkProvider.chunkExists(i, j)) {
                        Chunk chunk = chunkProvider.provideChunk(i, j);
                        if (chunk != null && !(chunk instanceof EmptyChunk)) {
                           int n9 = i << 4;
                           int n10 = j << 4;
                           int n11 = n9 + 16;
                           int n12 = n10 + 16;
                           BlockPosM blockPosM = new BlockPosM(0, 0, 0);
                           BlockPosM blockPosM2 = new BlockPosM(0, 0, 0);

                           for (int k = n9; k < n11; k++) {
                              for (int l = n10; l < n12; l++) {
                                 blockPosM.setXyz(k, 0, l);
                                 BlockPos blockPos = world.getPrecipitationHeight(blockPosM);

                                 for (int m = 0; m < blockPos.getY(); m++) {
                                    blockPosM2.setXyz(k, m, l);
                                    IBlockState iBlockState = world.getBlockState(blockPosM2);
                                    if (iBlockState.getBlock().getMaterial() == Material.water) {
                                       world.markBlocksDirtyVertical(k, l, blockPosM2.getY(), blockPos.getY());
                                       n8++;
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (n8 > 0) {
                  String string = "server";
                  if (Config.isMinecraftThread()) {
                     string = "client";
                  }

                  Config.handleText("ClearWater (" + string + ") relighted " + n8 + " chunks");
               }
            }
         }
      }
   }
}
