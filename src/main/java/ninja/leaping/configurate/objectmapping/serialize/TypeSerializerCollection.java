package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.reflect.TypeToken;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import wtf.novoline.utils.Checks;

public class TypeSerializerCollection {
   private final SerializerList serializerList = new SerializerList(null);
   private final Map<TypeToken<?>, TypeSerializer<?>> typeMatches = new ConcurrentHashMap();
   private final TypeSerializerCollection parent;

   public <T> TypeSerializerCollection computeTypeSerializerCollection(TypeToken<T> typeToken, TypeSerializer<? super T> typeSerializer) {
      this.serializerList.add(new RegisteredSerializer((TypeToken)Objects.requireNonNull(typeToken, "type"), (TypeSerializer)Objects.requireNonNull(typeSerializer), null));
      this.typeMatches.clear();
      return this;
   }

   public TypeSerializerCollection newChild() {
      return new TypeSerializerCollection(this);
   }

   public TypeSerializerCollection(TypeSerializerCollection parent) {
      this.parent = parent;
   }

   public <T> TypeSerializer<T> get(TypeToken<T> typeToken) {
      typeToken = ((TypeToken)Objects.requireNonNull(typeToken)).wrap();
      int n = 68;
      TypeSerializer typeSerializer = (TypeSerializer)this.typeMatches.computeIfAbsent(typeToken, this.serializerList);
      if (typeSerializer == null && this.parent != null) {
         typeSerializer = this.parent.get(typeToken);
      }

      return typeSerializer;
   }

   public <T> TypeSerializerCollection computeTypeSerializerCollection(Predicate<TypeToken<T>> predicate, TypeSerializer<? super T> typeSerializer) {
      this.serializerList
         .add(new RegisteredSerializer((Predicate)Objects.requireNonNull(predicate, "test"), (TypeSerializer)Objects.requireNonNull(typeSerializer, "serializer"), null));
      this.typeMatches.clear();
      return this;
   }

   public TypeSerializerCollection computeTypeSerializerCollection(TypeSerializerCollection typeSerializerCollection) {
      Checks.notNull(typeSerializerCollection, "collection");
      TypeSerializerCollection typeSerializerCollection2 = TypeSerializers.createTypeSerializerCollection();
      typeSerializerCollection2.serializerList.addAllAbsent(typeSerializerCollection.serializerList);
      typeSerializerCollection2.serializerList.addAllAbsent(this.serializerList);
      boolean flag = false;
      return typeSerializerCollection2;
   }
}
