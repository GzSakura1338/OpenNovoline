package wtf.novoline.module.combat;

import wtf.novoline.module.combat.targethud.BasicTargetHud;
import wtf.novoline.event.GuiScreenEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.combat.targethud.LegacyTargetHud;
import wtf.novoline.module.Modules;
import wtf.novoline.module.combat.targethud.FancyTargetHud;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.event.BlurMaskRenderEvent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public class TargetHUD extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("shaders")
   private MultiSelectValue<String> shaders;
   @ConfigKey("pos-x")
   private DoubleValue posX;
   @ConfigKey("roundness")
   private IntegerValue roundness;
   @ConfigKey("drop-effect-quantity")
   private IntegerValue dropEffectQuantity;
   private double currentX;
   private Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
   @ConfigKey("draw-drop-effect")
   private BooleanValue drawDropEffect;
   private FancyTargetHud fancyTargetHud;
   @ConfigKey("color")
   private ColorValue color;
   @ConfigKey("follow-player")
   private BooleanValue followPlayer;
   @ConfigKey("color-type")
   private StringValue colorType;
   @ConfigKey("show-health-value")
   private BooleanValue showHealthValue;
   @ConfigKey("smoothness")
   private IntegerValue smoothness;
   @ConfigKey("pos-y")
   private DoubleValue posY;
   private LegacyTargetHud legacyTargetHud;
   @ConfigKey("color-end")
   private ColorValue colorEnd;
   @ConfigKey("alpha")
   private IntegerValue alpha;
   private double halfScreenWidth = this.screenSize.getWidth() * 0.5;
   @ConfigKey("drop-effect-mode")
   private StringValue dropEffectMode;
   private double currentY;
   private boolean visible;
   @ConfigKey("color-begin")
   private ColorValue colorBegin;
   private double halfScreenHeight = this.screenSize.getHeight() * 0.5;
   @ConfigKey("style")
   private StringValue style;
   private KillAura killAura;
   private BasicTargetHud basicTargetHud;

   public static IntegerValue smoothnessOf(TargetHUD targetHUD) {
      return targetHUD.smoothness;
   }

   public static Minecraft minecraftOf(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public void startShow() {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.startShow();
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.startShow();
      } else if (this.style.checkText2("Legacy")) {
         this.legacyTargetHud.startShow();
      }
   }

   public static boolean isVisibleOf(TargetHUD targetHUD) {
      return targetHUD.visible;
   }

   public static MultiSelectValue shadersOf(TargetHUD targetHUD) {
      return targetHUD.shaders;
   }

   private boolean hasTarget() {
      return (this.killAura.shouldAttack() || this.killAura.shouldAutoblock()) && this.killAura.getTargetPlayer() != null;
   }

   public static Minecraft minecraftOf2(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static Minecraft minecraftOf3(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static ColorValue colorBeginOf(TargetHUD targetHUD) {
      return targetHUD.colorBegin;
   }

   public static Minecraft minecraftOf4(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public void setTarget(EntityPlayer entityPlayer) {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.setTarget(entityPlayer);
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.setTarget(entityPlayer);
      } else if (this.style.checkText2("Legacy")) {
         this.legacyTargetHud.setTarget(entityPlayer);
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.hasTarget()) {
         this.setTarget(this.killAura.getTargetPlayer());
      }
   }

   public static BooleanValue drawDropEffectOf(TargetHUD targetHUD) {
      return targetHUD.drawDropEffect;
   }

   public static StringValue dropEffectModeOf(TargetHUD targetHUD) {
      return targetHUD.dropEffectMode;
   }

   public void drawCurrentTarget() {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.drawCurrentTarget();
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.drawCurrentTarget();
      } else if (this.style.checkText2("Legacy")) {
         this.legacyTargetHud.drawCurrentTarget();
      }
   }

   public void setKillAura(KillAura killAura) {
      this.killAura = killAura;
   }

   public static Minecraft minecraftOf5(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static Minecraft minecraftOf6(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static IntegerValue alphaOf(TargetHUD targetHUD) {
      return targetHUD.alpha;
   }

   public static boolean hasTargetOf(TargetHUD targetHUD) {
      return targetHUD.hasTarget();
   }

   public static DoubleValue posYOf(TargetHUD targetHUD) {
      return targetHUD.posY;
   }

   public static Minecraft minecraftOf7(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static IntegerValue roundnessOf(TargetHUD targetHUD) {
      return targetHUD.roundness;
   }

   public void drawBackgroundMask() {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.drawBackgroundMask();
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.drawBackgroundMask();
      }
   }

   public static double currentXOf(TargetHUD targetHUD) {
      return targetHUD.currentX;
   }

   public void dispatchGuiScreenEvent(GuiScreenEvent guiScreenEvent) {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.onGuiScreenEvent(guiScreenEvent);
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.onGuiScreenEvent(guiScreenEvent);
      } else if (this.style.checkText2("Legacy")) {
         this.legacyTargetHud.onGuiScreenEvent(guiScreenEvent);
      }
   }

   @Override
   public void onDisable() {
      this.startHide();
   }

   public static Minecraft minecraftOf8(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public void startHide() {
      if (this.style.checkText2("Fancy")) {
         this.fancyTargetHud.startHide();
      } else if (this.style.checkText2("Basic")) {
         this.basicTargetHud.startHide();
      } else if (this.style.checkText2("Legacy")) {
         this.legacyTargetHud.startHide();
      }
   }

   public static IntegerValue dropEffectQuantityOf(TargetHUD targetHUD) {
      return targetHUD.dropEffectQuantity;
   }

   public static double currentYOf(TargetHUD targetHUD) {
      return targetHUD.currentY;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.minecraft.currentScreen instanceof GuiChat) {
         this.currentX = this.posX.getValue();
         this.currentY = this.posY.getValue();
      } else if (this.hasTarget()) {
         KillAura module = Modules.KILLAURA.getModule();
         ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
         Vector4d vector4d = RenderUtils.getScreenBounds(module.getTarget(), scaledResolution.getScaleFactor());
         if (vector4d != null && this.followPlayer.getValue()) {
            this.currentX = (int)vector4d.z;
            this.currentY = (int)(vector4d.w - (vector4d.w - vector4d.y) * 0.5);
         } else {
            this.currentX = this.posX.getValue();
            this.currentY = this.posY.getValue();
         }
      }
   }

   public static Minecraft minecraftOf9(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static ColorValue colorEndOf(TargetHUD targetHUD) {
      return targetHUD.colorEnd;
   }

   public static Minecraft minecraftOf10(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public TargetHUD(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.fancyTargetHud = new FancyTargetHud(this, null);
      this.basicTargetHud = new BasicTargetHud(this, null);
      this.legacyTargetHud = new LegacyTargetHud(this, null);
      this.posX = DoubleValue.createDoubleValue(this.halfScreenWidth * 0.5 - 40.0).minimum(0.0).maximum(this.halfScreenWidth);
      this.posY = DoubleValue.createDoubleValue(this.halfScreenHeight - 140.0).minimum(0.0).maximum(this.halfScreenHeight);
      this.style = StringValue.createStringValue("Fancy").computeStringValue("Basic", "Fancy", "Legacy");
      this.shaders = MultiSelectValue.of("Glow", "Blur").withAcceptableValues("Glow", "Blur");
      this.alpha = IntegerValue.createIntegerValue(100).minimum(50).maximum(255);
      this.roundness = IntegerValue.createIntegerValue(8).minimum(0).maximum(16);
      this.smoothness = IntegerValue.createIntegerValue(8).minimum(0).maximum(16);
      this.colorType = StringValue.createStringValue("Fade").computeStringValue("Static", "Breath", "Fade");
      this.color = ColorValue.createColorValue(new Color(150, 200, 0, 255).getRGB());
      this.colorBegin = ColorValue.createColorValue(new Color(150, 200, 0, 255).getRGB());
      this.colorEnd = ColorValue.createColorValue(new Color(200, 150, 0, 255).getRGB());
      this.drawDropEffect = BooleanValue.createBooleanValue(true);
      this.dropEffectMode = StringValue.createStringValue("Circle").computeStringValue("Circle", "Square");
      this.dropEffectQuantity = IntegerValue.createIntegerValue(6).minimum(4).maximum(16);
      this.showHealthValue = BooleanValue.createBooleanValue(true);
      this.followPlayer = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("TH_STYLE", "Style", SettingType.COMBOBOX, this, this.style));
      ModuleSettings.register(new ModuleSetting("TH_FOLLOW_PLAYER", "Follow Player", SettingType.CHECKBOX, this, this.followPlayer));
      ModuleSettings.register(
         new ModuleSetting(
            "TH_BACKGROUND_ALPHA",
            "Background Alpha",
            SettingType.SLIDER,
            this,
            this.alpha,
            5.0,
            (Supplier<Boolean>)(() -> this.style.checkText2("Basic") || this.style.checkText2("Fancy"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "TH_BACKGROUND_ROUNDNESS", "Roundness", SettingType.SLIDER, this, this.roundness, 1.0, (Supplier<Boolean>)(() -> !this.style.checkText2("Legacy"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting("TH_SHOW_HEALTH_VALUE", "Health Value", SettingType.CHECKBOX, this, this.showHealthValue, () -> this.style.checkText2("Fancy"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "TH_BACKGROUND_SMOOTHNESS", "Smoothness", SettingType.SLIDER, this, this.smoothness, 1.0, (Supplier<Boolean>)(() -> this.style.checkText2("Basic"))
         )
      );
      ModuleSettings.register(new ModuleSetting("TH_COLOR_TYPE", "Color Type", SettingType.COMBOBOX, this, this.colorType));
      ModuleSettings.register(
         new ModuleSetting("TH_COLOR_STATIC", "Color", SettingType.COLOR_PICKER, this, this.color, null, () -> !this.colorType.checkText2("Fade"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "TH_COLOR_BEGIN", "Fade Begin Color", SettingType.COLOR_PICKER, this, this.colorBegin, null, () -> this.colorType.checkText2("Fade")
         )
      );
      ModuleSettings.register(
         new ModuleSetting("TH_COLOR_END", "Fade End Color", SettingType.COLOR_PICKER, this, this.colorEnd, null, () -> this.colorType.checkText2("Fade"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "TH_SHADERS", "Shaders", SettingType.SELECTBOX, this, this.shaders, () -> this.style.checkText2("Basic") || this.style.checkText2("Fancy")
         )
      );
      ModuleSettings.register(new ModuleSetting("TH_DROP_EFFECT", "Drop Effect", SettingType.CHECKBOX, this, this.drawDropEffect));
      ModuleSettings.register(
         new ModuleSetting(
            "TH_DROP_EFFECT_TYPE", "Drop Type", SettingType.COMBOBOX, this, this.dropEffectMode, () -> this.drawDropEffect.getValue() && !this.style.checkText2("Legacy")
         )
      );
      ModuleSettings.register(new ModuleSetting("TH_DROP_EFFECT_SIZE", "Drop Size", SettingType.SLIDER, this, this.dropEffectQuantity, 1.0, this.drawDropEffect::getValue));
   }

   public static Minecraft minecraftOf11(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static BooleanValue showHealthValueOf(TargetHUD targetHUD) {
      return targetHUD.showHealthValue;
   }

   @EventTarget
   public void onGuiScreen(GuiScreenEvent guiScreenEvent) {
      this.dispatchGuiScreenEvent(guiScreenEvent);
   }

   @EventTarget
   public void onRender2D2(Render2DEvent render2DEvent) {
      if (this.hasTarget()) {
         if (!this.visible) {
            this.startShow();
         }

         this.drawCurrentTarget();
         this.visible = true;
      } else if (this.visible && !(this.minecraft.currentScreen instanceof GuiChat)) {
         this.startHide();
         this.drawCurrentTarget();
         this.visible = false;
      }

      this.configureParticlesWhenHidden();
   }

   public static Minecraft minecraftOf12(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   public static StringValue colorTypeOf(TargetHUD targetHUD) {
      return targetHUD.colorType;
   }

   public static ColorValue colorOf(TargetHUD targetHUD) {
      return targetHUD.color;
   }

   public void configureParticlesWhenHidden() {
      if (this.style.checkText2("Fancy") && FancyTargetHud.scaleAnimationOf(this.fancyTargetHud).getScale() <= 0.05) {
         this.fancyTargetHud.configureParticles();
      } else if (this.style.checkText2("Basic") && BasicTargetHud.scaleAnimationOf(this.basicTargetHud).getScale() <= 0.05) {
         this.basicTargetHud.configureParticles();
      } else if (this.style.checkText2("Legacy") && LegacyTargetHud.scaleAnimationOf(this.legacyTargetHud).getScale() <= 0.05) {
         this.legacyTargetHud.configureParticles();
      }
   }

   public static Minecraft minecraftOf13(TargetHUD targetHUD) {
      return targetHUD.minecraft;
   }

   @EventTarget
   public void onBlurMaskRender(BlurMaskRenderEvent blurMaskRenderEvent) {
      if (this.shaders.contains("Blur")) {
         this.drawBackgroundMask();
      }
   }

   public static DoubleValue posXOf(TargetHUD targetHUD) {
      return targetHUD.posX;
   }
}
