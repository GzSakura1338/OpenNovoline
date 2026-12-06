package net.minecraft.command.server;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandTestFor extends CommandBase {
   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames())) : null;
   }

   @Override
   public String getCommandName() {
      return "testfor";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.testfor.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         throw new WrongUsageException("commands.testfor.usage");
      } else {
         Entity entity = CommandBase.getEntity(iCommandSender, stringArray[0], Entity.class);
         NBTTagCompound nbtTagCompound = null;
         if (stringArray.length >= 2) {
            try {
               nbtTagCompound = JsonToNBT.getTagFromJson(CommandBase.buildString(stringArray, 1));
            } catch (NBTException nbtException) {
               throw new CommandException("commands.testfor.tagError", nbtException.getMessage());
            }
         }

         if (nbtTagCompound != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            entity.writeToNBT(nbtTagCompound2);
            if (!NBTUtil.areNBTEquals(nbtTagCompound, nbtTagCompound2, true)) {
               throw new CommandException("commands.testfor.failure", entity.getName());
            }
         }

         CommandBase.notifyOperators(iCommandSender, this, "commands.testfor.success", entity.getName());
      }
   }
}
