package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.reflect.TypeToken;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class ListSerializer implements TypeSerializer<List<?>> {
   private ListSerializer() {
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable List<?> list, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      if (!(typeToken.getType() instanceof ParameterizedType)) {
         throw new ObjectMappingException("Raw types are not supported for collections");
      } else if (list == null) {
         configurationNode.setValue((java.lang.Object) null);
      } else {
         TypeToken typeToken2 = typeToken.resolveType(List.class.getTypeParameters()[0]);
         TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(typeToken2);
         if (typeSerializer == null) {
            throw new ObjectMappingException("No applicable type serializer for type " + typeToken2);
         } else {
            configurationNode.setValue(ImmutableList.of());

            for (Object object : list) {
               typeSerializer.serialize(typeToken2, object, configurationNode.getHelper10());
            }
         }
      }
   }

   public ListSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public List<?> deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      if (!(typeToken.getType() instanceof ParameterizedType)) {
         throw new ObjectMappingException("Raw types are not supported for collections");
      } else {
         TypeToken typeToken2 = typeToken.resolveType(List.class.getTypeParameters()[0]);
         TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(typeToken2);
         if (typeSerializer == null) {
            throw new ObjectMappingException("No applicable type serializer for type " + typeToken2);
         } else if (!configurationNode.isEnabled()) {
            Object object = configurationNode.getValue2();
            return object != null ? Lists.<Object>newArrayList(typeSerializer.deserialize(typeToken2, configurationNode)) : new ArrayList();
         } else {
            List childrenList = configurationNode.getChildrenList();
            ArrayList arrayList = new ArrayList(childrenList.size());

            for (ConfigurationNode configurationNode2 : (Iterable<ConfigurationNode>) (childrenList)) {
               arrayList.add(typeSerializer.deserialize(typeToken2, configurationNode2));
            }

            return arrayList;
         }
      }
   }
}
