package net.optifine.util;

import java.lang.reflect.Field;
import java.util.ArrayList;
import net.minecraft.src.Config;
import net.minecraft.world.chunk.Chunk;

public class ChunkUtils {
   private static Field field = null;
   private static boolean flag = false;

   private static Field createField(Chunk chunk) {
      try {
         ArrayList arrayList = new ArrayList();
         ArrayList arrayList2 = new ArrayList();
         Field[] declaredFields = Chunk.class.getDeclaredFields();

         for (int i = 0; i < declaredFields.length; i++) {
            Field field2 = declaredFields[i];
            if (field2.getType() == boolean.class) {
               field2.setAccessible(true);
               arrayList.add(field2);
               arrayList2.add(field2.get(chunk));
            }
         }

         chunk.setHasEntities(false);
         ArrayList arrayList3 = new ArrayList();

         for (Object object : arrayList) {
            arrayList3.add(((Field)object).get(chunk));
         }

         chunk.setHasEntities(true);
         ArrayList arrayList4 = new ArrayList();

         for (Object object2 : arrayList) {
            arrayList4.add(((Field)object2).get(chunk));
         }

         ArrayList arrayList5 = new ArrayList();

         for (int j = 0; j < arrayList.size(); j++) {
            Field field = (Field)arrayList.get(j);
            Boolean booleanValue = (Boolean)arrayList3.get(j);
            Boolean booleanValue2 = (Boolean)arrayList4.get(j);
            if (!booleanValue && booleanValue2) {
               arrayList5.add(field);
               Boolean booleanValue3 = (Boolean)arrayList2.get(j);
               field.set(chunk, booleanValue3);
            }
         }

         if (arrayList5.size() == 1) {
            return (Field)arrayList5.get(0);
         }
      } catch (Exception exception) {
         Config.warn(exception.getClass().getName() + " " + exception.getMessage());
      }

      Config.warn("Error finding Chunk.hasEntities");
      return null;
   }

   public static boolean hasEntities(Chunk chunk) {
      if (field == null) {
         if (flag) {
            return true;
         }

         field = createField(chunk);
         if (field == null) {
            flag = true;
            return true;
         }
      }

      try {
         return field.getBoolean(chunk);
      } catch (Exception exception) {
         Config.warn("Error calling Chunk.hasEntities");
         Config.warn(exception.getClass().getName() + " " + exception.getMessage());
         flag = true;
         return true;
      }
   }
}
