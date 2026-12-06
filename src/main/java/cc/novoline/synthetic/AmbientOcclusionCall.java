package cc.novoline.synthetic;

import java.util.BitSet;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;

public class AmbientOcclusionCall {
   public static void handleAmbientOcclusionFace(
      BlockModelRenderer.AmbientOcclusionFace ambientOcclusionFace, IBlockAccess iBlockAccess, Block block, BlockPos blockPos, EnumFacing enumFacing, float[] fArray, BitSet bitSet
   ) {
      ambientOcclusionFace.updateVertexBrightness(iBlockAccess, block, blockPos, enumFacing, fArray, bitSet);
   }
}
