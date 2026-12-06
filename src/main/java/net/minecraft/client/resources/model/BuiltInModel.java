package net.minecraft.client.resources.model;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public class BuiltInModel implements IBakedModel {
   private ItemCameraTransforms cameraTransforms;

   @Override
   public boolean isGui3d() {
      return true;
   }

   @Override
   public boolean isBuiltInRenderer() {
      return true;
   }

   @Override
   public boolean isAmbientOcclusion() {
      return false;
   }

   @Override
   public List<BakedQuad> getFaceQuads(EnumFacing enumFacing) {
      return null;
   }

   @Override
   public ItemCameraTransforms getItemCameraTransforms() {
      return this.cameraTransforms;
   }

   @Override
   public List<BakedQuad> getGeneralQuads() {
      return null;
   }

   public BuiltInModel(ItemCameraTransforms cameraTransforms) {
      this.cameraTransforms = cameraTransforms;
   }

   @Override
   public TextureAtlasSprite getParticleTexture() {
      return null;
   }
}
