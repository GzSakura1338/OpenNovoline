package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.ResourceLocation;

public class RenderLightningBolt extends Render<EntityLightningBolt> {
   public ResourceLocation getEntityTexture(EntityLightningBolt entityLightningBolt) {
      return null;
   }

   public RenderLightningBolt(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(EntityLightningBolt entityLightningBolt, double d, double d2, double d3, float f, float f2) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 1);
      double[] dArray = new double[8];
      double[] dArray2 = new double[8];
      double d4 = 0.0;
      double d5 = 0.0;
      Random random = new Random(entityLightningBolt.boltVertex);

      for (int i = 7; i >= 0; i--) {
         dArray[i] = d4;
         dArray2[i] = d5;
         d4 += random.nextInt(11) - 5;
         d5 += random.nextInt(11) - 5;
      }

      for (int j = 0; j < 4; j++) {
         Random random2 = new Random(entityLightningBolt.boltVertex);

         for (int k = 0; k < 3; k++) {
            int n = 7;
            int n2 = 0;
            if (k > 0) {
               n = 7 - k;
            }

            if (k > 0) {
               n2 = n - 2;
            }

            double d6 = dArray[n] - d4;
            double d7 = dArray2[n] - d5;

            for (int l = n; l >= n2; l--) {
               double d8 = d6;
               double d9 = d7;
               if (k == 0) {
                  d6 += random2.nextInt(11) - 5;
                  d7 += random2.nextInt(11) - 5;
               } else {
                  d6 += random2.nextInt(31) - 15;
                  d7 += random2.nextInt(31) - 15;
               }

               worldRenderer.begin(5, DefaultVertexFormats.POSITION_COLOR);
               double d10 = 0.1 + j * 0.2;
               if (k == 0) {
                  d10 *= l * 0.1 + 1.0;
               }

               double d11 = 0.1 + j * 0.2;
               if (k == 0) {
                  d11 *= (l - 1) * 0.1 + 1.0;
               }

               for (int m = 0; m < 5; m++) {
                  double d12 = d + 0.5 - d10;
                  double d13 = d3 + 0.5 - d10;
                  if (m == 1 || m == 2) {
                     d12 += d10 * 2.0;
                  }

                  if (m == 2 || m == 3) {
                     d13 += d10 * 2.0;
                  }

                  double d14 = d + 0.5 - d11;
                  double d15 = d3 + 0.5 - d11;
                  if (m == 1 || m == 2) {
                     d14 += d11 * 2.0;
                  }

                  if (m == 2 || m == 3) {
                     d15 += d11 * 2.0;
                  }

                  worldRenderer.pos(d14 + d6, d2 + l * 16, d15 + d7).color(0.45F, 0.45F, 0.5F, 0.3F).endVertex();
                  worldRenderer.pos(d12 + d8, d2 + (l + 1) * 16, d13 + d9).color(0.45F, 0.45F, 0.5F, 0.3F).endVertex();
               }

               tessellator.draw();
            }
         }
      }

      GlStateManager.disableBlend();
      GlStateManager.enableLighting();
      GlStateManager.enableTexture2D();
   }
}
