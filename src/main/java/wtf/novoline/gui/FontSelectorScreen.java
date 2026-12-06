package wtf.novoline.gui;

import java.awt.Color;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import wtf.novoline.gui.dashboard.DashboardMenu;
import cc.novoline.misc.ConsumerHolder2;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.utils.render.StencilUtil;

public class FontSelectorScreen extends GuiScreen {
   private ConsumerHolder2 consumerHolder2;
   private double doubleValue;
   private List<String> list;
   private List<FontLibrary> list2 = new CopyOnWriteArrayList();
   private double doubleValue2;
   private final String text;
   private double doubleValue3;
   private double doubleValue4;
   private boolean flag;
   private DashboardMenu dashboardMenu;

   @Override
   public void drawScreen(int n, int n2, float f) {
      double d = 250.0;
      double d2 = 300.0;
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      double d3 = scaledResolution.getNumber() / 2 - d / 2.0;
      double d4 = scaledResolution.getNumber2() / 2 - d2 / 2.0;
      RenderUtils.drawRect(d3, d4, d3 + d, d4 + d2, -16777216);
      RenderUtils.drawRect(d3 + 1.0, d4 + 1.0, d3 + d - 1.0, d4 + d2 - 1.0, new Color(60, 60, 60).getRGB());
      RenderUtils.drawRect(d3 + 2.0, d4 + 2.0, d3 + d - 2.0, d4 + d2 - 2.0, new Color(40, 40, 40).getRGB());
      RenderUtils.drawRect(d3 + 4.0, d4 + 4.0, d3 + d - 4.0, d4 + d2 - 4.0, new Color(60, 60, 60).getRGB());
      RenderUtils.drawRect(d3 + 5.0, d4 + 5.0, d3 + d - 5.0, d4 + d2 - 5.0, new Color(22, 22, 22).getRGB());
      StencilUtil.beginWrite(true);
      RenderUtils.drawRect(d3 + 5.0, d4 + 6.0, d3 + d - 5.0, d4 + d2 - 5.0, new Color(22, 22, 22).getRGB());
      StencilUtil.beginRead(true);
      List<FontLibrary> list = this.list2.stream().filter(fontLibrary -> fontLibrary.getText().contains(this.dashboardMenu.getText())).collect(Collectors.toList());
      if (this.consumerHolder2.getFontFilter() == FontFilter.FAVORITE) {
         list = list.stream().filter(FontLibrary::isEnabled).collect(Collectors.toList());
      }

      double d5 = d2 - 32.0;
      double d6 = d2 - 32.0;
      double d7 = list.size() * 27;
      double d8 = d6 / d7 * d5;
      double d9 = d5 - d8;
      double d10 = d7 - d5;
      double d11 = d10 / d9;
      this.doubleValue2 = this.doubleValue * d11;
      double d12 = d4 + 8.0;

      for (FontLibrary fontLibrary2 : list) {
         fontLibrary2.handleNumber(n, n2, d, d2, d3 + 7.0, d12 - this.doubleValue2, d7 > d6);
         d12 += 27.0;
      }

      if (d7 > d6) {
         RenderUtils.drawRect(d3 + d - 12.0, d4 + 8.0, d3 + d - 7.0, d4 + 8.0 + d5, new Color(40, 40, 40).getRGB());
         RenderUtils.drawRect(
            d3 + d - 11.0,
            d4 + 9.0 + this.doubleValue,
            d3 + d - 8.0,
            d4 + 9.0 + this.doubleValue + d8 - 2.0,
            new Color(62, 62, 62).getRGB()
         );
         if (n >= d3 && n <= d3 + d && n2 >= d4 && n2 <= d4 + d2) {
            int dWheel = Mouse.getDWheel();
            if (dWheel != 0) {
               if (dWheel < 0) {
                  this.doubleValue += 5.0;
               } else {
                  this.doubleValue -= 5.0;
               }
            }

            this.doubleValue = MathHelper.clamp_double(this.doubleValue, 0.0, d5 - d8);
         }
      } else {
         this.doubleValue2 = 0.0;
         this.doubleValue = 0.0;
      }

      if (this.flag && n2 - this.doubleValue4 != 0.0) {
         this.doubleValue = this.doubleValue + (n2 - this.doubleValue4);
         this.doubleValue = MathHelper.clamp_double(this.doubleValue, 0.0, d5 - d8);
         this.doubleValue4 = n2;
      }

      RenderUtils.drawRect(d3 + 5.0, d4 + d2 - 22.0, d3 + d - 5.0, d4 + d2 - 5.0, new Color(22, 22, 22).getRGB());
      this.dashboardMenu.handleAmount(d3 + 7.0, d4 + d2 - 22.0, 15.0, d / 2.0 + 10.0, n, n2);
      this.consumerHolder2.handleAmount(d3 + d / 2.0 + 12.0 + 7.0, d4 + d2 - 22.0, d - (d / 2.0 + 12.0 + 7.0) - 7.0, 15.0, n, n2);
      GL11.glDisable(2960);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      this.dashboardMenu.keyTyped(c, n);
      super.keyTyped(c, n);
   }

