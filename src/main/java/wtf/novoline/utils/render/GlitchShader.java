package wtf.novoline.utils.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class GlitchShader {
   private Framebuffer framebuffer;
   private long longValue;
   private double doubleValue;
   private Minecraft minecraft;
   private int intValue;
   private ShaderUniform shaderUniform;
   private ShaderProgram shaderProgram;
   private ShaderUniform shaderUniform2 = new ShaderUniform("iChannel0");
   private ShaderUniform shaderUniform3 = new ShaderUniform("iResolution");
   private double doubleValue2;

   public void setRunnable2(Runnable runnable) {
      if (this.doubleValue2 != this.minecraft.displayWidth
         || this.doubleValue != this.minecraft.displayHeight
         || this.intValue != this.minecraft.gameSettings.guiScale) {
         this.run();
      }

      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      runnable.run();
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      float f = (float)(System.currentTimeMillis() - this.longValue) / 1000.0F;
      this.shaderProgram.use();
      this.shaderUniform2.set1i(20);
      this.shaderUniform.set1f(f);
      this.shaderUniform3.set2f(this.minecraft.displayWidth * 2, this.minecraft.displayHeight * 2);
      this.framebuffer.bindFramebuffer(false);
      this.shaderProgram.drawFramebuffer(this.framebuffer);
      this.shaderProgram.stopUsing();
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram.drawFramebuffer(this.framebuffer);
      this.doubleValue2 = this.minecraft.displayWidth;
      this.doubleValue = this.minecraft.displayHeight;
      this.intValue = this.minecraft.gameSettings.guiScale;
   }

   private void run() {
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec2 iResolution;\nuniform float iTime;\nuniform sampler2D iChannel0;\n\n\nfloat rand(vec2 p)\n{\n    float t = floor(iTime * 20.) / 10.;\n    return fract(sin(dot(p, vec2(t * 12.9898, t * 78.233))) * 43758.5453);\n}\n\nfloat noise(vec2 uv, float blockiness)\n{\n    vec2 lv = fract(uv);\n    vec2 id = floor(uv);\n\n    float n1 = rand(id);\n    float n2 = rand(id+vec2(1,0));\n    float n3 = rand(id+vec2(0,1));\n    float n4 = rand(id+vec2(1,1));\n\n    vec2 u = smoothstep(0.0, 1.0 + blockiness, lv);\n\n    return mix(mix(n1, n2, u.x), mix(n3, n4, u.x), u.y);\n}\n\nfloat fbm(vec2 uv, int count, float blockiness, float complexity)\n{\n    float val = 0.0;\n    float amp = 0.5;\n\n    while(count != 0)\n    {\n    \tval += amp * noise(uv, blockiness);\n        amp *= 0.5;\n        uv *= complexity;\n        count--;\n    }\n\n    return val;\n}\n\nconst float glitchAmplitude = 0.08; // increase this\nconst float glitchNarrowness = 4.0;\nconst float glitchBlockiness = 2.0;\nconst float glitchMinimizer = 10.0; // decrease this\n\nvoid main()\n{\n\n\n    vec2 uv = gl_TexCoord[0].xy;\n\n    float fix = 1.;\n\n    if(texture2D(iChannel0, uv).a != 0){\n        fix = texture2D(iChannel0, uv).a;\n    }\n\n    float aspect = iResolution.x / iResolution.y;\n    vec2 a = vec2(uv.x * aspect , uv.y);\n    vec2 uv2 = vec2(a.x / iResolution.x, exp(a.y));\n\n    float shift = glitchAmplitude * pow(fbm(uv2, 4, glitchBlockiness, glitchNarrowness), glitchMinimizer);\n\n    float colR = texture2D(iChannel0, vec2(uv.x + shift, uv.y)).r * (1. - shift);\n    if(texture2D(iChannel0, vec2(uv.x + shift, uv.y)).a == 0) colR = 0 * (1. - shift);\n    float colG = texture2D(iChannel0, vec2(uv.x - shift, uv.y)).g * (1. - shift);\n    if(texture2D(iChannel0, vec2(uv.x - shift, uv.y)).a == 0) colG = 0 * (1. - shift);\n    float colB = texture2D(iChannel0, vec2(uv.x - shift, uv.y)).b * (1. - shift);\n    if(texture2D(iChannel0, vec2(uv.x - shift, uv.y)).a == 0) colB = 0 * (1. - shift);\n\n    vec3 f = vec3(colR, colG, colB);\n    float alph = 1.;\n\n    if(colR == 0 && colG == 0 && colB == 0) alph = 0;\n\n    if(alph == 1) alph*=fix;\n\n    gl_FragColor = vec4(f, alph);\n}\n"
         )
         .withUniforms(this.shaderUniform3, this.shaderUniform2, this.shaderUniform)
         .link();
   }

   public void setRunnable(Runnable runnable) {
      if (this.doubleValue2 != this.minecraft.displayWidth
         || this.doubleValue != this.minecraft.displayHeight
         || this.intValue != this.minecraft.gameSettings.guiScale) {
         this.run();
      }

      this.framebuffer.framebufferClear();
      this.framebuffer.bindFramebuffer(false);
      runnable.run();
      this.framebuffer.unbindFramebuffer();
      GL13.glActiveTexture(34004);
      GL11.glBindTexture(3553, this.framebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      float f = (float)(System.currentTimeMillis() - this.longValue) / 1000.0F;
      this.shaderProgram.use();
      this.shaderUniform2.set1i(20);
      this.shaderUniform.set1f(f);
      this.shaderUniform3.set2f(this.minecraft.displayWidth * 2, this.minecraft.displayHeight * 2);
      this.framebuffer.bindFramebuffer(false);
      this.shaderProgram.drawFramebufferScaled(this.framebuffer);
      this.shaderProgram.stopUsing();
      this.minecraft.getFramebuffer().bindFramebuffer(false);
      this.shaderProgram.drawFramebufferScaled(this.framebuffer);
      this.doubleValue2 = this.minecraft.displayWidth;
      this.doubleValue = this.minecraft.displayHeight;
      this.intValue = this.minecraft.gameSettings.guiScale;
   }

   public GlitchShader() {
      this.shaderUniform = new ShaderUniform("iTime");
      this.shaderProgram = ShaderProgram.create()
         .withVertexSource("void main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}")
         .withFragmentSource(
            "#version 120\n\nuniform vec2 iResolution;\nuniform float iTime;\nuniform sampler2D iChannel0;\n\n\nfloat rand(vec2 p)\n{\n    float t = floor(iTime * 20.) / 10.;\n    return fract(sin(dot(p, vec2(t * 12.9898, t * 78.233))) * 43758.5453);\n}\n\nfloat noise(vec2 uv, float blockiness)\n{\n    vec2 lv = fract(uv);\n    vec2 id = floor(uv);\n\n    float n1 = rand(id);\n    float n2 = rand(id+vec2(1,0));\n    float n3 = rand(id+vec2(0,1));\n    float n4 = rand(id+vec2(1,1));\n\n    vec2 u = smoothstep(0.0, 1.0 + blockiness, lv);\n\n    return mix(mix(n1, n2, u.x), mix(n3, n4, u.x), u.y);\n}\n\nfloat fbm(vec2 uv, int count, float blockiness, float complexity)\n{\n    float val = 0.0;\n    float amp = 0.5;\n\n    while(count != 0)\n    {\n    \tval += amp * noise(uv, blockiness);\n        amp *= 0.5;\n        uv *= complexity;\n        count--;\n    }\n\n    return val;\n}\n\nconst float glitchAmplitude = 0.2; // increase this\nconst float glitchNarrowness = 4.0;\nconst float glitchBlockiness = 2.0;\nconst float glitchMinimizer = 8.0; // decrease this\n\nvoid main()\n{\n\n    vec2 uv = gl_TexCoord[0].xy;\n    float alpha = texture2D(iChannel0, uv).a;\n\n    if(alpha == 0) return;\n    float aspect = iResolution.x / iResolution.y;\n    vec2 a = vec2(uv.x * aspect , uv.y);\n    vec2 uv2 = vec2(a.x / iResolution.x, exp(a.y));\n\n\n    float shift = glitchAmplitude * pow(fbm(uv2, 4, glitchBlockiness, glitchNarrowness), glitchMinimizer);\n\n    float colR = texture2D(iChannel0, vec2(uv.x + shift, uv.y)).r * (1. - shift);\n    float colG = texture2D(iChannel0, vec2(uv.x - shift, uv.y)).g * (1. - shift);\n    float colB = texture2D(iChannel0, vec2(uv.x - shift, uv.y)).b * (1. - shift);\n\n    vec3 f = vec3(colR, colG, colB);\n\n    gl_FragColor = vec4(f, 1.);\n}"
         )
         .withUniforms(this.shaderUniform3, this.shaderUniform2, this.shaderUniform)
         .link();
      this.longValue = System.currentTimeMillis();
      this.minecraft = Minecraft.getMinecraft();
      this.framebuffer = new Framebuffer(this.minecraft.displayWidth, this.minecraft.displayHeight, false);
      this.run();
   }
}
