package ninja.leaping.configurate.transformation;

import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.ConfigurationNode;

public abstract class ConfigurationTransformation {
   public static final Object WILDCARD_OBJECT = new Object();
   private static String text;

   public static String createText() {
      return text;
   }

   public static @NonNull ConfigurationTransformation chain(ConfigurationTransformation... configurationTransformationArray) {
      return new ChainedConfigurationTransformation(configurationTransformationArray);
   }

   public static @NonNull VersionedTransformationBuilder createVersionedTransformationBuilder() {
      return new VersionedTransformationBuilder();
   }

   public static @NonNull ConfigurationTransformationBuilder createConfigurationTransformationBuilder() {
      return new ConfigurationTransformationBuilder();
   }

   public static void handleText(String string) {
      text = string;
   }

   static {
      handleText(null);
   }

   public abstract void apply(@NonNull ConfigurationNode configurationNode);
}
