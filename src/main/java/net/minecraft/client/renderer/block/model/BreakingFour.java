package net.minecraft.client.renderer.block.model;

import java.util.Arrays;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class BreakingFour extends BakedQuad {
   private final TextureAtlasSprite texture;

   public BreakingFour(BakedQuad bakedQuad, TextureAtlasSprite texture) {
      super(Arrays.copyOf(bakedQuad.getVertexData(), bakedQuad.getVertexData().length), bakedQuad.tintIndex, FaceBakery.getFacingFromVertexData(bakedQuad.getVertexData()));
      this.texture = texture;
      this.remapQuad();
   }

   private void remapQuad() {
      for (int i = 0; i < 4; i++) {
         this.remapVert(i);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void remapVert(int n) {
      int n2 = this.vertexData.length / 4;
      int n3 = n2 * n;
      float f = Float.intBitsToFloat(this.vertexData[n3]);
      float f2 = Float.intBitsToFloat(this.vertexData[n3 + 1]);
      float f3 = Float.intBitsToFloat(this.vertexData[n3 + 2]);
      float f4 = 0.0F;
      float f5 = 0.0F;
      switch (this.face) {
         case DOWN:
            f4 = f * 16.0F;
            f5 = (1.0F - f3) * 16.0F;
            break;
         case UP:
            f4 = f * 16.0F;
            f5 = f3 * 16.0F;
            break;
         case NORTH:
            f4 = (1.0F - f) * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case SOUTH:
            f4 = f * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case WEST:
            f4 = f3 * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
            break;
         case EAST:
            f4 = (1.0F - f3) * 16.0F;
            f5 = (1.0F - f2) * 16.0F;
      }

      this.vertexData[n3 + 4] = Float.floatToRawIntBits(this.texture.getInterpolatedU(f4));
      this.vertexData[n3 + 4 + 1] = Float.floatToRawIntBits(this.texture.getInterpolatedV(f5));
   }
}
