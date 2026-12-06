package net.minecraft.client.resources.model;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandom;

public class WeightedBakedModel implements IBakedModel {
   private final int totalWeight;
   private final List<WeightedBakedModel.MyWeighedRandomItem> models;
   private final IBakedModel baseModel;

   public WeightedBakedModel(List<WeightedBakedModel.MyWeighedRandomItem> list) {
      this.models = list;
      this.totalWeight = WeightedRandom.getTotalWeight(list);
      this.baseModel = ((WeightedBakedModel.MyWeighedRandomItem)list.get(0)).model;
   }

   @Override
   public ItemCameraTransforms getItemCameraTransforms() {
      return this.baseModel.getItemCameraTransforms();
   }

   @Override
   public List<BakedQuad> getFaceQuads(EnumFacing enumFacing) {
      return this.baseModel.getFaceQuads(enumFacing);
   }

   @Override
   public boolean isAmbientOcclusion() {
      return this.baseModel.isAmbientOcclusion();
   }

   @Override
   public boolean isBuiltInRenderer() {
      return this.baseModel.isBuiltInRenderer();
   }

   public IBakedModel getAlternativeModel(long l) {
      return WeightedRandom.getRandomItem(this.models, Math.abs((int)l >> 16) % this.totalWeight).model;
   }

   @Override
   public List<BakedQuad> getGeneralQuads() {
      return this.baseModel.getGeneralQuads();
   }

   @Override
   public boolean isGui3d() {
      return this.baseModel.isGui3d();
   }

   @Override
   public TextureAtlasSprite getParticleTexture() {
      return this.baseModel.getParticleTexture();
   }

   public static class Builder {
      private List<WeightedBakedModel.MyWeighedRandomItem> listItems = Lists.<WeightedBakedModel.MyWeighedRandomItem>newArrayList();

      public IBakedModel first() {
         return ((WeightedBakedModel.MyWeighedRandomItem)this.listItems.get(0)).model;
      }

      public WeightedBakedModel build() {
         Collections.sort(this.listItems);
         return new WeightedBakedModel(this.listItems);
      }

      public WeightedBakedModel.Builder add(IBakedModel iBakedModel, int n) {
         this.listItems.add(new WeightedBakedModel.MyWeighedRandomItem(iBakedModel, n));
         return this;
      }
   }

   public static class MyWeighedRandomItem extends WeightedRandom.Item implements Comparable<WeightedBakedModel.MyWeighedRandomItem> {
      public final IBakedModel model;

      public int getCountQuads() {
         int n = this.model.getGeneralQuads().size();

         for (EnumFacing enumFacing : EnumFacing.values()) {
            n += this.model.getFaceQuads(enumFacing).size();
         }

         return n;
      }

      public int compareTo(WeightedBakedModel.MyWeighedRandomItem myWeighedRandomItem) {
         return ComparisonChain.start().compare(myWeighedRandomItem.itemWeight, this.itemWeight).compare(this.getCountQuads(), myWeighedRandomItem.getCountQuads()).result();
      }

      public MyWeighedRandomItem(IBakedModel model, int itemWeight) {
         super(itemWeight);
         this.model = model;
      }

      public String toString() {
         return "MyWeighedRandomItem{weight=" + this.itemWeight + ", model=" + this.model + '}';
      }
   }
}
