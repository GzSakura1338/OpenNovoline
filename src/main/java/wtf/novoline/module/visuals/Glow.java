package wtf.novoline.module.visuals;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.render.GlowShaderHolder;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.Render2DEvent;
import wtf.novoline.module.ModuleSettings;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.ColorValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.MultiSelectValue;

public final class Glow extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("color-shader-mode")
   private StringValue colorShaderMode;
   @ConfigKey("color")
   private ColorValue color;
   @ConfigKey("color-outline-state")
   private StringValue colorOutlineState;
   @ConfigKey("color-outline-mode")
   private StringValue colorOutlineMode;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Outline").computeStringValue("Shader", "Outline");
   @ConfigKey("targets")
   private MultiSelectValue<String> targets;
   @ConfigKey("radius")
   private IntegerValue radius = IntegerValue.createIntegerValue(15).minimum(1).maximum(50);

   public ColorValue getColor() {
      return this.color;
   }

   public StringValue getColorOutlineMode() {
      return this.colorOutlineMode;
   }

   public StringValue getColorShaderMode() {
      return this.colorShaderMode;
   }

   public MultiSelectValue<String> getTargets() {
      return this.targets;
   }

   public Glow(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.color = ColorValue.createColorValue(-5751202);
      this.colorOutlineMode = StringValue.createStringValue("Static").computeStringValue("Team", "Static", "Synced");
      this.colorOutlineState = StringValue.createStringValue("Dynamic").computeStringValue("Static", "Dynamic");
      this.colorShaderMode = StringValue.createStringValue("Static").computeStringValue("Static", "Synced", "Material");
      this.targets = MultiSelectValue.of("Players").withAcceptableValues("Players", "Animals", "Mobs", "Passives");
      ModuleSettings.register(new ModuleSetting("GLOW_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("GLOW_TARGETS", "Targets", SettingType.SELECTBOX, this, this.targets));
      ModuleSettings.register(
         new ModuleSetting("GLOW_OUTLINE_COLOR", "Outline Color", SettingType.COMBOBOX, this, this.colorOutlineMode, () -> this.mode.checkText2("Outline"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "GLOW_OUTLINE_STATE",
            "Color State",
            SettingType.COMBOBOX,
            this,
            this.colorOutlineState,
            () -> this.mode.checkText2("Outline") && this.colorOutlineMode.checkText2("Synced")
         )
      );
      ModuleSettings.register(
         new ModuleSetting("GLOW_SHADER_COLOR", "Shader Color", SettingType.COMBOBOX, this, this.colorShaderMode, () -> this.mode.checkText2("Shader"))
      );
      ModuleSettings.register(
         new ModuleSetting(
            "GLOW_COLOR",
            "Color",
            SettingType.COLOR_PICKER,
            this,
            this.color,
            null,
            () -> this.mode.checkText2("Shader") && this.colorShaderMode.checkText2("Static")
               || this.mode.checkText2("Outline") && this.colorOutlineMode.checkText2("Static")
         )
      );
      ModuleSettings.register(
         new ModuleSetting(
            "GLOW_SHADER_RADIUS", "Radius", SettingType.SLIDER, this, this.radius, 1.0, (Supplier<Boolean>)(() -> this.mode.checkText2("Shader"))
         )
      );
   }

   public IntegerValue getRadius() {
      return this.radius;
   }

   @Override
   public void onEnable() {
   }

   @EventTarget
   public void onRender2D(Render2DEvent render2DEvent) {
      if (this.mode.checkText2("Shader")) {
         GlowShaderHolder.get(GlowShaderHolder.INSTANCE)
            .handleNumber(
               this.radius.getValue(),
               this.color.getAlpha(),
               true,
               () -> {
                  this.minecraft.entityRenderer.setupCameraTransform(this.minecraft.timer.renderPartialTicks, 0);
                  Iterator iterator = ((List)this.minecraft.theWorld.getLoadedEntityList().stream().filter(this::checkEntity2).collect(Collectors.toList()))
                     .iterator();
                  boolean flag = false;

                  while (iterator.hasNext()) {
                     Entity entity = (Entity)iterator.next();
                     this.minecraft.getRenderManager().handleEntity(entity, this.minecraft.timer.renderPartialTicks);
                  }

                  this.minecraft.entityRenderer.setupOverlayRendering();
               },
               this.colorShaderMode.checkText2("Synced")
                  ? new Color(Colors.getHudColor(0L))
                  : (this.colorShaderMode.checkText2("Static") ? this.color.getColor() : null)
            );
      }
   }

   public StringValue getColorOutlineState() {
      return this.colorOutlineState;
   }

   public StringValue getMode() {
      return this.mode;
   }

   public boolean checkEntity2(Entity entity) {
      return entity != null && entity.isEntityAlive() && !entity.isInvisible() && entity != this.minecraft.thePlayer && this.checkEntity(entity);
   }

   private boolean checkEntity(Entity entity) {
      return this.targets.contains("Players") && entity instanceof EntityPlayer
         || this.targets.contains("Mobs") && (entity instanceof EntityMob || entity instanceof EntitySlime)
         || this.targets.contains("Passives") && (entity instanceof EntityVillager || entity instanceof EntityGolem)
         || this.targets.contains("Animals") && entity instanceof EntityAnimal;
   }
}
