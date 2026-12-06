package net.minecraft.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;

public class RegistryNamespaced<K, V> extends RegistrySimple<K, V> implements IObjectIntIterable<V> {
   public final Map<V, K> inverseObjectRegistry;
   public final ObjectIntIdentityMap underlyingIntegerMap = new ObjectIntIdentityMap();

   @Override
   public Map<K, V> createUnderlyingMap() {
      return HashBiMap.create();
   }

   @Override
   public boolean containsKey(K k) {
      return super.containsKey((K)k);
   }

   public K getNameForObject(V v) {
      return (K)this.inverseObjectRegistry.get(v);
   }

   @Override
   public Iterator<V> iterator() {
      return this.underlyingIntegerMap.iterator();
   }

   public int getIDForObject(V v) {
      return this.underlyingIntegerMap.get(v);
   }

   public RegistryNamespaced() {
      this.inverseObjectRegistry = ((BiMap)this.registryObjects).inverse();
   }

   public V getObjectById(int n) {
      return (V)this.underlyingIntegerMap.getByValue(n);
   }

   public void register(int n, K k, V v) {
      this.underlyingIntegerMap.put(v, n);
      this.putObject((K)k, (V)v);
   }

   @Override
   public V getObject(K k) {
      return super.getObject((K)k);
   }
}
