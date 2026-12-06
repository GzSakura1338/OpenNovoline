package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class ObjectIntIdentityMap implements IObjectIntIterable {
   private final IdentityHashMap identityMap = new IdentityHashMap(512);
   private final List objectList = Lists.newArrayList();

   public void put(Object object, int n) {
      this.identityMap.put(object, n);

      while (this.objectList.size() <= n) {
         this.objectList.add(null);
      }

      this.objectList.set(n, object);
   }

   public int get(Object object) {
      Integer integer = (Integer)this.identityMap.get(object);
      return integer == null ? -1 : integer;
   }

   public Iterator iterator() {
      return Iterators.filter(this.objectList.iterator(), Predicates.notNull());
   }

   public List getObjectList() {
      return this.objectList;
   }

   public final Object getByValue(int n) {
      return n >= 0 && n < this.objectList.size() ? this.objectList.get(n) : null;
   }
}
