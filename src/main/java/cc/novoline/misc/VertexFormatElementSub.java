package cc.novoline.misc;

import net.minecraft.client.renderer.vertex.VertexFormatElement;

public class VertexFormatElementSub extends VertexFormatElement {
   public int intValue;

   public VertexFormatElementSub(int intValue, VertexFormatElement.EnumType type, int elementCount) {
      super(0, type, VertexFormatElement.EnumUsage.PADDING, elementCount);
      this.intValue = intValue;
   }
}
