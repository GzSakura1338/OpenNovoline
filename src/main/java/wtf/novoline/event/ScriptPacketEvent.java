package wtf.novoline.event;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import wtf.novoline.script.packet.ChatMessageWrapper;
import wtf.novoline.script.packet.ClickWindowWrapper;
import wtf.novoline.script.packet.ConfirmTransactionWrapper;
import wtf.novoline.script.packet.InputWrapper;
import wtf.novoline.script.packet.KeepAliveWrapper;
import wtf.novoline.script.packet.OtherPacketWrapper;
import wtf.novoline.script.packet.PlayerAbilitiesWrapper;
import wtf.novoline.script.packet.PlayerLookWrapper;
import wtf.novoline.script.packet.PlayerPosLookWrapper;
import wtf.novoline.script.packet.PlayerPositionWrapper;
import wtf.novoline.script.packet.PlayerWrapper;
import wtf.novoline.script.packet.ScriptPacket;
import wtf.novoline.script.packet.ServerPosLookWrapper;
import wtf.novoline.script.packet.SpectateWrapper;
import wtf.novoline.script.packet.UseEntityWrapper;
import wtf.novoline.utils.Vec3d;

public class ScriptPacketEvent extends CancellableEvent implements Event {
   private final PacketDirection packetDirection;
   private Packet<?> packet;

   public ScriptPacketEvent(Packet<?> packet, PacketDirection packetDirection) {
      this.packetDirection = packetDirection;
      this.packet = packet;
   }

   @ScriptApi
   public ScriptPacket<?> getPacketWrapper() {
      if (this.packet instanceof C03PacketPlayer.C04PacketPlayerPosition) {
         return new PlayerPositionWrapper((C03PacketPlayer.C04PacketPlayerPosition)this.packet);
      } else if (this.packet instanceof C03PacketPlayer.C05PacketPlayerLook) {
         return new PlayerLookWrapper((C03PacketPlayer.C05PacketPlayerLook)this.packet);
      } else if (this.packet instanceof C03PacketPlayer.C06PacketPlayerPosLook) {
         return new PlayerPosLookWrapper((C03PacketPlayer.C06PacketPlayerPosLook)this.packet);
      } else if (this.packet instanceof C03PacketPlayer) {
         return new PlayerWrapper((C03PacketPlayer)this.packet);
      } else if (this.packet instanceof C0FPacketConfirmTransaction) {
         return new ConfirmTransactionWrapper((C0FPacketConfirmTransaction)this.packet);
      } else if (this.packet instanceof C02PacketUseEntity) {
         return new UseEntityWrapper((C02PacketUseEntity)this.packet);
      } else if (this.packet instanceof C00PacketKeepAlive) {
         return new KeepAliveWrapper((C00PacketKeepAlive)this.packet);
      } else if (this.packet instanceof C13PacketPlayerAbilities) {
         return new PlayerAbilitiesWrapper((C13PacketPlayerAbilities)this.packet);
      } else if (this.packet instanceof C0CPacketInput) {
         return new InputWrapper((C0CPacketInput)this.packet);
      } else if (this.packet instanceof C0EPacketClickWindow) {
         return new ClickWindowWrapper((C0EPacketClickWindow)this.packet);
      } else if (this.packet instanceof C18PacketSpectate) {
         return new SpectateWrapper((C18PacketSpectate)this.packet);
      } else if (this.packet instanceof S08PacketPlayerPosLook) {
         return new ServerPosLookWrapper((S08PacketPlayerPosLook)this.packet);
      } else {
         return (ScriptPacket<?>)(this.packet instanceof C01PacketChatMessage
            ? new ChatMessageWrapper((C01PacketChatMessage)this.packet)
            : new OtherPacketWrapper(this));
      }
   }

