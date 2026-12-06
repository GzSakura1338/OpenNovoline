package wtf.novoline.font;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.HUD;

public final class TrueTypeFontRenderer implements CustomFontRenderer {
   private static final int[] COLOR_CODES = createColorCodes();
   private final Glyph[] italicGlyphs;
   private final Glyph[] boldItalicGlyphs;
   private DynamicTexture italicTexture;
   private int maxGlyphHeight;
   private DynamicTexture plainTexture;
   private static final float CONSTANT_0_0 = 0.0F;
   private static final char CONSTANT_167 = '§';
   private final boolean fractionalMetrics;
   private static final float CONSTANT_512_0 = 512.0F;
   private final Glyph[] plainGlyphs = new Glyph[256];
   private DynamicTexture boldItalicTexture;
   private DynamicTexture boldTexture;
   private static final short CONSTANT_256 = 256;
   private final Glyph[] boldGlyphs = new Glyph[256];
   private final Font font;
   private final boolean antiAliased;

   private static void drawChar(Glyph[] glyphArray, char c, float f, float f2) {
      drawTexturedQuad(
         f,
         f2,
         Glyph.widthOf(glyphArray[c]),
         Glyph.heightOf(glyphArray[c]),
         Glyph.xOf(glyphArray[c]),
         Glyph.yOf(glyphArray[c]),
         Glyph.widthOf(glyphArray[c]),
         Glyph.heightOf(glyphArray[c])
      );
   }

   @Override
   public int getStringWidth(CharSequence charSequence) {
      if (charSequence == null) {
         return 0;
      } else {
         int n = 0;
         Glyph[] glyphArray = this.plainGlyphs;
         boolean flag = false;
         boolean flag2 = false;
         int n2 = 0;

         for (int i = charSequence.length(); n2 < i; n2++) {
            char c = charSequence.charAt(n2);
            if (c == 167 && n2 + 1 < i) {
               int n3 = "0123456789abcdefklmnor".indexOf(charSequence.charAt(n2 + 1));
               if (n3 < 16) {
                  flag = false;
                  flag2 = false;
               } else if (n3 == 17) {
                  flag = true;
                  if (flag2) {
                     glyphArray = this.boldItalicGlyphs;
                  } else {
                     glyphArray = this.boldGlyphs;
                  }
               } else if (n3 == 20) {
                  flag2 = true;
                  if (flag) {
                     glyphArray = this.boldItalicGlyphs;
                  } else {
                     glyphArray = this.italicGlyphs;
                  }
               } else if (n3 == 21) {
                  flag = false;
                  flag2 = false;
                  glyphArray = this.plainGlyphs;
               }

               n2++;
            } else if (c < glyphArray.length) {
               n += Glyph.widthOf(glyphArray[c]) - 8;
            }
         }

         return n / 2;
      }
   }

   @Override
   public int getHeight() {
      return (this.maxGlyphHeight - 8) / 2;
   }

   private static void drawTexturedQuad(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
      float f9 = f5 / 512.0F;
      float f10 = f6 / 512.0F;
      float f11 = f7 / 512.0F;
      float f12 = f8 / 512.0F;
      GL11.glTexCoord2f(f9 + f11, f10);
      GL11.glVertex2d(f + f3, f2);
      GL11.glTexCoord2f(f9, f10);
      GL11.glVertex2d(f, f2);
      GL11.glTexCoord2f(f9, f10 + f12);
      GL11.glVertex2d(f, f2 + f4);
      GL11.glTexCoord2f(f9, f10 + f12);
      GL11.glVertex2d(f, f2 + f4);
      GL11.glTexCoord2f(f9 + f11, f10 + f12);
      GL11.glVertex2d(f + f3, f2 + f4);
      GL11.glTexCoord2f(f9 + f11, f10);
      GL11.glVertex2d(f + f3, f2);
   }

