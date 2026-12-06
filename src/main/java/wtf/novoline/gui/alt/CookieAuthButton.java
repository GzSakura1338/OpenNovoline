package wtf.novoline.gui.alt;

import java.awt.Color;
import java.awt.FileDialog;
import java.awt.Frame;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import novo.cookie.CookieAuthenticator;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.ProfileIconsFont;

public class CookieAuthButton extends AuthTypeButton {
   public final AuthTypePanel authTypePanel;

   private CompletableFuture<String> getCompletableFuture() {
      return CompletableFuture.supplyAsync(() -> {
         FileDialog fileDialog = new FileDialog((Frame)null, "Select File to Open");
         fileDialog.setMode(0);
         fileDialog.setVisible(true);
         return fileDialog.getDirectory() + fileDialog.getFile();
      }, ForkJoinPool.commonPool());
   }

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = ProfileIconsFont.FAMILY.ofSize(80);
      customFontRenderer.drawString(
         "C",
         this.getX() + 105.0 - customFontRenderer.getStringWidth("C") / 2,
         this.getY() + 28.0 - customFontRenderer.getHeight() / 2 - 8.0,
         new Color(250, 177, 83).getRGB(),
         true
      );
      CustomFontRenderer customFontRenderer2 = PosteramaFont.FAMILY.ofSize(25);
      customFontRenderer2.drawString(
         "Cookie", this.getX() + 105.0 - customFontRenderer2.getStringWidth("Cookie") / 2, this.getY() + 28.0 - customFontRenderer2.getHeight() / 2 + 18.0, -1, true
      );
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 159.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         Minecraft minecraft = Minecraft.getMinecraft();
         this.getCompletableFuture().whenCompleteAsync((string, throwable) -> {
            AuthTypePanel.createCookieAuthenticator(this.authTypePanel, new CookieAuthenticator(string));
            AuthTypePanel.createCookieAuthenticator(this.authTypePanel).authenticateAsync(var2xx -> {
               String var3xx = var2xx.get("username").getAsString();
               String string2 = var2xx.get("uuid").getAsString();
               String asString = var2xx.get("token").getAsString();
               String string4 = "mojang";
               minecraft.session = new Session(var3xx, string2, asString, string4);
               AuthTypePanel.createText(this.authTypePanel, "Logged in as " + var3xx);
            });
         });
      }
   }

   public CookieAuthButton(AuthTypePanel authTypePanel, AuthTypePanel t) {
      super(t);
      this.authTypePanel = authTypePanel;
   }
}
