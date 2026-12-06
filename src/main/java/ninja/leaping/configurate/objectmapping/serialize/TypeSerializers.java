package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.net.URI;
import java.net.URL;
import java.util.UUID;
import java.util.regex.Pattern;

public class TypeSerializers {
   private static final TypeSerializerCollection DEFAULT_SERIALIZERS = new TypeSerializerCollection(null);

   public static TypeSerializerCollection getDEFAULT_SERIALIZERS() {
      return DEFAULT_SERIALIZERS;
   }

   static {
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(URI.class), new URISerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(URL.class), new URLSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(UUID.class), new UUIDSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(
         typeToken -> typeToken.getRawType().isAnnotationPresent(ConfigSerializable.class), new AnnotatedObjectSerializer(null)
      );
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(NumberSerializer.getPredicate(), new NumberSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(String.class), new StringSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(Boolean.class), new BooleanSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(new MapTypeToken(), new MapSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(new ListTypeToken(), new ListSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(new EnumTypeToken(), new EnumValueSerializer(null));
      DEFAULT_SERIALIZERS.computeTypeSerializerCollection(TypeToken.of(Pattern.class), new PatternSerializer(null));
   }

   public static TypeSerializerCollection createTypeSerializerCollection() {
      return DEFAULT_SERIALIZERS.newChild();
   }
}
