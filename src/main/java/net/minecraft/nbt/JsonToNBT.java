package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.Stack;
import java.util.regex.Pattern;

public final class JsonToNBT {
   private static final Pattern INT_ARRAY_MATCHER = Pattern.compile("\\[[-+\\d|,\\s]+]");

   private static boolean isEscaped(String string, int n) {
      return n > 0 && string.charAt(n - 1) == '\\' && !isEscaped(string, n - 1);
   }

   public static int countTopTags(String string) throws NBTException {
      int n = 0;
      boolean flag = false;
      Stack stack = new Stack();

      for (int i = 0; i < string.length(); i++) {
         char c = string.charAt(i);
         if (c == '"') {
            if (isEscaped(string, i)) {
               if (!flag) {
                  throw new NBTException("Illegal use of \\\": " + string);
               }
            } else {
               flag = !flag;
            }
         } else if (!flag) {
            if (c != '{' && c != '[') {
               if (c == '}' && (stack.isEmpty() || (Character)stack.pop() != '{')) {
                  throw new NBTException("Unbalanced curly brackets {}: " + string);
               }

               if (c == ']' && (stack.isEmpty() || (Character)stack.pop() != '[')) {
                  throw new NBTException("Unbalanced square brackets []: " + string);
               }
            } else {
               if (stack.isEmpty()) {
                  n++;
               }

               stack.push(c);
            }
         }
      }

      if (flag) {
         throw new NBTException("Unbalanced quotation: " + string);
      } else if (!stack.isEmpty()) {
         throw new NBTException("Unbalanced brackets: " + string);
      } else {
         if (n == 0 && !string.isEmpty()) {
            n = 1;
         }

         return n;
      }
   }

