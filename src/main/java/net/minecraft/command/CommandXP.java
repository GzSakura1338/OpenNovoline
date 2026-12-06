package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandXP extends CommandBase {
   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length <= 0) {
         throw new WrongUsageException("commands.xp.usage");
      } else {
         String string = stringArray[0];
         boolean flag = string.endsWith("l") || string.endsWith("L");
         if (flag && string.length() > 1) {
            string = string.substring(0, string.length() - 1);
         }

         int n2 = CommandBase.parseInt(string);
         boolean flag2 = n2 < 0;
         if (flag2) {
            n2 *= -1;
         }

         EntityPlayerMP entityPlayerMP = stringArray.length > 1 ? CommandBase.getPlayer(iCommandSender, stringArray[1]) : CommandBase.getCommandSenderAsPlayer(iCommandSender);
         if (flag) {
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, entityPlayerMP.experienceLevel);
            if (flag2) {
               entityPlayerMP.addExperienceLevel(-n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.xp.success.negative.levels", n2, entityPlayerMP.getName());
            } else {
               entityPlayerMP.addExperienceLevel(n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.xp.success.levels", n2, entityPlayerMP.getName());
            }
         } else {
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, entityPlayerMP.experienceTotal);
            if (flag2) {
               throw new CommandException("commands.xp.failure.widthdrawXp");
            }

            entityPlayerMP.addExperience(n2);
            CommandBase.notifyOperators(iCommandSender, this, "commands.xp.success", n2, entityPlayerMP.getName());
         }
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getAllUsernames())) : null;
   }

   @Override
   public String getCommandName() {
      return "xp";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.xp.usage";
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 1;
   }

   public String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
