package wtf.novoline.utils.render;

import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL20;

public class ShaderUniform {
   private int location;
   public String name;

   public void set3i(int n, int n2, int n3) {
      GL20.glUniform3i(this.location, n, n2, n3);
   }

   public void setLocation(int n) {
      this.location = n;
   }

   public void setBoolean(boolean flag) {
      GL20.glUniform1i(this.location, flag ? 1 : 0);
   }

   public void set2f(float f, float f2) {
      GL20.glUniform2f(this.location, f, f2);
   }

   public void set1fv(FloatBuffer floatBuffer) {
      GL20.glUniform1(this.location, floatBuffer);
   }

   public void set3f(float f, float f2, float f3) {
      GL20.glUniform3f(this.location, f, f2, f3);
   }

   public void set2i(int n, int n2) {
      GL20.glUniform2i(this.location, n, n2);
   }

   public void set4f(float f, float f2, float f3, float f4) {
      GL20.glUniform4f(this.location, f, f2, f3, f4);
      boolean flag = false;
   }

   public ShaderUniform(String name) {
      this.name = name;
   }

   public void set1f(float f) {
      GL20.glUniform1f(this.location, f);
   }

   public void set1i(int n) {
      GL20.glUniform1i(this.location, n);
   }
}
