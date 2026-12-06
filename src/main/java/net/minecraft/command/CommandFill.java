package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandFill extends CommandBase {
   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.fill.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 7) {
         throw new WrongUsageException("commands.fill.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         BlockPos blockPos2 = CommandBase.parseBlockPos(iCommandSender, stringArray, 3, false);
         Block block = CommandBase.getBlockByText(iCommandSender, stringArray[6]);
         int n2 = 0;
         if (stringArray.length >= 8) {
            n2 = CommandBase.parseInt(stringArray[7], 0, 15);
         }

         BlockPos blockPos3 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
         BlockPos blockPos4 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
         int n3 = (blockPos4.getX() - blockPos3.getX() + 1) * (blockPos4.getY() - blockPos3.getY() + 1) * (blockPos4.getZ() - blockPos3.getZ() + 1);
         if (n3 > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", n3, 32768);
         } else if (blockPos3.getY() >= 0 && blockPos4.getY() < 256) {
            World entityWorld = iCommandSender.getEntityWorld();

            for (int i = blockPos3.getZ(); i < blockPos4.getZ() + 16; i += 16) {
               for (int j = blockPos3.getX(); j < blockPos4.getX() + 16; j += 16) {
                  if (!entityWorld.isBlockLoaded(new BlockPos(j, blockPos4.getY() - blockPos3.getY(), i))) {
                     throw new CommandException("commands.fill.outOfWorld");
                  }
               }
            }

            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            boolean flag = false;
            if (stringArray.length >= 10 && block.hasTileEntity()) {
               String unformattedText = CommandBase.getChatComponentFromNthArg(iCommandSender, stringArray, 9, false).getUnformattedText();

               try {
                  nbtTagCompound = JsonToNBT.getTagFromJson(unformattedText);
                  flag = true;
               } catch (NBTException nbtException) {
                  throw new CommandException("commands.fill.tagError", nbtException.getMessage());
               }
            }

            ArrayList arrayList = Lists.newArrayList();
            n3 = 0;

            for (int k = blockPos3.getZ(); k <= blockPos4.getZ(); k++) {
               for (int m = blockPos3.getY(); m <= blockPos4.getY(); m++) {
                  for (int index = blockPos3.getX(); index <= blockPos4.getX(); index++) {
                     BlockPos blockPos5 = new BlockPos(index, m, k);
                     if (stringArray.length >= 9) {
                        if (!stringArray[8].equals("outline") && !stringArray[8].equals("hollow")) {
                           if (stringArray[8].equals("destroy")) {
                              entityWorld.destroyBlock(blockPos5, true);
                           } else if (stringArray[8].equals("keep")) {
                              if (!entityWorld.isAirBlock(blockPos5)) {
                                 continue;
                              }
                           } else if (stringArray[8].equals("replace") && !block.hasTileEntity()) {
                              if (stringArray.length > 9) {
                                 Block block2 = CommandBase.getBlockByText(iCommandSender, stringArray[9]);
                                 if (entityWorld.getBlockState(blockPos5).getBlock() != block2) {
                                    continue;
                                 }
                              }

                              if (stringArray.length > 10) {
                                 int n4 = CommandBase.parseInt(stringArray[10]);
                                 IBlockState iBlockState = entityWorld.getBlockState(blockPos5);
                                 if (iBlockState.getBlock().getMetaFromState(iBlockState) != n4) {
                                    continue;
                                 }
                              }
                           }
                        } else if (index != blockPos3.getX()
                           && index != blockPos4.getX()
                           && m != blockPos3.getY()
                           && m != blockPos4.getY()
                           && k != blockPos3.getZ()
                           && k != blockPos4.getZ()) {
                           if (stringArray[8].equals("hollow")) {
                              entityWorld.setBlockState(blockPos5, Blocks.air.getDefaultState(), 2);
                              arrayList.add(blockPos5);
                           }
                           continue;
                        }
                     }

                     TileEntity tileEntity = entityWorld.getTileEntity(blockPos5);
                     if (tileEntity != null) {
                        if (tileEntity instanceof IInventory) {
                           ((IInventory)tileEntity).clear();
                        }

                        entityWorld.setBlockState(blockPos5, Blocks.barrier.getDefaultState(), block == Blocks.barrier ? 2 : 4);
                     }

                     IBlockState iBlockState2 = block.getStateFromMeta(n2);
                     if (entityWorld.setBlockState(blockPos5, iBlockState2, 2)) {
                        arrayList.add(blockPos5);
                        n3++;
                        if (flag) {
                           TileEntity tileEntity2 = entityWorld.getTileEntity(blockPos5);
                           if (tileEntity2 != null) {
                              nbtTagCompound.setInteger("x", blockPos5.getX());
                              nbtTagCompound.setInteger("y", blockPos5.getY());
                              nbtTagCompound.setInteger("z", blockPos5.getZ());
                              tileEntity2.readFromNBT(nbtTagCompound);
                           }
                        }
                     }
                  }
               }
            }

            for (BlockPos blockPos6 : (Iterable<BlockPos>) (arrayList)) {
               Block block3 = entityWorld.getBlockState(blockPos6).getBlock();
               entityWorld.notifyNeighborsRespectDebug(blockPos6, block3);
            }

            if (n3 <= 0) {
               throw new CommandException("commands.fill.failed");
            } else {
               iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, n3);
               CommandBase.notifyOperators(iCommandSender, this, "commands.fill.success", n3);
            }
         } else {
            throw new CommandException("commands.fill.outOfWorld");
         }
      }
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length > 0 && stringArray.length <= 3
         ? CommandBase.getCoordinateTabCompletion(stringArray, 0, blockPos)
         : (
            stringArray.length > 3 && stringArray.length <= 6
               ? CommandBase.getCoordinateTabCompletion(stringArray, 3, blockPos)
               : (
                  stringArray.length == 7
                     ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys())
                     : (
                        stringArray.length == 9
                           ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("replace", "destroy", "keep", "hollow", "outline"))
                           : (
                              stringArray.length == 10 && "replace".equals(stringArray[8])
                                 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys())
                                 : null
                           )
                     )
               )
         );
   }

   @Override
   public String getCommandName() {
      return "fill";
   }
}
