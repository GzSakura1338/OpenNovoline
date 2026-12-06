package wtf.novoline.utils.render;

import net.minecraft.client.renderer.vertex.VertexFormatElement;

public class VertexElementWrapper {
   private VertexFormatElement vertexFormatElement;

   public int getSize() {
      return this.vertexFormatElement.getSize();
   }

   public int getElementCount() {
      return this.vertexFormatElement.getElementCount();
   }

   public String toString() {
      return this.vertexFormatElement.toString();
   }

   public VertexFormatElement getVertexFormatElement() {
      return this.vertexFormatElement;
   }

   public boolean isPositionElement() {
      return this.vertexFormatElement.isPositionElement();
   }

   public boolean equals(Object object) {
      return this.vertexFormatElement.equals(object);
   }

   public VertexElementWrapper(VertexFormatElement vertexFormatElement) {
      this.vertexFormatElement = vertexFormatElement;
   }

   public int hashCode() {
      return this.vertexFormatElement.hashCode();
   }

   public int getIndex() {
      return this.vertexFormatElement.getIndex();
   }
}
