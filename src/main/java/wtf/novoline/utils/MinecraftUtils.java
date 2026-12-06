package wtf.novoline.utils;

import net.minecraft.realms.RealmsScreen;
import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

public class MinecraftUtils {
   public static String getNameByUuid(String string) {
      return Minecraft.getMinecraft()
         .getSessionService()
         .fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), (String)null), false)
         .getName();
   }

   public static String createText() {
      Session session = Minecraft.getMinecraft().getSession();
      return session == null ? null : session.getUsername();
   }

   public static String createText2() {
      Session session = Minecraft.getMinecraft().getSession();
      return session == null ? null : session.getSessionID();
   }

   public static ListenableFuture<Object> createListenableFuture(String string, String string2) {
      return Minecraft.getMinecraft().getResourcePackRepository().downloadResourcePack(string, string2);
   }

   public static void handleState(boolean flag) {
      Minecraft.getMinecraft().setState(flag);
   }

   public static void displayScreen(RealmsScreen realmsScreen) {
      Minecraft.getMinecraft().displayGuiScreen(realmsScreen.getGuiScreenRealmsProxy());
   }
}
