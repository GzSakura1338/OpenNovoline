package net.minecraft.command.server;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class CommandBroadcast extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length >= 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames())) : null;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length > 0 && !stringArray[0].isEmpty()) {
         IChatComponent iChatComponent = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 0, true);
         MinecraftServer.getServer().getConfigurationManager().sendChatMsg(new ChatComponentTranslation("chat.type.announcement", iCommandSender.getDisplayName(), iChatComponent));
      } else {
         throw new WrongUsageException("commands.say.usage");
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 1;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.say.usage";
   }

   @Override
   public String getCommandName() {
      return "say";
   }
}
