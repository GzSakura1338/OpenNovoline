package net.minecraft.client.resources.data;

public class FontMetadataSection implements IMetadataSection {
   private final float[] charLefts;
   private final float[] charWidths;
   private final float[] charSpacings;

   public FontMetadataSection(float[] charWidths, float[] charLefts, float[] charSpacings) {
      this.charWidths = charWidths;
      this.charLefts = charLefts;
      this.charSpacings = charSpacings;
   }
}
