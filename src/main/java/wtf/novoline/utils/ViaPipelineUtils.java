package wtf.novoline.utils;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelPipeline;

public class ViaPipelineUtils {
   public static ChannelPipeline addBefore(ChannelPipeline channelPipeline, String string, String string2, ChannelHandler channelHandler) {
      switch (string) {
         case "decoder":
            if (channelPipeline.get("via-decoder") != null) {
               string = "via-decoder";
            }
            break;
         case "encoder":
            if (channelPipeline.get("via-encoder") != null) {
               string = "via-encoder";
            }
      }

      return channelPipeline.addBefore(string, string2, channelHandler);
   }
}
