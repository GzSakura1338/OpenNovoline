package net.minecraft.server.management;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class LowerStringMap<V> implements Map<String, V> {
   private final Map<String, V> internalMap = Maps.<String, V>newLinkedHashMap();

   public Set<String> keySet() {
      return this.internalMap.keySet();
   }

   public boolean containsValue(Object object) {
      return this.internalMap.containsKey(object);
   }

   public boolean isEmpty() {
      return this.internalMap.isEmpty();
   }

   public V get(Object object) {
      return (V)this.internalMap.get(object.toString().toLowerCase());
   }

   public Collection<V> values() {
      return this.internalMap.values();
   }

   public boolean containsKey(Object object) {
      return this.internalMap.containsKey(object.toString().toLowerCase());
   }

   public int size() {
      return this.internalMap.size();
   }

   public void clear() {
      this.internalMap.clear();
   }

   public Set<Entry<String, V>> entrySet() {
      return this.internalMap.entrySet();
   }

   public V put(String string, V v) {
      return (V)this.internalMap.put(string.toLowerCase(), v);
   }

   public V remove(Object object) {
      return (V)this.internalMap.remove(object.toString().toLowerCase());
   }

   public void putAll(Map<? extends String, ? extends V> map) {
      for (Entry entry : map.entrySet()) {
         this.put((String)entry.getKey(), (V)entry.getValue());
      }
   }
}
