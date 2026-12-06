package ninja.leaping.configurate;

import java.util.Collections;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class ScalarConfigValue extends ConfigValue {
   private volatile Object value;

   public int hashCode() {
      return 7 + Objects.hashCode(this.value);
   }

   @Override
   public void setValue(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (!this.simpleConfigurationNode.getOptions().acceptsType(Objects.requireNonNull(object).getClass())) {
         throw new IllegalArgumentException("Configuration does not accept objects of type " + object.getClass());
      } else {
         this.value = object;
      }
   }

   @Override
   public @Nullable Object getValue() {
      return this.value;
   }

   public boolean equals(Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         ScalarConfigValue scalarConfigValue = (ScalarConfigValue)object;
         return Objects.equals(this.value, scalarConfigValue.value);
      } else {
         return false;
      }
   }

   @Override
   public @NonNull Iterable<SimpleConfigurationNode> getIterable() {
      return Collections.emptySet();
   }

   public String toString() {
      return "ScalarConfigValue{value=" + this.value + '}';
   }

   public ScalarConfigValue(SimpleConfigurationNode simpleConfigurationNode) {
      super(simpleConfigurationNode);
   }

   public @NonNull ScalarConfigValue computeConfigValue(@NonNull SimpleConfigurationNode simpleConfigurationNode) {
      ScalarConfigValue scalarConfigValue = new ScalarConfigValue(simpleConfigurationNode);
      scalarConfigValue.value = this.value;
      return scalarConfigValue;
   }

   @Override
   public ValueType getValueType() {
      return ValueType.SCALAR;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      return null;
   }

   @Override
   public void run() {
      this.value = null;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode2(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      return null;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable Object object) {
      return null;
   }
}
