package net.optifine.reflect;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;
import net.optifine.reflect.ReflectorRaw;

public class FieldLocatorActionKeyF3 implements IFieldLocator {
   @Override
   public Field getField() {
      Class<Minecraft> clazz = Minecraft.class;
      Field field = this.getField2();
      if (field == null) {
         Config.handleText("(Reflector) Field not present: " + clazz.getName() + ".actionKeyF3 (field renderChunksMany not found)");
         return null;
      } else {
         Field field2 = ReflectorRaw.createField(Minecraft.class, field, boolean.class, 0);
         if (field2 == null) {
            Config.handleText("(Reflector) Field not present: " + clazz.getName() + ".actionKeyF3");
            return null;
         } else {
            return field2;
         }
      }
   }

   private Field getField2() {
      Minecraft minecraft = Minecraft.getMinecraft();
      boolean flag = minecraft.renderChunksMany;
      Field[] declaredFields = Minecraft.class.getDeclaredFields();
      minecraft.renderChunksMany = true;
      Field[] fieldArray2 = ReflectorRaw.createArray3(minecraft, declaredFields, boolean.class, Boolean.TRUE);
      minecraft.renderChunksMany = false;
      Field[] fieldArray3 = ReflectorRaw.createArray3(minecraft, declaredFields, boolean.class, Boolean.FALSE);
      minecraft.renderChunksMany = flag;
      HashSet hashSet = new HashSet(Arrays.asList(fieldArray2));
      HashSet hashSet2 = new HashSet(Arrays.asList(fieldArray3));
      HashSet hashSet3 = new HashSet(hashSet);
      hashSet3.retainAll(hashSet2);
      Field[] fieldArray = (Field[])hashSet3.toArray(new Field[hashSet3.size()]);
      return fieldArray.length != 1 ? null : fieldArray[0];
   }
}
