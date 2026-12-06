package wtf.novoline.gui.alt;

import java.awt.Color;
import net.minecraft.util.MathHelper;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.NovoGuiIconsFont;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class AltSearchField extends ProfileComponent<AltListPanel> {
   private double doubleValue;
   private int intValue = 0;
   private double doubleValue2;
   private boolean flag2;
   private String text = "";

   @Override
   public double getY() {
      return this.getParent().getParent().getTop() + 227.0;
   }

   public AltSearchField(AltListPanel t) {
      super(t);
   }

   public String getText() {
      return this.text;
   }

   @Override
   public double getX() {
      return this.getParent().getParent().getRight() - 200.0 - this.getParent().getParent().getAmount5();
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.getX() - 5.0 && n < this.getX() - 5.0 + 135.0 && n2 > this.getY() + 5.0 && n2 < this.getY() + 5.0 + 15.0;
   }

   @Override
   public void draw(int n, int n2) {
      double d = this.getX() - 5.0;
      double d2 = this.getY() + 5.0;
      float f = 1.0F
         - MathHelper.abs(MathHelper.calculateAmount((float)(Sys.getTime() * 1000L / Sys.getTimerResolution()) % 6000.0F / 6000.0F * Math.PI * 10.0));
      NovoGuiIconsFont.FAMILY
         .ofSize(30)
         .drawString("H", d + 4.0, d2 + 3.5, RenderUtils.interpolateColor(new Color(150, 150, 150), new Color(255, 255, 255), this.doubleValue), true);
      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
      if (!this.flag2 && this.text.isEmpty()) {
         customFontRenderer.drawString(
            "Search", d + 20.0, d2 + 2.0, RenderUtils.interpolateColor(new Color(150, 150, 150, 255), new Color(150, 150, 150, 10), this.doubleValue)
         );
      } else {
         String string = customFontRenderer.trimToWidth(this.text, 90, true);
         customFontRenderer.drawString(string, d + 20.0, d2 + 1.0, -1, true);
         double d3 = d + 20.0 + customFontRenderer.getStringWidth(string) + 1.0;
         this.doubleValue2 = this.doubleValue2 + (d3 - this.doubleValue2) * 0.1F;
         if (this.flag2) {
            customFontRenderer.drawString(
               "|", this.doubleValue2, d2 + 2.0, RenderUtils.interpolateColor(new Color(150, 150, 150, 255), new Color(150, 150, 150, 10), f), true
            );
         }

         if (Keyboard.isKeyDown(14)) {
            this.intValue++;
            if (this.intValue % 30 == 0 && !this.text.isEmpty()) {
               this.text = this.text.substring(0, this.text.length() - 1);
            }
         } else {
            this.intValue = 0;
         }
      }

      this.doubleValue = this.checkNumber(n, n2) ? this.doubleValue + (1.0 - this.doubleValue) * 0.01F : this.doubleValue - this.doubleValue * 0.01F;
   }

   @Override
   public void keyTyped(char c, int n) {
      if (this.flag2) {
         if (n == 14) {
            if (this.text.length() != 0) {
               this.text = this.text.substring(0, this.text.length() - 1);
            }
         } else if (n == 1 || n == 28) {
            this.flag2 = false;
         } else if (n != 14
            && n != 219
            && n != 157
            && n != 29
            && n != 54
            && n != 42
            && n != 15
            && n != 58
            && n != 211
            && n != 199
            && n != 210
            && n != 200
            && n != 208
            && n != 205
            && n != 203
            && n != 56
            && n != 184
            && n != 197
            && n != 70
            && n != 207
            && n != 201
            && n != 209
            && n != 221
            && n != 59
            && n != 60
            && n != 61
            && n != 62
            && n != 63
            && n != 64
            && n != 65
            && n != 66
            && n != 67
            && n != 68
            && n != 87
            && n != 88) {
            this.text = this.text + c;
         }

         this.getParent().getParent().getAccounts().run2();
         this.getParent().getAltListScrollbar().reset();
      }
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0 && !this.flag2) {
         this.flag2 = true;
      } else if (this.flag2 && n3 == 0) {
         this.flag2 = false;
      }
   }

   @Override
   public void update(int n, int n2) {
      double d = this.getX() - 5.0;
      double d2 = this.getY() + 5.0;
      if (!this.checkNumber(n, n2) && !this.flag2) {
         this.doubleValue = this.doubleValue - this.doubleValue * 0.01F;
      } else {
         this.doubleValue = this.doubleValue + (1.0 - this.doubleValue) * 0.01F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(d, d2, 135.0, 15.0, 10.0, 4.0, new Color(26, 26, 26), this.getParent().getParent().getBounds(), true);
   }
}
