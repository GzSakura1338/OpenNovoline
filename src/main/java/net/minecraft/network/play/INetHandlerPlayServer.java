package net.minecraft.network.play;

import cc.novoline.misc.PacketImpl;
import net.minecraft.network.INetHandler;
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
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;

public interface INetHandlerPlayServer extends INetHandler {
   void handleSpectate(C18PacketSpectate c18PacketSpectate);

   void processPlayerBlockPlacement(C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement);

   void processVanilla250Packet(C17PacketCustomPayload c17PacketCustomPayload);

   void processUpdateSign(C12PacketUpdateSign c12PacketUpdateSign);

   void processKeepAlive(C00PacketKeepAlive c00PacketKeepAlive);

   void processUseEntity(C02PacketUseEntity c02PacketUseEntity);

   void processPlayerDigging(C07PacketPlayerDigging c07PacketPlayerDigging);

   void processPlayer(C03PacketPlayer c03PacketPlayer);

   void processTabComplete(C14PacketTabComplete c14PacketTabComplete);

   void processConfirmTransaction(C0FPacketConfirmTransaction c0FPacketConfirmTransaction);

   void processChatMessage(C01PacketChatMessage c01PacketChatMessage);

   void processPlayerAbilities(C13PacketPlayerAbilities c13PacketPlayerAbilities);

   void processEnchantItem(C11PacketEnchantItem c11PacketEnchantItem);

   void processClientSettings(C15PacketClientSettings c15PacketClientSettings);

   void processEntityAction(C0BPacketEntityAction c0BPacketEntityAction);

   void handleAnimation(C0APacketAnimation c0APacketAnimation);

   void processInput(C0CPacketInput c0CPacketInput);

   void processHeldItemChange(C09PacketHeldItemChange c09PacketHeldItemChange);

   void handleAnimation(PacketImpl packetImpl);

   void processClickWindow(C0EPacketClickWindow c0EPacketClickWindow);

   void processCloseWindow(C0DPacketCloseWindow c0DPacketCloseWindow);

   void processCreativeInventoryAction(C10PacketCreativeInventoryAction c10PacketCreativeInventoryAction);

   void processClientStatus(C16PacketClientStatus c16PacketClientStatus);

   void handleResourcePackStatus(C19PacketResourcePackStatus c19PacketResourcePackStatus);
}
