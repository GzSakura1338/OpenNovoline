package net.minecraft.server.management;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class PreYggdrasilConverter {
   private static final Logger LOGGER = LogManager.getLogger();
   public static final File OLD_IPBAN_FILE = new File("banned-ips.txt");
   public static final File OLD_PLAYERBAN_FILE = new File("banned-players.txt");
   public static final File OLD_OPS_FILE = new File("ops.txt");
   public static final File OLD_WHITELIST_FILE = new File("white-list.txt");

   public static Logger createLogger() {
      return LOGGER;
   }

   public static String getStringUUIDFromName(String string) {
      if (!StringUtils.isEmpty(string) && string.length() <= 16) {
         final MinecraftServer server = MinecraftServer.getServer();
         GameProfile gameProfile = server.getPlayerProfileCache().getGameProfileForUsername(string);
         if (gameProfile != null && gameProfile.getId() != null) {
            return gameProfile.getId().toString();
         } else if (!server.isSinglePlayer() && server.isServerInOnlineMode()) {
            final ArrayList arrayList = Lists.newArrayList();
            ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupFailed(GameProfile gameProfile2, Exception exception) {
                  PreYggdrasilConverter.createLogger().warn("Could not lookup user whitelist entry for " + gameProfile2.getName(), exception);
               }

               @Override
               public void onProfileLookupSucceeded(GameProfile gameProfile3) {
                  server.getPlayerProfileCache().addEntry(gameProfile3);
                  arrayList.add(gameProfile3);
               }
            };
            lookupNames(server, Lists.<String>newArrayList(string), profileLookupCallback);
            return !arrayList.isEmpty() && ((GameProfile)arrayList.get(0)).getId() != null ? ((GameProfile)arrayList.get(0)).getId().toString() : "";
         } else {
            return EntityPlayer.getUUID(new GameProfile(null, string)).toString();
         }
      } else {
         return string;
      }
   }

   private static void lookupNames(MinecraftServer minecraftServer, Collection<String> collection, ProfileLookupCallback profileLookupCallback) {
      String[] stringArray = Iterators.toArray(Iterators.filter(collection.iterator(), (Predicate<? super String>)(string -> !StringUtils.isEmpty(string))), String.class);
      if (minecraftServer.isServerInOnlineMode()) {
         minecraftServer.getGameProfileRepository().findProfilesByNames(stringArray, Agent.MINECRAFT, profileLookupCallback);
      } else {
         for (String string2 : stringArray) {
            UUID uuid = EntityPlayer.getUUID(new GameProfile(null, string2));
            GameProfile gameProfile = new GameProfile(uuid, string2);
            profileLookupCallback.onProfileLookupSucceeded(gameProfile);
         }
      }
   }
}
