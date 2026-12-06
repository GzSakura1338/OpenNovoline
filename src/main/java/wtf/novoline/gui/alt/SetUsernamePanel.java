package wtf.novoline.gui.alt;

import com.sun.javafx.geom.Vec2d;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class SetUsernamePanel extends UsernamePanel {
   private final AuthPanelButton authPanelButton = new SetUsernameBackButton(this, this.getParent(), "Go back");
   private final UsernameField usernameField;
   private final AuthPanelButton authPanelButton2 = new MicrosoftLoginButton(this, this.getParent(), "Set this username and log in");

   public static UsernameField usernameFieldOf(SetUsernamePanel setUsernamePanel) {
      return setUsernamePanel.usernameField;
   }

   @Override
   public double getX() {
      return this.getParent().getParent().getX()
         + 10.0
         + this.getParent().getParent().getParent().getComponents().indexOf(this) * this.getParent().getParent().getParent().getWidth()
         - this.getParent().getParent().getParent().getAmount5();
   }

   @Override
   public void mouseReleased(int n, int n2) {
   }

   @Override
   public void update(int n, int n2) {
      this.usernameField.setPosition(new Vec2d(this.getX(), this.getY() + 10.0));
      this.usernameField.setSize(new Vec2d(150.0, 15.0));
      this.authPanelButton.update(n, n2);
      this.authPanelButton2.update(n, n2);
      this.usernameField.update(n, n2);
   }

   @Override
   public void keyTyped(char c, int n) {
      this.usernameField.keyTyped(c, n);
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      this.authPanelButton.mouseClicked(n, n2, n3);
      this.authPanelButton2.mouseClicked(n, n2, n3);
      this.usernameField.mouseClicked(n, n2, n3);
   }

   @Override
   public UsernameField getUsernameField2() {
      return this.usernameField;
   }

   @Override
   public double getY() {
      return this.getParent().getY();
   }

   @Override
   public void draw(int n, int n2) {
      StencilUtil.beginWrite(false);
      double[] amountArray = this.getParent().getParent().getParent().getBounds();
      RenderUtils.drawRectSized(amountArray[0], amountArray[1], amountArray[2], amountArray[3], -1);
      StencilUtil.beginRead(true);
      this.authPanelButton.draw(n, n2);
      this.authPanelButton2.draw(n, n2);
      this.usernameField.draw(n, n2);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public SetUsernamePanel(AuthTypePanel t) {
      super(t);
      this.usernameField = new UsernameField(this, "Enter a username to set", 1);
   }
}
