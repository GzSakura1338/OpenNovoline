package wtf.novoline.utils.render;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.lwjgl.opengl.GL20;

public class BackgroundShader {
   private final int intValue;
   private final int intValue2;
   private final int intValue3;
   private final int intValue4;
   private final int intValue5;
   private final int intValue6;
   private final int intValue7;

   private String computeText(InputStream inputStream) throws IOException {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      byte[] bArray = new byte[512];
      boolean flag = false;

      int n;
      while ((n = inputStream.read(bArray, 0, bArray.length)) != -1) {
         byteArrayOutputStream.write(bArray, 0, n);
      }

      return new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
   }

   public void handleNumber(int n, int n2, float f, float f2, float f3) {
      GL20.glUseProgram(this.intValue6);
      GL20.glUniform2f(this.intValue3, n, n2);
      GL20.glUniform2f(this.intValue5, f / n, 1.0F - f2 / n2);
      GL20.glUniform1f(this.intValue4, f3);
   }

   public BackgroundShader(String string) throws IOException {
      int n = GL20.glCreateProgram();
      GL20.glAttachShader(n, this.calculateNumber(BackgroundShader.class.getResourceAsStream("/assets/minecraft/shaders/program/novoline_vector.vsh"), 35633));
      GL20.glAttachShader(n, this.calculateNumber(BackgroundShader.class.getResourceAsStream(string), 35632));
      GL20.glLinkProgram(n);
      int n2 = GL20.glGetProgrami(n, 35714);
      if (n2 == 0) {
         System.err.println(GL20.glGetProgramInfoLog(n, GL20.glGetProgrami(n, 35716)));
         throw new IllegalStateException("link");
      } else {
         this.intValue6 = n;
         GL20.glUseProgram(n);
         this.intValue4 = GL20.glGetUniformLocation(n, "time");
         this.intValue5 = GL20.glGetUniformLocation(n, "mouse");
         this.intValue3 = GL20.glGetUniformLocation(n, "resolution");
         this.intValue = GL20.glGetUniformLocation(n, "red");
         this.intValue2 = GL20.glGetUniformLocation(n, "green");
         this.intValue7 = GL20.glGetUniformLocation(n, "blue");
         GL20.glUseProgram(0);
      }
   }

   public void handleNumber(int n, int n2, float f, float f2, float f3, float[] fArray) {
      GL20.glUseProgram(this.intValue6);
      GL20.glUniform2f(this.intValue3, n, n2);
      GL20.glUniform2f(this.intValue5, f / n, 1.0F - f2 / n2);
      GL20.glUniform1f(this.intValue4, f3);
      GL20.glUniform1f(this.intValue, fArray[0]);
      GL20.glUniform1f(this.intValue2, fArray[1]);
      GL20.glUniform1f(this.intValue7, fArray[2]);
   }

   private int calculateNumber(InputStream inputStream, int n) throws IOException {
      int n2 = GL20.glCreateShader(n);
      GL20.glShaderSource(n2, this.computeText(inputStream));
      GL20.glCompileShader(n2);
      int n3 = GL20.glGetShaderi(n2, 35713);
      if (n3 == 0) {
         System.err.println(GL20.glGetShaderInfoLog(n2, GL20.glGetShaderi(n2, 35716)));
         throw new IllegalStateException("compile");
      } else {
         return n2;
      }
   }
}
