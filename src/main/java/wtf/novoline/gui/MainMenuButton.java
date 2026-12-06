package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;

public class MainMenuButton extends GuiButton {
   private int intValue2 = Color.WHITE.getRGB();
   private int intValue3;

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue2 && n2 >= this.doubleValue && n < this.doubleValue2 + this.intValue && n2 < this.doubleValue + this.yPosition;
   }

   public void setNumber2(int n) {
      this.intValue3 = n;
   }

   public void handleMinecraft(Minecraft minecraft, int n, int n2, float f) {
      if (this.visible) {
         this.hovered = n >= this.doubleValue2
            && n2 >= this.doubleValue
            && n < this.doubleValue2 + this.intValue
            && n2 < this.doubleValue + this.yPosition;
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw((float)this.doubleValue2, (float)this.doubleValue, this.intValue, this.yPosition, f, 3.5, new Color(this.intValue3), true);
         if (this.hovered) {
            this.intValue2 = new Color(this.intValue2).brighter().getRGB();
         }

         CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
         customFontRenderer.drawOutlinedString(
            this.displayString,
            (float)this.doubleValue2 + this.intValue / 2 - customFontRenderer.getStringWidth(this.displayString) / 2,
            (float)this.doubleValue + this.yPosition / 2 - customFontRenderer.getHeight() / 2,
            this.intValue2,
            1.5F
         );
      }
   }

   public MainMenuButton(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, String displayString) {
      super(id, doubleValue2, doubleValue, intValue, yPosition, displayString);
   }

   public void setNumber(int n) {
      this.intValue2 = n;
   }

   public void handleMinecraft(Minecraft minecraft, int n, int n2, double d, Color color) {
      if (this.visible) {
         this.hovered = n >= this.doubleValue2
            && n2 >= this.doubleValue
            && n < this.doubleValue2 + this.intValue
            && n2 < this.doubleValue + this.yPosition;
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw((float)this.doubleValue2, (float)this.doubleValue, this.intValue, this.yPosition, d, 3.5, color, true);
         if (this.hovered) {
            this.intValue2 = new Color(this.intValue2).brighter().getRGB();
         }

         CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
         customFontRenderer.drawOutlinedString(
            this.displayString,
            (float)this.doubleValue2 + this.intValue / 2 - customFontRenderer.getStringWidth(this.displayString) / 2,
            (float)this.doubleValue + this.yPosition / 2 - customFontRenderer.getHeight() / 2,
            this.intValue2,
            1.5F
         );
      }
   }

   public void handleAmount(double d, double d2) {
      this.doubleValue2 = d;
      this.doubleValue = d2;
   }
}
