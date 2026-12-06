package wtf.novoline.module;

import wtf.novoline.utils.chat.EmptyChatComponent;
import wtf.novoline.utils.chat.ClientMessage;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializerCollection;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.config.ModuleSerializer;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.Novoline;
import wtf.novoline.event.ModuleToggleEvent;
import wtf.novoline.config.ConfigFile;
import wtf.novoline.config.ConfigSetupException;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.ModuleListRemoveTask;
import wtf.novoline.module.value.KeyBindValues;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.event.EventBus;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.awt.Color;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.skidunion.UserInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.command.Command;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.value.KeybindValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.notification.NotificationType;

@ConfigSerializable
public class Module {
   private static final Map MAP2 = new HashMap(13);
   public String suffix;
   public final Minecraft minecraft;
   public Runnable unblock;
   public Color cyan;
   public String displayName;
   public Runnable transactionThenUnblock;
   private final Cache<Class<? extends Module>, Module> moduleCache;
   public Runnable sendTransactionOrFakeAttack;
   public double arrayListCenterX;
   @ConfigKey("enabled")
   public final BooleanValue enabled;
   public Runnable runnable4;
   @ConfigKey("hidden")
   public final BooleanValue hidden;
   public final ModuleManager moduleManager;
   public Runnable placeStoneBelow;
   public double[] doubleConstants;
   public double arrayListCenterY;
   private Stopwatch toggleStopwatch;
   public Runnable runnable6;
   private double arrayListY;
   public ItemStack fakeSwordStack;
   public final int defaultKey;
   public final Logger logger;
   public final ModuleCategory moduleCategory;
   public String fallSoundName;
   @ConfigKey("display-name")
   public final StringValue customName;
   public final KeybindValue bind;
   public ModuleRegistry moduleRegistry = ModuleRegistryHolder.get(ModuleRegistryHolder.INSTANCE);
   public final String description;
   public boolean[] booleanConstants;
   public Stopwatch enabledStopwatch;
   public Color red;
   public final String name;
   private ScaleAnimation scaleAnimation2;
   private Stopwatch expandStopwatch;
   public int[] intConstants;
   public ConfigFile configFile;
   public final Novoline novoline;

   public final boolean isEnabled() {
      return this.enabled.getValue();
   }

   public void sendPacket(@NotNull Packet<?> packet) {
      if (this.minecraft.thePlayer != null) {
         this.minecraft.thePlayer.sendQueue.addToSendQueue(packet);
      }
   }

   public Stopwatch getStopwatch2() {
      return this.toggleStopwatch;
   }

   @NotNull
   public Novoline getNovoline() {
      return this.novoline;
   }

