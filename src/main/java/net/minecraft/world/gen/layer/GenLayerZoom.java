package net.minecraft.world.gen.layer;

public class GenLayerZoom extends GenLayer {
   public static GenLayer magnify(long l, GenLayer genLayer, int n) {
      Object object = genLayer;

      for (int i = 0; i < n; i++) {
         object = new GenLayerZoom(l + i, (GenLayer)object);
      }

      return (GenLayer)object;
   }

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int n5 = n >> 1;
      int n6 = n2 >> 1;
      int n7 = (n3 >> 1) + 2;
      int n8 = (n4 >> 1) + 2;
      int[] nArray = this.parent.getInts(n5, n6, n7, n8);
      int n9 = n7 - 1 << 1;
      int n10 = n8 - 1 << 1;
      int[] nArray2 = IntCache.getIntCache(n9 * n10);

      for (int i = 0; i < n8 - 1; i++) {
         int n11 = (i << 1) * n9;
         int n12 = 0;
         int n13 = nArray[n12 + 0 + (i + 0) * n7];

         for (int j = nArray[n12 + 0 + (i + 1) * n7]; n12 < n7 - 1; n12++) {
            this.initChunkSeed(n12 + n5 << 1, i + n6 << 1);
            int n14 = nArray[n12 + 1 + (i + 0) * n7];
            int n15 = nArray[n12 + 1 + (i + 1) * n7];
            nArray2[n11] = n13;
            nArray2[n11++ + n9] = this.selectRandom(n13, j);
            nArray2[n11] = this.selectRandom(n13, n14);
            nArray2[n11++ + n9] = this.selectModeOrRandom(n13, n14, j, n15);
            n13 = n14;
            j = n15;
         }
      }

      int[] nArray3 = IntCache.getIntCache(n3 * n4);

      for (int k = 0; k < n4; k++) {
         System.arraycopy(nArray2, (k + (n2 & 1)) * n9 + (n & 1), nArray3, k * n3, n3);
      }

      return nArray3;
   }

   public GenLayerZoom(long l, GenLayer genLayer) {
      super(l);
      super.parent = genLayer;
   }
}
