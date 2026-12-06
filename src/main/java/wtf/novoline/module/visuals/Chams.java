package wtf.novoline.module.visuals;

import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.gui.alt.preview.PreviewPlayer;
import wtf.novoline.utils.render.ChamsShader;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.Novoline;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.event.RenderStage;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.enums.RelationType;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.FloatValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public final class Chams extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Basic", "Shader", "Texture");
   @ConfigKey("chams-visible")
   private ColorValue chamsVisible = ColorValue.createColorValue(-7697665);
   @ConfigKey("chams-hand")
   private ColorValue chamsHand;
   @ConfigKey("shader-color")
   private ColorValue shaderColor;
   @ConfigKey("visible-alpha")
   private FloatValue visibleAlpha;
   private boolean flag;
   @ConfigKey("chams-onlyTargets")
   private BooleanValue chamsOnlyTargets;
   @ConfigKey("pulse-speed")
   private FloatValue pulseSpeed;
   @ConfigKey("chams-material")
   private BooleanValue chamsMaterial;
   private static boolean flag2;
   @ConfigKey("targets")
   private MultiSelectValue<String> targets;
   @ConfigKey("colored")
   private BooleanValue colored;
   public ChamsShader chamsShader;
   @ConfigKey("pulse")
   private BooleanValue pulse;
   @ConfigKey("hand")
   private BooleanValue hand;
   @ConfigKey("rainbow")
   private BooleanValue rainbow;
   private static float floatValue;
   @ConfigKey("chams-hidden")
   private ColorValue chamsHidden = ColorValue.createColorValue(-7697665);

   public ColorValue getChamsHidden() {
      return this.chamsHidden;
   }

   public float getAlpha() {
      return this.pulse.getValue() ? floatValue : this.visibleAlpha.getValue();
   }

   public StringValue getMode() {
      return this.mode;
   }

   @Override
   public void onEnable() {
      flag2 = true;
      floatValue = 0.0F;
      this.flag = false;
   }

   public boolean isEnabled2() {
      return this.mode.checkText2("Texture") && this.colored.getValue();
   }

   public BooleanValue getHand() {
      return this.hand;
   }

   public ColorValue getChamsHand() {
      return this.chamsHand;
   }

   public boolean shouldRender(Entity entity) {
      return !(entity instanceof PreviewPlayer)
         && this.isTargetType(entity)
         && entity.isEntityAlive()
         && !entity.isInvisible()
         && entity != Minecraft.getMinecraft().thePlayer
         && (!this.chamsOnlyTargets.getValue() || Novoline.getInstance().getRelationManager().checkText2(entity.getName(), RelationType.TARGET));
   }

   @Override
   public void onDisable() {
      flag2 = false;
   }

   public BooleanValue getRainbow() {
      return this.rainbow;
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      floatValue = MathHelper.clamp_float(floatValue, 0.0F, this.visibleAlpha.getValue());
      boolean flag = false;
      if (!this.flag && floatValue < this.visibleAlpha.getValue()) {
         floatValue = MathHelper.clamp_float(floatValue + this.pulseSpeed.getValue(), 0.0F, this.visibleAlpha.getValue());
      } else if (!this.flag && floatValue == this.visibleAlpha.getValue()) {
         this.flag = true;
      } else if (this.flag && floatValue > 0.0F) {
         floatValue = MathHelper.clamp_float(floatValue - this.pulseSpeed.getValue(), 0.0F, this.visibleAlpha.getValue());
      } else if (this.flag && floatValue == 0.0F) {
         this.flag = false;
      }
   }

   public Chams(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.chamsHand = ColorValue.createColorValue(-7697665);
      this.shaderColor = ColorValue.createColorValue(-7697665);
      this.visibleAlpha = FloatValue.createFloatValue(255.0F).minimum(50.0F).maximum(255.0F);
      this.pulseSpeed = FloatValue.createFloatValue(10.0F).minimum(5.0F).maximum(20.0F);
      this.rainbow = BooleanValue.createBooleanValue(false);
      this.pulse = BooleanValue.createBooleanValue(false);
      this.hand = BooleanValue.createBooleanValue(false);
      this.targets = MultiSelectValue.of("Players").withAcceptableValues("Players", "Animals", "Mobs", "Passives");
      this.chamsOnlyTargets = BooleanValue.createBooleanValue(false);
      this.chamsMaterial = BooleanValue.createBooleanValue(false);
      this.colored = BooleanValue.createBooleanValue(false);
      this.flag = false;
      this.chamsShader = new ChamsShader();
      ModuleSettings.register(new ModuleSetting("CTARGETS", "Targets", SettingType.SELECTBOX, this, this.targets));
      ModuleSettings.register(new ModuleSetting("CHAMS_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(
         new ModuleSetting("CHAMS_SHADER_COLOR", "Shader Color", SettingType.COLOR_PICKER, this, this.shaderColor, null, () -> this.mode.checkText2("Shader"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "VISIBLE_CHAMS",
            "Visible",
            SettingType.COLOR_PICKER,
            this,
            this.chamsVisible,
            null,
            () -> !this.rainbow.getValue() && this.mode.checkText2("Basic") || this.mode.checkText2("Texture") && this.colored.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "HIDDEN_CHAMS",
            "Hidden",
            SettingType.COLOR_PICKER,
            this,
            this.chamsHidden,
            null,
            () -> !this.rainbow.getValue() && this.mode.checkText2("Basic") || this.mode.checkText2("Texture") && this.colored.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting("VAlpha", "Alpha", SettingType.SLIDER, this, this.visibleAlpha, 5.0, (Supplier<Boolean>)(() -> this.mode.checkText2("Basic")))
      );
      ModuleSettings.register(new ModuleSetting("CHAMS_MT", "Material", SettingType.CHECKBOX, this, this.chamsMaterial, () -> this.mode.checkText2("Basic")));
      ModuleSettings.register(new ModuleSetting("ChamsRainbow", "Rainbow", SettingType.CHECKBOX, this, this.rainbow, () -> this.mode.checkText2("Basic")));
      ModuleSettings.register(new ModuleSetting("PULSE", "Pulse", SettingType.CHECKBOX, this, this.pulse, () -> this.mode.checkText2("Basic")));
      ModuleSettings.register(new ModuleSetting("HAND", "Hand", SettingType.CHECKBOX, this, this.hand, () -> this.mode.checkText2("Basic")));
      ModuleSettings.register(
         new ModuleSetting(
            "HAND_CHAMS",
            "Hand color",
            SettingType.COLOR_PICKER,
            this,
            this.chamsHand,
            null,
            () -> !this.rainbow.getValue() && this.mode.checkText2("Basic") && this.hand.getValue()
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "PS",
            "Pulse speed",
            SettingType.SLIDER,
            this,
            this.pulseSpeed,
            1.0,
            (Supplier<Boolean>)(() -> this.pulse.getValue() && this.mode.checkText2("Basic"))
         )
      );
      ModuleSettings.register(
         new ModuleSetting("CHAMS_TEXTURE_COLORED", "Colored", SettingType.CHECKBOX, this, this.colored, () -> this.mode.checkText2("Texture"))
      );
      ModuleSettings.register(new ModuleSetting("ONLYTARGETS", "Targets Only", SettingType.CHECKBOX, this, this.chamsOnlyTargets));
   }

   @EventTarget
   public void onRenderLiving(RenderLivingEvent renderLivingEvent) {
      if (this.mode.checkText2("Texture") && !this.colored.getValue() && this.shouldRender(renderLivingEvent.getEntity())) {
         if (renderLivingEvent.getRenderStage() == RenderStage.PRE) {
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -1100000.0F);
         } else {
            GL11.glDisable(32823);
            GL11.glPolygonOffset(1.0F, 1100000.0F);
         }
      }
   }

   public BooleanValue getChamsMaterial() {
      return this.chamsMaterial;
   }

   public ColorValue getShaderColor() {
      return this.shaderColor;
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.mode.checkText2("Shader") && this.minecraft.theWorld.getLoadedEntityList().stream().anyMatch(this::shouldRender)) {
         this.chamsShader.handleChams(this, render2DEvent);
      }
   }

   public MultiSelectValue<String> getTargets() {
      return this.targets;
   }

   private boolean isTargetType(Entity entity) {
      return this.targets.contains("Players") && entity instanceof EntityPlayer
         || this.targets.contains("Mobs") && (entity instanceof EntityMob || entity instanceof EntitySlime)
         || this.targets.contains("Passives") && (entity instanceof EntityVillager || entity instanceof EntityGolem)
         || this.targets.contains("Animals") && entity instanceof EntityAnimal;
   }

   public ColorValue getChamsVisible() {
      return this.chamsVisible;
   }
}
