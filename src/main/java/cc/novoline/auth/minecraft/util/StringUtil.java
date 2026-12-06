package cc.novoline.auth.minecraft.util;

import cc.novoline.auth.minecraft.exceptions.ParseException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.util.List;
import java.util.Random;
import org.apache.commons.lang3.StringUtils;

public class StringUtil {
   public static final String LINK_PATTERN = "<a style='color:#585858;' href='link'>link</a>";

   public static String iconv(String inChar, String outChar, String str) {
      Charset in = Charset.forName(inChar);
      Charset out = Charset.forName(outChar);
      CharsetDecoder decoder = in.newDecoder();
      CharsetEncoder encoder = out.newEncoder();

      try {
         ByteBuffer bbuf = encoder.encode(CharBuffer.wrap(str));
         CharBuffer cbuf = decoder.decode(bbuf);
         return cbuf.toString();
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }

   public static boolean parseBoolean(String b) throws ParseException {
      if (b == null) {
         throw new ParseException("String cannot be NULL!");
      } else if (b.equalsIgnoreCase("true")) {
         return true;
      } else if (b.equalsIgnoreCase("false")) {
         return false;
      } else {
         throw new ParseException("Cannot parse value (" + b + ")!");
      }
   }

   public static int countLines(String str) {
      if (str != null && str.length() != 0) {
         int lines = 1;
         int len = str.length();

         for (int pos = 0; pos < len; pos++) {
            char c = str.charAt(pos);
            if (c == '\r') {
               lines++;
               if (pos + 1 < len && str.charAt(pos + 1) == '\n') {
                  pos++;
               }
            } else if (c == '\n') {
               lines++;
            }
         }

         return lines;
      } else {
         return 0;
      }
   }

   public static char lastChar(String str) {
      if (str == null) {
         throw new NullPointerException();
      } else {
         int len = str.length();
         if (len == 0) {
            return '\u0000';
         } else {
            return len == 1 ? str.charAt(0) : str.charAt(len - 1);
         }
      }
   }

   public static String randomizeWord(String string) {
      if (string == null) {
         return null;
      } else {
         int n = string.length();
         if (n < 4) {
            return string;
         } else {
            boolean[] flagArray = new boolean[n];
            flagArray[0] = true;
            boolean flag = false;
            char[] cArray = string.toCharArray();

            for (int i = n - 1; i > -1; i--) {
               char c = cArray[i];
               int n2 = Character.getType(c);
               boolean flag2 = n2 == 1 || n2 == 2;
               flagArray[i] |= !flag2;
               if (flag2 && !flag) {
                  flagArray[i] = true;
                  flag = true;
               }
            }

            for (int j = 0; j < n; j++) {
               if (!flagArray[j]) {
                  int n3 = j;
                  int n4 = 0;

                  while (n4 < 3) {
                     n4++;
                     n3 = new Random().nextInt(n);
                     if (!flagArray[n3]) {
                        n4 = 10;
                        break;
                     }
                  }

                  if (n4 == 10) {
                     char c2 = cArray[j];
                     char c3 = cArray[n3];
                     cArray[j] = c3;
                     cArray[n3] = c2;
                     flagArray[j] = true;
                     flagArray[n3] = true;
                  }
               }
            }

            return new String(cArray);
         }
      }
   }

   public static String randomize(String string) {
      if (string == null) {
         return null;
      } else if (string.isEmpty()) {
         return string;
      } else {
         String[] stringArray = string.split("\n");
         StringBuilder stringBuilder = new StringBuilder();
         boolean flag = true;

         for (String string2 : stringArray) {
            String[] stringArray2 = string2.split(" ");
            StringBuilder stringBuilder2 = new StringBuilder();
            boolean flag2 = true;

            for (String string3 : stringArray2) {
               if (flag2) {
                  flag2 = false;
               } else {
                  stringBuilder2.append(' ');
               }

               stringBuilder2.append(randomizeWord(string3));
            }

            if (flag) {
               flag = false;
            } else {
               stringBuilder.append('\n');
            }

            stringBuilder.append(stringBuilder2);
         }

         return stringBuilder.toString();
      }
   }

   public static boolean isHTML(char[] s) {
      if (s != null && s.length >= 6 && s[0] == '<' && s[5] == '>') {
         String tag = new String(s, 1, 4);
         return tag.equalsIgnoreCase("html");
      } else {
         return false;
      }
   }

   public static String wrap(char[] s, int maxChars, boolean rudeBreaking, boolean detectHTML) {
      if (s == null) {
         throw new NullPointerException("sequence");
      } else if (maxChars < 1) {
         throw new IllegalArgumentException("maxChars < 1");
      } else {
         detectHTML = detectHTML && isHTML(s);
         String lineBreak = detectHTML ? "<br />" : "\n";
         StringBuilder builder = new StringBuilder();
         int len = s.length;
         int remaining = maxChars;
         boolean tagDetecting = false;
         boolean ignoreCurrent = false;

         for (int x = 0; x < len; x++) {
            char current = s[x];
            if (current == '<' && detectHTML) {
               tagDetecting = true;
               ignoreCurrent = true;
            } else if (tagDetecting) {
               if (current == '>') {
                  tagDetecting = false;
               }

               ignoreCurrent = true;
            }

            if (ignoreCurrent) {
               ignoreCurrent = false;
               builder.append(current);
            } else {
               remaining--;
               if (s[x] != '\n' && (remaining >= 1 || current != ' ')) {
                  if (lookForward(s, x, lineBreak)) {
                     remaining = maxChars;
                  }

                  builder.append(current);
                  if (remaining <= 0 && rudeBreaking) {
                     remaining = maxChars;
                     builder.append(lineBreak);
                  }
               } else {
                  remaining = maxChars;
                  builder.append(lineBreak);
               }
            }
         }

         return builder.toString();
      }
   }

   private static boolean lookForward(char[] c, int caret, CharSequence search) {
      if (c == null) {
         throw new NullPointerException("char array");
      } else if (caret < 0) {
         throw new IllegalArgumentException("caret < 0");
      } else if (caret >= c.length) {
         return false;
      } else {
         int length = search.length();
         int available = c.length - caret;
         if (length < available) {
            return false;
         } else {
            for (int i = 0; i < length; i++) {
               if (c[caret + i] != search.charAt(i)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public static String wrap(String s, int maxChars, boolean rudeBreaking, boolean detectHTML) {
      return wrap(s.toCharArray(), maxChars, rudeBreaking, detectHTML);
   }

   public static String wrap(String s, int maxChars) {
      return wrap(s.toCharArray(), maxChars, false, true);
   }

   public static String cut(String string, int max) {
      if (string == null) {
         return null;
      } else {
         int len = string.length();
         if (len <= max) {
            return string;
         } else {
            String[] words = string.split(" ");
            String ret = "";
            int remaining = max + 1;

            for (int x = 0; x < words.length; x++) {
               String curword = words[x];
               int curlen = curword.length();
               if (curlen >= remaining) {
                  if (x == 0) {
                     ret = ret + " " + curword.substring(0, remaining - 1);
                  }
                  break;
               }

               ret = ret + " " + curword;
               remaining -= curlen + 1;
            }

            return ret.length() == 0 ? "" : ret.substring(1) + "...";
         }
      }
   }

   public static String requireNotBlank(String s, String name) {
      if (s == null) {
         throw new NullPointerException(name);
      } else if (StringUtils.isBlank(s)) {
         throw new IllegalArgumentException(name);
      } else {
         return s;
      }
   }

   public static String getLink(String link) {
      return "<a style='color:#585858;' href='link'>link</a>".replaceAll("link", link);
   }

   public static String convertListToString(String c, List l) {
      StringBuilder b = new StringBuilder();

      for (String string : (Iterable<String>) (l)) {
         b.append(string).append(c);
      }

      return b.toString();
   }
}
