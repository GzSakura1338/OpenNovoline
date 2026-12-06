package net.optifine.shaders.uniform;

import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform4f extends ShaderUniformBase {
   private float[] floatValueArray = new float[4];

   public void setValue(float f, float f2, float f3, float f4) {
      if (this.getNumber2() >= 0
         && (this.floatValueArray[0] != f || this.floatValueArray[1] != f2 || this.floatValueArray[2] != f3 || this.floatValueArray[3] != f4)) {
         ARBShaderObjects.glUniform4fARB(this.getNumber2(), f, f2, f3, f4);
         Shaders.checkGLError(this.getName());
         this.floatValueArray[0] = f;
         this.floatValueArray[1] = f2;
         this.floatValueArray[2] = f3;
         this.floatValueArray[3] = f4;
      }
   }

   @Override
   public void resetValue() {
      this.floatValueArray[0] = 0.0F;
      this.floatValueArray[1] = 0.0F;
      this.floatValueArray[2] = 0.0F;
      this.floatValueArray[3] = 0.0F;
   }

   public ShaderUniform4f(String name) {
      super(name);
   }

   public float[] getValue() {
      return this.floatValueArray;
   }
}
