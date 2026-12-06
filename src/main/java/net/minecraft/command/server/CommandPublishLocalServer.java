package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSettings;

public class CommandPublishLocalServer extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.publish.usage";
   }

   @Override
   public String getCommandName() {
      return "publish";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      String string = MinecraftServer.getServer().shareToLAN(WorldSettings.GameType.SURVIVAL, false);
      if (string != null) {
         CommandBase.notifyOperators(iCommandSender, this, "commands.publish.started", string);
      } else {
         CommandBase.notifyOperators(iCommandSender, this, "commands.publish.failed");
      }
   }
}
