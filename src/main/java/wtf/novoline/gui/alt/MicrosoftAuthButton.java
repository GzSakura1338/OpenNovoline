package wtf.novoline.gui.alt;

import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class MicrosoftAuthButton extends AuthTypeButton {
   public final AuthTypePanel authTypePanel;

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = PosteramaFont.FAMILY.ofSize(25);
      customFontRenderer.drawString(
         "Microsoft", this.getX() + 80.0 - customFontRenderer.getStringWidth("Microsoft") / 2, this.getY() + 28.0 - customFontRenderer.getHeight() / 2 + 18.0, -1, true
      );
   }

   @Override
   public void update(int n, int n2) {
      RenderUtils.drawGridIcon(this.getX() + 80.0 - 14.0, this.getY() + 28.0 - 22.0, 12.0F, 4.0F, this.getParent().getParent().getParent().getBounds());
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 97.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         MicrosoftAuthenticator microsoftAuthenticator = new MicrosoftAuthenticator();
         microsoftAuthenticator.loginWithAsyncWebview().whenComplete((microsoftAuthResult, throwable) -> {
            Minecraft.getMinecraft().session = new Session(microsoftAuthResult.getProfile().getName(), microsoftAuthResult.getProfile().getId(), microsoftAuthResult.getAccessToken(), "minecraft");
            this.getParent().setState2(true);
         });
      }
   }

   @Override
   public boolean checkNumber(int n, int n2) {
      return n > this.getX() && n < this.getX() + 160.0 && n2 > this.getY() && n2 < this.getY() + 57.0;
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
            160.0,
            57.0,
            12.0,
            2.0,
            new Color(RenderUtils.interpolateColor(new Color(26, 26, 26), new Color(20, 20, 20), this.getAmount3())),
            this.getParent().getParent().getParent().getBounds(),
            true
         );
   }

   public MicrosoftAuthButton(AuthTypePanel authTypePanel, AuthTypePanel t) {
      super(t);
      this.authTypePanel = authTypePanel;
   }
}
