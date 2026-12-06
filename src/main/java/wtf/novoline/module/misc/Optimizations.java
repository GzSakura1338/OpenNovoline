package wtf.novoline.module.misc;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.WorldEntityEvent;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public class Optimizations extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("no-render-item")
   private static BooleanValue noRenderItem = BooleanValue.createBooleanValue(false);
   @ConfigKey("static-particle-color")
   private static BooleanValue staticParticleColor = BooleanValue.createBooleanValue(false);
   @ConfigKey("fast-entity-lightning")
   private static BooleanValue fastEntityLightning = BooleanValue.createBooleanValue(false);
   @ConfigKey("fast-block-lightning")
   private static BooleanValue fastBlockLightning = BooleanValue.createBooleanValue(false);
   @ConfigKey("remove-armor-stands")
   private BooleanValue removeArmorStands = BooleanValue.createBooleanValue(false);
   @ConfigKey("remove-entity-frames")
   private BooleanValue removeEntityFrames = BooleanValue.createBooleanValue(false);
   @ConfigKey("remove-bots")
   private BooleanValue removeBots = BooleanValue.createBooleanValue(false);
   private static boolean flag;

   public static boolean isEnabled5() {
      return flag && staticParticleColor.getValue();
   }

   public static boolean isEnabled4() {
      return flag && noRenderItem.getValue();
   }

   @EventTarget
   public void onWorldEntity(WorldEntityEvent worldEntityEvent) {
      if (this.removeBots.getValue() && worldEntityEvent.getEntity() instanceof EntityPlayer && worldEntityEvent.getEntity().getName().startsWith("§c")) {
         this.minecraft.theWorld.removeEntity(worldEntityEvent.getEntity());
      }

      if (this.removeEntityFrames.getValue() && worldEntityEvent.getEntity() instanceof EntityItemFrame
         || this.removeArmorStands.getValue() && worldEntityEvent.getEntity() instanceof EntityArmorStand) {
         this.minecraft.theWorld.removeEntity(worldEntityEvent.getEntity());
      }
   }

   public static boolean isEnabled3() {
      return flag && fastBlockLightning.getValue();
   }

   public static boolean isEnabled2() {
      return flag && fastEntityLightning.getValue();
   }

   @Override
   public void onDisable() {
      flag = false;
   }

   public Optimizations(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("OM_REMOVE_ARMOR_STANDS", "Remove Armor Stands", SettingType.CHECKBOX, this, this.removeArmorStands));
      ModuleSettings.register(new ModuleSetting("OM_REMOVE_ENTITY_FRAMES", "Remove Entity Frames", SettingType.CHECKBOX, this, this.removeEntityFrames));
      ModuleSettings.register(new ModuleSetting("OM_REMOVE_BOST", "Remove Bots", SettingType.CHECKBOX, this, this.removeBots));
      ModuleSettings.register(new ModuleSetting("OM_NO_ITEM_RENDER", "No Item Render", SettingType.CHECKBOX, this, noRenderItem));
      ModuleSettings.register(new ModuleSetting("OM_STATIC_PARTICLE_COLOR", "Static Particle Color", SettingType.CHECKBOX, this, staticParticleColor));
      ModuleSettings.register(new ModuleSetting("OM_FAST_ENTITY_LIGHTING", "Fast Entity Lighting", SettingType.CHECKBOX, this, fastEntityLightning));
      ModuleSettings.register(new ModuleSetting("OM_FAST_BLOCK_LIGHTING", "Fast Block Lighting", SettingType.CHECKBOX, this, fastBlockLightning));
   }

   @Override
   public void onEnable() {
      flag = true;
   }
}
