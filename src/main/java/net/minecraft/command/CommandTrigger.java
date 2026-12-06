package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandTrigger extends CommandBase {
   @Override
   public String getCommandName() {
      return "trigger";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      if (stringArray.length == 1) {
         Scoreboard scoreboard = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
         ArrayList arrayList = Lists.newArrayList();

         for (ScoreObjective scoreObjective : scoreboard.getScoreObjectives()) {
            if (scoreObjective.getCriteria() == IScoreObjectiveCriteria.TRIGGER) {
               arrayList.add(scoreObjective.getName());
            }
         }

         return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList((String[])arrayList.toArray(new String[arrayList.size()])));
      } else {
         return stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("add", "set")) : null;
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.trigger.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 3) {
         throw new WrongUsageException("commands.trigger.usage");
      } else {
         EntityPlayerMP entityPlayerMP;
         if (iCommandSender instanceof EntityPlayerMP) {
            entityPlayerMP = (EntityPlayerMP)iCommandSender;
         } else {
            Entity commandSenderEntity = iCommandSender.getCommandSenderEntity();
            if (!(commandSenderEntity instanceof EntityPlayerMP)) {
               throw new CommandException("commands.trigger.invalidPlayer");
            }

            entityPlayerMP = (EntityPlayerMP)commandSenderEntity;
         }

         Scoreboard scoreboard = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
         ScoreObjective scoreObjective = scoreboard.getObjective(stringArray[0]);
         if (scoreObjective != null && scoreObjective.getCriteria() == IScoreObjectiveCriteria.TRIGGER) {
            int n2 = CommandBase.parseInt(stringArray[2]);
            if (!scoreboard.entityHasObjective(entityPlayerMP.getName(), scoreObjective)) {
               throw new CommandException("commands.trigger.invalidObjective", stringArray[0]);
            } else {
               Score score = scoreboard.getValueFromObjective(entityPlayerMP.getName(), scoreObjective);
               if (score.isLocked()) {
                  throw new CommandException("commands.trigger.disabled", stringArray[0]);
               } else {
                  if ("set".equals(stringArray[1])) {
                     score.setScorePoints(n2);
                  } else {
                     if (!"add".equals(stringArray[1])) {
                        throw new CommandException("commands.trigger.invalidMode", stringArray[1]);
                     }

                     score.increseScore(n2);
                  }

                  score.setLocked(true);
                  if (entityPlayerMP.theItemInWorldManager.isCreative()) {
                     CommandBase.notifyOperators(iCommandSender, this, "commands.trigger.success", stringArray[0], stringArray[1], stringArray[2]);
                  }
               }
            }
         } else {
            throw new CommandException("commands.trigger.invalidObjective", stringArray[0]);
         }
      }
   }
}
