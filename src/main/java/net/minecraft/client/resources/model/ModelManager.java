package net.minecraft.client.resources.model;

import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.IRegistry;

public class ModelManager implements IResourceManagerReloadListener {
   private final BlockModelShapes modelProvider;
   private IBakedModel defaultModel;
   private IRegistry<ModelResourceLocation, IBakedModel> modelRegistry;
   private final TextureMap texMap;

   public IBakedModel getModel(ModelResourceLocation modelResourceLocation) {
      if (modelResourceLocation == null) {
         return this.defaultModel;
      } else {
         IBakedModel iBakedModel = this.modelRegistry.getObject(modelResourceLocation);
         return iBakedModel == null ? this.defaultModel : iBakedModel;
      }
   }

   public TextureMap getTextureMap() {
      return this.texMap;
   }

   public ModelManager(TextureMap texMap) {
      this.texMap = texMap;
      this.modelProvider = new BlockModelShapes(this);
   }

   public BlockModelShapes getBlockModelShapes() {
      return this.modelProvider;
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      ModelBakery modelBakery = new ModelBakery(iResourceManager, this.texMap, this.modelProvider);
      this.modelRegistry = modelBakery.setupModelRegistry();
      this.defaultModel = this.modelRegistry.getObject(ModelBakery.MODEL_MISSING);
      this.modelProvider.reloadModels();
   }

   public IBakedModel getMissingModel() {
      return this.defaultModel;
   }
}
