package net.minecraft.command;

import net.minecraft.server.MinecraftServer;

public class CommandSetPlayerTimeout extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.setidletimeout.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length != 1) {
         throw new WrongUsageException("commands.setidletimeout.usage");
      } else {
         int n2 = CommandBase.parseInt(stringArray[0], 0, Integer.MAX_VALUE);
         MinecraftServer.getServer().setPlayerIdleTimeout(n2);
         CommandBase.notifyOperators(iCommandSender, this, "commands.setidletimeout.success", n2);
      }
   }

   @Override
   public String getCommandName() {
      return "setidletimeout";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }
}
