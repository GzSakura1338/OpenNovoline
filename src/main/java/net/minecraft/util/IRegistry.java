package net.minecraft.util;

public interface IRegistry<K, V> extends Iterable<V> {
   void putObject(K k, V v);

   V getObject(K k);
}
