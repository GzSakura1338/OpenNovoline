package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.util.zip.Deflater;

public class NettyCompressionEncoder extends MessageToByteEncoder<ByteBuf> {
   private int threshold;
   private final byte[] buffer = new byte[8192];
   private final Deflater deflater;

   public void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, ByteBuf byteBuf2) throws Exception {
      int n = byteBuf.readableBytes();
      PacketBuffer packetBuffer = new PacketBuffer(byteBuf2);
      if (n < this.threshold) {
         packetBuffer.computePacketBuffer(0);
         packetBuffer.writeBytes(byteBuf);
      } else {
         byte[] bArray = new byte[n];
         byteBuf.readBytes(bArray);
         packetBuffer.computePacketBuffer(bArray.length);
         this.deflater.setInput(bArray, 0, n);
         this.deflater.finish();

         while (!this.deflater.finished()) {
            int n2 = this.deflater.deflate(this.buffer);
            packetBuffer.writeBytes(this.buffer, 0, n2);
         }

         this.deflater.reset();
      }
   }

   public void setCompressionTreshold(int n) {
      this.threshold = n;
   }

   public NettyCompressionEncoder(int threshold) {
      this.threshold = threshold;
      this.deflater = new Deflater();
   }
}
