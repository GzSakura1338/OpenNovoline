package wtf.novoline.config;

import com.typesafe.config.ConfigException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.hocon.HoconConfigurationLoader;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializerCollection;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializers;

public final class ConfigFile {
   private static final Logger LOGGER = LogManager.getLogger();
   private final HoconConfigurationLoader loader;
   private ConfigurationNode root;
   private final Path path;

   @NotNull
   public ConfigurationNode getRoot() {
      if (this.root == null) {
         throw new IllegalStateException("config is not loaded yet!");
      } else {
         return this.root;
      }
   }

   @NotNull
   private ConfigurationOptions createOptions() {
      ConfigurationOptions configurationOptions = ConfigurationOptions.defaults().withObjectMapperFactory(new PropertyMapperFactory());
      TypeSerializerCollection typeSerializerCollection = TypeSerializers.createTypeSerializerCollection();
      typeSerializerCollection.computeTypeSerializerCollection(new PropertyTypeToken(this), new PropertySerializer());
      typeSerializerCollection = TypeSerializers.getDEFAULT_SERIALIZERS().computeTypeSerializerCollection(typeSerializerCollection);
      return configurationOptions.withSerializers(typeSerializerCollection);
   }

   @NotNull
   public ConfigurationNode getNode(String string) {
      ConfigurationNode root = this.getRoot();
      boolean flag = false;
      if (string != null && !string.trim().isEmpty()) {
         return root.getNode(string);
      } else {
         throw new IllegalArgumentException("version may not be blank!");
      }
   }

   public void save() throws IOException {
      try {
         this.loader.save(this.getRoot());
      } catch (IOException ioException) {
         throw new IOException("An error occurred while saving the config!", ioException);
      }
   }

   @NotNull
   public static ConfigFile of(@NotNull Path path) {
      return new ConfigFile(path);
   }

   private ConfigFile(@NotNull Path path) {
      this.path = path;
      this.loader = HoconConfigurationLoader.createHoconConfigurationLoaderBuilder()
         .computeAbstractConfigurationLoaderBuilder(this.createOptions())
         .computeAbstractConfigurationLoaderBuilder(this.path)
         .getAbstractConfigurationLoaderSub();
   }

   public void setRoot(@NotNull ConfigurationNode configurationNode) {
      this.root = configurationNode;
   }

   public void load() throws ConfigSetupException {
      Path path = this.path;
      boolean flag = false;

      try {
         if (Files.notExists(path, new LinkOption[0])) {
            try {
               Path parent = path.getParent();
               if (parent != null) {
                  Files.createDirectories(parent);
               }

               Files.createFile(path);
            } catch (IOException ioException) {
               throw new IOException("Cannot create new file: " + path.getFileName(), ioException);
            }
         }

         if (Files.isDirectory(path, new LinkOption[0])) {
            try {
               Files.move(
                  path, path.resolveSibling(path.getFileName() + "-" + Math.abs(ThreadLocalRandom.current().nextInt())), StandardCopyOption.REPLACE_EXISTING
               );
               Files.createFile(path);
               this.load();
            } catch (IOException ioException2) {
               throw new ConfigSetupException("An error occurred while renaming a folder with the same name as config's", ioException2);
            }
         } else {
            this.root = this.loader.getConfigurationNode();
         }
      } catch (Throwable throwable) {
         if (throwable.getCause() instanceof ConfigException) {
            try {
               Files.move(
                  path, path.resolveSibling(path.getFileName() + "-" + Math.abs(ThreadLocalRandom.current().nextInt())), StandardCopyOption.REPLACE_EXISTING
               );
               Files.createFile(path);
               this.load();
            } catch (IOException ioException3) {
               throw new ConfigSetupException("An error occurred while renaming the config file", ioException3);
            }
         } else {
            throw new ConfigSetupException("An error occurred while setting up the config!", throwable);
         }
      }
   }

   @NotNull
   public HoconConfigurationLoader getLoader() {
      return this.loader;
   }
}