   private void renderString(CharSequence charSequence, double d, double d2, int n, boolean flag, boolean flag2, float f, boolean flag3) {
      if (charSequence != null) {
         d--;
         if (n == 553648127) {
            n = 16777215;
         }

         if ((n & -67108864) == 0) {
            n |= -16777216;
         }

         Glyph[] glyphArray = this.plainGlyphs;
         float f2 = (n >> 24 & 0xFF) / 255.0F;
         d *= 2.0;
         d2 = (d2 - 3.0) * 2.0;
         GL11.glPushMatrix();
         GL11.glScaled(0.5, 0.5, 0.5);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GL11.glColor4f((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, f2);
         GlStateManager.color((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, f2);
         GlStateManager.enableTexture2D();
         GlStateManager.bindTexture(this.plainTexture.getGlTextureId());
         GL11.glBindTexture(3553, this.plainTexture.getGlTextureId());
         if (flag3) {
            GL11.glTexParameterf(3553, 10240, 9729.0F);
         }

         boolean flag4 = false;
         boolean flag5 = false;
         boolean flag6 = false;
         boolean flag7 = false;
         int n2 = n;
         int n3 = 0;

         for (int i = charSequence.length(); n3 < i; n3++) {
            char c = charSequence.charAt(n3);
            if (c == 167 && n3 + 1 < i) {
               int n4 = "0123456789abcdefklmnor".indexOf(charSequence.charAt(n3 + 1));
               if (n4 < 16) {
                  flag7 = false;
                  flag6 = false;
                  flag4 = false;
                  flag5 = false;
                  GlStateManager.bindTexture(this.plainTexture.getGlTextureId());
                  glyphArray = this.plainGlyphs;
                  if (n4 < 0) {
                     n4 = 15;
                  }

                  int n5 = COLOR_CODES[n4];
                  GlStateManager.color((n5 >> 16 & 0xFF) / 255.0F, (n5 >> 8 & 0xFF) / 255.0F, (n5 & 0xFF) / 255.0F, 255.0F);
                  n2 = n5;
               } else if (n4 == 17) {
                  flag7 = true;
                  if (flag6) {
                     GlStateManager.bindTexture(this.boldItalicTexture.getGlTextureId());
                     glyphArray = this.boldItalicGlyphs;
                  } else {
                     GlStateManager.bindTexture(this.boldTexture.getGlTextureId());
                     glyphArray = this.boldGlyphs;
                  }
               } else if (n4 == 18) {
                  flag5 = true;
               } else if (n4 == 19) {
                  flag4 = true;
               } else if (n4 == 20) {
                  flag6 = true;
                  if (flag7) {
                     GlStateManager.bindTexture(this.boldItalicTexture.getGlTextureId());
                     glyphArray = this.boldItalicGlyphs;
                  } else {
                     GlStateManager.bindTexture(this.italicTexture.getGlTextureId());
                     glyphArray = this.italicGlyphs;
                  }
               } else if (n4 == 21) {
                  flag7 = false;
                  flag6 = false;
                  flag4 = false;
                  flag5 = false;
                  GlStateManager.color((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, 255.0F);
                  n2 = n;
                  GlStateManager.bindTexture(this.plainTexture.getGlTextureId());
                  glyphArray = this.plainGlyphs;
               }

               n3++;
            } else if (c < glyphArray.length) {
               GL11.glBegin(4);
               if (!flag2 && flag) {
                  int n6 = (n2 & 16579836) >> 2 | n2 & 0xFF000000;
                  GL11.glColor4f((n6 >> 16 & 0xFF) / 255.0F, (n6 >> 8 & 0xFF) / 255.0F, (n6 & 0xFF) / 255.0F, f2);
                  drawChar(glyphArray, c, (float)d + HUD.getShadowOffset().getValue(), (float)d2 + HUD.getShadowOffset().getValue());
               } else if (flag2) {
                  int n7 = (n2 & 16579836) >> 2 | n2 & 0xFF000000;
                  GL11.glColor4f((n7 >> 16 & 0xFF) / 255.0F, (n7 >> 8 & 0xFF) / 255.0F, (n7 & 0xFF) / 255.0F, f2);
                  drawChar(glyphArray, c, (float)d - f, (float)d2 - f);
                  drawChar(glyphArray, c, (float)d, (float)d2 - f);
                  drawChar(glyphArray, c, (float)d + f, (float)d2 - f);
                  drawChar(glyphArray, c, (float)d + f, (float)d2);
                  drawChar(glyphArray, c, (float)d + f, (float)d2 + f);
                  drawChar(glyphArray, c, (float)d, (float)d2 + f);
                  drawChar(glyphArray, c, (float)d - f, (float)d2 + f);
                  drawChar(glyphArray, c, (float)d - f, (float)d2);
                  drawChar(glyphArray, c, (float)d, (float)d2 + f);
               }

               GL11.glColor4f((n2 >> 16 & 0xFF) / 255.0F, (n2 >> 8 & 0xFF) / 255.0F, (n2 & 0xFF) / 255.0F, f2);
               drawChar(glyphArray, c, (float)d, (float)d2);
               GL11.glEnd();
               if (flag5) {
                  drawLine(
                     d,
                     d2 + Glyph.heightOf(glyphArray[c]) / 2.0F,
                     d + Glyph.widthOf(glyphArray[c]) - 8.0,
                     d2 + Glyph.heightOf(glyphArray[c]) / 2.0F,
                     1.0F
                  );
               }

               if (flag4) {
                  drawLine(
                     d,
                     d2 + Glyph.heightOf(glyphArray[c]) - 2.0,
                     d + Glyph.widthOf(glyphArray[c]) - 8.0,
                     d2 + Glyph.heightOf(glyphArray[c]) - 2.0,
                     1.0F
                  );
               }

               d += Glyph.widthOf(glyphArray[c]) - 8;
            }
         }

         if (flag3) {
            GL11.glTexParameterf(3553, 10240, 9728.0F);
         }

         GL11.glHint(3155, 4352);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void drawString(CharSequence charSequence, double d, double d2, int n, boolean flag, boolean flag2) {
      this.renderString(charSequence, d, d2, n, flag, false, 0.0F, flag2);
   }

   public static CustomFontRenderer create(Font font, boolean flag, boolean flag2) {
      return new TrueTypeFontRenderer(font, flag, flag2);
   }

   private static void drawLine(double d, double d2, double d3, double d4, float f) {
      GL11.glDisable(3553);
      GL11.glLineWidth(f);
      GL11.glBegin(1);
      GL11.glVertex2d(d, d2);
      GL11.glVertex2d(d3, d4);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   @Override
   public void drawOutlinedString(CharSequence charSequence, double d, double d2, int n, float f, boolean flag) {
      this.renderString(charSequence, d, d2, n, false, true, f, flag);
   }

   private TrueTypeFontRenderer(Font font, boolean antiAliased, boolean fractionalMetrics) {
      this.italicGlyphs = new Glyph[256];
      this.boldItalicGlyphs = new Glyph[256];
      this.maxGlyphHeight = -1;
      this.font = font;
      this.antiAliased = antiAliased;
      this.fractionalMetrics = fractionalMetrics;
      this.createTextures();
   }

   private BufferedImage renderGlyphSheet(Font font, Glyph[] glyphArray) {
      BufferedImage bufferedImage = new BufferedImage(512, 512, 2);
      Graphics2D graphics2D = (Graphics2D)bufferedImage.getGraphics();
      graphics2D.setFont(font);
      graphics2D.setColor(new Color(255, 255, 255, 0));
      graphics2D.fillRect(0, 0, 512, 512);
      graphics2D.setColor(Color.WHITE);
      graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      if (this.fractionalMetrics) {
         graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      } else {
         graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
      }

      FontMetrics fontMetrics = graphics2D.getFontMetrics();
      int n = 0;
      int n2 = 0;
      int n3 = 1;

      for (int i = 0; i < glyphArray.length; i++) {
         char c = (char)i;
         Glyph glyph = new Glyph(null);
         Rectangle2D rectangle2D = fontMetrics.getStringBounds(String.valueOf(c), graphics2D);
         Glyph.setWidth(glyph, rectangle2D.getBounds().width + 8);
         Glyph.setHeight(glyph, rectangle2D.getBounds().height);
         if (n2 + Glyph.widthOf(glyph) >= 512) {
            n2 = 0;
            n3 += n;
            n = 0;
         }

         if (Glyph.heightOf(glyph) > n) {
            n = Glyph.heightOf(glyph);
         }

         Glyph.setX(glyph, n2);
         Glyph.setY(glyph, n3);
         if (Glyph.heightOf(glyph) > this.maxGlyphHeight) {
            this.maxGlyphHeight = Glyph.heightOf(glyph);
         }

         glyphArray[i] = glyph;
         graphics2D.drawString(String.valueOf(c), n2 + 2, n3 + fontMetrics.getAscent());
         n2 += Glyph.widthOf(glyph);
      }

      return bufferedImage;
   }

   @Override
   public void drawOutlinedString(CharSequence charSequence, double d, double d2, int n, float f) {
      this.renderString(charSequence, d, d2, n, false, true, f, false);
   }

   private DynamicTexture createTexture(Font font, boolean flag, boolean flag2, Glyph[] glyphArray) {
      return new DynamicTexture(this.renderGlyphSheet(font, glyphArray));
   }

   @Override
   public boolean isAntiAliased() {
      return this.antiAliased;
   }

   @Override
   public boolean hasFractionalMetrics() {
      return this.fractionalMetrics;
   }

   @Override
   public double getCharWidth(char c) {
      return (Glyph.widthOf(this.plainGlyphs[c]) - 8) * 0.5;
   }

   @Override
   public String trimToWidth(CharSequence charSequence, int n, boolean flag) {
      StringBuilder stringBuilder = new StringBuilder();
      float f = 0.0F;
      int n2 = flag ? charSequence.length() - 1 : 0;
      int n3 = flag ? -1 : 1;
      boolean flag2 = false;
      boolean flag3 = false;

      for (int i = n2; i >= 0 && i < charSequence.length() && f < n; i += n3) {
         char c = charSequence.charAt(i);
         float f2 = this.getStringWidth(String.valueOf(c));
         if (flag2) {
            flag2 = false;
            if (c == 'l' || c == 'L') {
               flag3 = true;
            } else if (c == 'r' || c == 'R') {
               flag3 = false;
            }
         } else if (f2 < 0.0F) {
            flag2 = true;
         } else {
            f += f2;
            if (flag3) {
               f++;
            }
         }

         if (f > n) {
            break;
         }

         if (flag) {
            stringBuilder.insert(0, c);
         } else {
            stringBuilder.append(c);
         }
      }

      return stringBuilder.toString();
   }

   @Override
   public String getFontFamily() {
      return this.font.getFamily();
   }

   private static int[] createColorCodes() {
      int[] nArray = new int[32];

      for (int i = 0; i < 32; i++) {
         int n = (i >> 3 & 1) * 85;
         int n2 = (i >> 2 & 1) * 170 + n;
         int n3 = (i >> 1 & 1) * 170 + n;
         int n4 = (i & 1) * 170 + n;
         if (i == 6) {
            n2 += 85;
         }

         if (i >= 16) {
            n2 >>= 2;
            n3 >>= 2;
            n4 >>= 2;
         }

         nArray[i] = (n2 & 0xFF) << 16 | (n3 & 0xFF) << 8 | n4 & 0xFF;
      }

      return nArray;
   }

   @Override
   public void drawString(CharSequence charSequence, double d, double d2, int n, boolean flag) {
      this.renderString(charSequence, d, d2, n, flag, false, 0.0F, false);
   }

   private void createTextures() {
      this.plainTexture = this.createTexture(this.font, this.antiAliased, this.fractionalMetrics, this.plainGlyphs);
      this.boldTexture = this.createTexture(this.font.deriveFont(1), this.antiAliased, this.fractionalMetrics, this.boldGlyphs);
      this.italicTexture = this.createTexture(this.font.deriveFont(2), this.antiAliased, this.fractionalMetrics, this.italicGlyphs);
      this.boldItalicTexture = this.createTexture(this.font.deriveFont(3), this.antiAliased, this.fractionalMetrics, this.boldItalicGlyphs);
   }

   @Override
   public double getExactHeight() {
      return (this.maxGlyphHeight - 8) * 0.5;
   }
}
