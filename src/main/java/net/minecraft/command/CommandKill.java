package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandKill extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.kill.usage";
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length == 0) {
         EntityPlayerMP entityPlayerMP = CommandBase.getCommandSenderAsPlayer(iCommandSender);
         entityPlayerMP.onKillCommand();
         CommandBase.notifyOperators(iCommandSender, this, "commands.kill.successful", entityPlayerMP.getDisplayName());
      } else {
         Entity entity = CommandBase.getEntity(iCommandSender, stringArray[0], Entity.class);
         entity.onKillCommand();
         CommandBase.notifyOperators(iCommandSender, this, "commands.kill.successful", entity.getDisplayName());
      }
   }

   @Override
   public String getCommandName() {
      return "kill";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames())) : null;
   }
}
