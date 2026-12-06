package wtf.novoline.module.player;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public final class AntiVoid extends Module {
   private static final Map MAP = new HashMap(13);
   private double doubleValue;
   private List<Packet> list;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Basic", "Blink");
   private boolean flag;
   @ConfigKey("fall-dist")
   private final IntegerValue fallDist = IntegerValue.createIntegerValue(20).minimum(5).maximum(50);
   @ConfigKey("void-check")
   private final BooleanValue voidCheck = BooleanValue.createBooleanValue(true);

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
   }

   public AntiVoid(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.list = new ArrayList();
      ModuleSettings.register(new ModuleSetting("AV_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
      ModuleSettings.register(new ModuleSetting("AV_FALL_DISTANCE", "Fall Distance", SettingType.SLIDER, this, this.fallDist, 1.0));
      ModuleSettings.register(
         new ModuleSetting("AV_VOID_CHECK", "Void Check", SettingType.CHECKBOX, this, this.voidCheck, () -> this.mode.checkText2("Basic"))
      );
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      String string = ChestStealer.createText();
      if (packetEvent.getPacketDirection() == PacketDirection.OUTGOING && packetEvent.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer c03PacketPlayer = (C03PacketPlayer)packetEvent.getPacket();
         if (this.mode.checkText2("Basic")) {
            if (c03PacketPlayer.isMoving()
               && this.minecraft.thePlayer.fallDistance > this.fallDist.getValue().intValue()
               && (!this.voidCheck.getValue() || !this.minecraft.thePlayer.handleWaterMovement())) {
               c03PacketPlayer.setY(c03PacketPlayer.getPositionY() + this.minecraft.thePlayer.fallDistance);
            }

            return;
         }

         if (Modules.SCAFFOLD.<Module>getModule().isEnabled() || Modules.LONGJUMP.<Module>getModule().isEnabled()) {
            return;
         }

         if (this.minecraft.thePlayer.onGround) {
            this.doubleValue = this.minecraft.thePlayer.posX;
            this.doubleValue4 = this.minecraft.thePlayer.posY;
            this.doubleValue3 = this.minecraft.thePlayer.posZ;
         }

         if (this.minecraft.thePlayer.motionY < -0.0785 && !this.minecraft.thePlayer.handleWaterMovement()) {
            this.list.add(packetEvent.getPacket());
            packetEvent.setCancelled(true);
            if (this.minecraft.thePlayer.fallDistance > this.fallDist.getValue().intValue()) {
               this.minecraft.thePlayer.setPosition(this.doubleValue, this.doubleValue4, this.doubleValue3);
               this.list.clear();
            }
         } else if (!this.list.isEmpty()) {
            this.list.forEach(this::sendPacketSilently);
            this.list.clear();
         }
      }
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(this.mode.getValue());
   }

   @Override
   public void onEnable() {
      this.setSuffix(this.mode.getValue());
   }
}
