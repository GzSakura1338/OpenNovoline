package ninja.leaping.configurate.util;

import com.google.common.collect.ImmutableSet;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentMap;

public class SynchronizedWrapper<K, V> implements ConcurrentMap<K, V> {
   private final Map<K, V> backing;

   public int hashCode() {
      synchronized (this.backing) {
         return this.backing.hashCode();
      }
   }

   public boolean isEmpty() {
      synchronized (this.backing) {
         return this.backing.isEmpty();
      }
   }

   public boolean containsValue(Object object) {
      synchronized (this.backing) {
         return this.backing.containsKey(object);
      }
   }

   public V put(K k, V v) {
      synchronized (this.backing) {
         return (V)this.backing.put(k, v);
      }
   }

   public SynchronizedWrapper(Map backing, MapFactoriesAccessMarker helper66) {
      this(backing);
   }

   public Set<K> keySet() {
      synchronized (this.backing) {
         return ImmutableSet.copyOf(this.backing.keySet());
      }
   }

   public V putIfAbsent(K k, V v) {
      synchronized (this.backing) {
         if (!this.backing.containsKey(k)) {
            this.backing.put(k, v);
            return null;
         } else {
            return (V)this.backing.get(k);
         }
      }
   }

   public int size() {
      synchronized (this.backing) {
         return this.backing.size();
      }
   }

   public boolean remove(Object object, Object object2) {
      synchronized (this.backing) {
         return Objects.equals(object2, this.backing.get(object)) ? this.backing.remove(object) != null : false;
      }
   }

   public boolean replace(K k, V v, V v2) {
      synchronized (this.backing) {
         if (Objects.equals(v, this.backing.get(k))) {
            this.backing.put(k, v2);
            return true;
         } else {
            return false;
         }
      }
   }

   public Set<Entry<K, V>> entrySet() {
      synchronized (this.backing) {
         return ImmutableSet.copyOf(this.backing.entrySet());
      }
   }

   public String toString() {
      synchronized (this.backing) {
         return "SynchronizedWrapper{backing=" + this.backing.toString() + '}';
      }
   }

   public V remove(Object object) {
      synchronized (this.backing) {
         return (V)this.backing.remove(object);
      }
   }

   public void putAll(Map<? extends K, ? extends V> map) {
      synchronized (this.backing) {
         this.backing.putAll(map);
      }
   }

   public void clear() {
      synchronized (this.backing) {
         this.backing.clear();
      }
   }

   public boolean containsKey(Object object) {
      synchronized (this.backing) {
         return this.backing.containsKey(object);
      }
   }

   private SynchronizedWrapper(Map<K, V> backing) {
      this.backing = backing;
   }

   public V get(Object object) {
      synchronized (this.backing) {
         return (V)this.backing.get(object);
      }
   }

   public Collection<V> values() {
      synchronized (this.backing) {
         return ImmutableSet.<V>copyOf(this.backing.values());
      }
   }

   public boolean equals(Object object) {
      if (object == this) {
         return true;
      } else {
         synchronized (this.backing) {
            return this.backing.equals(object);
         }
      }
   }

   public V replace(K k, V v) {
      synchronized (this.backing) {
         return (V)(this.backing.containsKey(k) ? this.backing.put(k, v) : null);
      }
   }
}
