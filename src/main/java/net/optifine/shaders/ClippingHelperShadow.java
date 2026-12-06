package net.optifine.shaders;

import net.minecraft.client.renderer.culling.ClippingHelper;

public class ClippingHelperShadow extends ClippingHelper {
   private static ClippingHelperShadow instance = new ClippingHelperShadow();
   public float[] frustumTest = new float[6];
   public int shadowClipPlaneCount;
   public float[] vecIntersection;
   public float[] matInvMP;
   public float[][] shadowClipPlanes = new float[10][4];

   private void cross3(float[] fArray, float[] fArray2, float[] fArray3) {
      fArray[0] = fArray2[1] * fArray3[2] - fArray2[2] * fArray3[1];
      fArray[1] = fArray2[2] * fArray3[0] - fArray2[0] * fArray3[2];
      fArray[2] = fArray2[0] * fArray3[1] - fArray2[1] * fArray3[0];
   }

   private double dot4(float[] fArray, double d, double d2, double d3) {
      return fArray[0] * d + fArray[1] * d2 + fArray[2] * d3 + fArray[3];
   }

   private double dot3(float[] fArray, float[] fArray2) {
      return (double)fArray[0] * fArray2[0] + (double)fArray[1] * fArray2[1] + (double)fArray[2] * fArray2[2];
   }

   private void normalize3(float[] fArray) {
      float f = (float)Math.sqrt(fArray[0] * fArray[0] + fArray[1] * fArray[1] + fArray[2] * fArray[2]);
      boolean flag = false;
      if (f == 0.0F) {
         f = 1.0F;
      }

      fArray[0] /= f;
      fArray[1] /= f;
      fArray[2] /= f;
   }

   private void normalizePlane(float[] fArray) {
      float f = (float)Math.sqrt(fArray[0] * fArray[0] + fArray[1] * fArray[1] + fArray[2] * fArray[2]);
      fArray[0] /= f;
      fArray[1] /= f;
      fArray[2] /= f;
      fArray[3] /= f;
   }

   private void makeShadowPlane(float[] fArray, float[] fArray2, float[] fArray3, float[] fArray4) {
      this.cross3(this.vecIntersection, fArray2, fArray3);
      this.cross3(fArray, this.vecIntersection, fArray4);
      this.normalize3(fArray);
      float f = (float)this.dot3(fArray2, fArray3);
      float f2 = (float)this.dot3(fArray, fArray3);
      float f3 = this.distance(fArray[0], fArray[1], fArray[2], fArray3[0] * f2, fArray3[1] * f2, fArray3[2] * f2);
      float f4 = this.distance(fArray2[0], fArray2[1], fArray2[2], fArray3[0] * f, fArray3[1] * f, fArray3[2] * f);
      float f5 = f3 / f4;
      float f6 = (float)this.dot3(fArray, fArray2);
      float f7 = this.distance(fArray[0], fArray[1], fArray[2], fArray2[0] * f6, fArray2[1] * f6, fArray2[2] * f6);
      float f8 = this.distance(fArray3[0], fArray3[1], fArray3[2], fArray2[0] * f, fArray2[1] * f, fArray2[2] * f);
      float f9 = f7 / f8;
      fArray[3] = fArray2[3] * f5 + fArray3[3] * f9;
   }

   private void copyPlane(float[] fArray, float[] fArray2) {
      fArray[0] = fArray2[0];
      fArray[1] = fArray2[1];
      fArray[2] = fArray2[2];
      fArray[3] = fArray2[3];
   }

   public static ClippingHelper getInstance() {
      instance.init();
      return instance;
   }

   private float distance(float f, float f2, float f3, float f4, float f5, float f6) {
      return this.length(f - f4, f2 - f5, f3 - f6);
   }

   private void assignPlane(float[] fArray, float f, float f2, float f3, float f4) {
      float f5 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
      fArray[0] = f / f5;
      fArray[1] = f2 / f5;
      fArray[2] = f3 / f5;
      fArray[3] = f4 / f5;
   }

