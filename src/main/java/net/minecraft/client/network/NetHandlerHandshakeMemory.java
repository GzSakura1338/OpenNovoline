package net.minecraft.client.network;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.INetHandlerHandshakeServer;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.NetHandlerLoginServer;
import net.minecraft.util.IChatComponent;

public class NetHandlerHandshakeMemory implements INetHandlerHandshakeServer {
   private final NetworkManager networkManager;
   private final MinecraftServer mcServer;

   public NetHandlerHandshakeMemory(MinecraftServer mcServer, NetworkManager networkManager) {
      this.mcServer = mcServer;
      this.networkManager = networkManager;
   }

   @Override
   public void processHandshake(C00Handshake c00Handshake) {
      this.networkManager.setConnectionState(c00Handshake.getRequestedState());
      this.networkManager.setNetHandler(new NetHandlerLoginServer(this.mcServer, this.networkManager));
   }

   @Override
   public void onDisconnect(IChatComponent iChatComponent) {
   }
}
