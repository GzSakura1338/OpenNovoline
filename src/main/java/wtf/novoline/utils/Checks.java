package wtf.novoline.utils;

import java.util.Collection;

public final class Checks {
   public static void positive(int n, String string) {
      if (n <= 0) {
         throw new IllegalArgumentException(string + " may not be negative or zero");
      }
   }

   public static void noNullElements(Object[] objectArray, String string) {
      notNull(objectArray, string);

      for (Object object : objectArray) {
         notNull(object, string);
      }
   }

   public static String notBlank(String string, String string2) {
      notNull(string, string2);
      if (Strings.isBlank(string)) {
         throw new IllegalArgumentException(string2 + " may not be blank");
      } else {
         return string;
      }
   }

   private Checks() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static void notEmpty(CharSequence charSequence, String string) {
      notNull(charSequence, string);
      if (Strings.isEmpty(charSequence)) {
         throw new IllegalArgumentException(string + " may not be empty");
      }
   }

   public static void notNegative(long l, String string) {
      if (l < 0L) {
         throw new IllegalArgumentException(string + " may not be negative");
      }
   }

   public static void noWhitespace(CharSequence charSequence, String string) {
      notNull(charSequence, string);
      if (Strings.containsWhitespace(charSequence)) {
         throw new IllegalArgumentException(string + " may not contain blanks");
      }
   }

   public static void check(boolean flag, String string, Object object) {
      if (!flag) {
         throw new IllegalArgumentException(String.format(string, object));
      }
   }

   public static void check(boolean flag, String string, Object... objectArray) {
      if (!flag) {
         throw new IllegalArgumentException(String.format(string, objectArray));
      }
   }

   public static void allNotBlank(Collection<String> collection, String string) {
      notNull(collection, string);
      collection.forEach(string2 -> notBlank(string2, string));
   }

   public static void notEmptyCollection(Collection<?> collection, String string) {
      notNull(collection, string);
      if (collection.isEmpty()) {
         throw new IllegalArgumentException(string + " may not be empty");
      }
   }

   public static void check(boolean flag, String string) {
      if (!flag) {
         throw new IllegalArgumentException(string);
      }
   }

   public static void notEmptyArray(Object[] objectArray, String string) {
      notNull(objectArray, string);
      if (objectArray.length == 0) {
         throw new IllegalArgumentException(string + " may not be empty");
      }
   }

   public static void notNull(Object object, String string) {
      if (object == null) {
         throw new IllegalArgumentException(string + " may not be null");
      }
   }

   public static void notNegative(int n, String string) {
      if (n < 0) {
         throw new IllegalArgumentException(string + " may not be negative");
      }
   }

   public static void positive(long l, String string) {
      if (l <= 0L) {
         throw new IllegalArgumentException(string + " may not be negative or zero");
      }
   }

   public static <T extends CharSequence> void allNotEmpty(Collection<T> collection, String string) {
      notNull(collection, string);
      collection.forEach(t -> notEmpty(t, string));
   }

   public static void noNullElements(Collection<?> collection, String string) {
      notNull(collection, string);
      collection.forEach(object -> notNull(object, string));
   }

   public static <T extends CharSequence> void allNoWhitespace(Collection<T> collection, String string) {
      notNull(collection, string);
      collection.forEach(t -> noWhitespace(t, string));
   }
}
