package net.minecraft.client.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.network.OldServerPinger$2$1;

public class OldServerPingerChannelInitializer extends ChannelInitializer<Channel> {
   public final ServerAddress serverAddress;
   public final ServerData serverData;
   public final OldServerPinger oldServerPinger;

   public OldServerPingerChannelInitializer(OldServerPinger oldServerPinger, ServerAddress serverAddress, ServerData serverData) {
      this.oldServerPinger = oldServerPinger;
      this.serverAddress = serverAddress;
      this.serverData = serverData;
   }

   @Override
   public void initChannel(Channel channel) throws Exception {
      try {
         channel.config().setOption(ChannelOption.TCP_NODELAY, Boolean.TRUE);
      } catch (ChannelException channelException) {
      }

      channel.pipeline().addLast(new OldServerPinger$2$1(this));
   }
}
