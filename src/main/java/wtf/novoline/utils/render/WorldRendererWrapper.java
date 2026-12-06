package wtf.novoline.utils.render;

import java.nio.ByteBuffer;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.VertexFormat;

public class WorldRendererWrapper {
   private WorldRenderer worldRenderer;

   public void endVertex() {
      this.worldRenderer.endVertex();
   }

   public void putColorMultiplier(float f, float f2, float f3, int n) {
      this.worldRenderer.putColorMultiplier(f, f2, f3, n);
   }

   public int getDrawMode() {
      return this.worldRenderer.getDrawMode();
   }

   public WorldRendererWrapper computeWorldRendererWrapper(float f, float f2, float f3) {
      return this.computeWorldRendererWrapper(this.worldRenderer.normal(f, f2, f3));
   }

   public ByteBuffer getByteBuffer() {
      return this.worldRenderer.getByteBuffer();
   }

   public void begin(int n, VertexFormat vertexFormat) {
      this.worldRenderer.begin(n, vertexFormat);
   }

   public void setTranslation(double d, double d2, double d3) {
      this.worldRenderer.setTranslation(d, d2, d3);
   }

   public VertexFormatWrapper getVertexFormatWrapper() {
      return new VertexFormatWrapper(this.worldRenderer.getVertexFormat());
   }

   public int getVertexCount() {
      return this.worldRenderer.getVertexCount();
   }

   public WorldRendererWrapper computeWorldRendererWrapper(float f, float f2, float f3, float f4) {
      return this.computeWorldRendererWrapper(this.worldRenderer.color(f, f2, f3, f4));
   }

   public void reset() {
      this.worldRenderer.reset();
   }

   public void putColorRGB_F4(float f, float f2, float f3) {
      this.worldRenderer.putColorRGB_F4(f, f2, f3);
   }

   public WorldRendererWrapper computeWorldRendererWrapper(double d, double d2, double d3) {
      return this.computeWorldRendererWrapper(this.worldRenderer.pos(d, d2, d3));
   }

   public void sortVertexData(float f, float f2, float f3) {
      this.worldRenderer.sortVertexData(f, f2, f3);
   }

   public WorldRendererWrapper computeWorldRendererWrapper(double d, double d2) {
      return this.computeWorldRendererWrapper(this.worldRenderer.tex(d, d2));
   }

   public void putColor4(int n) {
      this.worldRenderer.putColor4(n);
   }

   public WorldRendererWrapper(WorldRenderer worldRenderer) {
      this.worldRenderer = worldRenderer;
   }

   public void putColorRGB_F(float f, float f2, float f3, int n) {
      this.worldRenderer.putColorRGB_F(f, f2, f3, n);
   }

   public void addVertexData(int[] nArray) {
      this.worldRenderer.addVertexData(nArray);
   }

   public WorldRendererWrapper computeWorldRendererWrapper(int n, int n2) {
      return this.computeWorldRendererWrapper(this.worldRenderer.lightmap(n, n2));
   }

   public void putPosition(double d, double d2, double d3) {
      this.worldRenderer.putPosition(d, d2, d3);
   }

   public void noColor() {
      this.worldRenderer.noColor();
   }

   public WorldRendererWrapper computeWorldRendererWrapper(WorldRenderer worldRenderer) {
      this.worldRenderer = worldRenderer;
      return this;
   }

   public void finishDrawing() {
      this.worldRenderer.finishDrawing();
   }

   public void putNormal(float f, float f2, float f3) {
      this.worldRenderer.putNormal(f, f2, f3);
   }

   public WorldRendererWrapper computeWorldRendererWrapper(int n, int n2, int n3, int n4) {
      return this.computeWorldRendererWrapper(this.worldRenderer.color(n, n2, n3, n4));
   }

   public void putBrightness4(int n, int n2, int n3, int n4) {
      this.worldRenderer.putBrightness4(n, n2, n3, n4);
   }

   public void setVertexState(WorldRenderer.State state) {
      this.worldRenderer.setVertexState(state);
   }
}
