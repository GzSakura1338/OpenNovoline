package wtf.novoline.module.visuals;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.utils.render.RenderUtils;

public class WingsModel extends ModelBase {
   private static final Map MAP = new HashMap(13);
   private boolean flag;
   private ResourceLocation resourceLocation;
   private ModelRenderer modelRenderer;
   private ModelRenderer modelRenderer2;
   private Minecraft minecraft = Minecraft.getMinecraft();

   public void handleEntityPlayer(EntityPlayer entityPlayer, float f, int n, Color color) {
      double d = n / 100.0;
      double d2 = this.calculateAmount(entityPlayer.prevRenderYawOffset, entityPlayer.renderYawOffset, f);
      GL11.glPushMatrix();
      GL11.glScaled(-d, -d, d);
      GL11.glRotated(180.0 + d2, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -(this.flag ? 1.45 : 1.25) / d, 0.0);
      GL11.glTranslated(0.0, 0.0, 0.2 / d);
      if (entityPlayer.isSneaking()) {
         GL11.glTranslated(0.0, 0.125 / d, 0.0);
      }

      RenderUtils.glColor(color);
      this.minecraft.getTextureManager().bindTexture(this.resourceLocation);

      for (int i = 0; i < 2; i++) {
         GL11.glEnable(2884);
         float f2 = (float)(System.currentTimeMillis() % 1000L) / 1000.0F * (float) Math.PI * 2.0F;
         this.modelRenderer2.rotateAngleX = (float)Math.toRadians(-80.0) - (float)Math.cos(f2) * 0.2F;
         this.modelRenderer2.rotateAngleY = (float)Math.toRadians(20.0) + (float)Math.sin(f2) * 0.4F;
         this.modelRenderer2.rotateAngleZ = (float)Math.toRadians(20.0);
         this.modelRenderer.rotateAngleZ = -((float)(Math.sin(f2 + 2.0F) + 0.5)) * 0.75F;
         this.modelRenderer2.renderWithRotation(0.0625F);
         GL11.glScalef(-1.0F, 1.0F, 1.0F);
         if (i == 0) {
            GL11.glCullFace(1028);
         }
      }

      GL11.glCullFace(1029);
      GL11.glDisable(2884);
      GL11.glColor3f(255.0F, 255.0F, 255.0F);
      GL11.glPopMatrix();
   }

   private float calculateAmount(float f, float f2, float f3) {
      float f4 = (f + (f2 - f) * f3) % 360.0F;
      if (f4 < 0.0F) {
         f4 += 360.0F;
      }

      return f4;
   }

   public WingsModel() {
      this.resourceLocation = new ResourceLocation("novoline/wings/wings.png");
      this.setTextureOffset("wing.bone", 0, 0);
      this.setTextureOffset("wing.skin", -10, 8);
      this.setTextureOffset("wingtip.bone", 0, 5);
      this.setTextureOffset("wingtip.skin", -10, 18);
      this.modelRenderer2 = new ModelRenderer(this, "wing");
      this.modelRenderer2.setTextureSize(30, 30);
      this.modelRenderer2.setRotationPoint(-2.0F, 0.0F, 0.0F);
      this.modelRenderer2.addBox("bone", -10.0F, -1.0F, -1.0F, 10, 2, 2);
      this.modelRenderer2.addBox("skin", -10.0F, 0.0F, 0.5F, 10, 0, 10);
      this.modelRenderer = new ModelRenderer(this, "wingtip");
      this.modelRenderer.setTextureSize(30, 30);
      this.modelRenderer.setRotationPoint(-10.0F, 0.0F, 0.0F);
      this.modelRenderer.addBox("bone", -10.0F, -0.5F, -0.5F, 10, 1, 1);
      this.modelRenderer.addBox("skin", -10.0F, 0.0F, 0.5F, 10, 0, 10);
      this.modelRenderer2.addChild(this.modelRenderer);
   }
}
