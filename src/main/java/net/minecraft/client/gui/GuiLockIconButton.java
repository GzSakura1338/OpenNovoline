package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class GuiLockIconButton extends GuiButton {
   private boolean locked = false;

   @Override
   public void drawButton(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         minecraft.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         boolean flag = n >= this.doubleValue2
            && n2 >= this.doubleValue
            && n < this.doubleValue2 + this.intValue
            && n2 < this.doubleValue + this.yPosition;
         GuiLockIconButton.Icon icon;
         if (this.locked) {
            if (!this.enabled) {
               icon = GuiLockIconButton.Icon.LOCKED_DISABLED;
            } else if (flag) {
               icon = GuiLockIconButton.Icon.LOCKED_HOVER;
            } else {
               icon = GuiLockIconButton.Icon.LOCKED;
            }
         } else if (!this.enabled) {
            icon = GuiLockIconButton.Icon.UNLOCKED_DISABLED;
         } else if (flag) {
            icon = GuiLockIconButton.Icon.UNLOCKED_HOVER;
         } else {
            icon = GuiLockIconButton.Icon.UNLOCKED;
         }

         this.drawTexturedModalRect((int)this.doubleValue2, (int)this.doubleValue, icon.getTextureX(), icon.getTextureY(), this.intValue, this.yPosition);
      }
   }

   public boolean isLocked() {
      return this.locked;
   }

   public GuiLockIconButton(int id, int doubleValue2, int doubleValue) {
      super(id, doubleValue2, doubleValue, 20, 20, "");
   }

   public void setLocked(boolean flag) {
      this.locked = flag;
   }

   public static enum Icon {
      LOCKED(0, 146),
      LOCKED_HOVER(0, 166),
      LOCKED_DISABLED(0, 186),
      UNLOCKED(20, 146),
      UNLOCKED_HOVER(20, 166),
      UNLOCKED_DISABLED(20, 186);

      private final int textureX;
      private final int textureY;

      private Icon(int textureX, int textureY) {
         this.textureX = textureX;
         this.textureY = textureY;
      }

      public int getTextureX() {
         return this.textureX;
      }

      public int getTextureY() {
         return this.textureY;
      }
   }
}
