package wtf.novoline.utils;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;

public final class Partition<T> extends AbstractList<List<T>> {
   private final int intValue;
   private final List<T> list;

   public int size() {
      return (int)Math.ceil((double)this.list.size() / this.intValue);
   }

   public static <T> Partition<T> of(List<T> list, int n) {
      return new Partition<>(list, n);
   }

   public List<T> get(int n) {
      int n2 = n * this.intValue;
      int n3 = Math.min(n2 + this.intValue, this.list.size());
      if (n2 > n3) {
         throw new IndexOutOfBoundsException("Index " + n + " is out of the list range <0," + (this.size() - 1) + ">");
      } else {
         return new ArrayList(this.list.subList(n2, n3));
      }
   }

   public Partition(List<T> list, int intValue) {
      this.list = new ArrayList(list);
      this.intValue = intValue;
   }
}
