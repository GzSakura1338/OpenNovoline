package net.minecraft.client.gui;

import java.util.function.Predicate;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;

public class GuiTextField extends Gui {
   public boolean visible;
   public int lineScrollOffset;
   public Predicate<String> predicate;
   public float floatValue;
   public final int yPosition;
   public int cursorPosition;
   public boolean enableBackgroundDrawing;
   private int maxStringLength;
   public final int id;
   public int cursorCounter;
   public String text = "";
   public int enabledColor;
   public int selectionEnd;
   public boolean isEnabled;
   public GuiPageButtonList.GuiResponder guiResponder;
   public final FontRenderer fontRendererInstance;
   public float floatValue2;
   public boolean canLoseFocus;
   public boolean isFocused;
   public int disabledColor;
   public final int intValue;

   public void writeText(String string) {
      String string2 = "";
      String string3 = ChatAllowedCharacters.filterAllowedCharacters(string);
      int n = Math.min(this.cursorPosition, this.selectionEnd);
      int n2 = Math.max(this.cursorPosition, this.selectionEnd);
      int n3 = this.maxStringLength - this.text.length() - (n - n2);
      if (!this.text.isEmpty()) {
         string2 = string2 + this.text.substring(0, n);
      }

      int n4;
      if (n3 < string3.length()) {
         string2 = string2 + string3.substring(0, n3);
         n4 = n3;
      } else {
         string2 = string2 + string3;
         n4 = string3.length();
      }

      if (!this.text.isEmpty() && n2 < this.text.length()) {
         string2 = string2 + this.text.substring(n2);
      }

      if (this.predicate.test(string2)) {
         this.text = string2;
         this.moveCursorBy(n - this.selectionEnd + n4);
         if (this.guiResponder != null) {
            this.guiResponder.setEntryValue(this.id, this.text);
         }
      }
   }

   public int getNthWordFromCursor(int n) {
      return this.getNthWordFromPos(n, this.getCursorPosition());
   }

