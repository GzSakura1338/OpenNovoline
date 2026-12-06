package net.optifine.player;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class PlayerItemRenderer {
   private ModelRenderer modelRenderer;
   private int attachTo = 0;
   private float floatValue = 0.0F;

   public ModelRenderer getModelRenderer() {
      return this.modelRenderer;
   }

   public void render(ModelBiped modelBiped, float f) {
      ModelRenderer modelRenderer = PlayerItemModel.getAttachModel(modelBiped, this.attachTo);
      if (modelRenderer != null) {
         modelRenderer.postRender(f);
      }

      this.modelRenderer.renderWithRotation(f * this.floatValue);
   }

   public PlayerItemRenderer(int attachTo, float floatValue, ModelRenderer modelRenderer) {
      this.modelRenderer = null;
      this.attachTo = attachTo;
      this.floatValue = floatValue;
      this.modelRenderer = modelRenderer;
   }
}
