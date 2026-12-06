package net.minecraft.client.renderer.culling;

public class ClippingHelper {
   public float[] modelviewMatrix;
   public float[] clippingMatrix;
   public float[][] frustum = new float[6][4];
   public float[] projectionMatrix = new float[16];

   public ClippingHelper() {
      this.modelviewMatrix = new float[16];
      this.clippingMatrix = new float[16];
   }

   private float dot(float[] fArray, float f, float f2, float f3) {
      return fArray[0] * f + fArray[1] * f2 + fArray[2] * f3 + fArray[3];
   }

   public boolean isBoxInFrustum(double d, double d2, double d3, double d4, double d5, double d6) {
      float f = (float)d;
      float f2 = (float)d2;
      float f3 = (float)d3;
      float f4 = (float)d4;
      float f5 = (float)d5;
      float f6 = (float)d6;

      for (int i = 0; i < 6; i++) {
         float[] fArray = this.frustum[i];
         if (this.dot(fArray, f, f2, f3) <= 0.0F
            && this.dot(fArray, f4, f2, f3) <= 0.0F
            && this.dot(fArray, f, f5, f3) <= 0.0F
            && this.dot(fArray, f4, f5, f3) <= 0.0F
            && this.dot(fArray, f, f2, f6) <= 0.0F
            && this.dot(fArray, f4, f2, f6) <= 0.0F
            && this.dot(fArray, f, f5, f6) <= 0.0F
            && this.dot(fArray, f4, f5, f6) <= 0.0F) {
            return false;
         }
      }

      return true;
   }
}
