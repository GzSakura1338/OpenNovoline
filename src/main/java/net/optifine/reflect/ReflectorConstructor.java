package net.optifine.reflect;

import java.lang.reflect.Constructor;
import net.minecraft.src.Config;

public class ReflectorConstructor {
   private ReflectorClass reflectorClass = null;
   private Class[] classArray = null;
   private Constructor constructor;
   private boolean flag = false;

   public Constructor getConstructor() {
      if (this.flag) {
         return this.constructor;
      } else {
         this.flag = true;
         Class type = this.reflectorClass.getType();
         if (type == null) {
            return null;
         } else {
            try {
               this.constructor = createConstructor(type, this.classArray);
               if (this.constructor == null) {
                  Config.handleText("(Reflector) Constructor not present: " + type.getName() + ", params: " + Config.arrayToString(this.classArray));
               }

               if (this.constructor != null) {
                  this.constructor.setAccessible(true);
               }
            } catch (Throwable throwable) {
               throwable.printStackTrace();
            }

            return this.constructor;
         }
      }
   }

   public boolean isActive() {
      return this.flag ? this.constructor != null : this.getConstructor() != null;
   }

   private static Constructor createConstructor(Class clazz, Class[] clazzArray) {
      Constructor[] declaredConstructors = clazz.getDeclaredConstructors();

      for (int i = 0; i < declaredConstructors.length; i++) {
         Constructor constructor = declaredConstructors[i];
         Class[] parameterTypes = constructor.getParameterTypes();
         if (Reflector.checkArray(clazzArray, parameterTypes)) {
            return constructor;
         }
      }

      return null;
   }

   public ReflectorConstructor(ReflectorClass reflectorClass, Class[] classArray) {
      this.constructor = null;
      this.reflectorClass = reflectorClass;
      this.classArray = classArray;
      Constructor constructor = this.getConstructor();
   }

   public void update() {
      this.flag = true;
      this.constructor = null;
   }
}
