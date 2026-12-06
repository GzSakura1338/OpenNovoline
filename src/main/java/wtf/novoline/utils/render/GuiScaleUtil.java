package wtf.novoline.utils.render;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class GuiScaleUtil {
   private static Minecraft minecraft = Minecraft.getMinecraft();

   public static double scaleX(double d) {
      double d2 = d;
      boolean flag = false;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            d2 = d * 0.5;
            break;
         case 3:
            d2 = d * 1.5;
      }

      return d2;
   }

   public static double scaleY(double d) {
      double d2 = d;
      int n = 80;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            d2 = d * 0.5;
            break;
         case 3:
            d2 = d * 1.5;
      }

      return d2;
   }

   public static double[] scaleMouse(double d, double d2) {
      return new double[]{scaleX(d), scaleY(d2)};
   }

   public static double[] scaleMouse(double d, double d2, double d3) {
      return new double[]{scaleX(d, d3), scaleY(d2, d3)};
   }

   public static int[] scaleMouseInt(int n, int n2) {
      return new int[]{scaleXInt(n), scaleYInt(n2)};
   }

   public static void undoScale(double d) {
      GL11.glScaled(1.0 / d, 1.0 / d, 1.0 / d);
   }

   public static int scaleXInt(int n, double d) {
      int n2 = n;
      double d2 = 1.0 / d;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            n2 = (int)(n * (0.5 * d2));
            break;
         case 2:
            n2 = (int)(n * d2);
            break;
         case 3:
            n2 = (int)(n * (1.5 * d2));
      }

      return n2;
   }

   public static int scaleXInt(int n) {
      int n2 = n;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            n2 = (int)(n * 0.5);
            break;
         case 3:
            n2 = (int)(n * 1.5);
      }

      return n2;
   }

   public static double scaleY(double d, double d2) {
      double d3 = d;
      double d4 = 1.0 / d2;
      boolean flag = false;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            d3 = d * (0.5 * d4);
            break;
         case 2:
            d3 = d * d4;
            break;
         case 3:
            d3 = d * (1.5 * d4);
      }

      return d3;
   }

   public static void renderUnscaled(Runnable runnable) {
      double d = 1.0;
      boolean flag = false;
      if (minecraft.gameSettings.guiScale == 1) {
         d = 2.0;
      } else if (minecraft.gameSettings.guiScale == 3) {
         d = 0.6666666666666666;
      }

      GL11.glScaled(d, d, d);
      runnable.run();
      undoScale(d);
   }

   public static double scaleX(double d, double d2) {
      double d3 = d;
      int n = 80;
      double d4 = 1.0 / d2;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            d3 = d * (0.5 * d4);
            break;
         case 2:
            d3 = d * d4;
            break;
         case 3:
            d3 = d * (1.5 * d4);
      }

      return d3;
   }

   public static double getInverseScale(boolean flag) {
      double d = 1.0;
      if (minecraft.gameSettings.guiScale == 1) {
         d = 2.0;
      } else if (minecraft.gameSettings.guiScale == 3) {
         d = 0.6666666666666666;
      }

      if (flag) {
         GL11.glScaled(d, d, d);
      }

      return d;
   }

   public static int scaleYInt(int n) {
      int n2 = n;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            n2 = (int)(n * 0.5);
            break;
         case 3:
            n2 = (int)(n * 1.5);
      }

      return n2;
   }

   public static int[] scaleMouseInt(int n, int n2, double d) {
      return new int[]{scaleXInt(n, d), scaleYInt(n2, d)};
   }

   public static int scaleYInt(int n, double d) {
      int n2 = n;
      double d2 = 1.0 / d;
      switch (minecraft.gameSettings.guiScale) {
         case 1:
            n2 = (int)(n * (0.5 * d2));
            break;
         case 2:
            n2 = (int)(n * d2);
            break;
         case 3:
            n2 = (int)(n * (1.5 * d2));
      }

      return n2;
   }
}
