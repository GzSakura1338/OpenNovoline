package wtf.novoline.utils.render;

import java.awt.Color;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class MenuBackgroundShader {
   private double doubleValue;
   private Framebuffer framebuffer;
   private int intValue;
   private ShaderUniform shaderUniform;
   private ShaderUniform shaderUniform2 = new ShaderUniform("time");
   private Minecraft minecraft;
   private double doubleValue2;
   private ShaderUniform shaderUniform3;
   private long longValue;
   private ShaderProgram shaderProgram;
   private ShaderUniform shaderUniform4 = new ShaderUniform("resolution");
   private ShaderUniform shaderUniform5;

   private void run() {
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec2 resolution;\nuniform float time;\nuniform sampler2D texture;\nuniform vec4 color;\nuniform vec3 accentColor; \nconst float Pi = 3.14159;\n\nconst int   complexity      = 40;    // More points of color.\nconst float fluid_speed     = 20000.0;  // Drives speed, higher number will make it slower.\nconst float color_intensity = 0.4;\n\nvoid main()\n{\n\t\n  vec2 uv = gl_TexCoord[0].xy;\n  float alph = color.a; \n  vec3 uvC = texture2D(texture,uv).rgb;\n  if(uvC.r == accentColor.r && uvC.g == accentColor.g && uvC.b == accentColor.b) alph = 1.0;\n  if(texture2D(texture, uv).a == 0) return;\n  vec2 p=(2.0*gl_FragCoord.xy-resolution)/max(resolution.x,resolution.y);\n  for(int i=1;i<complexity;i++)\n  {\n    vec2 newp=p + time*0.0003;\n    newp.x+=0.6/float(i)*sin(float(i)*p.y+time/fluid_speed*float(i+2000)) + 0.5;\n    newp.y+=0.6/float(i)*sin(float(i)*p.x+time/fluid_speed*float(i+1909)) - 0.5;\n    p=newp;\n  }\n  vec3 col=vec3(color_intensity*sin(3.0*p.x)+color.r,color_intensity*sin(3.0*p.x)+color.g,color_intensity*sin(3.0*p.x)+color.b);\n  gl_FragColor=vec4(col, alph);\n}"
         )
         .withUniforms(this.shaderUniform2, this.shaderUniform4, this.shaderUniform3, this.shaderUniform5, this.shaderUniform)
         .link();
   }

   public void handleConsumer(Consumer<Void> consumer, Color color) {
      if (this.doubleValue != this.minecraft.displayWidth
         || this.doubleValue2 != this.minecraft.displayHeight
         || this.intValue != this.minecraft.gameSettings.guiScale) {
         this.run();
      }

      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      consumer.accept(null);
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      float f = (float)(System.currentTimeMillis() - this.longValue) / 500.0F;
      this.shaderProgram.use();
      this.shaderUniform3.set1i(20);
      this.shaderUniform2.set1f(f);
      this.shaderUniform4.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform.set3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
      this.shaderUniform5.set4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.framebuffer.bindFramebuffer(false);
      this.shaderProgram.drawFramebufferScaled(this.framebuffer);
      this.shaderProgram.stopUsing();
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram.drawFramebufferScaled(this.framebuffer);
      this.doubleValue = this.minecraft.displayWidth;
      this.doubleValue2 = this.minecraft.displayHeight;
      this.intValue = this.minecraft.gameSettings.guiScale;
   }

   public MenuBackgroundShader() {
      this.shaderUniform3 = new ShaderUniform("texture");
      this.shaderUniform5 = new ShaderUniform("color");
      this.shaderUniform = new ShaderUniform("accentColor");
      this.longValue = System.currentTimeMillis();
      this.minecraft = Minecraft.getMinecraft();
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.run();
   }
}
