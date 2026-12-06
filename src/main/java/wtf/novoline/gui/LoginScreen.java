package wtf.novoline.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import wtf.novoline.Novoline;
import wtf.novoline.utils.render.BackgroundShader;

public class LoginScreen extends GuiScreen {
   private static final String SHADER_SETTING = "loginMenu: ";
   private BackgroundShader backgroundShader;
   private final long longValue = System.currentTimeMillis();

   public LoginScreen(Minecraft minecraft) {
      Path settings = Paths.get(Novoline.getInstance().getDataDirectoryPath() + "shader_properties.novo");
      boolean shader = true;

      try {
         Files.createDirectories(settings.getParent());
         if (Files.exists(settings)) {
            for (String line : Files.readAllLines(settings, StandardCharsets.UTF_8)) {
               if (line.startsWith(SHADER_SETTING)) {
                  shader = Boolean.parseBoolean(line.substring(SHADER_SETTING.length()).replace(" ", ""));
               }
            }
         } else {
            Files.write(settings, "loginMenu: true \nmainMenu: true \naltRepository: true \nmultiplayer: true \n".getBytes(StandardCharsets.UTF_8));
         }
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }

      if (shader) {
         try {
            this.backgroundShader = new BackgroundShader("/assets/minecraft/shaders/program/novoline_menu.fsh");
         } catch (IOException ioException2) {
            throw new IllegalStateException("Failed to load backgound shader", ioException2);
         }
      }
   }

   public long getNumber() {
      return this.longValue;
   }

   public BackgroundShader getBackgroundShader() {
      return this.backgroundShader;
   }
}
