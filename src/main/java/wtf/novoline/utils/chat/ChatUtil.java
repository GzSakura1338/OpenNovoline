package wtf.novoline.utils.chat;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import wtf.novoline.module.ModuleRegistryHolder;

public class ChatUtil {
   private static Minecraft minecraft = Minecraft.getMinecraft();

   public static void print(String string, Object object) {
      String string2 = ClientMessage.createClientMessage(string, EnumChatFormatting.LIGHT_PURPLE).computeClientMessage(" » ", EnumChatFormatting.GRAY).getFormattedText()
         + " "
         + object;
      minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string2));
   }

   public static void printRaw(Object object) {
      String string = String.valueOf(object);
      minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string));
   }

   public static void printWithPrefix(boolean flag, Object object) {
      String string = ClientMessage.createClientMessage("Novoline", EnumChatFormatting.LIGHT_PURPLE).computeClientMessage(" » ", EnumChatFormatting.GRAY).getFormattedText()
         + " "
         + object;
      minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string));
   }

   public static void debug(Object... objectArray) {
      if (ModuleRegistryHolder.get(ModuleRegistryHolder.INSTANCE).isPrivilegedRank() && minecraft.theWorld != null) {
         String string = Arrays.toString(objectArray);
         String string2 = "§3Novoline §8>> §r";
         minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string2 + string));
      }
   }
}
