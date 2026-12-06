package wtf.novoline.gui.alt;

import java.awt.Color;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.ProfileIconsFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class SetUsernameAuthButton extends AuthTypeButton {
   public final AuthTypePanel authTypePanel;

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = ProfileIconsFont.FAMILY.ofSize(45);
      customFontRenderer.drawString("A", this.getX() + 22.0 - customFontRenderer.getStringWidth("A") / 2, this.getY() + 28.0 - customFontRenderer.getHeight() / 2, -1);
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 97.0;
   }

   public SetUsernameAuthButton(AuthTypePanel authTypePanel, AuthTypePanel t) {
      super(t);
      this.authTypePanel = authTypePanel;
   }

   @Override
   public void handleNumber4(int n, int n2) {
      if (!this.checkNumber(n, n2) && !this.isActive()) {
         this.setAmount(this.getAmount3() - this.getAmount3() * 0.04F);
      } else {
         this.setAmount(this.getAmount3() + (1.0F - this.getAmount3()) * 0.04F);
      }

      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(
            this.getX(),
            this.getY(),
            45.0,
            57.0,
            12.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.getAmount3())),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   @Override
   public boolean checkNumber(int n, int n2) {
      return n > this.getX() && n < this.getX() + 45.0 && n2 > this.getY() && n2 < this.getY() + 57.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.getParent().setActive(false);
         SetUsernamePanel setUsernamePanel = new SetUsernamePanel(this.getParent());
         setUsernamePanel.setActive(true);
         this.getParent().getParent().getParent().getComponents().add(setUsernamePanel);
      }
   }

   @Override
   public void update(int n, int n2) {
   }

   @Override
   public double getX() {
      return super.getX() + 165.0;
   }
}
