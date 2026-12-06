package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEnderCrystal extends Render<EntityEnderCrystal> {
   private static final ResourceLocation enderCrystalTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal.png");
   private ModelBase modelEnderCrystal = new ModelEnderCrystal(0.0F);

   public RenderEnderCrystal(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize = 0.5F;
   }

   public void doRender(EntityEnderCrystal entityEnderCrystal, double d, double d2, double d3, float f, float f2) {
      float f3 = entityEnderCrystal.innerRotation + f2;
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      this.bindTexture(enderCrystalTextures);
      float f4 = MathHelper.sin(f3 * 0.2F) / 2.0F + 0.5F;
      f4 = f4 * f4 + f4;
      this.modelEnderCrystal.render(entityEnderCrystal, 0.0F, f3 * 3.0F, f4 * 0.2F, 0.0F, 0.0F, 0.0625F);
      GL11.glPopMatrix();
      super.doRender(entityEnderCrystal, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityEnderCrystal entityEnderCrystal) {
      return enderCrystalTextures;
   }
}
