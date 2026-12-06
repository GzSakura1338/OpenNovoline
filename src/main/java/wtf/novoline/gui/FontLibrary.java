package wtf.novoline.gui;

import java.awt.Color;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.font.ConfigIcons35;
import wtf.novoline.font.SfBold22;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;

public class FontLibrary {
   private boolean flag;
   private String text;
   private double doubleValue;
   private FontSelectorScreen fontSelectorScreen;
   private boolean flag2;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;

   public FontLibrary(FontSelectorScreen fontSelectorScreen, String text, boolean flag2) {
      this.text = text;
      this.flag2 = flag2;
      this.fontSelectorScreen = fontSelectorScreen;
   }

   public void handleNumber(int n, int n2, double d, double d2, double d3, double d4, boolean flag3) {
      this.doubleValue4 = d;
      this.doubleValue2 = d2;
      this.doubleValue3 = d3;
      this.doubleValue = d4;
      this.flag = flag3;
      RenderUtils.drawRect(
         d3,
         d4,
         d3 + d - (flag3 ? 22 : 14),
         d4 + 25.0,
         this.checkNumber(n, n2) ? new Color(65, 65, 65).getRGB() : new Color(45, 45, 45).getRGB()
      );
      RenderUtils.drawRect(d3 + 1.0, d4 + 1.0, d3 + d - (flag3 ? 23 : 15), d4 + 24.0, new Color(20, 20, 20).getRGB());
      String[] stringArray = this.text.split(Pattern.quote("\\"));
      SfBold22.FONT.drawString(stringArray[stringArray.length - 1].replace(".ttf", ""), d3 + 5.0, d4 + 9.0, -1, true);
      boolean flag = n >= d3 + d - (flag3 ? 44 : 36) && n <= d3 + d - (flag3 ? 25 : 17) && n2 >= d4 + 4.0 && n2 <= d4 + 21.0;
      Color color = new Color(255, 203, 23);
      ConfigIcons35.FONT
         .drawString(
            "G",
            d3 + d - (flag3 ? 42 : 34),
            d4 + 7.0,
            this.flag2 ? color.getRGB() : (flag ? color.darker().getRGB() : new Color(64, 64, 64).getRGB()),
            true
         );
   }

   public boolean isEnabled() {
      return this.flag2;
   }

   public void setState(boolean flag) {
      if (Files.exists(Paths.get(this.fontSelectorScreen.getText()), new LinkOption[0])) {
         if (flag) {
            CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();

            try {
               Scanner scanner = new Scanner(Paths.get(this.fontSelectorScreen.getText()));

               while (scanner.hasNextLine()) {
                  copyOnWriteArrayList.add(scanner.nextLine());
               }
            } catch (IOException ioException) {
               ioException.printStackTrace();
            }

            try {
               FileWriter fileWriter = new FileWriter(this.fontSelectorScreen.getText());

               for (String string : (Iterable<String>) (copyOnWriteArrayList)) {
                  fileWriter.append(string).append("\n");
               }

               fileWriter.append(this.text);
               fileWriter.close();
            } catch (IOException ioException2) {
               ioException2.printStackTrace();
            }
         } else {
            System.out.println(this.text + " is no longer favorite");
            CopyOnWriteArrayList copyOnWriteArrayList2 = new CopyOnWriteArrayList();

            try {
               Scanner scanner2 = new Scanner(Paths.get(this.fontSelectorScreen.getText()));

               while (scanner2.hasNextLine()) {
                  String string2 = scanner2.nextLine();
                  if (!string2.equals(this.text)) {
                     copyOnWriteArrayList2.add(string2);
                  } else {
                     System.out.println("Skipping " + string2);
                  }
               }
            } catch (IOException ioException3) {
               ioException3.printStackTrace();
            }

            try {
               Files.delete(Paths.get(this.fontSelectorScreen.getText()));
            } catch (IOException ioException4) {
               ioException4.printStackTrace();
            }

            try {
               FileWriter fileWriter2 = new FileWriter(this.fontSelectorScreen.getText());

               for (String string3 : (Iterable<String>) (copyOnWriteArrayList2)) {
                  System.out.println("Writing " + string3);
                  fileWriter2.append(string3).append("\n");
               }

               fileWriter2.close();
            } catch (IOException ioException5) {
               ioException5.printStackTrace();
            }
         }
      }
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue3 && n <= this.doubleValue3 + this.doubleValue4 - 22.0 && n2 >= this.doubleValue && n2 <= this.doubleValue + 25.0;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n == 0) {
         boolean flag = n2 >= this.doubleValue3 + this.doubleValue4 - (this.flag ? 44 : 36)
            && n2 <= this.doubleValue3 + this.doubleValue4 - (this.flag ? 25 : 17)
            && n3 >= this.doubleValue + 4.0
            && n3 <= this.doubleValue + 21.0;
         if (this.checkNumber(n2, n3) && !flag) {
            HUD module = Modules.HUD.getModule();
            module.loadCustomFont(this.text);
            module.getFont().setValue("Custom");
            module.refreshArrayList();
         } else if (flag) {
            this.flag2 = !this.flag2;
            this.setState(this.flag2);
         }
      }
   }

   public String getText() {
      String[] stringArray = this.text.split(Pattern.quote("\\"));
      return stringArray[stringArray.length - 1].replace(".ttf", "");
   }
}
