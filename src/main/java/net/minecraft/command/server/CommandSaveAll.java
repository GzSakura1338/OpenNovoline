package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldServer;

public class CommandSaveAll extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.save.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      MinecraftServer server = MinecraftServer.getServer();
      iCommandSender.addChatMessage(new ChatComponentTranslation("commands.save.start"));
      if (server.getConfigurationManager() != null) {
         server.getConfigurationManager().saveAllPlayerData();
      }

      try {
         for (int i = 0; i < server.worldServers.length; i++) {
            if (server.worldServers[i] != null) {
               WorldServer worldServer = server.worldServers[i];
               boolean flag = worldServer.disableLevelSaving;
               worldServer.disableLevelSaving = false;
               worldServer.saveAllChunks(true, (IProgressUpdate)null);
               worldServer.disableLevelSaving = flag;
            }
         }

         if (stringArray.length > 0 && "flush".equals(stringArray[0])) {
            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.save.flushStart"));

            for (int j = 0; j < server.worldServers.length; j++) {
               if (server.worldServers[j] != null) {
                  WorldServer worldServer2 = server.worldServers[j];
                  boolean flag2 = worldServer2.disableLevelSaving;
                  worldServer2.disableLevelSaving = false;
                  worldServer2.saveChunkData();
                  worldServer2.disableLevelSaving = flag2;
               }
            }

            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.save.flushEnd"));
         }
      } catch (MinecraftException minecraftException) {
         CommandBase.notifyOperators(iCommandSender, this, "commands.save.failed", minecraftException.getMessage());
         return;
      }

      CommandBase.notifyOperators(iCommandSender, this, "commands.save.success");
   }

   @Override
   public String getCommandName() {
      return "save-all";
   }
}
