package wtf.novoline.bends.util;

import org.lwjgl.util.vector.Vector3f;

public class GUtil {
   public static Vector3f rotateY(Vector3f vector3f, float f) {
      Vector3f vector3f2 = new Vector3f();
      Vector3f vector3f3 = new Vector3f();
      vector3f2.x = (float)Math.cos(-f / 180.0F * Math.PI);
      vector3f2.z = (float)Math.sin(-f / 180.0F * Math.PI);
      vector3f2.normalise();
      vector3f2.x = vector3f2.x * -vector3f.x;
      vector3f2.z = vector3f2.z * vector3f.x;
      vector3f3.x = (float)Math.sin(-f / 180.0F * Math.PI);
      vector3f3.z = (float)Math.cos(-f / 180.0F * Math.PI);
      vector3f3.normalise();
      vector3f3.x = vector3f3.x * vector3f.z;
      vector3f3.z = vector3f3.z * vector3f.z;
      return new Vector3f(vector3f2.x + vector3f3.x, vector3f.y, vector3f2.z + vector3f3.z);
   }

   public static Vector3f translate(Vector3f vector3f, Vector3f vector3f2) {
      vector3f.x = vector3f.x + vector3f2.x;
      vector3f.y = vector3f.y + vector3f2.y;
      vector3f.z = vector3f.z + vector3f2.z;
      return vector3f;
   }

   public static Vector3f scale(Vector3f vector3f, Vector3f vector3f2) {
      vector3f.x = vector3f.x * vector3f2.x;
      vector3f.y = vector3f.y * vector3f2.y;
      vector3f.z = vector3f.z * vector3f2.z;
      return vector3f;
   }

   public static float max(float f, float f2) {
      return f < f2 ? f2 : f;
   }

   public static Vector3f[] rotateX(Vector3f[] vector3fArray, float f) {
      for (int i = 0; i < vector3fArray.length; i++) {
         vector3fArray[i] = rotateX(vector3fArray[i], f);
      }

      return vector3fArray;
   }

   public static Vector3f[] scale(Vector3f[] vector3fArray, Vector3f vector3f) {
      for (int i = 0; i < vector3fArray.length; i++) {
         vector3fArray[i] = scale(vector3fArray[i], vector3f);
      }

      return vector3fArray;
   }

   public static Vector3f rotateZ(Vector3f vector3f, float f) {
      Vector3f vector3f2 = new Vector3f();
      Vector3f vector3f3 = new Vector3f();
      vector3f2.x = (float)Math.sin((f - 90.0F) / 180.0F * Math.PI);
      vector3f2.y = (float)Math.cos((f - 90.0F) / 180.0F * Math.PI);
      vector3f2.normalise();
      vector3f2.x = vector3f2.x * -vector3f.x;
      vector3f2.y = vector3f2.y * vector3f.x;
      vector3f3.x = (float)Math.cos((f - 90.0F) / 180.0F * Math.PI);
      vector3f3.y = (float)Math.sin((f - 90.0F) / 180.0F * Math.PI);
      vector3f3.normalise();
      vector3f3.x = vector3f3.x * -vector3f.y;
      vector3f3.y = vector3f3.y * -vector3f.y;
      return new Vector3f(vector3f3.x + vector3f2.x, vector3f3.y + vector3f2.y, vector3f.z);
   }

   public static Vector3f rotateX(Vector3f vector3f, float f) {
      Vector3f vector3f2 = new Vector3f();
      Vector3f vector3f3 = new Vector3f();
      vector3f2.y = (float)Math.cos((180.0F + f) / 180.0F * Math.PI);
      vector3f2.z = (float)Math.sin((180.0F + f) / 180.0F * Math.PI);
      vector3f2.normalise();
      vector3f2.y = vector3f2.y * -vector3f.y;
      vector3f2.z = vector3f2.z * vector3f.y;
      vector3f3.y = (float)Math.sin((180.0F + f) / 180.0F * Math.PI);
      vector3f3.z = (float)Math.cos((180.0F + f) / 180.0F * Math.PI);
      vector3f3.normalise();
      vector3f3.y = vector3f3.y * -vector3f.z;
      vector3f3.z = vector3f3.z * -vector3f.z;
      return new Vector3f(vector3f.x, vector3f2.y + vector3f3.y, vector3f2.z + vector3f3.z);
   }

   public static Vector3f[] translate(Vector3f[] vector3fArray, Vector3f vector3f) {
      for (int i = 0; i < vector3fArray.length; i++) {
         vector3fArray[i] = translate(vector3fArray[i], vector3f);
      }

      return vector3fArray;
   }

   public static Vector3f clampMax(Vector3f vector3f, float f) {
      if (vector3f.x > f) {
         vector3f.x = f;
      }

      if (vector3f.y > f) {
         vector3f.y = f;
      }

      if (vector3f.z > f) {
         vector3f.z = f;
      }

      return vector3f;
   }

   public static Vector3f[] rotateY(Vector3f[] vector3fArray, float f) {
      for (int i = 0; i < vector3fArray.length; i++) {
         vector3fArray[i] = rotateY(vector3fArray[i], f);
      }

      return vector3fArray;
   }

   public static Vector3f[] rotateZ(Vector3f[] vector3fArray, float f) {
      for (int i = 0; i < vector3fArray.length; i++) {
         vector3fArray[i] = rotateZ(vector3fArray[i], f);
      }

      return vector3fArray;
   }

   public static float min(float f, float f2) {
      return f > f2 ? f2 : f;
   }
}
