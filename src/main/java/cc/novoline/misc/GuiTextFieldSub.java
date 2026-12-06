package cc.novoline.misc;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.SfRegular20;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class GuiTextFieldSub extends GuiTextField {
   private final String text2;
   private int intValue2;
   private final Timer timer = new Timer();
   private int intValue3;
   private CustomFontRenderer customFontRenderer = SfRegular20.FONT;

   @Override
   public void setTextColor(int n) {
      this.intValue3 = n;
   }

   @Override
   public void drawTextBox() {
      if (this.getVisible()) {
         ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
         int scaledWidth = scaledResolution.getScaledWidth();
         int scaledHeight = scaledResolution.getScaledHeight();
         int n3 = Mouse.getX() * scaledWidth / Minecraft.getMinecraft().displayWidth;
         int n4 = scaledHeight - Mouse.getY() * scaledHeight / Minecraft.getMinecraft().displayHeight - 1;
         if (n3 >= this.floatValue2 && n4 >= this.floatValue && n3 < this.floatValue2 + this.intValue && n4 < this.floatValue + this.yPosition) {
         }

         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(this.floatValue2, this.floatValue, this.intValue, this.yPosition, 8.0, 2.0, new Color(18, 18, 18), false);
         PosteramaFont.FAMILY.ofSize(16).drawString("User-ID", this.floatValue2 + 5.0F, this.floatValue + 5.0F, this.intValue3);
         int n5 = this.isEnabled ? this.enabledColor : this.disabledColor;
         int n6 = this.cursorPosition - this.lineScrollOffset;
         int n7 = this.selectionEnd - this.lineScrollOffset;
         String string = SfRegular20.FONT.trimToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         boolean flag = n6 >= 0 && n6 <= string.length();
         boolean flag3 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && flag;
         int n8 = this.enableBackgroundDrawing ? (int)this.floatValue2 + 4 : (int)this.floatValue2;
         int n = this.enableBackgroundDrawing ? (int)this.floatValue + (this.yPosition - 8) / 2 : (int)this.floatValue;
         int n10 = n8;
         if (n7 > string.length()) {
            n7 = string.length();
         }

         if (!string.isEmpty()) {
            String string2 = flag ? string.substring(0, n6) : string;
            SfRegular20.FONT.drawOutlinedString(string2, this.floatValue2 + 5.0F, this.floatValue + 17.0F, this.intValue3, 1.5F);
         }

         boolean flag4 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int n11 = n8;
         if (!flag) {
            n11 = n6 > 0 ? n8 + this.intValue : n8;
         } else if (flag4) {
            n11 = n8 - 1;
            n10 = n8 - 1;
         }

         if (!string.isEmpty() && flag && n6 < string.length()) {
            SfRegular20.FONT.drawString(string.substring(n6), n10, n, n5, true);
         }

         if (flag3) {
            if (flag4) {
               RenderUtils.drawRect((float)n11, (float)(n - 1), (float)(n11 + 1), (float)(n + 1 + this.fontRendererInstance.getHeight()), -3092272);
            } else {
               SfRegular20.FONT
                  .drawString(
                     "_",
                     this.floatValue2 + 5.0F + (this.getText().isEmpty() ? 0 : SfRegular20.FONT.getStringWidth(this.getText()) + 1),
                     this.floatValue + 17.0F,
                     n5,
                     true
                  );
            }
         }

         if (n7 != n6) {
            int n12 = n8 + SfRegular20.FONT.getStringWidth(string.substring(0, n7));
            this.drawCursorVertical(n11, n - 1, n12 - 1, n + 1 + this.fontRendererInstance.getHeight());
         }
      }
   }

   public void setNumber(int n) {
      this.intValue2 = n;
   }

   @Override
   public void setSelectionPos(int n) {
      int n2 = this.text.length();
      if (n > n2) {
         n = n2;
      }

      if (n < 0) {
         n = 0;
      }

      this.selectionEnd = n;
      if (this.lineScrollOffset > n2) {
         this.lineScrollOffset = n2;
      }

      int width = this.getWidth();
      String string = SfRegular20.FONT.trimToWidth(this.text.substring(this.lineScrollOffset), width);
      int n4 = string.length() + this.lineScrollOffset;
      if (n == this.lineScrollOffset) {
         this.lineScrollOffset = this.lineScrollOffset - SfRegular20.FONT.trimToWidth(this.text, width, true).length();
      }

      if (n > n4) {
         this.lineScrollOffset += n - n4;
      } else if (n <= this.lineScrollOffset) {
         this.lineScrollOffset = this.lineScrollOffset - (this.lineScrollOffset - n);
      }

      this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, n2);
   }

   public GuiTextFieldSub(int id, FontRenderer fontRendererInstance, int floatValue2, int floatValue, int intValue, int yPosition, String text2) {
      super(id, fontRendererInstance, floatValue2, floatValue, intValue, yPosition);
      this.text2 = text2;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      boolean flag = n >= this.floatValue2 && n < this.floatValue2 + this.intValue && n2 >= this.floatValue && n2 < this.floatValue + this.yPosition;
      if (this.canLoseFocus) {
         this.setFocused(flag);
      }

      if (this.isFocused && flag && n3 == 0) {
         int n4 = n - (int)this.floatValue2;
         if (this.enableBackgroundDrawing) {
            n4 -= 4;
         }

         String string = this.customFontRenderer.trimToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         this.setCursorPosition(this.customFontRenderer.trimToWidth(string, n4).length() + this.lineScrollOffset);
      }
   }

   public void handleAmount(float f, float f2) {
      this.floatValue2 = f;
      this.floatValue = f2;
   }
}
