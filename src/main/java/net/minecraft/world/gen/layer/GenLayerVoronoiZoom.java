package net.minecraft.world.gen.layer;

public class GenLayerVoronoiZoom extends GenLayer {
   public GenLayerVoronoiZoom(long l, GenLayer genLayer) {
      super(l);
      super.parent = genLayer;
   }

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      n -= 2;
      n2 -= 2;
      int n5 = n >> 2;
      int n6 = n2 >> 2;
      int n7 = (n3 >> 2) + 2;
      int n8 = (n4 >> 2) + 2;
      int[] nArray = this.parent.getInts(n5, n6, n7, n8);
      int n9 = n7 - 1 << 2;
      int n10 = n8 - 1 << 2;
      int[] nArray2 = IntCache.getIntCache(n9 * n10);

      for (int i = 0; i < n8 - 1; i++) {
         int n11 = 0;
         int n12 = nArray[n11 + 0 + (i + 0) * n7];

         for (int j = nArray[n11 + 0 + (i + 1) * n7]; n11 < n7 - 1; n11++) {
            this.initChunkSeed(n11 + n5 << 2, i + n6 << 2);
            double d = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
            double d2 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
            this.initChunkSeed(n11 + n5 + 1 << 2, i + n6 << 2);
            double d3 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
            double d4 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
            this.initChunkSeed(n11 + n5 << 2, i + n6 + 1 << 2);
            double d5 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
            double d6 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
            this.initChunkSeed(n11 + n5 + 1 << 2, i + n6 + 1 << 2);
            double d7 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
            double d8 = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
            int n13 = nArray[n11 + 1 + (i + 0) * n7] & 0xFF;
            int n14 = nArray[n11 + 1 + (i + 1) * n7] & 0xFF;

            for (int k = 0; k < 4; k++) {
               int n15 = ((i << 2) + k) * n9 + (n11 << 2);

               for (int l = 0; l < 4; l++) {
                  double d9 = (k - d2) * (k - d2) + (l - d) * (l - d);
                  double d10 = (k - d4) * (k - d4) + (l - d3) * (l - d3);
                  double d11 = (k - d6) * (k - d6) + (l - d5) * (l - d5);
                  double d12 = (k - d8) * (k - d8) + (l - d7) * (l - d7);
                  if (d9 < d10 && d9 < d11 && d9 < d12) {
                     nArray2[n15++] = n12;
                  } else if (d10 < d9 && d10 < d11 && d10 < d12) {
                     nArray2[n15++] = n13;
                  } else if (d11 < d9 && d11 < d10 && d11 < d12) {
                     nArray2[n15++] = j;
                  } else {
                     nArray2[n15++] = n14;
                  }
               }
            }

            n12 = n13;
            j = n14;
         }
      }

      int[] nArray3 = IntCache.getIntCache(n3 * n4);

      for (int m = 0; m < n4; m++) {
         System.arraycopy(nArray2, (m + (n2 & 3)) * n9 + (n & 3), nArray3, m * n3, n3);
      }

      return nArray3;
   }
}
