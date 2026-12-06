package net.optifine.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReflectorRaw {
   public static Field[] createArray4(Class clazz, Class clazz2) {
      try {
         Field[] declaredFields = clazz.getDeclaredFields();
         return createArray2(declaredFields, clazz2);
      } catch (Exception exception) {
         return null;
      }
   }

   public static ReflectorField createReflectorField(Class clazz, Class clazz2) {
      Field field = createField(clazz, clazz2);
      if (field == null) {
         return null;
      } else {
         ReflectorClass reflectorClass = new ReflectorClass(clazz);
         return new ReflectorField(reflectorClass, field.getName());
      }
   }

   public static Field[] createArray3(Object object, Field[] fieldArray, Class clazz, Object object2) {
      try {
         ArrayList arrayList = new ArrayList();

         for (int i = 0; i < fieldArray.length; i++) {
            Field field = fieldArray[i];
            if (field.getType() == clazz) {
               boolean flag = Modifier.isStatic(field.getModifiers());
               if ((object != null || flag) && (object == null || !flag)) {
                  field.setAccessible(true);
                  Object object3 = field.get(object);
                  if (object3 == object2) {
                     arrayList.add(field);
                  } else if (object3 != null && object2 != null && object3.equals(object2)) {
                     arrayList.add(field);
                  }
               }
            }
         }

         return (Field[])arrayList.toArray(new Field[arrayList.size()]);
      } catch (Exception exception) {
         return null;
      }
   }

   public static boolean checkValue(Object object, Class clazz, Class clazz2, Object object2) {
      ReflectorField reflectorField = createReflectorField(clazz, clazz2);
      return reflectorField == null ? false : (!reflectorField.isActive() ? false : Reflector.checkObject4(object, reflectorField, object2));
   }

   public static boolean checkValue(Object object, Class clazz, Class clazz2, int n, Object object2) {
      ReflectorField reflectorField = createReflectorField(clazz, clazz2, n);
      return reflectorField == null ? false : (!reflectorField.isActive() ? false : Reflector.checkObject4(object, reflectorField, object2));
   }

   public static Object createValue(Object object, Class clazz, Class clazz2) {
      ReflectorField reflectorField = createReflectorField(clazz, clazz2);
      return reflectorField == null ? null : (!reflectorField.isActive() ? null : Reflector.createObject6(object, reflectorField));
   }

   public static Field[] createArray2(Field[] fieldArray, Class clazz) {
      try {
         ArrayList arrayList = new ArrayList();

         for (int i = 0; i < fieldArray.length; i++) {
            Field field = fieldArray[i];
            if (field.getType() == clazz) {
               field.setAccessible(true);
               arrayList.add(field);
            }
         }

         return (Field[])arrayList.toArray(new Field[arrayList.size()]);
      } catch (Exception exception) {
         return null;
      }
   }

   public static Object createObject(Object object, Class clazz, Class clazz2, int n) {
      ReflectorField reflectorField = createReflectorField(clazz, clazz2, n);
      return reflectorField == null ? null : (!reflectorField.isActive() ? null : Reflector.createObject6(object, reflectorField));
   }

   public static Field createField(Class clazz, Class clazz2) {
      try {
         Field[] declaredFields = clazz.getDeclaredFields();

         for (int i = 0; i < declaredFields.length; i++) {
            Field field = declaredFields[i];
            if (field.getType() == clazz2) {
               field.setAccessible(true);
               return field;
            }
         }

         return null;
      } catch (Exception exception) {
         return null;
      }
   }

   public static Field createField(Class clazz, Field field, Class clazz2, int n) {
      Field[] fieldArray = createArray(clazz, field, clazz2);
      return n < fieldArray.length ? fieldArray[n] : null;
   }

   public static ReflectorField createReflectorField(Class clazz, Class clazz2, int n) {
      Field field = createField2(clazz, clazz2, n);
      if (field == null) {
         return null;
      } else {
         ReflectorClass reflectorClass = new ReflectorClass(clazz);
         return new ReflectorField(reflectorClass, field.getName());
      }
   }

   public static Field[] createArray(Class clazz, Field field, Class clazz2) {
      try {
         Field[] declaredFields = clazz.getDeclaredFields();
         List list = Arrays.asList(declaredFields);
         int n = list.indexOf(field);
         if (n < 0) {
            return new Field[0];
         } else {
            List list2 = list.subList(n + 1, list.size());
            Field[] fieldArray = (Field[])list2.toArray(new Field[list2.size()]);
            return createArray2(fieldArray, clazz2);
         }
      } catch (Exception exception) {
         return null;
      }
   }

   public static Field createField2(Class clazz, Class clazz2, int n) {
      Field[] fieldArray = createArray4(clazz, clazz2);
      return n >= 0 && n < fieldArray.length ? fieldArray[n] : null;
   }
}
