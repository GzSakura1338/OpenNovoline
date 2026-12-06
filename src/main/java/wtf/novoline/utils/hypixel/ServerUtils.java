package wtf.novoline.utils.hypixel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.Novoline;
import wtf.novoline.utils.ChatChannel;

public class ServerUtils {
   private static Novoline novoline = Novoline.getInstance();
   private static String testWorldName;
   private static Minecraft minecraft = Minecraft.getMinecraft();
   private static ClickGUI clickGUI = novoline.getModuleManager().getModule(ClickGUI.class);
   public static int serverListScroll;
   private static boolean unknownHypixelIp;
   private static boolean onHypixel;
   public static int serverListScrollTarget;
   private static int gameState;

   public static boolean hostsFileContains(String string) {
      Path path = Paths.get(System.getenv("SystemDrive") + "\\Windows\\System32\\drivers\\etc\\hosts");
      int n = 80;
      if (Files.notExists(path, new LinkOption[0])) {
         return false;
      } else {
         try {
            return Files.lines(path).anyMatch(string2 -> string2.toLowerCase().contains(string));
         } catch (IOException ioException) {
            minecraft.getNetHandler().getNetworkManager().closeChannel(new ChatComponentText(EnumChatFormatting.RED + "Connection error! Contact staff"));
            return true;
         }
      }
   }

   public static boolean isChatChannel(ChatChannel chatChannel) {
      return clickGUI.getChatChannel().equals(chatChannel);
   }

   public static void updateServer(ServerData serverData) {
      if (serverData.serverIP.toLowerCase().contains("hypixel.net") && !hostsFileContains("hypixel") && !unknownHypixelIp) {
         onHypixel = true;
      } else {
         onHypixel = false;
         clickGUI.setHypixelGame(HypixelGame.NONE);
      }
   }

   public static void setUnknownHypixelIp(boolean flag) {
      unknownHypixelIp = flag;
   }

   public static void setGameState(int n) {
      gameState = n;
   }

   public static boolean isPlaying(HypixelGame hypixelGame) {
      return !minecraft.isSingleplayer() && clickGUI.getHypixelGame() != null ? clickGUI.getHypixelGame().equals(hypixelGame) : false;
   }

   public static boolean isOnHypixel() {
      return onHypixel && minecraft.getIntegratedServer() == null || minecraft.isSingleplayer() && minecraft.getIntegratedServer().getWorldName().equals(testWorldName);
   }

   public static boolean isOnCubecraft() {
      return !minecraft.isSingleplayer() && minecraft.getCurrentServerData().serverIP.toLowerCase().contains("cubecraft");
   }

   static {
      testWorldName = novoline.getModuleRegistry().marker;
   }
}
