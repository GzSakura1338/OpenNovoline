package wtf.novoline.utils.render;

import java.awt.Color;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class MaskedRoundedRectShader extends ScreenShader {
   private int lastGuiScale;
   private double lastDisplayHeight;
   private final ShaderUniform shaderUniform;
   private final ShaderUniform shaderUniform2;
   private double lastDisplayWidth;
   private final ShaderUniform shaderUniform3;
   private final ShaderUniform shaderUniform4;
   private final ShaderUniform shaderUniform5 = new ShaderUniform("color");
   private final ShaderUniform shaderUniform6 = new ShaderUniform("screenSize");
   private final ShaderUniform shaderUniform7;
   private final ShaderUniform shaderUniform8 = new ShaderUniform("dimensions");
   private ShaderProgram shaderProgram;
   private Framebuffer framebuffer;
   private ShaderProgram shaderProgram2;

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, double d7, boolean flag) {
      this.drawSimple(d, d2, d3, d4, d5, d6, color, d7, flag);
   }

   public void draw(
      double d, double d2, double d3, double d4, double d5, double d6, Color color, double[] dArray, double d7, boolean flag
   ) {
      this.drawInternal(d, d2, d3, d4, d5, d6, color, d7, dArray, flag);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, Color color, boolean flag) {
      this.drawSimple(d, d2, d3, d4, 0.0, d5, color, 1.0, flag);
   }

   public void initialize() {
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\nuniform sampler2D texture;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    if(texture2D(texture,uv).a == 0) return;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\tgl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(color.r, color.g, color.b, smoothedAlpha * color.a), smoothedAlpha * color.a);\n}"
         )
         .withUniforms(
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform8,
            this.shaderUniform4,
            this.shaderUniform,
            this.shaderUniform3,
            this.shaderUniform7,
            this.shaderUniform2
         )
         .link();
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, boolean flag) {
      this.drawSimple(d, d2, d3, d4, d5, d6, color, 1.0, flag);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, float f) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.shaderProgram2.use();
      this.shaderUniform5.set4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.shaderUniform6
         .set2f(
            (float)this.minecraft.displayWidth * (this.minecraft.gameSettings.guiScale == 1 ? 2 : 1),
            (float)this.minecraft.displayHeight * (this.minecraft.gameSettings.guiScale == 1 ? 2 : 1)
         );
      this.shaderUniform8.set2f((float)d3, (float)d4);
      this.shaderUniform4.set2f((float)(d - d3 / 2.0 * (f - 1.0F)), (float)(d2 - d4 / 2.0 * (f - 1.0F)));
      this.shaderUniform.set1f((float)(d5 * f));
      this.shaderUniform3.set1f(f);
      this.shaderUniform7.set1f((float)d6);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram2.drawFramebufferScaled(this.minecraft.getFramebuffer());
      this.shaderProgram2.stopUsing();
      GL11.glAlphaFunc(516, 0.1F);
   }

   public void draw(double d, double d2, double d3, double d4, Color color, double d5, boolean flag) {
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d - d3 * 0.5, d2 - d3 * 0.5, d3, d3, d3, d4, color, d5, flag);
   }

   public MaskedRoundedRectShader() {
      this.shaderUniform4 = new ShaderUniform("position");
      this.shaderUniform = new ShaderUniform("radius");
      this.shaderUniform3 = new ShaderUniform("scale");
      this.shaderUniform7 = new ShaderUniform("edgeSoftness");
      this.shaderUniform2 = new ShaderUniform("texture");
      this.shaderProgram2 = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\tgl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(color.r, color.g, color.b, smoothedAlpha * color.a), smoothedAlpha * color.a);\n}"
         )
         .withUniforms(
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform8,
            this.shaderUniform4,
            this.shaderUniform,
            this.shaderUniform3,
            this.shaderUniform7
         )
         .link();
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec4 color;\nuniform vec2 screenSize;\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform float radius;\nuniform float scale;\nuniform float edgeSoftness;\nuniform sampler2D texture;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, float Radius) {\n    return length(max(abs(CenterPosition)-Size+Radius,0.0))-Radius;\n}\n\nvoid main(){\n    vec2 uv = gl_TexCoord[0].xy;\n    if(texture2D(texture,uv).a != 0) return;\n    vec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n    vec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n    vec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0);\n    float distance = roundedBoxSDF(denormalized.xy - location - (size/2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness * 2.0,distance);\n\n\tgl_FragColor = mix(vec4(0.0, 0.0, 0.0, 0.0), vec4(color.r, color.g, color.b, smoothedAlpha * color.a), smoothedAlpha * color.a);\n}"
         )
         .withUniforms(
            this.shaderUniform5,
            this.shaderUniform6,
            this.shaderUniform8,
            this.shaderUniform4,
            this.shaderUniform,
            this.shaderUniform3,
            this.shaderUniform7,
            this.shaderUniform2
         )
         .link();
   }

   public void draw(double d, double d2, double d3, double d4, double d5, Color color, double d6, boolean flag) {
      this.drawSimple(d, d2, d3, d4, 0.0, d5, color, d6, flag);
   }

   private void drawInternal(
      double d, double d2, double d3, double d4, double d5, double d6, Color color, double d7, double[] dArray, boolean flag
   ) {
      if (this.lastDisplayWidth != this.minecraft.displayWidth
         || this.lastDisplayHeight != this.minecraft.displayHeight
         || this.lastGuiScale != this.minecraft.gameSettings.guiScale) {
         this.initialize();
      }

      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      RenderUtils.drawRectSized(dArray[0], dArray[1], dArray[2], dArray[3], -1);
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      this.shaderProgram.use();
      this.shaderUniform5.set4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.shaderUniform6.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform8.set2f((float)d3, (float)d4);
      this.shaderUniform4.set2f((float)(d - d3 / 2.0 * (d7 - 1.0)), (float)(d2 - d4 / 2.0 * (d7 - 1.0)));
      this.shaderUniform.set1f((float)(d5 * d7));
      this.shaderUniform3.set1f((float)d7);
      this.shaderUniform7.set1f((float)d6);
      this.shaderUniform2.set1i(20);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      if (flag) {
         this.shaderProgram.drawFramebuffer(this.minecraft.getFramebuffer());
      } else {
         this.shaderProgram.drawFramebufferScaled(this.minecraft.getFramebuffer());
      }

      this.shaderProgram.stopUsing();
      this.lastDisplayWidth = this.minecraft.displayWidth;
      this.lastDisplayHeight = this.minecraft.displayHeight;
      this.lastGuiScale = this.minecraft.gameSettings.guiScale;
   }

   private void drawSimple(double d, double d2, double d3, double d4, double d5, double d6, Color color, double d7, boolean flag) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.shaderProgram2.use();
      this.shaderUniform5.set4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.shaderUniform6.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform8.set2f((float)d3, (float)d4);
      this.shaderUniform4.set2f((float)(d - d3 / 2.0 * (d7 - 1.0)), (float)(d2 - d4 / 2.0 * (d7 - 1.0)));
      this.shaderUniform.set1f((float)(d5 * d7));
      this.shaderUniform3.set1f((float)d7);
      this.shaderUniform7.set1f((float)d6);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      if (flag) {
         this.shaderProgram2.drawFramebuffer(this.minecraft.getFramebuffer());
      } else {
         this.shaderProgram2.drawFramebufferScaled(this.minecraft.getFramebuffer());
      }

      this.shaderProgram2.stopUsing();
      GL11.glAlphaFunc(516, 0.1F);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, double[] dArray, boolean flag) {
      this.drawInternal(d, d2, d3, d4, d5, d6, color, 1.0, dArray, flag);
   }

   public void draw(double d, double d2, double d3, double d4, Color color, boolean flag) {
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE).draw(d - d3 * 0.5, d2 - d3 * 0.5, d3, d3, d3, d4, color, flag);
   }
}
