package net.optifine.shaders;

public class MultiTexID {
   public int spec;
   public int norm;
   public int base;

   public MultiTexID(int base, int norm, int spec) {
      this.base = base;
      this.norm = norm;
      this.spec = spec;
   }
}
