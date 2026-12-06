package net.minecraft.client.renderer.vertex;

import com.google.common.collect.Lists;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VertexFormat {
   private static final Logger LOGGER = LogManager.getLogger();
   private int nextOffset;
   private int normalElementOffset;
   private final List<Integer> offsets;
   private final List<VertexFormatElement> elements = Lists.<VertexFormatElement>newArrayList();
   private int colorElementOffset;
   private final List<Integer> uvOffsetsById;

   public boolean hasColor() {
      return this.colorElementOffset >= 0;
   }

   public int getElementCount() {
      return this.elements.size();
   }

   public int hashCode() {
      int n = this.elements.hashCode();
      n = 31 * n + this.offsets.hashCode();
      return 31 * n + this.nextOffset;
   }

   public int getOffset(int n) {
      return (Integer)this.offsets.get(n);
   }

   public int getIntegerSize() {
      return this.getNextOffset() / 4;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         VertexFormat vertexFormat = (VertexFormat)object;
         return this.nextOffset == vertexFormat.nextOffset && this.elements.equals(vertexFormat.elements) && this.offsets.equals(vertexFormat.offsets);
      } else {
         return false;
      }
   }

   public VertexFormat() {
      this.offsets = Lists.<Integer>newArrayList();
      this.nextOffset = 0;
      this.colorElementOffset = -1;
      this.uvOffsetsById = Lists.<Integer>newArrayList();
      this.normalElementOffset = -1;
   }

   public String toString() {
      String string = "format: " + this.elements.size() + " elements: ";

      for (int i = 0; i < this.elements.size(); i++) {
         string = string + ((VertexFormatElement)this.elements.get(i)).toString();
         if (i != this.elements.size() - 1) {
            string = string + " ";
         }
      }

      return string;
   }

   public int getUvOffsetById(int n) {
      return (Integer)this.uvOffsetsById.get(n);
   }

   public void clear() {
      this.elements.clear();
      this.offsets.clear();
      this.colorElementOffset = -1;
      this.uvOffsetsById.clear();
      this.normalElementOffset = -1;
      this.nextOffset = 0;
   }

   public VertexFormat addElement(VertexFormatElement vertexFormatElement) {
      if (vertexFormatElement.isPositionElement() && this.hasPosition()) {
         LOGGER.warn("VertexFormat error: Trying to add a position VertexFormatElement when one already exists, ignoring.");
      } else {
         this.elements.add(vertexFormatElement);
         this.offsets.add(this.nextOffset);
         switch (vertexFormatElement.getUsage()) {
            case NORMAL:
               this.normalElementOffset = this.nextOffset;
               break;
            case COLOR:
               this.colorElementOffset = this.nextOffset;
               break;
            case UV:
               this.uvOffsetsById.add(vertexFormatElement.getIndex(), this.nextOffset);
         }

         this.nextOffset = this.nextOffset + vertexFormatElement.getSize();
      }

      return this;
   }

   public VertexFormatElement getElement(int n) {
      return (VertexFormatElement)this.elements.get(n);
   }

   public int getColorOffset() {
      return this.colorElementOffset;
   }

   public VertexFormat(VertexFormat vertexFormat) {
      this();

      for (int i = 0; i < vertexFormat.getElementCount(); i++) {
         this.addElement(vertexFormat.getElement(i));
      }

      this.nextOffset = vertexFormat.getNextOffset();
   }

   public int getNextOffset() {
      return this.nextOffset;
   }

   private boolean hasPosition() {
      int n = 0;

      for (int i = this.elements.size(); n < i; n++) {
         VertexFormatElement vertexFormatElement = (VertexFormatElement)this.elements.get(n);
         if (vertexFormatElement.isPositionElement()) {
            return true;
         }
      }

      return false;
   }

   public List<VertexFormatElement> getElements() {
      return this.elements;
   }

   public boolean hasNormal() {
      return this.normalElementOffset >= 0;
   }

   public boolean hasUvOffset(int n) {
      return this.uvOffsetsById.size() - 1 >= n;
   }

   public int getNormalOffset() {
      return this.normalElementOffset;
   }
}
