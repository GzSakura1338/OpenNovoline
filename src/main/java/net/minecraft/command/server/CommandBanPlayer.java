package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.util.BlockPos;

public class CommandBanPlayer extends CommandBase {
   @Override
   public String getCommandName() {
      return "ban";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length >= 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames())) : null;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.ban.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length >= 1 && !stringArray[0].isEmpty()) {
         MinecraftServer server = MinecraftServer.getServer();
         GameProfile gameProfile = server.getPlayerProfileCache().getGameProfileForUsername(stringArray[0]);
         if (gameProfile == null) {
            throw new CommandException("commands.ban.failed", stringArray[0]);
         } else {
            String string = null;
            if (stringArray.length >= 2) {
               string = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 1, false).getUnformattedText();
            }

            UserListBansEntry userListBansEntry = new UserListBansEntry(gameProfile, (Date)null, iCommandSender.getName(), (Date)null, string);
            server.getConfigurationManager().getBannedPlayers().addEntry(userListBansEntry);
            EntityPlayerMP entityPlayerMP = server.getConfigurationManager().getPlayerByUsername(stringArray[0]);
            if (entityPlayerMP != null) {
               entityPlayerMP.playerNetServerHandler.kickPlayerFromServer("You are banned from this server.");
            }

            CommandBase.notifyOperators(iCommandSender, this, "commands.ban.success", stringArray[0]);
         }
      } else {
         throw new WrongUsageException("commands.ban.usage");
      }
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
   }
}
