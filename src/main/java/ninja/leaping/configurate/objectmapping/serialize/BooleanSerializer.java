package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.Types;
import ninja.leaping.configurate.objectmapping.InvalidTypeException;

public class BooleanSerializer implements TypeSerializer<Boolean> {
   public Boolean deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws InvalidTypeException {
      return configurationNode.isEnabled3();
   }

   public BooleanSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Boolean booleanValue, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(Types.asBoolean(booleanValue));
   }

   private BooleanSerializer() {
   }
}
