package wtf.novoline.utils.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class ShaderProgram {
   private List<ShaderUniform> uniforms;
   private int fragmentShader;
   private int vertexShader;
   private int program = ARBShaderObjects.glCreateProgramObjectARB();

   public ShaderProgram withFragmentSource(String string) {
      this.fragmentShader = this.compileShader(string, 35632);
      return this;
   }

   public ShaderProgram link() {
      OpenGlHelper.glAttachShader(this.program, this.vertexShader);
      OpenGlHelper.glAttachShader(this.program, this.fragmentShader);
      OpenGlHelper.glLinkProgram(this.program);

      for (ShaderUniform shaderUniform : this.uniforms) {
         shaderUniform.setLocation(GL20.glGetUniformLocation(this.program, shaderUniform.name));
      }

      return this;
   }

   public void drawFramebufferScaled(Framebuffer framebuffer) {
      ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
      double d = scaledResolution.getScaledWidth_double();
      double d2 = scaledResolution.getScaledHeight_double();
      GlStateManager.enableTexture2D();
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      framebuffer.bindFramebufferTexture();
      double d3 = (double)framebuffer.framebufferWidth / framebuffer.framebufferTextureWidth;
      double d4 = (double)framebuffer.framebufferHeight / framebuffer.framebufferTextureHeight;
      GL11.glBegin(7);
      GL11.glTexCoord2d(0.0, 0.0);
      int n = 8;
      GL11.glVertex2d(0.0, d2);
      GL11.glTexCoord2d(d3, 0.0);
      GL11.glVertex2d(d, d2);
      GL11.glTexCoord2d(d3, d4);
      GL11.glVertex2d(d, 0.0);
      GL11.glTexCoord2d(0.0, d4);
      GL11.glVertex2d(0.0, 0.0);
      GL11.glEnd();
      framebuffer.unbindFramebufferTexture();
   }

   public void use() {
      GL20.glUseProgram(this.program);
   }

   private int compileShader(String string, int n) {
      int n2 = ARBShaderObjects.glCreateShaderObjectARB(n);
      ARBShaderObjects.glShaderSourceARB(n2, string);
      ARBShaderObjects.glCompileShaderARB(n2);
      return n2;
   }

   public ShaderProgram withVertexSource(String string) {
      this.vertexShader = this.compileShader(string, 35633);
      return this;
   }

   public ShaderProgram() {
      this.uniforms = new ArrayList();
   }

   public ShaderProgram withUniforms(ShaderUniform... shaderUniformArray) {
      this.uniforms.addAll(Arrays.asList(shaderUniformArray));
      return this;
   }

   public int getProgram() {
      return this.program;
   }

   public static ShaderProgram create() {
      return new ShaderProgram();
   }

   public void drawFramebuffer(Framebuffer framebuffer) {
      ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
      double d = scaledResolution.getAmount2();
      double d2 = scaledResolution.getAmount();
      GlStateManager.enableTexture2D();
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      framebuffer.bindFramebufferTexture();
      double d3 = (double)framebuffer.framebufferWidth / framebuffer.framebufferTextureWidth;
      double d4 = (double)framebuffer.framebufferHeight / framebuffer.framebufferTextureHeight;
      GL11.glBegin(7);
      GL11.glTexCoord2d(0.0, 0.0);
      GL11.glVertex2d(0.0, d2);
      GL11.glTexCoord2d(d3, 0.0);
      boolean flag = false;
      GL11.glVertex2d(d, d2);
      GL11.glTexCoord2d(d3, d4);
      GL11.glVertex2d(d, 0.0);
      GL11.glTexCoord2d(0.0, d4);
      GL11.glVertex2d(0.0, 0.0);
      GL11.glEnd();
      framebuffer.unbindFramebufferTexture();
   }

   public void stopUsing() {
      GL20.glUseProgram(0);
   }
}
