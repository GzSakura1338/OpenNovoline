package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class S0APacketUseBed implements Packet<INetHandlerPlayClient> {
   private int playerID;
   private BlockPos bedPos;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleUseBed(this);
   }

   public S0APacketUseBed(EntityPlayer entityPlayer, BlockPos bedPos) {
      this.playerID = entityPlayer.getEntityId();
      this.bedPos = bedPos;
   }

   public EntityPlayer getPlayer(World world) {
      return (EntityPlayer)world.getEntityByID(this.playerID);
   }

   public BlockPos getBedPosition() {
      return this.bedPos;
   }

   public S0APacketUseBed() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.playerID);
      packetBuffer.computePacketBuffer(this.bedPos);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.playerID = packetBuffer.readVarIntFromBuffer();
      this.bedPos = packetBuffer.readBlockPos();
   }
}
