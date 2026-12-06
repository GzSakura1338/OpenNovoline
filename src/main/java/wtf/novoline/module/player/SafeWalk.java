package wtf.novoline.module.player;

import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.SneakInputEvent;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.RotationUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.MovingObjectPosition;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public class SafeWalk extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("ground-check")
   private BooleanValue groundCheck;
   @ConfigKey("void-check")
   private BooleanValue voidCheck;
   @ConfigKey("auto-sneak")
   private BooleanValue autoSneak = BooleanValue.createBooleanValue(false);

   public boolean isEnabled2() {
      return !this.voidCheck.getValue() || !this.minecraft.thePlayer.handleWaterMovement();
   }

   public boolean isEnabled3() {
      return !this.groundCheck.getValue() || this.minecraft.thePlayer.onGround;
   }

   private MovingObjectPosition getMovingObjectPosition() {
      Vec3d vec3d = new Vec3d(
         this.minecraft.thePlayer.posX, this.minecraft.thePlayer.posY + this.minecraft.thePlayer.getEyeHeight(), this.minecraft.thePlayer.posZ
      );
      int n = 9;
      Vec3d vec3d2 = RotationUtils.getVectorForRotation(90.0F, this.minecraft.thePlayer.rotationYaw);
      double potionAdjustedBaseSpeed = this.minecraft.thePlayer.getPotionAdjustedBaseSpeed();
      Vec3d vec3d3 = vec3d.computeVec3d2(vec3d2.doubleValue * potionAdjustedBaseSpeed, vec3d2.doubleValue3 * (this.voidCheck.getValue() ? 999 : 2), vec3d2.doubleValue2 * potionAdjustedBaseSpeed);
      return this.minecraft.theWorld.rayTraceBlocks(vec3d, vec3d3, false, false, false);
   }

   @EventTarget
   public void onSneakInput(SneakInputEvent sneakInputEvent) {
      if (this.autoSneak.getValue() && this.isEnabled3() && this.getMovingObjectPosition() == null) {
         sneakInputEvent.setSneaking(true);
      }
   }

   public SafeWalk(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.voidCheck = BooleanValue.createBooleanValue(false);
      this.groundCheck = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("SW_AUTO_SNEAK", "Auto Sneak", SettingType.CHECKBOX, this, this.autoSneak));
      ModuleSettings.register(new ModuleSetting("SW_GROUND_CHECK", "Ground Check", SettingType.CHECKBOX, this, this.groundCheck));
      ModuleSettings.register(new ModuleSetting("SW_VOID_CHECK", "Void Check", SettingType.CHECKBOX, this, this.voidCheck));
   }
}
