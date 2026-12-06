package net.minecraft.network.handshake.client;

import java.io.IOException;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.handshake.INetHandlerHandshakeServer;

public class C00Handshake implements Packet<INetHandlerHandshakeServer> {
   private EnumConnectionState requestedState;
   private int port;
   private int protocolVersion;
   private String ip;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.protocolVersion = packetBuffer.readVarIntFromBuffer();
      this.ip = packetBuffer.readStringFromBuffer(255);
      this.port = packetBuffer.readUnsignedShort();
      this.requestedState = EnumConnectionState.getById(packetBuffer.readVarIntFromBuffer());
   }

   public String getIp() {
      return this.ip;
   }

   public int getPort() {
      return this.port;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.protocolVersion);
      packetBuffer.writeString(this.ip);
      packetBuffer.writeShort(this.port);
      packetBuffer.computePacketBuffer(this.requestedState.getId());
   }

   public EnumConnectionState getRequestedState() {
      return this.requestedState;
   }

   public C00Handshake(int protocolVersion, String ip, int port, EnumConnectionState requestedState) {
      this.protocolVersion = protocolVersion;
      this.ip = ip;
      this.port = port;
      this.requestedState = requestedState;
   }

   public int getProtocolVersion() {
      return this.protocolVersion;
   }

   public C00Handshake() {
   }

   public void processPacket(INetHandlerHandshakeServer iNetHandlerHandshakeServer) {
      iNetHandlerHandshakeServer.processHandshake(this);
   }
}
