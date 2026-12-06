package net.minecraft.network;

import java.io.IOException;

public interface Packet<T extends INetHandler> {
   void writePacketData(PacketBuffer packetBuffer) throws IOException;

   void processPacket(T t);

   void readPacketData(PacketBuffer packetBuffer) throws IOException;
}
