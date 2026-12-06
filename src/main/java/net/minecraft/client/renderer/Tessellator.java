package net.minecraft.client.renderer;

public class Tessellator {
   private static final Tessellator instance = new Tessellator(2097152);
   private WorldRenderer worldRenderer;
   private WorldVertexBufferUploader vboUploader = new WorldVertexBufferUploader();

   public Tessellator(int n) {
      this.worldRenderer = new WorldRenderer(n);
   }

   public WorldRenderer getWorldRenderer() {
      return this.worldRenderer;
   }

   public void draw() {
      this.worldRenderer.finishDrawing();
      this.vboUploader.draw(this.worldRenderer);
   }

   public static Tessellator getInstance() {
      return instance;
   }
}
