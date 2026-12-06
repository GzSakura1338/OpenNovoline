package net.minecraft.client.network;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterables;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

public class OldServerPinger$2$1 extends SimpleChannelInboundHandler<ByteBuf> {
   public final OldServerPingerChannelInitializer oldServerPingerChannelInitializer;

   @Override
   public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
      super.channelActive(channelHandlerContext);
      ByteBuf byteBuf = Unpooled.buffer();

      try {
         byteBuf.writeByte(254);
         byteBuf.writeByte(1);
         byteBuf.writeByte(250);
         char[] cArray = "MC|PingHost".toCharArray();
         byteBuf.writeShort(cArray.length);

         for (char c : cArray) {
            byteBuf.writeChar(c);
         }

         byteBuf.writeShort(7 + 2 * this.oldServerPingerChannelInitializer.serverAddress.getIP().length());
         byteBuf.writeByte(127);
         cArray = this.oldServerPingerChannelInitializer.serverAddress.getIP().toCharArray();
         byteBuf.writeShort(cArray.length);

         for (char c2 : cArray) {
            byteBuf.writeChar(c2);
         }

         byteBuf.writeInt(this.oldServerPingerChannelInitializer.serverAddress.getPort());
         channelHandlerContext.channel().writeAndFlush(byteBuf).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
      } finally {
         byteBuf.release();
      }
   }

   public OldServerPinger$2$1(OldServerPingerChannelInitializer oldServerPingerChannelInitializer) {
      this.oldServerPingerChannelInitializer = oldServerPingerChannelInitializer;
   }

   public void channelRead0(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws Exception {
      short s = byteBuf.readUnsignedByte();
      if (s == 255) {
         String string = new String(byteBuf.readBytes(byteBuf.readShort() * 2).array(), Charsets.UTF_16BE);
         String[] stringArray = Iterables.toArray(OldServerPinger.getPING_RESPONSE_SPLITTER().split(string), String.class);
         if ("§1".equals(stringArray[0])) {
            MathHelper.parseIntWithDefault(stringArray[1], 0);
            String string2 = stringArray[2];
            String string3 = stringArray[3];
            int n = MathHelper.parseIntWithDefault(stringArray[4], -1);
            int n2 = MathHelper.parseIntWithDefault(stringArray[5], -1);
            this.oldServerPingerChannelInitializer.serverData.version = -1;
            this.oldServerPingerChannelInitializer.serverData.gameVersion = string2;
            this.oldServerPingerChannelInitializer.serverData.serverMOTD = string3;
            this.oldServerPingerChannelInitializer.serverData.populationInfo = EnumChatFormatting.GRAY
               + ""
               + n
               + ""
               + EnumChatFormatting.DARK_GRAY
               + "/"
               + EnumChatFormatting.GRAY
               + n2;
         }
      }

      channelHandlerContext.close();
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) throws Exception {
      channelHandlerContext.close();
   }
}
