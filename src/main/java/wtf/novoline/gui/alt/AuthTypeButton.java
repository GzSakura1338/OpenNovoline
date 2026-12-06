package wtf.novoline.gui.alt;

import java.awt.Color;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class AuthTypeButton extends ProfileComponent<AuthTypePanel> {
   private float floatValue3;

   public boolean checkNumber(int n, int n2) {
      return n > this.getX() && n < this.getX() + 210.0 && n2 > this.getY() && n2 < this.getY() + 57.0;
   }

   @Override
   public void draw(int n, int n2) {
   }

   public void setAmount(float f) {
      this.floatValue3 = f;
   }

   public void handleNumber4(int n, int n2) {
      if (!this.checkNumber(n, n2) && !this.isActive()) {
         this.floatValue3 = this.floatValue3 - this.floatValue3 * 0.04F;
      } else {
         this.floatValue3 = this.floatValue3 + (1.0F - this.floatValue3) * 0.04F;
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.getX(),
            this.getY(),
            210.0,
            57.0,
            12.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.floatValue3)),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   @Override
   public double getY() {
      return super.getY();
   }

   public AuthTypeButton(AuthTypePanel t) {
      super(t);
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void update(int n, int n2) {
   }

   @Override
   public double getX() {
      return this.getParent().getX();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
   }

   public float getAmount3() {
      return this.floatValue3;
   }

   @Override
   public void keyTyped(char c, int n) {
   }
}
