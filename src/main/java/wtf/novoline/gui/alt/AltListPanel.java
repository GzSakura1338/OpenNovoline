package wtf.novoline.gui.alt;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import cc.novoline.misc.IterableImpl2;
import wtf.novoline.font.ProfileIconsFont;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class AltListPanel extends ProfileComponent<ProfileManagerPanel> {
   private AltListButton altListButton = new CookieImportButton(this, this, ProfileIconsFont.FAMILY.ofSize(40), "B");
   private AltListButton altListButton2 = new AddAltButton(this, this, ProfileIconsFont.FAMILY.ofSize(45), "E");
   private AltListButton altListButton3 = new AltShopButton(this, this, ProfileIconsFont.FAMILY.ofSize(47), "F");
   private final AltSearchField altSearchField = new AltSearchField(this);
   private final AltListScrollbar altListScrollbar = new AltListScrollbar(this);

   @Override
   public double getY() {
      return this.getParent().getTop();
   }

   public AltListButton getAltListButton() {
      return this.altListButton;
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.altSearchField.mouseReleased(n, n2);
      this.altListScrollbar.mouseReleased(n, n2);
   }

   @Override
   public void update(int n, int n2) {
      this.altSearchField.update(n, n2);
      this.altListScrollbar.update(n, n2);

      for (AltAccount altAccount : this.getParent().getAccounts().getList()) {
         altAccount.updateHover(n, n2, this);
      }
   }

   public AltListScrollbar getAltListScrollbar() {
      return this.altListScrollbar;
   }

   public AltListPanel(ProfileManagerPanel t) {
      super(t);
   }

   @Override
   public void keyTyped(char c, int n) {
      this.altSearchField.keyTyped(c, n);
      if (n == 211) {
         IterableImpl2 iterableImpl2 = this.getParent().createFilteredAccounts();

         for (AltAccount altAccount : this.getParent().getAccounts().getList()) {
            if (!altAccount.isEnabled()) {
               iterableImpl2.setValue(altAccount);
            }
         }

         this.getParent().setAccounts(iterableImpl2);
         this.getParent().saveAccounts();
      }
   }

   @Override
   public void draw(int n, int n2) {
      StencilUtil.beginWrite(false);
      double[] bounds = this.getParent().getBounds();
      RenderUtils.drawRectSized(bounds[0], bounds[1], bounds[2], bounds[3], -1);
      StencilUtil.beginRead(true);
      this.altListButton.draw(n, n2);
      this.altListButton2.draw(n, n2);
      this.altListButton3.draw(n, n2);
      this.altSearchField.draw(n, n2);
      this.altListScrollbar.draw(n, n2);
      this.altListScrollbar.setState2(n > bounds[0] && n < bounds[2] && n2 > bounds[1] && n2 < bounds[3]);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      StencilUtil.beginWrite(false);
      double[] amountArray = this.getAmountArray();
      RenderUtils.drawRectSized(amountArray[0], amountArray[1], amountArray[2], amountArray[3], -1);
      StencilUtil.beginRead(true);

      for (AltAccount altAccount : this.getParent().getAccounts().getList()) {
         altAccount.setAltListPanel(this);
      }

      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public AltSearchField getAltSearchField() {
      return this.altSearchField;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      this.altListButton.mouseClicked(n, n2, n3);
      this.altListButton2.mouseClicked(n, n2, n3);
      this.altListButton3.mouseClicked(n, n2, n3);
      this.altSearchField.mouseClicked(n, n2, n3);
      this.altListScrollbar.mouseClicked(n, n2, n3);
      double[] amountArray = this.getAmountArray();
      if (n > amountArray[0] && n < amountArray[2] && n2 > amountArray[1] && n2 < amountArray[3]) {
         for (AltAccount altAccount : this.getParent().getAccounts().getList()) {
            altAccount.mouseClicked(n, n2, n3, this);
         }
      }
   }

   @Override
   public double getX() {
      return this.getParent().getRight() - 230.0 + 15.0 + this.getParent().getComponents().indexOf(this) * this.getParent().getWidth();
   }

   public double[] getAmountArray() {
      double[] amountArray = this.getParent().getBounds();
      return new double[]{amountArray[0], amountArray[1] + 8.0, amountArray[2], amountArray[3] - 30.0};
   }
}
