package net.minecraft.block.properties;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;

public class PropertyInteger extends PropertyHelper<Integer> {
   private final ImmutableSet<Integer> allowedValues;

   public static PropertyInteger create(String string, int n, int n2) {
      return new PropertyInteger(string, n, n2);
   }

   @Override
   public Collection<Integer> getAllowedValues() {
      return this.allowedValues;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object == null || this.getClass() != object.getClass()) {
         return false;
      } else if (!super.equals(object)) {
         return false;
      } else {
         PropertyInteger propertyInteger = (PropertyInteger)object;
         return this.allowedValues.equals(propertyInteger.allowedValues);
      }
   }

   public String getName(Integer integer) {
      return integer.toString();
   }

   public PropertyInteger(String name, int n, int n2) {
      super(name, Integer.class);
      if (n < 0) {
         throw new IllegalArgumentException("Min value of " + name + " must be 0 or greater");
      } else if (n2 <= n) {
         throw new IllegalArgumentException("Max value of " + name + " must be greater than min (" + n + ")");
      } else {
         HashSet hashSet = Sets.newHashSet();

         for (int i = n; i <= n2; i++) {
            hashSet.add(i);
         }

         this.allowedValues = ImmutableSet.copyOf(hashSet);
      }
   }

   @Override
   public int hashCode() {
      int n = super.hashCode();
      return 31 * n + this.allowedValues.hashCode();
   }
}
