package com.thealtening.auth.service;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class FieldAdapter {
   private static final Logger LOGGER = LogManager.getLogger();
   private static Field MODIFIERS;
   private static final Lookup LOOKUP;
   private final HashMap<String, MethodHandle> setters = new HashMap();

   static {
      try {
         String string = "modifiers";
         String string2 = "modifiers";
         MODIFIERS = Field.class.getDeclaredField(string);
         MODIFIERS.setAccessible(true);
      } catch (NoSuchFieldException noSuchFieldException) {
         LOGGER.warn(noSuchFieldException);
      }

      Lookup lookup;
      try {
         String string3 = "IMPL_LOOKUP";
         String string4 = "IMPL_LOOKUP";
         Field field = Lookup.class.getDeclaredField(string3);
         field.setAccessible(true);
         lookup = (Lookup)field.get(null);
      } catch (ReflectiveOperationException reflectiveOperationException) {
         lookup = MethodHandles.lookup();
      }

      LOOKUP = lookup;
   }

   public void set(String string, Object object) {
      Optional.ofNullable(this.setters.get(string)).ifPresent(methodHandle -> {
         try {
            SetterInvoker.invoke(methodHandle, object);
         } catch (Throwable throwable) {
            LOGGER.warn(throwable);
         }
      });
   }

   public FieldAdapter(String string) {
      try {
         Class clazz = Class.forName(string);
         Field field = MODIFIERS;

         for (Field field2 : clazz.getDeclaredFields()) {
            field2.setAccessible(true);
            int modifiers = field2.getModifiers();
            if (Modifier.isFinal(modifiers)) {
               field.setInt(field2, modifiers & -17);
            }

            MethodHandle methodHandle = LOOKUP.unreflectSetter(field2);
            methodHandle = methodHandle.asType(methodHandle.type().generic().changeReturnType(void.class));
            this.setters.put(field2.getName(), methodHandle);
         }
      } catch (ClassNotFoundException classNotFoundException) {
         throw new RuntimeException("Couldn't load/find the specified class");
      } catch (Exception exception) {
         throw new RuntimeException("Couldn't create a method handler for the field");
      }
   }
}
