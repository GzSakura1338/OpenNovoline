package net.minecraft.client.gui;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomColors;
import net.optifine.util.FontUtils;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer implements IResourceManagerReloadListener {
   private static final ResourceLocation[] unicodePageLocations = new ResourceLocation[256];
   private ResourceLocation locationFontTexture;
   private float floatValue;
   public int FONT_HEIGHT;
   private boolean unicodeFlag;
   private float posY;
   private byte[] glyphWidth;
   private boolean strikethroughStyle;
   private float floatValue2;
   public ResourceLocation locationFontTextureBase;
   private boolean randomStyle;
   private ResourceLocation resourceLocation;
   private boolean bidiFlag;
   private float floatValue3;
   private float[] charWidthFloat = new float[256];
   public GameSettings gameSettings;
   private final TextureManager renderEngine;
   public float offsetBold;
   private int textColor;
   private boolean boldStyle;
   private float floatValue4;
   private boolean underlineStyle;
   private boolean italicStyle;
   public boolean flag;
   private float posX;
   public Random fontRandom;
   public int[] colorCode;

   public void drawSplitString(String string, int n, int n2, int n3, int n4) {
      this.resetStyles();
      this.textColor = n4;
      string = this.trimStringNewline(string);
      this.renderSplitString(string, n, n2, n3, false);
   }

   public String trimStringToWidth(String string, int n, boolean flag2) {
      StringBuilder stringBuilder = new StringBuilder();
      float f = 0.0F;
      int n2 = flag2 ? string.length() - 1 : 0;
      int n3 = flag2 ? -1 : 1;
      boolean flag3 = false;
      boolean flag = false;

      for (int i = n2; i >= 0 && i < string.length() && f < n; i += n3) {
         char c = string.charAt(i);
         double d = this.calculateAmount(c);
         if (flag3) {
            flag3 = false;
            if (c == 'l' || c == 'L') {
               flag = true;
            } else if (c == 'r' || c == 'R') {
               flag = false;
            }
         } else if (d < 0.0) {
            flag3 = true;
         } else {
            f = (float)(f + d);
            if (flag) {
               f++;
            }
         }

         if (f > n) {
            break;
         }

         if (flag2) {
            stringBuilder.insert(0, c);
         } else {
            stringBuilder.append(c);
         }
      }

      return stringBuilder.toString();
   }

   private void renderSplitString(String string, int n, int n2, int n3, boolean flag) {
      for (Object object : this.listFormattedStringToWidth(string, n3)) {
         this.handleText((String)object, n, n2, n3, this.textColor, flag);
         n2 += this.FONT_HEIGHT;
      }
   }

   private void resetStyles() {
      this.randomStyle = false;
      this.boldStyle = false;
      this.italicStyle = false;
      this.underlineStyle = false;
      this.strikethroughStyle = false;
   }

   private int sizeStringToWidth(String string, int n) {
      int n2 = string.length();
      float f = 0.0F;
      int n3 = 0;
      int n4 = -1;

      for (boolean flag = false; n3 < n2; n3++) {
         char c = string.charAt(n3);
         switch (c) {
            case '\n':
               n3--;
               break;
            case ' ':
               n4 = n3;
            default:
               f = (float)(f + this.calculateAmount(c));
               if (flag) {
                  f++;
               }
               break;
            case '§':
               if (n3 < n2 - 1) {
                  char c2 = string.charAt(++n3);
                  if (c2 == 'l' || c2 == 'L') {
                     flag = true;
                  } else if (c2 == 'r' || c2 == 'R' || isFormatColor(c2)) {
                     flag = false;
                  }
               }
         }

         if (c == '\n') {
            n4 = ++n3;
            break;
         }

         if (f > n) {
            break;
         }
      }

      return n3 != n2 && n4 != -1 && n4 < n3 ? n4 : n3;
   }

   private float renderChar(char c, boolean flag) {
      if (c == ' ') {
         return !this.unicodeFlag ? this.charWidthFloat[c] : 4.0F;
      } else {
         int n = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(c);
         return n != -1 && !this.unicodeFlag ? this.renderDefaultChar(n, flag) : this.renderUnicodeChar(c, flag);
      }
   }

   public void enableAlpha() {
      GlStateManager.enableAlpha();
   }

   public void setBidiFlag(boolean flag) {
      this.bidiFlag = flag;
   }

   private void handleText(String string, int n, int n2, int n3, int n4, boolean flag) {
      if (this.bidiFlag) {
         int n5 = this.calculateNumber(this.bidiReorder(string));
         n = n + n3 - n5;
      }

      this.calculateNumber(string, n, n2, n4, flag, false);
   }

   public void handleAmount(float f, float f2, float f3, float f4, boolean flag) {
      if (flag) {
         GlStateManager.enableBlend();
         GlStateManager.alphaFunc(516, 0.0F);
      }

      GlStateManager.color(f, f2, f3, f4);
   }

   public int drawString(String string, float f, float f2, int n, boolean flag) {
      this.enableAlpha();
      this.resetStyles();
      int n2;
      if (flag) {
         n2 = this.calculateNumber(string, f + 1.0F, f2 + 1.0F, n, true, false);
         n2 = Math.max(n2, this.calculateNumber(string, f, f2, n, false, false));
      } else {
         n2 = this.calculateNumber(string, f, f2, n, false, false);
      }

      return n2;
   }

   private ResourceLocation getUnicodePageLocation(int n) {
      if (unicodePageLocations[n] == null) {
         unicodePageLocations[n] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", n));
         unicodePageLocations[n] = FontUtils.getHdFontLocation(unicodePageLocations[n]);
      }

      return unicodePageLocations[n];
   }

   private void handleText(String string, boolean flag2, boolean flag3) {
      for (int i = 0; i < string.length(); i++) {
         char c = string.charAt(i);
         if (c == 167 && i + 1 < string.length()) {
            int n = "0123456789abcdefklmnor".indexOf(string.toLowerCase().charAt(i + 1));
            if (n < 16) {
               this.randomStyle = false;
               this.boldStyle = false;
               this.strikethroughStyle = false;
               this.underlineStyle = false;
               this.italicStyle = false;
               if (n < 0 || n > 15) {
                  n = 15;
               }

               if (flag2) {
                  n += 16;
               }

               int n2 = this.colorCode[n];
               this.textColor = n2;
               this.handleAmount((n2 >> 16) / 255.0F, (n2 >> 8 & 0xFF) / 255.0F, (n2 & 0xFF) / 255.0F, this.floatValue, flag3);
            } else if (n == 16) {
               this.randomStyle = true;
            } else if (n == 17) {
               this.boldStyle = true;
            } else if (n == 18) {
               this.strikethroughStyle = true;
            } else if (n == 19) {
               this.underlineStyle = true;
            } else if (n == 20) {
               this.italicStyle = true;
            } else if (n == 21) {
               this.randomStyle = false;
               this.boldStyle = false;
               this.strikethroughStyle = false;
               this.underlineStyle = false;
               this.italicStyle = false;
               this.handleAmount(this.floatValue2, this.floatValue3, this.floatValue4, this.floatValue, flag3);
            }

            i++;
         } else {
            int n3 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
               .indexOf(c);
            if (this.randomStyle && n3 != -1) {
               int n4 = this.getCharWidth(c);

               char c2;
               do {
                  n3 = this.fontRandom
                     .nextInt(
                        "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                           .length()
                     );
                  c2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .charAt(n3);
               } while (n4 != this.getCharWidth(c2));

               c = c2;
            }

            float f = n3 != -1 && !this.unicodeFlag ? this.offsetBold : 0.5F;
            boolean flag = (c == 0 || n3 == -1 || this.unicodeFlag) && flag2;
            if (flag) {
               this.posX -= f;
               this.posY -= f;
            }

            float f2 = this.renderChar(c, this.italicStyle);
            if (flag) {
               this.posX += f;
               this.posY += f;
            }

            if (this.boldStyle) {
               this.posX += f;
               if (flag) {
                  this.posX -= f;
                  this.posY -= f;
               }

               this.renderChar(c, this.italicStyle);
               this.posX -= f;
               if (flag) {
                  this.posX += f;
                  this.posY += f;
               }

               f2 += f;
            }

            if (this.strikethroughStyle) {
               Tessellator tessellator = Tessellator.getInstance();
               WorldRenderer worldRenderer = tessellator.getWorldRenderer();
               GlStateManager.disableTexture2D();
               worldRenderer.begin(7, DefaultVertexFormats.POSITION);
               worldRenderer.pos(this.posX, this.posY + this.FONT_HEIGHT / 2, 0.0).endVertex();
               worldRenderer.pos(this.posX + f2, this.posY + this.FONT_HEIGHT / 2, 0.0).endVertex();
               worldRenderer.pos(this.posX + f2, this.posY + this.FONT_HEIGHT / 2 - 1.0F, 0.0).endVertex();
               worldRenderer.pos(this.posX, this.posY + this.FONT_HEIGHT / 2 - 1.0F, 0.0).endVertex();
               tessellator.draw();
               GlStateManager.enableTexture2D();
            }

            if (this.underlineStyle) {
               Tessellator tessellator2 = Tessellator.getInstance();
               WorldRenderer worldRenderer2 = tessellator2.getWorldRenderer();
               GlStateManager.disableTexture2D();
               worldRenderer2.begin(7, DefaultVertexFormats.POSITION);
               int n5 = this.underlineStyle ? -1 : 0;
               worldRenderer2.pos(this.posX + n5, this.posY + this.FONT_HEIGHT, 0.0).endVertex();
               worldRenderer2.pos(this.posX + f2, this.posY + this.FONT_HEIGHT, 0.0).endVertex();
               worldRenderer2.pos(this.posX + f2, this.posY + this.FONT_HEIGHT - 1.0F, 0.0).endVertex();
               worldRenderer2.pos(this.posX + n5, this.posY + this.FONT_HEIGHT - 1.0F, 0.0).endVertex();
               tessellator2.draw();
               GlStateManager.enableTexture2D();
            }

            this.posX += f2;
         }
      }

      this.resourceLocation = null;
   }

   private int calculateNumber(String string, float f, float f2, int n, boolean flag2, boolean flag) {
      if (string == null) {
         return 0;
      } else {
         if (this.bidiFlag) {
            string = this.bidiReorder(string);
         }

         if ((n & -67108864) == 0) {
            n |= -16777216;
         }

         if (flag2) {
            n = (n & 16579836) >> 2 | n & 0xFF000000;
         }

         this.floatValue2 = (n >> 16 & 0xFF) / 255.0F;
         this.floatValue3 = (n >> 8 & 0xFF) / 255.0F;
         this.floatValue4 = (n & 0xFF) / 255.0F;
         this.floatValue = (n >> 24 & 0xFF) / 255.0F;
         this.handleAmount(this.floatValue2, this.floatValue3, this.floatValue4, this.floatValue, flag);
         this.posX = f;
         this.posY = f2;
         this.handleText(string, flag2, flag);
         return (int)this.posX;
      }
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      this.locationFontTexture = FontUtils.getHdFontLocation(this.locationFontTextureBase);
      Arrays.fill(unicodePageLocations, null);
      this.readFontTexture();
      this.readGlyphSizes();
   }

   private String bidiReorder(String string) {
      try {
         Bidi bidi = new Bidi(new ArabicShaping(8).shape(string), 127);
         bidi.setReorderingMode(0);
         return bidi.writeReordered(2);
      } catch (ArabicShapingException arabicShapingException) {
         return string;
      }
   }

   public int drawString(String string, float f, float f2, int n) {
      return !this.flag ? 0 : this.drawString(string, f, f2, n, false);
   }

   private static boolean isFormatSpecial(char c) {
      return c >= 'k' && c <= 'o' || c >= 'K' && c <= 'O' || c == 'r' || c == 'R';
   }

   public int getHeight() {
      return this.FONT_HEIGHT;
   }

   private void readFontTexture() {
      BufferedImage bufferedImage;
      try {
         bufferedImage = TextureUtil.readBufferedImage(this.getResourceInputStream(this.locationFontTexture));
      } catch (IOException ioException) {
         throw new RuntimeException(ioException);
      }

      Properties properties = FontUtils.readFontProperties(this.locationFontTexture);
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      int n3 = width / 16;
      int n4 = height / 16;
      float f = width / 128.0F;
      float f2 = Config.limit(f, 1.0F, 2.0F);
      this.offsetBold = 1.0F / f2;
      float f3 = FontUtils.readFloat(properties, "offsetBold", -1.0F);
      if (f3 >= 0.0F) {
         this.offsetBold = f3;
      }

      int[] nArray = new int[width * height];
      bufferedImage.getRGB(0, 0, width, height, nArray, 0, width);

      for (int i = 0; i < 256; i++) {
         int n5 = i % 16;
         int n = i / 16;

         int n7;
         for (n7 = n3 - 1; n7 >= 0; n7--) {
            int n8 = n5 * n3 + n7;
            boolean flag = true;

            for (int j = 0; j < n4; j++) {
               int n9 = (n * n4 + j) * width;
               int n10 = nArray[n8 + n9];
               int n11 = n10 >> 24 & 0xFF;
               if (n11 > 16) {
                  flag = false;
                  break;
               }
            }

            if (!flag) {
               break;
            }
         }

         if (i == 32) {
            if (n3 <= 8) {
               n7 = (int)(2.0F * f);
            } else {
               n7 = (int)(1.5F * f);
            }
         }

         this.charWidthFloat[i] = (n7 + 1) / f + 1.0F;
      }

      FontUtils.readCustomCharWidths(properties, this.charWidthFloat);
   }

   public int getCharWidth(char c) {
      return (int)Math.round(this.calculateAmount(c));
   }

   public int renderString(String string, float f, float f2, int n, boolean flag) {
      this.enableAlpha();
      this.resetStyles();
      int n2;
      if (flag) {
         n2 = this.calculateNumber(string, f + 1.0F, f2 + 1.0F, n, true, true);
         n2 = Math.max(n2, this.calculateNumber(string, f, f2, n, false, true));
      } else {
         n2 = this.calculateNumber(string, f, f2, n, false, true);
      }

      return n2;
   }

   public int drawStringWithShadow(String string, float f, float f2, int n) {
      return this.drawString(string, f, f2, n, true);
   }

   public void setUnicodeFlag(boolean flag) {
      this.unicodeFlag = flag;
   }

   public boolean getBidiFlag() {
      return this.bidiFlag;
   }

   public int getColorCode(char c) {
      int n = "0123456789abcdef".indexOf(c);
      if (n >= 0 && n < this.colorCode.length) {
         int n2 = this.colorCode[n];
         if (Config.isCustomColors()) {
            n2 = CustomColors.getTextColor(n, n2);
         }

         return n2;
      } else {
         return 16777215;
      }
   }

   public String wrapFormattedStringToWidth(String string, int n) {
      int n2 = this.sizeStringToWidth(string, n);
      if (string.length() <= n2) {
         return string;
      } else {
         String string2 = string.substring(0, n2);
         char c = string.charAt(n2);
         boolean flag = c == ' ' || c == '\n';
         String string3 = getFormatFromString(string2) + string.substring(n2 + (flag ? 1 : 0));
         return string2 + "\n" + this.wrapFormattedStringToWidth(string3, n);
      }
   }

   private double calculateAmount(char c) {
      if (c == 167) {
         return -1.0;
      } else if (c == ' ') {
         return this.charWidthFloat[32];
      } else {
         int n = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(c);
         if (c > 0 && n != -1 && !this.unicodeFlag) {
            return this.charWidthFloat[n];
         } else if (this.glyphWidth[c] != 0) {
            int n2 = this.glyphWidth[c] >>> 4;
            int n3 = this.glyphWidth[c] & 15;
            n2 &= 15;
            n3++;
            return (float)((n3 - n2) * 0.5 + 1.0);
         } else {
            return 0.0;
         }
      }
   }

   public String trimStringToWidth(String string, int n) {
      return this.trimStringToWidth(string, n, false);
   }

   private void readGlyphSizes() {
      InputStream inputStream = null;

      try {
         inputStream = this.getResourceInputStream(new ResourceLocation("font/glyph_sizes.bin"));
         inputStream.read(this.glyphWidth);
      } catch (IOException ioException) {
         throw new RuntimeException(ioException);
      } finally {
         IOUtils.closeQuietly(inputStream);
      }
   }

   public void bindTexture(ResourceLocation resourceLocation) {
      this.renderEngine.bindTexture(resourceLocation);
   }

   public boolean getUnicodeFlag() {
      return this.unicodeFlag;
   }

   private String trimStringNewline(String string) {
      while (string != null && string.endsWith("\n")) {
         string = string.substring(0, string.length() - 1);
      }

      return string;
   }

   public FontRenderer(GameSettings gameSettings, ResourceLocation resourceLocation, TextureManager renderEngine, boolean unicodeFlag) {
      this.FONT_HEIGHT = 9;
      this.fontRandom = new Random();
      this.glyphWidth = new byte[65536];
      this.colorCode = new int[32];
      this.flag = true;
      this.offsetBold = 1.0F;
      this.resourceLocation = null;
      this.gameSettings = gameSettings;
      this.locationFontTextureBase = resourceLocation;
      this.locationFontTexture = resourceLocation;
      this.renderEngine = renderEngine;
      this.unicodeFlag = unicodeFlag;
      this.locationFontTexture = FontUtils.getHdFontLocation(this.locationFontTextureBase);
      this.bindTexture(this.locationFontTexture);

      for (int i = 0; i < 32; i++) {
         int n = (i >> 3 & 1) * 85;
         int n2 = (i >> 2 & 1) * 170 + n;
         int n3 = (i >> 1 & 1) * 170 + n;
         int n4 = (i & 1) * 170 + n;
         if (i == 6) {
            n2 += 85;
         }

         if (gameSettings.anaglyph) {
            int n5 = (n2 * 30 + n3 * 59 + n4 * 11) / 100;
            int n6 = (n2 * 30 + n3 * 70) / 100;
            int n7 = (n2 * 30 + n4 * 70) / 100;
            n2 = n5;
            n3 = n6;
            n4 = n7;
         }

         if (i >= 16) {
            n2 /= 4;
            n3 /= 4;
            n4 /= 4;
         }

         this.colorCode[i] = (n2 & 0xFF) << 16 | (n3 & 0xFF) << 8 | n4 & 0xFF;
      }

      this.readGlyphSizes();
   }

   public int calculateNumber(String string) {
      if (string == null) {
         return 0;
      } else {
         float f = 0.0F;
         boolean flag = false;

         for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            double d = this.calculateAmount(c);
            if (d < 0.0 && i < string.length() - 1) {
               c = string.charAt(++i);
               if (c == 'l' || c == 'L') {
                  flag = true;
               } else if (c == 'r' || c == 'R') {
                  flag = false;
               }

               d = 0.0;
            }

            f = (float)(f + d);
            if (flag && d > 0.0) {
               f += this.unicodeFlag ? 1.0F : this.offsetBold;
            }
         }

         return (int)f;
      }
   }

   public int splitStringWidth(String string, int n) {
      return this.FONT_HEIGHT * this.listFormattedStringToWidth(string, n).size();
   }

   private static boolean isFormatColor(char c) {
      return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
   }

   private void loadGlyphTexture(int n) {
      ResourceLocation resourceLocation = this.getUnicodePageLocation(n);
      if (this.resourceLocation != resourceLocation) {
         this.bindTexture(resourceLocation);
         this.resourceLocation = resourceLocation;
      }
   }

   public void handleText2(String string, double d, double d2, int n, boolean flag) {
      this.drawString(string, (float)d, (float)d2, n, flag);
   }

   public InputStream getResourceInputStream(ResourceLocation resourceLocation) throws IOException {
      return Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation).getInputStream();
   }

   public List listFormattedStringToWidth(String string, int n) {
      return Arrays.asList(this.wrapFormattedStringToWidth(string, n).split("\n"));
   }

   public void handleText3(String string, double d, double d2, int n, boolean flag) {
      this.drawString(string, (float)(d - this.calculateNumber(string) / 2), (float)d2, n, flag);
   }

   public static String getFormatFromString(String string) {
      StringBuilder stringBuilder = new StringBuilder();
      int n = -1;
      int n2 = string.length();

      while ((n = string.indexOf(167, n + 1)) != -1) {
         if (n < n2 - 1) {
            char c = string.charAt(n + 1);
            if (isFormatColor(c)) {
               stringBuilder = new StringBuilder("§" + c);
            } else if (isFormatSpecial(c)) {
               stringBuilder.append("§").append(c);
            }
         }
      }

      return stringBuilder.toString();
   }

   private float renderDefaultChar(int n, boolean flag) {
      int n2 = n % 16 * 8;
      int n3 = n / 16 * 8;
      int n4 = flag ? 1 : 0;
      if (this.resourceLocation != this.locationFontTexture) {
         this.bindTexture(this.locationFontTexture);
         this.resourceLocation = this.locationFontTexture;
      }

      float f = this.charWidthFloat[n];
      float f2 = 7.99F;
      GL11.glBegin(5);
      GL11.glTexCoord2f(n2 / 128.0F, n3 / 128.0F);
      GL11.glVertex3f(this.posX + n4, this.posY, 0.0F);
      GL11.glTexCoord2f(n2 / 128.0F, (n3 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX - n4, this.posY + 7.99F, 0.0F);
      GL11.glTexCoord2f((n2 + f2 - 1.0F) / 128.0F, n3 / 128.0F);
      GL11.glVertex3f(this.posX + f2 - 1.0F + n4, this.posY, 0.0F);
      GL11.glTexCoord2f((n2 + f2 - 1.0F) / 128.0F, (n3 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX + f2 - 1.0F - n4, this.posY + 7.99F, 0.0F);
      GL11.glEnd();
      return f;
   }

   public double getAmount() {
      return this.FONT_HEIGHT;
   }

   public void handleText(String string, double d, double d2, int n, boolean flag) {
      this.renderString(string, (float)d, (float)d2, n, flag);
   }

   private float renderUnicodeChar(char c, boolean flag) {
      if (this.glyphWidth[c] == 0) {
         return 0.0F;
      } else {
         int n = c / 256;
         this.loadGlyphTexture(n);
         int n2 = this.glyphWidth[c] >>> 4;
         int n3 = this.glyphWidth[c] & 15;
         n2 &= 15;
         float f = n2;
         float f2 = n3 + 1;
         float f3 = c % 16 * 16 + f;
         float f4 = (c & 255) / 16 * 16;
         float f5 = f2 - f - 0.02F;
         float f6 = flag ? 1.0F : 0.0F;
         GL11.glBegin(5);
         GL11.glTexCoord2f(f3 / 256.0F, f4 / 256.0F);
         GL11.glVertex3f(this.posX + f6, this.posY, 0.0F);
         GL11.glTexCoord2f(f3 / 256.0F, (f4 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX - f6, this.posY + 7.99F, 0.0F);
         GL11.glTexCoord2f((f3 + f5) / 256.0F, f4 / 256.0F);
         GL11.glVertex3f(this.posX + f5 / 2.0F + f6, this.posY, 0.0F);
         GL11.glTexCoord2f((f3 + f5) / 256.0F, (f4 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX + f5 / 2.0F - f6, this.posY + 7.99F, 0.0F);
         GL11.glEnd();
         return (f2 - f) / 2.0F + 1.0F;
      }
   }
}
