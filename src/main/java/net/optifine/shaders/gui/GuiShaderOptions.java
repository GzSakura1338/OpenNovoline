package net.optifine.shaders.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.optifine.gui.GuiScreenOF;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.config.ShaderOption;
import net.optifine.shaders.config.ShaderOptionProfile;
import net.optifine.shaders.config.ShaderOptionScreen;
import net.optifine.util.StrUtils;

public class GuiShaderOptions extends GuiScreenOF {
   private long longValue;
   private boolean changed;
   public String title;
   private GameSettings settings;
   private int intValue = 0;
   private int intValue2 = 0;
   private GuiScreen prevScreen;
   private String screenText;
   private String screenName;

   private void handleNumber(int n, int n2, List list) {
      int n3 = 700;
      if (System.currentTimeMillis() >= this.longValue + n3) {
         int n4 = this.width / 2 - 150;
         int n5 = this.height / 6 - 7;
         if (n2 <= n5 + 98) {
            n5 += 105;
         }

         int n6 = n4 + 150 + 150;
         int n7 = n5 + 84 + 10;
         GuiButton guiButton = GuiScreenOF.createGuiButton(list, n, n2);
         if (guiButton instanceof GuiButtonShaderOption) {
            GuiButtonShaderOption guiButtonShaderOption = (GuiButtonShaderOption)guiButton;
            ShaderOption shaderOption = guiButtonShaderOption.getShaderOption();
            String[] stringArray = this.computeTextArray(shaderOption, n6 - n4);
            if (stringArray == null) {
               return;
            }

            this.drawGradientRect(n4, n5, n6, n7, -536870912, -536870912);

            for (int i = 0; i < stringArray.length; i++) {
               String string = stringArray[i];
               int n8 = 14540253;
               if (string.endsWith("!")) {
                  n8 = 16719904;
               }

               this.fontRendererObj.drawStringWithShadow(string, n4 + 5, n5 + 5 + i * 11, n8);
            }
         }
      }
   }

   private String[] computeTextArray(int n, List<String> list) {
      FontRenderer fontRenderer = Config.getMinecraft().fontRendererObj;
      ArrayList arrayList = new ArrayList();

      for (String string : list) {
         if (string != null && !string.isEmpty()) {
            for (Object object : fontRenderer.listFormattedStringToWidth(string, n)) {
               arrayList.add((String)object);
            }
         }
      }

      return (String[])arrayList.toArray(new String[arrayList.size()]);
   }

   private void updateAllButtons() {
      for (GuiButton guiButton : this.buttonList) {
         if (guiButton instanceof GuiButtonShaderOption) {
            GuiButtonShaderOption guiButtonShaderOption = (GuiButtonShaderOption)guiButton;
            ShaderOption shaderOption = guiButtonShaderOption.getShaderOption();
            if (shaderOption instanceof ShaderOptionProfile) {
               ShaderOptionProfile shaderOptionProfile = (ShaderOptionProfile)shaderOption;
               shaderOptionProfile.updateProfile();
            }

            guiButtonShaderOption.displayString = this.getButtonText(shaderOption, guiButtonShaderOption.getButtonWidth());
         }
      }
   }

   private String[] computeTextArray(String string) {
      if (string.length() <= 0) {
         return new String[0];
      } else {
         string = StrUtils.removePrefix(string, "//");
         String[] stringArray = string.split("\\. ");

         for (int i = 0; i < stringArray.length; i++) {
            stringArray[i] = "- " + stringArray[i].trim();
            stringArray[i] = StrUtils.removeSuffix(stringArray[i], ".");
         }

         return stringArray;
      }
   }

   private String[] computeTextArray(ShaderOption shaderOption, int n) {
      if (shaderOption instanceof ShaderOptionProfile) {
         return null;
      } else {
         String nameText = shaderOption.getNameText();
         String string2 = Config.normalize(shaderOption.getDescriptionText()).trim();
         String[] stringArray = this.computeTextArray(string2);
         String string = null;
         if (!nameText.equals(shaderOption.getName()) && this.settings.advancedItemTooltips) {
            string = "§8" + I18n.format("of.general.id") + ": " + shaderOption.getName();
         }

         String string4 = null;
         if (shaderOption.getPaths() != null && this.settings.advancedItemTooltips) {
            string4 = "§8" + I18n.format("of.general.from") + ": " + Config.arrayToString((Object[])shaderOption.getPaths());
         }

         String string5 = null;
         if (shaderOption.getValueDefault() != null && this.settings.advancedItemTooltips) {
            String string6 = shaderOption.isEnabled() ? shaderOption.getValueText(shaderOption.getValueDefault()) : I18n.format("of.general.ambiguous");
            string5 = "§8" + I18n.format("generator.default") + ": " + string6;
         }

         ArrayList arrayList = new ArrayList();
         arrayList.add(nameText);
         arrayList.addAll(Arrays.asList(stringArray));
         if (string != null) {
            arrayList.add(string);
         }

         if (string4 != null) {
            arrayList.add(string4);
         }

         if (string5 != null) {
            arrayList.add(string5);
         }

         return this.computeTextArray(n, arrayList);
      }
   }

