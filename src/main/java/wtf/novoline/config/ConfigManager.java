package wtf.novoline.config;

import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.module.visuals.HUD;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.hocon.HoconConfigurationLoader;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializerCollection;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializers;
import wtf.novoline.Novoline;
import wtf.novoline.module.ConfigSerializable;
import wtf.novoline.module.FactoryModuleHolder;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.ModuleMap;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.Checks;
import wtf.novoline.utils.InvalidArgumentException;

public final class ConfigManager {
   private final int intValue;
   private final ModuleManager moduleManager;
   public boolean loaded;
   private static ConfigurationOptions OPTIONS;

   public ConfigManager(@NotNull ModuleManager moduleManager, int intValue) {
      this.moduleManager = moduleManager;
      this.intValue = intValue;
   }

   @NotNull
   private ConfigurationOptions getOptions(short s, int n, short s2) {
      long l = ((long)s << 48 | (long)n << 32 >>> 16 | (long)s2 << 48 >>> 48) ^ 47318893455125L;
      long l2 = l ^ 1449299163666L;
      int n2 = (int)((l ^ 1449299163666L) >>> 32);
      int n3 = (int)((l ^ 1449299163666L) << 32 >>> 48);
      int n4 = (int)(l2 << 48 >>> 48);
      if (OPTIONS == null) {
         ConfigurationOptions configurationOptions = ConfigurationOptions.defaults().withObjectMapperFactory(new PropertyMapperFactory());
         TypeSerializerCollection typeSerializerCollection = TypeSerializers.createTypeSerializerCollection();
         typeSerializerCollection.computeTypeSerializerCollection(new PropertyTypeToken2(this), new PropertySerializer());
         typeSerializerCollection.computeTypeSerializerCollection(TypeToken.of(ModuleMap.class), new ModuleMapSerializer(n2, n3, this.moduleManager, (short)n4));
         typeSerializerCollection.computeTypeSerializerCollection(typeToken -> {
            Class rawType = typeToken.getRawType();

            boolean flag;
            do {
               if (!(flag = rawType.isAnnotationPresent(ConfigSerializable.class))) {
                  rawType = rawType.getSuperclass();
               }
            } while (!flag && rawType != null && rawType.getSuperclass() != null);

            return flag;
         }, new ModuleSerializer(this.moduleManager));
         typeSerializerCollection = TypeSerializers.getDEFAULT_SERIALIZERS().computeTypeSerializerCollection(typeSerializerCollection);
         configurationOptions = configurationOptions.withSerializers(typeSerializerCollection);
         OPTIONS = configurationOptions;
         return configurationOptions;
      } else {
         return OPTIONS;
      }
   }

   public String saveToString(@NotNull String string) throws IOException, ObjectMappingException {
      long l = 47318893455125L ^ 28661588117305L;
      long l2 = l ^ 134927997157323L;
      int n = (int)((l ^ 134927997157323L) >>> 48);
      int n2 = (int)((l ^ 134927997157323L) << 16 >>> 32);
      int n3 = (int)(l2 << 48 >>> 48);
      Path path = this.getConfigFile(string);
      StringWriter stringWriter = new StringWriter();
      ConfigurationOptions configurationOptions = this.getOptions((short)n, n2, (short)n3);
      HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder()
         .computeAbstractConfigurationLoaderBuilder(configurationOptions)
         .computeAbstractConfigurationLoaderBuilder(path)
         .computeAbstractConfigurationLoaderBuilder(() -> new BufferedWriter(stringWriter))
         .getAbstractConfigurationLoaderSub();

      ConfigurationNode configurationNode;
      try {
         configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(configurationOptions);
      } catch (IOException ioException) {
         throw new ConfigIOException(ioException);
      }

      ClientConfig clientConfig = ClientConfig.of(this, string);
      configurationNode.setValue(TypeToken.of(ClientConfig.class), clientConfig);
      abstractConfigurationLoaderSub.save(configurationNode);
      return stringWriter.toString();
   }

   public boolean delete(@NotNull String string) throws IOException {
      Path path = this.getConfigFile(string);
      if (Files.notExists(path, new LinkOption[0])) {
         throw new FileNotFoundException();
      } else {
         Files.deleteIfExists(path);
         return true;
      }
   }

   public void load(@NotNull String string, boolean flag, ModuleCategory[] moduleCategoryArray) throws IOException, ObjectMappingException {
      Path path = this.getConfigFile(string);
      this.load(path, flag, moduleCategoryArray);
      ClickGUI module = Modules.CLICKGUI.getModule();
      HUD hud = Modules.HUD.getModule();
      module.setAppliedDpiScale(module.getDpiScale().getValue());
      this.loaded = true;
   }

