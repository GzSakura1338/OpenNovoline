package wtf.novoline.utils;

import java.awt.Color;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.command.ICommandSender;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;
import wtf.novoline.module.Module;
import wtf.novoline.Novoline;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.value.KeyboardKeybind;

public final class TeamUtils {
   private static Color black = new Color(0, 0, 0);
   private static Color darkBlue = new Color(0, 0, 170);
   private static Color darkGreen = new Color(0, 170, 0);
   private static Color darkAqua = new Color(0, 170, 170);
   private static Color darkRed = new Color(170, 0, 0);
   private static Color darkPurple = new Color(170, 0, 170);
   private static Color gold = new Color(255, 170, 0);
   private static Color gray = new Color(170, 170, 170);
   private static Color darkGray = new Color(85, 85, 85);
   private static Color blue = new Color(85, 85, 255);
   private static Color green = new Color(85, 255, 85);
   private static Color aqua = new Color(85, 255, 255);
   private static Color red = new Color(255, 85, 85);
   private static Color lightPurple = new Color(255, 85, 255);
   private static Color yellow = new Color(255, 255, 85);
   private static Color white = new Color(255, 255, 255);
   private static Color minecoinGold = new Color(221, 214, 5);
   private static int keyPressCount;

   @NotNull
   public static String getTeamColorCode(@NotNull ICommandSender iCommandSender) {
      Matcher matcher = Pattern.compile("§(.).*§r").matcher(iCommandSender.getDisplayName().getFormattedText());
      int n = 80;
      return matcher.find() ? matcher.group(1) : "f";
   }

   private TeamUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static boolean isTeammate(NetworkPlayerInfo networkPlayerInfo) {
      return Minecraft.getMinecraft().thePlayer != null && isSameTeam(Minecraft.getMinecraft().thePlayer, networkPlayerInfo);
   }

   public static void handleKeyBinds() {
      if (Keyboard.getEventKeyState()) {
         int n = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();

         for (ModuleHolder moduleHolder : Novoline.getInstance().getModuleManager().getModules().values()) {
            Module module = moduleHolder.getModule();
            if (module.getBind().getValue() instanceof KeyboardKeybind && module.getBind().getValue().getKey() == n) {
               if (Keyboard.isKeyDown(n)) {
                  keyPressCount++;
               }

               if (keyPressCount == 1) {
                  module.toggle();
               }
            }
         }
      } else {
         keyPressCount = 0;
      }
   }

   public static boolean isTeammate(@NotNull ICommandSender iCommandSender) {
      return Minecraft.getMinecraft().thePlayer != null && isSameTeam(Minecraft.getMinecraft().thePlayer, iCommandSender);
   }

   public static boolean isSameTeam(@NotNull ICommandSender iCommandSender, String string) {
      String string2 = "§" + getTeamColorCode(iCommandSender);
      int n = 80;
      return iCommandSender.getDisplayName().getFormattedText().contains(string2) && string.contains(string2);
   }

   public static boolean hasMyTeamColor(String string) {
      return Minecraft.getMinecraft().thePlayer != null && isSameTeam(Minecraft.getMinecraft().thePlayer, string);
   }

   public static Color getTeamColor(@NotNull ICommandSender iCommandSender) {
      String string = getTeamColorCode(iCommandSender);
      int n = -1;
      switch (string) {
         case "0":
            return black;
         case "1":
            return darkBlue;
         case "2":
            return darkGreen;
         case "3":
            return darkAqua;
         case "4":
            return darkRed;
         case "5":
            return darkPurple;
         case "6":
            return gold;
         case "7":
            return gray;
         case "8":
            return darkGray;
         case "9":
            return blue;
         case "a":
            return green;
         case "b":
            return aqua;
         case "c":
            return red;
         case "d":
            return lightPurple;
         case "e":
            return yellow;
         case "f":
            return white;
         case "g":
            return minecoinGold;
         default:
            return new Color(100, 100, 100, 100);
      }
   }

   public static boolean isSameTeam(@NotNull ICommandSender iCommandSender, NetworkPlayerInfo networkPlayerInfo) {
      String string = "§" + getTeamColorCode(iCommandSender);
      int n = 80;
      return iCommandSender.getDisplayName().getFormattedText().contains(string) && networkPlayerInfo.getDisplayName().getFormattedText().contains(string);
   }

   public static boolean isSameTeam(@NotNull ICommandSender iCommandSender, @NotNull ICommandSender iCommandSender2) {
      String string = "§" + getTeamColorCode(iCommandSender);
      boolean flag = false;
      return iCommandSender.getDisplayName().getFormattedText().contains(string) && iCommandSender2.getDisplayName().getFormattedText().contains(string);
   }
}
