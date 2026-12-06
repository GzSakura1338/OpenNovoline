package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class NettyCompressionDecoder extends ByteToMessageDecoder {
   private int threshold;
   private final Inflater inflater;

   @Override
   public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws DataFormatException, Exception {
      if (byteBuf.readableBytes() != 0) {
         PacketBuffer packetBuffer = new PacketBuffer(byteBuf);
         int n = packetBuffer.readVarIntFromBuffer();
         if (n == 0) {
            list.add(packetBuffer.readBytes(packetBuffer.readableBytes()));
         } else {
            if (n < this.threshold) {
               throw new DecoderException("Badly compressed packet - size of " + n + " is below server threshold of " + this.threshold);
            }

            if (n > 2097152) {
               throw new DecoderException("Badly compressed packet - size of " + n + " is larger than protocol maximum of " + 2097152);
            }

            byte[] bArray = new byte[packetBuffer.readableBytes()];
            packetBuffer.readBytes(bArray);
            this.inflater.setInput(bArray);
            byte[] bArray2 = new byte[n];
            this.inflater.inflate(bArray2);
            list.add(Unpooled.wrappedBuffer(bArray2));
            this.inflater.reset();
         }
      }
   }

   public NettyCompressionDecoder(int threshold) {
      this.threshold = threshold;
      this.inflater = new Inflater();
   }

   public void setCompressionTreshold(int n) {
      this.threshold = n;
   }
}
