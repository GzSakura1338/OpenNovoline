package wtf.novoline.gui.alt;

import java.awt.Color;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;

public class AltListScrollbar extends ProfileComponent<AltListPanel> {
   private float lastMouseY;
   private float scrollbarPosition;
   private boolean dragging;
   private float scrollTarget;
   private float smoothScroll = 0.0F;
   private float hoverAnimation;

   public float getSmoothScroll() {
      return this.smoothScroll;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.isHovered(n, n2) && n3 == 0 && this.getContentHeight() > 215.0F) {
         this.dragging = true;
         this.lastMouseY = n2;
      }
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.dragging = false;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 10.0;
   }

   @Override
   public void keyTyped(char c, int n) {
   }

   public boolean isHovered(int n, int n2) {
      return n > this.getX() && n < this.getX() + 5.0 && n2 > this.getY() && n2 < this.getY() + 215.0;
   }

   @Override
   public void draw(int n, int n2) {
   }

   public void reset() {
      this.scrollbarPosition = 0.0F;
      this.scrollTarget = 0.0F;
      this.smoothScroll = 0.0F;
   }

   public float getContentHeight() {
      float f = 0.0F;

      for (AltAccount altAccount : this.getParent().getParent().getAccounts().getList()) {
         f += altAccount.getHeight() + 5.0F;
      }

      return f;
   }

   @Override
   public double getX() {
      return this.getParent().getParent().getRight() - 200.0 - this.getParent().getParent().getAmount5() + 206.0;
   }

   public void setState2(boolean flag) {
      int dWheel = Mouse.getDWheel();
      if (flag && dWheel != 0) {
         if (dWheel < 0) {
            this.scrollbarPosition += 10.0F;
         } else {
            this.scrollbarPosition -= 10.0F;
         }
      }
   }

   public AltListScrollbar(AltListPanel t) {
      super(t);
      this.scrollTarget = 0.0F;
   }

   @Override
   public void update(int n, int n2) {
      if (this.getContentHeight() < 215.0F) {
         this.smoothScroll = 0.0F;
         this.scrollTarget = 0.0F;
      } else {
         float f = 215.0F;
         float f2 = 215.0F;
         float contentHeight = this.getContentHeight();
         float f4 = f2 / contentHeight * f;
         float f5 = f - f4;
         float f6 = contentHeight - f;
         float f7 = f6 / f5;
         this.smoothScroll = this.smoothScroll + (this.scrollTarget - this.smoothScroll) * 0.1F;
         this.scrollTarget = this.scrollbarPosition * f7;
         if (!this.isHovered(n, n2) && !this.dragging) {
            this.hoverAnimation = this.hoverAnimation - this.hoverAnimation * 0.02F;
         } else {
            this.hoverAnimation = this.hoverAnimation + (1.0F - this.hoverAnimation) * 0.02F;
         }

         this.scrollbarPosition = MathHelper.clamp_float(this.scrollbarPosition, 0.0F, f - f4);
         if (this.dragging && n2 - this.lastMouseY != 0.0F) {
            this.scrollbarPosition = this.scrollbarPosition + (n2 - this.lastMouseY);
            this.scrollbarPosition = MathHelper.clamp_float(this.scrollbarPosition, 0.0F, f - f4);
            this.lastMouseY = n2;
         }

         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(this.getX(), this.getY(), 5.0, 215.0, 5.0, 2.0, new Color(20, 20, 20), this.getParent().getParent().getBounds(), true);
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(
               this.getX(),
               this.getY() + this.scrollbarPosition,
               5.0,
               f4,
               5.0,
               2.0,
               new Color(40, 40, 40),
               this.getParent().getParent().getBounds(),
               true
            );
      }
   }

   public float getScrollTarget() {
      return this.scrollTarget;
   }
}
