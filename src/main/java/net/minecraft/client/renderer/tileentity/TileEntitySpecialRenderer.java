package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class TileEntitySpecialRenderer<T extends TileEntity> {
   public static final ResourceLocation[] DESTROY_STAGES = new ResourceLocation[]{
      new ResourceLocation("textures/blocks/destroy_stage_0.png"),
      new ResourceLocation("textures/blocks/destroy_stage_1.png"),
      new ResourceLocation("textures/blocks/destroy_stage_2.png"),
      new ResourceLocation("textures/blocks/destroy_stage_3.png"),
      new ResourceLocation("textures/blocks/destroy_stage_4.png"),
      new ResourceLocation("textures/blocks/destroy_stage_5.png"),
      new ResourceLocation("textures/blocks/destroy_stage_6.png"),
      new ResourceLocation("textures/blocks/destroy_stage_7.png"),
      new ResourceLocation("textures/blocks/destroy_stage_8.png"),
      new ResourceLocation("textures/blocks/destroy_stage_9.png")
   };
   public TileEntityRendererDispatcher rendererDispatcher;

   public abstract void renderTileEntityAt(T t, double d, double d2, double d3, float f, int n);

   public World getWorld() {
      return this.rendererDispatcher.worldObj;
   }

   public boolean forceTileEntityRender() {
      return false;
   }

   public void setRendererDispatcher(TileEntityRendererDispatcher tileEntityRendererDispatcher) {
      this.rendererDispatcher = tileEntityRendererDispatcher;
   }

   public void bindTexture(ResourceLocation resourceLocation) {
      TextureManager textureManager = this.rendererDispatcher.renderEngine;
      if (textureManager != null) {
         textureManager.bindTexture(resourceLocation);
      }
   }

   public FontRenderer getFontRenderer() {
      return this.rendererDispatcher.getFontRenderer();
   }
}
