package net.minecraft.network;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.net.InetSocketAddress;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PingResponseHandler extends ChannelInboundHandlerAdapter {
   private static final Logger logger = LogManager.getLogger();
   private final NetworkSystem networkSystem;

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) throws Exception {
      ByteBuf byteBuf = (ByteBuf)object;
      byteBuf.markReaderIndex();
      boolean flag = true;
      boolean flag2 = false /* VF: Semaphore variable */;

      label192: {
         label191: {
            label196: {
               try {
                  flag2 = true;
                  if (byteBuf.readUnsignedByte() == 254) {
                     InetSocketAddress inetSocketAddress = (InetSocketAddress)channelHandlerContext.channel().remoteAddress();
                     MinecraftServer server = this.networkSystem.getServer();
                     int n = byteBuf.readableBytes();
                     switch (n) {
                        case 0:
                           logger.debug("Ping: (<1.3.x) from {}:{}", inetSocketAddress.getAddress(), inetSocketAddress.getPort());
                           String string = String.format("%s§%d§%d", server.getMOTD(), server.getCurrentPlayerCount(), server.getMaxPlayers());
                           this.writeAndFlush(channelHandlerContext, this.getStringBuffer(string));
                           break;
                        case 1:
                           if (byteBuf.readUnsignedByte() != 1) {
                              flag2 = false;
                              break label192;
                           }

                           logger.debug("Ping: (1.4-1.5.x) from {}:{}", inetSocketAddress.getAddress(), inetSocketAddress.getPort());
                           String string2 = String.format(
                              "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
                              127,
                              server.getMinecraftVersion(),
                              server.getMOTD(),
                              server.getCurrentPlayerCount(),
                              server.getMaxPlayers()
                           );
                           this.writeAndFlush(channelHandlerContext, this.getStringBuffer(string2));
                           break;
                        default:
                           boolean flag3 = byteBuf.readUnsignedByte() == 1;
                           flag3 &= byteBuf.readUnsignedByte() == 250;
                           flag3 &= "MC|PingHost".equals(new String(byteBuf.readBytes(byteBuf.readShort() * 2).array(), Charsets.UTF_16BE));
                           int n2 = byteBuf.readUnsignedShort();
                           flag3 &= byteBuf.readUnsignedByte() >= 73;
                           flag3 &= 3 + byteBuf.readBytes(byteBuf.readShort() * 2).array().length + 4 == n2;
                           flag3 &= byteBuf.readInt() <= 65535;
                           flag3 &= byteBuf.readableBytes() == 0;
                           if (!flag3) {
                              flag2 = false;
                              break label191;
                           }

                           logger.debug("Ping: (1.6) from {}:{}", inetSocketAddress.getAddress(), inetSocketAddress.getPort());
                           String string3 = String.format(
                              "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
                              127,
                              server.getMinecraftVersion(),
                              server.getMOTD(),
                              server.getCurrentPlayerCount(),
                              server.getMaxPlayers()
                           );
                           ByteBuf byteBuf2 = this.getStringBuffer(string3);

                           try {
                              this.writeAndFlush(channelHandlerContext, byteBuf2);
                           } finally {
                              byteBuf2.release();
                           }
                     }

                     byteBuf.release();
                     flag = false;
                     return;
                  }

                  flag2 = false;
                  break label196;
               } catch (RuntimeException runtimeException) {
                  flag2 = false;
               } finally {
                  if (flag2) {
                     if (flag) {
                        byteBuf.resetReaderIndex();
                        channelHandlerContext.channel().pipeline().remove("legacy_query");
                        channelHandlerContext.fireChannelRead(object);
                     }
                  }
               }

               if (flag) {
                  byteBuf.resetReaderIndex();
                  channelHandlerContext.channel().pipeline().remove("legacy_query");
                  channelHandlerContext.fireChannelRead(object);
               }

               return;
            }

            byteBuf.resetReaderIndex();
            channelHandlerContext.channel().pipeline().remove("legacy_query");
            channelHandlerContext.fireChannelRead(object);
            return;
         }

         byteBuf.resetReaderIndex();
         channelHandlerContext.channel().pipeline().remove("legacy_query");
         channelHandlerContext.fireChannelRead(object);
         return;
      }

      byteBuf.resetReaderIndex();
      channelHandlerContext.channel().pipeline().remove("legacy_query");
      channelHandlerContext.fireChannelRead(object);
   }

   public PingResponseHandler(NetworkSystem networkSystem) {
      this.networkSystem = networkSystem;
   }

   private void writeAndFlush(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) {
      channelHandlerContext.pipeline().firstContext().writeAndFlush(byteBuf).addListener(ChannelFutureListener.CLOSE);
   }

   private ByteBuf getStringBuffer(String string) {
      ByteBuf byteBuf = Unpooled.buffer();
      byteBuf.writeByte(255);
      char[] cArray = string.toCharArray();
      byteBuf.writeShort(cArray.length);

      for (char c : cArray) {
         byteBuf.writeChar(c);
      }

      return byteBuf;
   }
}
