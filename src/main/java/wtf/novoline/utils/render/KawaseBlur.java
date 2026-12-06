package wtf.novoline.utils.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import wtf.novoline.event.BlurMaskRenderEvent;
import wtf.novoline.event.EventBus;

public class KawaseBlur {
   private static final Minecraft MINECRAFT = Minecraft.getMinecraft();
   private Framebuffer framebuffer;
   private List<Framebuffer> list;
   private final ShaderUniform shaderUniform;
   private final ShaderUniform shaderUniform2;
   private final ShaderUniform shaderUniform3 = new ShaderUniform("texture");
   private final ShaderUniform shaderUniform4;
   private final ShaderUniform shaderUniform5;
   private final ShaderUniform shaderUniform6;
   private ShaderProgram shaderProgram;
   private ShaderProgram shaderProgram2;
   private final ShaderUniform shaderUniform7;
   private final ShaderUniform shaderUniform8;

   private void createPasses(int n) {
      for (Framebuffer framebuffer : this.list) {
         framebuffer.deleteFramebuffer();
      }

      this.list.clear();
      int n2 = 1;
      float f = n + 0.1F;

      for (int i = 0; i < Math.round(f / 2.0F); i++) {
         this.list.add(new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, false));
         if (i == Math.round(f / 2.0F) - 1) {
            int n3 = n % 2;
         }

         n2 <<= 1;
      }

