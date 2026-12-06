package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandOp extends CommandBase {
   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length == 1 && !stringArray[0].isEmpty()) {
         MinecraftServer server = MinecraftServer.getServer();
         GameProfile gameProfile = server.getPlayerProfileCache().getGameProfileForUsername(stringArray[0]);
         if (gameProfile == null) {
            throw new CommandException("commands.op.failed", stringArray[0]);
         } else {
            server.getConfigurationManager().addOp(gameProfile);
            CommandBase.notifyOperators(iCommandSender, this, "commands.op.success", stringArray[0]);
         }
      } else {
         throw new WrongUsageException("commands.op.usage");
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.op.usage";
   }

   @Override
   public String getCommandName() {
      return "op";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      if (stringArray.length == 1) {
         String string = stringArray[stringArray.length - 1];
         ArrayList arrayList = Lists.newArrayList();

         for (GameProfile gameProfile : MinecraftServer.getServer().getGameProfiles()) {
            if (!MinecraftServer.getServer().getConfigurationManager().canSendCommands(gameProfile) && CommandBase.doesStringStartWith(string, gameProfile.getName())) {
               arrayList.add(gameProfile.getName());
            }
         }

         return arrayList;
      } else {
         return null;
      }
   }
}
