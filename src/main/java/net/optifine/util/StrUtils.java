package net.optifine.util;

import java.util.ArrayList;
import java.util.StringTokenizer;

public class StrUtils {
   public static boolean equalsMask(String string, String string2, char c, char c2) {
      if (string2 != null && string != null) {
         if (string2.indexOf(c) < 0) {
            return string2.indexOf(c2) < 0 ? string2.equals(string) : equalsMaskSingle(string, string2, c2);
         } else {
            ArrayList arrayList = new ArrayList();
            String string3 = "" + c;
            if (string2.startsWith(string3)) {
               arrayList.add("");
            }

            StringTokenizer stringTokenizer = new StringTokenizer(string2, string3);

            while (stringTokenizer.hasMoreElements()) {
               arrayList.add(stringTokenizer.nextToken());
            }

            if (string2.endsWith(string3)) {
               arrayList.add("");
            }

            String string4 = (String)arrayList.get(0);
            if (!startsWithMaskSingle(string, string4, c2)) {
               return false;
            } else {
               String string5 = (String)arrayList.get(arrayList.size() - 1);
               if (!endsWithMaskSingle(string, string5, c2)) {
                  return false;
               } else {
                  int n = 0;

                  for (int i = 0; i < arrayList.size(); i++) {
                     String string6 = (String)arrayList.get(i);
                     if (string6.length() > 0) {
                        int n2 = indexOfMaskSingle(string, string6, n, c2);
                        if (n2 < 0) {
                           return false;
                        }

                        n = n2 + string6.length();
                     }
                  }

                  return true;
               }
            }
         }
      } else {
         return string2 == string;
      }
   }

   private static boolean endsWithMaskSingle(String string, String string2, char c) {
      if (string != null && string2 != null) {
         if (string.length() < string2.length()) {
            return false;
         } else {
            String string3 = string.substring(string.length() - string2.length(), string.length());
            return equalsMaskSingle(string3, string2, c);
         }
      } else {
         return string == string2;
      }
   }

   public static String fillRight(String string, int n, char c) {
      if (string == null) {
         string = "";
      }

      if (string.length() >= n) {
         return string;
      } else {
         StringBuffer stringBuffer = new StringBuffer(string);

         while (stringBuffer.length() < n) {
            stringBuffer.append(c);
         }

         return stringBuffer.toString();
      }
   }

   public static String stringInc(String string) {
      int n = parseInt(string, -1);
      if (n == -1) {
         return "";
      } else {
         String string2 = "" + ++n;
         return string2.length() > string.length() ? "" : fillLeft("" + n, string.length(), '0');
      }
   }

