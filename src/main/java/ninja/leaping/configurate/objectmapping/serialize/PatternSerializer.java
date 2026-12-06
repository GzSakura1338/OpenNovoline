package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class PatternSerializer implements TypeSerializer<Pattern> {
   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Pattern pattern, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(pattern != null ? pattern.pattern() : null);
   }

   private PatternSerializer() {
   }

   public PatternSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public Pattern deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      try {
         return Pattern.compile(configurationNode.getString());
      } catch (PatternSyntaxException patternSyntaxException) {
         throw new ObjectMappingException(patternSyntaxException);
      }
   }
}
