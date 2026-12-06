package wtf.novoline.gui.alt;

import java.awt.Color;
import java.util.function.Consumer;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.NovoGuiIconsFont;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class CookieStatusLabel extends ProfileComponent<CookieLoginPanel> {
   private String text;
   private double doubleValue;
   private double doubleValue2;
   private Consumer<CookieStatusLabel> consumer;
   private Consumer<CookieStatusLabel> consumer2;

   public boolean checkNumber(int n, int n2) {
      return n > this.getX() && n < this.getX() + 67.0 && n2 > this.getY() && n2 < this.getY() + 70.0;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 140.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.getParent().setAltAccount((wtf.novoline.gui.alt.AltAccount) null);
         this.consumer2.accept(this);
      }
   }

   @Override
   public void keyTyped(char c, int n) {
   }

   public void setAmount(double d) {
      this.doubleValue2 = d;
   }

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(20);
      customFontRenderer.drawString(this.text, this.getX() + 33.0 - customFontRenderer.getStringWidth(this.text) / 2, this.getY() + 50.0, -1, true);
      this.consumer.accept(this);
      if (this.getParent().getAltAccount() != null && this.isActive()) {
         NovoGuiIconsFont.FAMILY
            .ofSize(22)
            .drawString("M", this.getX() + 53.0, this.getY() + 6.0, new Color(30, 210, 1).getRGB(), true);
      }
   }

   public CookieStatusLabel(CookieLoginPanel t, String text, Consumer<CookieStatusLabel> consumer, Consumer<CookieStatusLabel> consumer2) {
      super(t);
      this.text = text;
      this.consumer = consumer;
      this.consumer2 = consumer2;
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void update(int n, int n2) {
      if (!this.checkNumber(n, n2) && !this.isActive()) {
         this.doubleValue = this.doubleValue - this.doubleValue * 0.04F;
      } else {
         this.doubleValue = this.doubleValue + (1.0 - this.doubleValue) * 0.04F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.getX(),
            this.getY(),
            67.0,
            70.0,
            10.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.doubleValue)),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   @Override
   public double getX() {
      return this.doubleValue2;
   }
}
