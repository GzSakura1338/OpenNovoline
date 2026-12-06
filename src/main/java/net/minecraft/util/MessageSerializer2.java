package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.network.PacketBuffer;
import org.jetbrains.annotations.NotNull;

public class MessageSerializer2 extends MessageToByteEncoder<ByteBuf> {
   public void encode(@NotNull ChannelHandlerContext channelHandlerContext, @NotNull ByteBuf byteBuf, @NotNull ByteBuf byteBuf2) throws Exception {
      int n = byteBuf.readableBytes();
      int n2 = PacketBuffer.getVarIntSize(n);
      if (n2 > 3) {
         throw new IllegalArgumentException("unable to fit " + n + " into " + 3);
      } else {
         PacketBuffer packetBuffer = new PacketBuffer(byteBuf2);
         packetBuffer.ensureWritable(n2 + n);
         packetBuffer.computePacketBuffer(n);
         packetBuffer.writeBytes(byteBuf, byteBuf.readerIndex(), n);
      }
   }
}
