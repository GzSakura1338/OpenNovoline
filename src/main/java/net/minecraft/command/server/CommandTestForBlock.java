package net.minecraft.command.server;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandTestForBlock extends CommandBase {
   @Override
   public String getCommandName() {
      return "testforblock";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 4) {
         throw new WrongUsageException("commands.testforblock.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         Block block = Block.getBlockFromName(stringArray[3]);
         if (block == null) {
            throw new NumberInvalidException("commands.setblock.notFound", stringArray[3]);
         } else {
            int n2 = -1;
            if (stringArray.length >= 5) {
               n2 = CommandBase.parseInt(stringArray[4], -1, 15);
            }

            World entityWorld = iCommandSender.getEntityWorld();
            if (!entityWorld.isBlockLoaded(blockPos)) {
               throw new CommandException("commands.testforblock.outOfWorld");
            } else {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();
               boolean flag = false;
               if (stringArray.length >= 6 && block.hasTileEntity()) {
                  String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 5, false).getUnformattedText();

                  try {
                     nbtTagCompound = JsonToNBT.getTagFromJson(unformattedText);
                     flag = true;
                  } catch (NBTException nbtException) {
                     throw new CommandException("commands.setblock.tagError", nbtException.getMessage());
                  }
               }

               IBlockState iBlockState = entityWorld.getBlockState(blockPos);
               Block block2 = iBlockState.getBlock();
               if (block2 != block) {
                  throw new CommandException(
                     "commands.testforblock.failed.tile", blockPos.getX(), blockPos.getY(), blockPos.getZ(), block2.getLocalizedName(), block.getLocalizedName()
                  );
               } else {
                  if (n2 > -1) {
                     int n3 = iBlockState.getBlock().getMetaFromState(iBlockState);
                     if (n3 != n2) {
                        throw new CommandException("commands.testforblock.failed.data", blockPos.getX(), blockPos.getY(), blockPos.getZ(), n3, n2);
                     }
                  }

                  if (flag) {
                     TileEntity tileEntity = entityWorld.getTileEntity(blockPos);
                     if (tileEntity == null) {
                        throw new CommandException("commands.testforblock.failed.tileEntity", blockPos.getX(), blockPos.getY(), blockPos.getZ());
                     }

                     NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
                     tileEntity.writeToNBT(nbtTagCompound2);
                     if (!NBTUtil.areNBTEquals(nbtTagCompound, nbtTagCompound2, true)) {
                        throw new CommandException("commands.testforblock.failed.nbt", blockPos.getX(), blockPos.getY(), blockPos.getZ());
                     }
                  }

                  iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 1);
                  CommandBase.notifyOperators(iCommandSender, this, "commands.testforblock.success", blockPos.getX(), blockPos.getY(), blockPos.getZ());
               }
            }
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.testforblock.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length > 0 && stringArray.length <= 3
         ? CommandBase.getCoordinateTabCompletion(stringArray, 0, blockPos)
         : (stringArray.length == 4 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys()) : null);
   }
}