   public void init() {
      float[] fArray = this.projectionMatrix;
      float[] fArray2 = this.modelviewMatrix;
      float[] fArray3 = this.clippingMatrix;
      System.arraycopy(Shaders.faProjection, 0, fArray, 0, 16);
      System.arraycopy(Shaders.faModelView, 0, fArray2, 0, 16);
      SMath.multiplyMat4xMat4(fArray3, fArray2, fArray);
      this.assignPlane(this.frustum[0], fArray3[3] - fArray3[0], fArray3[7] - fArray3[4], fArray3[11] - fArray3[8], fArray3[15] - fArray3[12]);
      this.assignPlane(this.frustum[1], fArray3[3] + fArray3[0], fArray3[7] + fArray3[4], fArray3[11] + fArray3[8], fArray3[15] + fArray3[12]);
      this.assignPlane(this.frustum[2], fArray3[3] + fArray3[1], fArray3[7] + fArray3[5], fArray3[11] + fArray3[9], fArray3[15] + fArray3[13]);
      boolean flag = true;
      this.assignPlane(this.frustum[3], fArray3[3] - fArray3[1], fArray3[7] - fArray3[5], fArray3[11] - fArray3[9], fArray3[15] - fArray3[13]);
      this.assignPlane(this.frustum[4], fArray3[3] - fArray3[2], fArray3[7] - fArray3[6], fArray3[11] - fArray3[10], fArray3[15] - fArray3[14]);
      this.assignPlane(this.frustum[5], fArray3[3] + fArray3[2], fArray3[7] + fArray3[6], fArray3[11] + fArray3[10], fArray3[15] + fArray3[14]);
      float[] fArray4 = Shaders.shadowLightPositionVector;
      float f = (float)this.dot3(this.frustum[0], fArray4);
      float f2 = (float)this.dot3(this.frustum[1], fArray4);
      float f3 = (float)this.dot3(this.frustum[2], fArray4);
      float f4 = (float)this.dot3(this.frustum[3], fArray4);
      float f5 = (float)this.dot3(this.frustum[4], fArray4);
      float f6 = (float)this.dot3(this.frustum[5], fArray4);
      this.shadowClipPlaneCount = 0;
      if (f >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[0]);
         if (f > 0.0F) {
            if (f3 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[0], this.frustum[2], fArray4);
            }

            if (f4 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[0], this.frustum[3], fArray4);
            }

            if (f5 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[0], this.frustum[4], fArray4);
            }

            if (f6 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[0], this.frustum[5], fArray4);
            }
         }
      }

      if (f2 >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[1]);
         if (f2 > 0.0F) {
            if (f3 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[1], this.frustum[2], fArray4);
            }

            if (f4 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[1], this.frustum[3], fArray4);
            }

            if (f5 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[1], this.frustum[4], fArray4);
            }

            if (f6 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[1], this.frustum[5], fArray4);
            }
         }
      }

      if (f3 >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[2]);
         if (f3 > 0.0F) {
            if (f < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[2], this.frustum[0], fArray4);
            }

            if (f2 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[2], this.frustum[1], fArray4);
            }

            if (f5 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[2], this.frustum[4], fArray4);
            }

            if (f6 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[2], this.frustum[5], fArray4);
            }
         }
      }

      if (f4 >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[3]);
         if (f4 > 0.0F) {
            if (f < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[3], this.frustum[0], fArray4);
            }

            if (f2 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[3], this.frustum[1], fArray4);
            }

            if (f5 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[3], this.frustum[4], fArray4);
            }

            if (f6 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[3], this.frustum[5], fArray4);
            }
         }
      }

      if (f5 >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[4]);
         if (f5 > 0.0F) {
            if (f < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[4], this.frustum[0], fArray4);
            }

            if (f2 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[4], this.frustum[1], fArray4);
            }

            if (f3 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[4], this.frustum[2], fArray4);
            }

            if (f4 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[4], this.frustum[3], fArray4);
            }
         }
      }

      if (f6 >= 0.0F) {
         this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[5]);
         if (f6 > 0.0F) {
            if (f < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[5], this.frustum[0], fArray4);
            }

            if (f2 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[5], this.frustum[1], fArray4);
            }

            if (f3 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[5], this.frustum[2], fArray4);
            }

            if (f4 < 0.0F) {
               this.makeShadowPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], this.frustum[5], this.frustum[3], fArray4);
            }
         }
      }
   }

   @Override
   public boolean isBoxInFrustum(double d, double d2, double d3, double d4, double d5, double d6) {
      int n = 0;

      for (boolean flag = true; n < this.shadowClipPlaneCount; n++) {
         float[] fArray = this.shadowClipPlanes[n];
         if (this.dot4(fArray, d, d2, d3) <= 0.0
            && this.dot4(fArray, d4, d2, d3) <= 0.0
            && this.dot4(fArray, d, d5, d3) <= 0.0
            && this.dot4(fArray, d4, d5, d3) <= 0.0
            && this.dot4(fArray, d, d2, d6) <= 0.0
            && this.dot4(fArray, d4, d2, d6) <= 0.0
            && this.dot4(fArray, d, d5, d6) <= 0.0
            && this.dot4(fArray, d4, d5, d6) <= 0.0) {
            return false;
         }
      }

      return true;
   }

   private float length(float f, float f2, float f3) {
      return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
   }

   public ClippingHelperShadow() {
      this.matInvMP = new float[16];
      this.vecIntersection = new float[4];
   }

   private void addShadowClipPlane(float[] fArray) {
      this.copyPlane(this.shadowClipPlanes[this.shadowClipPlaneCount++], fArray);
   }
}
