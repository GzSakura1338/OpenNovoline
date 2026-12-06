package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;

public class CommandListPlayers extends CommandBase {
   @Override
   public String getCommandName() {
      return "list";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      int currentPlayerCount = MinecraftServer.getServer().getCurrentPlayerCount();
      iCommandSender.addChatMessage(new ChatComponentTranslation("commands.players.list", currentPlayerCount, MinecraftServer.getServer().getMaxPlayers()));
      iCommandSender.addChatMessage(
         new ChatComponentText(MinecraftServer.getServer().getConfigurationManager().getPlayerListString(stringArray.length > 0 && "uuids".equalsIgnoreCase(stringArray[0])))
      );
      iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, currentPlayerCount);
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.players.usage";
   }
}
