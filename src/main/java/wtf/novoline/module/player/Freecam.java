package wtf.novoline.module.player;

import wtf.novoline.event.BlockCollisionEvent;
import wtf.novoline.event.PushOutOfBlocksEvent;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.exploits.Blink;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.FloatValue;

public final class Freecam extends Module {
   private static final Map MAP = new HashMap(13);
   private EntityOtherPlayerMP entityOtherPlayerMP;
   public static boolean flag;
   @ConfigKey("freecam-speed")
   private final FloatValue freecamSpeed = FloatValue.createFloatValue(4.0F).minimum(0.5F).maximum(5.0F);

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      String string = ChestStealer.createText();
      if (packetEvent.getPacketDirection().equals(PacketDirection.OUTGOING) && packetEvent.getPacket() instanceof C03PacketPlayer) {
         packetEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         this.minecraft.thePlayer.noClip = true;
      }
   }

   @Override
   public void onEnable() {
      ChestStealer.createText();
      if (this.minecraft.thePlayer != null) {
         this.disableConflicting(Blink.class);
         flag = true;
         this.entityOtherPlayerMP = new EntityOtherPlayerMP(this.minecraft.theWorld, this.minecraft.thePlayer.getGameProfile());
         this.entityOtherPlayerMP.inventory = this.minecraft.thePlayer.inventory;
         this.entityOtherPlayerMP.inventoryContainer = this.minecraft.thePlayer.inventoryContainer;
         this.entityOtherPlayerMP
            .setPositionAndRotation(
               this.minecraft.thePlayer.posX,
               this.minecraft.thePlayer.posY,
               this.minecraft.thePlayer.posZ,
               this.minecraft.thePlayer.rotationYaw,
               this.minecraft.thePlayer.rotationPitch
            );
         this.entityOtherPlayerMP.rotationYawHead = this.minecraft.thePlayer.rotationYawHead;
         this.entityOtherPlayerMP.setEntityUniqueID(this.minecraft.thePlayer.getUniqueID());
         this.minecraft.theWorld.addEntityToWorld(this.entityOtherPlayerMP.getEntityId(), this.entityOtherPlayerMP);
      }
   }

   public Freecam(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      ModuleSettings.register(new ModuleSetting("FC_SPEED", "Speed", SettingType.SLIDER, this, this.freecamSpeed, 0.5));
   }

   @EventTarget
   public void onPushOutOfBlocks(PushOutOfBlocksEvent pushOutOfBlocksEvent) {
      pushOutOfBlocksEvent.setCancelled(true);
   }

   @EventTarget
   public void onBlockCollision(BlockCollisionEvent blockCollisionEvent) {
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      ChestStealer.createText();
      float f = this.freecamSpeed.getValue();
      if (this.minecraft.thePlayer.getMovementInput().isEnabled()) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = f);
      } else if (this.minecraft.thePlayer.getMovementInput().isEnabled2()) {
         playerMoveEvent.setSpeed(this.minecraft.thePlayer.motionY = -f);
      }

      playerMoveEvent.setMoveSpeed(f);
   }

   @Override
   public void onDisable() {
      String string = ChestStealer.createText();
      if (this.entityOtherPlayerMP != null) {
         this.minecraft
            .thePlayer
            .setPositionAndRotation(
               this.entityOtherPlayerMP.posX,
               this.entityOtherPlayerMP.posY,
               this.entityOtherPlayerMP.posZ,
               this.entityOtherPlayerMP.rotationYaw,
               this.entityOtherPlayerMP.rotationPitch
            );
         this.minecraft.theWorld.setNumber(this.entityOtherPlayerMP.getEntityId());
      }

      this.minecraft.thePlayer.noClip = false;
      flag = false;
   }

   public EntityOtherPlayerMP getEntityOtherPlayerMP() {
      return this.entityOtherPlayerMP;
   }
}
