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

public class CommandDeOp extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.deop.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getConfigurationManager().getOppedPlayerNames()))
         : null;
   }

   @Override
   public String getCommandName() {
      return "deop";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length == 1 && !stringArray[0].isEmpty()) {
         MinecraftServer server = MinecraftServer.getServer();
         GameProfile gameProfile = server.getConfigurationManager().getOppedPlayers().getGameProfileFromName(stringArray[0]);
         if (gameProfile == null) {
            throw new CommandException("commands.deop.failed", stringArray[0]);
         } else {
            server.getConfigurationManager().removeOp(gameProfile);
            CommandBase.notifyOperators(iCommandSender, this, "commands.deop.success", stringArray[0]);
         }
      } else {
         throw new WrongUsageException("commands.deop.usage");
      }
   }
}
