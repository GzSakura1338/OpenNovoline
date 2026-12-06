package ninja.leaping.configurate.objectmapping;

import java.util.Map.Entry;
import ninja.leaping.configurate.ConfigurationNode;
import ninja.leaping.configurate.objectmapping.ObjectMapper;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;

public class BoundInstance<T> {
   public final ObjectMapper objectMapper;
   private final T value;

   public T getValue() {
      return this.value;
   }

   public T computeValue(ConfigurationNode configurationNode) throws ObjectMappingException {
      for (Entry entry : (Iterable<Entry>) (ObjectMapper.cachedFieldsOf(this.objectMapper).entrySet())) {
         ConfigurationNode configurationNode2 = configurationNode.getNode(entry.getKey());
         ((FieldData)entry.getValue()).handleValue(this.value, configurationNode2);
      }

      return this.value;
   }

   public BoundInstance(ObjectMapper objectMapper, Object object) {
      this.objectMapper = objectMapper;
      this.value = (T)object;
   }

   public void setConfigurationNode(ConfigurationNode configurationNode) throws ObjectMappingException {
      for (Entry entry : (Iterable<Entry>) (ObjectMapper.cachedFieldsOf(this.objectMapper).entrySet())) {
         ConfigurationNode configurationNode2 = configurationNode.getNode(entry.getKey());
         ((FieldData)entry.getValue()).handleValue2(this.value, configurationNode2);
      }
   }
}
