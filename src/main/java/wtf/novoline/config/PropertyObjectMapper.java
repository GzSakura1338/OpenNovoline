package wtf.novoline.config;

import java.lang.reflect.Field;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import ninja.leaping.configurate.objectmapping.ObjectMapper;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.module.value.Property;
import ninja.leaping.configurate.objectmapping.FieldData;

public final class PropertyObjectMapper<T> extends ObjectMapper<T> {
   public static @NonNull String createText(@NonNull Field field, @NonNull ConfigKey configKey) {
      return configKey.value();
   }

   @Override
   public void collectFields(Map<String, FieldData> map, @NonNull Class<? super T> clazz) throws ObjectMappingException {
      boolean flag = false;
      Field[] declaredFields = clazz.getDeclaredFields();
      int n = declaredFields.length;
      int n2 = 115;

      for (int i = 0; i < n; i++) {
         Field field = declaredFields[i];
         if (Property.class.isAssignableFrom(field.getType()) && field.isAnnotationPresent(ConfigKey.class)) {
            flag = true;
            field.setAccessible(true);
            PropertyFieldData typeTokenHolderSub = new PropertyFieldData(field, null);
            ConfigKey configKey = (ConfigKey)field.getAnnotation(ConfigKey.class);
            String string = createText(field, configKey);
            if (!map.containsKey(string)) {
               map.put(string, typeTokenHolderSub);
            }
         }
      }

      if (!flag) {
         super.collectFields(map, clazz);
      }
   }

   public PropertyObjectMapper(Class<T> clazz) throws ObjectMappingException {
      super(clazz);
   }
}
