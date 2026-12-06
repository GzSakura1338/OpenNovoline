package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;

public class CommandGameMode extends CommandBase {
   @Override
   public String getCommandName() {
      return "gamemode";
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 1;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length <= 0) {
         throw new WrongUsageException("commands.gamemode.usage");
      } else {
         WorldSettings.GameType gameType = this.getGameModeFromCommand(iCommandSender, stringArray[0]);
         EntityPlayerMP entityPlayerMP = stringArray.length >= 2 ? CommandBase.getPlayer(iCommandSender, stringArray[1]) : CommandBase.getCommandSenderAsPlayer(iCommandSender);
         entityPlayerMP.setGameType(gameType);
         entityPlayerMP.fallDistance = 0.0F;
         if (iCommandSender.getEntityWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            entityPlayerMP.addChatMessage(new ChatComponentTranslation("gameMode.changed"));
         }

         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("gameMode." + gameType.getName());
         if (entityPlayerMP != iCommandSender) {
            CommandBase.notifyOperators(iCommandSender, this, 1, "commands.gamemode.success.other", entityPlayerMP.getName(), chatComponentTranslation);
         } else {
            CommandBase.notifyOperators(iCommandSender, this, 1, "commands.gamemode.success.self", chatComponentTranslation);
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String[] getListOfPlayerUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public WorldSettings.GameType getGameModeFromCommand(ICommandSender iCommandSender, String string) throws CommandException, NumberInvalidException {
      return string.equalsIgnoreCase(WorldSettings.GameType.SURVIVAL.getName()) || string.equalsIgnoreCase("s")
         ? WorldSettings.GameType.SURVIVAL
         : (
            string.equalsIgnoreCase(WorldSettings.GameType.CREATIVE.getName()) || string.equalsIgnoreCase("c")
               ? WorldSettings.GameType.CREATIVE
               : (
                  string.equalsIgnoreCase(WorldSettings.GameType.ADVENTURE.getName()) || string.equalsIgnoreCase("a")
                     ? WorldSettings.GameType.ADVENTURE
                     : (
                        !string.equalsIgnoreCase(WorldSettings.GameType.SPECTATOR.getName()) && !string.equalsIgnoreCase("sp")
                           ? WorldSettings.GameType.getByID(CommandBase.parseInt(string, 0, WorldSettings.GameType.values().length - 2))
                           : WorldSettings.GameType.SPECTATOR
                     )
               )
         );
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("survival", "creative", "adventure", "spectator"))
         : (stringArray.length == 2 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(this.getListOfPlayerUsernames())) : null);
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.gamemode.usage";
   }
}
