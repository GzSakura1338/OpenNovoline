package wtf.novoline.utils.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class GaussianBlur {
   private Framebuffer framebuffer;
   private int programId;
   private HashMap<String, Integer> uniformLocations;
   private int fragmentShaderId;
   public int lastDisplayWidth;
   private Minecraft minecraft = Minecraft.getMinecraft();
   private int vertexShaderId;
   public int lastGuiScale;
   public Framebuffer framebuffer2;
   public Framebuffer framebuffer3;
   public int lastDisplayHeight;

   private void drawFramebufferQuad(Framebuffer framebuffer, ScaledResolution scaledResolution) {
      GL11.glBindTexture(3553, framebuffer.framebufferTexture);
      GL11.glBegin(7);
      GL11.glTexCoord2d(0.0, 1.0);
      GL11.glVertex2d(0.0, 0.0);
      GL11.glTexCoord2d(0.0, 0.0);
      GL11.glVertex2d(0.0, scaledResolution.getScaledHeight_double());
      GL11.glTexCoord2d(1.0, 0.0);
      GL11.glVertex2d(scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double());
      GL11.glTexCoord2d(1.0, 1.0);
      GL11.glVertex2d(scaledResolution.getScaledWidth_double(), 0.0);
      GL11.glEnd();
   }

   public void handleColor(Color color, int n, int n2, Consumer consumer, boolean flag) {
      GL11.glPushMatrix();
      GL11.glPushAttrib(8256);
      GlStateManager.enableAlpha();
      if (this.lastGuiScale != this.minecraft.gameSettings.guiScale
         || this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight) {
         this.run();
      }

      this.framebuffer2.framebufferClear();
      this.framebuffer3.framebufferClear();
      this.framebuffer3.bindFramebuffer(false);
      consumer.accept("");
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GL11.glDisable(3008);
      this.framebuffer2.bindFramebuffer(false);
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      OpenGlHelper.glUseProgram(this.programId);
      this.setUniforms(color, n, n2);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 1.0F, 0.0F);
      this.drawFramebufferQuad(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
      this.drawFramebufferQuad(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      this.minecraft.getFramebuffer().bindFramebuffer(true);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 0.0F, 1.0F);
      this.drawFramebufferQuad(this.framebuffer2, scaledResolution);
      OpenGlHelper.glUseProgram(0);
      GlStateManager.disableBlend();
      GL11.glPopMatrix();
      GL11.glPopAttrib();
      GL11.glEnable(3008);
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      if (flag) {
         consumer.accept("");
      }
   }

   public void setUniforms(Color color, int n, int n2) {
      GL20.glUniform1i((Integer)this.uniformLocations.get("texture"), 0);
      GL20.glUniform1i((Integer)this.uniformLocations.get("texture2"), 8);
      GL20.glUniform2f((Integer)this.uniformLocations.get("texelSize"), 1.0F / this.minecraft.displayWidth, 1.0F / this.minecraft.displayHeight);
      GL20.glUniform1f((Integer)this.uniformLocations.get("alpha"), 0.011764706F * n);
      GL20.glUniform1i((Integer)this.uniformLocations.get("radius"), n2);
      GL20.glUniform3f((Integer)this.uniformLocations.get("color"), color.getRed(), color.getGreen(), color.getBlue());
   }

   private void setDefaultUniforms(int n, int n2, int n3) {
      GL20.glUniform1i((Integer)this.uniformLocations.get("texture"), 0);
      GL20.glUniform1i((Integer)this.uniformLocations.get("texture2"), 8);
      GL20.glUniform2f((Integer)this.uniformLocations.get("texelSize"), 1.0F / this.minecraft.displayWidth, 1.0F / this.minecraft.displayHeight);
      GL20.glUniform1f((Integer)this.uniformLocations.get("alpha"), 3.0F);
      GL20.glUniform1i((Integer)this.uniformLocations.get("radius"), 15);
      GL20.glUniform3f((Integer)this.uniformLocations.get("color"), n, n2, n3);
   }

   private void drawFramebufferQuad2(Framebuffer framebuffer, ScaledResolution scaledResolution) {
      GL11.glBindTexture(3553, framebuffer.framebufferTexture);
      GL11.glBegin(7);
      GL11.glTexCoord2d(0.0, 1.0);
      GL11.glVertex2d(0.0, 0.0);
      GL11.glTexCoord2d(0.0, 0.0);
      GL11.glVertex2d(0.0, scaledResolution.getAmount());
      GL11.glTexCoord2d(1.0, 0.0);
      GL11.glVertex2d(scaledResolution.getAmount2(), scaledResolution.getAmount());
      GL11.glTexCoord2d(1.0, 1.0);
      GL11.glVertex2d(scaledResolution.getAmount2(), 0.0);
      GL11.glEnd();
   }

   public void run() {
      this.framebuffer3 = this.computeFramebuffer(this.framebuffer3);
      this.framebuffer2 = this.computeFramebuffer(this.framebuffer2);
   }

   public GaussianBlur(boolean flag) {
      this.programId = ARBShaderObjects.glCreateProgramObjectARB();
      this.uniformLocations = new HashMap();
      this.vertexShaderId = this.compileShader(
         "void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}", 35633
      );
      if (flag) {
         this.fragmentShaderId = this.compileShader(
            "#version 120\nuniform sampler2D texture;\nuniform sampler2D texture2;\nuniform vec2 texelSize;\nuniform vec2 direction;\nuniform float alpha;\nuniform vec3 color;\nuniform int radius;\n\nfloat gaussian(float x, float sigma) {\n    float power_2 = x / sigma;\n    return (1.0 / (sigma * 2.50662827463)) * exp(-0.5 * (power_2 * power_2));\n}\n\nvoid main() {\n    vec2 texCoord = gl_TexCoord[0].st;\n\n    vec4 blurred_color = vec4(0.0);\n\n    for (float r = -radius; r <= radius; r++) {\n        blurred_color += texture2D(texture, texCoord + r * texelSize * direction) * gaussian(r, radius / 2);\n    }\n\n    if (blurred_color.a > 0) {\n        if (direction.x == 0) {\n            gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a * alpha);\n        } else {\n            gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a);\n        }\n    }\n}",
            35632
         );
      } else {
         this.fragmentShaderId = this.compileShader(
            "#version 120\nuniform sampler2D texture;\nuniform sampler2D texture2;\nuniform vec2 texelSize;\nuniform vec2 direction;\nuniform float alpha;\nuniform vec3 color;\nuniform int radius;\n\nfloat gaussian(float x, float sigma) {\n    float power_2 = x / sigma;\n    return (1.0 / (sigma * 2.50662827463)) * exp(-0.5 * (power_2 * power_2));\n}\n\nvoid main() {\n    vec2 texCoord = gl_TexCoord[0].st;\n\n    if (direction.y == 1)\n        if (texture2D(texture2, texCoord).a != 0.0) return;\n\n    vec4 blurred_color = vec4(0.0);\n\n    for (float r = -radius; r <= radius; r++) {\n        blurred_color += texture2D(texture, texCoord + r * texelSize * direction) * gaussian(r, radius / 2);\n    }\n\n    if (blurred_color.a > 0) {\n        if (direction.x == 0) {\n            gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a * alpha);\n        } else {\n            gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a);\n        }\n    }\n}",
            35632
         );
      }

      OpenGlHelper.glAttachShader(this.programId, this.vertexShaderId);
      OpenGlHelper.glAttachShader(this.programId, this.fragmentShaderId);
      OpenGlHelper.glLinkProgram(this.programId);
      this.uniformLocations.put("texture", GL20.glGetUniformLocation(this.programId, "texture"));
      this.uniformLocations.put("texture2", GL20.glGetUniformLocation(this.programId, "texture2"));
      this.uniformLocations.put("texelSize", GL20.glGetUniformLocation(this.programId, "texelSize"));
      this.uniformLocations.put("direction", GL20.glGetUniformLocation(this.programId, "direction"));
      this.uniformLocations.put("alpha", GL20.glGetUniformLocation(this.programId, "alpha"));
      this.uniformLocations.put("radius", GL20.glGetUniformLocation(this.programId, "radius"));
      this.uniformLocations.put("color", GL20.glGetUniformLocation(this.programId, "color"));
   }

   public Framebuffer computeFramebuffer2(Color color, int n, int n2, Consumer consumer) {
      GL11.glPushMatrix();
      GL11.glPushAttrib(8256);
      GlStateManager.enableAlpha();
      if (this.lastGuiScale != this.minecraft.gameSettings.guiScale
         || this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight) {
         this.run();
         this.framebuffer = this.computeFramebuffer(this.framebuffer);
      }

      this.framebuffer2.framebufferClear();
      this.framebuffer3.framebufferClear();
      this.framebuffer3.bindFramebuffer(false);
      consumer.accept("");
      GL11.glDisable(3008);
      this.framebuffer2.bindFramebuffer(false);
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      OpenGlHelper.glUseProgram(this.programId);
      this.setUniforms(color, n, n2);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 1.0F, 0.0F);
      this.drawFramebufferQuad2(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
      this.drawFramebufferQuad2(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 0.0F, 1.0F);
      this.drawFramebufferQuad2(this.framebuffer2, scaledResolution);
      OpenGlHelper.glUseProgram(0);
      GL11.glPopMatrix();
      GL11.glPopAttrib();
      GL11.glEnable(3008);
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      return this.framebuffer;
   }

   private Framebuffer computeFramebuffer(Framebuffer framebuffer) {
      if (framebuffer != null) {
         framebuffer.deleteFramebuffer();
      }

      return new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
   }

   private int compileShader(String string, int n) {
      int n2 = ARBShaderObjects.glCreateShaderObjectARB(n);
      ARBShaderObjects.glShaderSourceARB(n2, string);
      ARBShaderObjects.glCompileShaderARB(n2);
      return n2;
   }

   public void handleColor2(Color color, int n, int n2, Consumer consumer, boolean flag) {
      GL11.glPushMatrix();
      GL11.glPushAttrib(8256);
      GlStateManager.enableAlpha();
      if (this.lastGuiScale != this.minecraft.gameSettings.guiScale
         || this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight) {
         this.run();
      }

      this.framebuffer2.framebufferClear();
      this.framebuffer3.framebufferClear();
      this.framebuffer3.bindFramebuffer(false);
      consumer.accept("");
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GL11.glDisable(3008);
      this.framebuffer2.bindFramebuffer(false);
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      OpenGlHelper.glUseProgram(this.programId);
      this.setUniforms(color, n, n2);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 1.0F, 0.0F);
      this.drawFramebufferQuad2(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
      this.drawFramebufferQuad2(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      this.minecraft.getFramebuffer().bindFramebuffer(true);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 0.0F, 1.0F);
      this.drawFramebufferQuad2(this.framebuffer2, scaledResolution);
      OpenGlHelper.glUseProgram(0);
      GlStateManager.disableBlend();
      GL11.glPopMatrix();
      GL11.glPopAttrib();
      GL11.glEnable(3008);
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      if (flag) {
         consumer.accept("");
      }
   }

   public Framebuffer computeFramebuffer(Color color, int n, int n2, Consumer consumer) {
      GL11.glPushMatrix();
      GL11.glPushAttrib(8256);
      GlStateManager.enableAlpha();
      if (this.lastGuiScale != this.minecraft.gameSettings.guiScale
         || this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight) {
         this.run();
         this.framebuffer = this.computeFramebuffer(this.framebuffer);
      }

      this.framebuffer2.framebufferClear();
      this.framebuffer3.framebufferClear();
      this.framebuffer3.bindFramebuffer(false);
      consumer.accept("");
      GL11.glDisable(3008);
      this.framebuffer2.bindFramebuffer(false);
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      OpenGlHelper.glUseProgram(this.programId);
      this.setUniforms(color, n, n2);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 1.0F, 0.0F);
      this.drawFramebufferQuad(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
      this.drawFramebufferQuad(this.framebuffer3, scaledResolution);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      GL20.glUniform2f((Integer)this.uniformLocations.get("direction"), 0.0F, 1.0F);
      this.drawFramebufferQuad(this.framebuffer2, scaledResolution);
      OpenGlHelper.glUseProgram(0);
      GL11.glPopMatrix();
      GL11.glPopAttrib();
      GL11.glEnable(3008);
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      return this.framebuffer;
   }
}
