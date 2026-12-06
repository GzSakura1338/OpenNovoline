package wtf.novoline.module.misc;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.misc.UHCCrafts;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;

public class UhcRecipeOverlay {
   private float scrollbarPosition;
   private float scrollTarget;
   private float y;
   private float x;
   private final UHCCrafts uHCCrafts;
   private boolean dragging;
   private float lastMouseY;
   private float smoothScroll;
   public final UHCCrafts uHCCrafts2;
   private float hoverAnimation;

   public float getScrollTarget() {
      return this.scrollTarget;
   }

   public void handleMouseWheel(boolean flag2) {
      int dWheel = Mouse.getDWheel();
      boolean flag = false;
      if (flag2 && dWheel != 0) {
         if (dWheel < 0) {
            this.scrollbarPosition += 10.0F;
         } else {
            this.scrollbarPosition -= 10.0F;
         }
      }
   }

   public void run() {
      this.dragging = false;
   }

   public void run2() {
      this.scrollbarPosition = 0.0F;
      this.scrollTarget = 0.0F;
      this.smoothScroll = 0.0F;
   }

   public UhcRecipeOverlay(UHCCrafts uHCCrafts2, UHCCrafts uHCCrafts) {
      this.uHCCrafts2 = uHCCrafts2;
      this.uHCCrafts = uHCCrafts;
   }

   public boolean isHovered(int n, int n2, float f) {
      return n > this.getX() && n < this.getX() + 5.0F && n2 > this.getY() && n2 < this.getY() + f;
   }

   public float getSmoothScroll() {
      return this.smoothScroll;
   }

   public void setPosition(float f, float f2) {
      this.x = f;
      this.y = f2;
   }

   public float getY() {
      return this.y;
   }

   public float getX() {
      return this.x;
   }

   public float getContentHeight() {
      float f = 3.5F;
      Iterator iterator = this.uHCCrafts.getList().iterator();

      for (boolean flag = false; iterator.hasNext(); f += 22.0F + 4.0F) {
         UhcRecipes uhcRecipes = (UhcRecipes)iterator.next();
      }

      return f - 8.0F;
   }

   public void draw(int n, int n2, float f, double[] dArray) {
      if (this.getContentHeight() < f) {
         this.smoothScroll = 0.0F;
         this.scrollTarget = 0.0F;
      } else {
         float contentHeight = this.getContentHeight();
         float f3 = f / contentHeight * f;
         float f4 = f - f3;
         float f5 = contentHeight - f;
         float f6 = f5 / f4;
         this.smoothScroll = this.smoothScroll + (this.scrollTarget - this.smoothScroll) * 0.1F;
         this.scrollTarget = this.scrollbarPosition * f6;
         if (!this.isHovered(n, n2, f) && !this.dragging) {
            this.hoverAnimation = this.hoverAnimation - this.hoverAnimation * 0.02F;
         } else {
            this.hoverAnimation = this.hoverAnimation + (1.0F - this.hoverAnimation) * 0.02F;
         }

         this.scrollbarPosition = MathHelper.clamp_float(this.scrollbarPosition, 0.0F, f - f3);
         if (this.dragging && n2 - this.lastMouseY != 0.0F) {
            this.scrollbarPosition = this.scrollbarPosition + (n2 - this.lastMouseY);
            this.scrollbarPosition = MathHelper.clamp_float(this.scrollbarPosition, 0.0F, f - f3);
            this.lastMouseY = n2;
         }

         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(this.getX(), this.getY(), 5.0, f, 5.0, 2.0, new Color(20, 20, 20), dArray, false);
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(this.getX(), this.getY() + this.scrollbarPosition, 5.0, f3, 5.0, 2.0, new Color(40, 40, 40), dArray, false);
      }
   }

   public void mouseClicked(int n, int n2, int n3, float f) {
      if (this.isHovered(n, n2, f) && n3 == 0 && this.getContentHeight() > f) {
         this.dragging = true;
         this.lastMouseY = n2;
      }
   }
}