   @NotNull
   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public void load(@NotNull String string, boolean flag) throws IOException, ObjectMappingException {
      Path path = this.getConfigFile(string);
      this.load(path, flag);
      ClickGUI module = Modules.CLICKGUI.getModule();
      HUD hud = Modules.HUD.getModule();
      if (module.getMode().checkText2("Crystal")) {
         module.setAppliedDpiScale(module.getDpiScaleCrystal().getValue());
      } else {
         module.setAppliedDpiScale(module.getDpiScale().getValue());
      }

      this.loaded = true;
   }

   @NotNull
   public Path getConfigFile(@NotNull String string) {
      Checks.notBlank(string, "name");
      return this.getConfigDirectory().resolve(string + ".novo");
   }

   private static <T extends Exception> T createException(T t) {
      return t;
   }

   public void load(@NotNull Path path, boolean flag, ModuleCategory[] moduleCategoryArray) throws IOException, ObjectMappingException {
      long l = 47318893455125L ^ 29050595877670L;
      long l2 = l ^ 135024290749396L;
      int n = (int)((l ^ 135024290749396L) >>> 48);
      int n2 = (int)((l ^ 135024290749396L) << 16 >>> 32);
      int n3 = (int)(l2 << 48 >>> 48);
      if (Files.notExists(path, new LinkOption[0])) {
         throw new FileNotFoundException("file doesn't exist");
      } else {
         ConfigurationOptions configurationOptions = this.getOptions((short)n, n2, (short)n3);
         HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder().computeAbstractConfigurationLoaderBuilder(configurationOptions).computeAbstractConfigurationLoaderBuilder(path).getAbstractConfigurationLoaderSub();

         ConfigurationNode configurationNode;
         try {
            configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(configurationOptions);
         } catch (IOException ioException) {
            throw new ConfigIOException(ioException);
         }

         ClientConfig clientConfig = configurationNode.computeValue(TypeToken.of(ClientConfig.class));
         if (clientConfig != null) {
            if (clientConfig.getConfigVersion() != this.intValue) {
               throw new InvalidArgumentException();
            } else {
               ModuleMap modules = this.moduleManager.getModules();

               for (ModuleHolder moduleHolder : modules.values()) {
                  if (Arrays.asList(moduleCategoryArray).contains(moduleHolder.getModule().getModuleCategory())) {
                     moduleHolder.getModule().setEnabled(false);
                  }
               }

               for (Entry entry : clientConfig.getOptions().entrySet()) {
                  String string = (String)entry.getKey();
                  ModuleHolder moduleHolder2 = (ModuleHolder)entry.getValue();
                  FactoryModuleHolder factoryModuleHolder;
                  if (Arrays.asList(moduleCategoryArray).contains(moduleHolder2.getModule().getModuleCategory()) && (factoryModuleHolder = (FactoryModuleHolder)modules.get(string)) != null) {
                     for (Entry entry2 : (Iterable<Entry>) (factoryModuleHolder.getProperties().entrySet())) {
                        String string2 = (String)entry2.getKey();
                        PropertyCopier fieldHolder = (PropertyCopier)entry2.getValue();

                        try {
                           fieldHolder.copy(moduleHolder2.getModule(), factoryModuleHolder.getModule(), flag);
                        } catch (Throwable throwable) {
                           Novoline.getLogger()
                              .warn("An error occurred while updating property: value: " + string2 + ", module: " + factoryModuleHolder.getName(), throwable);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public Path getConfigDirectory() {
      Path dataDirectory = this.moduleManager.getNovoline().getDataDirectory();
      Path path = dataDirectory.resolve("configs");
      if (Files.isRegularFile(path, new LinkOption[0])) {
         boolean flag = false;

         for (int i = 1; i < Integer.MAX_VALUE; i++) {
            try {
               Files.move(path, dataDirectory.resolve("configs-" + i));
               flag = true;
               break;
            } catch (FileAlreadyExistsException fileAlreadyExistsException) {
            } catch (IOException ioException) {
               Novoline.getLogger().error("An I/O error occurred while creating configs folder", ioException);
            }
         }

         if (!flag) {
            Novoline.getLogger().error("User created 2.147.483.648 configs-# files. Cannot create configs folder");
         }
      }

      boolean flag2 = Files.notExists(path, new LinkOption[0]);

      IOException ioException2;
      try {
         if (!flag2) {
            return path;
         }

         try {
            Files.createDirectories(path);
            return path;
         } catch (IOException ioException3) {
            ioException2 = ioException3;
         }
      } catch (InvalidArgumentException invalidArgumentException) {
         throw createException(invalidArgumentException);
      }

      Novoline.getLogger().error("An I/O error occurred while creating configs folder", ioException2);
      ioException2.printStackTrace();
      return path;
   }

   public boolean save(@NotNull String string) throws IOException, ObjectMappingException {
      long l = 47318893455125L ^ 34715908285857L;
      long l2 = l ^ 139865508404563L;
      int n = (int)((l ^ 139865508404563L) >>> 48);
      int n2 = (int)((l ^ 139865508404563L) << 16 >>> 32);
      int n3 = (int)(l2 << 48 >>> 48);
      Path path = this.getConfigFile(string);
      if (Files.notExists(path, new LinkOption[0])) {
         Files.createFile(path);
      }

      ConfigurationOptions configurationOptions = this.getOptions((short)n, n2, (short)n3);
      HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder().computeAbstractConfigurationLoaderBuilder(configurationOptions).computeAbstractConfigurationLoaderBuilder(path).getAbstractConfigurationLoaderSub();

      ConfigurationNode configurationNode;
      try {
         configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(configurationOptions);
      } catch (IOException ioException) {
         throw new ConfigIOException(ioException);
      }

      ClientConfig clientConfig = ClientConfig.of(this, string);
      configurationNode.setValue(TypeToken.of(ClientConfig.class), clientConfig);
      abstractConfigurationLoaderSub.save(configurationNode);
      return true;
   }

   public int getNumber() {
      return this.intValue;
   }

   public void load(@NotNull Path path, boolean flag) throws IOException, ObjectMappingException {
      long l = 47318893455125L ^ 83347392380185L;
      long l2 = l ^ 47741902734827L;
      int n = (int)((l ^ 47741902734827L) >>> 48);
      int n2 = (int)((l ^ 47741902734827L) << 16 >>> 32);
      int n3 = (int)(l2 << 48 >>> 48);
      if (Files.notExists(path, new LinkOption[0])) {
         throw new FileNotFoundException("file doesn't exist");
      } else {
         ConfigurationOptions configurationOptions = this.getOptions((short)n, n2, (short)n3);
         HoconConfigurationLoader abstractConfigurationLoaderSub = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder().computeAbstractConfigurationLoaderBuilder(configurationOptions).computeAbstractConfigurationLoaderBuilder(path).getAbstractConfigurationLoaderSub();

         ConfigurationNode configurationNode;
         try {
            configurationNode = abstractConfigurationLoaderSub.computeConfigurationNode(configurationOptions);
         } catch (IOException ioException) {
            throw new ConfigIOException(ioException);
         }

         ClientConfig clientConfig = configurationNode.computeValue(TypeToken.of(ClientConfig.class));
         if (clientConfig != null) {
            if (clientConfig.getConfigVersion() != this.intValue) {
               throw new InvalidArgumentException();
            } else {
               ModuleMap modules = this.moduleManager.getModules();
               if (flag) {
                  for (ModuleHolder moduleHolder : modules.values()) {
                     moduleHolder.getModule().setEnabled(false);
                  }
               }

               for (Entry entry : clientConfig.getOptions().entrySet()) {
                  String string = (String)entry.getKey();
                  ModuleHolder moduleHolder2 = (ModuleHolder)entry.getValue();
                  FactoryModuleHolder factoryModuleHolder;
                  if ((factoryModuleHolder = (FactoryModuleHolder)modules.get(string)) != null) {
                     for (Entry entry2 : (Iterable<Entry>) (factoryModuleHolder.getProperties().entrySet())) {
                        String string2 = (String)entry2.getKey();
                        PropertyCopier fieldHolder = (PropertyCopier)entry2.getValue();

                        try {
                           fieldHolder.copy(moduleHolder2.getModule(), factoryModuleHolder.getModule(), flag);
                        } catch (Throwable throwable) {
                           Novoline.getLogger()
                              .warn("An error occurred while updating property: value: " + string2 + ", module: " + factoryModuleHolder.getName(), throwable);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public List<String> listConfigs() {
      Stream<Path> stream;
      try {
         stream = Files.walk(this.getConfigDirectory());
      } catch (IOException ioException) {
         Novoline.getLogger().error("An I/O error occurred while getting contents of configs folder", ioException);
         return Collections.emptyList();
      }

      return (List<String>)stream.filter(path -> Files.isRegularFile((Path) path, new LinkOption[0]))
         .map(Path::getFileName)
         .map(Path::toString)
         .filter(string -> string.endsWith(".novo"))
         .map(string2 -> string2.substring(0, string2.length() - ".novo".length()))
         .collect(Collectors.toCollection(ObjectArrayList::new));
   }
}
