package wtf.novoline.module.setting;

import wtf.novoline.gui.WelcomeScreen;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.Timer;
import wtf.novoline.Novoline;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.font.SfRegular17;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.font.SfRegular12;
import wtf.novoline.font.SfRegular16;
import wtf.novoline.event.EventBus;
import java.awt.Color;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.lwjgl.input.Keyboard;
import wtf.novoline.module.Module;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.NumberValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.LongValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.KeybindValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.module.visuals.ClickGUI;

public class ModuleSetting {
   private NumberValue numberValue;
   private boolean dropdownOpen;
   private Consumer<String> buttonAction;
   private int y;
   private ColorComponent colorComponent;
   private float saturationSlider;
   private Timer timer;
   private double increment;
   private boolean dragging;
   private Set<ColorComponent> colorComponents;
   private int controlRight;
   private ColorValue colorValue;
   private boolean focused;
   private final Timer timer2;
   private final Timer timer3;
   private BooleanValue booleanValue;
   private MultiSelectValue<String> multiSelectValue;
   private String label;
   private boolean flag4;
   private Supplier<Boolean> visibleWhen;
   private StringValue modeValue;
   private List<ModuleSetting> subSettings;
   private final String name;
   private int intValue3;
   private float hueSlider;
   private long longValue;
   private Consumer<String> consumer2;
   private final String id;
   private final DecimalFormat decimalFormat;
   private final SettingType settingType;
   private KeybindValue keybindValue;
   private final Module module;
   private int yOffset;
   private boolean rainbow;
   private final double sliderWidth;
   private float brightnessSlider;
   private int x;
   private String suffix;
   private Stopwatch stopwatch = new Stopwatch();
   private StringValue textValue;
   private GuiScreen screenToOpen;

   public void mouseReleased(int n, int n2, int n3) {
      this.dragging = false;
   }

   public String getId() {
      return this.id;
   }

   public double getIncrement() {
      return this.increment;
   }

