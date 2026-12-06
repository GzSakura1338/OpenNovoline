package net.optifine.reflect;


import net.minecraft.src.Config;

public class ReflectorClass {
   private boolean flag;
   private String text = null;
   private Class classValue;

   public Class getType() {
      if (this.flag) {
         return this.classValue;
      } else {
         this.flag = true;

         try {
            this.classValue = Class.forName(this.text);
         } catch (ClassNotFoundException classNotFoundException) {
            Config.handleText("(Reflector) Class not present: " + this.text);
         } catch (Throwable throwable) {
            throwable.printStackTrace();
         }

         return this.classValue;
      }
   }

   public ReflectorClass(Class clazz) {
      this.flag = false;
      this.classValue = null;
      this.classValue = clazz;
      this.text = clazz.getName();
      this.flag = true;
   }

   public ReflectorMethod computeReflectorMethod(String string) {
      return new ReflectorMethod(this, string);
   }

   public boolean isActive() {
      return this.getType() != null;
   }

   public ReflectorClass(String text) {
      this(text, false);
   }

   public ReflectorMethod computeReflectorMethod(String string, Class[] clazzArray, boolean flag) {
      return new ReflectorMethod(this, string, clazzArray, flag);
   }

   public ReflectorField computeReflectorField(String string) {
      return new ReflectorField(this, string);
   }

   public String getText() {
      return this.text;
   }

   public ReflectorClass(String text, boolean flag) {
      this.flag = false;
      this.classValue = null;
      this.text = text;
      if (!flag) {
         this.getType();
      }
   }

   public boolean checkObject(Object object) {
      return this.getType() == null ? false : this.getType().isInstance(object);
   }

   public ReflectorMethod computeReflectorMethod(String string, Class[] clazzArray) {
      return new ReflectorMethod(this, string, clazzArray);
   }
}
