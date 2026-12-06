package ninja.leaping.configurate;

import org.checkerframework.checker.nullness.qual.Nullable;

public final class Types {
   private Types() {
   }

   public static @Nullable Long asLong(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Long) {
         return (Long)object;
      } else if (object instanceof Integer) {
         return ((Number)object).longValue();
      } else {
         if (object instanceof Float || object instanceof Double) {
            double d = ((Number)object).doubleValue();
            if (d == Math.floor(d)) {
               return (long)d;
            }
         }

         try {
            return Long.parseLong(object.toString());
         } catch (IllegalArgumentException illegalArgumentException) {
            return null;
         }
      }
   }

   public static @Nullable Boolean asBoolean(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Boolean) {
         return (Boolean)object;
      } else if (object instanceof Number) {
         return !object.equals(0);
      } else {
         String string = object.toString();
         if (string.equals("true") || string.equals("t") || string.equals("yes") || string.equals("y") || string.equals("1")) {
            return true;
         } else {
            return !string.equals("false") && !string.equals("f") && !string.equals("no") && !string.equals("n") && !string.equals("0") ? null : false;
         }
      }
   }

   public static @Nullable String createText2(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      return object == null ? null : object.toString();
   }

   public static @Nullable Boolean createBoolean(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else {
         return object instanceof Boolean ? (Boolean)object : null;
      }
   }

   public static @Nullable Double asDouble(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Double) {
         return (Double)object;
      } else if (!(object instanceof Integer) && !(object instanceof Long) && !(object instanceof Float)) {
         try {
            return Double.parseDouble(object.toString());
         } catch (IllegalArgumentException illegalArgumentException) {
            return null;
         }
      } else {
         return ((Number)object).doubleValue();
      }
   }

   public static @Nullable Integer asInt(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Integer) {
         return (Integer)object;
      } else {
         if (object instanceof Float || object instanceof Double) {
            double d = ((Number)object).doubleValue();
            if (d == Math.floor(d)) {
               return (int)d;
            }
         }

         try {
            return Integer.parseInt(object.toString());
         } catch (IllegalArgumentException illegalArgumentException) {
            return null;
         }
      }
   }

   public static @Nullable Float asFloat(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Float) {
         return (Float)object;
      } else if (object instanceof Integer) {
         return ((Number)object).floatValue();
      } else {
         try {
            return Float.parseFloat(object.toString());
         } catch (IllegalArgumentException illegalArgumentException) {
            return null;
         }
      }
   }

   public static @Nullable Double strictAsDouble(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else {
         return !(object instanceof Double) && !(object instanceof Float) && !(object instanceof Integer) && !(object instanceof Long)
            ? null
            : ((Number)object).doubleValue();
      }
   }

   public static @Nullable String createText(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      return object instanceof String ? (String)object : null;
   }

   public static @Nullable Integer createInteger2(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else {
         return object instanceof Integer ? (Integer)object : null;
      }
   }

   public static @Nullable Float strictAsFloat(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else {
         return !(object instanceof Float) && !(object instanceof Integer) ? null : ((Number)object).floatValue();
      }
   }

   public static @Nullable Long strictAsLong(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object == null) {
         return null;
      } else if (object instanceof Long) {
         return (Long)object;
      } else {
         return object instanceof Integer ? ((Number)object).longValue() : null;
      }
   }
}
