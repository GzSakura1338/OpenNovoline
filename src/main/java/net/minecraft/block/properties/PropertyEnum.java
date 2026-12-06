package net.minecraft.block.properties;

import com.google.common.base.Predicate;
import com.google.common.collect.Collections2;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.minecraft.util.IStringSerializable;

public class PropertyEnum<T extends Enum<T> & IStringSerializable> extends PropertyHelper<T> {
   private final Map<String, T> nameToValue = Maps.<String, T>newHashMap();
   private final ImmutableSet<T> allowedValues;

   @Override
   public Collection<T> getAllowedValues() {
      return this.allowedValues;
   }

   public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> create(String string, Class<T> clazz, Collection<T> collection) {
      return new PropertyEnum<>(string, clazz, collection);
   }

   public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> create(String string, Class<T> clazz, Predicate<T> predicate) {
      return create(string, clazz, Collections2.filter(Lists.<T>newArrayList((T[])clazz.getEnumConstants()), predicate));
   }

   public String getName(T t) {
      return ((IStringSerializable)t).getName();
   }

   public PropertyEnum(String string, Class<T> valueClass, Collection<T> collection) {
      super(string, valueClass);
      this.allowedValues = ImmutableSet.copyOf(collection);

      for (Enum enumValue : collection) {
         String name = ((IStringSerializable)enumValue).getName();
         if (this.nameToValue.containsKey(name)) {
            throw new IllegalArgumentException("Multiple values have the same name '" + name + "'");
         }

         this.nameToValue.put(name, (T) enumValue);
      }
   }
}
