package net.minecraft.command.server;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandPardonIp extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getConfigurationManager().getBannedIPs().getKeys()))
         : null;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.unbanip.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandName() {
      return "pardon-ip";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length == 1 && stringArray[0].length() > 1) {
         Matcher matcher = CommandBanIp.IP_PATTERN.matcher(stringArray[0]);
         if (matcher.matches()) {
            MinecraftServer.getServer().getConfigurationManager().getBannedIPs().removeEntry(stringArray[0]);
            CommandBase.notifyOperators(iCommandSender, this, "commands.unbanip.success", stringArray[0]);
         } else {
            throw new SyntaxErrorException("commands.unbanip.invalid");
         }
      } else {
         throw new WrongUsageException("commands.unbanip.usage");
      }
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedIPs().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
   }
}
