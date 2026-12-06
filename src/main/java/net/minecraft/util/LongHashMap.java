package net.minecraft.util;

public class LongHashMap {
   private int mask;
   private int capacity;
   private transient volatile int modCount;
   private final float percentUseable;
   private transient int numHashElements;
   private transient LongHashMap.Entry[] hashArray = new LongHashMap.Entry[4096];

   private static int getHashedKey(long l) {
      return (int)(l ^ l >>> 27);
   }

   public LongHashMap() {
      this.capacity = 3072;
      this.percentUseable = 0.75F;
      this.mask = this.hashArray.length - 1;
   }

   public Object remove(long l) {
      LongHashMap.Entry entry = this.removeKey(l);
      return entry == null ? null : entry.value;
   }

   private void resizeTable(int n) {
      LongHashMap.Entry[] entryArray = this.hashArray;
      int n2 = entryArray.length;
      if (n2 == 1073741824) {
         this.capacity = Integer.MAX_VALUE;
      } else {
         LongHashMap.Entry[] entryArray2 = new LongHashMap.Entry[n];
         this.copyHashTableTo(entryArray2);
         this.hashArray = entryArray2;
         this.mask = this.hashArray.length - 1;
         float f = n;
         this.getClass();
         this.capacity = (int)(f * 0.75F);
      }
   }

   public final LongHashMap.Entry getEntry(long l) {
      int n = getHashedKey(l);

      for (LongHashMap.Entry entry = this.hashArray[n & this.mask]; entry != null; entry = entry.nextEntry) {
         if (entry.key == l) {
            return entry;
         }
      }

      return null;
   }

   public boolean containsItem(long l) {
      return this.getEntry(l) != null;
   }

   private void copyHashTableTo(LongHashMap.Entry[] entryArray) {
      LongHashMap.Entry[] entryArray2 = this.hashArray;
      int n = entryArray.length;

      for (int i = 0; i < entryArray2.length; i++) {
         LongHashMap.Entry entry = entryArray2[i];
         if (entry != null) {
            entryArray2[i] = null;

            while (true) {
               LongHashMap.Entry entry2 = entry.nextEntry;
               int n2 = entry.hash & n - 1;
               entry.nextEntry = entryArray[n2];
               entryArray[n2] = entry;
               entry = entry2;
               if (entry2 == null) {
                  break;
               }
            }
         }
      }
   }

   public void add(long l, Object object) {
      int n = getHashedKey(l);
      int n2 = n & this.mask;

      for (LongHashMap.Entry entry = this.hashArray[n2]; entry != null; entry = entry.nextEntry) {
         if (entry.key == l) {
            entry.value = object;
            return;
         }
      }

      this.modCount++;
      this.createKey(n, l, object, n2);
   }

   public Object getValueByKey(long l) {
      int n = getHashedKey(l);

      for (LongHashMap.Entry entry = this.hashArray[n & this.mask]; entry != null; entry = entry.nextEntry) {
         if (entry.key == l) {
            return entry.value;
         }
      }

      return null;
   }

   public final LongHashMap.Entry removeKey(long l) {
      int n = getHashedKey(l);
      int n2 = n & this.mask;
      LongHashMap.Entry entry = this.hashArray[n2];
      LongHashMap.Entry entry2 = entry;

      while (entry2 != null) {
         LongHashMap.Entry entry3 = entry2.nextEntry;
         if (entry2.key == l) {
            this.modCount++;
            this.numHashElements--;
            if (entry == entry2) {
               this.hashArray[n2] = entry3;
            } else {
               entry.nextEntry = entry3;
            }

            return entry2;
         }

         entry = entry2;
         entry2 = entry3;
      }

      return entry2;
   }

   public double getKeyDistribution() {
      int n = 0;

      for (LongHashMap.Entry entry : this.hashArray) {
         if (entry != null) {
            n++;
         }
      }

      return 1.0 * n / this.numHashElements;
   }

   public int getNumHashElements() {
      return this.numHashElements;
   }

   public static int calculateNumber(long l) {
      return getHashedKey(l);
   }

   private void createKey(int n, long l, Object object, int n2) {
      LongHashMap.Entry entry = this.hashArray[n2];
      this.hashArray[n2] = new LongHashMap.Entry(n, l, object, entry);
      if (this.numHashElements++ >= this.capacity) {
         this.resizeTable(2 * this.hashArray.length);
      }
   }

   public static class Entry {
      public final long key;
      public Object value;
      public LongHashMap.Entry nextEntry;
      public final int hash;

      public final int hashCode() {
         return LongHashMap.calculateNumber(this.key);
      }

      public Entry(int hash, long key, Object value, LongHashMap.Entry nextEntry) {
         this.value = value;
         this.nextEntry = nextEntry;
         this.key = key;
         this.hash = hash;
      }

      public final boolean equals(Object object) {
         if (object instanceof LongHashMap.Entry) {
            LongHashMap.Entry entry = (LongHashMap.Entry)object;
            Long longValue = this.getKey();
            Long key = entry.getKey();
            if (longValue == key || longValue != null && longValue.equals(key)) {
               Object object2 = this.getValue();
               Object object3 = entry.getValue();
               return object2 == object3 || object2 != null && object2.equals(object3);
            }
         }

         return false;
      }

      public final String toString() {
         return this.getKey() + "=" + this.getValue();
      }

      public final Object getValue() {
         return this.value;
      }

      public final long getKey() {
         return this.key;
      }
   }
}
