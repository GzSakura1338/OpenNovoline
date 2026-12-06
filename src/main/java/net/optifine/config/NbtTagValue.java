package net.optifine.config;

import java.util.Arrays;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.src.Config;
import net.optifine.util.StrUtils;
import org.apache.commons.lang3.StringEscapeUtils;

public class NbtTagValue {
   private static final int CONSTANT_1 = 1;
   private String[] parents = null;
   private String name = null;
   private String value;
   private int type = 0;
   private static final int TYPE_REGEX = 3;
   private static final int CONSTANT_0 = 0;
   private static final int TYPE_IREGEX = 4;
   private static final int TYPE_IPATTERN = 2;

   private boolean matchesRegex(String string, String string2) {
      return string.matches(string2);
   }

   private static String createText(NBTBase nbtBase) {
      if (nbtBase == null) {
         return null;
      } else if (nbtBase instanceof NBTTagString) {
         NBTTagString nbtTagString = (NBTTagString)nbtBase;
         return nbtTagString.getString();
      } else if (nbtBase instanceof NBTTagInt) {
         NBTTagInt nbtTagInt = (NBTTagInt)nbtBase;
         return Integer.toString(nbtTagInt.getInt());
      } else if (nbtBase instanceof NBTTagByte) {
         NBTTagByte nbtTagByte = (NBTTagByte)nbtBase;
         return Byte.toString(nbtTagByte.getByte());
      } else if (nbtBase instanceof NBTTagShort) {
         NBTTagShort nbtTagShort = (NBTTagShort)nbtBase;
         return Short.toString(nbtTagShort.getShort());
      } else if (nbtBase instanceof NBTTagLong) {
         NBTTagLong nbtTagLong = (NBTTagLong)nbtBase;
         return Long.toString(nbtTagLong.getLong());
      } else if (nbtBase instanceof NBTTagFloat) {
         NBTTagFloat nbtTagFloat = (NBTTagFloat)nbtBase;
         return Float.toString(nbtTagFloat.getFloat());
      } else if (nbtBase instanceof NBTTagDouble) {
         NBTTagDouble nbtTagDouble = (NBTTagDouble)nbtBase;
         return Double.toString(nbtTagDouble.getDouble());
      } else {
         return nbtBase.toString();
      }
   }

   private boolean matchesAnyChild(NBTBase nbtBase) {
      if (nbtBase instanceof NBTTagCompound) {
         NBTTagCompound nbtTagCompound = (NBTTagCompound)nbtBase;

         for (String string : nbtTagCompound.getKeySet()) {
            NBTBase nbtBase2 = nbtTagCompound.getTag(string);
            if (this.matchesBase(nbtBase2)) {
               return true;
            }
         }
      }

      if (nbtBase instanceof NBTTagList) {
         NBTTagList nbtTagList = (NBTTagList)nbtBase;
         int n = nbtTagList.tagCount();

         for (int i = 0; i < n; i++) {
            NBTBase nbtBase3 = nbtTagList.get(i);
            if (this.matchesBase(nbtBase3)) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean matchesCompound(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound == null) {
         return false;
      } else {
         Object object = nbtTagCompound;

         for (int i = 0; i < this.parents.length; i++) {
            String string = this.parents[i];
            object = getChildTag((NBTBase)object, string);
            if (object == null) {
               return false;
            }
         }

         if (this.name.equals("*")) {
            return this.matchesAnyChild((NBTBase)object);
         } else {
            object = getChildTag((NBTBase)object, this.name);
            return object == null ? false : this.matchesBase((NBTBase)object);
         }
      }
   }

   public NbtTagValue(String string, String string2) {
      this.value = null;
      String[] stringArray = Config.tokenize(string, ".");
      this.parents = (String[])Arrays.copyOfRange(stringArray, 0, stringArray.length - 1);
      this.name = stringArray[stringArray.length - 1];
      if (string2.startsWith("pattern:")) {
         this.type = 1;
         string2 = string2.substring("pattern:".length());
      } else if (string2.startsWith("ipattern:")) {
         this.type = 2;
         string2 = string2.substring("ipattern:".length()).toLowerCase();
      } else if (string2.startsWith("regex:")) {
         this.type = 3;
         string2 = string2.substring("regex:".length());
      } else if (string2.startsWith("iregex:")) {
         this.type = 4;
         string2 = string2.substring("iregex:".length()).toLowerCase();
      } else {
         this.type = 0;
      }

      string2 = StringEscapeUtils.unescapeJava(string2);
      this.value = string2;
   }

   public String toString() {
      StringBuffer stringBuffer = new StringBuffer();

      for (int i = 0; i < this.parents.length; i++) {
         String string = this.parents[i];
         if (i > 0) {
            stringBuffer.append(".");
         }

         stringBuffer.append(string);
      }

      if (stringBuffer.length() > 0) {
         stringBuffer.append(".");
      }

      stringBuffer.append(this.name);
      stringBuffer.append(" = ");
      stringBuffer.append(this.value);
      return stringBuffer.toString();
   }

   private static NBTBase getChildTag(NBTBase nbtBase, String string) {
      if (nbtBase instanceof NBTTagCompound) {
         NBTTagCompound nbtTagCompound = (NBTTagCompound)nbtBase;
         return nbtTagCompound.getTag(string);
      } else if (nbtBase instanceof NBTTagList) {
         NBTTagList nbtTagList = (NBTTagList)nbtBase;
         int n = Config.parseInt(string, -1);
         return n < 0 ? null : nbtTagList.get(n);
      } else {
         return null;
      }
   }

   private boolean matchesPattern(String string, String string2) {
      return StrUtils.equalsMask(string, string2, '*', '?');
   }

   private boolean matchesBase(NBTBase nbtBase) {
      if (nbtBase == null) {
         return false;
      } else {
         String string = createText(nbtBase);
         if (string == null) {
            return false;
         } else {
            switch (this.type) {
               case 0:
                  return string.equals(this.value);
               case 1:
                  return this.matchesPattern(string, this.value);
               case 2:
                  return this.matchesPattern(string.toLowerCase(), this.value);
               case 3:
                  return this.matchesRegex(string, this.value);
               case 4:
                  return this.matchesRegex(string.toLowerCase(), this.value);
               default:
                  throw new IllegalArgumentException("Unknown NbtTagValue type: " + this.type);
            }
         }
      }
   }
}
