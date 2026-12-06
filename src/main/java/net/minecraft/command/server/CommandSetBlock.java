package net.minecraft.command.server;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandSetBlock extends CommandBase {
   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length > 0 && stringArray.length <= 3
         ? CommandBase.getCoordinateTabCompletion(stringArray, 0, blockPos)
         : (
            stringArray.length == 4
               ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys())
               : (stringArray.length == 6 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("replace", "destroy", "keep")) : null)
         );
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.setblock.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandName() {
      return "setblock";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 4) {
         throw new WrongUsageException("commands.setblock.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         Block block = CommandBase.getBlockByText(iCommandSender, stringArray[3]);
         int n2 = 0;
         if (stringArray.length >= 5) {
            n2 = CommandBase.parseInt(stringArray[4], 0, 15);
         }

         World entityWorld = iCommandSender.getEntityWorld();
         if (!entityWorld.isBlockLoaded(blockPos)) {
            throw new CommandException("commands.setblock.outOfWorld");
         } else {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            boolean flag = false;
            if (stringArray.length >= 7 && block.hasTileEntity()) {
               String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 6, false).getUnformattedText();

               try {
                  nbtTagCompound = JsonToNBT.getTagFromJson(unformattedText);
                  flag = true;
               } catch (NBTException nbtException) {
                  throw new CommandException("commands.setblock.tagError", nbtException.getMessage());
               }
            }

            if (stringArray.length >= 6) {
               if (stringArray[5].equals("destroy")) {
                  entityWorld.destroyBlock(blockPos, true);
                  if (block == Blocks.air) {
                     CommandBase.notifyOperators(iCommandSender, this, "commands.setblock.success");
                     return;
                  }
               } else if (stringArray[5].equals("keep") && !entityWorld.isAirBlock(blockPos)) {
                  throw new CommandException("commands.setblock.noChange");
               }
            }

            TileEntity tileEntity = entityWorld.getTileEntity(blockPos);
            if (tileEntity != null) {
               if (tileEntity instanceof IInventory) {
                  ((IInventory)tileEntity).clear();
               }

               entityWorld.setBlockState(blockPos, Blocks.air.getDefaultState(), block == Blocks.air ? 2 : 4);
            }

            IBlockState iBlockState = block.getStateFromMeta(n2);
            if (!entityWorld.setBlockState(blockPos, iBlockState, 2)) {
               throw new CommandException("commands.setblock.noChange");
            } else {
               if (flag) {
                  TileEntity tileEntity2 = entityWorld.getTileEntity(blockPos);
                  if (tileEntity2 != null) {
                     nbtTagCompound.setInteger("x", blockPos.getX());
                     nbtTagCompound.setInteger("y", blockPos.getY());
                     nbtTagCompound.setInteger("z", blockPos.getZ());
                     tileEntity2.readFromNBT(nbtTagCompound);
                  }
               }

               entityWorld.notifyNeighborsRespectDebug(blockPos, iBlockState.getBlock());
               iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
               CommandBase.notifyOperators(iCommandSender, this, "commands.setblock.success");
            }
         }
      }
   }
}
