package net.minecraft.client.resources.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BreakingFour;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public class SimpleBakedModel implements IBakedModel {
   public final List<BakedQuad> generalQuads;
   public final boolean gui3d;
   public final List<List<BakedQuad>> faceQuads;
   public final ItemCameraTransforms cameraTransforms;
   public final boolean ambientOcclusion;
   public final TextureAtlasSprite texture;

   @Override
   public List<BakedQuad> getGeneralQuads() {
      return this.generalQuads;
   }

   public SimpleBakedModel(List<BakedQuad> generalQuads, List<List<BakedQuad>> faceQuads, boolean ambientOcclusion, boolean gui3d, TextureAtlasSprite texture, ItemCameraTransforms cameraTransforms) {
      this.generalQuads = generalQuads;
      this.faceQuads = faceQuads;
      this.ambientOcclusion = ambientOcclusion;
      this.gui3d = gui3d;
      this.texture = texture;
      this.cameraTransforms = cameraTransforms;
   }

   @Override
   public boolean isGui3d() {
      return this.gui3d;
   }

   @Override
   public List<BakedQuad> getFaceQuads(EnumFacing enumFacing) {
      return (List<BakedQuad>)this.faceQuads.get(enumFacing.ordinal());
   }

   @Override
   public ItemCameraTransforms getItemCameraTransforms() {
      return this.cameraTransforms;
   }

   @Override
   public boolean isAmbientOcclusion() {
      return this.ambientOcclusion;
   }

   @Override
   public TextureAtlasSprite getParticleTexture() {
      return this.texture;
   }

   @Override
   public boolean isBuiltInRenderer() {
      return false;
   }

   public static class Builder {
      private final List<BakedQuad> builderGeneralQuads = Lists.<BakedQuad>newArrayList();
      private boolean builderGui3d;
      private ItemCameraTransforms builderCameraTransforms;
      private TextureAtlasSprite builderTexture;
      private final boolean builderAmbientOcclusion;
      private final List<List<BakedQuad>> builderFaceQuads = Lists.<List<BakedQuad>>newArrayListWithCapacity(6);

      public SimpleBakedModel.Builder setTexture(TextureAtlasSprite textureAtlasSprite) {
         this.builderTexture = textureAtlasSprite;
         return this;
      }

      private void addGeneralBreakingFours(IBakedModel iBakedModel, TextureAtlasSprite textureAtlasSprite) {
         for (BakedQuad bakedQuad : iBakedModel.getGeneralQuads()) {
            this.addGeneralQuad(new BreakingFour(bakedQuad, textureAtlasSprite));
         }
      }

      public SimpleBakedModel.Builder addFaceQuad(EnumFacing enumFacing, BakedQuad bakedQuad) {
         ((List)this.builderFaceQuads.get(enumFacing.ordinal())).add(bakedQuad);
         return this;
      }

      private void addFaceBreakingFours(IBakedModel iBakedModel, TextureAtlasSprite textureAtlasSprite, EnumFacing enumFacing) {
         for (BakedQuad bakedQuad : iBakedModel.getFaceQuads(enumFacing)) {
            this.addFaceQuad(enumFacing, new BreakingFour(bakedQuad, textureAtlasSprite));
         }
      }

      public Builder(ModelBlock modelBlock) {
         this(modelBlock.isAmbientOcclusion(), modelBlock.isGui3d(), modelBlock.getAllTransforms());
      }

      private Builder(boolean builderAmbientOcclusion, boolean builderGui3d, ItemCameraTransforms builderCameraTransforms) {
         for (EnumFacing enumFacing : EnumFacing.values()) {
            this.builderFaceQuads.add(Lists.newArrayList());
         }

         this.builderAmbientOcclusion = builderAmbientOcclusion;
         this.builderGui3d = builderGui3d;
         this.builderCameraTransforms = builderCameraTransforms;
      }

      public IBakedModel makeBakedModel() {
         if (this.builderTexture == null) {
            throw new RuntimeException("Missing particle!");
         } else {
            return new SimpleBakedModel(
               this.builderGeneralQuads,
               this.builderFaceQuads,
               this.builderAmbientOcclusion,
               this.builderGui3d,
               this.builderTexture,
               this.builderCameraTransforms
            );
         }
      }

      public Builder(IBakedModel iBakedModel, TextureAtlasSprite textureAtlasSprite) {
         this(iBakedModel.isAmbientOcclusion(), iBakedModel.isGui3d(), iBakedModel.getItemCameraTransforms());
         this.builderTexture = iBakedModel.getParticleTexture();

         for (EnumFacing enumFacing : EnumFacing.values()) {
            this.addFaceBreakingFours(iBakedModel, textureAtlasSprite, enumFacing);
         }

         this.addGeneralBreakingFours(iBakedModel, textureAtlasSprite);
      }

      public SimpleBakedModel.Builder addGeneralQuad(BakedQuad bakedQuad) {
         this.builderGeneralQuads.add(bakedQuad);
         return this;
      }
   }
}