   private static int indexOfMaskSingle(String string, String string2, int n, char c) {
      if (string != null && string2 != null) {
         if (n >= 0 && n <= string.length()) {
            if (string.length() < n + string2.length()) {
               return -1;
            } else {
               for (int i = n; i + string2.length() <= string.length(); i++) {
                  String string3 = string.substring(i, i + string2.length());
                  if (equalsMaskSingle(string3, string2, c)) {
                     return i;
                  }
               }

               return -1;
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public static String addIfNotContains(String string, String string2) {
      for (int i = 0; i < string2.length(); i++) {
         if (string.indexOf(string2.charAt(i)) < 0) {
            string = string + string2.charAt(i);
         }
      }

      return string;
   }

   public static String removeSuffix(String string, String string2) {
      if (string != null && string2 != null) {
         if (string.endsWith(string2)) {
            string = string.substring(0, string.length() - string2.length());
         }

         return string;
      } else {
         return string;
      }
   }

   public static boolean isFilled(String string) {
      return !isEmpty(string);
   }

   public static String removePrefix(String string, String string2) {
      if (string != null && string2 != null) {
         if (string.startsWith(string2)) {
            string = string.substring(string2.length());
         }

         return string;
      } else {
         return string;
      }
   }

   public static boolean isEmpty(String string) {
      return string == null ? true : string.trim().length() <= 0;
   }

   public static int calculateNumber(String[] stringArray, String string) {
      if (stringArray != null && string != null) {
         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.endsWith(string)) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static String removePrefixSuffix(String string, String[] stringArray, String[] stringArray2) {
      string = removePrefix(string, stringArray);
      return removeSuffix(string, stringArray2);
   }

   public static String getSegment(String string, String string2, String string3) {
      if (string != null && string2 != null && string3 != null) {
         int n = string.indexOf(string2);
         if (n < 0) {
            return null;
         } else {
            int n2 = string.indexOf(string3, n);
            return n2 < 0 ? null : string.substring(n, n2 + string3.length());
         }
      } else {
         return null;
      }
   }

   public static int calculateNumber2(String[] stringArray, String string) {
      if (stringArray != null && string != null) {
         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.startsWith(string)) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static String replaceSuffix(String string, String string2, String string3) {
      if (string != null && string2 != null) {
         if (string3 == null) {
            string3 = "";
         }

         if (string.endsWith(string2)) {
            string = string.substring(0, string.length() - string2.length());
         }

         return string + string3;
      } else {
         return string;
      }
   }

   private static boolean startsWithMaskSingle(String string, String string2, char c) {
      if (string != null && string2 != null) {
         if (string.length() < string2.length()) {
            return false;
         } else {
            String string3 = string.substring(0, string2.length());
            return equalsMaskSingle(string3, string2, c);
         }
      } else {
         return string == string2;
      }
   }

   public static boolean endsWith(String string, String[] stringArray) {
      if (string == null) {
         return false;
      } else if (stringArray == null) {
         return false;
      } else {
         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string.endsWith(string2)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean equals(Object object, Object object2) {
      return object == object2 ? true : (object != null && object.equals(object2) ? true : object2 != null && object2.equals(object));
   }

   public static String fillLeft(String string, int n, char c) {
      if (string == null) {
         string = "";
      }

      if (string.length() >= n) {
         return string;
      } else {
         StringBuffer stringBuffer = new StringBuffer(string);

         while (stringBuffer.length() < n) {
            stringBuffer.insert(0, c);
         }

         return stringBuffer.toString();
      }
   }

   public static int parseInt(String string, int n) {
      if (string == null) {
         return n;
      } else {
         try {
            return Integer.parseInt(string);
         } catch (NumberFormatException numberFormatException) {
            return n;
         }
      }
   }

   public static String removePrefix(String string, String[] stringArray) {
      if (string != null && stringArray != null) {
         int n = string.length();

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            string = removePrefix(string, string2);
            if (string.length() != n) {
               break;
            }
         }

         return string;
      } else {
         return string;
      }
   }

   public static String[] split(String string, String string2) {
      if (string != null && string.length() > 0) {
         if (string2 == null) {
            return new String[]{string};
         } else {
            ArrayList arrayList = new ArrayList();
            int n = 0;

            for (int i = 0; i < string.length(); i++) {
               char c = string.charAt(i);
               if (equals(c, string2)) {
                  arrayList.add(string.substring(n, i));
                  n = i + 1;
               }
            }

            arrayList.add(string.substring(n, string.length()));
            return (String[])arrayList.toArray(new String[arrayList.size()]);
         }
      } else {
         return new String[0];
      }
   }

   private static boolean equalsMaskSingle(String string, String string2, char c) {
      if (string != null && string2 != null) {
         if (string.length() != string2.length()) {
            return false;
         } else {
            for (int i = 0; i < string2.length(); i++) {
               char c2 = string2.charAt(i);
               if (c2 != c && string.charAt(i) != c2) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return string == string2;
      }
   }

   public static String removeSuffix(String string, String[] stringArray) {
      if (string != null && stringArray != null) {
         int n = string.length();

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            string = removeSuffix(string, string2);
            if (string.length() != n) {
               break;
            }
         }

         return string;
      } else {
         return string;
      }
   }

   public static boolean equalsTrim(String string, String string2) {
      if (string != null) {
         string = string.trim();
      }

      if (string2 != null) {
         string2 = string2.trim();
      }

      return equals(string, string2);
   }

   public static String[] remove(String[] stringArray, int n, int n2) {
      if (stringArray == null) {
         return stringArray;
      } else if (n2 > 0 && n < stringArray.length) {
         if (n >= n2) {
            return stringArray;
         } else {
            ArrayList arrayList = new ArrayList(stringArray.length);

            for (int i = 0; i < stringArray.length; i++) {
               String string = stringArray[i];
               if (i < n || i >= n2) {
                  arrayList.add(string);
               }
            }

            return (String[])arrayList.toArray(new String[arrayList.size()]);
         }
      } else {
         return stringArray;
      }
   }

   public static boolean equalsMask(String string, String string2, char c) {
      if (string2 != null && string != null) {
         if (string2.indexOf(c) < 0) {
            return string2.equals(string);
         } else {
            ArrayList arrayList = new ArrayList();
            String string3 = "" + c;
            if (string2.startsWith(string3)) {
               arrayList.add("");
            }

            StringTokenizer stringTokenizer = new StringTokenizer(string2, string3);

            while (stringTokenizer.hasMoreElements()) {
               arrayList.add(stringTokenizer.nextToken());
            }

            if (string2.endsWith(string3)) {
               arrayList.add("");
            }

            String string4 = (String)arrayList.get(0);
            if (!string.startsWith(string4)) {
               return false;
            } else {
               String string5 = (String)arrayList.get(arrayList.size() - 1);
               if (!string.endsWith(string5)) {
                  return false;
               } else {
                  int n = 0;

                  for (int i = 0; i < arrayList.size(); i++) {
                     String string6 = (String)arrayList.get(i);
                     if (string6.length() > 0) {
                        int n2 = string.indexOf(string6, n);
                        if (n2 < 0) {
                           return false;
                        }

                        n = n2 + string6.length();
                     }
                  }

                  return true;
               }
            }
         }
      } else {
         return string2 == string;
      }
   }

   public static boolean startsWith(String string, String[] stringArray) {
      if (string == null) {
         return false;
      } else if (stringArray == null) {
         return false;
      } else {
         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string.startsWith(string2)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean equals(char c, String string) {
      for (int i = 0; i < string.length(); i++) {
         if (string.charAt(i) == c) {
            return true;
         }
      }

      return false;
   }

   public static boolean equalsMask(String string, String[] stringArray, char c) {
      for (int i = 0; i < stringArray.length; i++) {
         String string2 = stringArray[i];
         if (equalsMask(string, string2, c)) {
            return true;
         }
      }

      return false;
   }

   public static String removePrefixSuffix(String string, String string2, String string3) {
      return removePrefixSuffix(string, new String[]{string2}, new String[]{string3});
   }
}
