package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import javax.crypto.Cipher;
import javax.crypto.ShortBufferException;

public class NettyEncryptionTranslator {
   private byte[] inputBuffer = new byte[0];
   private final Cipher cipher;
   private byte[] outputBuffer = new byte[0];

   public void cipher(ByteBuf byteBuf, ByteBuf byteBuf2) throws ShortBufferException {
      int n = byteBuf.readableBytes();
      byte[] bArray = this.readBytes(byteBuf);
      int n2 = this.cipher.getOutputSize(n);
      if (this.outputBuffer.length < n2) {
         this.outputBuffer = new byte[n2];
      }

      byteBuf2.writeBytes(this.outputBuffer, 0, this.cipher.update(bArray, 0, n, this.outputBuffer));
   }

   public NettyEncryptionTranslator(Cipher cipher) {
      this.cipher = cipher;
   }

   public ByteBuf decipher(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws ShortBufferException {
      int n = byteBuf.readableBytes();
      byte[] bArray = this.readBytes(byteBuf);
      ByteBuf byteBuf2 = channelHandlerContext.alloc().heapBuffer(this.cipher.getOutputSize(n));
      byteBuf2.writerIndex(this.cipher.update(bArray, 0, n, byteBuf2.array(), byteBuf2.arrayOffset()));
      return byteBuf2;
   }

   private byte[] readBytes(ByteBuf byteBuf) {
      int n = byteBuf.readableBytes();
      if (this.inputBuffer.length < n) {
         this.inputBuffer = new byte[n];
      }

      byteBuf.readBytes(this.inputBuffer, 0, n);
      return this.inputBuffer;
   }
}
