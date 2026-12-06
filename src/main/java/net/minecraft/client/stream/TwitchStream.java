package net.minecraft.client.stream;

import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTwitchUserMode;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.lwjgl.opengl.GL11;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.VideoParams;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

public class TwitchStream implements BroadcastController.Contract, ChatController.Contract, IngestServerTester.Contract, IStream {
   private static final Logger logger = LogManager.getLogger();
   public static final Marker marker = MarkerManager.getMarker("STREAM");
   private static boolean flag5;
   private long longValue;
   private final Map<String, ChatUserInfo> map;
   private final Minecraft minecraft;
   private int intValue;
   private final BroadcastController broadcastController;
   private Framebuffer framebuffer;
   private boolean flag;
   private final IChatComponent iChatComponent = new ChatComponentText("Twitch");
   private final ChatController chatController;
   private boolean flag2;
   private boolean flag4;
   private String text;
   private IStream.ErrorType errorType;
   private boolean flag6;

   @Override
   public boolean isActive3() {
      return this.flag2;
   }

   @Override
   public ErrorCode getErrorCode() {
      return !flag5 ? ErrorCode.TTV_EC_OS_TOO_OLD : this.broadcastController.getErrorCode2();
   }

   @Override
   public boolean isActive5() {
      return this.broadcastController.isActive12();
   }

   @Override
   public void update3() {
      if (this.isActive()) {
         float f = this.minecraft.gameSettings.streamGameVolume;
         boolean flag = this.flag4 || f <= 0.0F;
         this.broadcastController.handleFloat2(flag ? 0.0F : f);
         this.broadcastController.handleFloat(this.isActive2() ? 0.0F : this.minecraft.gameSettings.streamMicVolume);
      }
   }

   @Override
   public boolean isActive4() {
      return this.broadcastController.isActive11();
   }

   @Override
   public IngestServerTester getIngestServerTester() {
      return this.broadcastController.getIngestServerTester();
   }

   @Override
   public void update4() {
      logger.info(marker, "Broadcast to Twitch has stopped");
   }

   public static ChatController chatControllerOf(TwitchStream twitchStream) {
      return twitchStream.chatController;
   }

   private void handleString8(String string, ChatRawMessage chatRawMessage) {
      ChatUserInfo chatUserInfo = (ChatUserInfo)this.map.get(string);
      if (chatUserInfo == null) {
         chatUserInfo = new ChatUserInfo();
         chatUserInfo.displayName = string;
         this.map.put(string, chatUserInfo);
      }

      chatUserInfo.subscriptions = chatRawMessage.subscriptions;
      chatUserInfo.modes = chatRawMessage.modes;
      chatUserInfo.nameColorARGB = chatRawMessage.nameColorARGB;
   }

   @Override
   public void handleErrorCode4(ErrorCode errorCode, GameInfo[] gameInfoArray) {
   }

   @Override
   public boolean isActive9() {
      return this.broadcastController.isFlag3();
   }

   @Override
   public void handleMetadata2(Metadata metadata, long l) {
      if (this.isActive() && this.flag6) {
         long l2 = this.broadcastController.getLong2();
         if (!this.broadcastController.checkString(metadata.getText(), l2 + l, metadata.getString(), metadata.getString2())) {
            logger.warn(marker, "Couldn't send stream metadata action at {}: {}", l2 + l, metadata);
         } else {
            logger.debug(marker, "Sent stream metadata action at {}: {}", l2 + l, metadata);
         }
      }
   }

   @Override
   public void handleErrorCode3(ErrorCode errorCode) {
      if (errorCode == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("stream.unavailable.soundflower.chat.link");
         ChatStyle chatStyle = chatComponentTranslation.getChatStyle();
         chatStyle.setChatClickEvent(
            new ClickEvent(
               ClickEvent.Action.OPEN_URL, "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"
            )
         );
         chatStyle.setUnderlined(Boolean.TRUE);
         ChatComponentTranslation chatComponentTranslation2 = new ChatComponentTranslation("stream.unavailable.soundflower.chat", chatComponentTranslation);
         chatComponentTranslation2.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
         this.minecraft.ingameGUI.getChatGUI().printChatMessage(chatComponentTranslation2);
      } else {
         ChatComponentTranslation chatComponentTranslation3 = new ChatComponentTranslation("stream.unavailable.unknown.chat", ErrorCode.getString(errorCode));
         chatComponentTranslation3.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
         this.minecraft.ingameGUI.getChatGUI().printChatMessage(chatComponentTranslation3);
      }
   }

