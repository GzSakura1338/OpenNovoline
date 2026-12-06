package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.MathHelper;
import wtf.novoline.font.SfBold16;
import wtf.novoline.utils.render.RenderUtils;

public class ItemSearchField extends GuiTextField {
   public final ItemWhitelistScreen itemWhitelistScreen;

   @Override
   public void drawTextBox() {
      if (this.getVisible()) {
         this.handleAmount2(
            this.floatValue2, this.floatValue + 15.5, this.floatValue2 + this.intValue, this.floatValue + 15.0F, new Color(198, 198, 198).getRGB()
         );
         int n = this.isEnabled ? this.enabledColor : this.disabledColor;
         int n2 = this.cursorPosition - this.lineScrollOffset;
         int n3 = this.selectionEnd - this.lineScrollOffset;
         String string = SfBold16.FONT.trimToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         boolean flag = n2 >= 0 && n2 <= string.length();
         boolean flag3 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && flag;
         int n4 = this.enableBackgroundDrawing ? (int)this.floatValue2 + 4 : (int)this.floatValue2;
         int n5 = this.enableBackgroundDrawing ? (int)this.floatValue + (this.yPosition - 8) / 2 : (int)this.floatValue;
         int n6 = n4;
         if (n3 > string.length()) {
            n3 = string.length();
         }

         if (!string.isEmpty()) {
            String string2 = flag ? string.substring(0, n2) : string;
            n6 = ItemWhitelistScreen.fontRendererObjOf6(this.itemWhitelistScreen).drawString(string2, n4, n5, n, true);
         }

         boolean flag4 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int n7 = n6;
         if (!flag) {
            n7 = n4;
         } else if (flag4) {
            n7 = n6 - 1;
         }

         if (!string.isEmpty()) {
         }

         if (flag3) {
            if (flag4) {
               RenderUtils.drawRect((float)n7, (float)(n5 - 1), (float)(n7 + 1), (float)(n5 + 1 + this.fontRendererInstance.getHeight()), -3092272);
            } else {
               ItemWhitelistScreen.fontRendererObjOf7(this.itemWhitelistScreen).drawString("_", n7, n5, n, true);
            }
         }

         if (n3 != n2) {
            int n8 = n4 + ItemWhitelistScreen.fontRendererObjOf(this.itemWhitelistScreen).calculateNumber(string.substring(0, n3));
            this.drawCursorVertical(n7, n5 - 1, n8 - 1, n5 + 1 + this.fontRendererInstance.getHeight());
         }
      }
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

         String string = ItemWhitelistScreen.fontRendererObjOf4(this.itemWhitelistScreen).trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         this.setCursorPosition(ItemWhitelistScreen.fontRendererObjOf5(this.itemWhitelistScreen).trimStringToWidth(string, n4).length() + this.lineScrollOffset);
      }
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
      String string = ItemWhitelistScreen.fontRendererObjOf2(this.itemWhitelistScreen).trimStringToWidth(this.text.substring(this.lineScrollOffset), width);
      int n4 = string.length() + this.lineScrollOffset;
      if (n == this.lineScrollOffset) {
         this.lineScrollOffset = this.lineScrollOffset
            - ItemWhitelistScreen.fontRendererObjOf3(this.itemWhitelistScreen).trimStringToWidth(this.text, width, true).length();
      }

      if (n > n4) {
         this.lineScrollOffset += n - n4;
      } else if (n <= this.lineScrollOffset) {
         this.lineScrollOffset = this.lineScrollOffset - (this.lineScrollOffset - n);
      }

      this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, n2);
   }

   public ItemSearchField(ItemWhitelistScreen itemWhitelistScreen, int id, FontRenderer fontRendererInstance, int floatValue2, int floatValue, int intValue, int yPosition) {
      super(id, fontRendererInstance, floatValue2, floatValue, intValue, yPosition);
      this.itemWhitelistScreen = itemWhitelistScreen;
   }
}
