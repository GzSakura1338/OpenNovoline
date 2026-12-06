package net.optifine;

import java.awt.Dimension;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.ArrayList;
import net.minecraft.src.Config;
import net.optifine.util.TextureUtils;
import org.lwjgl.opengl.GL11;

public class Mipmaps {
   private int[][] intValueArray;
   private final boolean flag;
   private IntBuffer[] intBufferArray;
   private final String text;
   private final int[] intValueArray2;
   private final int intValue;
   private final int intValue2;
   private Dimension[] dimensionArray;

   public static int alphaBlend(int n, int n2, int n3, int n4) {
      int n5 = alphaBlend(n, n2);
      int n6 = alphaBlend(n3, n4);
      return alphaBlend(n5, n6);
   }

   private int averageColor(int n, int n2) {
      int n3 = (n & 0xFF000000) >> 24 & 0xFF;
      int n4 = (n2 & 0xFF000000) >> 24 & 0xFF;
      return (n3 + n4 >> 1 << 24) + ((n & 16711422) + (n2 & 16711422) >> 1);
   }

   public static Dimension[] makeMipmapDimensions(int n, int n2, String string) {
      int n3 = TextureUtils.calculateNumber(n);
      int n4 = TextureUtils.calculateNumber(n2);
      if (n3 == n && n4 == n2) {
         ArrayList arrayList = new ArrayList();
         int n5 = n3;
         int n6 = n4;

         while (true) {
            n5 /= 2;
            n6 /= 2;
            if (n5 <= 0 && n6 <= 0) {
               return (Dimension[])arrayList.toArray(new Dimension[arrayList.size()]);
            }

            if (n5 <= 0) {
               n5 = 1;
            }

            if (n6 <= 0) {
               n6 = 1;
            }

            Dimension dimension = new Dimension(n5, n6);
            arrayList.add(dimension);
         }
      } else {
         Config.warn("Mipmaps not possible (power of 2 dimensions needed), texture: " + string + ", dim: " + n + "x" + n2);
         return new Dimension[0];
      }
   }

   public static IntBuffer[] makeMipmapBuffers(Dimension[] dimensionArray, int[][] nArrayArray) {
      if (dimensionArray == null) {
         return null;
      } else {
         IntBuffer[] intBufferArray = new IntBuffer[dimensionArray.length];

         for (int i = 0; i < dimensionArray.length; i++) {
            Dimension dimension = dimensionArray[i];
            int n = dimension.width * dimension.height;
            IntBuffer intBuffer = ByteBuffer.allocateDirect(n << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
            int[] nArray = nArrayArray[i];
            intBuffer.clear();
            intBuffer.put(nArray);
            intBuffer.clear();
            intBufferArray[i] = intBuffer;
         }

         return intBufferArray;
      }
   }

   public Mipmaps(String string, int n, int n2, int[] nArray, boolean flag) {
      this.text = string;
      this.intValue2 = n;
      this.intValue = n2;
      this.intValueArray2 = nArray;
      this.flag = flag;
      this.dimensionArray = makeMipmapDimensions(n, n2, string);
      this.intValueArray = generateMipMapData(nArray, n, this.dimensionArray);
      if (flag) {
         this.intBufferArray = makeMipmapBuffers(this.dimensionArray, this.intValueArray);
      }
   }

   public static void allocateMipmapTextures(int n, int n2, String string) {
      Dimension[] dimensionArray = makeMipmapDimensions(n, n2, string);

      for (int i = 0; i < dimensionArray.length; i++) {
         Dimension dimension = dimensionArray[i];
         int n3 = dimension.width;
         int n4 = dimension.height;
         int n5 = i + 1;
         GL11.glTexImage2D(3553, n5, 6408, n3, n4, 0, 32993, 33639, (IntBuffer)null);
      }
   }

   public static int[][] generateMipMapData(int[] nArray, int n, Dimension[] dimensionArray) {
      int[] nArray2 = nArray;
      int n2 = n;
      boolean flag = true;
      int[][] nArrayArray = new int[dimensionArray.length][];

      for (int i = 0; i < dimensionArray.length; i++) {
         Dimension dimension = dimensionArray[i];
         int n3 = dimension.width;
         int n4 = dimension.height;
         int[] nArray3 = new int[n3 * n4];
         nArrayArray[i] = nArray3;
         if (flag) {
            for (int j = 0; j < n3; j++) {
               for (int k = 0; k < n4; k++) {
                  int n5 = nArray2[j * 2 + 0 + (k * 2 + 0) * n2];
                  int n6 = nArray2[j * 2 + 1 + (k * 2 + 0) * n2];
                  int n7 = nArray2[j * 2 + 1 + (k * 2 + 1) * n2];
                  int n8 = nArray2[j * 2 + 0 + (k * 2 + 1) * n2];
                  int n9 = alphaBlend(n5, n6, n7, n8);
                  nArray3[j + k * n3] = n9;
               }
            }
         }

         nArray2 = nArray3;
         n2 = n3;
         if (n3 <= 1 || n4 <= 1) {
            flag = false;
         }
      }

      return nArrayArray;
   }

   private static int alphaBlend(int n, int n2) {
      int n3 = (n & 0xFF000000) >> 24 & 0xFF;
      int n4 = (n2 & 0xFF000000) >> 24 & 0xFF;
      int n5 = (n3 + n4) / 2;
      if (n3 == 0 && n4 == 0) {
         n3 = 1;
         n4 = 1;
      } else {
         if (n3 == 0) {
            n = n2;
            n5 /= 2;
         }

         if (n4 == 0) {
            n2 = n;
            n5 /= 2;
         }
      }

      int n6 = (n >> 16 & 0xFF) * n3;
      int n7 = (n >> 8 & 0xFF) * n3;
      int n8 = (n & 0xFF) * n3;
      int n9 = (n2 >> 16 & 0xFF) * n4;
      int n10 = (n2 >> 8 & 0xFF) * n4;
      int n11 = (n2 & 0xFF) * n4;
      int n12 = (n6 + n9) / (n3 + n4);
      int n13 = (n7 + n10) / (n3 + n4);
      int n14 = (n8 + n11) / (n3 + n4);
      return n5 << 24 | n12 << 16 | n13 << 8 | n14;
   }
}
