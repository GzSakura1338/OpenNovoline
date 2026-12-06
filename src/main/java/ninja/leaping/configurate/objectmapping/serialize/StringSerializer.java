package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.InvalidTypeException;

public class StringSerializer implements TypeSerializer<String> {
   public String deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws InvalidTypeException {
      return configurationNode.getString();
   }

   private StringSerializer() {
   }

   public StringSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable String string, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(string);
   }
}
