package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;

public class CommandDefaultGameMode extends CommandGameMode {
   @Override
   public String getCommandName() {
      return "defaultgamemode";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length <= 0) {
         throw new WrongUsageException("commands.defaultgamemode.usage");
      } else {
         WorldSettings.GameType gameType = this.getGameModeFromCommand(iCommandSender, stringArray[0]);
         this.setGameType(gameType);
         CommandBase.notifyOperators(iCommandSender, this, "commands.defaultgamemode.success", new ChatComponentTranslation("gameMode." + gameType.getName()));
      }
   }

   public void setGameType(WorldSettings.GameType gameType) {
      MinecraftServer server = MinecraftServer.getServer();
      server.setGameType(gameType);
      if (server.getForceGamemode()) {
         for (EntityPlayerMP entityPlayerMP : MinecraftServer.getServer().getConfigurationManager().getPlayerList()) {
            entityPlayerMP.setGameType(gameType);
            entityPlayerMP.fallDistance = 0.0F;
         }
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.defaultgamemode.usage";
   }
}
