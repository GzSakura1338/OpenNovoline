package ninja.leaping.configurate.objectmapping.serialize;

import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.lang.reflect.ParameterizedType;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.ConfigurationOptions;
import ninja.leaping.configurate.SimpleConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class MapSerializer implements TypeSerializer<Map<?, ?>> {
   public Map<?, ?> deserialize(@NonNull TypeToken<?> typeToken, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      Object2ObjectLinkedOpenHashMap object2ObjectLinkedOpenHashMap = new Object2ObjectLinkedOpenHashMap();
      boolean flag = false;
      if (configurationNode.isEnabled4()) {
         if (!(typeToken.getType() instanceof ParameterizedType)) {
            throw new ObjectMappingException("Raw types are not supported for collections");
         }

         TypeToken typeToken2 = typeToken.resolveType(Map.class.getTypeParameters()[0]);
         TypeToken typeToken3 = typeToken.resolveType(Map.class.getTypeParameters()[1]);
         TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(typeToken2);
         TypeSerializer typeSerializer2 = configurationNode.getOptions().getSerializers().get(typeToken3);
         if (typeSerializer == null) {
            throw new ObjectMappingException("No type serializer available for type " + typeToken2);
         }

         if (typeSerializer2 == null) {
            throw new ObjectMappingException("No type serializer available for type " + typeToken3);
         }

         for (Entry entry : configurationNode.getChildrenMap().entrySet()) {
            Object object = typeSerializer.deserialize(typeToken2, SimpleConfigurationNode.root(ConfigurationOptions.defaults()).setValue(entry.getKey()));
            Object object2 = typeSerializer2.deserialize(typeToken3, (ConfigurationNode)entry.getValue());
            if (object != null && object2 != null) {
               object2ObjectLinkedOpenHashMap.put(object, object2);
            }
         }
      }

      return object2ObjectLinkedOpenHashMap;
   }

   private MapSerializer() {
   }

   public MapSerializer(MapTypeToken typeTokenSub9) {
      this();
   }

   public void serialize(@NonNull TypeToken<?> typeToken, @Nullable Map<?, ?> map, @NonNull ConfigurationNode configurationNode) throws ObjectMappingException {
      if (!(typeToken.getType() instanceof ParameterizedType)) {
         throw new ObjectMappingException("Raw types are not supported for collections");
      } else if (map == null) {
         configurationNode.setValue((java.lang.Object) null);
      } else {
         TypeToken typeToken2 = typeToken.resolveType(Map.class.getTypeParameters()[0]);
         TypeToken typeToken3 = typeToken.resolveType(Map.class.getTypeParameters()[1]);
         TypeSerializer typeSerializer = configurationNode.getOptions().getSerializers().get(typeToken2);
         TypeSerializer typeSerializer2 = configurationNode.getOptions().getSerializers().get(typeToken3);
         if (typeSerializer == null) {
            throw new ObjectMappingException("No type serializer available for type " + typeToken2);
         } else if (typeSerializer2 == null) {
            throw new ObjectMappingException("No type serializer available for type " + typeToken3);
         } else {
            configurationNode.setValue(ImmutableMap.of());

            for (Entry entry : map.entrySet()) {
               SimpleConfigurationNode simpleConfigurationNode = SimpleConfigurationNode.root(ConfigurationOptions.defaults());
               typeSerializer.serialize(typeToken2, entry.getKey(), simpleConfigurationNode);
               typeSerializer2.serialize(typeToken3, entry.getValue(), configurationNode.getNode(simpleConfigurationNode.getValue2()));
            }
         }
      }
   }
}