   private boolean isInsideControl(int n, int n2) {
      switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.settingType.ordinal()]) {
         case 2:
         case 3:
         case 6:
         case 7:
            return n >= this.controlRight - 70 && n <= this.controlRight && n2 >= this.y - 2 && n2 <= this.y + 8;
         case 4:
            return n >= this.controlRight - 10 && n <= this.controlRight && n2 >= this.y - 2 && n2 <= this.y + 8;
         case 5:
            return n >= this.controlRight - 70 && n <= this.controlRight - 70 + 70.0 && n2 >= this.y + 2 && n2 <= this.y + 8;
         default:
            return false;
      }
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, NumberValue<?, ?> numberValue, double increment) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.numberValue = numberValue;
      this.increment = increment;
      this.suffix = "";
   }

   public void draw(int n, int n2) {
      try {
         int textColor = Modules.CLICKGUI.<ClickGUI>getModule().getTextColor();
         switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.settingType.ordinal()]) {
            case 1:
               break;
            case 2:
               boolean flag3 = this.isInsideControl(n, n2);
               int n4 = flag3 ? textColor : 1677721600;
               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 70), (float)(this.y - 2), (float)this.controlRight, (float)(this.y + 8), 1.0F, n4, -13684945
               );
               SfRegular16.FONT.drawCenteredString((CharSequence)this.modeValue.getValue(), (float)(this.controlRight - 35), (float)this.y, -1, false);
               if (this.dropdownOpen) {
                  List list = this.modeValue.getList();
                  RenderUtils.drawBorderedRect(
                     (float)(this.controlRight - 70),
                     (float)(this.y + 10),
                     (float)this.controlRight,
                     (float)(this.y + 10 + list.size() * 11),
                     1.0F,
                     1677721600,
                     -13684945
                  );

                  for (String string : (Iterable<String>) (list)) {
                     SfRegular16.FONT
                        .drawCenteredString(
                           string,
                           (float)(this.controlRight - 35),
                           (float)(this.y + 13 + list.indexOf(string) * 11),
                           this.getMode().equalsIgnoreCase(string) ? textColor : -1,
                           false
                        );
                  }
               }
               break;
            case 3:
               boolean flag = this.isInsideControl(n, n2);
               int n5 = flag ? textColor : 1677721600;
               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 70), (float)(this.y - 2), (float)this.controlRight, (float)(this.y + 8), 1.0F, n5, -13684945
               );
               if (this.multiSelectValue.isEmpty()) {
                  SfRegular16.FONT.drawCenteredString("...", (float)(this.controlRight - 35), (float)this.y, -1, false);
               } else {
                  SfRegular16.FONT
                     .drawCenteredString(
                        (CharSequence)(this.multiSelectValue.size() > 1
                           ? (String)this.multiSelectValue.getValue().get(0) + "..."
                           : (CharSequence)this.multiSelectValue.getValue().get(0)),
                        (float)(this.controlRight - 35),
                        (float)this.y,
                        -1,
                        false
                     );
               }

               if (this.dropdownOpen) {
                  List acceptableValues = this.multiSelectValue.getAcceptableValues();
                  RenderUtils.drawBorderedRect(
                     (float)(this.controlRight - 70),
                     (float)(this.y + 10),
                     (float)this.controlRight,
                     (float)(this.y + 10 + acceptableValues.size() * 11),
                     1.0F,
                     1677721600,
                     -13684945
                  );

                  for (String string2 : (Iterable<String>) (acceptableValues)) {
                     SfRegular16.FONT
                        .drawCenteredString(
                           string2,
                           (float)(this.controlRight - 35),
                           (float)(this.y + 13 + acceptableValues.indexOf(string2) * 11),
                           this.multiSelectValue.contains(string2) ? textColor : -1,
                           false
                        );
                  }
               }
               break;
            case 4:
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 10), (float)(this.y - 2), (float)this.controlRight, (float)(this.y + 8), 1.0F, 1677721600, -13684945
               );
               if (this.booleanValue.getValue()) {
                  RenderUtils.drawCheckMark((double)(this.controlRight - 8), (double)(this.y + 2), 2, textColor);
               }

               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               break;
            case 5:
               double d = (((Number)this.numberValue.getValue()).doubleValue() - this.numberValue.getMin().doubleValue())
                  / (this.numberValue.getMax().doubleValue() - this.numberValue.getMin().doubleValue());
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 70), (float)(this.y + 2), (float)this.controlRight, (float)(this.y + 4), 1.0F, 1677721600, -13684945
               );
               RenderUtils.drawRect(
                  (float)(this.controlRight - 70),
                  (float)(this.y + 2),
                  (float)((int)(this.controlRight - 70 + d * 70.0)),
                  (float)(this.y + 4),
                  textColor
               );
               RenderUtils.drawFilledCircleF((float)((int)(this.controlRight - 70 + d * 70.0)), (float)(this.y + 3), 2.0F, -1);
               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               SfRegular12.FONT.drawCenteredString(this.getValue() + "", (float)(this.controlRight - 70 + 70.0 * d), (float)(this.y - 5), -1, false);
               if (this.dragging) {
                  double d2 = this.numberValue.getMax().doubleValue() - this.numberValue.getMin().doubleValue();
                  double d3 = this.numberValue.getMin().doubleValue() + MathHelper.clamp_double((n - (this.controlRight - 70)) / 70.0, 0.0, 1.0) * d2;
                  double d4 = MathHelper.clamp(d3, this.getIncrement());
                  this.setClampedValue(d4);
                  EventBus.post(new SettingChangeEvent(this.module, this.getId(), this.numberValue));
               }
               break;
            case 6:
               String string3 = this.textValue.getValue();
               if (this.focused && Keyboard.isKeyDown(14) && this.timer2.hasElapsed(100L) && string3.length() >= 1) {
                  this.textValue.setValue(string3.substring(0, string3.length() - 1));
                  this.timer2.reset();
               }

               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 70),
                  (float)(this.y - 2),
                  (float)this.controlRight,
                  (float)(this.y + 8),
                  1.0F,
                  this.isFocused() ? textColor : 1677721600,
                  -13684945
               );
               if (string3.isEmpty()) {
                  if (this.isFocused() && this.timer3.hasElapsed(500L)) {
                     SfRegular16.FONT.drawString("|", (float)(this.controlRight - 68), (float)(this.y - 0.5), 1694498815);
                     if (this.timer3.hasElapsed(1000L)) {
                        this.timer3.reset();
                     }
                  }

                  SfRegular16.FONT.drawString(this.label, (float)(this.controlRight - 65), (float)this.y, 1694498815);
               }

               if (SfRegular16.FONT.getStringWidth(string3) > 65) {
                  SfRegular16.FONT
                     .drawString(SfRegular16.FONT.trimToWidth(string3, 60, true), (float)(this.controlRight - 68), (float)this.y, -1);
               } else {
                  SfRegular16.FONT.drawString(string3, (float)(this.controlRight - 68), (float)this.y, -1);
               }
               break;
            case 7:
               SfRegular17.FONT.drawString(this.name, (float)this.x, (float)this.y, -1);
               RenderUtils.drawBorderedRect(
                  (float)(this.controlRight - 70),
                  (float)(this.y - 2),
                  (float)this.controlRight,
                  (float)(this.y + 8),
                  1.0F,
                  this.isFocused() ? textColor : 1677721600,
                  -13684945
               );
               Integer integer = this.colorValue.getValue();
               int n6 = integer >> 16 & 0xFF;
               int n7 = integer >> 8 & 0xFF;
               int n8 = integer & 0xFF;
               float[] fArray = Color.RGBtoHSB(n6, n7, n8, new float[3]);
               if (this.rainbow) {
                  this.hueSlider = (this.hueSlider + 0.35F) % 70.0F;
               } else if (this.dragging) {
                  double d5 = MathHelper.clamp_double(n - this.controlRight + 70, 0.35, 70.0);
                  float f = (float)(d5 / 70.0);
                  switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$ColorComponent[this.colorComponent.ordinal()]) {
                     case 1:
                        this.hueSlider = (int)d5;
                        this.colorValue.setValue(Color.getHSBColor(f, fArray[1], fArray[2]).getRGB());
                        break;
                     case 2:
                        this.saturationSlider = (int)d5;
                        this.colorValue.setValue(Color.getHSBColor(fArray[0], f, fArray[2]).getRGB());
                        break;
                     case 3:
                        this.brightnessSlider = (int)d5;
                        this.colorValue.setValue(Color.getHSBColor(fArray[0], fArray[1], f).getRGB());
                  }
               }

               switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$ColorComponent[this.colorComponent.ordinal()]) {
                  case 1:
                     int n9 = 70;

                     for (int i = 0; i < n9; i++) {
                        RenderUtils.drawRect(
                           (float)(this.controlRight - 70 + i),
                           (float)(this.y - 2),
                           (float)(this.controlRight - 69 + i),
                           (float)(this.y + 8),
                           Color.getHSBColor((float)i / n9, fArray[1], fArray[2]).getRGB()
                        );
                     }

                     RenderUtils.drawRect(
                        this.controlRight - 70 + this.hueSlider,
                        (float)(this.y - 2),
                        this.controlRight - 69 + this.hueSlider,
                        (float)(this.y + 8),
                        -16777216
                     );
                     return;
                  case 2:
                     int n10 = 70;

                     for (int j = 0; j < n10; j++) {
                        RenderUtils.drawRect(
                           (float)(this.controlRight - 70 + j),
                           (float)(this.y - 2),
                           (float)(this.controlRight - 69 + j),
                           (float)(this.y + 8),
                           Color.getHSBColor(fArray[0], (float)j / n10, fArray[2]).getRGB()
                        );
                     }

                     RenderUtils.drawRect(
                        this.controlRight - 70 + this.saturationSlider,
                        (float)(this.y - 2),
                        this.controlRight - 69 + this.saturationSlider,
                        (float)(this.y + 8),
                        -16777216
                     );
                     return;
                  case 3:
                     int n11 = 70;

                     for (int k = 0; k < n11; k++) {
                        RenderUtils.drawRect(
                           (float)(this.controlRight - 70 + k),
                           (float)(this.y - 2),
                           (float)(this.controlRight - 69 + k),
                           (float)(this.y + 8),
                           Color.getHSBColor(fArray[0], fArray[1], (float)k / n11).getRGB()
                        );
                     }

                     RenderUtils.drawRect(
                        this.controlRight - 70 + this.brightnessSlider,
                        (float)(this.y - 2),
                        this.controlRight - 69 + this.brightnessSlider,
                        (float)(this.y + 8),
                        -16777216
                     );
                     return;
                  default:
                     return;
               }
            default:
               throw new IllegalStateException("Unexpected value: " + this.settingType);
         }
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public void setTextString(String string) {
      this.textValue.setValue(string);
   }

   public String getMode() {
      return this.modeValue.getValue();
   }

   public Supplier<Boolean> getVisibleWhen() {
      return this.visibleWhen;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, GuiScreen screenToOpen, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.screenToOpen = screenToOpen;
      this.visibleWhen = visibleWhen;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, NumberValue<?, ?> numberValue, double increment, String suffix, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.numberValue = numberValue;
      this.increment = increment;
      this.visibleWhen = visibleWhen;
      this.suffix = suffix;
   }

   public StringValue getModeValue() {
      return this.modeValue;
   }

   public ColorComponent getColorComponent() {
      return this.colorComponent;
   }

   public double getSnappedValue() {
      return Math.round(((Number)this.numberValue.getValue()).doubleValue() / this.increment) * this.increment;
   }

   public void setColorComponent(ColorComponent colorComponent) {
      this.colorComponent = colorComponent;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.visibleWhen = visibleWhen;
   }

   public boolean mouseClicked(int n, int n2, int n3) {
      if (n3 == 0) {
         switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.settingType.ordinal()]) {
            case 2:
               if (!this.isHovered(n, n2) && this.dropdownOpen && n >= this.controlRight - 70 && n <= this.controlRight) {
                  for (int i = 0; i < this.modeValue.getList().size(); i++) {
                     int n4 = this.y + 10 + i * 11;
                     if (n2 >= n4 && n2 <= n4 + 11) {
                        this.modeValue.setValue((String)this.modeValue.getList().get(i));
                        this.dropdownOpen = false;
                        EventBus.post(new SettingChangeEvent(this.module, this.getId(), this.modeValue));
                        return true;
                     }
                  }
               }
               break;
            case 3:
               if (!this.isHovered(n, n2) && this.dropdownOpen && n >= this.controlRight - 70 && n <= this.controlRight) {
                  List acceptableValues = this.multiSelectValue.getAcceptableValues();

                  for (int j = 0; j < acceptableValues.size(); j++) {
                     int n5 = this.y + 10 + j * 11;
                     if (n2 >= n5 && n2 <= n5 + 11) {
                        String string = (String)acceptableValues.get(j);
                        if (this.multiSelectValue.contains(string)) {
                           this.multiSelectValue.remove(string);
                        } else {
                           this.multiSelectValue.add(string);
                        }

                        EventBus.post(new SettingChangeEvent(this.module, this.getId(), this.multiSelectValue));
                        return true;
                     }
                  }
               }
               break;
            case 4:
               if (this.isInsideControl(n, n2)) {
                  this.booleanValue.run();
                  EventBus.post(new SettingChangeEvent(this.module, this.getId(), this.getName(), this.booleanValue));
               }
               break;
            case 5:
               if (this.isInsideControl(n, n2)) {
                  this.dragging = true;
               }
               break;
            case 6:
               if (this.isInsideControl(n, n2)) {
                  this.focused = !this.focused;
               } else if (this.focused) {
                  this.focused = false;
               }
               break;
            case 7:
               if (this.isInsideControl(n, n2)) {
                  this.dragging = true;
               }
         }
      } else if (n3 == 1 && this.settingType == SettingType.COLOR_PICKER && this.isInsideControl(n, n2)) {
         ColorComponent[] colorComponentArray = ColorComponent.values();
         int n6 = (Arrays.binarySearch(colorComponentArray, this.colorComponent) + 1) % colorComponentArray.length;
         if (this.colorComponents == null) {
            this.colorComponent = colorComponentArray[n6];
         } else if (!this.colorComponents.isEmpty()) {
            for (int k = 0; k < colorComponentArray.length - 1; k++) {
               ColorComponent colorComponent = colorComponentArray[(n6 + k) % colorComponentArray.length];
               if (!this.colorComponents.contains(colorComponent)) {
                  this.colorComponent = colorComponentArray[(k + n6) % colorComponentArray.length];
               }
            }
         }
      }

      return false;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, ColorValue colorValue, @Nullable EnumSet<ColorComponent> set) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.colorValue = colorValue;
      this.colorComponents = set;
      float[] fArray = colorValue.toHsb();
      this.hueSlider = fArray[0] * 70.0F;
      this.saturationSlider = fArray[1] * 70.0F;
      this.brightnessSlider = fArray[2] * 70.0F;
   }

   public void keyTyped(char c, int n) {
      if (this.settingType == SettingType.TEXTBOX) {
         if (this.focused) {
            if (n == 1) {
               this.focused = false;
            } else if (n != 14
               && n != 157
               && n != 29
               && n != 54
               && n != 42
               && n != 15
               && n != 58
               && n != 211
               && n != 199
               && n != 210
               && n != 200
               && n != 208
               && n != 205
               && n != 203
               && n != 56
               && n != 184
               && n != 197
               && n != 70
               && n != 207
               && n != 201
               && n != 209
               && n != 221
               && n != 59
               && n != 60
               && n != 61
               && n != 62
               && n != 63
               && n != 64
               && n != 65
               && n != 66
               && n != 67
               && n != 68
               && n != 87
               && n != 88) {
               this.textValue.computeStringValue(c);
            }
         }
      } else if (n == 1 && (this.settingType == SettingType.SELECTBOX || this.settingType == SettingType.COMBOBOX) && this.dropdownOpen) {
         this.dropdownOpen = false;
      }
   }

   public GuiScreen getScreenToOpen() {
      return this.screenToOpen;
   }

   public int getSnappedInt() {
      return (int)this.getSnappedValue();
   }

   public ModuleSetting(String id, String name, Module module, BooleanValue booleanValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = SettingType.SEPARATOR;
      this.module = module;
      this.booleanValue = booleanValue;
      this.visibleWhen = visibleWhen;
   }

   public void setMode(String string) {
      this.modeValue.setValue(string);
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, String text, StringValue textValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.label = text;
      this.textValue = textValue;
   }

   public BooleanValue getBooleanValue() {
      return this.booleanValue;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, StringValue modeValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.modeValue = modeValue;
   }

   public float[] getHsbFromColorValue() {
      return this.colorValue.toHsb();
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, Integer integer, @Nullable EnumSet<ColorComponent> set) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.colorValue = ColorValue.createColorValue(integer);
      this.colorComponents = set;
   }

   public void setYOffset(int n) {
      this.yOffset = n;
   }

   public void setColorRgb(int n) {
      this.colorValue.setValue(n);
   }

   public float getBrightnessSlider() {
      return this.brightnessSlider;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, NumberValue<?, ?> numberValue, double increment, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.numberValue = numberValue;
      this.increment = increment;
      this.visibleWhen = visibleWhen;
      this.suffix = "";
   }

   public boolean isRainbow() {
      return this.rainbow;
   }

   public Consumer<String> getButtonAction() {
      return this.buttonAction;
   }

   public void setDropdownOpen(boolean flag) {
      this.dropdownOpen = flag;
   }

   public void setFocused(boolean flag) {
      this.focused = flag;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, List<String> list, List<String> list3) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.multiSelectValue = MultiSelectValue.<String>of(list).withAcceptableValues(list3);
   }

   public float getSaturationSlider() {
      return this.saturationSlider;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, String text, StringValue textValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.label = text;
      this.textValue = textValue;
      this.visibleWhen = visibleWhen;
   }

   public Color getColor() {
      return this.colorValue.getColor();
   }

   public boolean isVisibleInPanel() {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      return this.y <= welcomeScreen.getPanelY() + welcomeScreen.getPanelHeight() - 10 && this.y >= welcomeScreen.getPanelY() + 23;
   }

   public ModuleSetting(String id, String name, Module module, BooleanValue booleanValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = SettingType.SEPARATOR;
      this.module = module;
      this.booleanValue = booleanValue;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, NumberValue<?, ?> numberValue, double increment, String suffix) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.numberValue = numberValue;
      this.increment = increment;
      this.suffix = suffix;
   }

   public List<ModuleSetting> getSubSettings() {
      return this.subSettings;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, BooleanValue booleanValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.booleanValue = booleanValue;
   }

   public float getSnappedFloat() {
      return (float)this.getSnappedValue();
   }

   public ColorValue getColorValue() {
      return this.colorValue;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, Consumer<String> buttonAction, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.buttonAction = buttonAction;
      this.visibleWhen = visibleWhen;
   }

   public Object getValue() {
      switch (ModuleSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.settingType.ordinal()]) {
         case 2:
            return this.modeValue;
         case 3:
            return this.multiSelectValue;
         case 4:
            return this.booleanValue;
         case 5:
            return this.decimalFormat.format(this.getSnappedValue());
         default:
            return null;
      }
   }

   public SettingType getSettingType() {
      return this.settingType;
   }

   public void setBrightnessSlider(float f) {
      this.brightnessSlider = f;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, MultiSelectValue<String> multiSelectValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.multiSelectValue = multiSelectValue;
      this.visibleWhen = visibleWhen;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, StringValue modeValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.modeValue = modeValue;
      this.visibleWhen = visibleWhen;
   }

   public void setDragging(boolean flag) {
      this.dragging = flag;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, BooleanValue booleanValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.booleanValue = booleanValue;
      this.visibleWhen = visibleWhen;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, List<ModuleSetting> subSettings, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.subSettings = subSettings;
      this.visibleWhen = visibleWhen;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, List<ModuleSetting> subSettings) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.subSettings = subSettings;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, boolean flag) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.booleanValue = BooleanValue.createBooleanValue(flag);
   }

   public String getName() {
      return this.name;
   }

   public Stopwatch getStopwatch() {
      return this.stopwatch;
   }

   public NumberValue getNumberValue() {
      return this.numberValue;
   }

   public Consumer<String> getConsumer() {
      return this.consumer2;
   }

   public void setBoolean(boolean flag) {
      this.booleanValue.setValue(flag);
   }

   public StringValue getModeValue2() {
      return this.modeValue;
   }

   public void setNumberValue(Number number) {
      if (this.numberValue instanceof IntegerValue) {
         this.numberValue.setValue((int)number.intValue());
      } else if (this.numberValue instanceof DoubleValue) {
         this.numberValue.setValue((double)number.doubleValue());
      } else if (this.numberValue instanceof FloatValue) {
         this.numberValue.setValue((float)number.floatValue());
      } else if (this.numberValue instanceof LongValue) {
         this.numberValue.setValue((long)number.longValue());
      }
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, Consumer<String> buttonAction) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.buttonAction = buttonAction;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, MultiSelectValue<String> multiSelectValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.multiSelectValue = multiSelectValue;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
   }

   public String getTextString() {
      return this.textValue.getValue();
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, KeybindValue keybindValue) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.keybindValue = keybindValue;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, GuiScreen screenToOpen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.screenToOpen = screenToOpen;
   }

   public boolean isEnabled2() {
      return this.flag4;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, String text, String string) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.label = text;
      this.textValue = StringValue.createStringValue(string);
   }

   public int getColorRgb() {
      return this.colorValue.getValue();
   }

   public ModuleSetting(String id, String name, SettingType settingType, Module module, KeybindValue keybindValue, Supplier<Boolean> visibleWhen) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.keybindValue = keybindValue;
      this.visibleWhen = visibleWhen;
   }

   public void setHueSlider(float f) {
      this.hueSlider = f;
   }

   public ModuleSetting(
      String id, String name, SettingType settingType, Module module, ColorValue colorValue, @Nullable EnumSet<ColorComponent> enumSet, Supplier<Boolean> visibleWhen
   ) {
      this.x = 0;
      this.y = 0;
      this.yOffset = 30;
      this.controlRight = 5;
      this.dropdownOpen = false;
      this.sliderWidth = 70.0;
      this.timer2 = new Timer();
      this.timer3 = new Timer();
      this.colorComponent = ColorComponent.HUE;
      this.timer = new Timer();
      this.decimalFormat = new DecimalFormat("#.#");
      this.decimalFormat.setRoundingMode(RoundingMode.CEILING);
      this.id = id;
      this.name = name;
      this.settingType = settingType;
      this.module = module;
      this.colorValue = colorValue;
      this.colorComponents = enumSet;
      if (enumSet != null) {
         if (enumSet.contains(ColorComponent.HUE)) {
            if (enumSet.contains(ColorComponent.BRIGHTNESS)) {
               this.colorComponent = ColorComponent.SATURATION;
            } else {
               this.colorComponent = ColorComponent.BRIGHTNESS;
            }
         } else {
            this.colorComponent = ColorComponent.HUE;
         }
      } else {
         this.colorComponent = ColorComponent.HUE;
      }

      float[] fArray = colorValue.toHsb();
      this.hueSlider = fArray[0] * 70.0F;
      this.saturationSlider = fArray[1] * 70.0F;
      this.brightnessSlider = fArray[2] * 70.0F;
      this.visibleWhen = visibleWhen;
   }

   public int getYOffset() {
      return this.yOffset;
   }

   public boolean isDropdownOpen() {
      return this.dropdownOpen;
   }

   public boolean isFocused() {
      return this.focused;
   }

   public StringValue getTextValue() {
      return this.textValue;
   }

   public List<String> getList() {
      return this.multiSelectValue.getValue();
   }

   public Module getModule() {
      return this.module;
   }

   public int getY() {
      return this.y;
   }

   public void setClampedValue(double d) {
      this.setNumberValue(MathHelper.clamp_double(d, this.numberValue.getMin().doubleValue(), this.numberValue.getMax().doubleValue()));
   }

   public void updatePosition() {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      this.x = welcomeScreen.getPanelX() + 168;
      this.y = welcomeScreen.getPanelY()
         + this.yOffset
         + ((List)ModuleSettings.of(this.module)
                  .stream()
                  .filter(moduleSetting -> moduleSetting.getVisibleWhen() != null ? (Boolean)moduleSetting.getVisibleWhen().get() : true)
                  .collect(Collectors.toList()))
               .indexOf(this)
            * 25;
      this.controlRight = welcomeScreen.getPanelX() + 45 + 105 + welcomeScreen.getPanelWidth() - 18;
   }

   private boolean isHovered(int n, int n2) {
      if (!this.isInsideControl(n, n2)) {
         return false;
      } else {
         if (this.dropdownOpen == !this.dropdownOpen) {
            ModuleSettings.all()
               .stream()
               .filter(moduleSetting -> (moduleSetting.settingType == SettingType.COMBOBOX || moduleSetting.settingType == SettingType.SELECTBOX) && !moduleSetting.id.equals(this.id))
               .forEach(moduleSetting2 -> moduleSetting2.dropdownOpen = false);
         }

         return true;
      }
   }

   public long getSnappedLong() {
      return (long)this.getSnappedValue();
   }

   public MultiSelectValue<String> getMultiSelectValue() {
      return this.multiSelectValue;
   }

   public float getHueSlider() {
      return this.hueSlider;
   }

   public KeybindValue getKeybindValue() {
      return this.keybindValue;
   }

   public Set<ColorComponent> getColorComponents() {
      return this.colorComponents;
   }

   public void setSaturationSlider(float f) {
      this.saturationSlider = f;
   }

   public void setState4(boolean flag) {
      this.flag4 = flag;
   }

   public Boolean getBoolean() {
      return this.booleanValue.getValue();
   }

   public float[] getColorHsb() {
      Integer integer = this.colorValue.getValue();
      return integer == null ? Color.RGBtoHSB(0, 0, 0, new float[3]) : Color.RGBtoHSB(integer & 0xFF, integer >> 8 & 0xFF, integer >> 16 & 0xFF, new float[3]);
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$wtf$novoline$module$setting$SettingType = new int[SettingType.values().length];
      public static final int[] $SwitchMap$wtf$novoline$module$setting$ColorComponent;

      static {
         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.BINDABLE.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.COMBOBOX.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.SELECTBOX.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.CHECKBOX.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError4) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.SLIDER.ordinal()] = 5;
         } catch (NoSuchFieldError noSuchFieldError5) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.TEXTBOX.ordinal()] = 6;
         } catch (NoSuchFieldError noSuchFieldError6) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.COLOR_PICKER.ordinal()] = 7;
         } catch (NoSuchFieldError noSuchFieldError7) {
         }

         $SwitchMap$wtf$novoline$module$setting$ColorComponent = new int[ColorComponent.values().length];

         try {
            $SwitchMap$wtf$novoline$module$setting$ColorComponent[ColorComponent.HUE.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError8) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$ColorComponent[ColorComponent.SATURATION.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError9) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$ColorComponent[ColorComponent.BRIGHTNESS.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError10) {
         }
      }
   }
}
