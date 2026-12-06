package net.minecraft.client.renderer;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public class GlStateManager {
   private static GlStateManager.AlphaState alphaState = new GlStateManager.AlphaState();
   private static GlStateManager.BooleanState lightingState = new GlStateManager.BooleanState(2896);
   private static GlStateManager.BooleanState[] lightState = new GlStateManager.BooleanState[8];
   private static GlStateManager.ColorMaterialState colorMaterialState = new GlStateManager.ColorMaterialState();
   private static GlStateManager.BlendState blendState = new GlStateManager.BlendState();
   private static GlStateManager.DepthState depthState = new GlStateManager.DepthState();
   private static GlStateManager.FogState fogState = new GlStateManager.FogState();
   private static GlStateManager.CullState cullState = new GlStateManager.CullState();
   private static GlStateManager.PolygonOffsetState polygonOffsetState = new GlStateManager.PolygonOffsetState();
   private static GlStateManager.ColorLogicState colorLogicState = new GlStateManager.ColorLogicState();
   private static GlStateManager.TexGenState texGenState = new GlStateManager.TexGenState();
   private static GlStateManager.ClearState clearState = new GlStateManager.ClearState();
   private static GlStencilState stencilState = new GlStencilState();
   private static GlStateManager.BooleanState normalizeState = new GlStateManager.BooleanState(2977);
   private static int activeTextureUnit = 0;
   private static GlStateManager.TextureState[] textureState = new GlStateManager.TextureState[32];
   private static int activeShadeModel = 7425;
   private static GlStateManager.BooleanState rescaleNormalState = new GlStateManager.BooleanState(32826);
   private static GlStateManager.ColorMask colorMaskState = new GlStateManager.ColorMask();
   private static GlStateManager.Color colorState = new GlStateManager.Color();
   public static boolean clearEnabled = true;

   public static void depthMask(boolean flag) {
      if (flag != depthState.maskEnabled) {
         depthState.maskEnabled = flag;
         GL11.glDepthMask(flag);
      }
   }

   public static void enableTexGenCoord(GlStateManager.TexGen texGen) {
      texGenCoord(texGen).textureGen.setEnabled();
   }

   public static void handleState2(boolean flag) {
      if (flag) {
         lightingState.setDisabled();
      }
   }

   public static void enableAlpha() {
      alphaState.alphaTest.setEnabled();
   }

   public static void colorMask(boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      if (flag != colorMaskState.red || flag2 != colorMaskState.green || flag3 != colorMaskState.blue || flag4 != colorMaskState.alpha) {
         colorMaskState.red = flag;
         colorMaskState.green = flag2;
         colorMaskState.blue = flag3;
         colorMaskState.alpha = flag4;
         GL11.glColorMask(flag, flag2, flag3, flag4);
      }
   }

   public static void disableBlend() {
      blendState.blend.setDisabled();
   }

   public static void disableDepth() {
      depthState.depthTest.setDisabled();
   }

   public static void disableNormalize() {
      normalizeState.setDisabled();
   }

   public static void setFogDensity(float f) {
      if (f != fogState.density) {
         fogState.density = f;
         GL11.glFogf(2914, f);
      }
   }

   public static void disableTexGenCoord(GlStateManager.TexGen texGen) {
      texGenCoord(texGen).textureGen.setDisabled();
   }

   public static void blendFunc(int n, int n2) {
      if (n != blendState.srcFactor || n2 != blendState.dstFactor) {
         blendState.srcFactor = n;
         blendState.dstFactor = n2;
         GL11.glBlendFunc(n, n2);
      }
   }

   public static void deleteTextures(IntBuffer intBuffer) {
      intBuffer.rewind();

      while (intBuffer.position() < intBuffer.limit()) {
         int n = intBuffer.get();
         deleteTexture(n);
      }

      intBuffer.rewind();
   }

   public static void colorMaterial(int n, int n2) {
      if (n != colorMaterialState.face || n2 != colorMaterialState.mode) {
         colorMaterialState.face = n;
         colorMaterialState.mode = n2;
         GL11.glColorMaterial(n, n2);
      }
   }

   public static void enableTexture2D() {
      textureState[activeTextureUnit].texture2DState.setEnabled();
   }

   public static void cullFace(int n) {
      if (n != cullState.mode) {
         cullState.mode = n;
         GL11.glCullFace(n);
      }
   }

   public static void disableCull() {
      cullState.cullFace.setDisabled();
   }

   public static int getActiveTextureUnit() {
      return OpenGlHelper.defaultTexUnit + activeTextureUnit;
   }

   public static void disableLighting() {
      lightingState.setDisabled();
   }

   public static void enableLighting() {
      lightingState.setEnabled();
   }

   public static void bindCurrentTexture() {
      GL11.glBindTexture(3553, textureState[activeTextureUnit].textureName);
   }

   public static void enableBlend() {
      blendState.blend.setEnabled();
   }

   public static void depthFunc(int n) {
      if (n != depthState.depthFunc) {
         depthState.depthFunc = n;
         GL11.glDepthFunc(n);
      }
   }

   public static void clear(int n) {
      if (clearEnabled) {
         GL11.glClear(n);
      }
   }

   public static void matrixMode(int n) {
      lightState[n].setDisabled();
   }

   public static void disableColorMaterial() {
      colorMaterialState.colorMaterial.setDisabled();
   }

   public static void handleNumber2(int n) {
      lightState[n].setEnabled();
   }

   public static void doPolygonOffset(float f, float f2) {
      if (f != polygonOffsetState.factor || f2 != polygonOffsetState.units) {
         polygonOffsetState.factor = f;
         polygonOffsetState.units = f2;
         GL11.glPolygonOffset(f, f2);
      }
   }

   public static void enableColorLogic() {
      colorLogicState.colorLogicOp.setEnabled();
   }

   public static void setActiveTexture(int n) {
      if (activeTextureUnit != n - OpenGlHelper.defaultTexUnit) {
         activeTextureUnit = n - OpenGlHelper.defaultTexUnit;
         OpenGlHelper.setActiveTexture(n);
      }
   }

   public static void disableAlpha() {
      alphaState.alphaTest.setDisabled();
   }

   public static void enableColorMaterial() {
      colorMaterialState.colorMaterial.setEnabled();
   }

   public static void enableRescaleNormal() {
      rescaleNormalState.setEnabled();
   }

   public static void texGen(GlStateManager.TexGen texGen, int n, FloatBuffer floatBuffer) {
      GL11.glTexGen(texGenCoord(texGen).coord, n, floatBuffer);
   }

   public static void alphaFunc(int n, float f) {
      if (n != alphaState.func || f != alphaState.ref) {
         alphaState.func = n;
         alphaState.ref = f;
         GL11.glAlphaFunc(n, f);
      }
   }

   public static void setFogEnd(float f) {
      if (f != fogState.end) {
         fogState.end = f;
         GL11.glFogf(2916, f);
      }
   }

   public static void disableRescaleNormal() {
      rescaleNormalState.setDisabled();
   }

   public static void setFogStart(float f) {
      if (f != fogState.start) {
         fogState.start = f;
         GL11.glFogf(2915, f);
      }
   }

   public static void enableNormalize() {
      normalizeState.setEnabled();
   }

   public static void texGen(GlStateManager.TexGen texGen, int n) {
      GlStateManager.TexGenCoord texGenCoord2 = texGenCoord(texGen);
      if (n != texGenCoord2.param) {
         texGenCoord2.param = n;
         GL11.glTexGeni(texGenCoord2.coord, 9472, n);
      }
   }

   public static void disableColorLogic() {
      colorLogicState.colorLogicOp.setDisabled();
   }

   public static int getBoundTexture() {
      return textureState[activeTextureUnit].textureName;
   }

   public static void tryBlendFuncSeparate(int n, int n2, int n3, int n4) {
      if (n != blendState.srcFactor || n2 != blendState.dstFactor || n3 != blendState.srcFactorAlpha || n4 != blendState.dstFactorAlpha) {
         blendState.srcFactor = n;
         blendState.dstFactor = n2;
         blendState.srcFactorAlpha = n3;
         blendState.dstFactorAlpha = n4;
         OpenGlHelper.glBlendFunc(n, n2, n3, n4);
      }
   }

   public static void disableLight(int n) {
      lightState[n].setDisabled();
   }

   public static void resetColor() {
      colorState.red = colorState.green = colorState.blue = colorState.alpha = -1.0F;
   }

   public static void disableTexture2D() {
      textureState[activeTextureUnit].texture2DState.setDisabled();
   }

   public static void enableCull() {
      cullState.cullFace.setEnabled();
   }

   public static void deleteTexture(int n) {
      if (n != 0) {
         GL11.glDeleteTextures(n);

         for (GlStateManager.TextureState textureState2 : textureState) {
            if (textureState2.textureName == n) {
               textureState2.textureName = 0;
            }
         }
      }
   }

   static {
      for (int i = 0; i < 8; i++) {
         lightState[i] = new GlStateManager.BooleanState(16384 + i);
      }

      for (int j = 0; j < textureState.length; j++) {
         textureState[j] = new GlStateManager.TextureState();
      }
   }

   public static void bindTexture(int n) {
      if (n != textureState[activeTextureUnit].textureName) {
         textureState[activeTextureUnit].textureName = n;
         GL11.glBindTexture(3553, n);
      }
   }

   public static void enableFog() {
      fogState.fog.setEnabled();
   }

   public static void colorLogicOp(int n) {
      if (n != colorLogicState.opcode) {
         colorLogicState.opcode = n;
         GL11.glLogicOp(n);
      }
   }

   public static void clearDepth(double d) {
      if (d != clearState.depth) {
         if (Minecraft.getMinecraft().getCurrentServerData() == null && d != clearState.intValue && Minecraft.getMinecraft().thePlayer != null
            || d == clearState.intValue) {
            return;
         }

         clearState.depth = d;
         GL11.glClearDepth(d);
      }
   }

   public static void color(float f, float f2, float f3, float f4) {
      if (f != colorState.red || f2 != colorState.green || f3 != colorState.blue || f4 != colorState.alpha) {
         colorState.red = f;
         colorState.green = f2;
         colorState.blue = f3;
         colorState.alpha = f4;
         GL11.glColor4f(f, f2, f3, f4);
      }
   }

   public static void checkBoundTexture() {
      if (Config.isMinecraftThread()) {
         int n = GL11.glGetInteger(34016);
         int n2 = GL11.glGetInteger(32873);
         int activeTextureUnit = getActiveTextureUnit();
         int boundTexture = getBoundTexture();
         if (boundTexture > 0 && (n != activeTextureUnit || n2 != boundTexture)) {
            Config.handleText("checkTexture: act: " + activeTextureUnit + ", glAct: " + n + ", tex: " + boundTexture + ", glTex: " + n2);
         }
      }
   }

   public static void enableDepth() {
      depthState.depthTest.setEnabled();
   }

   public static void enableLight(int n) {
      lightState[n].setEnabled();
   }

   public static void disableFog() {
      fogState.fog.setDisabled();
   }

   public static void disablePolygonOffset() {
      polygonOffsetState.polygonOffsetFill.setDisabled();
   }

   public static void shadeModel(int n) {
      if (n != activeShadeModel) {
         activeShadeModel = n;
         GL11.glShadeModel(n);
      }
   }

   public static void handleState(boolean flag) {
      if (flag) {
         lightingState.setEnabled();
      }
   }

   public static void enablePolygonOffset() {
      polygonOffsetState.polygonOffsetFill.setEnabled();
   }

   public static void clearColor(float f, float f2, float f3, float f4) {
      if (f != clearState.color.red || f2 != clearState.color.green || f3 != clearState.color.blue || f4 != clearState.color.alpha) {
         clearState.color.red = f;
         clearState.color.green = f2;
         clearState.color.blue = f3;
         clearState.color.alpha = f4;
         GL11.glClearColor(f, f2, f3, f4);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static GlStateManager.TexGenCoord texGenCoord(GlStateManager.TexGen texGen) {
      switch (texGen) {
         case S:
            return texGenState.s;
         case T:
            return texGenState.t;
         case R:
            return texGenState.r;
         case Q:
            return texGenState.q;
         default:
            return texGenState.s;
      }
   }

   public static void setFog(int n) {
      if (n != fogState.mode) {
         fogState.mode = n;
         GL11.glFogi(2917, n);
      }
   }

   public static class AlphaState {
      public GlStateManager.BooleanState alphaTest = new GlStateManager.BooleanState(3008);
      public float ref;
      public int func = 519;

      public AlphaState() {
         this.ref = -1.0F;
      }
   }

   public static class BlendState {
      public int dstFactor;
      public int srcFactorAlpha;
      public int dstFactorAlpha;
      public int srcFactor;
      public GlStateManager.BooleanState blend = new GlStateManager.BooleanState(3042);

      public BlendState() {
         this.srcFactor = 1;
         this.dstFactor = 0;
         this.srcFactorAlpha = 1;
         this.dstFactorAlpha = 0;
      }
   }

   public static class BooleanState {
      private boolean currentState = false;
      private final int capability;

      public void setState(boolean flag) {
         if (flag != this.currentState) {
            this.currentState = flag;
            if (flag) {
               GL11.glEnable(this.capability);
            } else {
               GL11.glDisable(this.capability);
            }
         }
      }

      public void setEnabled() {
         this.setState(true);
      }

      public void setDisabled() {
         this.setState(false);
      }

      public BooleanState(int capability) {
         this.capability = capability;
      }
   }

   public static class ClearState {
      public double depth = 1.0;
      public GlStateManager.Color color = new GlStateManager.Color(0.0F, 0.0F, 0.0F, 0.0F);
      public int stencil = 0;
      public int intValue = 114881;

      public ClearState() {
      }
   }

   public static class Color {
      public float alpha;
      public float blue;
      public float green;
      public float red = 1.0F;

      public Color(float red, float green, float blue, float alpha) {
         this.green = 1.0F;
         this.blue = 1.0F;
         this.alpha = 1.0F;
         this.red = red;
         this.green = green;
         this.blue = blue;
         this.alpha = alpha;
      }

      public Color() {
         this.green = 1.0F;
         this.blue = 1.0F;
         this.alpha = 1.0F;
      }
   }

   public static class ColorLogicState {
      public GlStateManager.BooleanState colorLogicOp = new GlStateManager.BooleanState(3058);
      public int opcode = 5379;

      public ColorLogicState() {
      }
   }

   public static class ColorMask {
      public boolean green;
      public boolean alpha;
      public boolean blue;
      public boolean red = true;

      public ColorMask() {
         this.green = true;
         this.blue = true;
         this.alpha = true;
      }
   }

   public static class ColorMaterialState {
      public GlStateManager.BooleanState colorMaterial = new GlStateManager.BooleanState(2903);
      public int mode;
      public int face = 1032;

      public ColorMaterialState() {
         this.mode = 5634;
      }
   }

   public static class CullState {
      public GlStateManager.BooleanState cullFace = new GlStateManager.BooleanState(2884);
      public int mode = 1029;

      public CullState() {
      }
   }

   public static class DepthState {
      public GlStateManager.BooleanState depthTest = new GlStateManager.BooleanState(2929);
      public int depthFunc;
      public boolean maskEnabled = true;

      public DepthState() {
         this.depthFunc = 513;
      }
   }

   public static class FogState {
      public float density;
      public float start;
      public GlStateManager.BooleanState fog = new GlStateManager.BooleanState(2912);
      public float end;
      public int mode = 2048;

      public FogState() {
         this.density = 1.0F;
         this.start = 0.0F;
         this.end = 1.0F;
      }
   }

   public static class PolygonOffsetState {
      public GlStateManager.BooleanState polygonOffsetFill = new GlStateManager.BooleanState(32823);
      public float factor;
      public GlStateManager.BooleanState polygonOffsetLine = new GlStateManager.BooleanState(10754);
      public float units;

      public PolygonOffsetState() {
         this.factor = 0.0F;
         this.units = 0.0F;
      }
   }

   public static enum TexGen {
      S("S"),
      T("T"),
      R("R"),
      Q("Q");

      private static final GlStateManager.TexGen[] $VALUES2 = new GlStateManager.TexGen[]{S, T, R, Q};

      private TexGen(String string) {
      }
   }

   public static class TexGenCoord {
      public GlStateManager.BooleanState textureGen;
      public int param = -1;
      public int coord;

      public TexGenCoord(int coord, int n) {
         this.coord = coord;
         this.textureGen = new GlStateManager.BooleanState(n);
      }
   }

   public static class TexGenState {
      public GlStateManager.TexGenCoord s = new GlStateManager.TexGenCoord(8192, 3168);
      public GlStateManager.TexGenCoord t = new GlStateManager.TexGenCoord(8193, 3169);
      public GlStateManager.TexGenCoord q;
      public GlStateManager.TexGenCoord r = new GlStateManager.TexGenCoord(8194, 3170);

      public TexGenState() {
         this.q = new GlStateManager.TexGenCoord(8195, 3171);
      }
   }

   public static class TextureState {
      public GlStateManager.BooleanState texture2DState = new GlStateManager.BooleanState(3553);
      public int textureName = 0;

      public TextureState() {
      }
   }
}
