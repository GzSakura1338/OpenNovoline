package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.io.IOException;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

public class MessageSerializer extends MessageToByteEncoder<Packet> {
   private static final Logger logger = LogManager.getLogger();
   private static final Marker RECEIVED_PACKET_MARKER = MarkerManager.getMarker("PACKET_SENT", NetworkManager.logMarkerPackets);
   private final EnumPacketDirection direction;

   public MessageSerializer(@NotNull EnumPacketDirection direction) {
      this.direction = direction;
   }

   public void encode(@NotNull ChannelHandlerContext channelHandlerContext, @NotNull Packet packet, @NotNull ByteBuf byteBuf) throws Exception {
      EnumConnectionState enumConnectionState = channelHandlerContext.channel().attr(NetworkManager.attrKeyConnectionState).get();
      Integer integer = enumConnectionState.getPacketId(this.direction, packet);
      if (logger.isDebugEnabled()) {
         logger.debug(RECEIVED_PACKET_MARKER, "OUT: [{}:{}] {}", enumConnectionState, integer, packet.getClass().getName());
      }

      if (integer == null) {
         throw new IOException("Can't serialize unregistered packet");
      } else {
         PacketBuffer packetBuffer = new PacketBuffer(byteBuf);
         packetBuffer.computePacketBuffer(integer);

         try {
            packet.writePacketData(packetBuffer);
         } catch (Throwable throwable) {
            logger.error(throwable);
         }
      }
   }
}
