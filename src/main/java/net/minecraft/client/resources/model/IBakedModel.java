package net.minecraft.client.resources.model;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public interface IBakedModel {
   boolean isAmbientOcclusion();

   List<BakedQuad> getFaceQuads(EnumFacing enumFacing);

   List<BakedQuad> getGeneralQuads();

   TextureAtlasSprite getParticleTexture();

   ItemCameraTransforms getItemCameraTransforms();

   boolean isGui3d();

   boolean isBuiltInRenderer();
}
