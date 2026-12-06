import java.util.Arrays;
import net.Main;

public final class a {
   public static <T> T[] a(T[] tArray, T[] tArray2) {
      Object[] objectArray = Arrays.copyOf(tArray, tArray.length + tArray2.length);
      System.arraycopy(tArray2, 0, objectArray, tArray.length, tArray2.length);
      return (T[])objectArray;
   }

   public static void main(String[] stringArray) {
      Main.main(a(new String[]{"--version", "mcp", "--accessToken", "0", "--assetsDir", "assets", "--assetIndex", "1.8", "--userProperties", "{}"}, stringArray));
   }
}
