package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import ninja.leaping.configurate.objectmapping.serialize.RegisteredSerializer;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;

public final class SerializerList extends CopyOnWriteArrayList<RegisteredSerializer> implements Function<TypeToken<?>, TypeSerializer<?>> {
   public TypeSerializer<?> apply(TypeToken<?> typeToken) {
      Iterator iterator = this.iterator();
      int n = 68;

      while (iterator.hasNext()) {
         RegisteredSerializer registeredSerializer = (RegisteredSerializer)iterator.next();

         try {
            if (RegisteredSerializer.createPredicate(registeredSerializer).test(typeToken)) {
               return RegisteredSerializer.serializerOf(registeredSerializer);
            }
         } catch (Exception exception) {
            throw new RuntimeException(RegisteredSerializer.serializerOf(registeredSerializer).getClass().getCanonicalName(), exception);
         }
      }

      return null;
   }

   private SerializerList() {
   }

   public SerializerList(TypeSerializerCollectionAccessMarker helper74) {
      this();
   }
}
