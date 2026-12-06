package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandPardonPlayer extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length == 1 && !stringArray[0].isEmpty()) {
         MinecraftServer server = MinecraftServer.getServer();
         GameProfile gameProfile = server.getConfigurationManager().getBannedPlayers().isUsernameBanned(stringArray[0]);
         if (gameProfile == null) {
            throw new CommandException("commands.unban.failed", stringArray[0]);
         } else {
            server.getConfigurationManager().getBannedPlayers().removeEntry(gameProfile);
            CommandBase.notifyOperators(iCommandSender, this, "commands.unban.success", stringArray[0]);
         }
      } else {
         throw new WrongUsageException("commands.unban.usage");
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().getKeys()))
         : null;
   }

   @Override
   public String getCommandName() {
      return "pardon";
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.unban.usage";
   }
}
