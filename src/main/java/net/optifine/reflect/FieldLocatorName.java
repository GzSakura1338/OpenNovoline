package net.optifine.reflect;


import java.lang.reflect.Field;
import net.minecraft.src.Config;

public class FieldLocatorName implements IFieldLocator {
   private String text;
   private ReflectorClass reflectorClass = null;

   public FieldLocatorName(ReflectorClass reflectorClass, String text) {
      this.text = null;
      this.reflectorClass = reflectorClass;
      this.text = text;
   }

   @Override
   public Field getField() {
      Class type = this.reflectorClass.getType();
      if (type == null) {
         return null;
      } else {
         try {
            Field field = type.getDeclaredField(this.text);
            field.setAccessible(true);
            return field;
         } catch (NoSuchFieldException noSuchFieldException) {
            Config.handleText("(Reflector) Field not present: " + type.getName() + "." + this.text);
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
}
