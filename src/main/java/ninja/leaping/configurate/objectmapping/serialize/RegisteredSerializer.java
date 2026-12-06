package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.function.Predicate;

public final class RegisteredSerializer {
   private final Predicate<TypeToken<?>> predicate;
   private final TypeSerializer<?> serializer;

   public RegisteredSerializer(TypeToken typeToken, TypeSerializer serializer, TypeSerializerCollectionAccessMarker helper74) {
      this(typeToken, serializer);
   }

   private RegisteredSerializer(Predicate<TypeToken<?>> predicate, TypeSerializer<?> serializer) {
      this.predicate = predicate;
      this.serializer = serializer;
   }

   private RegisteredSerializer(TypeToken<?> typeToken, TypeSerializer<?> serializer) {
      this(new SuperTypePredicate(typeToken), serializer);
   }

   public RegisteredSerializer(Predicate predicate, TypeSerializer serializer, TypeSerializerCollectionAccessMarker helper74) {
      this(predicate, serializer);
   }

   public static TypeSerializer serializerOf(RegisteredSerializer registeredSerializer) {
      return registeredSerializer.serializer;
   }

   public static Predicate createPredicate(RegisteredSerializer registeredSerializer) {
      return registeredSerializer.predicate;
   }
}
