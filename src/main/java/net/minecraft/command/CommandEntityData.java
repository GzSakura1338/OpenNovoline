package net.minecraft.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;

public class CommandEntityData extends CommandBase {
   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandName() {
      return "entitydata";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.entitydata.usage";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 2) {
         throw new WrongUsageException("commands.entitydata.usage");
      } else {
         Entity entity = CommandBase.getEntity(iCommandSender, stringArray[0], Entity.class);
         if (entity instanceof EntityPlayer) {
            throw new CommandException("commands.entitydata.noPlayers", entity.getDisplayName());
         } else {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            entity.writeToNBT(nbtTagCompound);
            NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtTagCompound.copy();

            NBTTagCompound nbtTagCompound3;
            try {
               nbtTagCompound3 = JsonToNBT.getTagFromJson(CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 1, false).getUnformattedText());
            } catch (NBTException nbtException) {
               throw new CommandException("commands.entitydata.tagError", nbtException.getMessage());
            }

            nbtTagCompound3.removeTag("UUIDMost");
            nbtTagCompound3.removeTag("UUIDLeast");
            nbtTagCompound.merge(nbtTagCompound3);
            if (nbtTagCompound.equals(nbtTagCompound2)) {
               throw new CommandException("commands.entitydata.failed", nbtTagCompound.toString());
            } else {
               entity.readFromNBT(nbtTagCompound);
               CommandBase.notifyOperators(iCommandSender, this, "commands.entitydata.success", nbtTagCompound.toString());
            }
         }
      }
   }

   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }
}
