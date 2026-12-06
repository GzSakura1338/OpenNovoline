package net.minecraft.command;

import java.util.List;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandBlockData extends CommandBase {
   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 4) {
         throw new WrongUsageException("commands.blockdata.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         World entityWorld = iCommandSender.getEntityWorld();
         if (!entityWorld.isBlockLoaded(blockPos)) {
            throw new CommandException("commands.blockdata.outOfWorld");
         } else {
            TileEntity tileEntity = entityWorld.getTileEntity(blockPos);
            if (tileEntity == null) {
               throw new CommandException("commands.blockdata.notValid");
            } else {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();
               tileEntity.writeToNBT(nbtTagCompound);
               NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtTagCompound.copy();

               NBTTagCompound nbtTagCompound3;
               try {
                  nbtTagCompound3 = JsonToNBT.getTagFromJson(CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 3, false).getUnformattedText());
               } catch (NBTException nbtException) {
                  throw new CommandException("commands.blockdata.tagError", nbtException.getMessage());
               }

               nbtTagCompound.merge(nbtTagCompound3);
               nbtTagCompound.setInteger("x", blockPos.getX());
               nbtTagCompound.setInteger("y", blockPos.getY());
               nbtTagCompound.setInteger("z", blockPos.getZ());
               if (nbtTagCompound.equals(nbtTagCompound2)) {
                  throw new CommandException("commands.blockdata.failed", nbtTagCompound.toString());
               } else {
                  tileEntity.readFromNBT(nbtTagCompound);
                  tileEntity.markDirty();
                  entityWorld.markBlockForUpdate(blockPos);
                  iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
                  CommandBase.notifyOperators(iCommandSender, this, "commands.blockdata.success", nbtTagCompound.toString());
               }
            }
         }
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length > 0 && stringArray.length <= 3 ? CommandBase.getCoordinateTabCompletion(stringArray, 0, blockPos) : null;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.blockdata.usage";
   }

   @Override
   public String getCommandName() {
      return "blockdata";
   }
}
