package wtf.novoline.utils.render;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class RoundedRectShader extends ScreenShader {
   private Framebuffer framebuffer;
   private Framebuffer framebuffer2;
   private final ShaderUniform shaderUniform;
   private final ShaderUniform shaderUniform2;
   private final ShaderUniform shaderUniform3;
   private final ShaderUniform shaderUniform4;
   private final ShaderProgram shaderProgram;
   private final ShaderUniform shaderUniform5;
   private final ShaderUniform shaderUniform6;
   private final ShaderUniform shaderUniform7 = new ShaderUniform("color");
   private double lastDisplayWidth;
   private ShaderProgram shaderProgram2;
   private final ShaderUniform shaderUniform8;
   private int lastGuiScale;
   private double lastDisplayHeight;
   private final ShaderUniform shaderUniform9;

   public RoundedRectShader() {
      this.shaderUniform2 = new ShaderUniform("screenSize");
      this.shaderUniform4 = new ShaderUniform("dimensions");
      this.shaderUniform5 = new ShaderUniform("position");
      this.shaderUniform6 = new ShaderUniform("radius");
      this.shaderUniform = new ShaderUniform("scale");
      this.shaderUniform9 = new ShaderUniform("edgeSoftness");
      this.shaderUniform8 = new ShaderUniform("texture");
      this.shaderUniform3 = new ShaderUniform("texture2");
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\tgl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(color.r, color.g, color.b, smoothedAlpha * color.a), smoothedAlpha * color.a);\n}"
         )
         .withUniforms(
            this.shaderUniform7,
            this.shaderUniform2,
            this.shaderUniform4,
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform,
            this.shaderUniform9
         )
         .link();
      this.shaderProgram2 = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\nuniform sampler2D texture;\nuniform sampler2D texture2;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    vec4 tex = texture2D(texture2, uv); \n    if(texture2D(texture, uv).a == 0) return;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\t  gl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(tex.r, tex.g, tex.b, smoothedAlpha * tex.a), smoothedAlpha * tex.a);\n}"
         )
         .withUniforms(
            this.shaderUniform7,
            this.shaderUniform2,
            this.shaderUniform4,
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform,
            this.shaderUniform9,
            this.shaderUniform8,
            this.shaderUniform3
         )
         .link();
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, float f, Runnable runnable) {
      if (this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight
         || this.lastGuiScale != this.minecraft.gameSettings.guiScale) {
         this.initialize();
      }

      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.framebuffer2.framebufferClear();
      this.framebuffer2.bindFramebuffer(false);
      runnable.run();
      this.framebuffer2.unbindFramebuffer();
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      RenderUtils.drawRectSized(d, d2, d3, d4, Colors.WHITE.getColor());
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL13.glActiveTexture(34005);
      GL11.glBindTexture(3553, this.framebuffer2.framebufferTexture);
      GL13.glActiveTexture(33984);
      this.shaderProgram2.use();
      this.shaderUniform7.set4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.shaderUniform2.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform4.set2f((float)d3, (float)d4);
      this.shaderUniform5.set2f((float)(d - d3 / 2.0 * (f - 1.0F)), (float)(d2 - d4 / 2.0 * (f - 1.0F)));
      this.shaderUniform6.set1f((float)(d5 * f));
      this.shaderUniform.set1f(f);
      this.shaderUniform9.set1f((float)d6);
      this.shaderUniform8.set1i(20);
      this.shaderUniform3.set1i(21);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram2.drawFramebuffer(this.minecraft.getFramebuffer());
      this.shaderProgram2.stopUsing();
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, float f, Runnable runnable, float f2) {
      if (this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight
         || this.lastGuiScale != this.minecraft.gameSettings.guiScale) {
         this.initialize();
      }

      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.framebuffer2.framebufferClear();
      this.framebuffer2.bindFramebuffer(false);
      runnable.run();
      this.framebuffer2.unbindFramebuffer();
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      RenderUtils.drawRectSized(d, d2, d3, d4, Colors.WHITE.getColor());
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL13.glActiveTexture(34005);
      GL11.glBindTexture(3553, this.framebuffer2.framebufferTexture);
      GL13.glActiveTexture(33984);
      this.shaderProgram2.use();
      this.shaderUniform7.set4f(1.0F, 1.0F, 1.0F, f2);
      this.shaderUniform2.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform4.set2f((float)d3, (float)d4);
      this.shaderUniform5.set2f((float)(d - d3 / 2.0 * (f - 1.0F)), (float)(d2 - d4 / 2.0 * (f - 1.0F)));
      this.shaderUniform6.set1f((float)(d5 * f));
      this.shaderUniform.set1f(f);
      this.shaderUniform9.set1f((float)d6);
      this.shaderUniform8.set1i(20);
      this.shaderUniform3.set1i(21);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram2.drawFramebuffer(this.minecraft.getFramebuffer());
      this.shaderProgram2.stopUsing();
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, float f, float[] fArray, Runnable runnable) {
      if (this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight
         || this.lastGuiScale != this.minecraft.gameSettings.guiScale) {
         this.initialize();
      }

      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.framebuffer2.framebufferClear();
      this.framebuffer2.bindFramebuffer(false);
      runnable.run();
      this.framebuffer2.unbindFramebuffer();
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      RenderUtils.drawRectSized(fArray[0], fArray[1], fArray[2], fArray[3], -1);
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL13.glActiveTexture(34005);
      GL11.glBindTexture(3553, this.framebuffer2.framebufferTexture);
      GL13.glActiveTexture(33984);
      this.shaderProgram2.use();
      this.shaderUniform7.set4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.shaderUniform2.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform4.set2f((float)d3, (float)d4);
      this.shaderUniform5.set2f((float)(d - d3 / 2.0 * (f - 1.0F)), (float)(d2 - d4 / 2.0 * (f - 1.0F)));
      this.shaderUniform6.set1f((float)(d5 * f));
      this.shaderUniform.set1f(f);
      this.shaderUniform9.set1f((float)d6);
      this.shaderUniform8.set1i(20);
      this.shaderUniform3.set1i(21);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram2.drawFramebuffer(this.minecraft.getFramebuffer());
      this.shaderProgram2.stopUsing();
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
   }

   public void initialize() {
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.framebuffer2 = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.shaderProgram2 = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\nuniform sampler2D texture;\nuniform sampler2D texture2;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    vec4 tex = texture2D(texture2, uv); \n    if(texture2D(texture, uv).a == 0) return;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\t  gl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(tex.r, tex.g, tex.b, smoothedAlpha * color.a), smoothedAlpha * color.a);\n}"
         )
         .withUniforms(
            this.shaderUniform7,
            this.shaderUniform2,
            this.shaderUniform4,
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform,
            this.shaderUniform9,
            this.shaderUniform8,
            this.shaderUniform3
         )
         .link();
   }
}
