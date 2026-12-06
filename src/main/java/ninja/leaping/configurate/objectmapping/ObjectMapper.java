package ninja.leaping.configurate.objectmapping;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public class ObjectMapper<T> {
   private final Constructor<T> constructor;
   public final Class<T> clazz;
   private final Map<String, FieldData> cachedFields = new LinkedHashMap();

   public static <T> BoundInstance forObject(@NotNull T object) throws ObjectMappingException {
      return ((ObjectMapper)forClass(Objects.requireNonNull(object).getClass())).bind(object);
   }

   public static <T> ObjectMapper<T> forClass(@NotNull Class<T> clazz) throws ObjectMappingException {
      return DefaultObjectMapperFactory.getInstance().getMapper(clazz);
   }

   public ObjectMapper(Class<T> clazz2) throws ObjectMappingException {
      this.clazz = clazz2;
      Constructor constructor = null;

      try {
         constructor = clazz2.getDeclaredConstructor();
         constructor.setAccessible(true);
      } catch (NoSuchMethodException noSuchMethodException) {
      }

      this.constructor = constructor;
      Class clazz = clazz2;

      do {
         this.collectFields(this.cachedFields, clazz);
      } while (!(clazz = clazz.getSuperclass()).equals(Object.class));
   }

   public T constructObject() throws ObjectMappingException {
      if (this.constructor == null) {
         throw new ObjectMappingException("No zero-arg constructor is available for class " + this.clazz + " but is required to construct new instances!");
      } else {
         try {
            return (T)this.constructor.newInstance();
         } catch (IllegalAccessException | InvocationTargetException | InstantiationException object) {
            throw new ObjectMappingException("Unable to create instance of target class " + this.clazz, object);
         }
      }
   }

   public Class<T> getClazz() {
      return this.clazz;
   }

   public void collectFields(Map<String, FieldData> map, Class<? super T> clazz) throws ObjectMappingException {
      for (Field field : clazz.getDeclaredFields()) {
         if (field.isAnnotationPresent(Setting.class)) {
            Setting hasText6 = (Setting)field.getAnnotation(Setting.class);
            String string = hasText6.value();
            if (string.isEmpty()) {
               throw new ObjectMappingException("Empty path");
            }

            DefaultFieldData typeTokenHolder = new DefaultFieldData(field, hasText6.getText());
            field.setAccessible(true);
            if (!map.containsKey(string)) {
               map.put(string, typeTokenHolder);
            }
         }
      }
   }

   public BoundInstance getBoundInstance() throws ObjectMappingException {
      return new BoundInstance<>(this, this.constructObject());
   }

   public BoundInstance bind(T t) {
      return new BoundInstance<>(this, t);
   }

   public static Map cachedFieldsOf(ObjectMapper objectMapper) {
      return objectMapper.cachedFields;
   }

   public Class<T> getClazz2() {
      return this.clazz;
   }

   public boolean isEnabled() {
      return this.constructor != null;
   }
}
