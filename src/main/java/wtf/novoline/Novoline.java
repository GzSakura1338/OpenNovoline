package wtf.novoline;

import com.thealtening.api.response.Account;
import com.thealtening.api.retriever.AsynchronousDataRetriever;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.skidunion.UserInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.ModuleRegistry;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.command.ChatCommandListener;
import wtf.novoline.command.NovolineCommandHandler;
import wtf.novoline.font.CachedFontManager;
import wtf.novoline.font.FontManager;
import wtf.novoline.gui.LoginScreen;
import wtf.novoline.gui.WelcomeScreen;
import wtf.novoline.gui.alt.ProfileManagerPanel;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.irc.NovolineIrcClient;
import wtf.novoline.module.ModuleRegistryHolder;
import wtf.novoline.script.ScriptManager;
import wtf.novoline.utils.RelationManager;
import wtf.novoline.utils.TaskScheduler;
import wtf.novoline.utils.notification.NotificationManager;

public final class Novoline {
   private static final Logger LOGGER = LogManager.getLogger();
   private TaskScheduler taskScheduler;
   private ModuleRegistry moduleRegistry;
   private final boolean unusedFinalFlag;
   private static Novoline instance;
   private UserInfo userInfo;
   private ServerData serverData;
   private LoginScreen loginScreen;
   private NovolineIrcClient ircClient;
   private ModuleManager moduleManager;
   private ScriptManager scriptManager;
   private boolean unusedState;
   private NovolineCommandHandler commandHandler;
   private boolean unusedState2;
   private final Minecraft minecraft;
   private ClickGuiScreen clickGuiScreen;
   private WelcomeScreen welcomeScreen;
   private final String version = "6.99";
   private NotificationManager notificationManager;
   private ProfileManagerPanel altManager;
   private final Path dataDirectory;
   private FontManager fontManager;
   private String unusedText;
   private RelationManager relationManager;
   private ChatCommandListener chatCommandListener;
   private final AsynchronousDataRetriever alteningRetriever;

   public FontManager getFontManager() {
      return this.fontManager;
   }

   public void setUserInfo(UserInfo userInfo) {
      this.userInfo = userInfo;
   }

   public ServerData getServerData() {
      return this.serverData;
   }

   public boolean alwaysFalse() {
      return false;
   }

   public CompletableFuture<Account> getAlteningAccount() {
      return this.alteningRetriever.getAccountDataAsync();
   }

   public void setCommandHandler(NovolineCommandHandler novolineCommandHandler) {
      this.commandHandler = novolineCommandHandler;
   }

   public ClickGuiScreen getClickGuiScreen() {
      return this.clickGuiScreen;
   }

   public NotificationManager getNotificationManager() {
      return this.notificationManager;
   }

   public void setUnusedState2(boolean flag) {
      this.unusedState2 = flag;
   }

   public void setClickGuiScreen(ClickGuiScreen clickGuiScreen) {
      this.clickGuiScreen = clickGuiScreen;
   }

   public void saveDefaultConfig() {
      try {
         this.getModuleManager().getConfigManager().save("default");
      } catch (IOException ioException) {
         getLogger().warn("An I/O error occurred while " + ioException.getMessage() + "!", ioException);
      } catch (ObjectMappingException objectMappingException) {
         getLogger().warn("An I/O error occurred while serializing config!", objectMappingException);
      }
   }

   public String getUnusedText() {
      return this.unusedText;
   }

   public Novoline() {
      this.unusedFinalFlag = false;
      this.unusedState2 = false;
      this.minecraft = Minecraft.getMinecraft();
      this.moduleRegistry = ModuleRegistryHolder.get(ModuleRegistryHolder.INSTANCE);
      this.commandHandler = new NovolineCommandHandler(this);
      this.alteningRetriever = new AsynchronousDataRetriever(null);
      this.fontManager = CachedFontManager.create();
      this.dataDirectory = Paths.get(this.minecraft.mcDataDir.getAbsolutePath()).resolve("Novoline");
      if (instance != null) {
         throw new IllegalStateException("Cannot instantiate " + this.getClass().getCanonicalName() + " twice");
      }
   }

   public AsynchronousDataRetriever getAlteningRetriever() {
      return this.alteningRetriever;
   }

   public void setLoginScreen(LoginScreen loginScreen) {
      this.loginScreen = loginScreen;
   }

   public boolean isUnusedState2() {
      return this.unusedState2;
   }

   public ChatCommandListener getChatCommandListener() {
      return this.chatCommandListener;
   }

   public String getDataDirectoryPath() {
      return this.minecraft.mcDataDir.getAbsolutePath() + "\\Novoline\\";
   }

   public void setNotificationManager(NotificationManager notificationManager) {
      this.notificationManager = notificationManager;
   }

   public void noop2() {
   }

   public void setIrcClient(NovolineIrcClient novolineIrcClient) {
      this.ircClient = novolineIrcClient;
   }

   public TaskScheduler getTaskScheduler() {
      return this.taskScheduler;
   }

   public ModuleRegistry getModuleRegistry() {
      return this.moduleRegistry;
   }

   public void setUnusedText(String string) {
      this.unusedText = string;
   }

   public void setScriptManager(ScriptManager scriptManager) {
      this.scriptManager = scriptManager;
   }

   public NovolineIrcClient getIrcClient() {
      return this.ircClient;
   }

   public ScriptManager getScriptManager() {
      return this.scriptManager;
   }

   public Path getDataDirectory() {
      return this.dataDirectory;
   }

   public WelcomeScreen getWelcomeScreen() {
      return this.welcomeScreen;
   }

   public void setModuleManager(ModuleManager moduleManager) {
      this.moduleManager = moduleManager;
   }

   public static Novoline getInstance() {
      try {
         if (instance == null) {
            instance = new Novoline();
         }

         return instance;
      } catch (Throwable throwable) {
         LOGGER.warn(throwable);
         throw throwable;
      }
   }

   public void setRelationManager(RelationManager relationManager) {
      this.relationManager = relationManager;
   }

   public Minecraft getMinecraft() {
      return this.minecraft;
   }

   public void setAltManager(ProfileManagerPanel profileManagerPanel) {
      this.altManager = profileManagerPanel;
   }

   public String getVersion() {
      return "6.99";
   }

   public RelationManager getRelationManager() {
      return this.relationManager;
   }

   public void setTaskScheduler(TaskScheduler taskScheduler) {
      this.taskScheduler = taskScheduler;
   }

   public void setWelcomeScreen(WelcomeScreen welcomeScreen) {
      this.welcomeScreen = welcomeScreen;
   }

   public LoginScreen getLoginScreen() {
      return this.loginScreen;
   }

   public void setChatCommandListener(ChatCommandListener chatCommandListener) {
      this.chatCommandListener = chatCommandListener;
   }

   public NovolineCommandHandler getCommandHandler() {
      return this.commandHandler;
   }

   public static Logger getLogger() {
      return LOGGER;
   }

   public void setServerData(@NotNull ServerData serverData) {
      this.serverData = serverData;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public void setUnusedState(boolean flag) {
      this.unusedState = flag;
   }

   public boolean isNotInitialized() {
      return this.moduleManager == null || this.relationManager == null || this.notificationManager == null;
   }

   public ProfileManagerPanel getAltManager() {
      return this.altManager;
   }

   public void noop() {
   }

   public boolean isUnusedState() {
      return this.unusedState;
   }

   public UserInfo getUserInfo() {
      return this.userInfo;
   }
}
