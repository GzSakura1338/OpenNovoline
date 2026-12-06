package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;

public class CommandTime extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.time.usage";
   }

   @Override
   public String getCommandName() {
      return "time";
   }

   public void addTime(ICommandSender iCommandSender, int n) {
      for (int i = 0; i < MinecraftServer.getServer().worldServers.length; i++) {
         WorldServer worldServer = MinecraftServer.getServer().worldServers[i];
         worldServer.setWorldTime(worldServer.getWorldTime() + n);
      }
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length > 1) {
         if (stringArray[0].equals("set")) {
            int n2;
            if (stringArray[1].equals("day")) {
               n2 = 1000;
            } else if (stringArray[1].equals("night")) {
               n2 = 13000;
            } else {
               n2 = CommandBase.parseInt(stringArray[1], 0, Integer.MAX_VALUE);
            }

            this.setTime(iCommandSender, n2);
            CommandBase.notifyOperators(iCommandSender, this, "commands.time.set", n2);
            return;
         }

         if (stringArray[0].equals("add")) {
            int n3 = CommandBase.parseInt(stringArray[1], 0, Integer.MAX_VALUE);
            this.addTime(iCommandSender, n3);
            CommandBase.notifyOperators(iCommandSender, this, "commands.time.added", n3);
            return;
         }

         if (stringArray[0].equals("query")) {
            if (stringArray[1].equals("daytime")) {
               int n4 = (int)(iCommandSender.getEntityWorld().getWorldTime() % 2147483647L);
               iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, n4);
               CommandBase.notifyOperators(iCommandSender, this, "commands.time.query", n4);
               return;
            }

            if (stringArray[1].equals("gametime")) {
               int n5 = (int)(iCommandSender.getEntityWorld().getTotalWorldTime() % 2147483647L);
               iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, n5);
               CommandBase.notifyOperators(iCommandSender, this, "commands.time.query", n5);
               return;
            }
         }
      }

      throw new WrongUsageException("commands.time.usage");
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("set", "add", "query"))
         : (
            stringArray.length == 2 && stringArray[0].equals("set")
               ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("day", "night"))
               : (stringArray.length == 2 && stringArray[0].equals("query") ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("daytime", "gametime")) : null)
         );
   }

   public void setTime(ICommandSender iCommandSender, int n) {
      for (int i = 0; i < MinecraftServer.getServer().worldServers.length; i++) {
         MinecraftServer.getServer().worldServers[i].setWorldTime(n);
      }
   }
}
