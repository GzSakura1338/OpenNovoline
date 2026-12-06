package net.minecraft.realms;

import net.minecraft.client.renderer.Tessellator;
import wtf.novoline.utils.render.VertexFormatWrapper;
import wtf.novoline.utils.render.WorldRendererWrapper;

public class Tezzelator {
   public static Tessellator tessellator = Tessellator.getInstance();
   public static final Tezzelator tezzelator = new Tezzelator();

   public void handleNumber(int n, VertexFormatWrapper vertexFormatWrapper) {
      tessellator.getWorldRenderer().begin(n, vertexFormatWrapper.getVertexFormat());
   }

   public void run() {
      tessellator.draw();
   }

   public void handleAmount(double d, double d2, double d3) {
      tessellator.getWorldRenderer().setTranslation(d, d2, d3);
   }

   public void handleNumber(short s, short s2) {
      tessellator.getWorldRenderer().lightmap(s, s2);
   }

   public Tezzelator computeTezzelator(double d, double d2) {
      tessellator.getWorldRenderer().tex(d, d2);
      return this;
   }

   public void handleAmount(float f, float f2, float f3) {
      tessellator.getWorldRenderer().normal(f, f2, f3);
   }

   public WorldRendererWrapper computeWorldRendererWrapper(int n, int n2, int n3, int n4) {
      return new WorldRendererWrapper(tessellator.getWorldRenderer().color(n, n2, n3, n4));
   }

   public void handleAmount(float f, float f2, float f3, float f4) {
      tessellator.getWorldRenderer().color(f, f2, f3, f4);
   }

   public Tezzelator computeTezzelator(double d, double d2, double d3) {
      tessellator.getWorldRenderer().pos(d, d2, d3);
      return this;
   }

   public void run2() {
      tessellator.getWorldRenderer().endVertex();
   }
}