   @Override
   public void handleString7(String string, ChatRawMessage[] chatRawMessageArray) {
      for (ChatRawMessage chatRawMessage : chatRawMessageArray) {
         this.handleString8(chatRawMessage.userName, chatRawMessage);
         if (this.checkSet(chatRawMessage.modes, chatRawMessage.subscriptions, this.minecraft.gameSettings.streamChatUserFilter)) {
            ChatComponentText chatComponentText = new ChatComponentText(chatRawMessage.userName);
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(
               "chat.stream." + (chatRawMessage.action ? "emote" : "text"), this.iChatComponent, chatComponentText, EnumChatFormatting.getTextWithoutFormattingCodes(chatRawMessage.message)
            );
            if (chatRawMessage.action) {
               chatComponentTranslation.getChatStyle().setItalic(Boolean.TRUE);
            }

            ChatComponentText chatComponentText2 = new ChatComponentText("");
            chatComponentText2.appendSibling(new ChatComponentTranslation("stream.userinfo.chatTooltip"));

            for (IChatComponent iChatComponent : GuiTwitchUserMode.createList(chatRawMessage.modes, chatRawMessage.subscriptions, null)) {
               chatComponentText2.appendText("\n");
               chatComponentText2.appendSibling(iChatComponent);
            }

            ChatStyle chatStyle = chatComponentText.getChatStyle();
            chatStyle.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, chatComponentText2));
            chatStyle.setChatClickEvent(new ClickEvent(ClickEvent.Action.TWITCH_USER_INFO, chatRawMessage.userName));
            this.minecraft.ingameGUI.getChatGUI().printChatMessage(chatComponentTranslation);
         }
      }
   }

   @Override
   public IStream.ErrorType getErrorType() {
      return this.errorType;
   }

   @Override
   public void handleString10(String string, ChatTokenizedMessage[] chatTokenizedMessageArray) {
   }

   @Override
   public void handleString3(String string) {
   }

   @Override
   public IngestServer[] getArray() {
      return this.broadcastController.getIngestList().getServers();
   }

   public TwitchStream(Minecraft minecraft, Property property) {
      this.map = Maps.<String, ChatUserInfo>newHashMap();
      this.intValue = 30;
      this.longValue = 0L;
      this.errorType = IStream.ErrorType.ERROR;
      this.minecraft = minecraft;
      this.broadcastController = new BroadcastController();
      this.chatController = new ChatController();
      this.broadcastController.setContract(this);
      this.chatController.setContract(this);
      this.broadcastController.setText2("nmt37qblda36pvonovdkbopzfzw3wlq");
      this.chatController.setText2("nmt37qblda36pvonovdkbopzfzw3wlq");
      this.iChatComponent.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE);
      if (property != null && !Strings.isNullOrEmpty(property.getValue()) && OpenGlHelper.framebufferSupported) {
         TwitchStream.Anon1 anon1 = new TwitchStream.Anon1(this, "Twitch authenticator", property);
         anon1.setDaemon(true);
         anon1.start();
      }
   }

   public static float createFloat(float f) {
      return 0.1F + f * 0.1F;
   }

   @Override
   public void handleString(String string) {
      logger.debug(marker, "Chat disconnected");
      this.map.clear();
   }

   @Override
   public void handleString5(String string) {
      logger.debug(marker, "Chat connected");
   }

   @Override
   public void update13() {
      IngestServerTester ingestServerTester = this.broadcastController.getIngestServerTester2();
      if (ingestServerTester != null) {
         ingestServerTester.setContract(this);
      }
   }

   public void update2() {
      ChatController.UninitializedType uninitializedType = this.chatController.getUninitializedType();
      String string = this.broadcastController.getChannelInfo().name;
      this.text = string;
      if (uninitializedType != ChatController.UninitializedType.Initialized) {
         logger.warn("Invalid twitch chat state {}", uninitializedType);
      } else if (this.chatController.getCreatedType(this.text) == ChatController.CreatedType.Disconnected) {
         this.chatController.checkString3(string);
      } else {
         logger.warn("Invalid twitch chat state {}", uninitializedType);
      }
   }

   @Override
   public void update11() {
      if (this.broadcastController.isActive6() && !this.broadcastController.isActive12()) {
         long l = System.nanoTime();
         long l2 = 1000000000 / this.intValue;
         long l3 = l - this.longValue;
         boolean flag = l3 >= l2;
         if (flag) {
            FrameBuffer frameBuffer = this.broadcastController.getFrameBuffer();
            Framebuffer framebuffer = this.minecraft.getFramebuffer();
            this.framebuffer.bindFramebuffer(true);
            GL11.glMatrixMode(5889);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight, 0.0, 1000.0, 3000.0);
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glViewport(0, 0, this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight);
            GlStateManager.enableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
            float f = this.framebuffer.framebufferWidth;
            float f2 = this.framebuffer.framebufferHeight;
            float f3 = (float)framebuffer.framebufferWidth / framebuffer.framebufferTextureWidth;
            float f4 = (float)framebuffer.framebufferHeight / framebuffer.framebufferTextureHeight;
            framebuffer.bindFramebufferTexture();
            GL11.glTexParameterf(3553, 10241, 9729.0F);
            GL11.glTexParameterf(3553, 10240, 9729.0F);
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
            worldRenderer.pos(0.0, f2, 0.0).tex(0.0, f4).endVertex();
            worldRenderer.pos(f, f2, 0.0).tex(f3, f4).endVertex();
            worldRenderer.pos(f, 0.0, 0.0).tex(f3, 0.0).endVertex();
            worldRenderer.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).endVertex();
            tessellator.draw();
            framebuffer.unbindFramebufferTexture();
            GL11.glPopMatrix();
            GL11.glMatrixMode(5889);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            this.broadcastController.handleFrameBuffer(frameBuffer);
            this.framebuffer.unbindFramebuffer();
            this.broadcastController.getErrorCode(frameBuffer);
            this.longValue = l;
         }
      }
   }

   @Override
   public void update7() {
      logger.info(marker, "Logged out of twitch");
   }

   @Override
   public void update5() {
      this.broadcastController.isActive9();
      this.flag4 = false;
      this.update3();
   }

   @Override
   public void update8() {
      if (this.broadcastController.isActive5()) {
         logger.info(marker, "Stopped streaming to Twitch");
      } else {
         logger.warn(marker, "Could not stop streaming to Twitch");
      }
   }

   @Override
   public String getString() {
      return this.text;
   }

   @Override
   public boolean isActive() {
      return this.broadcastController.isActive6();
   }

   @Override
   public void handleErrorCode2(ErrorCode errorCode) {
      if (ErrorCode.succeeded(errorCode)) {
         logger.debug(marker, "Login attempt successful");
         this.flag2 = true;
      } else {
         logger.warn(marker, "Login attempt unsuccessful: {} (error code {})", ErrorCode.getString(errorCode), errorCode.getValue());
         this.flag2 = false;
      }
   }

   @Override
   public void update15() {
      GameSettings gameSettings = this.minecraft.gameSettings;
      VideoParams videoParams = this.broadcastController
         .getVideoParams(
            createInt2(gameSettings.streamKbps),
            createInt(gameSettings.streamFps),
            createFloat(gameSettings.streamBytesPerPixel),
            (float)this.minecraft.displayWidth / this.minecraft.displayHeight
         );
      switch (gameSettings.streamCompression) {
         case 0:
            videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
            break;
         case 1:
            videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
            break;
         case 2:
            videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
      }

      if (this.framebuffer == null) {
         this.framebuffer = new Framebuffer(videoParams.outputWidth, videoParams.outputHeight, false);
      } else {
         this.framebuffer.createBindFramebuffer(videoParams.outputWidth, videoParams.outputHeight);
      }

      if (gameSettings.streamPreferredServer != null && !gameSettings.streamPreferredServer.isEmpty()) {
         for (IngestServer ingestServer : this.getArray()) {
            if (ingestServer.serverUrl.equals(gameSettings.streamPreferredServer)) {
               this.broadcastController.setIngestServer(ingestServer);
               break;
            }
         }
      }

      this.intValue = videoParams.targetFps;
      this.flag6 = gameSettings.streamSendMetadata;
      this.broadcastController.checkVideoParams(videoParams);
      logger.info(
         marker, "Streaming at {}/{} at {} kbps to {}", videoParams.outputWidth, videoParams.outputHeight, videoParams.maxKbps, this.broadcastController.getIngestServer().serverUrl
      );
      this.broadcastController.checkString4(null, "Minecraft", null);
   }

   @Override
   public void handleUninitializedType2(BroadcastController.UninitializedType uninitializedType) {
      logger.debug(marker, "Broadcast state changed to {}", uninitializedType);
      if (uninitializedType == BroadcastController.UninitializedType.Initialized) {
         this.broadcastController.handleUninitializedType(BroadcastController.UninitializedType.Authenticated);
      }
   }

   public static Logger createLogger() {
      return logger;
   }

   @Override
   public ChatUserInfo getChatUserInfo(String string) {
      return (ChatUserInfo)this.map.get(string);
   }

   @Override
   public void handleString2(String string) {
      this.chatController.checkString5(this.text, string);
   }

   @Override
   public void handleString6(String string) {
   }

   @Override
   public void update17() {
   }

   @Override
   public void handleIngestServerTester(IngestServerTester ingestServerTester, IngestServerTester.UninitalizedType uninitalizedType) {
      logger.debug(marker, "Ingest test state changed to {}", uninitalizedType);
   }

   public static int createInt2(float f) {
      return MathHelper.floor_float(230.0F + f * 3270.0F);
   }

   @Override
   public boolean isActive7() {
      return this.broadcastController.isActive8();
   }

   @Override
   public void handleUninitializedType3(ChatController.UninitializedType uninitializedType) {
   }

   @Override
   public void handleIngestList(IngestList ingestList) {
   }

   public static IStream.ErrorType createErrorType(TwitchStream twitchStream, IStream.ErrorType errorType) {
      return twitchStream.errorType = errorType;
   }

   @Override
   public void update10() {
      this.update3();
      logger.info(marker, "Broadcast to Twitch has started");
   }

   @Override
   public void update() {
      int n = this.minecraft.gameSettings.streamChatEnabled;
      boolean flag3 = this.text != null && this.chatController.checkString4(this.text);
      boolean flag = this.chatController.getUninitializedType() == ChatController.UninitializedType.Initialized
         && (this.text == null || this.chatController.getCreatedType(this.text) == ChatController.CreatedType.Disconnected);
      if (n == 2) {
         if (flag3) {
            logger.debug(marker, "Disconnecting from twitch chat per user options");
            this.chatController.checkString(this.text);
         }
      } else if (n == 1) {
         if (flag && this.broadcastController.isFlag3()) {
            logger.debug(marker, "Connecting to twitch chat per user options");
            this.update2();
         }
      } else if (n == 0) {
         if (flag3 && !this.isActive()) {
            logger.debug(marker, "Disconnecting from twitch chat as user is no longer streaming");
            this.chatController.checkString(this.text);
         } else if (flag && this.isActive()) {
            logger.debug(marker, "Connecting to twitch chat as user is streaming");
            this.update2();
         }
      }

      this.broadcastController.update3();
      this.chatController.update2();
   }

   @Override
   public void handleErrorCode6(ErrorCode errorCode) {
      if (ErrorCode.failed(errorCode)) {
         logger.error(marker, "Chat failed to shutdown");
      }
   }

   @Override
   public void handleMetadata(Metadata metadata, long l, long l2) {
      if (this.isActive() && this.flag6) {
         long l3 = this.broadcastController.getLong2();
         String string = metadata.getString();
         String string2 = metadata.getString2();
         long l4 = this.broadcastController.getLong(metadata.getText(), l3 + l, string, string2);
         if (l4 < 0L) {
            logger.warn(marker, "Could not send stream metadata sequence from {} to {}: {}", l3 + l, l3 + l2, metadata);
         } else if (this.broadcastController.checkString3(metadata.getText(), l3 + l2, l4, string, string2)) {
            logger.debug(marker, "Sent stream metadata sequence from {} to {}: {}", l3 + l, l3 + l2, metadata);
         } else {
            logger.warn(marker, "Half-sent stream metadata sequence from {} to {}: {}", l3 + l, l3 + l2, metadata);
         }
      }
   }

   public static int createInt(float f) {
      return MathHelper.floor_float(10.0F + f * 50.0F);
   }

   @Override
   public void handleErrorCode5(ErrorCode errorCode) {
      if (ErrorCode.failed(errorCode)) {
         logger.error(marker, "Chat failed to initialize");
      }
   }

   private boolean checkSet(Set<ChatUserMode> set, Set<ChatUserSubscription> set2, int n) {
      return !set.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED)
         && (
            set.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR)
               || set.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR)
               || set.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF)
               || n == 0
               || n == 1 && set2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER)
         );
   }

   @Override
   public void update6() {
      if (this.broadcastController.isActive4()) {
         logger.debug(marker, "Requested commercial from Twitch");
      } else {
         logger.warn(marker, "Could not request commercial from Twitch");
      }
   }

   @Override
   public void handleString11(String string, ChatUserInfo[] chatUserInfoArray, ChatUserInfo[] chatUserInfoArray2, ChatUserInfo[] chatUserInfoArray3) {
      for (ChatUserInfo chatUserInfo : chatUserInfoArray2) {
         this.map.remove(chatUserInfo.displayName);
      }

      for (ChatUserInfo chatUserInfo2 : chatUserInfoArray3) {
         this.map.put(chatUserInfo2.displayName, chatUserInfo2);
      }

      for (ChatUserInfo chatUserInfo3 : chatUserInfoArray) {
         this.map.put(chatUserInfo3.displayName, chatUserInfo3);
      }
   }

   @Override
   public void handleErrorCode(ErrorCode errorCode) {
      logger.warn(marker, "Issue submitting frame: {} (Error code {})", ErrorCode.getString(errorCode), errorCode.getValue());
      this.minecraft
         .ingameGUI
         .getChatGUI()
         .printChatMessageWithOptionalDeletion(new ChatComponentText("Issue streaming frame: " + errorCode + " (" + ErrorCode.getString(errorCode) + ")"), 2);
   }

   static {
      try {
         if (Util.getOSType() == Util.EnumOS.WINDOWS) {
            System.loadLibrary("avutil-ttv-51");
            System.loadLibrary("swresample-ttv-0");
            System.loadLibrary("libmp3lame-ttv");
            if (System.getProperty("os.arch").contains("64")) {
               System.loadLibrary("libmfxsw64");
            } else {
               System.loadLibrary("libmfxsw32");
            }
         }

         flag5 = true;
      } catch (Throwable throwable) {
         flag5 = false;
      }
   }

   @Override
   public boolean isActive10() {
      return this.text != null && this.text.equals(this.broadcastController.getChannelInfo().name);
   }

   @Override
   public void update12() {
      logger.debug(marker, "Shutdown streaming");
      this.broadcastController.update4();
      this.chatController.update5();
   }

   @Override
   public boolean isActive2() {
      boolean flag = this.minecraft.gameSettings.streamMicToggleBehavior == 1;
      return this.flag4 || this.minecraft.gameSettings.streamMicVolume <= 0.0F || flag != this.flag;
   }

   @Override
   public void handleBoolean(boolean flag) {
      this.flag = flag;
      this.update3();
   }

   @Override
   public void handleStreamInfo(StreamInfo streamInfo) {
      logger.debug(marker, "Stream info updated; {} viewers on stream ID {}", streamInfo.viewers, streamInfo.streamId);
   }

   @Override
   public void handleErrorCode8(ErrorCode errorCode, AuthToken authToken) {
   }

   @Override
   public void handleString4(String string, String string2) {
   }

   public static BroadcastController broadcastControllerOf(TwitchStream twitchStream) {
      return twitchStream.broadcastController;
   }

   @Override
   public int getInt() {
      return this.isActive() ? this.broadcastController.getStreamInfo().viewers : 0;
   }

   @Override
   public void update14() {
   }

   @Override
   public boolean isActive6() {
      return flag5 && this.broadcastController.isFlag2();
   }

   @Override
   public void update16() {
      this.broadcastController.isActive2();
      this.flag4 = true;
      this.update3();
   }

   public static class Anon1 extends Thread {
      public final TwitchStream this$0;
      public final Property val$property;

      public void run() {
         try {
            URL url = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.val$property.getValue(), "UTF-8"));
            String string = HttpUtil.get(url);
            JsonObject jsonObject = JsonUtils.getJsonObject(new JsonParser().parse(string), "Response");
            JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "token");
            if (JsonUtils.getBoolean(jsonObject2, "valid")) {
               String string2 = JsonUtils.getString(jsonObject2, "user_name");
               TwitchStream.createLogger().debug(TwitchStream.marker, "Authenticated with twitch; username is {}", string2);
               AuthToken authToken = new AuthToken();
               authToken.data = this.val$property.getValue();
               TwitchStream.broadcastControllerOf(this.this$0).checkString2(string2, authToken);
               TwitchStream.chatControllerOf(this.this$0).setText(string2);
               TwitchStream.chatControllerOf(this.this$0).setAuthToken(authToken);
               Runtime.getRuntime().addShutdownHook(new Thread("Twitch shutdown hook") {
                  public void run() {
                     Anon1.this.this$0.update12();
                  }
               });
               TwitchStream.broadcastControllerOf(this.this$0).isActive();
               TwitchStream.chatControllerOf(this.this$0).isActive2();
            } else {
               TwitchStream.createErrorType(this.this$0, IStream.ErrorType.INVALID_TOKEN);
               TwitchStream.createLogger().error(TwitchStream.marker, "Given twitch access token is invalid");
            }
         } catch (IOException ioException) {
            TwitchStream.createErrorType(this.this$0, IStream.ErrorType.ERROR);
            TwitchStream.createLogger().error(TwitchStream.marker, "Could not authenticate with twitch", ioException);
         }
      }

      public Anon1(TwitchStream this$0, String arg0, Property val$property) {
         super(arg0);
         this.this$0 = this$0;
         this.val$property = val$property;
      }
   }
}
