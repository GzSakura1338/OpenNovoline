package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.net.URI;
import java.net.URISyntaxException;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class URISerializer implements TypeSerializer<URI> {
   public URI deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      String string = configurationNode.getString();
      if (string == null) {
         throw new ObjectMappingException("No value present in node " + configurationNode);
      } else {
         try {
            return new URI(string);
         } catch (URISyntaxException uriSyntaxException) {
            throw new ObjectMappingException("Invalid URI string provided for " + configurationNode.getValue() + ": got " + string);
         }
      }
   }

   public URISerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   private URISerializer() {
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable URI uri, @NonNull ConfigurationNode configurationNode) {
      configurationNode.setValue(uri != null ? uri.toString() : null);
   }
}
