package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClassInheritanceMultiMap<T> extends AbstractSet<T> {
   private static final Set<Class<?>> KNOWN_CLASS_LOOKUPS = Sets.<Class<?>>newHashSet();
   private final Set<Class<?>> knownKeys;
   private final List<T> values;
   private final Map<Class<?>, List<T>> map = Maps.<Class<?>, List<T>>newHashMap();
   private final Class<T> baseClass;

   public Class<?> initializeClassLookup(Class<?> clazz) {
      if (this.baseClass.isAssignableFrom(clazz)) {
         if (!this.knownKeys.contains(clazz)) {
            this.createLookup(clazz);
         }

         return clazz;
      } else {
         throw new IllegalArgumentException("Don't know how to search for " + clazz);
      }
   }

   public boolean contains(Object object) {
      return Iterators.contains(this.getByClass(object.getClass()).iterator(), object);
   }

   public static Map mapOf(ClassInheritanceMultiMap classInheritanceMultiMap) {
      return classInheritanceMultiMap.map;
   }

   public void createLookup(Class<?> clazz) {
      KNOWN_CLASS_LOOKUPS.add(clazz);

      for (Object object : this.values) {
         if (clazz.isAssignableFrom(object.getClass())) {
            this.addForClass((T)object, clazz);
         }
      }

      this.knownKeys.add(clazz);
   }

   public boolean add(T t) {
      for (Class clazz : this.knownKeys) {
         if (clazz.isAssignableFrom(t.getClass())) {
            this.addForClass((T)t, clazz);
         }
      }

      return true;
   }

   public boolean remove(Object object) {
      Object object2 = object;
      boolean flag = false;

      for (Class clazz : this.knownKeys) {
         if (clazz.isAssignableFrom(object2.getClass())) {
            List list = (List)this.map.get(clazz);
            if (list != null && list.remove(object2)) {
               flag = true;
            }
         }
      }

      return flag;
   }

   private void addForClass(T t, Class<?> clazz) {
      List list = (List)this.map.get(clazz);
      if (list == null) {
         this.map.put(clazz, Lists.newArrayList(t));
      } else {
         list.add(t);
      }
   }

   public <S> Iterable<S> getByClass(final Class<S> clazz) {
      return new Iterable<S>() {
         public Iterator<S> iterator() {
            List list = (List)ClassInheritanceMultiMap.mapOf(ClassInheritanceMultiMap.this).get(ClassInheritanceMultiMap.this.initializeClassLookup(clazz));
            if (list == null) {
               return Iterators.emptyIterator();
            } else {
               Iterator iterator = list.iterator();
               return Iterators.filter(iterator, clazz);
            }
         }
      };
   }

   public Iterator<T> iterator() {
      return this.values.isEmpty() ? Iterators.emptyIterator() : Iterators.unmodifiableIterator(this.values.iterator());
   }

   public int size() {
      return this.values.size();
   }

   public ClassInheritanceMultiMap(Class<T> clazz) {
      this.knownKeys = Sets.newIdentityHashSet();
      this.values = Lists.<T>newArrayList();
      this.baseClass = clazz;
      this.knownKeys.add(clazz);
      this.map.put(clazz, this.values);

      for (Class clazz2 : KNOWN_CLASS_LOOKUPS) {
         this.createLookup(clazz2);
      }
   }
}