   @Override
   public void startClosing() {
      super.startClosing();
      boolean flag = false;
      if (this.changed) {
         Shaders.saveShaderPackOptions();
         this.changed = false;
         Shaders.uninit();
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      if (this.screenText != null) {
         this.drawCenteredString(this.fontRendererObj, this.screenText, this.width / 2, 15, 16777215);
      } else {
         this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 15, 16777215);
      }

      super.drawScreen(n, n2, f);
      if (Math.abs(n - this.intValue) <= 5 && Math.abs(n2 - this.intValue2) <= 5) {
         this.handleNumber(n, n2, this.buttonList);
      } else {
         this.intValue = n;
         this.intValue2 = n2;
         this.longValue = System.currentTimeMillis();
      }
   }

   public GuiShaderOptions(GuiScreen prevScreen, GameSettings settings, String string) {
      this(prevScreen, settings);
      boolean flag = false;
      this.screenName = string;
      if (string != null) {
         this.screenText = Shaders.translate("screen." + string, string);
      }
   }

   private String getButtonText(ShaderOption shaderOption, int n) {
      String nameText = shaderOption.getNameText();
      if (shaderOption instanceof ShaderOptionScreen) {
         return nameText + "...";
      } else {
         FontRenderer fontRenderer = Config.getMinecraft().fontRendererObj;
         int n2 = fontRenderer.calculateNumber(": " + I18n.format("options.off")) + 5;

         while (fontRenderer.calculateNumber(nameText) + n2 >= n && !nameText.isEmpty()) {
            nameText = nameText.substring(0, nameText.length() - 1);
         }

         String string = shaderOption.isChanged() ? shaderOption.getValueColor(shaderOption.getValue()) : "";
         String string3 = shaderOption.getValueText(shaderOption.getValue());
         return nameText + ": " + string + string3;
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id < 200 && guiButton instanceof GuiButtonShaderOption) {
            GuiButtonShaderOption guiButtonShaderOption = (GuiButtonShaderOption)guiButton;
            ShaderOption shaderOption = guiButtonShaderOption.getShaderOption();
            if (shaderOption instanceof ShaderOptionScreen) {
               String name = shaderOption.getName();
               GuiShaderOptions guiShaderOptions = new GuiShaderOptions(this, this.settings, name);
               this.mc.displayGuiScreen(guiShaderOptions);
               return;
            }

            if (GuiScreen.isShiftKeyDown()) {
               shaderOption.resetValue();
            } else {
               shaderOption.nextValue();
            }

            this.updateAllButtons();
            this.changed = true;
         }

         if (guiButton.id == 201) {
            ShaderOption[] shaderOptionArray = Shaders.getChangedOptions(Shaders.shaderPackOptions);

            for (ShaderOption shaderOption2 : shaderOptionArray) {
               shaderOption2.resetValue();
               this.changed = true;
            }

            this.updateAllButtons();
         }

         if (guiButton.id == 200) {
            if (this.changed) {
               Shaders.saveShaderPackOptions();
               this.changed = false;
               Shaders.uninit();
            }

            this.mc.displayGuiScreen(this.prevScreen);
         }
      }
   }

   @Override
   public void initGui() {
      this.title = I18n.format("of.options.shaderOptionsTitle");
      int n = 100;
      int n2 = 30;
      int n3 = 20;
      int n4 = 120;
      int n5 = 20;
      int n6 = 2;
      ShaderOption[] shaderOptionArray = Shaders.getShaderPackOptions(this.screenName);
      if (shaderOptionArray != null) {
         if (shaderOptionArray.length > 18) {
            n6 = shaderOptionArray.length / 9 + 1;
         }

         for (int i = 0; i < shaderOptionArray.length; i++) {
            ShaderOption shaderOption = shaderOptionArray[i];
            if (shaderOption != null && shaderOption.isVisible()) {
               int n7 = i % n6;
               int n8 = i / n6;
               int n9 = Math.min(this.width / n6, 200);
               int n10 = (this.width - n9 * n6) / 2;
               int n11 = n7 * n9 + 5 + n10;
               int n12 = n2 + n8 * n3;
               int n13 = n9 - 10;
               String string = this.getButtonText(shaderOption, n13);
               GuiButtonShaderOption guiButtonShaderOption = new GuiButtonShaderOption(n + i, n11, n12, n13, n5, shaderOption, string);
               guiButtonShaderOption.enabled = shaderOption.isEnabled();
               this.buttonList.add(guiButtonShaderOption);
            }
         }
      }

      this.buttonList.add(new GuiButton(201, this.width / 2 - n4 - 20, this.height / 6 + 168 + 11, n4, n5, I18n.format("controls.reset")));
      this.buttonList.add(new GuiButton(200, this.width / 2 + 20, this.height / 6 + 168 + 11, n4, n5, I18n.format("gui.done")));
   }

   @Override
   public void actionPerformedRightClick(GuiButton guiButton) {
      if (guiButton instanceof GuiButtonShaderOption) {
         GuiButtonShaderOption guiButtonShaderOption = (GuiButtonShaderOption)guiButton;
         ShaderOption shaderOption = guiButtonShaderOption.getShaderOption();
         if (GuiScreen.isShiftKeyDown()) {
            shaderOption.resetValue();
         } else {
            shaderOption.prevValue();
         }

         this.updateAllButtons();
         this.changed = true;
      }
   }

   public GuiShaderOptions(GuiScreen prevScreen, GameSettings settings) {
      this.longValue = 0L;
      this.screenName = null;
      this.screenText = null;
      this.changed = false;
      this.title = "Shader Options";
      this.prevScreen = prevScreen;
      this.settings = settings;
   }
}
