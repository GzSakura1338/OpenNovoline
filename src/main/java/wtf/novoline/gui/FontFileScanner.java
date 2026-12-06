package wtf.novoline.gui;

import java.io.File;
import net.minecraft.client.Minecraft;

public class FontFileScanner {
   public static void scan(FontSelectorScreen fontSelectorScreen, String string, String string2) {
      if (Minecraft.getMinecraft().currentScreen instanceof FontSelectorScreen) {
         File[] fileArray = new File(string).listFiles();
         if (fileArray != null && (fileArray.length <= 100 || string.equals("C:\\WINDOWS\\Fonts"))) {
            for (File file : fileArray) {
               if (file.isDirectory()) {
                  scan(fontSelectorScreen, file.getAbsolutePath(), string2);
               } else if (file.getAbsolutePath().endsWith(string2)) {
                  fontSelectorScreen.setText(file.getAbsolutePath());
               }
            }
         }
      }
   }
}
