package net.minecraft.util;

import org.apache.commons.lang3.Validate;

public class RegistryNamespacedDefaultedByKey<K, V> extends RegistryNamespaced<K, V> {
   private final K defaultValueKey;
   private V defaultValue;

   @Override
   public V getObject(K k) {
      Object object = super.getObject((K)k);
      return (V)(object == null ? this.defaultValue : object);
   }

   public RegistryNamespacedDefaultedByKey(K k) {
      this.defaultValueKey = (K)k;
   }

   @Override
   public V getObjectById(int n) {
      Object object = super.getObjectById(n);
      return (V)(object == null ? this.defaultValue : object);
   }

   public void validateKey() {
      Validate.notNull(this.defaultValueKey);
   }

   @Override
   public void register(int n, K k, V v) {
      if (this.defaultValueKey.equals(k)) {
         this.defaultValue = (V)v;
      }

      super.register(n, (K)k, (V)v);
   }
}
