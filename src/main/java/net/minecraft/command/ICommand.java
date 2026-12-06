package net.minecraft.command;

import java.util.List;
import net.minecraft.util.BlockPos;

public interface ICommand extends Comparable<ICommand> {
   boolean canCommandSenderUseCommand(ICommandSender iCommandSender);

   String getCommandName();

   List<String> getCommandAliases();

   boolean isUsernameIndex(String[] stringArray, int n);

   List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos);

   String getCommandUsage(ICommandSender iCommandSender);

   void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException;
}
