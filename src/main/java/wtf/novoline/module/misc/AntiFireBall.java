package wtf.novoline.module.misc;

import wtf.novoline.event.EventTarget;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.InputTickEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.play.client.C02PacketUseEntity;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.platform.ViaMCP;

public class AntiFireBall extends Module {
   private Timer timer = new Timer();

   @EventTarget
   public void onInputTick(InputTickEvent inputTickEvent) {
      if (this.minecraft.thePlayer != null) {
         for (Entity entity : this.minecraft.theWorld.getLoadedEntityList()) {
            if (entity instanceof EntityFireball
               && entity.ticksExisted > 7
               && this.minecraft.thePlayer.getDistanceToEntity(entity) < 6.0F
               && this.timer.hasElapsed(70L)) {
               if (ViaMCP.getViaMCP().getVersion() > 47) {
                  this.sendPacketSilently(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
                  this.minecraft.thePlayer.swingItem();
               } else {
                  this.minecraft.thePlayer.swingItem();
                  this.sendPacketSilently(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
               }

               this.timer.reset();
            }
         }
      }
   }

   public AntiFireBall(@NotNull ModuleManager moduleManager, @NotNull ModuleCategory moduleCategory, @NotNull String name, @NotNull String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }
}
