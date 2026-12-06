package wtf.novoline.utils.render;

import java.awt.Color;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

public class RoundedBorderShader extends ScreenShader {
   private ShaderUniform shaderUniform;
   private ShaderUniform shaderUniform2;
   private ShaderUniform shaderUniform3;
   private ShaderUniform shaderUniform4 = new ShaderUniform("colorRect");
   private ShaderUniform shaderUniform5;
   private ShaderUniform shaderUniform6;
   private ShaderUniform shaderUniform7;
   private ShaderUniform shaderUniform8;
   private ShaderProgram shaderProgram;
   private ShaderUniform shaderUniform9;
   private ShaderUniform shaderUniform10;

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, Color color2) {
      this.drawInternal(d - d3 * 0.5, d2 - d3 * 0.5, d3, d3, d3, d4, d5, d6, color, color2, 1.0);
   }

   public void draw(
      double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, Color color, Color color2, double d9
   ) {
      this.drawInternal(d, d2, d3, d4, d5, d6, d7, d8, color, color2, d9);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, double d7, Color color, Color color2, double d8) {
      this.drawInternal(d, d2, d3, d4, 0.0, d5, d6, d7, color, color2, d8);
   }

   private void drawInternal(
      double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, Color color, Color color2, double d9
   ) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      this.shaderProgram.use();
      this.shaderUniform4.set4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.shaderUniform.set4f(color2.getRed() / 255.0F, color2.getGreen() / 255.0F, color2.getBlue() / 255.0F, color2.getAlpha() / 255.0F);
      this.shaderUniform3.set1f((float)d8);
      this.shaderUniform7.set1f((float)d7);
      this.shaderUniform5.set2f(this.minecraft.displayWidth, this.minecraft.displayHeight);
      this.shaderUniform9.set2f((float)d3, (float)d4);
      this.shaderUniform8.set2f((float)(d - d3 / 2.0 * (d9 - 1.0)), (float)(d2 - d4 / 2.0 * (d9 - 1.0)));
      this.shaderUniform6.set1f((float)(d5 * d9));
      this.shaderUniform2.set1f((float)d9);
      this.shaderUniform10.set1f((float)d6);
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram.drawFramebufferScaled(this.minecraft.getFramebuffer());
      this.shaderProgram.stopUsing();
      GL11.glAlphaFunc(516, 0.1F);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, double d7, Color color, Color color2) {
      this.drawInternal(d, d2, d3, d4, 0.0, d5, d6, d7, color, color2, 1.0);
   }

   public RoundedBorderShader() {
      this.shaderUniform = new ShaderUniform("colorBorder");
      this.shaderUniform3 = new ShaderUniform("borderThickness");
      this.shaderUniform7 = new ShaderUniform("borderSoftness");
      this.shaderUniform5 = new ShaderUniform("screenSize");
      this.shaderUniform9 = new ShaderUniform("dimensions");
      this.shaderUniform8 = new ShaderUniform("position");
      this.shaderUniform6 = new ShaderUniform("_radius");
      this.shaderUniform2 = new ShaderUniform("scale");
      this.shaderUniform10 = new ShaderUniform("edgeSoftness");
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec2 dimensions;\nuniform vec2 position;\nuniform vec2 screenSize;\nuniform float edgeSoftness;\nuniform float scale;\nuniform float _radius;\nuniform float borderThickness;\nuniform float borderSoftness;\n\nuniform vec4 colorRect;\nuniform vec4 colorBorder;\n\nfloat roundedBoxSDF(vec2 CenterPosition, vec2 Size, vec4 Radius)\n{\n    Radius.xy = (CenterPosition.x > 0.0) ? Radius.xy : Radius.zw;\n    Radius.x  = (CenterPosition.y > 0.0) ? Radius.x  : Radius.y;\n    \n    vec2 q = abs(CenterPosition)-Size+Radius.x;\n    return min(max(q.x,q.y),0.0) + length(max(q,0.0)) - Radius.x;\n}\n\nvoid main(){\n\tvec2 uv = gl_TexCoord[0].xy;\n\tvec2 denormalized = vec2(uv.x * screenSize.x, uv.y * screenSize.y);\n\n\tvec2 size = vec2(dimensions.x*2.0 * scale, dimensions.y*2.0 * scale);\n\tvec2 location = vec2(position.x*2.0,screenSize.y - size.y - position.y*2.0); \n    vec4 radius = vec4(_radius, _radius, _radius, _radius);\n\n    float distance = roundedBoxSDF(denormalized.xy - location - (size / 2.0), size / 2.0, radius);\n\n    float smoothedAlpha = 1.0-smoothstep(0.0, edgeSoftness, distance);\n    float borderAlpha   = 1.0-smoothstep(borderThickness - borderSoftness, borderThickness, abs(distance));\n\n    vec4 res_shadow_with_rect_color = \n        mix(\n            vec4(0, 0, 0, 0),\n            colorRect,\n            min(colorRect.a, smoothedAlpha)\n        );\n   \n    vec4 res_shadow_with_rect_with_border =\n        mix(\n            res_shadow_with_rect_color,\n            colorBorder,\n            min(colorBorder.a, min(borderAlpha, smoothedAlpha))\n        );\n\n    gl_FragColor = res_shadow_with_rect_with_border;\n} "
         )
         .withUniforms(
            this.shaderUniform4,
            this.shaderUniform,
            this.shaderUniform3,
            this.shaderUniform7,
            this.shaderUniform10,
            this.shaderUniform5,
            this.shaderUniform9,
            this.shaderUniform8,
            this.shaderUniform6,
            this.shaderUniform2
         )
         .link();
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, Color color, Color color2) {
      this.drawInternal(d, d2, d3, d4, d5, d6, d7, d8, color, color2, 1.0);
   }

   public void draw(double d, double d2, double d3, double d4, double d5, double d6, Color color, Color color2, double d7) {
      this.drawInternal(d - d3 * 0.5, d2 - d3 * 0.5, d3, d3, d3, d4, d5, d6, color, color2, d7);
   }
}
