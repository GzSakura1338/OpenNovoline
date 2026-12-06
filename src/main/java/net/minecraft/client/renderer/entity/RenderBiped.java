package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBiped<T extends EntityLiving> extends RenderLiving<T> {
   private static final ResourceLocation DEFAULT_RES_LOC = new ResourceLocation("textures/entity/steve.png");
   public float modelScale;
   public ModelBiped modelBipedMain;

   public RenderBiped(RenderManager renderManager, ModelBiped mainModel, float shadowSize) {
      this(renderManager, mainModel, shadowSize, 1.0F);
      this.addLayer(new LayerHeldItem(this));
   }

   public RenderBiped(RenderManager renderManager, ModelBiped mainModel, float shadowSize, float modelScale) {
      super(renderManager, mainModel, shadowSize);
      this.modelBipedMain = mainModel;
      this.modelScale = modelScale;
      this.addLayer(new LayerCustomHead(mainModel.bipedHead));
   }

   @Override
   public void transformHeldFull3DItemLayer() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   public ResourceLocation getEntityTexture(T t) {
      return DEFAULT_RES_LOC;
   }
}
