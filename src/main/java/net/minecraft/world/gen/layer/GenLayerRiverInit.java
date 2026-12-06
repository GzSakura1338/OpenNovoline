package net.minecraft.world.gen.layer;

public class GenLayerRiverInit extends GenLayer {
   public GenLayerRiverInit(long l, GenLayer parent) {
      super(l);
      this.parent = parent;
   }

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int[] nArray = this.parent.getInts(n, n2, n3, n4);
      int[] nArray2 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n3; j++) {
            this.initChunkSeed(j + n, i + n2);
            nArray2[j + i * n3] = nArray[j + i * n3] > 0 ? this.nextInt(299999) + 2 : 0;
         }
      }

      return nArray2;
   }
}
