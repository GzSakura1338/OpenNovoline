package net.optifine.reflect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import net.minecraft.src.Config;

public class ReflectorMethod {
   private String text;
   private ReflectorClass reflectorClass = null;
   private boolean flag;
   private Method method;
   private Class[] classArray;

   public Method getMethod() {
      if (this.flag) {
         return this.method;
      } else {
         this.flag = true;
         Class type = this.reflectorClass.getType();
         if (type == null) {
            return null;
         } else {
            try {
               if (this.classArray == null) {
                  Method[] methodArray = createArray(type, this.text);
                  if (methodArray.length <= 0) {
                     Config.handleText("(Reflector) Method not present: " + type.getName() + "." + this.text);
                     return null;
                  }

                  if (methodArray.length > 1) {
                     Config.warn("(Reflector) More than one method found: " + type.getName() + "." + this.text);

                     for (int i = 0; i < methodArray.length; i++) {
                        Method method = methodArray[i];
                        Config.warn("(Reflector)  - " + method);
                     }

                     return null;
                  }

                  this.method = methodArray[0];
               } else {
                  this.method = createMethod(type, this.text, this.classArray);
               }

               if (this.method == null) {
                  Config.handleText("(Reflector) Method not present: " + type.getName() + "." + this.text);
                  return null;
               } else {
                  this.method.setAccessible(true);
                  return this.method;
               }
            } catch (Throwable throwable) {
               throwable.printStackTrace();
               return null;
            }
         }
      }
   }

   public static Method[] createArray(Class clazz, String string) {
      ArrayList arrayList = new ArrayList();
      Method[] declaredMethods = clazz.getDeclaredMethods();

      for (int i = 0; i < declaredMethods.length; i++) {
         Method method = declaredMethods[i];
         if (method.getName().equals(string)) {
            arrayList.add(method);
         }
      }

      return (Method[])arrayList.toArray(new Method[arrayList.size()]);
   }

   public void update2() {
      this.flag = true;
      this.method = null;
   }

   public static Method createMethod(Class clazz, String string, Class[] clazzArray) {
      Method[] declaredMethods = clazz.getDeclaredMethods();

      for (int i = 0; i < declaredMethods.length; i++) {
         Method method = declaredMethods[i];
         if (method.getName().equals(string)) {
            Class[] parameterTypes = method.getParameterTypes();
            if (Reflector.checkArray(clazzArray, parameterTypes)) {
               return method;
            }
         }
      }

      return null;
   }

   public Class getType() {
      Method method = this.getMethod();
      return method == null ? null : method.getReturnType();
   }

   public ReflectorMethod(ReflectorClass reflectorClass, String text, Class[] classArray) {
      this(reflectorClass, text, classArray, false);
   }

   public ReflectorMethod(ReflectorClass reflectorClass, String text, Class[] classArray, boolean flag) {
      this.text = null;
      this.classArray = null;
      this.flag = false;
      this.method = null;
      this.reflectorClass = reflectorClass;
      this.text = text;
      this.classArray = classArray;
      if (!flag) {
         this.getMethod();
      }
   }

   public ReflectorMethod(ReflectorClass reflectorClass, String text) {
      this(reflectorClass, text, (Class[])null, false);
   }

   public boolean isActive() {
      return this.flag ? this.method != null : this.getMethod() != null;
   }
}
