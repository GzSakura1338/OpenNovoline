package ninja.leaping.configurate;

import java.util.Iterator;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.SimpleConfigurationNode;
import ninja.leaping.configurate.ValueType;

public abstract class ConfigValue {
   public final @NonNull SimpleConfigurationNode simpleConfigurationNode;

   public abstract void setValue(@Nullable Object object);

   public abstract @NonNull ConfigValue computeConfigValue(@NonNull SimpleConfigurationNode simpleConfigurationNode);

   public void run() {
      ValueType.createTextArray();
      Iterator iterator = this.getIterable().iterator();

      while (iterator.hasNext()) {
         SimpleConfigurationNode simpleConfigurationNode = (SimpleConfigurationNode)iterator.next();
         simpleConfigurationNode.attached = false;
         iterator.remove();
         if (simpleConfigurationNode.getParentEnsureAttached().equals(this.simpleConfigurationNode)) {
            simpleConfigurationNode.run2();
         }
      }
   }

   public abstract @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable Object object);

   public abstract @Nullable Object getValue();

   public abstract @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode);

   public abstract @Nullable SimpleConfigurationNode computeSimpleConfigurationNode2(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode);

   public ConfigValue(@NonNull SimpleConfigurationNode simpleConfigurationNode) {
      this.simpleConfigurationNode = simpleConfigurationNode;
   }

   public abstract @NonNull Iterable<SimpleConfigurationNode> getIterable();

   public abstract ValueType getValueType();
}
