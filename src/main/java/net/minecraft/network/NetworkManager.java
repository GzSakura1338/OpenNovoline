package net.minecraft.network;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.viaversion.viaversion.connection.UserConnectionImpl;
import com.viaversion.viaversion.protocol.ProtocolPipelineImpl;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalEventLoopGroup;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.crypto.SecretKey;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.LazyLoadBase;
import net.minecraft.util.MessageDeserializer;
import net.minecraft.util.MessageDeserializer2;
import net.minecraft.util.MessageSerializer;
import net.minecraft.util.MessageSerializer2;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.lwjgl.opengl.Display;
import wtf.novoline.codec.ViaDecoder;
import wtf.novoline.codec.ViaEncoder;
import wtf.novoline.platform.ViaMCP;
import wtf.novoline.utils.ViaPipelineUtils;

public class NetworkManager extends SimpleChannelInboundHandler<Packet> {
   private static final Logger logger = LogManager.getLogger();
   public static final Marker logMarkerNetwork = MarkerManager.getMarker("NETWORK");
   public static final Marker logMarkerPackets = MarkerManager.getMarker("NETWORK_PACKETS", logMarkerNetwork);
   public static final AttributeKey<EnumConnectionState> attrKeyConnectionState = AttributeKey.valueOf("protocol");
   public static final LazyLoadBase<NioEventLoopGroup> CLIENT_NIO_EVENTLOOP = new LazyLoadBase<NioEventLoopGroup>() {
      public NioEventLoopGroup load() {
         return new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build());
      }
   };
   public static final LazyLoadBase<EpollEventLoopGroup> CLIENT_EPOLL_EVENTLOOP = new LazyLoadBase<EpollEventLoopGroup>() {
      public EpollEventLoopGroup load() {
         return new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).build());
      }
   };
   public static final LazyLoadBase<LocalEventLoopGroup> CLIENT_LOCAL_EVENTLOOP = new LazyLoadBase<LocalEventLoopGroup>() {
      public LocalEventLoopGroup load() {
         return new LocalEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Local Client IO #%d").setDaemon(true).build());
      }
   };
   private final ReentrantReadWriteLock readWriteLock;
   private Channel channel;
   private SocketAddress socketAddress;
   private final EnumPacketDirection direction;
   private IChatComponent terminationReason;
   private boolean isEncrypted;
   private boolean disconnected;
   private INetHandler packetListener;
   private final Queue<NetworkManager.InboundHandlerTuplePacketListener> outboundPacketsQueue = Queues.<NetworkManager.InboundHandlerTuplePacketListener>newConcurrentLinkedQueue();

   public INetHandler getNetHandler() {
      return this.packetListener;
   }

   public void setNetHandler(INetHandler iNetHandler) {
      Validate.notNull(iNetHandler, "packetListener");
      logger.debug("Set listener of {} to {}", this, iNetHandler);
      this.packetListener = iNetHandler;
   }

   public boolean hasNoChannel() {
      return this.channel == null;
   }

   public boolean isLocalChannel() {
      return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
   }

   public void checkDisconnected() {
      if (this.channel != null && !this.channel.isOpen()) {
         if (!this.disconnected) {
            this.disconnected = true;
            if (this.getExitMessage() != null) {
               this.getNetHandler().onDisconnect(this.getExitMessage());
            } else if (this.getNetHandler() != null) {
               this.getNetHandler().onDisconnect(new ChatComponentText("Disconnected"));
            }
         } else {
            logger.warn("handleDisconnection() called twice");
         }
      }
   }

   private static RuntimeException createRuntimeException(RuntimeException runtimeException) {
      return runtimeException;
   }

   public void sendPacket(Packet packet) {
      PacketEvent packetEvent = new PacketEvent(packet, PacketDirection.OUTGOING);
      EventBus.post(packetEvent);
      if (!packetEvent.isCancelled()) {
         if (this.isChannelOpen()) {
            this.flushOutboundQueue();
            this.dispatchPacket(packetEvent.getPacket(), null);
         } else {
            this.readWriteLock.writeLock().lock();

            try {
               this.outboundPacketsQueue
                  .add(new NetworkManager.InboundHandlerTuplePacketListener(packetEvent.getPacket(), (GenericFutureListener<? extends Future<? super Void>>[])null));
            } finally {
               this.readWriteLock.writeLock().unlock();
            }
         }
      }
   }

   private void flushOutboundQueue() {
      if (this.channel != null && this.channel.isOpen()) {
         this.readWriteLock.readLock().lock();

         try {
            while (!this.outboundPacketsQueue.isEmpty()) {
               NetworkManager.InboundHandlerTuplePacketListener inboundHandlerTuplePacketListener = (NetworkManager.InboundHandlerTuplePacketListener)this.outboundPacketsQueue.poll();
               this.dispatchPacket(inboundHandlerTuplePacketListener.packet, inboundHandlerTuplePacketListener.futureListeners);
            }
         } finally {
            this.readWriteLock.readLock().unlock();
         }
      }
   }

   public void setCompressionTreshold(int n) {
      if (n >= 0) {
         if (this.channel.pipeline().get("decompress") instanceof NettyCompressionDecoder) {
            ((NettyCompressionDecoder)this.channel.pipeline().get("decompress")).setCompressionTreshold(n);
         } else {
            ViaPipelineUtils.addBefore(this.channel.pipeline(), "decoder", "decompress", new NettyCompressionDecoder(n));
         }

         if (this.channel.pipeline().get("compress") instanceof NettyCompressionEncoder) {
            ((NettyCompressionEncoder)this.channel.pipeline().get("decompress")).setCompressionTreshold(n);
         } else {
            ViaPipelineUtils.addBefore(this.channel.pipeline(), "encoder", "compress", new NettyCompressionEncoder(n));
         }
      } else {
         if (this.channel.pipeline().get("decompress") instanceof NettyCompressionDecoder) {
            this.channel.pipeline().remove("decompress");
         }

         if (this.channel.pipeline().get("compress") instanceof NettyCompressionEncoder) {
            this.channel.pipeline().remove("compress");
         }
      }
   }

   public NetworkManager(EnumPacketDirection direction) {
      this.readWriteLock = new ReentrantReadWriteLock();
      this.direction = direction;
   }

   public void closeChannel(IChatComponent iChatComponent) {
      if (this.channel.isOpen()) {
         this.channel.close().awaitUninterruptibly();
         this.terminationReason = iChatComponent;
      }
   }

   public void setConnectionState(EnumConnectionState enumConnectionState) {
      this.channel.attr(attrKeyConnectionState).set(enumConnectionState);
      this.channel.config().setAutoRead(true);
      logger.debug("Enabled auto read");
   }

   public IChatComponent getExitMessage() {
      return this.terminationReason;
   }

   public SocketAddress getRemoteAddress() {
      return this.socketAddress;
   }

   public void disableAutoRead() {
      this.channel.config().setAutoRead(false);
   }

   public static NetworkManager provideLocalClient(SocketAddress socketAddress) {
      final NetworkManager networkManager = new NetworkManager(EnumPacketDirection.CLIENTBOUND);
      new Bootstrap().group(CLIENT_LOCAL_EVENTLOOP.getValue()).handler(new ChannelInitializer<Channel>() {
         @Override
         public void initChannel(Channel channel) {
            channel.pipeline().addLast("packet_handler", networkManager);
         }
      }).channel(LocalChannel.class).connect(socketAddress).syncUninterruptibly();
      return networkManager;
   }

   public static NetworkManager createNetworkManagerAndConnect(InetAddress inetAddress, int n, boolean flag) {
      final NetworkManager networkManager = new NetworkManager(EnumPacketDirection.CLIENTBOUND);
      Class<? extends io.netty.channel.socket.SocketChannel> clazz;
      LazyLoadBase lazyLoadBase;
      if (Epoll.isAvailable() && flag) {
         clazz = EpollSocketChannel.class;
         lazyLoadBase = CLIENT_EPOLL_EVENTLOOP;
      } else {
         clazz = NioSocketChannel.class;
         lazyLoadBase = CLIENT_NIO_EVENTLOOP;
      }

      new Bootstrap()
         .group((EventLoopGroup)lazyLoadBase.getValue())
         .handler(
            new ChannelInitializer<Channel>() {
               @Override
               public void initChannel(Channel channel) {
                  try {
                     channel.config().setOption(ChannelOption.TCP_NODELAY, Boolean.TRUE);
                  } catch (ChannelException channelException) {
                  }

                  channel.pipeline()
                     .addLast("timeout", new ReadTimeoutHandler(30))
                     .addLast("splitter", new MessageDeserializer2())
                     .addLast("decoder", new MessageDeserializer(EnumPacketDirection.CLIENTBOUND))
                     .addLast("prepender", new MessageSerializer2())
                     .addLast("encoder", new MessageSerializer(EnumPacketDirection.SERVERBOUND))
                     .addLast("packet_handler", networkManager);
                  if (channel instanceof SocketChannel && ViaMCP.getViaMCP().getVersion() != 47) {
                     UserConnectionImpl userConnectionImpl = new UserConnectionImpl(channel, true);
                     new ProtocolPipelineImpl(userConnectionImpl);
                     channel.pipeline().addBefore("encoder", "via-encoder", new ViaEncoder(userConnectionImpl)).addBefore("decoder", "via-decoder", new ViaDecoder(userConnectionImpl));
                  }
               }
            }
         )
         .channel(clazz)
         .connect(inetAddress, n)
         .syncUninterruptibly();
      return networkManager;
   }

   private void dispatchPacket(Packet packet, GenericFutureListener<? extends Future<? super Void>>[] genericFutureListenerArray) {
      EnumConnectionState enumConnectionState = EnumConnectionState.getFromPacket(packet);
      EnumConnectionState enumConnectionState2 = this.channel.attr(attrKeyConnectionState).get();
      if (enumConnectionState2 != enumConnectionState) {
         logger.debug("Disabled auto read");
         this.channel.config().setAutoRead(false);
      }

      if (this.channel.eventLoop().inEventLoop()) {
         if (enumConnectionState != enumConnectionState2) {
            this.setConnectionState(enumConnectionState);
         }

         ChannelFuture channelFuture = this.channel.writeAndFlush(packet);
         if (genericFutureListenerArray != null) {
            channelFuture.addListeners(genericFutureListenerArray);
         }

         channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
      } else {
         this.channel.eventLoop().execute(() -> {
            if (enumConnectionState != enumConnectionState2) {
               this.setConnectionState(enumConnectionState);
            }

            ChannelFuture channelFuture2 = this.channel.writeAndFlush(packet);
            if (genericFutureListenerArray != null) {
               channelFuture2.addListeners(genericFutureListenerArray);
            }

            channelFuture2.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
         });
      }
   }

   public void sendUnregisteredPacket(Packet packet) {
      if (this.isChannelOpen()) {
         this.flushOutboundQueue();
         this.dispatchPacket(packet, null);
      } else {
         this.readWriteLock.writeLock().lock();

         try {
            this.outboundPacketsQueue
               .add(new NetworkManager.InboundHandlerTuplePacketListener(packet, (GenericFutureListener<? extends Future<? super Void>>[])null));
         } finally {
            this.readWriteLock.writeLock().unlock();
         }
      }
   }

   @Override
   public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
      super.channelActive(channelHandlerContext);
      this.channel = channelHandlerContext.channel();
      this.socketAddress = this.channel.remoteAddress();

      try {
         this.setConnectionState(EnumConnectionState.HANDSHAKING);
      } catch (Throwable throwable) {
         logger.fatal(throwable);
      }
   }

   public void processReceivedPackets() {
      this.flushOutboundQueue();
      if (this.packetListener instanceof ITickable) {
         ((ITickable)this.packetListener).update();
      }

      this.channel.flush();
   }

   public void enableEncryption(SecretKey secretKey) {
      this.isEncrypted = true;
      this.channel.pipeline().addBefore("splitter", "decrypt", new NettyEncryptingDecoder(CryptManager.createNetCipherInstance(2, secretKey)));
      this.channel.pipeline().addBefore("prepender", "encrypt", new NettyEncryptingEncoder(CryptManager.createNetCipherInstance(1, secretKey)));
   }

   public boolean isChannelOpen() {
      return this.channel != null && this.channel.isOpen();
   }

   public void channelRead0(ChannelHandlerContext channelHandlerContext, Packet packet) {
      if (Display.getTitle().endsWith("\u0000\n")) {
         PacketEvent packetEvent = new PacketEvent(packet, PacketDirection.INCOMING);
         EventBus.post(packetEvent);
         if (!packetEvent.isCancelled()) {
            try {
               if (this.channel.isOpen()) {
                  try {
                     packet.processPacket(this.packetListener);
                  } catch (ThreadQuickExitException threadQuickExitException) {
                  }
               }
            } catch (TimeoutException timeoutException) {
               throw createRuntimeException(timeoutException);
            }
         }
      }
   }

   @Override
   public void channelInactive(ChannelHandlerContext channelHandlerContext) {
      this.closeChannel(new ChatComponentTranslation("disconnect.endOfStream"));
   }

   @SafeVarargs
   public final void sendPacket(
      Packet packet, GenericFutureListener<? extends Future<? super Void>> genericFutureListener, GenericFutureListener<? extends Future<? super Void>>... genericFutureListenerArray
   ) {
      if (this.isChannelOpen()) {
         this.flushOutboundQueue();
         this.dispatchPacket(packet, ArrayUtils.add(genericFutureListenerArray, 0, genericFutureListener));
      } else {
         this.readWriteLock.writeLock().lock();

         try {
            this.outboundPacketsQueue.add(new NetworkManager.InboundHandlerTuplePacketListener(packet, ArrayUtils.add(genericFutureListenerArray, 0, genericFutureListener)));
         } finally {
            this.readWriteLock.writeLock().unlock();
         }
      }
   }

   public boolean getIsencrypted() {
      return this.isEncrypted;
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
      ChatComponentTranslation chatComponentTranslation;
      if (throwable instanceof TimeoutException) {
         chatComponentTranslation = new ChatComponentTranslation("disconnect.timeout");
      } else {
         chatComponentTranslation = new ChatComponentTranslation("disconnect.genericReason", "Internal Exception: " + throwable);
      }

      this.closeChannel(chatComponentTranslation);
   }

   public static class InboundHandlerTuplePacketListener {
      private final GenericFutureListener<? extends Future<? super Void>>[] futureListeners;
      private final Packet packet;

      @SafeVarargs
      public InboundHandlerTuplePacketListener(Packet packet, GenericFutureListener<? extends Future<? super Void>>... futureListeners) {
         this.packet = packet;
         this.futureListeners = futureListeners;
      }
   }
}