   public FontSelectorScreen() {
      this.list = new CopyOnWriteArrayList();
      this.doubleValue2 = 0.0;
      this.dashboardMenu = new DashboardMenu();
      this.consumerHolder2 = new ConsumerHolder2("", string -> {});
      this.text = Novoline.getInstance().getDataDirectoryPath() + "favorite_fonts.novo";
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      double d = 250.0;
      double d2 = 300.0;
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      double d3 = scaledResolution.getNumber() / 2 - d / 2.0;
      double d4 = scaledResolution.getNumber2() / 2 - d2 / 2.0;
      double d5 = d2 - 32.0;
      if (n3 == 0 && n >= d3 + d - 12.0 && n <= d3 + d - 7.0 && n2 >= d4 + 8.0 && n2 <= d4 + 8.0 + d5) {
         this.flag = true;
         this.doubleValue4 = n2;
      }

      if (n >= d3 + 5.0 && n <= d3 + d - 5.0 && n2 >= d4 + 5.0 && n2 <= d4 + d2 - 22.0) {
         List<FontLibrary> list = this.list2.stream().filter(fontLibrary -> fontLibrary.getText().contains(this.dashboardMenu.getText())).collect(Collectors.toList());
         if (this.consumerHolder2.getFontFilter() == FontFilter.FAVORITE) {
            list = list.stream().filter(FontLibrary::isEnabled).collect(Collectors.toList());
         }

         for (FontLibrary fontLibrary2 : list) {
            fontLibrary2.handleNumber(n3, n, n2);
         }
      }

      this.dashboardMenu.handleNumber2(n3, n, n2);
      this.consumerHolder2.handleNumber(n3, n, n2);
      super.mouseClicked(n, n2, n3);
   }

   public String getText() {
      return this.text;
   }

   @Override
   public void initGui() {
      if (!Files.exists(Paths.get(this.text), new LinkOption[0])) {
         try {
            FileWriter fileWriter = new FileWriter(this.text);
            fileWriter.close();
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      } else {
         try {
            Scanner scanner = new Scanner(Paths.get(this.text));

            while (scanner.hasNextLine()) {
               String string = scanner.nextLine();
               if (string != null && !string.isEmpty()) {
                  this.list.add(string);
               }
            }
         } catch (IOException ioException2) {
            ioException2.printStackTrace();
         }
      }

      CompletableFuture completableFuture = CompletableFuture.supplyAsync(() -> {
         String string2 = System.getenv("WINDIR");
         File file = new File(string2, "Fonts");
         FontFileScanner.scan(this, file.getAbsolutePath(), ".ttf");
         FontFileScanner.scan(this, "C:\\", ".ttf");
         return "";
      }, ForkJoinPool.commonPool());
   }

   public void setText(String string) {
      FontLibrary fontLibrary = new FontLibrary(this, string, this.list.contains(string));

      for (FontLibrary fontLibrary2 : this.list2) {
         if (fontLibrary2.getText().equals(fontLibrary.getText())) {
            return;
         }
      }

      this.list2.add(fontLibrary);
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      this.flag = false;
   }
}
