package net.optifine.shaders.gui;


import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;
import net.optifine.shaders.config.EnumShaderOption;
import org.lwjgl.Sys;

public class GuiShaders extends GuiScreen {
   private static float[] QUALITY_MULTIPLIERS = new float[]{0.5F, 0.70710677F, 1.0F, 1.4142135F, 2.0F};
   private static String[] QUALITY_MULTIPLIER_NAMES = new String[]{"0.5x", "0.7x", "1x", "1.5x", "2x"};
   private static float[] HAND_DEPTH_VALUES = new float[]{0.0625F, 0.125F, 0.25F};
   private static String[] HAND_DEPTH_NAMES = new String[]{"0.5x", "1x", "2x"};
   public static final int EnumOS_OSX = 2;
   public GuiScreen parentGui;
   public static final int EnumOS_UNKNOWN = 0;
   public static final int EnumOS_SOLARIS = 3;
   private GuiSlotShaders shaderList;
   public String screenTitle = "Shaders";
   public static final int EnumOS_WINDOWS = 1;
   public static final int EnumOS_LINUX = 4;
   private boolean saved;
   private int updateTimer = -1;

   public static String toStringValue(float f, float[] fArray, String[] stringArray) {
      int n = getValueIndex(f, fArray);
      return stringArray[n];
   }

   public static String toStringAa(int n) {
      return n == 2 ? "FXAA 2x" : (n == 4 ? "FXAA 4x" : I18n.format("options.off"));
   }

   public static String toStringQuality(float f) {
      return toStringValue(f, QUALITY_MULTIPLIERS, QUALITY_MULTIPLIER_NAMES);
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.shaderList.handleMouseInput();
   }

   public static int getValueIndex(float f, float[] fArray) {
      int n = 0;

      for (boolean flag = true; n < fArray.length; n++) {
         float f2 = fArray[n];
         if (f2 >= f) {
            return n;
         }
      }

      return fArray.length - 1;
   }

