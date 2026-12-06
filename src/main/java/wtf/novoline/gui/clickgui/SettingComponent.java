package wtf.novoline.gui.clickgui;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.event.EventBus;
import wtf.novoline.event.KeybindChangeEvent;
import wtf.novoline.event.SettingChangeEvent;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.module.Modules;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.BlurUtil;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class SettingComponent {
   private boolean typing;
   private double doubleValue;
   private double doubleValue2;
   private Timer labelScrollTimer = new Timer();
   private float hue;
   private float alpha;
   private boolean draggingAlpha;
   private boolean draggingHue;
   private Timer backspaceTimer;
   private boolean flag4;
   private float y;
   private int height = 20;
   private float checkboxFade2;
   private ModuleButton moduleButton;
   private Color color = Color.WHITE;
   private double doubleValue3;
   private boolean draggingSlider;
   public boolean flag6;
   private float checkboxKnobOffset;
   private boolean labelScrollingBack;
   private boolean dropdownOpen;
   private double labelScroll;
   private ModuleSetting setting;
   private boolean binding;
   private float checkboxFade;

   public void drawCheckbox(ClickGUI clickGUI, int n) {
      HUD module = Modules.HUD.getModule();
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)(this.moduleButton.getPanel().getX() + 80.0),
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 6.5,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 75) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 4; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 80.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 60.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      double opacity = clickGUI.getOpacity();
      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRoundedRectWithOutline(
            (double)((float)(this.moduleButton.getPanel().getX() + 86.0)),
            (double)(this.y + 3.0F),
            35.0,
            13.0,
            6.0,
            2.0F,
            new Color(45, 45, 45).getRGB(),
            new Color(40, 40, 40).getRGB()
         );
      } else {
         MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
            .draw(
               (float)(this.moduleButton.getPanel().getX() + 86.0),
               this.y + 3.0F,
               35.0,
               13.0,
               12.0,
               1.5,
               new Color(0, 0, 0, (int)(200.0 * opacity)),
               true
            );
      }

      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawPoint(
            this.moduleButton.getPanel().getX() + 92.5 + this.checkboxKnobOffset,
            this.y + 9.5,
            11.0 * clickGUI.getAppliedDpiScale(),
            RenderUtils.interpolateColor(new Color(55, 55, 55), new Color(n), this.checkboxFade)
         );
      } else {
         RenderUtils.drawPoint(
            this.moduleButton.getPanel().getX() + 92.5 + this.checkboxKnobOffset,
            this.y + 9.5,
            11.0 * clickGUI.getAppliedDpiScale(),
            RenderUtils.interpolateColor(new Color(0, 0, 0, (int)(200.0 * opacity)), new Color(n), this.checkboxFade)
         );
      }

      this.checkboxKnobOffset = (float)(this.checkboxKnobOffset + ((this.setting.getBoolean() ? 22 : 0) - this.checkboxKnobOffset) * 0.1);
      if (this.setting.getBoolean()) {
         if (this.checkboxFade < 1.0F || this.checkboxFade2 < 1.0F) {
            this.checkboxFade = (float)Math.min(1.0, this.checkboxFade + 0.05);
            this.checkboxFade2 = (float)Math.min(1.0, this.checkboxFade2 + 0.05);
         }
      } else if (this.checkboxFade > 0.0F || this.checkboxFade2 > 0.0F) {
         this.checkboxFade = (float)Math.max(0.0, this.checkboxFade - 0.05);
         this.checkboxFade2 = (float)Math.max(0.0, this.checkboxFade2 - 0.05);
      }
   }

   public boolean isTyping() {
      return this.typing;
   }

   public boolean isBinding() {
      return this.binding;
   }

   public void drawSelectBox(ClickGUI clickGUI, int n, int n2, int n3) {
      HUD module = Modules.HUD.getModule();
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)(this.moduleButton.getPanel().getX() + 95.0),
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 6.0F,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 100) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 3; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 90.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 40.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      RenderUtils.drawChevron(
         this.moduleButton.getPanel().getX() + 117.0,
         this.y + 8.5,
         2.5F,
         -1,
         6.0,
         this.dropdownOpen ? 90.0 - this.setting.getStopwatch().progress(100L, 90.0) : this.setting.getStopwatch().progress(100L, 90.0)
      );
      if (this.dropdownOpen) {
         float f = this.y + 20.0F;
         float f2 = this.y + 20.0F + this.setting.getMultiSelectValue().getAcceptableValues().size() * 15;
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)f,
               this.moduleButton.getPanel().getX() + 130.0,
               (double)f2,
               new Color(40, 40, 40).getRGB()
            );
            RenderUtils.drawRoundedRectF(
               (float)(this.moduleButton.getPanel().getX() + 6.0), f, 113.0F, f2 - f, 5.0F, new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)f,
               this.moduleButton.getPanel().getX() + 130.0,
               (double)f2,
               new Color(0, 0, 0, (int)(120.0 * clickGUI.getOpacity())).getRGB()
            );
         }

         for (int j = 0; j < this.setting.getMultiSelectValue().getAcceptableValues().size(); j++) {
            double d = this.y + 20.0F + j * 15;
            String string = (String)this.setting.getMultiSelectValue().getAcceptableValues().get(j);
            if (clickGUI.getDropdownDesign().checkText2("Basic")) {
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(25),
                     ".",
                     this.moduleButton.getPanel().getX() + 12.0,
                     d - 0.5,
                     this.setting.getMultiSelectValue().getValue().contains(string) ? Colors.darker(n3, 1.0) : new Color(120, 120, 120).getRGB(),
                     true
                  );
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(18),
                     string,
                     this.moduleButton.getPanel().getX() + 18.0,
                     d + 5.0,
                     this.setting.getMultiSelectValue().getValue().contains(string) ? Colors.darker(n3, 1.0) : new Color(120, 120, 120).getRGB(),
                     true
                  );
            } else {
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(25),
                     ".",
                     this.moduleButton.getPanel().getX() + 12.0,
                     d - 0.5,
                     this.setting.getMultiSelectValue().getValue().contains(string) ? Colors.darker(n3, 1.0) : new Color(160, 160, 160).getRGB(),
                     true
                  );
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(18),
                     string,
                     this.moduleButton.getPanel().getX() + 18.0,
                     d + 5.0,
                     this.setting.getMultiSelectValue().getValue().contains(string) ? Colors.darker(n3, 1.0) : new Color(160, 160, 160).getRGB(),
                     true
                  );
            }
         }
      }
   }

   public void setBinding(boolean flag) {
      this.binding = flag;
   }

   public void setTyping(boolean flag) {
      this.typing = flag;
   }

   public void drawTextBox(ClickGUI clickGUI, int n, int n2) {
      HUD module = Modules.HUD.getModule();
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)(this.moduleButton.getPanel().getX() + 60.0),
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 5.0F,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 55) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 3; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 60.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 45.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      boolean flag = n >= this.moduleButton.getPanel().getX() + 55.0
         && n <= this.moduleButton.getPanel().getX() + 112.0
         && n2 >= this.y + 2.0F
         && n2 <= this.y + 15.0F;
      RenderUtils.drawRect(
         this.moduleButton.getPanel().getX() + 65.0,
         (double)(this.y + 2.0F),
         this.moduleButton.getPanel().getX() + 122.0,
         (double)(this.y + 15.0F),
         !flag && !this.typing ? new Color(45, 45, 45).getRGB() : new Color(50, 50, 50).getRGB()
      );
      RenderUtils.drawRect(
         this.moduleButton.getPanel().getX() + 66.0,
         (double)(this.y + 3.0F),
         this.moduleButton.getPanel().getX() + 121.0,
         (double)(this.y + 14.0F),
         new Color(44, 44, 44).getRGB()
      );
      String textString = this.setting.getTextString();
      SfMediumFont.FAMILY
         .ofSize(18)
         .drawString(
            SfMediumFont.FAMILY.ofSize(18).trimToWidth(textString, 45, true),
            this.moduleButton.getPanel().getX() + 68.0,
            this.y + 6.0F,
            -1,
            true
         );
      if (this.typing && Keyboard.isKeyDown(14) && this.backspaceTimer.hasElapsed(200L) && textString.length() >= 1) {
         this.setting.getTextValue().setValue(textString.substring(0, textString.length() - 1));
         this.backspaceTimer.reset();
      }
   }

   public void keyTyped(char c, int n) {
      if (this.setting.getSettingType() == SettingType.TEXTBOX) {
         if (this.typing) {
            if (n == 1 || n == 28) {
               this.typing = false;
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
               this.setting.getTextValue().computeStringValue(c);
            }
         }
      } else if (this.setting.getSettingType() == SettingType.BINDABLE && this.binding) {
         Module module = this.moduleButton.getModule();
         if (n == 1) {
            if (this.setting.getId().equals("MODULE_BIND")) {
               ((ModuleSetting)ModuleSettings.of(module).get(0)).getKeybindValue().setValue(KeyboardKeybind.of(0));
               EventBus.post(
                  new KeybindChangeEvent(
                     ((ModuleSetting)ModuleSettings.of(module).get(0)).getModule(),
                     0,
                     Keyboard.getKeyName(((ModuleSetting)ModuleSettings.of(module).get(0)).getKeybindValue().getValue().getKey())
                  )
               );
            } else {
               this.setting.getKeybindValue().setValue(KeyboardKeybind.of(0));
            }
         } else if (this.setting.getId().equals("MODULE_BIND")) {
            ((ModuleSetting)ModuleSettings.of(module).get(0)).getKeybindValue().setValue(KeyboardKeybind.of(n));
            EventBus.post(
               new KeybindChangeEvent(
                  ((ModuleSetting)ModuleSettings.of(module).get(0)).getModule(),
                  n,
                  Keyboard.getKeyName(((ModuleSetting)ModuleSettings.of(module).get(0)).getKeybindValue().getValue().getKey())
               )
            );
         } else {
            this.setting.getKeybindValue().setValue(KeyboardKeybind.of(n));
         }

         this.binding = false;
         this.flag6 = true;
      }
   }

   public void clickSlider(int n, int n2, int n3) {
      double d = this.moduleButton.getPanel().getX()
         + 110.0
         - (
            this.moduleButton.getPanel().getX()
               + 5.0
               + Math.min(45, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()))
               + 5.0
         );
      double d2 = this.moduleButton.getPanel().getX() + 120.0 - d;
      if (n >= d2 && n <= d2 + d && n2 >= this.y + 6.0F && n2 <= this.y + 11.0F && n3 == 0) {
         this.draggingSlider = true;
      }
   }

   public void drawColorPicker(ClickGUI clickGUI, int n, int n2) {
      HUD module = Modules.HUD.getModule();
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)(this.moduleButton.getPanel().getX() + 95.0),
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 6.0F,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 90) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 3; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 100.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 50.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      RenderUtils.drawPoint(
         this.moduleButton.getPanel().getX() + 115.0,
         this.y + 10.0F,
         14.0 * clickGUI.getAppliedDpiScale(),
         this.setting.getColor().darker().darker().getRGB()
      );
      RenderUtils.drawPoint(
         this.moduleButton.getPanel().getX() + 115.0, this.y + 10.0F, 12.0 * clickGUI.getAppliedDpiScale(), this.setting.getColorRgb()
      );
      if (this.dropdownOpen) {
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)(this.y + 20.0F),
               this.moduleButton.getPanel().getX() + 125.0,
               (double)(this.y + 20.0F + 83.0F),
               new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)(this.y + 20.0F),
               this.moduleButton.getPanel().getX() + 125.0,
               (double)(this.y + 20.0F + 83.0F),
               new Color(0, 0, 0, (int)(60.0 * clickGUI.getOpacity())).getRGB()
            );
         }

         double d = this.moduleButton.getPanel().getX() + 2.0;
         double d2 = this.y + 21.0F;
         double d3 = 81.0;
         Color color = this.setting.getColorValue().getColor();
         Color color3 = new Color(color.getRed(), color.getGreen(), color.getBlue(), 255);
         RenderUtils.drawRect(d - 1.0, d2 - 1.0, d + d3 + 20.0, d2 + d3 + 1.0, new Color(45, 45, 45).getRGB());
         GL11.glPushMatrix();
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);

         for (int j = 0; j < d3; j++) {
            GL11.glBegin(7);
            float[] fArray = Color.RGBtoHSB(color3.getRed(), color3.getGreen(), color3.getBlue(), new float[3]);
            int n3 = Color.HSBtoRGB(fArray[0], 0.0F, 1.0F - j / 81.0F);
            int n4 = Color.HSBtoRGB(fArray[0], 1.0F, 1.0F - j / 81.0F);
            RenderUtils.glColor(n3);
            GL11.glVertex2d(d, d2 + j);
            GL11.glVertex2d(d, d2 + j + 1.0);
            RenderUtils.glColor(n4);
            GL11.glVertex2d(d + d3, d2 + j + 1.0);
            GL11.glVertex2d(d + d3, d2 + j);
            GL11.glEnd();
         }

         GlStateManager.enableTexture2D();
         GL11.glPopMatrix();

         for (int k = 0; k < d3; k++) {
            int n5 = Color.HSBtoRGB(k / 81.0F, 1.0F, 1.0F);
            RenderUtils.drawRect(d + d3 + 2.0, d2 + k, d + d3 + 10.0, d2 + k + 1.0, n5);
         }

         for (int l = 0; l < 3; l++) {
            for (int m = 0; m < d3 / 3.0; m++) {
               Color color4;
               if (l % 2 == 0) {
                  if (m % 2 == 0) {
                     color4 = new Color(255, 255, 255);
                  } else {
                     color4 = new Color(210, 210, 210);
                  }
               } else if (m % 2 == 0) {
                  color4 = new Color(210, 210, 210);
               } else {
                  color4 = new Color(255, 255, 255);
               }

               RenderUtils.drawRect(
                  d + d3 + 11.0 + 3 * l, d2 + 3 * m, d + d3 + 11.0 + 3 * l + 3.0, d2 + 3 * m + 3.0, color4.getRGB()
               );
            }
         }

         for (int index = 0; index < d3; index++) {
            RenderUtils.drawRect(
               d + d3 + 11.0,
               d2 + index,
               d + d3 + 20.0,
               d2 + index + 1.0,
               new Color(color3.getRed(), color3.getGreen(), color3.getBlue(), 255 - (int)(index / 81.0F * 255.0F)).getRGB()
            );
         }

         RenderUtils.drawRect(
            d + d3 + 22.0,
            d2,
            d + d3 + 30.0,
            d2 + 40.0,
            new Color(color3.getRed(), color3.getGreen(), color3.getBlue(), this.setting.getColorValue().getAlpha()).getRGB()
         );
         RenderUtils.drawRect(d + d3 + 22.0, d2 + 41.0, d + d3 + 30.0, d2 + 81.0, this.color.getRGB());
         if (this.draggingHue) {
            double d4 = 79.0;
            double d5 = MathHelper.clamp_double((n2 - (this.y + 22.0F)) / d4, 0.0, 1.0) * 1.0;
            this.hue = (float)d5;
            float[] fArray2 = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
            int n6 = Color.HSBtoRGB(this.hue, fArray2[1], fArray2[2]);
            Color color5 = new Color(n6);
            this.setting
               .setColorRgb(
                  new Color(color5.getRed(), color5.getGreen(), color5.getBlue(), this.setting.getColorValue().getColor().getAlpha()).getRGB()
               );
         } else if (this.draggingAlpha) {
            double d6 = 79.0;
            double d7 = MathHelper.clamp_double((n2 - (this.y + 22.0F)) / d6, 0.0, 1.0) * 1.0;
            this.alpha = (float)d7;
            Color color6 = this.setting.getColor();
            int n7 = Math.max(4, 255 - MathHelper.clamp_int((int)(this.alpha * 255.0F), 0, 255));
            this.setting.setColorRgb(new Color(color6.getRed(), color6.getGreen(), color6.getBlue(), n7).getRGB());
         } else if (this.flag4) {
            double d8 = MathHelper.clamp_double((n - d) / d3, 0.0, 1.0);
            double d9 = MathHelper.clamp_double((n2 - d2) / d3, 0.0, 1.0);
            this.doubleValue = MathHelper.clamp_double(d8, 0.04, 0.95);
            this.doubleValue2 = MathHelper.clamp_double(d9, 0.04, 0.95);
            Color color7 = this.setting.getColor();
            float[] fArray3 = Color.RGBtoHSB(color7.getRed(), color7.getGreen(), color7.getBlue(), new float[3]);
            int rgb = Color.getHSBColor(fArray3[0], (float)this.doubleValue, 1.0F - (float)this.doubleValue2).getRGB();
            Color color8 = new Color(rgb);
            this.setting.setColorRgb(new Color(color8.getRed(), color8.getGreen(), color8.getBlue(), color7.getAlpha()).getRGB());
         }

         if (this.draggingHue || this.draggingAlpha || this.flag4) {
            EventBus.post(new SettingChangeEvent(this.moduleButton.getModule(), this.setting.getId()));
         }

         RenderUtils.drawOutlinedCircle(
            this.moduleButton.getPanel().getX() + 2.0 + this.doubleValue * 81.0,
            this.y + 21.0F + this.doubleValue2 * 81.0,
            1.0,
            1.0F,
            new Color(255, 255, 255, 255).getRGB(),
            new Color(255, 255, 255, 150).getRGB()
         );
         RenderUtils.drawRect(
            d + d3 + 3.0,
            MathHelper.clamp_double(d2 + this.hue * 81.0F, 0.0, d2 + 80.0),
            d + d3 + 9.0,
            MathHelper.clamp_double(d2 + this.hue * 81.0F + 1.0, 0.0, d2 + 81.0),
            new Color(20, 20, 20).getRGB()
         );
         RenderUtils.drawRect(
            d + d3 + 12.0,
            MathHelper.clamp_double(d2 + this.alpha * 81.0F, 0.0, d2 + 80.0),
            d + d3 + 19.0,
            MathHelper.clamp_double(d2 + this.alpha * 81.0F + 1.0, 0.0, d2 + 81.0),
            new Color(20, 20, 20).getRGB()
         );
      }
   }

   public void clickCheckbox(int n, int n2, int n3) {
      if (n >= this.moduleButton.getPanel().getX() + 95.0
         && n <= this.moduleButton.getPanel().getX() + 120.0
         && n2 >= this.y + 3.0F
         && n2 <= this.y + 17.0F
         && n3 == 0) {
         this.setting.getBooleanValue().setValue(!this.setting.getBoolean());
         EventBus.post(
            new SettingChangeEvent(this.moduleButton.getModule(), this.setting.getId(), this.setting.getName(), this.setting.getBooleanValue())
         );
      }
   }

   public int getHeight() {
      return this.height;
   }

   public void clickColorPicker(int n, int n2, int n3) {
      if (n >= this.moduleButton.getPanel().getX()
         && n <= this.moduleButton.getPanel().getX() + 125.0
         && n2 >= this.y
         && n2 <= this.y + 20.0F
         && n3 == 0) {
         this.dropdownOpen = !this.dropdownOpen;
         if (this.dropdownOpen) {
            this.height = 103;
         } else {
            this.height = 20;
         }

         this.color = this.setting.getColorValue().getColor();
      }

      if (this.dropdownOpen) {
         if (n >= this.moduleButton.getPanel().getX() + 1.0
            && n <= this.moduleButton.getPanel().getX() + 82.0
            && n2 >= this.y + 21.0F
            && n2 <= this.y + 21.0F + 81.0F) {
            this.flag4 = true;
         } else if (n >= this.moduleButton.getPanel().getX() + 85.0
            && n <= this.moduleButton.getPanel().getX() + 93.0
            && n2 >= this.y + 21.0F
            && n2 <= this.y + 21.0F + 81.0F) {
            this.draggingHue = true;
         } else if (n >= this.moduleButton.getPanel().getX() + 94.0
            && n <= this.moduleButton.getPanel().getX() + 103.0
            && n2 >= this.y + 21.0F
            && n2 <= this.y + 21.0F + 81.0F) {
            this.draggingAlpha = true;
         } else if (n >= this.moduleButton.getPanel().getX() + 104.0
            && n <= this.moduleButton.getPanel().getX() + 113.0
            && n2 >= this.y + 61.0F
            && n2 <= this.y + 101.0F) {
            this.setting.setColorRgb(this.color.getRGB());
            Color color = this.setting.getColorValue().getColor();
            this.alpha = 1.0F - color.getAlpha() / 255.0F;
            float[] fArray = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
            this.hue = fArray[0];
            this.doubleValue = fArray[1];
            this.doubleValue2 = 1.0F - fArray[2];
         }
      }
   }

   public void draw(ClickGUI clickGUI, int n, int n2, float f, int n3) {
      this.y = (float)this.getAmount();
      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX(),
            (double)this.y,
            this.moduleButton.getPanel().getX() + 130.0,
            (double)(this.y + 20.0F),
            new Color(55, 55, 55).getRGB()
         );
      } else {
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX(),
            (double)this.y,
            this.moduleButton.getPanel().getX() + 130.0,
            (double)(this.y + 20.0F),
            new Color(0, 0, 0, (int)(60.0 * clickGUI.getOpacity())).getRGB()
         );
      }

      switch (this.setting.getSettingType()) {
         case CHECKBOX:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 55);
            this.drawCheckbox(clickGUI, n3);
            break;
         case SLIDER:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 50);
            this.drawSlider(clickGUI, n, n2, n3);
            break;
         case COMBOBOX:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 95);
            this.drawComboBox(clickGUI, n3);
            break;
         case SELECTBOX:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 95);
            this.drawSelectBox(clickGUI, n, n2, n3);
            break;
         case COLOR_PICKER:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 95);
            this.drawColorPicker(clickGUI, n, n2);
            break;
         case TEXTBOX:
            this.updateLabelScroll(n, n2, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) - 40);
            this.drawTextBox(clickGUI, n, n2);
            break;
         case BUTTON:
            this.drawButton(clickGUI, n, n2);
            break;
         case BINDABLE:
            this.drawBind(clickGUI);
            break;
         case SEPARATOR:
            this.drawSeparator(clickGUI, n, n2);
      }
   }

   public void drawComboBox(ClickGUI clickGUI, int n) {
      HUD module = Modules.HUD.getModule();
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)this.moduleButton.getPanel().getX() + 105.0F,
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 6.0F,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 100) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 3; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 110.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 60.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      RenderUtils.drawChevron(
         this.moduleButton.getPanel().getX() + 117.0,
         this.y + 8.5,
         2.5F,
         -1,
         6.0,
         this.dropdownOpen ? 90.0 - this.setting.getStopwatch().progress(100L, 90.0) : this.setting.getStopwatch().progress(100L, 90.0)
      );
      if (this.dropdownOpen) {
         float f = this.y + 20.0F;
         float f2 = this.y + 20.0F + this.setting.getModeValue().getList().size() * 15;
         if (clickGUI.getDropdownDesign().checkText2("Basic")) {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)f,
               this.moduleButton.getPanel().getX() + 125.0,
               (double)f2,
               new Color(40, 40, 40).getRGB()
            );
            RenderUtils.drawRoundedRectF(
               (float)(this.moduleButton.getPanel().getX() + 6.0), f, 113.0F, f2 - f, 5.0F, new Color(45, 45, 45).getRGB()
            );
         } else {
            RenderUtils.drawRect(
               this.moduleButton.getPanel().getX(),
               (double)f,
               this.moduleButton.getPanel().getX() + 125.0,
               (double)f2,
               new Color(0, 0, 0, (int)(120.0 * clickGUI.getOpacity())).getRGB()
            );
         }

         for (int j = 0; j < this.setting.getModeValue().getList().size(); j++) {
            double d = this.y + 20.0F + j * 15;
            String string = (String)this.setting.getModeValue().getList().get(j);
            if (clickGUI.getDropdownDesign().checkText2("Basic")) {
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(25),
                     ".",
                     this.moduleButton.getPanel().getX() + 12.0,
                     d - 0.5,
                     this.setting.getModeValue().getValue().equals(string) ? Colors.darker(n, 1.0) : new Color(120, 120, 120).getRGB(),
                     true
                  );
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(18),
                     string,
                     this.moduleButton.getPanel().getX() + 18.0,
                     d + 5.0,
                     this.setting.getModeValue().getValue().equals(string) ? Colors.darker(n, 1.0) : new Color(120, 120, 120).getRGB(),
                     true
                  );
            } else {
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(25),
                     ".",
                     this.moduleButton.getPanel().getX() + 12.0,
                     d - 0.5,
                     this.setting.getModeValue().getValue().equals(string) ? Colors.darker(n, 1.0) : new Color(160, 160, 160).getRGB(),
                     true
                  );
               this.moduleButton
                  .getPanel()
                  .getScreen()
                  .handleCustomFontRenderer2(
                     SfMediumFont.FAMILY.ofSize(18),
                     string,
                     this.moduleButton.getPanel().getX() + 18.0,
                     d + 5.0,
                     this.setting.getModeValue().getValue().equals(string) ? Colors.darker(n, 1.0) : new Color(160, 160, 160).getRGB(),
                     true
                  );
            }
         }
      }
   }

   public void mouseClicked(int n, int n2, int n3) {
      switch (this.setting.getSettingType()) {
         case CHECKBOX:
            this.clickCheckbox(n, n2, n3);
            break;
         case SLIDER:
            this.clickSlider(n, n2, n3);
            break;
         case COMBOBOX:
            this.clickComboBox(n, n2, n3);
            break;
         case SELECTBOX:
            this.clickSelectBox(n, n2, n3);
            break;
         case COLOR_PICKER:
            this.clickColorPicker(n, n2, n3);
            break;
         case TEXTBOX:
            this.clickTextBox(n, n2, n3);
            break;
         case BUTTON:
            this.clickButton(n, n2, n3);
            break;
         case BINDABLE:
            this.clickBind(n, n2, n3);
            break;
         case SEPARATOR:
            this.clickSeparator(n, n2, n3);
      }
   }

   public void clickSeparator(int n, int n2, int n3) {
      if (n3 == 0 && this.setting.getBooleanValue() != null) {
         boolean flag = n >= this.moduleButton.getPanel().getX() + 5.0
            && n <= this.moduleButton.getPanel().getX() + 123.0
            && n2 >= this.y + 2.0F
            && n2 <= this.y + 18.0F;
         if (flag) {
            this.setting.getBooleanValue().setValue(!this.setting.getBoolean());
         }
      }
   }

   public void updateLabelScroll(int n, int n2, int n3) {
      if (this.isHovered(n, n2)) {
         if (!this.labelScrollingBack && this.labelScroll < n3 - 4) {
            if (this.labelScrollTimer.hasElapsed(600L)) {
               this.labelScroll += 0.25;
            }

            if (this.labelScroll == n3 - 4) {
               this.labelScrollTimer.reset();
            }
         } else {
            this.labelScrollingBack = true;
         }

         if (this.labelScrollingBack && this.labelScroll > -6.0) {
            if (this.labelScrollTimer.hasElapsed(600L)) {
               this.labelScroll -= 0.25;
            }

            if (this.labelScroll == -6.0) {
               this.labelScrollTimer.reset();
            }
         } else {
            this.labelScrollingBack = false;
         }
      } else {
         this.labelScroll = Math.max(-6.0, this.labelScroll - 0.25);
      }
   }

   public void drawSeparator(ClickGUI clickGUI, int n, int n2) {
      CustomFontRenderer customFontRenderer = SfBoldFont.FAMILY.ofSize(19);
      Color color2 = new Color(225, 225, 225);
      Color color = new Color(110, 110, 110);
      if (clickGUI.getDropdownDesign().checkText2("Old")) {
         color2 = new Color(255, 255, 255);
         color = new Color(200, 200, 200, 100);
      }

      if (this.setting.getBooleanValue() != null && !this.setting.getBooleanValue().getValue()) {
         if (clickGUI.getDropdownDesign().checkText2("Old")) {
            color2 = new Color(255, 255, 255, 120);
            color = new Color(200, 200, 200, 70);
         } else {
            color2 = color2.darker();
            color = color.darker();
         }
      }

      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            customFontRenderer,
            this.setting.getName(),
            (float)(this.moduleButton.getPanel().getX() + 59.0 - customFontRenderer.getStringWidth(this.setting.getName()) / 2) + 5.0F,
            this.y + 5.0F,
            color2.getRGB(),
            true
         );
      RenderUtils.drawRect(
         this.moduleButton.getPanel().getX() + 5.0,
         (double)(this.y + 17.0F),
         this.moduleButton.getPanel().getX() + 123.0,
         (double)(this.y + 18.0F),
         color.getRGB()
      );
   }

   public ModuleSetting getSetting() {
      return this.setting;
   }

   public SettingComponent(ModuleSetting moduleSetting, ModuleButton moduleButton) {
      this.backspaceTimer = new Timer();
      this.setting = moduleSetting;
      this.moduleButton = moduleButton;
      boolean flag = true;
      if (moduleSetting.getSettingType() == SettingType.COLOR_PICKER) {
         Color color = moduleSetting.getColorValue().getColor();
         this.color = color;
         this.alpha = 1.0F - color.getAlpha() / 255.0F;
         float[] fArray = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
         this.hue = fArray[0];
         this.doubleValue = fArray[1];
         this.doubleValue2 = 1.0F - fArray[2];
      }
   }

   public void clickButton(int n, int n2, int n3) {
      boolean flag = n >= this.moduleButton.getPanel().getX() + 5.0
         && n <= this.moduleButton.getPanel().getX() + 110.0
         && n2 >= this.y
         && n2 <= this.y + 15.0F;
      if (flag && n3 == 0) {
         this.setting.getButtonAction().accept("");
      }
   }

   public void clickScreenButton(int n, int n2, int n3) {
      boolean flag = n >= this.moduleButton.getPanel().getX() + 5.0
         && n <= this.moduleButton.getPanel().getX() + 110.0
         && n2 >= this.y
         && n2 <= this.y + 15.0F;
      if (flag && n3 == 0) {
         Minecraft.getMinecraft().displayGuiScreen(this.setting.getScreenToOpen());
      }
   }

   public double getAmount() {
      double d = this.moduleButton.getAmount3() + 20.0;
      boolean flag = false;

      for (SettingComponent settingComponent : this.moduleButton.getList()) {
         if (settingComponent == this) {
            break;
         }

         d += settingComponent.height;
      }

      return d;
   }

   public void clickComboBox(int n, int n2, int n3) {
      if (n >= this.moduleButton.getPanel().getX()
         && n <= this.moduleButton.getPanel().getX() + 125.0
         && n2 >= this.y
         && n2 <= this.y + 20.0F
         && n3 == 0) {
         this.setting.getStopwatch().reset();
         this.dropdownOpen = !this.dropdownOpen;
         if (this.dropdownOpen) {
            this.height = 20 + this.setting.getModeValue().getList().size() * 15;
         } else {
            this.height = 20;
         }
      }

      if (this.dropdownOpen) {
         for (int i = 0; i < this.setting.getModeValue().getList().size(); i++) {
            double d = this.y + 20.0F + i * 15;
            if (n3 == 0
               && n >= this.moduleButton.getPanel().getX()
               && n <= this.moduleButton.getPanel().getX() + 125.0
               && n2 >= d
               && n2 <= d + 15.0) {
               this.setting.getModeValue().setValue((String)this.setting.getModeValue().getList().get(i));
               EventBus.post(new SettingChangeEvent(this.moduleButton.getModule(), this.setting.getId(), this.setting.getModeValue()));
            }
         }
      }
   }

   public void drawScreenButton(int n, int n2) {
      boolean flag = n >= this.moduleButton.getPanel().getX() + 5.0
         && n <= this.moduleButton.getPanel().getX() + 120.0
         && n2 >= this.y
         && n2 <= this.y + 15.0F;
      RenderUtils.drawRect(
         this.moduleButton.getPanel().getX() + 5.0,
         (double)this.y,
         this.moduleButton.getPanel().getX() + 120.0,
         (double)(this.y + 15.0F),
         flag ? new Color(25, 25, 25).getRGB() : new Color(19, 19, 19).getRGB()
      );
      RenderUtils.drawRect(
         this.moduleButton.getPanel().getX() + 6.0,
         (double)(this.y + 1.0F),
         this.moduleButton.getPanel().getX() + 119.0,
         (double)(this.y + 14.0F),
         flag ? new Color(10, 10, 10).getRGB() : new Color(12, 12, 12).getRGB()
      );
      String name = this.setting.getName();
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer(
            SfMediumFont.FAMILY.ofSize(20),
            name,
            (float)(this.moduleButton.getPanel().getX() + 64.0),
            this.y + 4.0F,
            -1,
            true
         );
   }

   public void clickBind(int n, int n2, int n3) {
      String string = "[" + (this.binding ? "..." : Keyboard.getKeyName(this.moduleButton.getModule().getBind().getValue().getKey())) + "]";
      boolean flag = n
            >= this.moduleButton.getPanel().getX() + 112.0 - SfMediumFont.FAMILY.ofSize(18).getStringWidth(string)
         && n <= this.moduleButton.getPanel().getX() + 112.0
         && n2 >= this.y + 1.0F
         && n2 <= this.y + 19.0F;
      if (n3 == 0) {
         this.binding = flag;
      }
   }

   public void clickSelectBox(int n, int n2, int n3) {
      if (n >= this.moduleButton.getPanel().getX()
         && n <= this.moduleButton.getPanel().getX() + 125.0
         && n2 >= this.y
         && n2 <= this.y + 20.0F
         && n3 == 0) {
         this.setting.getStopwatch().reset();
         this.dropdownOpen = !this.dropdownOpen;
         if (this.dropdownOpen) {
            this.height = 20 + this.setting.getMultiSelectValue().getAcceptableValues().size() * 15;
         } else {
            this.height = 20;
         }
      }

      if (this.dropdownOpen) {
         for (String string : this.setting.getMultiSelectValue().getAcceptableValues()) {
            double d = this.y + 20.0F + this.setting.getMultiSelectValue().getAcceptableValues().indexOf(string) * 15;
            if (n3 == 0
               && n >= this.moduleButton.getPanel().getX()
               && n <= this.moduleButton.getPanel().getX() + 125.0
               && n2 >= d
               && n2 <= d + 15.0) {
               if (this.setting.getMultiSelectValue().getValue().contains(string)) {
                  this.setting.getMultiSelectValue().getValue().remove(string);
               } else {
                  this.setting.getMultiSelectValue().getValue().add(string);
               }

               EventBus.post(new SettingChangeEvent(this.moduleButton.getModule(), this.setting.getId(), this.setting.getMultiSelectValue()));
            }
         }
      }
   }

   public void drawBind(ClickGUI clickGUI) {
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() + 5.5,
            this.y + 7.0F,
            -1,
            true
         );
      int n = this.setting.getId().equals("MODULE_BIND")
         ? this.moduleButton.getModule().getBind().getValue().getKey()
         : this.setting.getKeybindValue().getValue().getKey();
      String string = "[" + (this.binding ? "..." : Keyboard.getKeyName(n)) + "]";
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(18),
            string,
            this.moduleButton.getPanel().getX() + 122.0 - SfMediumFont.FAMILY.ofSize(18).getStringWidth(string),
            this.y + 6.0F,
            -1,
            false
         );
   }

   public boolean isHovered(int n, int n2) {
      return n >= this.moduleButton.getPanel().getX() + 5.0
         && n2 >= this.y
         && n <= this.moduleButton.getPanel().getX() + 120.0
         && n2 <= this.y + 20.0F;
   }

   public void clickTextBox(int n, int n2, int n3) {
      boolean flag = n >= this.moduleButton.getPanel().getX() + 55.0
         && n <= this.moduleButton.getPanel().getX() + 112.0
         && n2 >= this.y + 2.0F
         && n2 <= this.y + 15.0F;
      if (flag) {
         if (n3 == 0) {
            this.typing = true;
         }
      } else if (this.typing) {
         this.typing = false;
      }
   }

   public void drawSlider(ClickGUI clickGUI, int n, int n2, int n3) {
      GL11.glEnable(3089);
      BlurUtil.handleAmount2(
         (float)this.moduleButton.getPanel().getX() + 6.0F,
         this.y,
         (float)this.moduleButton.getPanel().getX() + 60.0F,
         this.y + 20.0F
      );
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.setting.getName(),
            this.moduleButton.getPanel().getX() - this.labelScroll,
            this.y + 5.0F,
            -1,
            true
         );
      GL11.glDisable(3089);
      if (clickGUI.getDropdownDesign().checkText2("Basic") && SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()) > 55) {
         GlStateManager.disableTexture2D();
         GL11.glShadeModel(7425);
         GL11.glBegin(5);

         for (int i = -2; i < SfMediumFont.FAMILY.ofSize(18).getHeight() + 3; i++) {
            RenderUtils.glColor(new Color(55, 55, 55, 255).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 60.0, this.y + 5.0F + i);
            RenderUtils.glColor(new Color(55, 55, 55, 0).getRGB());
            GL11.glVertex2d(this.moduleButton.getPanel().getX() + 45.0, this.y + 5.0F + i);
         }

         GL11.glEnd();
         GlStateManager.enableTexture2D();
      }

      double d = this.moduleButton.getPanel().getX()
         + 110.0
         - (
            this.moduleButton.getPanel().getX()
               + 5.0
               + Math.min(45, SfMediumFont.FAMILY.ofSize(20).getStringWidth(this.setting.getName()))
               + 5.0
         );
      double d2 = this.moduleButton.getPanel().getX() + 120.0 - d;
      double d3 = d / 100.0;
      double d4 = (this.setting.getSnappedValue() - this.setting.getNumberValue().getMin().doubleValue())
         / (this.setting.getNumberValue().getMax().doubleValue() - this.setting.getNumberValue().getMin().doubleValue())
         * 100.0;
      double d5 = MathHelper.clamp_double(Minecraft.getMinecraft().getRightClickDelayTimer() / 30, 1.0, 9999.0);
      this.doubleValue3 = this.doubleValue3 + (d4 - this.doubleValue3) * (0.2 / d5);
      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRoundedRectF((float)d2, this.y + 7.0F, (float)d, 3.0F, 1.0F, new Color(45, 45, 45).getRGB());
      } else {
         RenderUtils.drawRoundedRectF((float)d2, this.y + 7.0F, (float)d, 3.0F, 1.0F, new Color(0, 0, 0, (int)(120.0 * clickGUI.getOpacity())).getRGB());
      }

      if (this.doubleValue3 > 1.0) {
         RenderUtils.drawRoundedRectF((float)d2, this.y + 7.0F, (float)(d3 * this.doubleValue3), 3.0F, 1.0F, n3);
      }

      double d6 = (int)(this.setting.getSnappedValue() * 100.0) / 100.0;
      this.moduleButton
         .getPanel()
         .getScreen()
         .handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(13),
            d6 + " " + this.setting.getSuffix(),
            (float)MathHelper.clamp_double(
               (float)(
                  d2
                     + d3 * this.doubleValue3
                     - SfMediumFont.FAMILY.ofSize(13).getStringWidth(d6 + " " + this.setting.getSuffix()) / 2
               ),
               this.moduleButton.getPanel().getX()
                  + SfMediumFont.FAMILY.ofSize(13).getStringWidth(d6 + " " + this.setting.getSuffix()) * 2,
               this.moduleButton.getPanel().getX()
                  + 110.0
                  - SfMediumFont.FAMILY.ofSize(13).getStringWidth(d6 + " " + this.setting.getSuffix())
                  + 2.0
            ),
            this.y + 14.5F,
            -1,
            false
         );
      if (this.draggingSlider) {
         double d7 = this.setting.getNumberValue().getMax().doubleValue() - this.setting.getNumberValue().getMin().doubleValue();
         double d8 = this.setting.getNumberValue().getMin().doubleValue()
            + MathHelper.clamp_double((n - (d2 + 1.0)) / d, 0.0, 1.0) * d7;
         double d9 = MathHelper.clamp(d8, this.setting.getIncrement());
         this.setting.setClampedValue(d9);
         EventBus.post(new SettingChangeEvent(this.moduleButton.getModule(), this.setting.getId(), this.setting.getNumberValue()));
      }
   }

   public void mouseReleased() {
      if (this.draggingSlider && this.setting.getId().equals("CG_DPI_SCALE")) {
         Modules.CLICKGUI.<ClickGUI>getModule().setAppliedDpiScale(this.setting.getSnappedValue());
      }

      this.draggingSlider = false;
      this.draggingHue = false;
      this.flag4 = false;
      this.draggingAlpha = false;
   }

   public void drawButton(ClickGUI clickGUI, int n, int n2) {
      boolean flag = n >= this.moduleButton.getPanel().getX() + 5.0
         && n <= this.moduleButton.getPanel().getX() + 120.0
         && n2 >= this.y
         && n2 <= this.y + 15.0F;
      if (clickGUI.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX() + 5.0,
            (double)this.y,
            this.moduleButton.getPanel().getX() + 120.0,
            (double)(this.y + 15.0F),
            flag ? new Color(50, 50, 50).getRGB() : new Color(44, 44, 44).getRGB()
         );
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX() + 6.0,
            (double)(this.y + 1.0F),
            this.moduleButton.getPanel().getX() + 119.0,
            (double)(this.y + 14.0F),
            flag ? new Color(35, 35, 35).getRGB() : new Color(37, 37, 37).getRGB()
         );
      } else {
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX() + 5.0,
            (double)this.y,
            this.moduleButton.getPanel().getX() + 120.0,
            (double)(this.y + 15.0F),
            flag ? new Color(0, 0, 0, 70).getRGB() : new Color(0, 0, 0, 55).getRGB()
         );
         RenderUtils.drawRect(
            this.moduleButton.getPanel().getX() + 6.0,
            (double)(this.y + 1.0F),
            this.moduleButton.getPanel().getX() + 119.0,
            (double)(this.y + 14.0F),
            flag ? new Color(0, 0, 0, 70).getRGB() : new Color(0, 0, 0, 55).getRGB()
         );
      }

      String name = this.setting.getName();
      SfMediumFont.FAMILY
         .ofSize(20)
         .drawCenteredString(name, (float)(this.moduleButton.getPanel().getX() + 64.0), this.y + 4.0F, -1, true);
   }
}
