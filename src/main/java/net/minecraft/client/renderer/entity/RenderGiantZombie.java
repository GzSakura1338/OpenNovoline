package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGiantZombie extends RenderLiving<EntityGiantZombie> {
   private static final ResourceLocation zombieTextures = new ResourceLocation("textures/entity/zombie/zombie.png");
   private float scale;

   @Override
   public void transformHeldFull3DItemLayer() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   public ResourceLocation getEntityTexture(EntityGiantZombie entityGiantZombie) {
      return zombieTextures;
   }

   public void preRenderCallback(EntityGiantZombie entityGiantZombie, float f) {
      GL11.glScalef(this.scale, this.scale, this.scale);
   }

   public RenderGiantZombie(RenderManager renderManager, ModelBase mainModel, float f, float f2) {
      super(renderManager, mainModel, f * f2);
      this.scale = f2;
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerBipedArmor(this) {
         @Override
         public void initArmor() {
            this.modelLeggings = new ModelZombie(0.5F, true);
            this.modelArmor = new ModelZombie(1.0F, true);
         }
      });
   }
}
