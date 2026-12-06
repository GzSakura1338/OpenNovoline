package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2BPacketChangeGameState implements Packet<INetHandlerPlayClient> {
   public static final String[] MESSAGE_NAMES = new String[]{"tile.bed.notValid"};
   private int state;
   private float value;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.state);
      packetBuffer.writeFloat(this.value);
   }

   public int getGameState() {
      return this.state;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.state = packetBuffer.readUnsignedByte();
      this.value = packetBuffer.readFloat();
   }

   public S2BPacketChangeGameState() {
   }

   public S2BPacketChangeGameState(int state, float value) {
      this.state = state;
      this.value = value;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleChangeGameState(this);
   }

   public float getValue() {
      return this.value;
   }
}