   public void debug(Object... objectArray) {
      if (this.moduleRegistry.isPrivilegedRank()) {
         String string = Arrays.toString(objectArray);
         String string2 = "§3Novoline §8>> §r";
         this.minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string2 + string));
      }
   }

   @Nullable
   public String getDescription() {
      return this.description;
   }

   public void sendPacketSilently(@NotNull Packet<?> packet) {
      if (this.minecraft.thePlayer != null) {
         this.minecraft.thePlayer.sendQueue.addToSendQueueUnregistered(packet);
      }
   }

   @NotNull
   public Logger getLogger() {
      return this.logger;
   }

   @NotNull
   public String getDisplayName() {
      String string = this.customName.getValue();
      boolean flag = false;
      HUD module = Modules.HUD.getModule();
      return string != null && !string.isEmpty() ? string : this.displayName;
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull ModuleCategory moduleCategory, @NotNull String name, @NotNull String displayName) {
      this(moduleManager, name, displayName, 0, moduleCategory, null, null);
   }

   public void setEnabled(boolean flag) {
      if (this.enabled.getValue() != flag) {
         this.enabled.setValue(flag);
         if (flag) {
            this.enable();
         } else {
            this.disable();
         }
      }
   }

   public Stopwatch getStopwatch4() {
      return this.expandStopwatch;
   }

   public void setBind(Keybind keybind) {
      this.bind.setValue(keybind);
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String displayName, @NotNull ModuleCategory moduleCategory, @Nullable String description, @Nullable String string) {
      this(moduleManager, displayName, displayName, 0, moduleCategory, description, string);
   }

   @NotNull
   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   public void setHidden(boolean flag) {
      this.hidden.setValue(flag);
      HUD module = Modules.HUD.getModule();
      module.refreshArrayList();
   }

   public void onEnable() {
   }

   public <M extends Module> void disableConflicting(@NotNull Class<? extends M> clazz) {
      Module module = this.getModule(clazz);
      int n = 6;
      if (module.isEnabled()) {
         this.notify(module.getName() + " was disabled to prevent flags/errors", 1000, NotificationType.WARNING);
         module.toggle();
      }
   }

   public double getArrayListY() {
      return this.arrayListY;
   }

   public void printChat(@Nullable ClientMessage clientMessage, boolean flag) {
      Object object;
      if (clientMessage != null) {
         if (flag) {
            object = clientMessage.computeClientMessage(Command.BASE_SUB34);
         } else {
            object = clientMessage;
         }
      } else {
         object = Command.I_CHAT_COMPONENT;
      }

      this.minecraft.thePlayer.printChatMessage((IChatComponent)object);
   }

   public void disableWithWarning(String string, int n) {
      if (this.enabled.getValue()) {
         this.setEnabled(false);
         this.notify(this.getDisplayName(), string, n, NotificationType.WARNING);
         this.novoline.getTaskScheduler().schedule(new ModuleListRemoveTask(this, 40, TaskTiming.TICK));
      }
   }

   public void setCustomName(String string) {
      this.customName.setValue(string);
   }

   public void setArrayListY(double d) {
      this.arrayListY = d;
   }

   public boolean hasLowRank() {
      return Integer.parseInt(UserInfo.rank) < 3;
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String name, @NotNull String displayName, @NotNull ModuleCategory moduleCategory, @Nullable String description) {
      this(moduleManager, name, displayName, 0, moduleCategory, description, null);
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String name, @NotNull String displayName, int defaultKey, @NotNull ModuleCategory moduleCategory) {
      this(moduleManager, name, displayName, defaultKey, moduleCategory, null, null);
   }

   @NotNull
   public String getArrayListText() {
      String string = this.getDisplayName() + this.getSuffix();
      boolean flag = false;
      HUD module = Modules.HUD.getModule();
      String string2 = module.getModuleListNameCase().getValue().toLowerCase();
      switch (string2) {
         case "basic":
            return string;
         case "lower":
            return string.toLowerCase();
         case "upper":
            return string.toUpperCase();
         default:
            return string;
      }
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull ModuleCategory moduleCategory, @NotNull String displayName) {
      this(moduleManager, displayName, displayName, 0, moduleCategory, null, null);
   }

   public int getDefaultKey() {
      return this.defaultKey;
   }

   public void notify(String string, int n, NotificationType notificationType) {
      this.notify(ColorCodes.createText3(notificationType.name().toLowerCase()), string, 2000, notificationType);
   }

   public final boolean isHidden() {
      return this.hidden.getValue();
   }

   public ConfigFile getConfigFile() {
      return this.configFile;
   }

   public float getCategoryHue() {
      switch (this.moduleCategory) {
         case COMBAT:
            return 0.9F;
         case MOVEMENT:
            return 0.55F;
         case VISUALS:
            return 0.45F;
         case PLAYER:
            return 0.1F;
         default:
            return 0.0F;
      }
   }

   public Module(
      @NotNull ModuleManager moduleManager, @NotNull String name, @NotNull String displayName, @NotNull ModuleCategory moduleCategory, @Nullable String description, @Nullable String string
   ) {
      this(moduleManager, name, displayName, 0, moduleCategory, description, string);
   }

   public void configureSerializers(@NotNull TypeSerializerCollection typeSerializerCollection) {
   }

   public final void disable() {
      EventBus.unregister(this);
      this.onDisable();
      this.scaleAnimation2.pulse();
      this.toggleStopwatch.reset();
      this.enabledStopwatch.reset();
   }

   public <ModuleT extends Module> ModuleT getModule(Class<? extends ModuleT> clazz) {
      try {
         return (ModuleT)this.moduleCache.get(clazz, () -> this.moduleManager.getModule(clazz));
      } catch (ExecutionException executionException) {
         throw new RuntimeException(executionException);
      }
   }

   public void printChat(@NotNull String string, boolean flag) {
      this.printChat(ClientMessage.createClientMessage(string), flag);
   }

   public boolean toggle() {
      if (this.enabled.getValue()) {
         this.setEnabled(false);
         EventBus.post(new ModuleToggleEvent());
         return false;
      } else {
         this.setEnabled(true);
         EventBus.post(new ModuleToggleEvent());
         return true;
      }
   }

   public void notify(String string, String string2, int n, NotificationType notificationType) {
      this.novoline.getNotificationManager().show(string, string2, n, notificationType);
   }

   public void printChat(@Nullable ClientMessage clientMessage) {
      this.printChat(clientMessage, false);
   }

   public Module(
      @NotNull ModuleManager moduleManager,
      @NotNull String name,
      @NotNull String displayName,
      int defaultKey,
      @NotNull ModuleCategory moduleCategory,
      @Nullable String description,
      @Nullable String string
   ) {
      this.sendTransactionOrFakeAttack = this.moduleRegistry.sendTransactionOrFakeAttack;
      this.transactionThenUnblock = this.moduleRegistry.transactionThenUnblock;
      this.unblock = this.moduleRegistry.unblock;
      this.placeStoneBelow = this.moduleRegistry.placeStoneBelow;
      this.fakeSwordStack = this.moduleRegistry.fakeSwordStack;
      this.intConstants = this.moduleRegistry.intConstants;
      this.doubleConstants = this.moduleRegistry.doubleConstants;
      this.booleanConstants = this.moduleRegistry.booleanConstants;
      this.fallSoundName = "game.player.hurt.fall.small";
      this.logger = LogManager.getLogger();
      this.enabledStopwatch = new Stopwatch();
      this.enabled = BooleanValue.createBooleanValue(false);
      this.hidden = BooleanValue.createBooleanValue(false);
      this.customName = StringValue.createStringValue("");
      this.bind = KeyBindValues.of(KeyboardKeybind.of(0));
      this.expandStopwatch = new Stopwatch();
      this.toggleStopwatch = new Stopwatch();
      this.scaleAnimation2 = new ScaleAnimation();
      this.arrayListCenterX = 0.0;
      this.arrayListCenterY = 0.0;
      this.arrayListY = 0.0;
      this.red = new Color(255, 0, 0);
      this.cyan = new Color(0, 255, 255);
      this.moduleCache = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.MINUTES).build();
      this.moduleManager = moduleManager;
      this.novoline = moduleManager.getNovoline();
      this.minecraft = this.novoline.getMinecraft();
      this.name = name;
      this.moduleCategory = moduleCategory;
      this.defaultKey = defaultKey;
      this.description = description;
      this.displayName = displayName;
      ModuleSettings.register(new ModuleSetting("MODULE_BIND", "Bind", SettingType.BINDABLE, this, this.bind));
      if (string != null) {
         this.configFile = ConfigFile.of(this.novoline.getDataDirectory().resolve(string + ".novo"));
         TypeSerializerCollection serializers = this.configFile.getLoader().getDefaultOptions().getSerializers();
         serializers.computeTypeSerializerCollection(typeToken -> {
            Class rawType = typeToken.getRawType();
            byte b = 6;

            boolean flag;
            do {
               if (!(flag = rawType.isAnnotationPresent(ConfigSerializable.class))) {
                  rawType = rawType.getSuperclass();
               }
            } while (!flag && rawType != null && rawType.getSuperclass() != null);

            return flag;
         }, new ModuleSerializer(moduleManager));
         this.configureSerializers(serializers);

         try {
            this.configFile.load();
         } catch (ConfigSetupException configSetupException) {
            configSetupException.printStackTrace();
         }
      }
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String displayName, @NotNull ModuleCategory moduleCategory) {
      this(moduleManager, displayName, displayName, 0, moduleCategory, null, null);
   }

   public void setSuffix(String string) {
      if (string != null && string.isEmpty()) {
         this.suffix = "";
      } else {
         HUD module = Modules.HUD.getModule();
         String string2 = module.getModuleListSuffixes().getValue().toLowerCase();
         switch (string2) {
            case "none":
               this.suffix = "";
               break;
            case "basic":
               this.suffix = "§7 " + string;
               break;
            case "dash":
               this.suffix = "§7 - " + string;
               break;
            case "bracket":
               this.suffix = "§7 [" + string + "]";
               break;
            default:
               this.suffix = "";
         }
      }
   }

   public void printChat(@NotNull String string) {
      this.printChat(ClientMessage.createClientMessage(string));
   }

   public void notify(String string, String string2, NotificationType notificationType) {
      this.notify(string, string2, 2000, notificationType);
   }

   public void run8() {
      this.minecraft.thePlayer.printChatMessage(EmptyChatComponent.createEmptyChatComponent());
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   public final void enable() {
      EventBus.register(this);
      this.onEnable();
      this.scaleAnimation2.start(0.05);
      this.toggleStopwatch.reset();
      this.enabledStopwatch.reset();
      this.arrayListY = 0.0;
   }

   public void onDisable() {
   }

   public KeybindValue getBind() {
      return this.bind;
   }

   public void renderArrayListScaled(Runnable runnable) {
      this.scaleAnimation2.render(this.arrayListCenterX, this.arrayListCenterY, 0.025, runnable, 200L, 100L);
   }

   public void setDisplayName(@NotNull String string) {
      this.displayName = string;
   }

   @NotNull
   public String getSuffix() {
      return this.suffix == null ? "" : this.suffix;
   }

   public void disableConflicting(@NotNull Class<? extends Module>... clazzArray) {
      boolean flag = false;

      for (Class clazz : clazzArray) {
         Module module = this.getModule(clazz);
         if (module.isEnabled()) {
            module.toggle();
            this.notify(this.getDisplayName(), module.name + " was disabled to prevent flags/errors", 1000, NotificationType.WARNING);
         }
      }
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String displayName, @NotNull ModuleCategory moduleCategory, @Nullable String description) {
      this(moduleManager, displayName, displayName, 0, moduleCategory, description, null);
   }

   public ScaleAnimation getScaleAnimation2() {
      return this.scaleAnimation2;
   }

   public Module(@NotNull ModuleManager moduleManager, @NotNull String name, @NotNull String displayName, int defaultKey, @NotNull ModuleCategory moduleCategory, @Nullable String description) {
      this(moduleManager, name, displayName, defaultKey, moduleCategory, description, null);
   }

   @NotNull
   public String getDisplayName2() {
      return this.displayName;
   }

   public boolean checkModulesArray(Modules... modulesArray) {
      return Arrays.stream(modulesArray).anyMatch(modules -> modules.<Module>getModule().isEnabled());
   }
}
