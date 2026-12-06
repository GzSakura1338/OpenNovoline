package net.optifine.reflect;

import java.lang.reflect.Field;

public class ReflectorField {
   private IFieldLocator iFieldLocator = null;
   private Field field;
   private boolean flag = false;

   public Object getObject() {
      return Reflector.createObject6(null, this);
   }

   public Field getField() {
      if (this.flag) {
         return this.field;
      } else {
         this.flag = true;
         this.field = this.iFieldLocator.getField();
         if (this.field != null) {
            this.field.setAccessible(true);
         }

         return this.field;
      }
   }

   public ReflectorField(ReflectorClass reflectorClass, Class clazz, int n) {
      this(new FieldLocatorType(reflectorClass, clazz, n));
   }

   public ReflectorField(ReflectorClass reflectorClass, String string) {
      this(new FieldLocatorName(reflectorClass, string));
   }

   public void handleValue(Object object, Object object2) {
      Reflector.checkObject4(object, this, object2);
   }

   public ReflectorField(Field field) {
      this(new FieldLocatorFixed(field));
   }

   public boolean isActive() {
      return this.getField() != null;
   }

   public void handleObject(Object object) {
      Reflector.checkObject4(null, this, object);
   }

   public ReflectorField(ReflectorClass reflectorClass, Class clazz) {
      this(reflectorClass, clazz, 0);
   }

   public ReflectorField(IFieldLocator iFieldLocator) {
      this.field = null;
      this.iFieldLocator = iFieldLocator;
      this.getField();
   }
}
