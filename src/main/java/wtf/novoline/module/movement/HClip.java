package wtf.novoline.module.movement;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;

public class HClip extends Module {
   private static final Map MAP = new HashMap(13);
   private int intValue;
   @ConfigKey("mode")
   private StringValue mode = StringValue.createStringValue("Basic").computeStringValue("Basic", "Toggle");

   @Override
   public void onDisable() {
      this.minecraft.timer.timerSpeed = 1.0F;
   }

   public HClip(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("HCLIP_MODE", "Mode", SettingType.COMBOBOX, this, this.mode));
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         double d = this.minecraft.thePlayer.posX;
         double d2 = this.minecraft.thePlayer.posY;
         double d3 = this.minecraft.thePlayer.posZ;
         if (this.mode.checkText2("Toggle")) {
            double d4 = -MathHelper.calculateAmount(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
            double d5 = MathHelper.calculateAmount2(Math.toRadians(this.minecraft.thePlayer.getMoveYaw()));
            this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d + d4 * 7.5, d2 - 1.75, d3 + d5 * 7.5, true));
            this.minecraft.thePlayer.setPosition(d + d4 * 7.5, d2 - 1.75, d3 + d5 * 7.5);
            this.toggle();
         } else {
            this.minecraft.timer.timerSpeed = 0.5F;
            this.minecraft.thePlayer.cameraYaw = 0.1F;
            this.intValue++;
            if (this.intValue > 12) {
               this.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(d, d2 - 1.75, d3, true));
               this.minecraft.thePlayer.setPosition(d, d2 - 1.75, d3);
               this.intValue = 0;
            }
         }

         this.minecraft.thePlayer.motionY = 0.0;
         motionUpdateEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (this.mode.checkText2("Toggle")) {
         playerMoveEvent.setMoveSpeed(0.0);
      } else {
         playerMoveEvent.setMoveSpeed(this.minecraft.thePlayer.getBaseMoveSpeed(true) * 2.0);
      }
   }

   @Override
   public void onEnable() {
      this.intValue = 0;
   }
}
