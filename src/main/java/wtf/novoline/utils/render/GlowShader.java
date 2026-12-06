package wtf.novoline.utils.render;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.util.ConcurrentModificationException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class GlowShader {
   private static final Minecraft MINECRAFT = Minecraft.getMinecraft();
   private Framebuffer framebuffer;
   private Framebuffer framebuffer2 = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, true);
   private ShaderUniform shaderUniform;
   private ShaderUniform shaderUniform2;
   private ShaderUniform shaderUniform3;
   private ShaderUniform shaderUniform4;
   private ShaderUniform shaderUniform5;
   private ShaderUniform shaderUniform6;
   private ShaderUniform shaderUniform7;
   private ShaderProgram shaderProgram;
   private ShaderUniform shaderUniform8;
   private ShaderUniform shaderUniform9;
   private GaussianKernel gaussianKernel;

   public GlowShader() {
      this.framebuffer = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, true);
      this.gaussianKernel = new GaussianKernel(0);
      this.shaderUniform8 = new ShaderUniform("u_radius");
      this.shaderUniform5 = new ShaderUniform("u_kernel");
      this.shaderUniform2 = new ShaderUniform("u_diffuse_sampler");
      this.shaderUniform6 = new ShaderUniform("u_other_sampler");
      this.shaderUniform = new ShaderUniform("u_texel_size");
      this.shaderUniform7 = new ShaderUniform("u_direction");
      this.shaderUniform4 = new ShaderUniform("colored");
      this.shaderUniform3 = new ShaderUniform("alpha");
      this.shaderUniform9 = new ShaderUniform("color");
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform sampler2D u_diffuse_sampler;\nuniform sampler2D u_other_sampler;\nuniform vec2 u_texel_size;\nuniform vec2 u_direction;\nuniform float u_radius;\nuniform float u_kernel[128];\nuniform float alpha;\nuniform bool colored;\nuniform vec3 color;\n\nvoid main(void)\n{\n    vec2 uv = gl_TexCoord[0].st;\n\n    if (u_direction.x == 0.0) {\n        float alpha = texture2D(u_other_sampler, uv).a;\n        if (alpha > 0.0) discard;\n    }\n\n    float half_radius = u_radius / 2.0;\n    vec4 pixel_color = texture2D(u_diffuse_sampler, uv);\n    pixel_color.rgb *= pixel_color.a;\n    pixel_color *= u_kernel[0];\n\n    for (float f = 1; f <= u_radius; f++) {\n        vec2 offset = f * u_texel_size * u_direction;\n        vec4 left = texture2D(u_diffuse_sampler, uv - offset);\n        vec4 right = texture2D(u_diffuse_sampler, uv + offset);\n\n        left.rgb *= left.a;\n        right.rgb *= right.a;\n        pixel_color += (left + right) * u_kernel[int(f)];\n    }\n\n    gl_FragColor = vec4(colored ? color.rgb : pixel_color.rgb / pixel_color.a, pixel_color.a * alpha);\n}\n"
         )
         .withUniforms(
            this.shaderUniform8,
            this.shaderUniform5,
            this.shaderUniform2,
            this.shaderUniform6,
            this.shaderUniform,
            this.shaderUniform7,
            this.shaderUniform3,
            this.shaderUniform4,
            this.shaderUniform9
         )
         .link();
   }

   public void handleNumber(int n, int n2, boolean flag, Runnable runnable, Color color) {
      this.run();
      this.framebuffer2.bindFramebuffer(true);

      try {
         runnable.run();
      } catch (ConcurrentModificationException concurrentModificationException) {
      }

      this.framebuffer.bindFramebuffer(true);
      this.shaderProgram.use();
      float f = 0.003921569F * n2;
      this.shaderUniform3.set1f(f);
      if (color == null) {
         this.shaderUniform4.setBoolean(false);
      } else {
         this.shaderUniform4.setBoolean(true);
         this.shaderUniform9.set3f(0.003921569F * color.getRed(), 0.003921569F * color.getGreen(), 0.003921569F * color.getBlue());
      }

      if (this.gaussianKernel.getRadius() != n) {
         this.gaussianKernel = new GaussianKernel(n);
         this.gaussianKernel.run();
         FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(n);
         floatBuffer.put(this.gaussianKernel.getWeights());
         floatBuffer.flip();
         this.shaderUniform8.set1f(n);
         this.shaderUniform5.set1fv(floatBuffer);
         this.shaderUniform2.set1i(0);
         this.shaderUniform6.set1i(15);
      }

      this.shaderUniform.set2f(1.0F / MINECRAFT.displayWidth, 1.0F / MINECRAFT.displayHeight);
      this.shaderUniform7.set2f(1.0F, 0.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(1, 770);
      boolean flag2 = GL11.glIsEnabled(3008);
      if (!flag2) {
         GlStateManager.enableAlpha();
      }

      GL11.glAlphaFunc(516, 0.0F);
      this.framebuffer2.bindFramebufferTexture();
      if (flag) {
         this.shaderProgram.drawFramebuffer(this.framebuffer2);
      } else {
         this.shaderProgram.drawFramebufferScaled(this.framebuffer2);
      }

      MINECRAFT.getFramebuffer().bindFramebuffer(true);
      GlStateManager.blendFunc(770, 771);
      this.shaderUniform7.set2f(0.0F, 1.0F);
      this.framebuffer.bindFramebufferTexture();
      GL13.glActiveTexture(33999);
      this.framebuffer2.bindFramebufferTexture();
      GL13.glActiveTexture(33984);
      if (flag) {
         this.shaderProgram.drawFramebuffer(this.framebuffer2);
      } else {
         this.shaderProgram.drawFramebufferScaled(this.framebuffer2);
      }

      GlStateManager.disableBlend();
      if (!flag2) {
         GlStateManager.disableAlpha();
      }

      this.shaderProgram.stopUsing();
   }

   public void run() {
      if (MINECRAFT.displayWidth == this.framebuffer2.framebufferWidth && MINECRAFT.displayHeight == this.framebuffer2.framebufferHeight) {
         this.framebuffer2.framebufferClear();
         this.framebuffer.framebufferClear();
      } else {
         this.framebuffer2.deleteFramebuffer();
         this.framebuffer2 = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, true);
         this.framebuffer.deleteFramebuffer();
         this.framebuffer = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, true);
      }

      this.framebuffer2.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.framebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
   }
}
