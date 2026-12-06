package net.optifine.shaders.uniform;

import org.lwjgl.opengl.ARBShaderObjects;

public abstract class ShaderUniformBase {
   private String name;
   private int intValue2;
   private int intValue3 = -1;

   public int getNumber2() {
      return this.intValue2;
   }

   public void setNumber(int n) {
      if (this.intValue3 != n) {
         this.intValue3 = n;
         this.intValue2 = ARBShaderObjects.glGetUniformLocationARB(n, this.name);
         this.resetValue();
      }
   }

   public int getNumber() {
      return this.intValue3;
   }

   public abstract void resetValue();

   public boolean isDefined() {
      return this.intValue2 >= 0;
   }

   public String getName() {
      return this.name;
   }

   public ShaderUniformBase(String name) {
      this.intValue2 = -1;
      this.name = name;
   }
}
