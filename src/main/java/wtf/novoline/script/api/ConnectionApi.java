package wtf.novoline.script.api;

import java.util.UUID;
import javax.script.ScriptEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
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
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.utils.Vec3d;

public class ConnectionApi {
   private ScriptEngine scriptEngine;

   public ConnectionApi(ScriptEngine scriptEngine) {
      this.scriptEngine = scriptEngine;
   }

   @ScriptApi
   public void sendPacket(String string, Object... objectArray) {
      Minecraft minecraft = Minecraft.getMinecraft();
      switch (string) {
         case "0x04":
            double d = Double.parseDouble(String.valueOf(objectArray[0]));
            double d2 = Double.parseDouble(String.valueOf(objectArray[1]));
            double d3 = Double.parseDouble(String.valueOf(objectArray[2]));
            boolean flag = (Boolean)objectArray[3];
            minecraft.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(d, d2, d3, flag));
            break;
         case "0x0F":
            switch (objectArray.length) {
               case 0:
                  minecraft.thePlayer.sendQueue.addToSendQueue(new C0FPacketConfirmTransaction());
                  return;
               case 3:
                  int n = (Integer)objectArray[0];
                  short s = Short.parseShort(String.valueOf(objectArray[1]));
                  boolean flag2 = (Boolean)objectArray[2];
                  minecraft.thePlayer.sendQueue.addToSendQueue(new C0FPacketConfirmTransaction(n, s, flag2));
                  return;
               default:
                  return;
            }
         case "0x06":
            double d4 = Double.parseDouble(String.valueOf(objectArray[0]));
            double d5 = Double.parseDouble(String.valueOf(objectArray[1]));
            double d6 = Double.parseDouble(String.valueOf(objectArray[2]));
            float f = Float.parseFloat(String.valueOf(objectArray[3]));
            float f2 = Float.parseFloat(String.valueOf(objectArray[4]));
            boolean flag3 = (Boolean)objectArray[5];
            minecraft.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(d4, d5, d6, f, f2, flag3));
            break;
         case "0x05":
            float f3 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f4 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag4 = (Boolean)objectArray[2];
            minecraft.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(f3, f4, flag4));
            break;
         case "0x03":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer((Boolean)objectArray[0]));
            }
            break;
         case "0x02":
            Entity entity = (Entity)objectArray[0];
            if (objectArray[1] instanceof C02PacketUseEntity.Action) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C02PacketUseEntity(entity, (C02PacketUseEntity.Action)objectArray[1]));
            } else {
               Vec3d vec3d = (Vec3d)objectArray[1];
               minecraft.thePlayer.sendQueue.addToSendQueue(new C02PacketUseEntity(entity, vec3d));
            }
            break;
         case "0x01":
            minecraft.thePlayer.sendQueue.addToSendQueue(new C01PacketChatMessage((String)objectArray[0]));
            break;
         case "0x08":
            switch (objectArray.length) {
               case 0:
                  minecraft.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement());
                  return;
               case 1:
                  minecraft.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement((ItemStack)objectArray[0]));
                  return;
               case 6:
                  BlockPos blockPos = (BlockPos)objectArray[0];
                  int n2 = (Integer)objectArray[1];
                  ItemStack itemStack = (ItemStack)objectArray[2];
                  float f5 = Float.parseFloat(String.valueOf(objectArray[3]));
                  float f6 = Float.parseFloat(String.valueOf(objectArray[4]));
                  float f7 = Float.parseFloat(String.valueOf(objectArray[5]));
                  minecraft.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(blockPos, n2, itemStack, f5, f6, f7));
                  return;
               default:
                  return;
            }
         case "0x07":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging());
            } else if (objectArray.length == 3) {
               BlockPos blockPos2 = (BlockPos)objectArray[1];
               EnumFacing enumFacing = (EnumFacing)objectArray[2];
               C07PacketPlayerDigging.Action action = (C07PacketPlayerDigging.Action)objectArray[0];
               minecraft.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(action, blockPos2, enumFacing));
            }
            break;
         case "0x09":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange((Integer)objectArray[0]));
            }
            break;
         case "0x0A":
            minecraft.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            break;
         case "0x0B":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction());
            } else if (objectArray.length == 1) {
               Entity entity2 = (Entity)objectArray[0];
               minecraft.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(entity2, (C0BPacketEntityAction.Action)objectArray[1]));
            }
            break;
         case "0x00":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C00PacketKeepAlive());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C00PacketKeepAlive((Integer)objectArray[0]));
            }
            break;
         case "0x0D":
            minecraft.thePlayer.sendQueue.addToSendQueue(new C0DPacketCloseWindow((Integer)objectArray[0]));
            break;
         case "0x013":
            float f8 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f9 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag5 = (Boolean)objectArray[2];
            boolean flag6 = (Boolean)objectArray[3];
            boolean flag7 = (Boolean)objectArray[4];
            boolean flag8 = (Boolean)objectArray[5];
            minecraft.thePlayer.sendQueue.addToSendQueue(new C13PacketPlayerAbilities(f8, f9, flag5, flag6, flag7, flag8));
            break;
         case "0x0C":
            float f10 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f11 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag9 = (Boolean)objectArray[2];
            boolean flag10 = (Boolean)objectArray[3];
            minecraft.thePlayer.sendQueue.addToSendQueue(new C0CPacketInput(f10, f11, flag9, flag10));
            break;
         case "0x0E":
            int n3 = (Integer)objectArray[0];
            int n4 = (Integer)objectArray[1];
            int n5 = (Integer)objectArray[2];
            int n6 = (Integer)objectArray[3];
            ItemStack itemStack2 = (ItemStack)objectArray[4];
            short s2 = Short.parseShort(String.valueOf(objectArray[5]));
            minecraft.thePlayer.sendQueue.addToSendQueue(new C0EPacketClickWindow(n3, n4, n5, n6, itemStack2, s2));
            break;
         case "0x18":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C18PacketSpectate());
            } else {
               minecraft.thePlayer.sendQueue.addToSendQueue(new C18PacketSpectate((UUID)objectArray[0]));
            }
      }
   }

   @ScriptApi
   public void sendPacketNoEvent(String string, Object... objectArray) {
      Minecraft minecraft = Minecraft.getMinecraft();
      switch (string) {
         case "0x04":
            double d = Double.parseDouble(String.valueOf(objectArray[0]));
            double d2 = Double.parseDouble(String.valueOf(objectArray[1]));
            double d3 = Double.parseDouble(String.valueOf(objectArray[2]));
            boolean flag = (Boolean)objectArray[3];
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C03PacketPlayer.C04PacketPlayerPosition(d, d2, d3, flag));
            break;
         case "0x0F":
            switch (objectArray.length) {
               case 0:
                  minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0FPacketConfirmTransaction());
                  return;
               case 3:
                  int n = (Integer)objectArray[0];
                  short s = Short.parseShort(String.valueOf(objectArray[1]));
                  boolean flag2 = (Boolean)objectArray[2];
                  minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0FPacketConfirmTransaction(n, s, flag2));
                  return;
               default:
                  return;
            }
         case "0x06":
            double d4 = Double.parseDouble(String.valueOf(objectArray[0]));
            double d5 = Double.parseDouble(String.valueOf(objectArray[1]));
            double d6 = Double.parseDouble(String.valueOf(objectArray[2]));
            float f = Float.parseFloat(String.valueOf(objectArray[3]));
            float f2 = Float.parseFloat(String.valueOf(objectArray[4]));
            boolean flag3 = (Boolean)objectArray[5];
            minecraft.thePlayer
               .sendQueue
               .addToSendQueueUnregistered(new C03PacketPlayer.C06PacketPlayerPosLook(d4, d5, d6, f, f2, flag3));
            break;
         case "0x05":
            float f3 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f4 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag4 = (Boolean)objectArray[2];
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C03PacketPlayer.C05PacketPlayerLook(f3, f4, flag4));
            break;
         case "0x03":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C03PacketPlayer());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C03PacketPlayer((Boolean)objectArray[0]));
            }
            break;
         case "0x02":
            Entity entity = (Entity)objectArray[0];
            if (objectArray[1] instanceof C02PacketUseEntity.Action) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C02PacketUseEntity(entity, (C02PacketUseEntity.Action)objectArray[1]));
            } else {
               Vec3d vec3d = (Vec3d)objectArray[1];
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C02PacketUseEntity(entity, vec3d));
            }
            break;
         case "0x01":
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C01PacketChatMessage((String)objectArray[0]));
            break;
         case "0x08":
            switch (objectArray.length) {
               case 0:
                  minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C08PacketPlayerBlockPlacement());
                  return;
               case 1:
                  minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C08PacketPlayerBlockPlacement((ItemStack)objectArray[0]));
                  return;
               case 6:
                  BlockPos blockPos = (BlockPos)objectArray[0];
                  int n2 = (Integer)objectArray[1];
                  ItemStack itemStack = (ItemStack)objectArray[2];
                  float f5 = Float.parseFloat(String.valueOf(objectArray[3]));
                  float f6 = Float.parseFloat(String.valueOf(objectArray[4]));
                  float f7 = Float.parseFloat(String.valueOf(objectArray[5]));
                  minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C08PacketPlayerBlockPlacement(blockPos, n2, itemStack, f5, f6, f7));
                  return;
               default:
                  return;
            }
         case "0x07":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C07PacketPlayerDigging());
            } else if (objectArray.length == 3) {
               BlockPos blockPos2 = (BlockPos)objectArray[1];
               EnumFacing enumFacing = (EnumFacing)objectArray[2];
               C07PacketPlayerDigging.Action action = (C07PacketPlayerDigging.Action)objectArray[0];
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C07PacketPlayerDigging(action, blockPos2, enumFacing));
            }
            break;
         case "0x09":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C09PacketHeldItemChange());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C09PacketHeldItemChange((Integer)objectArray[0]));
            }
            break;
         case "0x0A":
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0APacketAnimation());
            break;
         case "0x0B":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0BPacketEntityAction());
            } else if (objectArray.length == 1) {
               Entity entity2 = (Entity)objectArray[0];
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0BPacketEntityAction(entity2, (C0BPacketEntityAction.Action)objectArray[1]));
            }
            break;
         case "0x00":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C00PacketKeepAlive());
            } else if (objectArray.length == 1) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C00PacketKeepAlive((Integer)objectArray[0]));
            }
            break;
         case "0x0D":
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0DPacketCloseWindow((Integer)objectArray[0]));
            break;
         case "0x013":
            float f8 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f9 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag5 = (Boolean)objectArray[2];
            boolean flag6 = (Boolean)objectArray[3];
            boolean flag7 = (Boolean)objectArray[4];
            boolean flag8 = (Boolean)objectArray[5];
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C13PacketPlayerAbilities(f8, f9, flag5, flag6, flag7, flag8));
            break;
         case "0x0C":
            float f10 = Float.parseFloat(String.valueOf(objectArray[0]));
            float f11 = Float.parseFloat(String.valueOf(objectArray[1]));
            boolean flag9 = (Boolean)objectArray[2];
            boolean flag10 = (Boolean)objectArray[3];
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0CPacketInput(f10, f11, flag9, flag10));
            break;
         case "0x0E":
            int n3 = (Integer)objectArray[0];
            int n4 = (Integer)objectArray[1];
            int n5 = (Integer)objectArray[2];
            int n6 = (Integer)objectArray[3];
            ItemStack itemStack2 = (ItemStack)objectArray[4];
            short s2 = Short.parseShort(String.valueOf(objectArray[5]));
            minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C0EPacketClickWindow(n3, n4, n5, n6, itemStack2, s2));
            break;
         case "0x18":
            if (objectArray.length == 0) {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C18PacketSpectate());
            } else {
               minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(new C18PacketSpectate((UUID)objectArray[0]));
            }
      }
   }
}
