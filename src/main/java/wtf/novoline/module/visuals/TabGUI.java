package wtf.novoline.module.visuals;

import wtf.novoline.event.KeyPressEvent;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.visuals.tabgui.TabGuiCategory;
import wtf.novoline.module.visuals.tabgui.TabGuiModule;
import wtf.novoline.module.visuals.tabgui.TabGuiModuleList;
import wtf.novoline.module.visuals.tabgui.TabGuiSetting;
import wtf.novoline.event.GuiScreenAction;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.event.BlurMaskRenderEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;

public class TabGUI extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("blur")
   private BooleanValue blur;
   public List<TabGuiCategory> categories;
   private Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
   private int dragOffsetY;
   private int selectedSetting;
   @ConfigKey("alpha")
   private IntegerValue alpha;
   @ConfigKey("hide-on-debug")
   private BooleanValue hideOnDebug;
   private int selectedOption;
   private int selectedModule;
   private boolean dragging;
   @ConfigKey("font-size")
   private IntegerValue fontSize;
   private int selectedCategory;
   private int halfScreenHeight = (int)(this.screenSize.getHeight() / 2.0);
   @ConfigKey("padding")
   private IntegerValue padding;
   @ConfigKey("smoothness")
   private IntegerValue smoothness;
   @ConfigKey("height")
   private IntegerValue height;

   public int getSelectedCategory() {
      return this.selectedCategory;
   }

   public int getSelectedModule() {
      return this.selectedModule;
   }

   private boolean isInside(int n, int n2) {
      return n >= 0 && n < this.getWidth() && n2 >= this.getY() && n2 < this.getY() + 6 * this.getRowHeight();
   }

   public int getY() {
      return this.height.getValue();
   }

   @EventTarget
   public void onBlurMaskRender(BlurMaskRenderEvent blurMaskRenderEvent) {
      if (!this.categories.isEmpty() && this.isShownWithF3(this.hideOnDebug.getValue()) && this.blur.getValue()) {
         double d = GuiScaleUtil.getInverseScale(true);
         float f = 0.0F;
         float f2 = this.getY();
         float width = this.getWidth();
         float f4 = this.getY() + 6 * this.getRowHeight();
         this.drawRect(f, f2, width, f4, Colors.BLACK.getColor());
         GL11.glScaled(1.0 / d, 1.0 / d, 1.0 / d);
      }
   }

   public int getSelectedSetting() {
      return this.selectedSetting;
   }

   public void drawString(String string, double d, double d2, int n) {
      HUD module = Modules.HUD.getModule();
      module.drawStringWithShadow(this.fontSize.getValue(), string, d, d2, n);
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (!this.categories.isEmpty() && this.isShownWithF3(this.hideOnDebug.getValue())) {
         GL11.glPushMatrix();
         GuiScaleUtil.getInverseScale(true);
         float f = 0.0F;
         float f2 = this.getY();
         float width = this.getWidth();
         float f4 = 6 * this.getRowHeight();
         this.drawBackground(f, f2, width, f4);
         this.categories.forEach(TabGuiCategory::run);
         GL11.glPopMatrix();
      }
   }

   @EventTarget
   public void onKeyPress(KeyPressEvent keyPressEvent) {
      int keyCode = keyPressEvent.getKeyCode();
      TabGuiCategory tabGuiCategory = this.getTabGuiCategory();
      boolean enabled = ((TabGuiCategory)Objects.requireNonNull(tabGuiCategory)).isEnabled();
      TabGuiModule tabGuiModule = tabGuiCategory.getTabGuiModule();
      boolean flag3 = tabGuiModule.isEnabled3();
      TabGuiModuleList tabGuiModuleList = tabGuiModule.getTabGuiModuleList();
      boolean flag = false;
      ModuleSetting moduleSetting;
      if (tabGuiModuleList != null) {
         moduleSetting = tabGuiModuleList.getModuleSetting();
      } else {
         moduleSetting = null;
      }

      switch (keyCode) {
         case 28:
            if (enabled) {
               if (flag3) {
                  if (((ModuleSetting)Objects.requireNonNull(moduleSetting)).getSettingType() == SettingType.CHECKBOX) {
                     moduleSetting.getBooleanValue().run();
                  } else {
                     TabGuiSetting tabGuiSetting = tabGuiModuleList.getTabGuiSetting();
                     switch (moduleSetting.getSettingType()) {
                        case COMBOBOX:
                           moduleSetting.setMode(tabGuiSetting.getText());
                           break;
                        case SELECTBOX:
                           if (moduleSetting.getList().contains(tabGuiSetting.getText())) {
                              moduleSetting.getList().remove(tabGuiSetting.getText());
                           } else {
                              moduleSetting.getList().add(tabGuiSetting.getText());
                           }
                     }
                  }
               } else {
                  tabGuiModule.getModule().toggle();
               }
            }
            break;
         case 200:
            if (!enabled) {
               if (this.selectedCategory == 0) {
                  this.selectedCategory = this.categories.size() - 1;
               } else {
                  this.selectedCategory--;
               }
            } else if (!flag3) {
               if (this.selectedModule == 0) {
                  this.selectedModule = tabGuiCategory.getList().size() - 1;
               } else {
                  this.selectedModule--;
               }
            } else if (!((TabGuiModuleList)Objects.requireNonNull(tabGuiModuleList)).isEnabled2()) {
               if (this.selectedSetting == 0) {
                  this.selectedSetting = tabGuiModule.getList().size() - 1;
               } else {
                  this.selectedSetting--;
               }
            } else if (((ModuleSetting)Objects.requireNonNull(moduleSetting)).getSettingType() == SettingType.SLIDER) {
               moduleSetting.setNumberValue(moduleSetting.getSnappedValue() + moduleSetting.getIncrement());
            } else if (this.selectedOption == 0) {
               this.selectedOption = tabGuiModuleList.getList().size() - 1;
            } else {
               this.selectedOption--;
            }
            break;
         case 203:
            if (tabGuiCategory.isEnabled()) {
               if (tabGuiModule.isEnabled3()) {
                  if (((TabGuiModuleList)Objects.requireNonNull(tabGuiModuleList)).isEnabled2()) {
                     this.selectedOption = 0;
                     tabGuiModuleList.setState(false);
                  } else {
                     this.selectedSetting = 0;
                     tabGuiModule.setState(false);
                  }
               } else {
                  this.selectedModule = 0;
                  tabGuiCategory.setState(false);
               }
            }
            break;
         case 205:
            if (!enabled) {
               this.selectedModule = 0;
               tabGuiCategory.setState(true);
            } else if (!flag3 && !tabGuiModule.isEmpty()) {
               this.selectedSetting = 0;
               tabGuiModule.setState(true);
            } else if (!((TabGuiModuleList)Objects.requireNonNull(tabGuiModuleList)).isEnabled2()
               && (
                  moduleSetting.getSettingType() == SettingType.SELECTBOX
                     || moduleSetting.getSettingType() == SettingType.COMBOBOX
                     || moduleSetting.getSettingType() == SettingType.SLIDER
               )) {
               tabGuiModuleList.setState(true);
            }
            break;
         case 208:
            if (!enabled) {
               if (this.selectedCategory == this.categories.size() - 1) {
                  this.selectedCategory = 0;
               } else {
                  this.selectedCategory++;
               }
            } else if (!flag3) {
               if (this.selectedModule == tabGuiCategory.getList().size() - 1) {
                  this.selectedModule = 0;
               } else {
                  this.selectedModule++;
               }
            } else if (!((TabGuiModuleList)Objects.requireNonNull(tabGuiModuleList)).isEnabled2()) {
               if (this.selectedSetting == tabGuiModule.getList().size() - 1) {
                  this.selectedSetting = 0;
               } else {
                  this.selectedSetting++;
               }
            } else if (moduleSetting.getSettingType() == SettingType.SLIDER) {
               moduleSetting.setNumberValue(moduleSetting.getSnappedValue() - moduleSetting.getIncrement());
            } else if (this.selectedOption == tabGuiModuleList.getList().size() - 1) {
               this.selectedOption = 0;
            } else {
               this.selectedOption++;
            }
      }
   }

   @Override
   public void onEnable() {
      ModuleCategory[] moduleCategoryArray = ModuleCategory.values();
      boolean flag = false;

      for (ModuleCategory moduleCategory : moduleCategoryArray) {
         this.categories.add(new TabGuiCategory(this, moduleCategory));
      }
   }

   public int getSelectedOption() {
      return this.selectedOption;
   }

   public int getPadding() {
      return this.padding.getValue();
   }

   private @Nullable TabGuiCategory getTabGuiCategory() {
      return (TabGuiCategory)this.categories.stream().filter(TabGuiCategory::isEnabled2).findFirst().orElse(null);
   }

   public int getStringWidth(String string) {
      HUD module = Modules.HUD.getModule();
      return module.getStringWidth(this.fontSize.getValue(), string);
   }

   @Override
   public void onDisable() {
      this.categories.clear();
   }

   private boolean isShownWithF3(boolean flag) {
      return !flag || !this.minecraft.gameSettings.showDebugInfo;
   }

   public void drawRect(float f, float f2, float f3, float f4, int n) {
      RenderUtils.drawRect(f, f2, f3, f4, n);
   }

   public int getRowHeight() {
      HUD module = Modules.HUD.getModule();
      return module.getFontHeight(this.fontSize.getValue()) + 1 + this.padding.getValue();
   }

   public int getWidth() {
      return this.getStringWidth("Movement") + 15;
   }

   public int getRowHeight(int n) {
      HUD module = Modules.HUD.getModule();
      return module.getFontHeight(n) + 1 + this.padding.getValue();
   }

   @EventTarget
   public void onGuiScreen(GuiScreenEvent guiScreenEvent) {
      if (guiScreenEvent.getGuiScreen() instanceof GuiChat && this.isShownWithF3(this.hideOnDebug.getValue())) {
         int n = GuiScaleUtil.scaleXInt(guiScreenEvent.getNumber2());
         int n2 = GuiScaleUtil.scaleYInt(guiScreenEvent.getNumber3());
         int n3 = this.getY();
         if (guiScreenEvent.getAction() == GuiScreenAction.CLICK) {
            if (this.isInside(n, n2) && guiScreenEvent.getNumber() == 0) {
               this.dragOffsetY = n3 - n2;
               this.dragging = true;
            }
         } else if (guiScreenEvent.getAction() == GuiScreenAction.RENDER) {
            if (this.dragging) {
               this.height.setValue(MathHelper.clamp_int(this.dragOffsetY + n2, this.height.getMin(), this.height.getMax()));
            }

            if (this.isInside(n, n2)) {
               GL11.glPushMatrix();
               GuiScaleUtil.getInverseScale(true);
               RenderUtils.drawBorderedRect(
                  0.0F,
                  (float)this.getY(),
                  (float)this.getWidth(),
                  (float)(this.getY() + 6 * this.getRowHeight()),
                  2.5F,
                  Colors.WHITE.getColor(),
                  Colors.rgba(0, 0, 0, 100)
               );
               GL11.glPopMatrix();
            }
         } else if (guiScreenEvent.getAction() == GuiScreenAction.RELEASE && guiScreenEvent.getNumber() == 0) {
            this.dragging = false;
         }
      }
   }

   public List<TabGuiCategory> getCategories() {
      return this.categories;
   }

   public TabGUI(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.categories = new ObjectArrayList<>();
      this.selectedCategory = 0;
      this.selectedModule = 0;
      this.selectedSetting = 0;
      this.selectedOption = 0;
      this.fontSize = IntegerValue.createIntegerValue(18).minimum(15).maximum(30);
      this.padding = IntegerValue.createIntegerValue(1).minimum(1).maximum(9);
      this.alpha = IntegerValue.createIntegerValue(120).minimum(100).maximum(200);
      this.height = IntegerValue.createIntegerValue(2).minimum(2).maximum(this.halfScreenHeight);
      this.blur = BooleanValue.createBooleanValue(false);
      this.smoothness = IntegerValue.createIntegerValue(2).minimum(0).maximum(16);
      this.hideOnDebug = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("TG_FONT_SIZE", "Font Size", SettingType.SLIDER, this, this.fontSize, 1.0));
      ModuleSettings.register(new ModuleSetting("TG_PADDING", "Padding", SettingType.SLIDER, this, this.padding, 1.0));
      ModuleSettings.register(new ModuleSetting("TG_ALPHA", "Alpha", SettingType.SLIDER, this, this.alpha, 5.0));
      ModuleSettings.register(new ModuleSetting("TG_SMOOTHNESS", "Smoothness", SettingType.SLIDER, this, this.smoothness, 1.0));
      ModuleSettings.register(new ModuleSetting("TG_BLUR", "Blur", SettingType.CHECKBOX, this, this.blur));
      ModuleSettings.register(new ModuleSetting("TG_HIDE_ON_DEBUG", "F3 Hide", SettingType.CHECKBOX, this, this.hideOnDebug));
   }

   public void drawBackground(float f, float f2, float f3, float f4) {
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(f, f2, f3, f4, 0.0, this.smoothness.getValue().intValue(), new Color(0, 0, 0, this.alpha.getValue()), true);
   }
}
