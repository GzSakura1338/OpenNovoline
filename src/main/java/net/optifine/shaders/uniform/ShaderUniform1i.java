package net.optifine.shaders.uniform;

import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform1i extends ShaderUniformBase {
   private int intValue = -1;

   public int getValue() {
      return this.intValue;
   }

   @Override
   public void resetValue() {
      this.intValue = -1;
   }

   public ShaderUniform1i(String name) {
      super(name);
   }

   public void setValue(int n) {
      if (this.getNumber2() >= 0 && this.intValue != n) {
         ARBShaderObjects.glUniform1iARB(this.getNumber2(), n);
         Shaders.checkGLError(this.getName());
         this.intValue = n;
      }
   }
}
