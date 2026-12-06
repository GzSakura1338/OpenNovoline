package cc.novoline.misc;

import java.util.ArrayList;

public class ArrayListHolder {
   private int intValue;
   private int intValue2;
   private float floatValue;
   private ArrayList list = null;

   public boolean contains(Object object) {
      return this.list.contains(object);
   }

   public void run() {
      if (this.intValue <= 0 && this.list.size() <= 0) {
         this.run2();
      } else if (this.list.size() > this.intValue2) {
         float f = this.intValue * 1.0F / this.list.size();
         if (f <= this.floatValue) {
            int n = 0;

            for (int i = 0; i < this.list.size(); i++) {
               Object object = this.list.get(i);
               if (object != null) {
                  if (i != n) {
                     this.list.set(n, object);
                  }

                  n++;
               }
            }

            for (int j = this.list.size() - 1; j >= n; j--) {
               this.list.remove(j);
            }
         }
      }
   }

   public ArrayListHolder(int n, float floatValue) {
      this.intValue2 = 0;
      this.floatValue = 1.0F;
      this.intValue = 0;
      this.list = new ArrayList(n);
      this.intValue2 = n;
      this.floatValue = floatValue;
   }

   public ArrayListHolder(int n) {
      this(n, 0.75F);
   }

   public ArrayListHolder() {
      this(10, 0.75F);
   }

   public Object get(int n) {
      return this.list.get(n);
   }

   public int size() {
      return this.list.size();
   }

   public Object computeValue2(int n) {
      Object object = this.list.remove(n);
      if (object != null) {
         this.intValue--;
      }

      return object;
   }

   public void handleNumber(int n, Object object) {
      if (object != null) {
         this.intValue++;
      }

      this.list.add(n, object);
   }

   public void run2() {
      this.list.clear();
      this.intValue = 0;
   }

   public int getNumber() {
      return this.intValue;
   }

   public boolean isEmpty() {
      return this.list.isEmpty();
   }

   public boolean checkValue2(Object object) {
      if (object != null) {
         this.intValue++;
      }

      return this.list.add(object);
   }

   public Object computeValue(int n, Object object) {
      Object object2 = this.list.set(n, object);
      if (object != object2) {
         if (object2 == null) {
            this.intValue++;
         }

         if (object == null) {
            this.intValue--;
         }
      }

      return object2;
   }
}
