package net.minecraft.client.gui;

import wtf.novoline.gui.LoginScreen;
import wtf.novoline.gui.NovolineMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class ScaledResolution {
   private double scaledHeightD;
   private int scaledWidth;
   private int scaleFactor;
   private int scaledHeight;
   private double scaledWidthD;
   private Minecraft minecraft;

   public double getAmount2() {
      if (!(this.minecraft.currentScreen instanceof NovolineMainMenu) && !(this.minecraft.currentScreen instanceof LoginScreen)) {
         switch (this.minecraft.gameSettings.guiScale) {
            case 1:
               return (int)(this.getScaledWidth_double() * 0.5);
            case 3:
               return (int)(this.getScaledWidth_double() * 1.5);
            default:
               return this.getScaledWidth_double();
         }
      } else {
         return this.getScaledWidth_double();
      }
   }

   public int getScaledHeight() {
      return this.scaledHeight;
   }

   public int getNumber2() {
      if (!(this.minecraft.currentScreen instanceof NovolineMainMenu) && !(this.minecraft.currentScreen instanceof LoginScreen)) {
         switch (this.minecraft.gameSettings.guiScale) {
            case 1:
               return (int)(this.getScaledHeight() * 0.5);
            case 3:
               return (int)(this.getScaledHeight() * 1.5);
            default:
               return this.getScaledHeight();
         }
      } else {
         return this.getScaledHeight();
      }
   }

   public double getScaledWidth_double() {
      return this.scaledWidthD;
   }

   public double getScaledHeight_double() {
      return this.scaledHeightD;
   }

   public int getScaleFactor() {
      return this.scaleFactor;
   }

   public int getNumber() {
      if (!(this.minecraft.currentScreen instanceof NovolineMainMenu) && !(this.minecraft.currentScreen instanceof LoginScreen)) {
         switch (this.minecraft.gameSettings.guiScale) {
            case 1:
               return (int)(this.getScaledWidth() * 0.5);
            case 3:
               return (int)(this.getScaledWidth() * 1.5);
            default:
               return this.getScaledWidth();
         }
      } else {
         return this.getScaledWidth();
      }
   }

   public double getAmount() {
      if (!(this.minecraft.currentScreen instanceof NovolineMainMenu) && !(this.minecraft.currentScreen instanceof LoginScreen)) {
         switch (this.minecraft.gameSettings.guiScale) {
            case 1:
               return (int)(this.getScaledHeight_double() * 0.5);
            case 3:
               return (int)(this.getScaledHeight_double() * 1.5);
            default:
               return this.getScaledHeight_double();
         }
      } else {
         return this.getScaledHeight_double();
      }
   }

   public ScaledResolution(Minecraft minecraft) {
      this.scaledWidth = minecraft.displayWidth;
      this.scaledHeight = minecraft.displayHeight;
      this.scaleFactor = 1;
      boolean unicode = minecraft.isUnicode();
      int n;
      if (!(minecraft.currentScreen instanceof NovolineMainMenu) && !(minecraft.currentScreen instanceof LoginScreen)) {
         n = minecraft.gameSettings.guiScale;
      } else {
         n = 2;
      }

      if (n == 0) {
         n = 1000;
      }

      while (this.scaleFactor < n && this.scaledWidth / (this.scaleFactor + 1) >= 320 && this.scaledHeight / (this.scaleFactor + 1) >= 240) {
         this.scaleFactor++;
      }

      if (unicode && this.scaleFactor % 2 != 0 && this.scaleFactor != 1) {
         this.scaleFactor--;
      }

      this.scaledWidthD = (double)this.scaledWidth / this.scaleFactor;
      this.scaledHeightD = (double)this.scaledHeight / this.scaleFactor;
      this.scaledWidth = MathHelper.ceiling_double_int(this.scaledWidthD);
      this.scaledHeight = MathHelper.ceiling_double_int(this.scaledHeightD);
      this.minecraft = minecraft;
   }

   public int getScaledWidth() {
      return this.scaledWidth;
   }
}
