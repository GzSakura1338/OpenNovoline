package net.optifine.reflect;

import java.lang.reflect.Field;
import net.minecraft.src.Config;

public class FieldLocatorType implements IFieldLocator {
   private ReflectorClass reflectorClass = null;
   private int intValue;
   private Class classValue = null;

   @Override
   public Field getField() {
      Class type = this.reflectorClass.getType();
      if (type == null) {
         return null;
      } else {
         try {
            Field[] declaredFields = type.getDeclaredFields();
            int n = 0;

            for (int i = 0; i < declaredFields.length; i++) {
               Field field = declaredFields[i];
               if (field.getType() == this.classValue) {
                  if (n == this.intValue) {
                     field.setAccessible(true);
                     return field;
                  }

                  n++;
               }
            }

            Config.handleText("(Reflector) Field not present: " + type.getName() + ".(type: " + this.classValue + ", index: " + this.intValue + ")");
            return null;
         } catch (SecurityException securityException) {
            securityException.printStackTrace();
            return null;
         } catch (Throwable throwable) {
            throwable.printStackTrace();
            return null;
         }
      }
   }

   public FieldLocatorType(ReflectorClass reflectorClass, Class classValue) {
      this(reflectorClass, classValue, 0);
   }

   public FieldLocatorType(ReflectorClass reflectorClass, Class classValue, int intValue) {
      this.reflectorClass = reflectorClass;
      this.classValue = classValue;
      this.intValue = intValue;
   }
}