   @ScriptApi
   public void replacePacket(String string, Object... objectArray) {
      Minecraft.getMinecraft();
      if (this.getPacketDirection() == PacketDirection.OUTGOING) {
         switch (string) {
            case "0x04":
               double d = (Double)objectArray[0];
               double d2 = (Double)objectArray[1];
               double d3 = (Double)objectArray[2];
               boolean flag = (Boolean)objectArray[3];
               this.packet = new C03PacketPlayer.C04PacketPlayerPosition(d, d2, d3, flag);
               break;
            case "0x0F":
               switch (objectArray.length) {
                  case 0:
                     this.packet = new C0FPacketConfirmTransaction();
                     return;
                  case 3:
                     int n = (Integer)objectArray[0];
                     short s = (Short)objectArray[1];
                     boolean flag2 = (Boolean)objectArray[2];
                     this.packet = new C0FPacketConfirmTransaction(n, s, flag2);
                     return;
                  default:
                     return;
               }
            case "0x06":
               double d4 = (Double)objectArray[0];
               double d5 = (Double)objectArray[1];
               double d6 = (Double)objectArray[2];
               float f = (Float)objectArray[4];
               float f2 = (Float)objectArray[5];
               boolean flag3 = (Boolean)objectArray[6];
               this.packet = new C03PacketPlayer.C06PacketPlayerPosLook(d4, d5, d6, f, f2, flag3);
               break;
            case "0x05":
               float f3 = (Float)objectArray[0];
               float f4 = (Float)objectArray[1];
               boolean flag4 = (Boolean)objectArray[2];
               this.packet = new C03PacketPlayer.C05PacketPlayerLook(f3, f4, flag4);
               break;
            case "0x03":
               if (objectArray.length == 0) {
                  this.packet = new C03PacketPlayer();
               } else if (objectArray.length == 1) {
                  this.packet = new C03PacketPlayer((Boolean)objectArray[0]);
               }
               break;
            case "0x02":
               Entity entity = (Entity)objectArray[0];
               if (objectArray[1] instanceof C02PacketUseEntity.Action) {
                  this.packet = new C02PacketUseEntity(entity, (C02PacketUseEntity.Action)objectArray[1]);
               } else {
                  Vec3d vec3d = (Vec3d)objectArray[1];
                  this.packet = new C02PacketUseEntity(entity, vec3d);
               }
               break;
            case "0x01":
               this.packet = new C01PacketChatMessage((String)objectArray[0]);
               break;
            case "0x08":
               switch (objectArray.length) {
                  case 0:
                     this.packet = new C08PacketPlayerBlockPlacement();
                     return;
                  case 1:
                     this.packet = new C08PacketPlayerBlockPlacement((ItemStack)objectArray[0]);
                     return;
                  case 6:
                     BlockPos blockPos = (BlockPos)objectArray[0];
                     int n2 = (Integer)objectArray[1];
                     ItemStack itemStack = (ItemStack)objectArray[2];
                     float f5 = (Float)objectArray[3];
                     float f6 = (Float)objectArray[4];
                     float f7 = (Float)objectArray[5];
                     this.packet = new C08PacketPlayerBlockPlacement(blockPos, n2, itemStack, f5, f6, f7);
                     return;
                  default:
                     return;
               }
            case "0x07":
               if (objectArray.length == 0) {
                  this.packet = new C07PacketPlayerDigging();
               } else if (objectArray.length == 3) {
                  C07PacketPlayerDigging.Action action = (C07PacketPlayerDigging.Action)objectArray[0];
                  BlockPos blockPos2 = (BlockPos)objectArray[1];
                  EnumFacing enumFacing = (EnumFacing)objectArray[2];
                  this.packet = new C07PacketPlayerDigging(action, blockPos2, enumFacing);
               }
               break;
            case "0x09":
               if (objectArray.length == 0) {
                  this.packet = new C09PacketHeldItemChange();
               } else if (objectArray.length == 1) {
                  this.packet = new C09PacketHeldItemChange((Integer)objectArray[0]);
               }
               break;
            case "0x0A":
               this.packet = new C0APacketAnimation();
               break;
            case "0x0B":
               if (objectArray.length == 0) {
                  this.packet = new C0BPacketEntityAction();
               } else if (objectArray.length == 1) {
                  Entity entity2 = (Entity)objectArray[0];
                  this.packet = new C0BPacketEntityAction(entity2, (C0BPacketEntityAction.Action)objectArray[1]);
               }
               break;
            case "0x13":
               float f8 = (Float)objectArray[0];
               float f9 = (Float)objectArray[1];
               boolean flag5 = (Boolean)objectArray[2];
               boolean flag6 = (Boolean)objectArray[3];
               boolean flag7 = (Boolean)objectArray[4];
               boolean flag8 = (Boolean)objectArray[5];
               this.packet = new C13PacketPlayerAbilities(f8, f9, flag5, flag6, flag7, flag8);
               break;
            case "0x18":
               if (objectArray.length == 0) {
                  this.packet = new C18PacketSpectate();
               } else {
                  this.packet = new C18PacketSpectate((UUID)objectArray[0]);
               }
               break;
            case "0x0E":
               int n3 = (Integer)objectArray[0];
               int n4 = (Integer)objectArray[1];
               int n5 = (Integer)objectArray[2];
               int n6 = (Integer)objectArray[3];
               ItemStack itemStack2 = (ItemStack)objectArray[4];
               short s2 = (Short)objectArray[5];
               this.packet = new C0EPacketClickWindow(n3, n4, n5, n6, itemStack2, s2);
               break;
            case "0x0C":
               float f10 = (Float)objectArray[0];
               float f11 = (Float)objectArray[1];
               boolean flag9 = (Boolean)objectArray[2];
               boolean flag10 = (Boolean)objectArray[3];
               this.packet = new C0CPacketInput(f10, f11, flag9, flag10);
         }
      }
   }

   public PacketDirection getPacketDirection() {
      return this.packetDirection;
   }

   public static Packet packetOf(ScriptPacketEvent scriptPacketEvent) {
      return scriptPacketEvent.packet;
   }
}
