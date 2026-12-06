package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandSetSpawnpoint extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()))
         : (stringArray.length > 1 && stringArray.length <= 4 ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos) : null);
   }

   @Override
   public String getCommandName() {
      return "spawnpoint";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.spawnpoint.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length > 1 && stringArray.length < 4) {
         throw new WrongUsageException("commands.spawnpoint.usage");
      } else {
         EntityPlayerMP entityPlayerMP = stringArray.length > 0 ? CommandBase.getPlayer(iCommandSender, stringArray[0]) : CommandBase.getCommandSenderAsPlayer(iCommandSender);
         BlockPos blockPos = stringArray.length > 3 ? CommandBase.parseBlockPos(iCommandSender, stringArray, 1, true) : entityPlayerMP.getPosition();
         if (entityPlayerMP.worldObj != null) {
            entityPlayerMP.setSpawnPoint(blockPos, true);
            CommandBase.notifyOperators(iCommandSender, this, "commands.spawnpoint.success", entityPlayerMP.getName(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
         }
      }
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
