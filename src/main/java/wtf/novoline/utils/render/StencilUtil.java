package wtf.novoline.utils.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;

public class StencilUtil {
   public static void setupFramebuffer() {
      Framebuffer framebuffer = Minecraft.getMinecraft().getFramebuffer();
      boolean flag = false;
      if (framebuffer != null && framebuffer.depthBuffer > -1) {
         attachStencilBuffer(framebuffer);
         framebuffer.depthBuffer = -1;
      }
   }

   public static void beginWrite(boolean flag) {
      setupFramebuffer();
      GL11.glClearStencil(0);
      GL11.glClear(1024);
      GL11.glEnable(2960);
      GL11.glStencilFunc(518, 1, 1);
      GL11.glStencilOp(7680, 7680, 7681);
      if (!flag) {
         GlStateManager.colorMask(false, false, false, false);
      }
   }

   public static void attachStencilBuffer(Framebuffer framebuffer) {
      EXTFramebufferObject.glDeleteRenderbuffersEXT(framebuffer.depthBuffer);
      int n = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, n);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, n);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, n);
   }

   public static void beginRead(boolean flag) {
      GL11.glStencilFunc(flag ? 515 : 517, 1, 1);
      GL11.glStencilOp(7680, 7680, 7680);
      GlStateManager.colorMask(true, true, true, true);
      GlStateManager.enableBlend();
   }
}
