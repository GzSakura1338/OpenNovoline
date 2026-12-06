package ninja.leaping.configurate;

import java.util.Collections;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class NullConfigValue extends ConfigValue {
   @Override
   public @Nullable Object getValue() {
      return null;
   }

   public int hashCode() {
      return 1009;
   }

   public String toString() {
      return "NullConfigValue{}";
   }

   @Override
   public void run() {
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      return null;
   }

   public @NonNull NullConfigValue computeConfigValue(@NonNull SimpleConfigurationNode simpleConfigurationNode) {
      return new NullConfigValue(simpleConfigurationNode);
   }

   @Override
   public @NonNull Iterable<SimpleConfigurationNode> getIterable() {
      return Collections.emptySet();
   }

   @Override
   public ValueType getValueType() {
      return ValueType.NULL;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode2(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      return null;
   }

   public boolean equals(Object object) {
      return object instanceof NullConfigValue;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable Object object) {
      return null;
   }

   public NullConfigValue(SimpleConfigurationNode simpleConfigurationNode) {
      super(simpleConfigurationNode);
   }

   @Override
   public void setValue(@Nullable Object object) {
   }
}