   public void deleteFromCursor(int n) {
      if (!this.text.isEmpty()) {
         if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
         } else {
            boolean flag = n < 0;
            int n2 = flag ? this.cursorPosition + n : this.cursorPosition;
            int n3 = flag ? this.cursorPosition : this.cursorPosition + n;
            String string = "";
            if (n2 >= 0) {
               string = this.text.substring(0, n2);
            }

            if (n3 < this.text.length()) {
               string = string + this.text.substring(n3);
            }

            if (this.predicate.test(string)) {
               this.text = string;
               if (flag) {
                  this.moveCursorBy(n);
               }

               if (this.guiResponder != null) {
                  this.guiResponder.setEntryValue(this.id, this.text);
               }
            }
         }
      }
   }

   public int getNthWordFromPos(int n, int n2) {
      return this.findNthWordFromPos(n, n2, true);
   }

   public void setCanLoseFocus(boolean flag) {
      this.canLoseFocus = flag;
   }

   public void setGuiResponder(GuiPageButtonList.GuiResponder guiResponder) {
      this.guiResponder = guiResponder;
   }

   public void setCursorPosition(int n) {
      this.cursorPosition = n;
      int n2 = this.text.length();
      this.cursorPosition = MathHelper.clamp_int(this.cursorPosition, 0, n2);
      this.setSelectionPos(this.cursorPosition);
   }

   public void setSelectionPos(int n) {
      int n2 = this.text.length();
      if (n > n2) {
         n = n2;
      }

      if (n < 0) {
         n = 0;
      }

      this.selectionEnd = n;
      if (this.fontRendererInstance != null) {
         if (this.lineScrollOffset > n2) {
            this.lineScrollOffset = n2;
         }

         int width = this.getWidth();
         String string = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), width);
         int n4 = string.length() + this.lineScrollOffset;
         if (n == this.lineScrollOffset) {
            this.lineScrollOffset = this.lineScrollOffset - this.fontRendererInstance.trimStringToWidth(this.text, width, true).length();
         }

         if (n > n4) {
            this.lineScrollOffset += n - n4;
         } else if (n <= this.lineScrollOffset) {
            this.lineScrollOffset = this.lineScrollOffset - (this.lineScrollOffset - n);
         }

         this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, n2);
      }
   }

   public void setVisible(boolean flag) {
      this.visible = flag;
   }

   public void drawCursorVertical(int n, int n2, int n3, int n4) {
      if (n < n3) {
         int n5 = n;
         n = n3;
         n3 = n5;
      }

      if (n2 < n4) {
         int n6 = n2;
         n2 = n4;
         n4 = n6;
      }

      if (n3 > this.floatValue2 + this.intValue) {
         n3 = (int)(this.floatValue2 + this.intValue);
      }

      if (n > this.floatValue2 + this.intValue) {
         n = (int)(this.floatValue2 + this.intValue);
      }

      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.color(0.0F, 0.0F, 255.0F, 255.0F);
      GlStateManager.disableTexture2D();
      GlStateManager.enableColorLogic();
      GlStateManager.colorLogicOp(5387);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);
      worldRenderer.pos(n, n4, 0.0).endVertex();
      worldRenderer.pos(n3, n4, 0.0).endVertex();
      worldRenderer.pos(n3, n2, 0.0).endVertex();
      worldRenderer.pos(n, n2, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.disableColorLogic();
      GlStateManager.enableTexture2D();
   }

   public void setEnabled(boolean flag) {
      this.isEnabled = flag;
   }

   public void setDisabledTextColour(int n) {
      this.disabledColor = n;
   }

   public void setFocused(boolean flag) {
      if (flag && !this.isFocused) {
         this.cursorCounter = 0;
      }

      this.isFocused = flag;
   }

   public int getSelectionEnd() {
      return this.selectionEnd;
   }

   public int getId() {
      return this.id;
   }

   public GuiTextField(int id, FontRenderer fontRendererInstance, int floatValue2, int floatValue, int intValue, int yPosition) {
      this.maxStringLength = 64;
      this.enableBackgroundDrawing = true;
      this.canLoseFocus = true;
      this.isEnabled = true;
      this.enabledColor = 14737632;
      this.disabledColor = 7368816;
      this.visible = true;
      this.predicate = string -> true;
      this.id = id;
      this.fontRendererInstance = fontRendererInstance;
      this.floatValue2 = floatValue2;
      this.floatValue = floatValue;
      this.intValue = intValue;
      this.yPosition = yPosition;
   }

   public boolean textboxKeyTyped(char c, int n) {
      if (!this.isFocused) {
         return false;
      } else if (GuiScreen.isKeyComboCtrlA(n)) {
         this.setCursorPositionEnd();
         this.setSelectionPos(0);
         return true;
      } else if (GuiScreen.isKeyComboCtrlC(n)) {
         GuiScreen.setClipboardString(this.getSelectedText());
         return true;
      } else if (GuiScreen.isKeyComboCtrlV(n)) {
         if (this.isEnabled) {
            this.writeText(GuiScreen.getClipboardString());
         }

         return true;
      } else if (GuiScreen.isKeyComboCtrlX(n)) {
         GuiScreen.setClipboardString(this.getSelectedText());
         if (this.isEnabled) {
            this.writeText("");
         }

         return true;
      } else {
         switch (n) {
            case 14:
               if (GuiScreen.isCtrlKeyDown()) {
                  if (this.isEnabled) {
                     this.deleteWords(-1);
                  }
               } else if (this.isEnabled) {
                  this.deleteFromCursor(-1);
               }

               return true;
            case 199:
               if (GuiScreen.isShiftKeyDown()) {
                  this.setSelectionPos(0);
               } else {
                  this.setCursorPositionZero();
               }

               return true;
            case 203:
               if (GuiScreen.isShiftKeyDown()) {
                  if (GuiScreen.isCtrlKeyDown()) {
                     this.setSelectionPos(this.getNthWordFromPos(-1, this.getSelectionEnd()));
                  } else {
                     this.setSelectionPos(this.getSelectionEnd() - 1);
                  }
               } else if (GuiScreen.isCtrlKeyDown()) {
                  this.setCursorPosition(this.getNthWordFromCursor(-1));
               } else {
                  this.moveCursorBy(-1);
               }

               return true;
            case 205:
               if (GuiScreen.isShiftKeyDown()) {
                  if (GuiScreen.isCtrlKeyDown()) {
                     this.setSelectionPos(this.getNthWordFromPos(1, this.getSelectionEnd()));
                  } else {
                     this.setSelectionPos(this.getSelectionEnd() + 1);
                  }
               } else if (GuiScreen.isCtrlKeyDown()) {
                  this.setCursorPosition(this.getNthWordFromCursor(1));
               } else {
                  this.moveCursorBy(1);
               }

               return true;
            case 207:
               if (GuiScreen.isShiftKeyDown()) {
                  this.setSelectionPos(this.text.length());
               } else {
                  this.setCursorPositionEnd();
               }

               return true;
            case 211:
               if (this.isEnabled) {
                  this.deleteFromCursor(1);
               } else if (GuiScreen.isCtrlKeyDown() && this.isEnabled) {
                  this.deleteWords(1);
               }

               return true;
            default:
               if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                  if (this.isEnabled) {
                     this.writeText(Character.toString(c));
                  }

                  return true;
               } else {
                  return false;
               }
         }
      }
   }

   public boolean isFocused() {
      return this.isFocused;
   }

   public void mouseClicked(int n, int n2, int n3) {
      boolean flag = n >= this.floatValue2 && n < this.floatValue2 + this.intValue && n2 >= this.floatValue && n2 < this.floatValue + this.yPosition;
      if (this.canLoseFocus) {
         this.setFocused(flag);
      }

      if (this.isFocused && flag && n3 == 0) {
         int n4 = (int)(n - this.floatValue2);
         if (this.enableBackgroundDrawing) {
            n4 -= 4;
         }

         String string = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         this.setCursorPosition(this.fontRendererInstance.trimStringToWidth(string, n4).length() + this.lineScrollOffset);
      }
   }

   public void setText(String string) {
      if (this.predicate.test(string)) {
         if (string.length() > this.maxStringLength) {
            this.text = string.substring(0, this.maxStringLength);
         } else {
            this.text = string;
         }

         this.setCursorPositionEnd();
      }
   }

   public void drawTextBox() {
      if (this.getVisible()) {
         if (this.getEnableBackgroundDrawing()) {
            this.handleAmount2(
               this.floatValue2 - 1.0F, this.floatValue - 1.0F, this.floatValue2 + this.intValue + 1.0F, this.floatValue + this.yPosition + 1.0F, -6250336
            );
            this.handleAmount2(this.floatValue2, this.floatValue, this.floatValue2 + this.intValue, this.floatValue + this.yPosition, -16777216);
         }

         int n = this.isEnabled ? this.enabledColor : this.disabledColor;
         int n2 = this.cursorPosition - this.lineScrollOffset;
         int n3 = this.selectionEnd - this.lineScrollOffset;
         String string = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         boolean flag = n2 >= 0 && n2 <= string.length();
         boolean flag3 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && flag;
         int n4 = (int)(this.enableBackgroundDrawing ? this.floatValue2 + 4.0F : this.floatValue2);
         int n5 = (int)(this.enableBackgroundDrawing ? this.floatValue + (this.yPosition - 8) / 2 : this.floatValue);
         int n6 = n4;
         if (n3 > string.length()) {
            n3 = string.length();
         }

         if (!string.isEmpty()) {
            String string2 = flag ? string.substring(0, n2) : string;
            n6 = this.fontRendererInstance.drawStringWithShadow(string2, n4, n5, n);
         }

         boolean flag4 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int n7 = n6;
         if (!flag) {
            n7 = n2 > 0 ? n4 + this.intValue : n4;
         } else if (flag4) {
            n7 = n6 - 1;
            n6--;
         }

         if (!string.isEmpty() && flag && n2 < string.length()) {
            this.fontRendererInstance.drawStringWithShadow(string.substring(n2), n6, n5, n);
         }

         if (flag3) {
            if (flag4) {
               this.handleNumber(n7, n5 - 1, n7 + 1, n5 + 1 + this.fontRendererInstance.getHeight(), -3092272);
            } else {
               this.fontRendererInstance.drawStringWithShadow("_", n7, n5, n);
            }
         }

         if (n3 != n2) {
            int n8 = n4 + this.fontRendererInstance.calculateNumber(string.substring(0, n3));
            this.drawCursorVertical(n7, n5 - 1, n8 - 1, n5 + 1 + this.fontRendererInstance.getHeight());
         }
      }
   }

   public int getWidth() {
      return this.getEnableBackgroundDrawing() ? this.intValue - 8 : this.intValue;
   }

   public void setCursorPositionZero() {
      this.setCursorPosition(0);
   }

   public void setCursorPositionEnd() {
      this.setCursorPosition(this.text.length());
   }

   public void setEnableBackgroundDrawing(boolean flag) {
      this.enableBackgroundDrawing = flag;
   }

   public String getSelectedText() {
      int n = Math.min(this.cursorPosition, this.selectionEnd);
      int n2 = Math.max(this.cursorPosition, this.selectionEnd);
      return this.text.substring(n, n2);
   }

   public int findNthWordFromPos(int n, int n2, boolean flag) {
      int n3 = n2;
      boolean flag3 = n < 0;
      int n4 = Math.abs(n);

      for (int i = 0; i < n4; i++) {
         if (!flag3) {
            int n5 = this.text.length();
            n3 = this.text.indexOf(32, n3);
            if (n3 == -1) {
               n3 = n5;
            } else {
               while (flag && n3 < n5 && this.text.charAt(n3) == ' ') {
                  n3++;
               }
            }
         } else {
            while (flag && n3 > 0 && this.text.charAt(n3 - 1) == ' ') {
               n3--;
            }

            while (n3 > 0 && this.text.charAt(n3 - 1) != ' ') {
               n3--;
            }
         }
      }

      return n3;
   }

   public void updateCursorCounter() {
      this.cursorCounter++;
   }

   public boolean isEnabled() {
      return this.isEnabled;
   }

   public int getMaxStringLength() {
      return this.maxStringLength;
   }

   public void deleteWords(int n) {
      if (!this.text.isEmpty()) {
         if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
         } else {
            this.deleteFromCursor(this.getNthWordFromCursor(n) - this.cursorPosition);
         }
      }
   }

   public void setPredicate(Predicate<String> predicate) {
      this.predicate = predicate;
   }

   public boolean getVisible() {
      return this.visible;
   }

   public void setMaxStringLength(int n) {
      this.maxStringLength = n;
      if (this.text.length() > n) {
         this.text = this.text.substring(0, n);
      }
   }

   public String getText() {
      return this.text;
   }

   public void setTextColor(int n) {
      this.enabledColor = n;
   }

   public boolean getEnableBackgroundDrawing() {
      return this.enableBackgroundDrawing;
   }

   public void moveCursorBy(int n) {
      this.setCursorPosition(this.selectionEnd + n);
   }

   public int getCursorPosition() {
      return this.cursorPosition;
   }
}