   private static String getTagValue(String string, boolean flag) throws NBTException {
      if (flag) {
         string = string.trim();
         if (string.startsWith("{") || string.startsWith("[")) {
            return string;
         }
      }

      int n = getTopLevelCharacterIndex(string, ':');
      if (n != -1) {
         return string.substring(n + 1).trim();
      } else if (flag) {
         return string;
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + string);
      }
   }

   private static String getTagName(String string, boolean flag) throws NBTException {
      if (flag) {
         string = string.trim();
         if (string.startsWith("{") || string.startsWith("[")) {
            return "";
         }
      }

      int n = getTopLevelCharacterIndex(string, ':');
      if (n != -1) {
         return string.substring(0, n).trim();
      } else if (flag) {
         return "";
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + string);
      }
   }

   private static JsonToNBT.Any parseChildTag(String string, boolean flag) throws NBTException {
      String string2 = getTagName(string, flag);
      String string3 = getTagValue(string, flag);
      return parseEntry(string2, string3);
   }

   public static NBTTagCompound getTagFromJson(String string) throws NBTException {
      string = string.trim();
      if (!string.startsWith("{")) {
         throw new NBTException("Invalid tag encountered, expected '{' as first char.");
      } else if (countTopTags(string) != 1) {
         throw new NBTException("Encountered multiple top tags, only one expected");
      } else {
         return (NBTTagCompound)parseTag("tag", string).parse();
      }
   }

   public static JsonToNBT.Any parseEntry(String... stringArray) throws NBTException {
      return parseTag(stringArray[0], stringArray[1]);
   }

   private static String nextToken(String string, boolean flag) throws NBTException {
      int n = getTopLevelCharacterIndex(string, ':');
      int n2 = getTopLevelCharacterIndex(string, ',');
      if (flag) {
         if (n == -1) {
            throw new NBTException("Unable to locate name/value separator for string: " + string);
         }

         if (n2 != -1 && n2 < n) {
            throw new NBTException("Name error at: " + string);
         }
      } else if (n == -1 || n > n2) {
         n = -1;
      }

      return getSegment(string, n);
   }

   public static JsonToNBT.Any parseTag(String string, String string2) throws NBTException {
      string2 = string2.trim();
      if (string2.startsWith("{")) {
         string2 = string2.substring(1, string2.length() - 1);
         JsonToNBT.Compound compound = new JsonToNBT.Compound(string);

         while (!string2.isEmpty()) {
            String string3 = nextToken(string2, true);
            if (!string3.isEmpty()) {
               compound.children.add(parseChildTag(string3, false));
            }

            if (string2.length() < string3.length() + 1) {
               break;
            }

            char c = string2.charAt(string3.length());
            if (c != ',' && c != '{' && c != '}' && c != '[' && c != ']') {
               throw new NBTException("Unexpected token '" + c + "' at: " + string2.substring(string3.length()));
            }

            string2 = string2.substring(string3.length() + 1);
         }

         return compound;
      } else if (string2.startsWith("[") && !INT_ARRAY_MATCHER.matcher(string2).matches()) {
         string2 = string2.substring(1, string2.length() - 1);
         JsonToNBT.List list = new JsonToNBT.List(string);

         while (!string2.isEmpty()) {
            String string4 = nextToken(string2, false);
            if (!string4.isEmpty()) {
               list.children.add(parseChildTag(string4, true));
            }

            if (string2.length() < string4.length() + 1) {
               break;
            }

            char c2 = string2.charAt(string4.length());
            if (c2 != ',' && c2 != '{' && c2 != '}' && c2 != '[' && c2 != ']') {
               throw new NBTException("Unexpected token '" + c2 + "' at: " + string2.substring(string4.length()));
            }

            string2 = string2.substring(string4.length() + 1);
         }

         return list;
      } else {
         return new JsonToNBT.Primitive(string, string2);
      }
   }

   private static String getSegment(String string, int n) throws NBTException {
      Stack stack = new Stack();
      int n2 = n + 1;
      boolean flag = false;
      boolean flag2 = false;
      boolean flag3 = false;

      for (int i = 0; n2 < string.length(); n2++) {
         char c = string.charAt(n2);
         if (c == '"') {
            if (isEscaped(string, n2)) {
               if (!flag) {
                  throw new NBTException("Illegal use of \\\": " + string);
               }
            } else {
               flag = !flag;
               if (flag && !flag3) {
                  flag2 = true;
               }

               if (!flag) {
                  i = n2;
               }
            }
         } else if (!flag) {
            if (c != '{' && c != '[') {
               if (c == '}' && (stack.isEmpty() || (Character)stack.pop() != '{')) {
                  throw new NBTException("Unbalanced curly brackets {}: " + string);
               }

               if (c == ']' && (stack.isEmpty() || (Character)stack.pop() != '[')) {
                  throw new NBTException("Unbalanced square brackets []: " + string);
               }

               if (c == ',' && stack.isEmpty()) {
                  return string.substring(0, n2);
               }
            } else {
               stack.push(c);
            }
         }

         if (!Character.isWhitespace(c)) {
            if (!flag && flag2 && i != n2) {
               return string.substring(0, i + 1);
            }

            flag3 = true;
         }
      }

      return string.substring(0, n2);
   }

   private static int getTopLevelCharacterIndex(String string, char c) {
      int n = 0;

      for (boolean flag = true; n < string.length(); n++) {
         char c2 = string.charAt(n);
         if (c2 == '"') {
            if (!isEscaped(string, n)) {
               flag = !flag;
            }
         } else if (flag) {
            if (c2 == c) {
               return n;
            }

            if (c2 == '{' || c2 == '[') {
               return -1;
            }
         }
      }

      return -1;
   }

   public abstract static class Any {
      public String name;

      public abstract NBTBase parse() throws NBTException;
   }

   public static class Compound extends JsonToNBT.Any {
      public java.util.List<JsonToNBT.Any> children = Lists.<JsonToNBT.Any>newArrayList();

      @Override
      public NBTBase parse() throws NBTException {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();

         for (JsonToNBT.Any any : this.children) {
            nbtTagCompound.setTag(any.name, any.parse());
         }

         return nbtTagCompound;
      }

      public Compound(String name) {
         this.name = name;
      }
   }

   public static class List extends JsonToNBT.Any {
      public java.util.List<JsonToNBT.Any> children = Lists.<JsonToNBT.Any>newArrayList();

      @Override
      public NBTBase parse() throws NBTException {
         NBTTagList nbtTagList = new NBTTagList();

         for (JsonToNBT.Any any : this.children) {
            nbtTagList.appendTag(any.parse());
         }

         return nbtTagList;
      }

      public List(String name) {
         this.name = name;
      }
   }

   public static class Primitive extends JsonToNBT.Any {
      private static final Pattern DOUBLE = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
      private static final Pattern FLOAT = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
      private static final Pattern BYTE = Pattern.compile("[-+]?[0-9]+[b|B]");
      private static final Pattern LONG = Pattern.compile("[-+]?[0-9]+[l|L]");
      private static final Pattern SHORT = Pattern.compile("[-+]?[0-9]+[s|S]");
      private static final Pattern INTEGER = Pattern.compile("[-+]?[0-9]+");
      private static final Pattern DOUBLE_UNTYPED = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
      private static final Splitter SPLITTER = Splitter.on(',').omitEmptyStrings();
      public String value;

      @Override
      public NBTBase parse() {
         try {
            if (DOUBLE.matcher(this.value).matches()) {
               return new NBTTagDouble(Double.parseDouble(this.value.substring(0, this.value.length() - 1)));
            }

            if (FLOAT.matcher(this.value).matches()) {
               return new NBTTagFloat(Float.parseFloat(this.value.substring(0, this.value.length() - 1)));
            }

            if (BYTE.matcher(this.value).matches()) {
               return new NBTTagByte(Byte.parseByte(this.value.substring(0, this.value.length() - 1)));
            }

            if (LONG.matcher(this.value).matches()) {
               return new NBTTagLong(Long.parseLong(this.value.substring(0, this.value.length() - 1)));
            }

            if (SHORT.matcher(this.value).matches()) {
               return new NBTTagShort(Short.parseShort(this.value.substring(0, this.value.length() - 1)));
            }

            if (INTEGER.matcher(this.value).matches()) {
               return new NBTTagInt(Integer.parseInt(this.value));
            }

            if (DOUBLE_UNTYPED.matcher(this.value).matches()) {
               return new NBTTagDouble(Double.parseDouble(this.value));
            }

            if (this.value.equalsIgnoreCase("true") || this.value.equalsIgnoreCase("false")) {
               return new NBTTagByte((byte)(Boolean.parseBoolean(this.value) ? 1 : 0));
            }
         } catch (NumberFormatException numberFormatException) {
            this.value = this.value.replaceAll("\\\\\"", "\"");
            return new NBTTagString(this.value);
         }

         if (this.value.startsWith("[") && this.value.endsWith("]")) {
            String string = this.value.substring(1, this.value.length() - 1);
            String[] stringArray = Iterables.toArray(SPLITTER.split(string), String.class);

            try {
               int[] nArray = new int[stringArray.length];

               for (int i = 0; i < stringArray.length; i++) {
                  nArray[i] = Integer.parseInt(stringArray[i].trim());
               }

               return new NBTTagIntArray(nArray);
            } catch (NumberFormatException numberFormatException2) {
               return new NBTTagString(this.value);
            }
         } else {
            if (this.value.startsWith("\"") && this.value.endsWith("\"")) {
               this.value = this.value.substring(1, this.value.length() - 1);
            }

            this.value = this.value.replaceAll("\\\\\"", "\"");
            StringBuilder stringBuilder = new StringBuilder();

            for (int j = 0; j < this.value.length(); j++) {
               if (j < this.value.length() - 1 && this.value.charAt(j) == '\\' && this.value.charAt(j + 1) == '\\') {
                  stringBuilder.append('\\');
                  j++;
               } else {
                  stringBuilder.append(this.value.charAt(j));
               }
            }

            return new NBTTagString(stringBuilder.toString());
         }
      }

      public Primitive(String name, String value) {
         this.name = name;
         this.value = value;
      }
   }
}
