package wtf.novoline.module;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.EventState;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.player.ChestStealer;

public class FastUse extends Module {
   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix("NCP");
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      ChestStealer.createText();
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         double d = this.minecraft.thePlayer.posX;
         double d2 = this.minecraft.thePlayer.posY;
         double d3 = this.minecraft.thePlayer.posZ;
         float f = this.minecraft.thePlayer.rotationYaw;
         float f2 = this.minecraft.thePlayer.rotationPitch;
         boolean flag = this.minecraft.thePlayer.onGround;
         if (this.minecraft.thePlayer.isUsingItem()
            && (this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemPotion || this.minecraft.thePlayer.getHeldItem().getItem() instanceof ItemFood)
            )
          {
            this.sendPacketSilently(new C03PacketPlayer.C04PacketPlayerPosition(d, d2, d3, flag));
            this.sendPacketSilently(new C03PacketPlayer.C06PacketPlayerPosLook(d, d2, d3, f, f2, flag));
            this.sendPacketSilently(new C03PacketPlayer.C04PacketPlayerPosition(d, d2, d3, flag));
            this.sendPacketSilently(new C03PacketPlayer.C06PacketPlayerPosLook(d, d2, d3, f, f2, flag));
         }
      }
   }

   @Override
   public void onEnable() {
      this.setSuffix("NCP");
   }

   public FastUse(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }
}
