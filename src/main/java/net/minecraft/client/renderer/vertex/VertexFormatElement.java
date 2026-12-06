package net.minecraft.client.renderer.vertex;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VertexFormatElement {
   private static final Logger LOGGER = LogManager.getLogger();
   private final int elementCount;
   private final int index;
   private final VertexFormatElement.EnumUsage usage;
   private final VertexFormatElement.EnumType type;

   public final VertexFormatElement.EnumUsage getUsage() {
      return this.usage;
   }

   public final int getElementCount() {
      return this.elementCount;
   }

   public final VertexFormatElement.EnumType getType() {
      return this.type;
   }

   private boolean isValidUsage(int n, VertexFormatElement.EnumUsage enumUsage) {
      return n == 0 || enumUsage == VertexFormatElement.EnumUsage.UV;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         VertexFormatElement vertexFormatElement = (VertexFormatElement)object;
         return this.elementCount == vertexFormatElement.elementCount && this.index == vertexFormatElement.index && this.type == vertexFormatElement.type && this.usage == vertexFormatElement.usage;
      } else {
         return false;
      }
   }

   public int hashCode() {
      int n = this.type.hashCode();
      n = 31 * n + this.usage.hashCode();
      n = 31 * n + this.index;
      return 31 * n + this.elementCount;
   }

   public final int getSize() {
      return this.type.getSize() * this.elementCount;
   }

   public String toString() {
      return this.elementCount + "," + this.usage.getDisplayName() + "," + this.type.getDisplayName();
   }

   public VertexFormatElement(int n, VertexFormatElement.EnumType type, VertexFormatElement.EnumUsage enumUsage, int elementCount) {
      if (!this.isValidUsage(n, enumUsage)) {
         LOGGER.warn("Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.");
         this.usage = VertexFormatElement.EnumUsage.UV;
      } else {
         this.usage = enumUsage;
      }

      this.type = type;
      this.index = n;
      this.elementCount = elementCount;
   }

   public final int getIndex() {
      return this.index;
   }

   public final boolean isPositionElement() {
      return this.usage == VertexFormatElement.EnumUsage.POSITION;
   }

   public static enum EnumType {
      FLOAT(4, "Float", 5126),
      UBYTE(1, "Unsigned Byte", 5121),
      BYTE(1, "Byte", 5120),
      USHORT(2, "Unsigned Short", 5123),
      SHORT(2, "Short", 5122),
      UINT(4, "Unsigned Int", 5125),
      INT(4, "Int", 5124);

      private final String displayName;
      private final int size;
      private final int glConstant;

      public int getSize() {
         return this.size;
      }

      public String getDisplayName() {
         return this.displayName;
      }

      private EnumType(int size, String displayName, int glConstant) {
         this.size = size;
         this.displayName = displayName;
         this.glConstant = glConstant;
      }

      public int getGlConstant() {
         return this.glConstant;
      }
   }

   public static enum EnumUsage {
      POSITION("Position"),
      NORMAL("Normal"),
      COLOR("Vertex Color"),
      UV("UV"),
      MATRIX("Bone Matrix"),
      BLEND_WEIGHT("Blend Weight"),
      PADDING("Padding");

      private final String displayName;

      public String getDisplayName() {
         return this.displayName;
      }

      private EnumUsage(String displayName) {
         this.displayName = displayName;
      }
   }
}
