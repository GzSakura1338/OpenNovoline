package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.net.MalformedURLException;
import java.net.URL;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class URLSerializer implements TypeSerializer<URL> {
   private URLSerializer() {
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable URL url, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(url != null ? url.toString() : null);
   }

   public URL deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      String string = configurationNode.getString();
      if (string == null) {
         throw new ObjectMappingException("No value present in node " + configurationNode);
      } else {
         try {
            return new URL(string);
         } catch (MalformedURLException malformedURLException) {
            throw new ObjectMappingException("Invalid URL string provided for " + configurationNode.getValue() + ": got " + string);
         }
      }
   }

   public URLSerializer(MapTypeToken typeTokenSub9) {
      this();
   }
}
