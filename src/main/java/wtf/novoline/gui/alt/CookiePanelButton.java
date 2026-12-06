package wtf.novoline.gui.alt;

import java.awt.Color;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class CookiePanelButton extends ProfileComponent<CookieLoginPanel> {
   private float floatValue3;
   private String text;

   public boolean checkNumber(int n, int n2) {
      return n > this.getX() && n < this.getX() + this.getAmount3() && n2 > this.getY() && n2 < this.getY() + this.getAmount4();
   }

   @Override
   public double getX() {
      return this.getParent().getX() - 220.3F - this.getParent().getParent().getParent().getAmount5();
   }

   public float getAmount4() {
      return 20.0F;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 225.0;
   }

   public float getAmount3() {
      return 102.5F;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
   }

   public CookiePanelButton(CookieLoginPanel t, String text) {
      super(t);
      this.text = text;
   }

   @Override
   public void update(int n, int n2) {
      if (this.checkNumber(n, n2)) {
         this.floatValue3 = this.floatValue3 + (1.0F - this.floatValue3) * 0.04F;
      } else {
         this.floatValue3 = this.floatValue3 - this.floatValue3 * 0.04F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.getX(),
            this.getY(),
            this.getAmount3(),
            this.getAmount4(),
            15.0,
            2.0,
            this.isActive() ? new Color(RenderUtils.interpolateColor(new Color(22, 22, 22), new Color(15, 15, 15), this.floatValue3)) : new Color(26, 26, 26),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   @Override
   public void keyTyped(char c, int n) {
   }

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(23);
      customFontRenderer.drawString(
         this.text,
         this.getX() + this.getAmount3() / 2.0F - customFontRenderer.getStringWidth(this.text) / 2,
         this.getY() + this.getAmount4() / 2.0F - customFontRenderer.getHeight() / 2,
         this.isActive() ? Color.WHITE.getRGB() : Color.WHITE.darker().getRGB(),
         true
      );
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }
}
