package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.CorruptedFrameException;
import java.util.List;
import net.minecraft.network.PacketBuffer;

public class MessageDeserializer2 extends ByteToMessageDecoder {
   @Override
   public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
      byteBuf.markReaderIndex();
      byte[] bArray = new byte[3];

      for (int i = 0; i < bArray.length; i++) {
         if (!byteBuf.isReadable()) {
            byteBuf.resetReaderIndex();
            return;
         }

         bArray[i] = byteBuf.readByte();
         if (bArray[i] >= 0) {
            PacketBuffer packetBuffer = new PacketBuffer(Unpooled.wrappedBuffer(bArray));

            try {
               int n = packetBuffer.readVarIntFromBuffer();
               if (byteBuf.readableBytes() < n) {
                  byteBuf.resetReaderIndex();
                  return;
               }

               list.add(byteBuf.readBytes(n));
            } finally {
               packetBuffer.release();
            }

            return;
         }
      }

      throw new CorruptedFrameException("length wider than 21-bit");
   }
}
