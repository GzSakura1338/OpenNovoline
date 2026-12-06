package wtf.novoline.gui.alt;

import java.awt.Color;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.utils.render.RenderUtils;

public class AltListButton extends ProfileComponent<AltListPanel> {
   private CustomFontRenderer customFontRenderer;
   private String text;
   private float floatValue3;

   @Override
   public void draw(int n, int n2) {
      if (this.checkNumber(n, n2)) {
         this.floatValue3 = this.floatValue3 + (1.0F - this.floatValue3) * 0.02F;
      } else {
         this.floatValue3 = this.floatValue3 - this.floatValue3 * 0.02F;
      }

      this.customFontRenderer
         .drawString(
            this.text, this.getX(), this.getY(), RenderUtils.interpolateColor(Color.WHITE.darker(), Color.WHITE, this.floatValue3), true
         );
   }

   @Override
   public void keyTyped(char c, int n) {
   }

   public AltListButton(AltListPanel t, CustomFontRenderer customFontRenderer, String text) {
      super(t);
      this.text = text;
      this.customFontRenderer = customFontRenderer;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 233.0;
   }

   @Override
   public void update(int n, int n2) {
   }

   @Override
   public double getX() {
      return this.getParent().getX() - this.getParent().getParent().getAmount5() + 215.0 - this.customFontRenderer.getStringWidth(this.text) / 2;
   }

   public boolean checkNumber(int n, int n2) {
      return Math.abs(n - (this.getX() + this.customFontRenderer.getStringWidth(this.text) / 2)) <= 12.0
         && Math.abs(n2 - (this.getY() + this.customFontRenderer.getHeight() / 2)) <= 12.0;
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
   }
}
