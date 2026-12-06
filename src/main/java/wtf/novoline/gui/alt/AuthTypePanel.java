package wtf.novoline.gui.alt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import novo.cookie.CookieAuthenticator;
import org.lwjgl.opengl.GL11;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class AuthTypePanel extends ProfileComponent<AltListPanel> {
   private final AuthTypeButton authTypeButton;
   private boolean flag2;
   private final AuthTypeButton authTypeButton2;
   private AuthPanelButton authPanelButton;
   private final AuthTypeButton authTypeButton3;
   private final AuthTypeButton authTypeButton4;
   private CookieAuthenticator cookieAuthenticator;
   private String text = null;

   @Override
   public double getX() {
      return this.getParent().getParent().getRight()
         + 15.0
         + this.getParent().getParent().getComponents().indexOf(this) * this.getParent().getParent().getWidth()
         - 220.3F
         - this.getParent().getParent().getAmount5();
   }

   public static CookieAuthenticator createCookieAuthenticator(AuthTypePanel authTypePanel) {
      return authTypePanel.cookieAuthenticator;
   }

   @Override
   public double getY() {
      return this.getParent().getParent().getTop();
   }

   public static String createText(AuthTypePanel authTypePanel, String string) {
      return authTypePanel.text = string;
   }

   @Override
   public void keyTyped(char c, int n) {
   }

   public static CookieAuthenticator createCookieAuthenticator(AuthTypePanel authTypePanel, CookieAuthenticator cookieAuthenticator) {
      return authTypePanel.cookieAuthenticator = cookieAuthenticator;
   }

   @Override
   public void draw(int n, int n2) {
      StencilUtil.beginWrite(false);
      double[] amountArray = this.getParent().getParent().getBounds();
      RenderUtils.drawRectSized(amountArray[0], amountArray[1], amountArray[2], amountArray[3], -1);
      StencilUtil.beginRead(true);
      this.authTypeButton.draw(n, n2);
      this.authTypeButton4.draw(n, n2);
      this.authTypeButton2.draw(n, n2);
      this.authTypeButton3.draw(n, n2);
      this.authPanelButton.draw(n, n2);
      PosteramaFont.FAMILY.ofSize(25).drawString("Select authentication type", this.getX(), this.getY() + 13.0, -1, true);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public void setState2(boolean flag) {
      this.flag2 = flag;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      this.authTypeButton2.mouseClicked(n, n2, n3);
      this.authTypeButton4.mouseClicked(n, n2, n3);
      this.authTypeButton.mouseClicked(n, n2, n3);
      this.authTypeButton3.mouseClicked(n, n2, n3);
      this.authPanelButton.mouseClicked(n, n2, n3);
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   public AuthTypePanel(AltListPanel t) {
      super(t);
      this.authPanelButton = new AuthTypeBackButton(this, this, "Go back");
      this.authTypeButton = new CrackedAuthButton(this, this);
      this.authTypeButton4 = new MicrosoftAuthButton(this, this);
      this.authTypeButton3 = new SetUsernameAuthButton(this, this);
      this.authTypeButton2 = new CookieAuthButton(this, this);
   }

   @Override
   public void update(int n, int n2) {
      if (this.flag2) {
         Novoline.getInstance()
            .getNotificationManager()
            .show("Microsoft Login", "Logged in as " + Minecraft.getMinecraft().session.getUsername(), NotificationType.INFO);
         this.flag2 = false;
      }

      if (this.cookieAuthenticator != null && this.cookieAuthenticator.getErrorMessage() != null) {
         Novoline.getInstance()
            .getNotificationManager()
            .show("Cookie Login", this.cookieAuthenticator.getErrorMessage(), NotificationType.ERROR);
         this.cookieAuthenticator.setErrorMessage(null);
      }

      if (this.text != null) {
         Novoline.getInstance().getNotificationManager().show("Cookie Login", this.text, NotificationType.INFO);
         this.text = null;
      }

      this.authTypeButton.handleNumber4(n, n2);
      this.authTypeButton4.handleNumber4(n, n2);
      this.authTypeButton4.update(n, n2);
      this.authTypeButton3.handleNumber4(n, n2);
      this.authTypeButton3.update(n, n2);
      this.authTypeButton2.handleNumber4(n, n2);
      this.authPanelButton.update(n, n2);
   }
}
