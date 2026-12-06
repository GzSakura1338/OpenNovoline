package wtf.novoline.utils.chat;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ColorCodes {
   private static final Pattern PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");
   private static List<String> list2 = Lists.<String>newArrayList(
      "§0", "§1", "§2", "§3", "§4", "§5", "§6", "§7", "§8", "§9", "§a", "§b", "§c", "§d", "§e", "§f", "§g", "§k", "§l", "§m", "§n", "§o", "§r"
   );
   private static List<Character> list = Lists.<Character>newArrayList('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '.');
   private static final TreeMap<Integer, String> TREE_MAP = new TreeMap();

   public static String createText(String string) {
      for (String string2 : list2) {
         string = string.replace(string2, "");
      }

      return string;
   }

   public static boolean checkText(String string) {
      for (int i = 0; i < 10; i++) {
         if (string.contains(String.valueOf(i))) {
            return true;
         }
      }

      return false;
   }

   public static String createText2(String string) {
      return PATTERN.matcher(string).replaceAll("");
   }

   public static List<String> createList(String string, int n, int n2) {
      ArrayList arrayList = new ArrayList();
      char[] cArray = new char[]{'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};

      for (int i = 0; i < n; i++) {
         StringBuilder stringBuilder = new StringBuilder();

         for (int j = 0; j < n2; j++) {
            stringBuilder.append(cArray[ThreadLocalRandom.current().nextInt(cArray.length)]);
         }

         String string2 = string + stringBuilder;
         arrayList.add(string2);
      }

      return arrayList;
   }

   public static String createText3(String string) {
      return string.substring(0, 1).toUpperCase() + string.substring(1).toLowerCase();
   }

   public static String createText2(int n) {
      int n2 = n / 20;
      int n3 = n2 / 60;
      n2 %= 60;
      return n2 < 10 ? n3 + ":0" + n2 : n3 + ":" + n2;
   }

   public static boolean checkChar(char c) {
      return list.contains(c);
   }

   public static String createText4(String string) {
      return (String)string.chars().mapToObj(n -> (char)n).filter(Character::isDigit).map(String::valueOf).collect(Collectors.joining());
   }

   static {
      TREE_MAP.put(1000, "M");
      TREE_MAP.put(900, "CM");
      TREE_MAP.put(500, "D");
      TREE_MAP.put(400, "CD");
      TREE_MAP.put(100, "C");
      TREE_MAP.put(90, "XC");
      TREE_MAP.put(50, "L");
      TREE_MAP.put(40, "XL");
      TREE_MAP.put(10, "X");
      TREE_MAP.put(9, "IX");
      TREE_MAP.put(5, "V");
      TREE_MAP.put(4, "IV");
      TREE_MAP.put(1, "I");
   }

   public static String createText(int n) {
      int n2 = (Integer)TREE_MAP.floorKey(n);
      return n == n2 ? (String)TREE_MAP.get(n) : (String)TREE_MAP.get(n2) + createText(n - n2);
   }
}
