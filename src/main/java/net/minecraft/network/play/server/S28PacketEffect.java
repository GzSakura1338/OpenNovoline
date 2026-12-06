package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S28PacketEffect implements Packet<INetHandlerPlayClient> {
   private int soundType;
   private BlockPos soundPos;
   private int soundData;
   private boolean serverWide;

   public int getSoundData() {
      return this.soundData;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.soundType = packetBuffer.readInt();
      this.soundPos = packetBuffer.readBlockPos();
      this.soundData = packetBuffer.readInt();
      this.serverWide = packetBuffer.readBoolean();
   }

   public BlockPos getSoundPos() {
      return this.soundPos;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.soundType);
      packetBuffer.computePacketBuffer(this.soundPos);
      packetBuffer.writeInt(this.soundData);
      packetBuffer.writeBoolean(this.serverWide);
   }

   public int getSoundType() {
      return this.soundType;
   }

   public boolean isSoundServerwide() {
      return this.serverWide;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEffect(this);
   }

   public S28PacketEffect(int soundType, BlockPos soundPos, int soundData, boolean serverWide) {
      this.soundType = soundType;
      this.soundPos = soundPos;
      this.soundData = soundData;
      this.serverWide = serverWide;
   }

   public S28PacketEffect() {
   }
}