      for (int j = Math.round(f / 2.0F); j < n; j++) {
         n2 >>= 1;
         this.list.add(new Framebuffer(MINECRAFT.displayWidth / n2, MINECRAFT.displayHeight / n2, false));
      }
   }

   public void render() {
      int n = 8;
      GlStateManager.enableAlpha();
      GL11.glAlphaFunc(516, 0.0F);
      this.framebuffer.bindFramebuffer(false);
      this.framebuffer.run();
      EventBus.post(new BlurMaskRenderEvent());
      if (MINECRAFT.currentScreen != null) {
         MINECRAFT.currentScreen.onGuiClosed();
      }

      this.framebuffer.unbindFramebuffer();
      this.shaderProgram.use();
      this.shaderUniform3.set1i(0);
      Framebuffer framebuffer2 = MINECRAFT.getFramebuffer();
      float f = 1.0F;
      Framebuffer framebuffer = (Framebuffer)this.list.get(0);
      framebuffer.bindFramebuffer(true);
      int n2 = framebuffer.framebufferWidth;
      int n3 = framebuffer.framebufferHeight;
      this.shaderUniform2.set2f(3.0F / n2, 3.0F / n3);
      this.shaderUniform6.set1f(n / 2.0F);
      this.shaderProgram.drawFramebufferScaled(framebuffer2);
      framebuffer2 = framebuffer;
      this.shaderProgram2.use();
      this.shaderUniform.set1i(0);
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      this.shaderUniform5.set1i(0);
      this.shaderUniform8.set1i(20);
      int n4 = 0;
      int n5 = 32;

      for (int i = n / 2; i < n; i++) {
         n5 >>= 1;
         Framebuffer framebuffer4 = (Framebuffer)this.list.get(i);
         framebuffer4.bindFramebuffer(true);
         framebuffer4.run();
         int n6 = framebuffer4.framebufferWidth;
         int n7 = framebuffer4.framebufferHeight;
         this.shaderUniform7.set2f(3.0F / n6, 3.0F / n7);
         this.shaderUniform4.set1f((n / 2.0F - n4 + f) / n5);
         if (i == n - 1) {
            this.shaderUniform5.set1i(1);
         }

         this.shaderProgram2.drawFramebufferScaled(framebuffer2);
         framebuffer2 = framebuffer4;
         n4++;
      }

      this.shaderProgram2.stopUsing();
      MINECRAFT.getFramebuffer().bindFramebuffer(true);
      this.shaderProgram2.drawFramebufferScaled(framebuffer2);
      GlStateManager.bindTexture(0);
      GL11.glAlphaFunc(516, 0.1F);
      GlStateManager.disableDepth();
      GlStateManager.enableAlpha();
   }

   public void run() {
      this.shaderProgram2 = ShaderProgram.create()
         .withFragmentSource(
            "#version 120\n\nuniform sampler2D texture, stencil;\nuniform vec2 texelSize;\nuniform float offset;\nuniform int req;\n\nvoid main() {\n    vec2 uv = gl_TexCoord[0].xy;\n    float alpha = texture2D(stencil, uv).a;\n    if (req == 0) {\n        alpha = 1;\n    }\n\n    vec4 sum = texture2D(texture, uv + vec2(-texelSize.x * 2.0, 0.0) * offset);\n    sum += texture2D(texture, uv + vec2(-texelSize.x, texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(0.0, texelSize.y * 2.0) * offset);\n    sum += texture2D(texture, uv + vec2(texelSize.x, texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(texelSize.x * 2.0, 0.0) * offset);\n    sum += texture2D(texture, uv + vec2(texelSize.x, -texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(0.0, -texelSize.y * 2.0) * offset);\n    sum += texture2D(texture, uv + vec2(-texelSize.x, -texelSize.y) * offset) * 2.0;\n\n    gl_FragColor = vec4(sum.rgb / 12.0, alpha);\n}"
         )
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withUniforms(this.shaderUniform, this.shaderUniform8, this.shaderUniform7, this.shaderUniform4, this.shaderUniform5)
         .link();
      this.shaderProgram = ShaderProgram.create()
         .withFragmentSource(
            "#version 120\n\nuniform sampler2D texture;\nuniform vec2 texelSize;\nuniform float offset;\n\nvoid main() {\n    vec2 uv = gl_TexCoord[0].xy;\n    float alpha = texture2D(texture, uv).a;\n    \n    vec4 sum = texture2D(texture, uv) * 4.0;\n\tsum += texture2D(texture, uv + texelSize.xy);\n\tsum += texture2D(texture, uv + vec2(-texelSize.x, -texelSize.y));\n\tsum += texture2D(texture, uv + vec2(texelSize.x, -texelSize.y));\n\tsum += texture2D(texture, uv + vec2(-texelSize.x, texelSize.y));\n    gl_FragColor = vec4(sum.rgb / 8.0,alpha);\n}"
         )
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withUniforms(this.shaderUniform3, this.shaderUniform2, this.shaderUniform6)
         .link();
      this.framebuffer = new Framebuffer(MINECRAFT.displayWidth, MINECRAFT.displayHeight, false);
      this.framebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.createPasses(8);
   }

   public KawaseBlur() {
      this.shaderUniform2 = new ShaderUniform("texelSize");
      this.shaderUniform6 = new ShaderUniform("offset");
      this.shaderProgram = ShaderProgram.create()
         .withFragmentSource(
            "#version 120\n\nuniform sampler2D texture;\nuniform vec2 texelSize;\nuniform float offset;\n\nvoid main() {\n    vec2 uv = gl_TexCoord[0].xy;\n    float alpha = texture2D(texture, uv).a;\n    \n    vec4 sum = texture2D(texture, uv) * 4.0;\n\tsum += texture2D(texture, uv + texelSize.xy);\n\tsum += texture2D(texture, uv + vec2(-texelSize.x, -texelSize.y));\n\tsum += texture2D(texture, uv + vec2(texelSize.x, -texelSize.y));\n\tsum += texture2D(texture, uv + vec2(-texelSize.x, texelSize.y));\n    gl_FragColor = vec4(sum.rgb / 8.0,alpha);\n}"
         )
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withUniforms(this.shaderUniform3, this.shaderUniform2, this.shaderUniform6)
         .link();
      this.shaderUniform = new ShaderUniform("texture");
      this.shaderUniform8 = new ShaderUniform("stencil");
      this.shaderUniform7 = new ShaderUniform("texelSize");
      this.shaderUniform4 = new ShaderUniform("offset");
      this.shaderUniform5 = new ShaderUniform("req");
      this.shaderProgram2 = ShaderProgram.create()
         .withFragmentSource(
            "#version 120\n\nuniform sampler2D texture, stencil;\nuniform vec2 texelSize;\nuniform float offset;\nuniform int req;\n\nvoid main() {\n    vec2 uv = gl_TexCoord[0].xy;\n    float alpha = texture2D(stencil, uv).a;\n    if (req == 0) {\n        alpha = 1;\n    }\n\n    vec4 sum = texture2D(texture, uv + vec2(-texelSize.x * 2.0, 0.0) * offset);\n    sum += texture2D(texture, uv + vec2(-texelSize.x, texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(0.0, texelSize.y * 2.0) * offset);\n    sum += texture2D(texture, uv + vec2(texelSize.x, texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(texelSize.x * 2.0, 0.0) * offset);\n    sum += texture2D(texture, uv + vec2(texelSize.x, -texelSize.y) * offset) * 2.0;\n    sum += texture2D(texture, uv + vec2(0.0, -texelSize.y * 2.0) * offset);\n    sum += texture2D(texture, uv + vec2(-texelSize.x, -texelSize.y) * offset) * 2.0;\n\n    gl_FragColor = vec4(sum.rgb / 12.0, alpha);\n}"
         )
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withUniforms(this.shaderUniform, this.shaderUniform8, this.shaderUniform7, this.shaderUniform4, this.shaderUniform5)
         .link();
      this.list = new ArrayList();
      this.run();
   }
}
