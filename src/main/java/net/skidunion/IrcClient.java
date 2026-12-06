package net.skidunion;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000À\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0001\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\b\b\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u00107\u001a\u000208J\u0016\u00109\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010<\u001a\u00020+J\b\u0010=\u001a\u00020>H\u0016J\u0016\u0010?\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010@\u001a\u00020+J\u0014\u0010A\u001a\b\u0012\u0004\u0012\u00020+0:2\u0006\u0010@\u001a\u00020+J\u0014\u0010B\u001a\b\u0012\u0004\u0012\u00020C0:2\u0006\u0010@\u001a\u00020+J\u0012\u0010D\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020C0E0:J\u001a\u0010D\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020C0E0:2\u0006\u0010F\u001a\u00020>J\u0006\u0010G\u001a\u00020>J\u0006\u0010H\u001a\u00020>J\u0016\u0010I\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010J\u001a\u00020+J\u001e\u0010K\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010L\u001a\u00020+2\u0006\u0010M\u001a\u00020NJ \u0010O\u001a\u0002082\u0006\u0010P\u001a\u00020N2\u0006\u0010Q\u001a\u00020+2\u0006\u0010R\u001a\u00020>H\u0016J\u0010\u0010S\u001a\u0002082\u0006\u0010T\u001a\u00020UH\u0016J\u0010\u0010V\u001a\u0002082\u0006\u0010<\u001a\u00020+H\u0016J\u0010\u0010W\u001a\u0002082\u0006\u0010X\u001a\u00020YH\u0016J\u0010\u0010Z\u001a\u0002082\u0006\u0010[\u001a\u00020+H\u0016J\u0016\u0010\\\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010]\u001a\u00020^J\u001e\u0010_\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010`\u001a\u00020+2\u0006\u0010]\u001a\u00020^J\u0015\u0010a\u001a\u0002082\u0006\u0010b\u001a\u00020cH\u0000¢\u0006\u0002\bdJ\u0016\u0010e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010L\u001a\u00020+J\u000e\u0010f\u001a\u00020g2\u0006\u0010h\u001a\u00020iJ\u001e\u0010j\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010;0:2\u0006\u0010@\u001a\u00020+2\u0006\u0010h\u001a\u00020+R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\nR\u001a\u0010\u000b\u001a\u00020\fX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0011\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u001a\u0010\u0015\u001a\u00020\u0016X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001f\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u001b\u0010%\u001a\f\u0012\b\u0012\u0006\u0012\u0002\b\u00030'0&¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u001a\u0010*\u001a\u00020+X\u0080.¢\u0006\u000e\n\u0000\u001a\u0004\b,\u0010-\"\u0004\b.\u0010/R\u001a\u00100\u001a\u00020+X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b1\u0010-\"\u0004\b2\u0010/R\u0011\u00103\u001a\u000204¢\u0006\b\n\u0000\u001a\u0004\b5\u00106¨\u0006k",
   d2 = {
         "Lnet/skidunion/S;",
         "Lorg/java_websocket/client/WebSocketClient;",
         "serverURI",
         "Ljava/net/URI;",
         "(Ljava/net/URI;)V",
         "k",
         "Ljava/util/concurrent/CountDownLatch;",
         "e",
         "()Ljava/util/concurrent/CountDownLatch;",
         "a",
         "(Ljava/util/concurrent/CountDownLatch;)V",
         "h",
         "Lnet/skidunion/av;",
         "a",
         "()Lnet/skidunion/av;",
         "a",
         "(Lnet/skidunion/av;)V",
         "i",
         "Lnet/skidunion/as;",
         "k",
         "()Lnet/skidunion/as;",
         "c",
         "Lnet/skidunion/aA;",
         "n",
         "()Lnet/skidunion/aA;",
         "a",
         "(Lnet/skidunion/aA;)V",
         "l",
         "Lnet/skidunion/L;",
         "g",
         "Lorg/apache/logging/log4j/Logger;",
         "b",
         "Lnet/skidunion/Y;",
         "j",
         "()Lnet/skidunion/Y;",
         "a",
         "(Lnet/skidunion/Y;)V",
         "f",
         "Ljava/util/concurrent/CopyOnWriteArrayList;",
         "Lnet/skidunion/a8;",
         "i",
         "()Ljava/util/concurrent/CopyOnWriteArrayList;",
         "e",
         "",
         "b",
         "()Ljava/lang/String;",
         "e",
         "(Ljava/lang/String;)V",
         "a",
         "m",
         "d",
         "j",
         "Lnet/skidunion/ag;",
         "f",
         "()Lnet/skidunion/ag;",
         "d",
         "",
         "c",
         "Lnet/skidunion/aW;",
         "",
         "message",
         "connectBlocking",
         "",
         "f",
         "name",
         "b",
         "a",
         "Lnet/skidunion/f;",
         "getConfigs",
         "",
         "self",
         "h",
         "c",
         "h",
         "username",
         "a",
         "target",
         "duration",
         "",
         "onClose",
         "code",
         "reason",
         "remote",
         "onError",
         "ex",
         "Ljava/lang/Exception;",
         "onMessage",
         "onOpen",
         "handshakedata",
         "Lorg/java_websocket/handshake/ServerHandshake;",
         "send",
         "text",
         "a",
         "contents",
         "",
         "a",
         "to",
         "sendPacket",
         "packet",
         "Lnet/skidunion/h;",
         "a",
         "g",
         "a",
         "Lnet/skidunion/X;",
         "data",
         "Lnet/skidunion/e;",
         "a",
         "client"
   }
)
public final class IrcClient extends WebSocketClient {
   @NotNull
   private CountDownLatch countDownLatch;
   @NotNull
   private final IrcEventBus ircEventBus;
   private final Logger logger;
   @NotNull
   private final IrcState ircState;
   @NotNull
   public String text;
   @NotNull
   private final CopyOnWriteArrayList<Request<?>> copyOnWriteArrayList;
   @NotNull
   private ConnectionState connectionState;
   @NotNull
   public StringCipher stringCipher;
   @NotNull
   public HashFunction hashFunction;
   private final RuntimeExceptionSub runtimeExceptionSub;
   @NotNull
   public String text2;

   @NotNull
   public final PendingRequest deleteConfig(@NotNull String name) {
      Intrinsics.checkParameterIsNotNull(name, "name");
      return new PendingRequest(this, new DeleteConfigPacket(name), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final IrcState getIrcState() {
      return this.ircState;
   }

   @Override
   public void onError(@NotNull Exception ex) {
      Intrinsics.checkParameterIsNotNull(ex, "ex");
      this.logger.error("There was an error in WebSocket connection", (Throwable)ex);
      this.ircEventBus.post(new ErrorEvent((Throwable)ex));
   }

   public IrcClient(@NotNull URI serverURI) {
      super(serverURI);
      Intrinsics.checkParameterIsNotNull(serverURI, "serverURI");
      Logger logger = LogManager.getLogger("IRCClient");
      Intrinsics.checkExpressionValueIsNotNull(logger, "LogManager.getLogger(\"IRCClient\")");
      this.logger = logger;
      this.runtimeExceptionSub = new RuntimeExceptionSub();
      this.connectionState = ConnectionState.CONNECTING;
      this.ircState = new IrcState(this);
      this.ircEventBus = new IrcEventBus();
      this.countDownLatch = new CountDownLatch(1);
      this.copyOnWriteArrayList = new CopyOnWriteArrayList();
   }

   private static RuntimeException sneakyThrow(Throwable throwable) {
      return IrcClient.<RuntimeException>rethrow(throwable);
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> T rethrow(Throwable throwable) throws T {
      throw (T) throwable;
   }

   public final void run2() {
      try {
         this.countDownLatch.await();
      } catch (InterruptedException interruptedException) {
         throw sneakyThrow(interruptedException);
      }
   }

   @NotNull
   public final PendingRequest<String> downloadConfig(@NotNull String name) {
      Intrinsics.checkParameterIsNotNull(name, "name");
      return new PendingRequest<>(this, new DownloadConfigPacket(name), ConfigDataPacket.BASE_SUB3);
   }

   @NotNull
   public final PendingRequest sendUsernameRequest(@NotNull String username) {
      Intrinsics.checkParameterIsNotNull(username, "username");
      return new PendingRequest(this, new UsernameRequestPacket(username), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @Override
   public void onOpen(@NotNull ServerHandshake handshakedata) {
      Intrinsics.checkParameterIsNotNull(handshakedata, "handshakedata");
      this.logger.info("Logging in...");
      this.connectionState = ConnectionState.LOGIN;
   }

   @Override
   public boolean connectBlocking() {
      this.ircEventBus.setIrcEventListener(new Helper7Sub(this));
      this.logger.info("Connecting...");
      if (this.text2 == null) {
         Intrinsics.throwUninitializedPropertyAccessException("secret");
      }

      this.addHeader("X-IRC-Secret", this.text2);
      try {
         return super.connectBlocking();
      } catch (InterruptedException interruptedException) {
         throw sneakyThrow(interruptedException);
      }
   }

   @NotNull
   public final StringCipher getStringCipher() {
      if (this.stringCipher == null) {
         Intrinsics.throwUninitializedPropertyAccessException("encryptionMethod");
      }

      return this.stringCipher;
   }

   public final void setText(@NotNull String string) {
      Intrinsics.checkParameterIsNotNull(string, "<set-?>");
      this.text = string;
   }

   public final void setConnectionState(@NotNull ConnectionState connectionState) {
      Intrinsics.checkParameterIsNotNull(connectionState, "<set-?>");
      this.connectionState = connectionState;
   }

   @Override
   public void onClose(int n, @NotNull String reason, boolean flag) {
      Intrinsics.checkParameterIsNotNull(reason, "reason");
      this.logger.info("Connection closed! (" + n + ": " + reason + ')');
      this.ircEventBus.post(new DisconnectEvent(n, reason));
      this.ircState.getConcurrentHashMap2().clear();
      this.ircState.getConcurrentHashMap().clear();
      this.connectionState = ConnectionState.DISCONNECTED;
      switch (n) {
         case 4004:
            throw RuntimeExceptionSub3.RUNTIME_EXCEPTION_SUB3;
         default:
            this.logger.info("Reconnecting in 5 seconds...");
            try {
               Thread.sleep(5000L);
            } catch (InterruptedException interruptedException) {
               throw sneakyThrow(interruptedException);
            }
            new IrcClientThread(this).start();
      }
   }

   public final void setStringCipher(@NotNull StringCipher hasText22) {
      Intrinsics.checkParameterIsNotNull(hasText22, "<set-?>");
      this.stringCipher = hasText22;
   }

   @NotNull
   public final PendingRequest computePendingRequest(@NotNull String target, int n) {
      Intrinsics.checkParameterIsNotNull(target, "target");
      return new PendingRequest(this, new MutePacket(target, n, false), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final IrcEventBus getIrcEventBus() {
      return this.ircEventBus;
   }

   @NotNull
   public final PendingRequest computePendingRequest(@NotNull String to, @NotNull Object contents) {
      Intrinsics.checkParameterIsNotNull(to, "to");
      Intrinsics.checkParameterIsNotNull(contents, "contents");
      return new PendingRequest(this, new SendPrivateMessagePacket(to, contents.toString()), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final CopyOnWriteArrayList<Request<?>> getCopyOnWriteArrayList() {
      return this.copyOnWriteArrayList;
   }

   @NotNull
   public final PendingRequest<List<ConfigEntity>> getPendingRequest() {
      return this.getConfigs(false);
   }

   @NotNull
   public final PendingRequest<ConfigEntity> getConfig(@NotNull String name) {
      Intrinsics.checkParameterIsNotNull(name, "name");
      return new PendingRequest<>(this, new GetConfigPacket(name), ConfigPacket.BASE_SUB4);
   }

   @NotNull
   public final PendingRequest sendChat(@NotNull Object contents) {
      Intrinsics.checkParameterIsNotNull(contents, "contents");
      return new PendingRequest(this, new SendChatPacket(contents.toString()), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   public final boolean isEnabled2() {
      return this.connectionState == ConnectionState.AUTHENTICATED;
   }

   @NotNull
   public final IrcRequestHandle computeIrcRequestHandle(@NotNull MinecraftServerEntity data) {
      Intrinsics.checkParameterIsNotNull(data, "data");
      return new IrcRequestHandle(this, new UpdateServerPacket(data));
   }

   @NotNull
   public final PendingRequest computePendingRequest5(@NotNull String target) {
      Intrinsics.checkParameterIsNotNull(target, "target");
      return new PendingRequest(this, new MutePacket(target, 0, true), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final PendingRequest sendOpcode11Message(@NotNull String message) {
      Intrinsics.checkParameterIsNotNull(message, "message");
      return new PendingRequest(this, new Opcode11MessagePacket(message), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final String getText() {
      if (this.text2 == null) {
         Intrinsics.throwUninitializedPropertyAccessException("secret");
      }

      return this.text2;
   }

   public final void setOutgoingPacket(@NotNull OutgoingPacket packet) {
      Intrinsics.checkParameterIsNotNull(packet, "packet");
      this.ircEventBus.post(new PacketSentEvent(packet));
      this.send(packet.toString());
   }

   public final void setCountDownLatch(@NotNull CountDownLatch countDownLatch) {
      Intrinsics.checkParameterIsNotNull(countDownLatch, "<set-?>");
      this.countDownLatch = countDownLatch;
   }

   @Override
   public void onMessage(@NotNull String message) {
      Intrinsics.checkParameterIsNotNull(message, "message");
      String string;
      if (!this.isEnabled() && !this.isEnabled2()) {
         string = message;
      } else {
         if (this.stringCipher == null) {
            Intrinsics.throwUninitializedPropertyAccessException("encryptionMethod");
         }

         string = this.stringCipher.decrypt(message);
      }

      String string2 = string;
      this.logger.debug("<- " + string2);
      Helper3.HELPER3.handleIrcClient(this, string2);
   }

   @Override
   public void send(@NotNull String text) {
      Intrinsics.checkParameterIsNotNull(text, "text");
      this.logger.debug("-> " + text);
      if (this.isEnabled2()) {
         if (this.stringCipher == null) {
            Intrinsics.throwUninitializedPropertyAccessException("encryptionMethod");
         }

         super.send(this.stringCipher.encrypt(text));
      } else {
         super.send(text);
      }
   }

   @NotNull
   public final ConnectionState getConnectionState() {
      return this.connectionState;
   }

   @NotNull
   public final PendingRequest<List<ConfigEntity>> getConfigs(boolean flag) {
      return new PendingRequest<>(this, new GetConfigsPacket(flag), ConfigListPacket.BASE_SUB5);
   }

   @NotNull
   public final HashFunction getHashFunction() {
      if (this.hashFunction == null) {
         Intrinsics.throwUninitializedPropertyAccessException("hashFunction");
      }

      return this.hashFunction;
   }

   public final void setText2(@NotNull String string) {
      Intrinsics.checkParameterIsNotNull(string, "<set-?>");
      this.text2 = string;
   }

   public final void setHashFunction(@NotNull HashFunction hasText) {
      Intrinsics.checkParameterIsNotNull(hasText, "<set-?>");
      this.hashFunction = hasText;
   }

   @NotNull
   public final PendingRequest uploadConfig(@NotNull String name, @NotNull String data) {
      Intrinsics.checkParameterIsNotNull(name, "name");
      Intrinsics.checkParameterIsNotNull(data, "data");
      return new PendingRequest(this, new UploadConfigPacket(name, data), ServerMessagePacket.LOGGER_HOLDER_SUB4);
   }

   @NotNull
   public final String getText2() {
      if (this.text == null) {
         Intrinsics.throwUninitializedPropertyAccessException("token");
      }

      return this.text;
   }

   @NotNull
   public final CountDownLatch getCountDownLatch() {
      return this.countDownLatch;
   }

   public final boolean isEnabled() {
      return this.connectionState == ConnectionState.LOGIN_SENT;
   }
}
