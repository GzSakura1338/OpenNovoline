package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.renderer.entity.layers.LayerCreeperCharge;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCreeper extends RenderLiving<EntityCreeper> {
   private static final ResourceLocation creeperTextures = new ResourceLocation("textures/entity/creeper/creeper.png");

   public ResourceLocation getEntityTexture(EntityCreeper entityCreeper) {
      return creeperTextures;
   }

   public void preRenderCallback(EntityCreeper entityCreeper, float f) {
      float f2 = entityCreeper.getCreeperFlashIntensity(f);
      float f3 = 1.0F + MathHelper.sin(f2 * 100.0F) * f2 * 0.01F;
      f2 = MathHelper.clamp_float(f2, 0.0F, 1.0F);
      f2 *= f2;
      f2 *= f2;
      float f4 = (1.0F + f2 * 0.4F) * f3;
      float f5 = (1.0F + f2 * 0.1F) / f3;
      GL11.glScalef(f4, f5, f4);
   }

   public RenderCreeper(RenderManager renderManager) {
      super(renderManager, new ModelCreeper(), 0.5F);
      this.addLayer(new LayerCreeperCharge(this));
   }

   public int getColorMultiplier(EntityCreeper entityCreeper, float f, float f2) {
      float f3 = entityCreeper.getCreeperFlashIntensity(f2);
      if ((int)(f3 * 10.0F) % 2 == 0) {
         return 0;
      } else {
         int n = (int)(f3 * 0.2F * 255.0F);
         n = MathHelper.clamp_int(n, 0, 255);
         return n << 24 | 16777215;
      }
   }
}
