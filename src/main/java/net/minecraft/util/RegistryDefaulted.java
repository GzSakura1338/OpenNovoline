package net.minecraft.util;

public class RegistryDefaulted<K, V> extends RegistrySimple<K, V> {
   private final V defaultObject;

   public RegistryDefaulted(V v) {
      this.defaultObject = (V)v;
   }

   @Override
   public V getObject(K k) {
      Object object = super.getObject((K)k);
      return (V)(object == null ? this.defaultObject : object);
   }
}
