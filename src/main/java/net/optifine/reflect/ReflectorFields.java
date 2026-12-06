package net.optifine.reflect;

public class ReflectorFields {
   private Class classValue;
   private int intValue;
   private ReflectorField[] reflectorFieldArray;
   private ReflectorClass reflectorClass;

   public int getIntValue() {
      return this.intValue;
   }

   public ReflectorField getReflectorField(int n) {
      return n >= 0 && n < this.reflectorFieldArray.length ? this.reflectorFieldArray[n] : null;
   }

   public ReflectorClass getReflectorClass() {
      return this.reflectorClass;
   }

   public Class getClassValue() {
      return this.classValue;
   }

   public ReflectorFields(ReflectorClass reflectorClass, Class clazz, int n) {
      this.reflectorClass = reflectorClass;
      this.classValue = clazz;
      if (reflectorClass.isActive() && clazz != null) {
         this.reflectorFieldArray = new ReflectorField[n];

         for (int i = 0; i < this.reflectorFieldArray.length; i++) {
            this.reflectorFieldArray[i] = new ReflectorField(reflectorClass, clazz, i);
         }
      }
   }
}
