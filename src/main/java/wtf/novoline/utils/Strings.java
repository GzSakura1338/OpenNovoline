package wtf.novoline.utils;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;

public final class Strings {
   public static int countMatches(CharSequence charSequence, char c) {
      if (isEmpty(charSequence)) {
         return 0;
      } else {
         int n = 0;

         for (int i = 0; i < charSequence.length(); i++) {
            if (charSequence.charAt(i) == c) {
               n++;
            }
         }

         return n;
      }
   }

   public static String truncate(String string, int n) {
      if (string == null) {
         return null;
      } else {
         Checks.notNegative(n, "maxWidth");
         if (string.length() <= n) {
            return string;
         } else {
            return n == 0 ? "" : string.substring(0, n);
         }
      }
   }

   public static boolean sameElements(Collection<?> collection, Collection<?> collection2) {
      if (collection == collection2) {
         return true;
      } else {
         return collection != null && collection2 != null ? collection.size() == collection2.size() && collection2.containsAll(collection) : false;
      }
   }

   public static boolean sameElementsInOrder(Collection<?> collection, Collection<?> collection2) {
      if (collection == collection2) {
         return true;
      } else if (collection != null && collection2 != null && collection.size() == collection2.size()) {
         Iterator iterator = collection.iterator();
         Iterator iterator2 = collection2.iterator();

         while (iterator.hasNext()) {
            Object object = iterator.next();
            Object object2 = iterator2.next();
            if (!Objects.equals(object, object2)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private Strings() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static boolean isBlank(CharSequence charSequence) {
      if (isEmpty(charSequence)) {
         return true;
      } else {
         for (int i = 0; i < charSequence.length(); i++) {
            if (!Character.isWhitespace(charSequence.charAt(i))) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean isEmpty(CharSequence charSequence) {
      return charSequence == null || charSequence.length() == 0;
   }

   public static boolean isNumeric(String string) {
      if (isEmpty(string)) {
         return false;
      } else {
         for (char c : string.toCharArray()) {
            if (!Character.isDigit(c)) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean containsWhitespace(CharSequence charSequence) {
      if (isEmpty(charSequence)) {
         return false;
      } else {
         for (int i = 0; i < charSequence.length(); i++) {
            if (Character.isWhitespace(charSequence.charAt(i))) {
               return true;
            }
         }

         return false;
      }
   }
}
