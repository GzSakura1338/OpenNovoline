package wtf.novoline.module.combat;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.RotationUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.DoubleValue;
import wtf.novoline.module.value.LongValue;

public final class AimAssist extends Module {
   private static final Map MAP = new HashMap(13);
   private static List<Entity> candidates = new ObjectArrayList<>(0);
   @ConfigKey("aim-delay")
   private final LongValue aimDelay;
   private static Entity entity;
   @ConfigKey("ray-trace")
   private final BooleanValue rayTrace;
   private static float targetPitch;
   @ConfigKey("reach")
   private final DoubleValue reach;
   @ConfigKey("vertical-up")
   private final DoubleValue verticalUp;
   private final Comparator<Entity> comparator;
   @ConfigKey("vertical-down")
   private final DoubleValue verticalDown;
   private final Timer timer = new Timer();
   @ConfigKey("height")
   private final DoubleValue height;
   @ConfigKey("horizontal-left")
   private final DoubleValue horizontalLeft;
   @ConfigKey("only-axe-sword")
   private final BooleanValue onlyAxeSword;
   private static float targetYaw;
   private int targetIndex;
   @ConfigKey("horizontal-right")
   private final DoubleValue horizontalRight;
   @ConfigKey("click-aim")
   private final BooleanValue clickAim;

   @EventTarget
   private void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         candidates = this.findCandidates();
         candidates.sort(this.comparator);
         if (entity instanceof EntityPlayer || entity instanceof EntityMob || entity instanceof EntityAnimal) {
            entity = null;
         }

         if (this.minecraft.thePlayer.ticksExisted % 50 == 0 && candidates.size() > 1) {
            this.targetIndex++;
         }

         if (this.clickAim.getValue() && !Mouse.isButtonDown(0)) {
            return;
         }

         if (!candidates.isEmpty()) {
            if (this.targetIndex >= candidates.size()) {
               this.targetIndex = 0;
            }

            entity = (Entity)candidates.get(this.targetIndex);
            double[] dArray = getRotationsTo(entity);
            if (this.timer.hasElapsed(this.aimDelay.getValue())) {
               targetPitch = (float)(dArray[1] + this.height.getValue());
               targetYaw = (float)dArray[0];
               this.timer.reset();
            }

            boolean flag = !this.onlyAxeSword.getValue();
            if (this.rayTrace.getValue()) {
               if (this.minecraft.thePlayer.canEntityBeSeen(entity)
                  && (
                     flag
                        || this.minecraft.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemSword
                        || this.minecraft.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemAxe
                  )) {
                  this.turnTowardsTarget();
               }
            } else if (flag) {
               this.turnTowardsTarget();
            } else if (this.minecraft.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemSword
               || this.minecraft.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemAxe) {
               this.turnTowardsTarget();
            }
         }
      }
   }

   private void turnTowardsTarget() {
      EntityPlayerSP entityPlayerSP = this.minecraft.thePlayer;
      if (entityPlayerSP.rotationYaw < targetYaw) {
         entityPlayerSP.rotationYaw = MathHelper.clamp_float((float)(entityPlayerSP.rotationYaw + this.horizontalRight.getValue()), -9999.0F, targetYaw);
      } else if (entityPlayerSP.rotationYaw > targetYaw) {
         entityPlayerSP.rotationYaw = MathHelper.clamp_float((float)(entityPlayerSP.rotationYaw - this.horizontalRight.getValue()), targetYaw, 9999.0F);
      }

      if (entityPlayerSP.rotationPitch < targetPitch) {
         entityPlayerSP.rotationPitch = MathHelper.clamp_float((float)(entityPlayerSP.rotationPitch + this.verticalDown.getValue()), -9999.0F, targetPitch);
      } else if (entityPlayerSP.rotationPitch > targetPitch) {
         entityPlayerSP.rotationPitch = MathHelper.clamp_float((float)(entityPlayerSP.rotationPitch - this.verticalUp.getValue()), targetPitch, 99999.0F);
      }
   }

   private List<Entity> findCandidates() {
      return (List<Entity>)this.minecraft
         .theWorld
         .getLoadedEntityList()
         .stream()
         .filter(entity -> this.minecraft.thePlayer.getDistanceToEntity(entity) <= this.reach.getValue() && this.isValidTarget(entity))
         .sorted(Comparator.comparingDouble(object -> ((Entity)object).getDistanceToEntity(this.minecraft.thePlayer)).reversed())
         .collect(Collectors.toCollection(ObjectArrayList::new));
   }

   public static double[] getRotationsTo(Entity entity) {
      if (entity == null) {
         return null;
      } else {
         EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
         double d = entity.posX - entityPlayerSP.posX;
         double d2 = entity.posY + entity.getEyeHeight() * 0.9 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
         double d3 = entity.posZ - entityPlayerSP.posZ;
         return RotationUtils.getRotationsForDelta(d, d3, d2);
      }
   }

   private boolean isValidTarget(Entity entity) {
      return entity != this.minecraft.thePlayer && entity.isEntityAlive();
   }

   public AimAssist(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.comparator = Comparator.comparingDouble(entity -> getRotationsTo(entity)[0]);
      this.reach = DoubleValue.createDoubleValue(3.0).minimum(1.0).maximum(6.0);
      this.aimDelay = LongValue.createLongValue(0L).minimum(0L).maximum(1000L);
      this.height = DoubleValue.createDoubleValue(3.5).minimum(-8.0).maximum(8.0);
      this.horizontalLeft = DoubleValue.createDoubleValue(1.0).minimum(0.0).maximum(5.0);
      this.horizontalRight = DoubleValue.createDoubleValue(1.0).minimum(0.0).maximum(5.0);
      this.verticalUp = DoubleValue.createDoubleValue(1.0).minimum(0.0).maximum(5.0);
      this.verticalDown = DoubleValue.createDoubleValue(1.0).minimum(0.0).maximum(5.0);
      this.onlyAxeSword = BooleanValue.createBooleanValue(false);
      this.rayTrace = BooleanValue.createBooleanValue(false);
      this.clickAim = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("REACH", "Reach", SettingType.SLIDER, this, this.reach, 0.1));
      ModuleSettings.register(new ModuleSetting("AIM_DELAY", "Aim Delay", SettingType.SLIDER, this, this.aimDelay, 50.0));
      ModuleSettings.register(new ModuleSetting("HEIGHT", "Height", SettingType.SLIDER, this, this.height, 1.0));
      ModuleSettings.register(new ModuleSetting("H_LEFT", "Horizontal Left", SettingType.SLIDER, this, this.horizontalLeft, 0.1));
      ModuleSettings.register(new ModuleSetting("H_RIGHT", "Horizontal Right", SettingType.SLIDER, this, this.horizontalRight, 0.1));
      ModuleSettings.register(new ModuleSetting("V_UP", "Vertical Up", SettingType.SLIDER, this, this.verticalUp, 0.1));
      ModuleSettings.register(new ModuleSetting("V_DOWN", "Vertical Down", SettingType.SLIDER, this, this.verticalDown, 0.1));
      ModuleSettings.register(new ModuleSetting("ONLY_AXESWORD", "Only Sword/Axe", SettingType.CHECKBOX, this, this.onlyAxeSword));
      ModuleSettings.register(new ModuleSetting("RAYTRACE", "Raytrace", SettingType.CHECKBOX, this, this.rayTrace));
      ModuleSettings.register(new ModuleSetting("CLICKAIM", "Click Aim", SettingType.CHECKBOX, this, this.clickAim));
   }
}
