package cc.novoline.misc;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.visuals.Glow;
import wtf.novoline.Novoline;
import wtf.novoline.utils.TeamUtils;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public final class Util15 {
   public static void handleNumber(int n, int n2, int n3, float f) {
      GL11.glColor4d(0.003921569F * n, 0.003921569F * n2, 0.003921569F * n3, 0.003921569F * f);
   }

   public static void run() {
      Framebuffer framebuffer = Minecraft.getMinecraft().getFramebuffer();
      boolean flag = false;
      if (framebuffer != null && framebuffer.depthBuffer > -1) {
         handleFramebuffer(framebuffer);
         framebuffer.depthBuffer = -1;
      }
   }

   public static Color createColor(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public static void handleFramebuffer(@NonNull Framebuffer framebuffer) {
      EXTFramebufferObject.glDeleteRenderbuffersEXT(framebuffer.depthBuffer);
      int n = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, n);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, n);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, n);
   }

   public static void handleColor(@NonNull Color color) {
      GL11.glColor4d(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   private Util15() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static void handleGlow(Glow glow, Entity entity, int n) {
      if (entity instanceof EntityPlayer) {
         if (Novoline.getInstance().getRelationManager().checkText2(entity.getName(), RelationType.TARGET)) {
            RenderUtils.glColor(glow.red);
         } else if (Novoline.getInstance().getRelationManager().checkText2(entity.getName(), RelationType.FRIEND)) {
            RenderUtils.glColor(glow.cyan);
         } else if (glow.getColorOutlineMode().checkText2("Team")) {
            RenderUtils.glColor(TeamUtils.getTeamColor(entity));
         } else if (glow.getColorOutlineMode().checkText2("Static")) {
            RenderUtils.glColor(glow.getColor().getValue());
         } else if (glow.getColorOutlineMode().checkText2("Synced")) {
            RenderUtils.glColor(Colors.getHudColor(glow.getColorOutlineState().checkText2("Dynamic") ? n : 0L));
         }
      } else if (glow.getColorOutlineMode().checkText2("Static") || glow.getColorOutlineMode().checkText2("Team")) {
         RenderUtils.glColor(glow.getColor().getValue());
      } else if (glow.getColorOutlineMode().checkText2("Synced")) {
         RenderUtils.glColor(Colors.getHudColor(glow.getColorOutlineState().checkText2("Dynamic") ? n : 0L));
      }

      GL11.glDepthMask(false);
      GL11.glDisable(2929);
      GL11.glEnable(10754);
      GL11.glPolygonOffset(1.0F, -2000000.0F);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
   }
}
