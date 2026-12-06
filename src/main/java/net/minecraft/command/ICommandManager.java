package net.minecraft.command;

import java.util.List;
import java.util.Map;
import net.minecraft.util.BlockPos;

public interface ICommandManager {
   int executeCommand(ICommandSender iCommandSender, String string);

   List<ICommand> getPossibleCommands(ICommandSender iCommandSender);

   List<String> getTabCompletionOptions(ICommandSender iCommandSender, String string, BlockPos blockPos);

   Map<String, ICommand> getCommands();
}
