package wtf.novoline.utils.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import wtf.novoline.utils.render.VertexElementWrapper;

public class VertexFormatWrapper {
   private VertexFormat vertexFormat;

   public int getElementCount() {
      return this.vertexFormat.getElementCount();
   }

   public List<VertexElementWrapper> getElements() {
      ArrayList arrayList = new ArrayList();

      for (VertexFormatElement vertexFormatElement : this.vertexFormat.getElements()) {
         arrayList.add(new VertexElementWrapper(vertexFormatElement));
      }

      return arrayList;
   }

   public int getIntegerSize() {
      return this.vertexFormat.getIntegerSize();
   }

   public int getColorOffset() {
      return this.vertexFormat.getColorOffset();
   }

   public VertexElementWrapper getElement(int n) {
      return new VertexElementWrapper(this.vertexFormat.getElement(n));
   }

   public String toString() {
      return this.vertexFormat.toString();
   }

   public int getUvOffsetById(int n) {
      return this.vertexFormat.getUvOffsetById(n);
   }

   public boolean hasColor() {
      return this.vertexFormat.hasColor();
   }

   public int getNextOffset() {
      return this.vertexFormat.getNextOffset();
   }

   public VertexFormatWrapper(VertexFormat vertexFormat) {
      this.vertexFormat = vertexFormat;
   }

   public boolean equals(Object object) {
      return this.vertexFormat.equals(object);
   }

   public VertexFormatWrapper computeVertexFormatWrapper(VertexElementWrapper vertexElementWrapper) {
      return this.computeVertexFormatWrapper(this.vertexFormat.addElement(vertexElementWrapper.getVertexFormatElement()));
   }

   public int hashCode() {
      return this.vertexFormat.hashCode();
   }

   public VertexFormatWrapper computeVertexFormatWrapper(VertexFormat vertexFormat) {
      this.vertexFormat = vertexFormat;
      return this;
   }

   public int getNormalOffset() {
      return this.vertexFormat.getNormalOffset();
   }

   public boolean hasUvOffset(int n) {
      return this.vertexFormat.hasUvOffset(n);
   }

   public VertexFormat getVertexFormat() {
      return this.vertexFormat;
   }

   public int getOffset(int n) {
      return this.vertexFormat.getOffset(n);
   }

   public void clear() {
      this.vertexFormat.clear();
   }

   public boolean hasNormal() {
      return this.vertexFormat.hasNormal();
   }
}
