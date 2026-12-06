package net.minecraft.client.renderer.chunk;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ListedRenderChunk extends RenderChunk {
   private final int baseDisplayList = GLAllocation.generateDisplayLists(EnumWorldBlockLayer.values().length);

   @Override
   public void deleteGlResources() {
      super.deleteGlResources();
      GL11.glDeleteLists(this.baseDisplayList, EnumWorldBlockLayer.values().length);
   }

   public ListedRenderChunk(World world, RenderGlobal renderGlobal, BlockPos blockPos, int index) {
      super(world, renderGlobal, blockPos, index);
   }

   public int getDisplayList(EnumWorldBlockLayer enumWorldBlockLayer, CompiledChunk compiledChunk) {
      return !compiledChunk.isLayerEmpty(enumWorldBlockLayer) ? this.baseDisplayList + enumWorldBlockLayer.ordinal() : -1;
   }
}
