package wtf.novoline.gui.alt;

import com.google.gson.JsonObject;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import java.awt.Color;
import java.awt.FileDialog;
import java.awt.Frame;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import javax.vecmath.Vector2d;
import net.minecraft.client.renderer.GlStateManager;
import novo.cookie.CookieAuthenticator;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.AccountType;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.ProfileIconsFont;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class CookieLoginPanel extends ProfileComponent<AltListPanel> {
   private CookiePanelButton cookiePanelButton;
   private CookieStatusLabel cookieStatusLabel;
   private CookieStatusLabel cookieStatusLabel2;
   private CookieFileField cookieFileField;
   private CookieAuthenticator cookieAuthenticator;
   private AltAccount altAccount;
   private CookiePanelButton cookiePanelButton2;
   private String text = null;
   private CookieStatusLabel cookieStatusLabel3;
   private CookieFileField cookieFileField2;

   @Override
   public void mouseReleased(int n, int n2) {
   }

   private CompletableFuture<String> getCompletableFuture() {
      return CompletableFuture.supplyAsync(() -> {
         FileDialog fileDialog = new FileDialog((Frame)null, "Select File to Open");
         fileDialog.setMode(0);
         fileDialog.setVisible(true);
         return fileDialog.getDirectory() + fileDialog.getFile();
      }, ForkJoinPool.commonPool());
   }

   @Override
   public void update(int n, int n2) {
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

      this.cookieFileField.setVector2d2(new Vector2d(this.getX() - 220.3 - this.getParent().getParent().getAmount5(), this.getY() + 10.0));
      this.cookieFileField.setVector2d(new Vector2d(150.0, 15.0));
      this.cookieFileField2.setVector2d2(new Vector2d(this.getX() - 220.3F - this.getParent().getParent().getAmount5(), this.getY() + 50.0));
      this.cookieFileField2.setVector2d(new Vector2d(210.0, 45.0));
      this.cookieFileField.update(n, n2);
      this.cookieFileField2.update(n, n2);
      this.cookiePanelButton.update(n, n2);
      this.cookiePanelButton2.update(n, n2);
      this.cookieStatusLabel.setAmount(this.getX() - 220.3 - this.getParent().getParent().getAmount5());
      this.cookieStatusLabel3.setAmount(this.getX() - 220.3 - this.getParent().getParent().getAmount5() + 71.5);
      this.cookieStatusLabel2.setAmount(this.getX() - 220.3 - this.getParent().getParent().getAmount5() + 143.0);
      this.cookieStatusLabel.update(n, n2);
      this.cookieStatusLabel3.update(n, n2);
      this.cookieStatusLabel2.update(n, n2);
   }

   public CookieFileField getCookieFileField() {
      return this.cookieFileField;
   }

   public static AltAccount altAccountOf(CookieLoginPanel cookieLoginPanel) {
      return cookieLoginPanel.altAccount;
   }

   public static CookieFileField cookieFileFieldOf(CookieLoginPanel cookieLoginPanel) {
      return cookieLoginPanel.cookieFileField;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      this.cookieFileField.mouseClicked(n, n2, n3);
      this.cookieFileField2.mouseClicked(n, n2, n3);
      this.cookiePanelButton.mouseClicked(n, n2, n3);
      this.cookiePanelButton2.mouseClicked(n, n2, n3);
      this.cookieStatusLabel.mouseClicked(n, n2, n3);
      this.cookieStatusLabel3.mouseClicked(n, n2, n3);
      this.cookieStatusLabel2.mouseClicked(n, n2, n3);
   }

   public CookiePanelButton getCookiePanelButton() {
      return this.cookiePanelButton;
   }

   public CookieFileField getCookieFileField2() {
      return this.cookieFileField2;
   }

   @Override
   public double getX() {
      return this.getParent().getParent().getRight() + 15.0 + this.getParent().getParent().getComponents().indexOf(this) * this.getParent().getParent().getWidth();
   }

   @Override
   public void keyTyped(char c, int n) {
      this.cookieFileField.keyTyped(c, n);
      this.cookieFileField2.keyTyped(c, n);
   }

   private void handleJsonObject(JsonObject jsonObject, String string) {
      AltAccount altAccount = new AltAccount(this.getParent().getParent())
         .computeAltAccount(jsonObject.get("username").getAsString())
         .computeAltAccount3(jsonObject.get("username").getAsString())
         .computeAltAccount2(string)
         .computeAltAccount(AccountType.COOKIE);
      this.getCookieFileField().setText(altAccount.getText2());
      altAccount = altAccount.computeAltAccount5(jsonObject.get("uuid").getAsString());
      this.setAltAccount(altAccount);
   }

   public CookieLoginPanel(AltListPanel t) {
      super(t);
      this.cookieFileField = new CookieFileField(this, "Name", 1);
      this.cookieFileField2 = new CookieFileField(this, "Description", 3);
      this.cookiePanelButton = new CookieLoginButton(this, this, "Add Account");
      this.cookiePanelButton2 = new CookieBackButton(this, this, "Go back");
      this.cookieStatusLabel2 = new CookieStatusLabel(
         this,
         "Cracked",
         cookieStatusLabel4 -> {
            CustomFontRenderer customFontRenderer = ProfileIconsFont.FAMILY.ofSize(70);
            customFontRenderer.drawString(
               "D", cookieStatusLabel4.getX() + 33.0 - customFontRenderer.getStringWidth("D") / 2, cookieStatusLabel4.getY() + 15.0, new Color(172, 82, 220).darker().getRGB(), true
            );
         },
         cookieStatusLabel5 -> {
            if (!this.cookieFileField.getText().isEmpty()) {
               this.cookieStatusLabel.setActive(false);
               this.cookieStatusLabel3.setActive(false);
               cookieStatusLabel5.setActive(true);
               this.altAccount = new AltAccount(this.getParent().getParent())
                  .computeAltAccount3(this.cookieFileField.getText())
                  .computeAltAccount(this.cookieFileField.getText())
                  .computeAltAccount4(this.cookieFileField2.getText())
                  .computeAltAccount(AccountType.CRACKED);
            }
         }
      );
      this.cookieStatusLabel = new CookieStatusLabel(
         this,
         "Microsoft",
         cookieStatusLabel6 -> RenderUtils.drawGridIcon(cookieStatusLabel6.getX() + 33.0 - 12.5, cookieStatusLabel6.getY() + 15.0, 11.0F, 3.0F, this.getParent().getParent().getBounds()),
         cookieStatusLabel -> {
            this.cookieStatusLabel2.setActive(false);
            this.cookieStatusLabel3.setActive(false);
            cookieStatusLabel.setActive(true);
            MicrosoftAuthenticator microsoftAuthenticator = new MicrosoftAuthenticator();
            microsoftAuthenticator.loginWithAsyncWebview()
               .whenComplete(
                  (var1xx, throwable) -> {
                     this.altAccount = new AltAccount(this.getParent().getParent())
                        .computeAltAccount(var1xx.getProfile().getName())
                        .computeAltAccount3(var1xx.getProfile().getName())
                        .computeAltAccount6(var1xx.getRefreshToken())
                        .computeAltAccount(AccountType.MICROSOFT);
                     this.cookieFileField.setText(this.altAccount.getText2());
                  }
               );
         }
      );
      this.cookieStatusLabel3 = new CookieStatusLabel(
         this,
         "Cookie",
         cookieStatusLabel8 -> {
            CustomFontRenderer customFontRenderer2 = ProfileIconsFont.FAMILY.ofSize(70);
            customFontRenderer2.drawString(
               "C", cookieStatusLabel8.getX() + 33.0 - customFontRenderer2.getStringWidth("C") / 2, cookieStatusLabel8.getY() + 15.0, new Color(250, 177, 83).getRGB(), true
            );
         },
         cookieStatusLabel9 -> this.getCompletableFuture().whenCompleteAsync((var1xx, throwable2) -> {
            this.cookieAuthenticator = new CookieAuthenticator(var1xx);
            this.cookieAuthenticator.authenticateAsync(jsonObject -> {
               this.handleJsonObject(jsonObject, this.cookieAuthenticator.formatCookies(this.cookieAuthenticator.getCookiesFromFile(var1xx)));
               this.text = "Authenticated as " + jsonObject.get("username").getAsString();
            });
         })
      );
   }

   @Override
   public void draw(int n, int n2) {
      StencilUtil.beginWrite(false);
      double[] amountArray = this.getParent().getParent().getBounds();
      RenderUtils.drawRectSized(amountArray[0], amountArray[1], amountArray[2], amountArray[3], -1);
      StencilUtil.beginRead(true);
      this.cookieFileField.draw(n, n2);
      this.cookieFileField2.draw(n, n2);
      this.cookiePanelButton.draw(n, n2);
      this.cookiePanelButton2.draw(n, n2);
      PosteramaFont.FAMILY
         .ofSize(25)
         .drawString(
            "Select authentication type", this.getX() - 220.3F - this.getParent().getParent().getAmount5(), this.getY() + 122.0, -1, true
         );
      this.cookieStatusLabel.draw(n, n2);
      this.cookieStatusLabel3.draw(n, n2);
      this.cookieStatusLabel2.draw(n, n2);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public AltAccount getAltAccount() {
      return this.altAccount;
   }

   @Override
   public double getY() {
      return this.getParent().getParent().getTop();
   }

   public CookieStatusLabel getCookieStatusLabel3() {
      return this.cookieStatusLabel3;
   }

   public void setAltAccount(AltAccount altAccount) {
      this.altAccount = altAccount;
   }
}
