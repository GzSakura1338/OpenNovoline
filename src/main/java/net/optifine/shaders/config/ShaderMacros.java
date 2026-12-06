package net.optifine.shaders.config;

import net.minecraft.src.Config;
import net.minecraft.util.Util;

public class ShaderMacros {
   private static String[] textArray;

   public static String[] createTextArray() {
      if (textArray == null) {
         String[] openGlExtensions = Config.getOpenGlExtensions();
         String[] stringArray = new String[openGlExtensions.length];

         for (int i = 0; i < openGlExtensions.length; i++) {
            stringArray[i] = "MC_" + openGlExtensions[i];
         }

         textArray = stringArray;
      }

      return textArray;
   }

   public static String getOs() {
      Util.EnumOS osType = Util.getOSType();
      switch (osType) {
         case WINDOWS:
            return "MC_OS_WINDOWS";
         case OSX:
            return "MC_OS_MAC";
         case LINUX:
            return "MC_OS_LINUX";
         default:
            return "MC_OS_OTHER";
      }
   }

   public static String getVendor() {
      String string = Config.openGlVendor;
      boolean flag = true;
      if (string == null) {
         return "MC_GL_VENDOR_OTHER";
      } else {
         string = string.toLowerCase();
         return string.startsWith("ati")
            ? "MC_GL_VENDOR_ATI"
            : (
               string.startsWith("intel")
                  ? "MC_GL_VENDOR_INTEL"
                  : (string.startsWith("nvidia") ? "MC_GL_VENDOR_NVIDIA" : (string.startsWith("x.org") ? "MC_GL_VENDOR_XORG" : "MC_GL_VENDOR_OTHER"))
            );
      }
   }

   public static String getRenderer() {
      String string = Config.openGlRenderer;
      boolean flag = true;
      if (string == null) {
         return "MC_GL_RENDERER_OTHER";
      } else {
         string = string.toLowerCase();
         return string.startsWith("amd")
            ? "MC_GL_RENDERER_RADEON"
            : (
               string.startsWith("ati")
                  ? "MC_GL_RENDERER_RADEON"
                  : (
                     string.startsWith("radeon")
                        ? "MC_GL_RENDERER_RADEON"
                        : (
                           string.startsWith("gallium")
                              ? "MC_GL_RENDERER_GALLIUM"
                              : (
                                 string.startsWith("intel")
                                    ? "MC_GL_RENDERER_INTEL"
                                    : (
                                       string.startsWith("geforce")
                                          ? "MC_GL_RENDERER_GEFORCE"
                                          : (
                                             string.startsWith("nvidia")
                                                ? "MC_GL_RENDERER_GEFORCE"
                                                : (
                                                   string.startsWith("quadro")
                                                      ? "MC_GL_RENDERER_QUADRO"
                                                      : (
                                                         string.startsWith("nvs")
                                                            ? "MC_GL_RENDERER_QUADRO"
                                                            : (string.startsWith("mesa") ? "MC_GL_RENDERER_MESA" : "MC_GL_RENDERER_OTHER")
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
      }
   }
}
