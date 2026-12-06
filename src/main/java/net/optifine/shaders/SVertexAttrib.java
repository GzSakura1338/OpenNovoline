package net.optifine.shaders;

import net.minecraft.client.renderer.vertex.VertexFormatElement;

public class SVertexAttrib {
   public int index;
   public int offset;
   public int count;
   public VertexFormatElement.EnumType type;

   public SVertexAttrib(int index, int count, VertexFormatElement.EnumType type) {
      this.index = index;
      this.count = count;
      this.type = type;
   }
}
