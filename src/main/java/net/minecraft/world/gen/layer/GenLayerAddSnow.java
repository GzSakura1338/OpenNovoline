package net.minecraft.world.gen.layer;

public class GenLayerAddSnow extends GenLayer {
   public GenLayerAddSnow(long l, GenLayer parent) {
      super(l);
      this.parent = parent;
   }

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int n5 = n - 1;
      int n6 = n2 - 1;
      int n7 = n3 + 2;
      int n8 = n4 + 2;
      int[] nArray = this.parent.getInts(n5, n6, n7, n8);
      int[] nArray2 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n3; j++) {
            int n9 = nArray[j + 1 + (i + 1) * n7];
            this.initChunkSeed(j + n, i + n2);
            if (n9 == 0) {
               nArray2[j + i * n3] = 0;
            } else {
               int n10 = this.nextInt(6);
               byte b;
               if (n10 == 0) {
                  b = 4;
               } else if (n10 <= 1) {
                  b = 3;
               } else {
                  b = 1;
               }

               nArray2[j + i * n3] = b;
            }
         }
      }

      return nArray2;
   }
}
