package wtf.novoline.gui.alt;

import com.sun.javafx.geom.Vec2d;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class UsernamePanel extends ProfileComponent<AuthTypePanel> {
   private final AuthPanelButton authPanelButton3;
   private final UsernameField usernameField2;
   private final AuthPanelButton authPanelButton4 = new UsernameBackButton(this, this.getParent(), "Go back");

   @Override
   public void draw(int n, int n2) {
      StencilUtil.beginWrite(false);
      double[] amountArray = this.getParent().getParent().getParent().getBounds();
      RenderUtils.drawRectSized(amountArray[0], amountArray[1], amountArray[2], amountArray[3], -1);
      StencilUtil.beginRead(true);
      this.authPanelButton4.draw(n, n2);
      this.authPanelButton3.draw(n, n2);
      this.usernameField2.draw(n, n2);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   @Override
   public void update(int n, int n2) {
      this.usernameField2.setPosition(new Vec2d(this.getX(), this.getY() + 10.0));
      this.usernameField2.setSize(new Vec2d(150.0, 15.0));
      this.authPanelButton4.update(n, n2);
      this.authPanelButton3.update(n, n2);
      this.usernameField2.update(n, n2);
   }

   @Override
   public double getX() {
      return this.getParent().getParent().getX()
         + 10.0
         + this.getParent().getParent().getParent().getComponents().indexOf(this) * this.getParent().getParent().getParent().getWidth()
         - this.getParent().getParent().getParent().getAmount5();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      this.authPanelButton4.mouseClicked(n, n2, n3);
      this.authPanelButton3.mouseClicked(n, n2, n3);
      this.usernameField2.mouseClicked(n, n2, n3);
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   public UsernameField getUsernameField2() {
      return this.usernameField2;
   }

   @Override
   public double getY() {
      return this.getParent().getY();
   }

   @Override
   public void keyTyped(char c, int n) {
      this.usernameField2.keyTyped(c, n);
   }

   public UsernamePanel(AuthTypePanel t) {
      super(t);
      this.authPanelButton3 = new CrackedLoginButton(this, this.getParent(), "Use this username");
      this.usernameField2 = new UsernameField(this, "Enter a username", 1);
   }
}
