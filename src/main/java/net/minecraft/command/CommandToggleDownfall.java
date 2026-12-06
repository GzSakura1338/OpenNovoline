package net.minecraft.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.storage.WorldInfo;

public class CommandToggleDownfall extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      this.toggleDownfall();
      CommandBase.notifyOperators(iCommandSender, this, "commands.downfall.success");
   }

   public void toggleDownfall() {
      WorldInfo worldInfo = MinecraftServer.getServer().worldServers[0].getWorldInfo();
      worldInfo.setRaining(!worldInfo.isRaining());
   }

   @Override
   public String getCommandName() {
      return "toggledownfall";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.downfall.usage";
   }
}
