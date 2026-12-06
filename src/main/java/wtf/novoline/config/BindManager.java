package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.utils.notification.NotificationType;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.hocon.HoconConfigurationLoader;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.Novoline;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.ModuleMap;
import wtf.novoline.module.value.Keybind;

public final class BindManager {
   private final int intValue;
   private static ConfigurationOptions OPTIONS;
   private final ModuleManager moduleManager;
   private Path file;

   public void load() {
      ModuleMap modules = this.moduleManager.getModules();
      boolean flag = false;
      Map map = this.readBinds();

      for (Entry entry : (Iterable<Entry>) (map.entrySet())) {
         String string = (String)entry.getKey();
         Keybind keybind = (Keybind)entry.getValue();

         for (Entry entry2 : modules.entrySet()) {
            if (((String)entry2.getKey()).equalsIgnoreCase(string)) {
               ((ModuleHolder)entry2.getValue()).getModule().setBind(keybind);
            }
         }
      }
   }

   @NotNull
   private Map<String, Keybind> readBinds() {
      Path file = this.getFile();
      boolean flag = false;
      if (Files.notExists(file, new LinkOption[0])) {
         Novoline.getLogger().error("Binds file doesn't exist");
         return Collections.emptyMap();
      } else {
         ConfigurationOptions options = this.getOptions();
         HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder().computeAbstractConfigurationLoaderBuilder(options).computeAbstractConfigurationLoaderBuilder(file).getAbstractConfigurationLoaderSub();

         ConfigurationNode configurationNode;
         try {
            configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(options);
         } catch (IOException ioException) {
            Novoline.getLogger().error("An I/O error occurred while reading binds", ioException);
            return Collections.emptyMap();
         }

         Map map = Collections.emptyMap();

         try {
            map = configurationNode.computeValue(new KeybindMapTypeToken2(this));
            return map == null ? Collections.emptyMap() : map;
         } catch (ObjectMappingException objectMappingException) {
            Novoline.getLogger().error("An I/O error occurred while deserializing binds", objectMappingException);
            return map;
         }
      }
   }

   @NotNull
   private ConfigurationOptions getOptions() {
      if (OPTIONS == null) {
         ConfigurationOptions configurationOptions = ConfigurationOptions.defaults();
         configurationOptions.getSerializers().computeTypeSerializerCollection(TypeToken.of(Keybind.class), new KeybindSerializer());
         OPTIONS = configurationOptions;
         return configurationOptions;
      } else {
         return OPTIONS;
      }
   }

   @Nullable
   private Path getOrCreateFile() {
      Path file = this.getFile();
      boolean flag = false;
      if (Files.notExists(file, new LinkOption[0])) {
         try {
            Files.createFile(file);
         } catch (IOException ioException) {
            Novoline.getLogger().warn("An I/O error occurred while creating binds file!", ioException);
            return null;
         }
      }

      return file;
   }

   @NotNull
   public Path getFile() {
      return this.file == null ? (this.file = this.moduleManager.getNovoline().getDataDirectory().resolve("binds.novo")) : this.file;
   }

   public BindManager(@NotNull ModuleManager moduleManager, int intValue) {
      this.moduleManager = moduleManager;
      this.intValue = intValue;
   }

   public boolean save() {
      boolean flag = false;
      int n = 81;

      try {
         Path orCreateFile = this.getOrCreateFile();
         if (orCreateFile == null) {
            return false;
         } else {
            ModuleMap modules = this.moduleManager.getModules();
            ObjectSet objectSet = modules.entrySet();
            Map map = new java.util.HashMap();

            for (Object object : objectSet) {
               Entry entry = (Entry)object;
               map.put(entry.getKey(), ((ModuleHolder)entry.getValue()).getModule().getBind().getValue());
            }
            ConfigurationOptions options = this.getOptions();
            HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder().computeAbstractConfigurationLoaderBuilder(options).computeAbstractConfigurationLoaderBuilder(orCreateFile).getAbstractConfigurationLoaderSub();

            ConfigurationNode configurationNode;
            try {
               configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(options);
            } catch (IOException ioException) {
               Novoline.getLogger().warn("An I/O error occurred while reading binds file!", ioException);
               flag = true;
               throw ioException;
            }

            try {
               configurationNode.setValue(new KeybindMapTypeToken(this), map);
            } catch (ObjectMappingException objectMappingException) {
               Novoline.getLogger().warn("An I/O error occurred while serializing binds!", objectMappingException);
               flag = true;
               throw objectMappingException;
            }

            try {
               abstractConfigurationLoaderSub.save(configurationNode);
            } catch (IOException ioException2) {
               Novoline.getLogger().warn("An I/O error occurred while creating binds file!", ioException2);
               flag = true;
               throw ioException2;
            }

            return true;
         }
      } catch (Throwable throwable) {
         Novoline.getInstance().getNotificationManager().show("Cannot save binds!", 5000, NotificationType.ERROR);
         if (!flag) {
            Novoline.getLogger().warn("An unexpected error occurred while deleting config file!", throwable);
         }

         return false;
      }
   }
}
