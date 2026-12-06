package net.optifine.shaders.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.config.EnumShaderOption;

public class GuiButtonEnumShaderOption extends GuiButton {
   private EnumShaderOption enumShaderOption;

   public GuiButtonEnumShaderOption(EnumShaderOption enumShaderOption, int doubleValue2, int doubleValue, int intValue, int yPosition) {
      super(enumShaderOption.ordinal(), doubleValue2, doubleValue, intValue, yPosition, getButtonText(enumShaderOption));
      this.enumShaderOption = enumShaderOption;
   }

   public void updateButtonText() {
      this.displayString = getButtonText(this.enumShaderOption);
   }

   public EnumShaderOption getEnumShaderOption() {
      return this.enumShaderOption;
   }

   private static String getButtonText(EnumShaderOption enumShaderOption) {
      String string = I18n.format(enumShaderOption.getResourceKey()) + ": ";
      switch (GuiButtonEnumShaderOption.SwitchMap1.$SwitchMap$net$optifine$shaders$config$EnumShaderOption[enumShaderOption.ordinal()]) {
         case 1:
            return string + GuiShaders.toStringAa(Shaders.configAntialiasingLevel);
         case 2:
            return string + GuiShaders.toStringOnOff(Shaders.configNormalMap);
         case 3:
            return string + GuiShaders.toStringOnOff(Shaders.configSpecularMap);
         case 4:
            return string + GuiShaders.toStringQuality(Shaders.configRenderResMul);
         case 5:
            return string + GuiShaders.toStringQuality(Shaders.configShadowResMul);
         case 6:
            return string + GuiShaders.toStringHandDepth(Shaders.configHandDepthMul);
         case 7:
            return string + GuiShaders.toStringOnOff(Shaders.configCloudShadow);
         case 8:
            return string + Shaders.configOldHandLight.getUserValue();
         case 9:
            return string + Shaders.configOldLighting.getUserValue();
         case 10:
            return string + GuiShaders.toStringOnOff(Shaders.configShadowClipFrustrum);
         case 11:
            return string + GuiShaders.toStringOnOff(Shaders.configTweakBlockDamage);
         default:
            return string + Shaders.getEnumShaderOption(enumShaderOption);
      }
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
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.CLOUD_SHADOW.ordinal()] = 7;
         } catch (NoSuchFieldError noSuchFieldError7) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_HAND_LIGHT.ordinal()] = 8;
         } catch (NoSuchFieldError noSuchFieldError8) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_LIGHTING.ordinal()] = 9;
         } catch (NoSuchFieldError noSuchFieldError9) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADOW_CLIP_FRUSTRUM.ordinal()] = 10;
         } catch (NoSuchFieldError noSuchFieldError10) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TWEAK_BLOCK_DAMAGE.ordinal()] = 11;
         } catch (NoSuchFieldError noSuchFieldError11) {
         }
      }
   }
}
