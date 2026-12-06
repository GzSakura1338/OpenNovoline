package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandServerKick extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandName() {
      return "kick";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length > 0 && stringArray[0].length() > 1) {
         EntityPlayerMP entityPlayerMP = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(stringArray[0]);
         String string = "Kicked by an operator.";
         boolean flag = false;
         if (entityPlayerMP == null) {
            throw new PlayerNotFoundException();
         } else {
            if (stringArray.length >= 2) {
               string = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 1, false).getUnformattedText();
               flag = true;
            }

            entityPlayerMP.playerNetServerHandler.kickPlayerFromServer(string);
            if (flag) {
               CommandBase.notifyOperators(iCommandSender, this, "commands.kick.success.reason", entityPlayerMP.getName(), string);
            } else {
               CommandBase.notifyOperators(iCommandSender, this, "commands.kick.success", entityPlayerMP.getName());
            }
         }
      } else {
         throw new WrongUsageException("commands.kick.usage");
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length >= 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames())) : null;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.kick.usage";
   }
}
