package net.optifine;

import com.google.common.collect.Iterators;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.NextTickListEntry;

public class NextTickHashSet extends TreeSet {
   private int maxZ;
   private LongHashMap longHashMap = new LongHashMap();
   private int minX = Integer.MIN_VALUE;
   private static final int UNDEFINED = Integer.MIN_VALUE;
   private int maxX;
   private int minZ = Integer.MIN_VALUE;

   public void setIteratorLimits(int n, int n2, int n3, int n4) {
      this.minX = Math.min(n, n3);
      this.minZ = Math.min(n2, n4);
      this.maxX = Math.max(n, n3);
      this.maxZ = Math.max(n2, n4);
   }

   public boolean remove(Object object) {
      if (!(object instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry nextTickListEntry = (NextTickListEntry)object;
         Set set = this.getSubSet(nextTickListEntry, false);
         if (set == null) {
            return false;
         } else {
            boolean flag = set.remove(nextTickListEntry);
            boolean flag2 = super.remove(nextTickListEntry);
            if (flag != flag2) {
               throw new IllegalStateException("Added: " + flag + ", addedParent: " + flag2);
            } else {
               return flag2;
            }
         }
      }
   }

   private Set getSubSet(NextTickListEntry nextTickListEntry, boolean flag) {
      if (nextTickListEntry == null) {
         return null;
      } else {
         BlockPos blockPos = nextTickListEntry.position;
         int n = blockPos.getX() >> 4;
         int n2 = blockPos.getZ() >> 4;
         return this.getSubSet(n, n2, flag);
      }
   }

   public void clearIteratorLimits() {
      this.minX = Integer.MIN_VALUE;
      this.minZ = Integer.MIN_VALUE;
      this.maxX = Integer.MIN_VALUE;
      this.maxZ = Integer.MIN_VALUE;
   }

   public boolean add(Object object) {
      if (!(object instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry nextTickListEntry = (NextTickListEntry)object;
         if (nextTickListEntry == null) {
            return false;
         } else {
            Set set = this.getSubSet(nextTickListEntry, true);
            boolean flag = set.add(nextTickListEntry);
            boolean flag2 = super.add(object);
            if (flag != flag2) {
               throw new IllegalStateException("Added: " + flag + ", addedParent: " + flag2);
            } else {
               return flag2;
            }
         }
      }
   }

   public NextTickHashSet(Set set) {
      this.maxX = Integer.MIN_VALUE;
      this.maxZ = Integer.MIN_VALUE;

      for (Object object : set) {
         this.add(object);
      }
   }

   public Iterator iterator() {
      if (this.minX == Integer.MIN_VALUE) {
         return super.iterator();
      } else if (this.size() <= 0) {
         return Iterators.emptyIterator();
      } else {
         int n = this.minX >> 4;
         int n2 = this.minZ >> 4;
         int n3 = this.maxX >> 4;
         int n4 = this.maxZ >> 4;
         ArrayList arrayList = new ArrayList();

         for (int i = n; i <= n3; i++) {
            for (int j = n2; j <= n4; j++) {
               Set set = this.getSubSet(i, j, false);
               if (set != null) {
                  arrayList.add(set.iterator());
               }
            }
         }

         if (arrayList.size() <= 0) {
            return Iterators.emptyIterator();
         } else {
            return arrayList.size() == 1 ? (Iterator)arrayList.get(0) : Iterators.concat(arrayList.iterator());
         }
      }
   }

   private Set getSubSet(int n, int n2, boolean flag) {
      long l = ChunkCoordIntPair.chunkXZ2Int(n, n2);
      HashSet hashSet = (HashSet)this.longHashMap.getValueByKey(l);
      if (hashSet == null && flag) {
         hashSet = new HashSet();
         this.longHashMap.add(l, hashSet);
      }

      return hashSet;
   }

   public boolean contains(Object object) {
      if (!(object instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry nextTickListEntry = (NextTickListEntry)object;
         Set set = this.getSubSet(nextTickListEntry, false);
         return set == null ? false : set.contains(nextTickListEntry);
      }
   }
}
