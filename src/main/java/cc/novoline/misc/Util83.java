package cc.novoline.misc;

import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;

public class Util83 {
   private static void handleAmount(float f, float f2) {
      Vector3f vector3f = new Vector3f((float)Math.cos(f / 180.0F * Math.PI), 0.0F, (float)Math.sin(f / 180.0F * Math.PI));
      vector3f = (Vector3f)vector3f.normalise();
      vector3f.scale(f2);
      GL11.glVertex3f(vector3f.x, vector3f.y, vector3f.z);
   }

   public static void handleAmount(float f, float f2, float f3, float f4, Util207 util207, Util207 util2072) {
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glHint(3152, 4354);
      GL11.glShadeModel(7425);
      GL11.glBegin(7);
      GL11.glColor4f(util207.floatValue3, util207.floatValue2, util207.floatValue, util207.floatValue4);
      GL11.glTexCoord2f(0.0F, 0.0F);
      GL11.glVertex3f(f + 0.0F, f2 + 0.0F, 0.0F);
      GL11.glTexCoord2f(0.0F, 1.0F);
      GL11.glVertex3f(f + 0.0F, f2 + f4, 0.0F);
      GL11.glColor4f(util2072.floatValue3, util2072.floatValue2, util2072.floatValue, util2072.floatValue4);
      GL11.glTexCoord2f(1.0F, 1.0F);
      GL11.glVertex3f(f + f3, f2 + f4, 0.0F);
      GL11.glTexCoord2f(1.0F, 0.0F);
      GL11.glVertex3f(f + f3, f2 + 0.0F, 0.0F);
      GL11.glEnd();
   }

   public static void handleAmount(float f, float f2, float f3, float f4) {
      GL11.glBegin(7);
      GL11.glTexCoord2f(0.0F, 0.0F);
      GL11.glVertex3f(f + 0.0F, f2 + 0.0F, 0.0F);
      GL11.glTexCoord2f(0.0F, 1.0F);
      GL11.glVertex3f(f + 0.0F, f2 + f4, 0.0F);
      GL11.glTexCoord2f(1.0F, 1.0F);
      GL11.glVertex3f(f + f3, f2 + f4, 0.0F);
      GL11.glTexCoord2f(1.0F, 0.0F);
      GL11.glVertex3f(f + f3, f2 + 0.0F, 0.0F);
      GL11.glEnd();
   }

   public static void handleAmount(float f) {
      GL11.glBegin(2);
      float f2 = 360.0F;

      for (int i = 0; i < f2; i++) {
         handleAmount(i / f2 * 360.0F, f);
      }

      GL11.glEnd();
   }
}
