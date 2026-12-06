package net.minecraft.client.renderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class GLAllocation {
   public static synchronized int generateDisplayLists(int n) {
      int n2 = GL11.glGenLists(n);
      if (n2 == 0) {
         int n3 = GL11.glGetError();
         String string = "No error code reported";
         if (n3 != 0) {
            string = GLU.gluErrorString(n3);
         }

         throw new IllegalStateException("glGenLists returned an ID of 0 for a count of " + n + ", GL error (" + n3 + "): " + string);
      } else {
         return n2;
      }
   }
}
