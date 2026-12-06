package wtf.novoline.codec;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelDecoderException;
import com.viaversion.viaversion.util.PipelineUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import wtf.novoline.utils.ViaCodecUtils;

@Sharable
public class ViaDecoder extends MessageToMessageDecoder<ByteBuf> {
   private boolean skipDoubleTransform;
   private boolean handledCompression;
   private final UserConnection userConnection;

   public UserConnection getUserConnection() {
      return this.userConnection;
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) throws Exception {
      if (!PipelineUtil.containsCause(throwable, CancelCodecException.class)) {
         super.exceptionCaught(channelHandlerContext, throwable);
      }
   }

   public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
      if (this.skipDoubleTransform) {
         this.skipDoubleTransform = false;
         list.add(byteBuf.retain());
      } else if (!this.userConnection.checkIncomingPacket()) {
         throw CancelDecoderException.generate(null);
      } else if (!this.userConnection.shouldTransformPacket()) {
         list.add(byteBuf.retain());
      } else {
         ByteBuf byteBuf2 = channelHandlerContext.alloc().buffer().writeBytes(byteBuf);

         try {
            boolean flag = this.reorderCompressionHandlers(channelHandlerContext, byteBuf2);
            this.userConnection.transformIncoming(byteBuf2, CancelDecoderException::generate);
            if (flag) {
               ViaCodecUtils.compress(channelHandlerContext, byteBuf2);
               this.skipDoubleTransform = true;
            }

            list.add(byteBuf2.retain());
         } finally {
            byteBuf2.release();
         }
      }
   }

   public ViaDecoder(UserConnection userConnection) {
      this.userConnection = userConnection;
   }

   private boolean reorderCompressionHandlers(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws InvocationTargetException {
      if (this.handledCompression) {
         return false;
      } else {
         int n = channelHandlerContext.pipeline().names().indexOf("decompress");
         if (n == -1) {
            return false;
         } else {
            this.handledCompression = true;
            if (n > channelHandlerContext.pipeline().names().indexOf("via-decoder")) {
               ViaCodecUtils.decompress(channelHandlerContext, byteBuf);
               ChannelHandler channelHandler = channelHandlerContext.pipeline().get("via-encoder");
               ChannelHandler channelHandler2 = channelHandlerContext.pipeline().get("via-decoder");
               channelHandlerContext.pipeline().remove(channelHandler);
               channelHandlerContext.pipeline().remove(channelHandler2);
               channelHandlerContext.pipeline().addAfter("compress", "via-encoder", channelHandler);
               channelHandlerContext.pipeline().addAfter("decompress", "via-decoder", channelHandler2);
               return true;
            } else {
               return false;
            }
         }
      }
   }
}
