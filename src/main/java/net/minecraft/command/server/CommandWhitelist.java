package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;

public class CommandWhitelist extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      if (stringArray.length == 1) {
         return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("on", "off", "list", "add", "remove", "reload"));
      } else {
         if (stringArray.length == 2) {
            if (stringArray[0].equals("remove")) {
               return CommandBase.getListOfStringsMatchingLastWord(
                  stringArray, Arrays.asList(MinecraftServer.getServer().getConfigurationManager().getWhitelistedPlayerNames())
               );
            }

            if (stringArray[0].equals("add")) {
               return CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getPlayerProfileCache().getUsernames()));
            }
         }

         return null;
      }
   }

   @Override
   public String getCommandName() {
      return "whitelist";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.whitelist.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.whitelist.usage");
      } else {
         MinecraftServer server = MinecraftServer.getServer();
         if (stringArray[0].equals("on")) {
            server.getConfigurationManager().setWhiteListEnabled(true);
            CommandBase.notifyOperators(iCommandSender, this, "commands.whitelist.enabled");
         } else if (stringArray[0].equals("off")) {
            server.getConfigurationManager().setWhiteListEnabled(false);
            CommandBase.notifyOperators(iCommandSender, this, "commands.whitelist.disabled");
         } else if (stringArray[0].equals("list")) {
            iCommandSender.addChatMessage(
               new ChatComponentTranslation(
                  "commands.whitelist.list",
                  server.getConfigurationManager().getWhitelistedPlayerNames().length,
                  server.getConfigurationManager().getAvailablePlayerDat().length
               )
            );
            String[] whitelistedPlayerNames = server.getConfigurationManager().getWhitelistedPlayerNames();
            iCommandSender.addChatMessage(new ChatComponentText(CommandBase.joinNiceString(whitelistedPlayerNames)));
         } else if (stringArray[0].equals("add")) {
            if (stringArray.length < 2) {
               throw new WrongUsageException("commands.whitelist.add.usage");
            }

            GameProfile gameProfile = server.getPlayerProfileCache().getGameProfileForUsername(stringArray[1]);
            if (gameProfile == null) {
               throw new CommandException("commands.whitelist.add.failed", stringArray[1]);
            }

            server.getConfigurationManager().addWhitelistedPlayer(gameProfile);
            CommandBase.notifyOperators(iCommandSender, this, "commands.whitelist.add.success", stringArray[1]);
         } else if (stringArray[0].equals("remove")) {
            if (stringArray.length < 2) {
               throw new WrongUsageException("commands.whitelist.remove.usage");
            }

            GameProfile gameProfile2 = server.getConfigurationManager().getWhitelistedPlayers().getBannedProfile(stringArray[1]);
            if (gameProfile2 == null) {
               throw new CommandException("commands.whitelist.remove.failed", stringArray[1]);
            }

            server.getConfigurationManager().removePlayerFromWhitelist(gameProfile2);
            CommandBase.notifyOperators(iCommandSender, this, "commands.whitelist.remove.success", stringArray[1]);
         } else if (stringArray[0].equals("reload")) {
            server.getConfigurationManager().loadWhiteList();
            CommandBase.notifyOperators(iCommandSender, this, "commands.whitelist.reloaded");
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }
}