   public Minecraft getMc() {
      return this.mc;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton instanceof GuiButtonEnumShaderOption) {
            GuiButtonEnumShaderOption guiButtonEnumShaderOption = (GuiButtonEnumShaderOption)guiButton;
            switch (GuiShaders.SwitchMap1.$SwitchMap$net$optifine$shaders$config$EnumShaderOption[guiButtonEnumShaderOption.getEnumShaderOption().ordinal()]) {
               case 1:
                  Shaders.popEntity();
                  Shaders.uninit();
                  break;
               case 2:
                  Shaders.configNormalMap = false;
                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 3:
                  Shaders.configSpecularMap = false;
                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 4:
                  float f = Shaders.configRenderResMul;
                  float[] fArray = QUALITY_MULTIPLIERS;
                  int n = getValueIndex(f, fArray);
                  if (GuiScreen.isShiftKeyDown()) {
                     if (--n < 0) {
                        n = fArray.length - 1;
                     }
                  } else if (++n >= fArray.length) {
                     n = 0;
                  }

                  Shaders.configRenderResMul = fArray[n];
                  Shaders.uninit();
                  Shaders.scheduleResize();
                  break;
               case 5:
                  float f2 = Shaders.configShadowResMul;
                  float[] fArray2 = QUALITY_MULTIPLIERS;
                  int n2 = getValueIndex(f2, fArray2);
                  if (GuiScreen.isShiftKeyDown()) {
                     if (--n2 < 0) {
                        n2 = fArray2.length - 1;
                     }
                  } else if (++n2 >= fArray2.length) {
                     n2 = 0;
                  }

                  Shaders.configShadowResMul = fArray2[n2];
                  Shaders.uninit();
                  Shaders.needResizeShadow = true;
                  break;
               case 6:
                  float f3 = Shaders.configHandDepthMul;
                  float[] fArray3 = HAND_DEPTH_VALUES;
                  int n3 = getValueIndex(f3, fArray3);
                  if (GuiScreen.isShiftKeyDown()) {
                     if (--n3 < 0) {
                        n3 = fArray3.length - 1;
                     }
                  } else if (++n3 >= fArray3.length) {
                     n3 = 0;
                  }

                  Shaders.configHandDepthMul = fArray3[n3];
                  Shaders.uninit();
                  break;
               case 7:
                  Shaders.configOldHandLight.run();
                  Shaders.uninit();
                  break;
               case 8:
                  Shaders.configOldLighting.run();
                  Shaders.updateBlockLightLevel();
                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 9:
                  Shaders.configTweakBlockDamage = !Shaders.configTweakBlockDamage;
                  break;
               case 10:
                  Shaders.configCloudShadow = !Shaders.configCloudShadow;
                  break;
               case 11:
                  Shaders.configTexMinFilB = (Shaders.configTexMinFilB + 1) % 3;
                  Shaders.configTexMinFilN = Shaders.configTexMinFilS = Shaders.configTexMinFilB;
                  guiButton.displayString = "Tex Min: " + Shaders.texMinFilDesc[Shaders.configTexMinFilB];
                  ShadersTex.updateTextureMinMagFilter();
                  break;
               case 12:
                  Shaders.configTexMagFilN = (Shaders.configTexMagFilN + 1) % 2;
                  guiButton.displayString = "Tex_n Mag: " + Shaders.texMagFilDesc[Shaders.configTexMagFilN];
                  ShadersTex.updateTextureMinMagFilter();
                  break;
               case 13:
                  Shaders.configTexMagFilS = (Shaders.configTexMagFilS + 1) % 2;
                  guiButton.displayString = "Tex_s Mag: " + Shaders.texMagFilDesc[Shaders.configTexMagFilS];
                  ShadersTex.updateTextureMinMagFilter();
                  break;
               case 14:
                  Shaders.configShadowClipFrustrum = !Shaders.configShadowClipFrustrum;
                  guiButton.displayString = "ShadowClipFrustrum: " + toStringOnOff(Shaders.configShadowClipFrustrum);
                  ShadersTex.updateTextureMinMagFilter();
            }

            guiButtonEnumShaderOption.updateButtonText();
         } else {
            switch (guiButton.id) {
               case 201:
                  switch (getOSType()) {
                     case 1:
                        String string = String.format("cmd.exe /C start \"Open file\" \"%s\"", Shaders.file.getAbsolutePath());

                        try {
                           Runtime.getRuntime().exec(string);
                           return;
                        } catch (IOException ioException) {
                           ioException.printStackTrace();
                           break;
                        }
                     case 2:
                        try {
                           Runtime.getRuntime().exec(new String[]{"/usr/bin/open", Shaders.file.getAbsolutePath()});
                           return;
                        } catch (IOException ioException2) {
                           ioException2.printStackTrace();
                        }
                  }

                  boolean flag = false;

                  try {
                     Class clazz = Class.forName("java.awt.Desktop");
                     Class[] clazzArray = new Class[0];
                     Object object = clazz.getMethod("getDesktop", clazzArray).invoke(null);
                     clazzArray = new Class[]{URI.class};
                     clazz.getMethod("browse", clazzArray).invoke(object, new File(this.mc.mcDataDir, "shaderpacks").toURI());
                  } catch (Throwable throwable) {
                     throwable.printStackTrace();
                     flag = true;
                  }

                  if (flag) {
                     Config.handleText("Opening via system class!");
                     Sys.openURL("file://" + Shaders.file.getAbsolutePath());
                  }
                  break;
               case 202:
                  Shaders.storeConfig();
                  this.saved = true;
                  this.mc.displayGuiScreen(this.parentGui);
                  break;
               case 203:
                  GuiShaderOptions guiShaderOptions = new GuiShaderOptions(this, Config.getGameSettings());
                  Config.getMinecraft().displayGuiScreen(guiShaderOptions);
                  break;
               case 210:
                  try {
                     Class clazz2 = Class.forName("java.awt.Desktop");
                     Class[] clazzArray2 = new Class[0];
                     Object object2 = clazz2.getMethod("getDesktop", clazzArray2).invoke(null);
                     clazzArray2 = new Class[]{URI.class};
                     clazz2.getMethod("browse", clazzArray2).invoke(object2, new URI("http://optifine.net/shaderPacks"));
                  } catch (Throwable throwable2) {
                     throwable2.printStackTrace();
                  }
               case 204:
               case 205:
               case 206:
               case 207:
               case 208:
               case 209:
               default:
                  this.shaderList.actionPerformed(guiButton);
            }
         }
      }
   }

   @Override
   public void initGui() {
      this.screenTitle = I18n.format("of.options.shadersTitle");
      if (Shaders.shadersConfig == null) {
         Shaders.loadConfig();
      }

      int n = 120;
      int n2 = 20;
      int n3 = this.width - n - 10;
      int n4 = 30;
      int n5 = 20;
      int n6 = this.width - n - 20;
      this.shaderList = new GuiSlotShaders(this, n6, this.height, n4, this.height - 50, 16);
      this.shaderList.registerScrollButtons(7, 8);
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.ANTIALIASING, n3, n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.NORMAL_MAP, n3, n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.SPECULAR_MAP, n3, 2 * n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.RENDER_RES_MUL, n3, 3 * n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.SHADOW_RES_MUL, n3, 4 * n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.HAND_DEPTH_MUL, n3, 5 * n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.OLD_HAND_LIGHT, n3, 6 * n5 + n4, n, n2));
      this.buttonList.add(new GuiButtonEnumShaderOption(EnumShaderOption.OLD_LIGHTING, n3, 7 * n5 + n4, n, n2));
      int n7 = Math.min(150, n6 / 2 - 10);
      this.buttonList.add(new GuiButton(201, n6 / 4 - n7 / 2, this.height - 25, n7, n2, I18n.format("of.options.shaders.shadersFolder")));
      this.buttonList.add(new GuiButton(202, n6 / 4 * 3 - n7 / 2, this.height - 25, n7, n2, I18n.format("gui.done")));
      this.buttonList.add(new GuiButton(203, n3, this.height - 25, n, n2, I18n.format("of.options.shaders.shaderOptions")));
      this.updateButtons();
   }

   public void updateButtons() {
      boolean flag = Shaders.shaderPackLoaded;
      boolean flag3 = true;

      for (GuiButton guiButton : this.buttonList) {
         if (guiButton.id != 201 && guiButton.id != 202 && guiButton.id != EnumShaderOption.ANTIALIASING.ordinal()) {
            guiButton.enabled = flag;
         }
      }
   }

   public static String toStringOnOff(boolean flag) {
      String string = I18n.format("options.on");
      String string2 = I18n.format("options.off");
      return flag ? string : string2;
   }

   public static String toStringHandDepth(float f) {
      return toStringValue(f, HAND_DEPTH_VALUES, HAND_DEPTH_NAMES);
   }

   @Override
   public void startClosing() {
      super.startClosing();
      if (!this.saved) {
         Shaders.storeConfig();
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.updateTimer--;
   }

   public static int getOSType() {
      String string = System.getProperty("os.name").toLowerCase();
      boolean flag = true;
      return string.contains("win")
         ? 1
         : (
            string.contains("mac")
               ? 2
               : (string.contains("solaris") ? 3 : (string.contains("sunos") ? 3 : (string.contains("linux") ? 4 : (string.contains("unix") ? 4 : 0))))
         );
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.shaderList.drawScreen(n, n2, f);
      if (this.updateTimer <= 0) {
         this.shaderList.updateList();
         this.updateTimer += 20;
      }

      this.drawCenteredString(this.fontRendererObj, this.screenTitle + " ", this.width / 2, 15, 16777215);
      String string = "OpenGL: " + Shaders.glVersionString + ", " + Shaders.glVendorString + ", " + Shaders.glRendererString;
      int n3 = this.fontRendererObj.calculateNumber(string);
      if (n3 < this.width - 5) {
         this.drawCenteredString(this.fontRendererObj, string, this.width / 2, this.height - 40, 8421504);
      } else {
         this.drawString(this.fontRendererObj, string, 5, this.height - 40, 8421504);
      }

      super.drawScreen(n, n2, f);
   }

   public void drawCenteredString(String string, int n, int n2, int n3) {
      this.drawCenteredString(this.fontRendererObj, string, n, n2, n3);
   }

   public GuiShaders(GuiScreen parentGui, GameSettings gameSettings) {
      this.saved = false;
      this.parentGui = parentGui;
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$net$optifine$shaders$config$EnumShaderOption = new int[EnumShaderOption.values().length];

      static {
         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.ANTIALIASING.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.NORMAL_MAP.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SPECULAR_MAP.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.RENDER_RES_MUL.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError4) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADOW_RES_MUL.ordinal()] = 5;
         } catch (NoSuchFieldError noSuchFieldError5) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.HAND_DEPTH_MUL.ordinal()] = 6;
         } catch (NoSuchFieldError noSuchFieldError6) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_HAND_LIGHT.ordinal()] = 7;
         } catch (NoSuchFieldError noSuchFieldError7) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_LIGHTING.ordinal()] = 8;
         } catch (NoSuchFieldError noSuchFieldError8) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TWEAK_BLOCK_DAMAGE.ordinal()] = 9;
         } catch (NoSuchFieldError noSuchFieldError9) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.CLOUD_SHADOW.ordinal()] = 10;
         } catch (NoSuchFieldError noSuchFieldError10) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MIN_FIL_B.ordinal()] = 11;
         } catch (NoSuchFieldError noSuchFieldError11) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MAG_FIL_N.ordinal()] = 12;
         } catch (NoSuchFieldError noSuchFieldError12) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MAG_FIL_S.ordinal()] = 13;
         } catch (NoSuchFieldError noSuchFieldError13) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADOW_CLIP_FRUSTRUM.ordinal()] = 14;
         } catch (NoSuchFieldError noSuchFieldError14) {
         }
      }
   }
}
