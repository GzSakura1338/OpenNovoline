package wtf.novoline.module.combat;

import wtf.novoline.event.WorldEntityAction;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.WorldEntityEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public final class AntiBot extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("anti-staff")
   private BooleanValue antiStaff = BooleanValue.createBooleanValue(true);

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if ((!ServerUtils.isOnHypixel() || !ServerUtils.isPlaying(HypixelGame.LOBBY)) && packetEvent.getPacketDirection().equals(PacketDirection.INCOMING)) {
         if (packetEvent.getPacket() instanceof S18PacketEntityTeleport) {
            S18PacketEntityTeleport s18PacketEntityTeleport = (S18PacketEntityTeleport)packetEvent.getPacket();
            EntityPlayer entityPlayer = (EntityPlayer)this.minecraft.theWorld.getEntityByID(s18PacketEntityTeleport.getEntityId());
            if (entityPlayer instanceof EntityPlayer
               && entityPlayer.isInvisible()
               && entityPlayer.ticksExisted > 3
               && this.minecraft.theWorld.getPlayerEntities().contains(entityPlayer)
               && !this.checkEntityPlayer(entityPlayer)) {
               this.minecraft.theWorld.removeEntity(entityPlayer);
            }
         }

         if (packetEvent.getPacket() instanceof S0CPacketSpawnPlayer) {
            S0CPacketSpawnPlayer s0CPacketSpawnPlayer = (S0CPacketSpawnPlayer)packetEvent.getPacket();
            EntityPlayer entityPlayer2 = (EntityPlayer)this.minecraft.theWorld.getEntityByID(s0CPacketSpawnPlayer.getEntityID());
            double d = s0CPacketSpawnPlayer.getX() / 32.0;
            double d2 = s0CPacketSpawnPlayer.getY() / 32.0;
            double d3 = s0CPacketSpawnPlayer.getZ() / 32.0;
            double d4 = this.minecraft.thePlayer.posX - d;
            double d5 = this.minecraft.thePlayer.posY - d2;
            double d6 = this.minecraft.thePlayer.posZ - d3;
            double d7 = Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
            if (this.minecraft.theWorld.getPlayerEntities().contains(entityPlayer2)
               && d7 <= 17.0
               && !entityPlayer2.equals(this.minecraft.thePlayer)
               && d != this.minecraft.thePlayer.posX
               && d2 != this.minecraft.thePlayer.posY
               && d3 != this.minecraft.thePlayer.posZ) {
               this.minecraft.theWorld.removeEntity(entityPlayer2);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.setSuffix(ServerUtils.isOnHypixel() ? "Hypixel" : "Packet");
   }

   private boolean checkEntity(Entity entity) {
      String formattedText = entity.getDisplayName().getFormattedText();
      if (entity instanceof EntityPlayer) {
         EntityPlayer entityPlayer = (EntityPlayer)entity;
         return entityPlayer.intValue10 < 150;
      } else {
         return !formattedText.startsWith("§") && formattedText.endsWith("§r") ? true : formattedText.contains("[NPC]");
      }
   }

   private boolean checkEntityPlayer(EntityPlayer entityPlayer) {
      return this.minecraft.ingameGUI.getTabList().getList().contains(NetHandlerPlayClient.getPlayerInfo(entityPlayer.getGameProfile().getId()));
   }

   public AntiBot(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("AB_ANTI_STAFF", "Anti Staff", SettingType.CHECKBOX, this, this.antiStaff));
   }

   @EventTarget
   public void onRunTick(RunTickEvent runTickEvent) {
      this.setSuffix(ServerUtils.isOnHypixel() ? "Hypixel" : "Packet");
      if (ServerUtils.isOnHypixel() && !ServerUtils.isPlaying(HypixelGame.LOBBY)) {
         for (EntityPlayer entityPlayer : this.minecraft.theWorld.getPlayerEntities()) {
            if (entityPlayer != this.minecraft.thePlayer && entityPlayer != null) {
               String formattedText = entityPlayer.getDisplayName().getFormattedText();
               if (!this.checkEntityPlayer(entityPlayer)
                  && !formattedText.toLowerCase().contains("[npc")
                  && formattedText.startsWith("§")
                  && entityPlayer.isEntityAlive()
                  && !this.checkEntity(entityPlayer)
                  && entityPlayer.isInvisible()) {
                  this.minecraft.theWorld.removeEntity(entityPlayer);
               }
            }
         }
      }
   }

   @EventTarget
   public void onWorldEntity(WorldEntityEvent worldEntityEvent) {
      if (this.antiStaff.getValue()
         && worldEntityEvent.getAction() == WorldEntityAction.ADD
         && worldEntityEvent.getEntity() instanceof EntityPlayer
         && worldEntityEvent.getEntity() != this.minecraft.thePlayer) {
      }
   }
}
