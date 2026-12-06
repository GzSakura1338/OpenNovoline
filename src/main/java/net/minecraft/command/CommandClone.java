package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandClone extends CommandBase {
   @Override
   public String getCommandName() {
      return "clone";
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.clone.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length > 0 && stringArray.length <= 3
         ? CommandBase.getCoordinateTabCompletion(stringArray, 0, blockPos)
         : (
            stringArray.length > 3 && stringArray.length <= 6
               ? CommandBase.getCoordinateTabCompletion(stringArray, 3, blockPos)
               : (
                  stringArray.length > 6 && stringArray.length <= 9
                     ? CommandBase.getCoordinateTabCompletion(stringArray, 6, blockPos)
                     : (
                        stringArray.length == 10
                           ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("replace", "masked", "filtered"))
                           : (
                              stringArray.length == 11
                                 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("normal", "force", "move"))
                                 : (
                                    stringArray.length == 12 && "filtered".equals(stringArray[9])
                                       ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys())
                                       : null
                                 )
                           )
                     )
               )
         );
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 9) {
         throw new WrongUsageException("commands.clone.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         BlockPos blockPos2 = CommandBase.parseBlockPos(iCommandSender, stringArray, 3, false);
         BlockPos blockPos3 = CommandBase.parseBlockPos(iCommandSender, stringArray, 6, false);
         StructureBoundingBox structureBoundingBox = new StructureBoundingBox(blockPos, blockPos2);
         StructureBoundingBox structureBoundingBox2 = new StructureBoundingBox(blockPos3, blockPos3.add(structureBoundingBox.getLength()));
         int n2 = structureBoundingBox.getXSize() * structureBoundingBox.getYSize() * structureBoundingBox.getZSize();
         if (n2 > 32768) {
            throw new CommandException("commands.clone.tooManyBlocks", n2, 32768);
         } else {
            boolean flag = false;
            Block block = null;
            int n3 = -1;
            if ((stringArray.length < 11 || !stringArray[10].equals("force") && !stringArray[10].equals("move")) && structureBoundingBox.intersectsWith(structureBoundingBox2)) {
               throw new CommandException("commands.clone.noOverlap");
            } else {
               if (stringArray.length >= 11 && stringArray[10].equals("move")) {
                  flag = true;
               }

               if (structureBoundingBox.minY >= 0 && structureBoundingBox.maxY < 256 && structureBoundingBox2.minY >= 0 && structureBoundingBox2.maxY < 256) {
                  World entityWorld = iCommandSender.getEntityWorld();
                  if (entityWorld.isAreaLoaded(structureBoundingBox) && entityWorld.isAreaLoaded(structureBoundingBox2)) {
                     boolean flag2 = false;
                     if (stringArray.length >= 10) {
                        if (stringArray[9].equals("masked")) {
                           flag2 = true;
                        } else if (stringArray[9].equals("filtered")) {
                           if (stringArray.length < 12) {
                              throw new WrongUsageException("commands.clone.usage");
                           }

                           block = CommandBase.getBlockByText(iCommandSender, stringArray[11]);
                           if (stringArray.length >= 13) {
                              n3 = CommandBase.parseInt(stringArray[12], 0, 15);
                           }
                        }
                     }

                     ArrayList arrayList = Lists.newArrayList();
                     ArrayList arrayList2 = Lists.newArrayList();
                     ArrayList arrayList3 = Lists.newArrayList();
                     LinkedList linkedList = Lists.newLinkedList();
                     BlockPos blockPos4 = new BlockPos(structureBoundingBox2.minX - structureBoundingBox.minX, structureBoundingBox2.minY - structureBoundingBox.minY, structureBoundingBox2.minZ - structureBoundingBox.minZ);

                     for (int i = structureBoundingBox.minZ; i <= structureBoundingBox.maxZ; i++) {
                        for (int j = structureBoundingBox.minY; j <= structureBoundingBox.maxY; j++) {
                           for (int k = structureBoundingBox.minX; k <= structureBoundingBox.maxX; k++) {
                              BlockPos blockPos5 = new BlockPos(k, j, i);
                              BlockPos blockPos6 = blockPos5.add(blockPos4);
                              IBlockState iBlockState = entityWorld.getBlockState(blockPos5);
                              if ((!flag2 || iBlockState.getBlock() != Blocks.air)
                                 && (block == null || iBlockState.getBlock() == block && (n3 < 0 || iBlockState.getBlock().getMetaFromState(iBlockState) == n3))) {
                                 TileEntity tileEntity = entityWorld.getTileEntity(blockPos5);
                                 if (tileEntity != null) {
                                    NBTTagCompound nbtTagCompound = new NBTTagCompound();
                                    tileEntity.writeToNBT(nbtTagCompound);
                                    arrayList2.add(new CommandClone.StaticCloneData(blockPos6, iBlockState, nbtTagCompound));
                                    linkedList.addLast(blockPos5);
                                 } else if (!iBlockState.getBlock().isFullBlock() && !iBlockState.getBlock().isFullCube()) {
                                    arrayList3.add(new CommandClone.StaticCloneData(blockPos6, iBlockState, (NBTTagCompound)null));
                                    linkedList.addFirst(blockPos5);
                                 } else {
                                    arrayList.add(new CommandClone.StaticCloneData(blockPos6, iBlockState, (NBTTagCompound)null));
                                    linkedList.addLast(blockPos5);
                                 }
                              }
                           }
                        }
                     }

                     if (flag) {
                        for (BlockPos blockPos7 : (Iterable<BlockPos>) (linkedList)) {
                           TileEntity tileEntity2 = entityWorld.getTileEntity(blockPos7);
                           if (tileEntity2 instanceof IInventory) {
                              ((IInventory)tileEntity2).clear();
                           }

                           entityWorld.setBlockState(blockPos7, Blocks.barrier.getDefaultState(), 2);
                        }

                        for (BlockPos blockPos8 : (Iterable<BlockPos>) (linkedList)) {
                           entityWorld.setBlockState(blockPos8, Blocks.air.getDefaultState(), 3);
                        }
                     }

                     ArrayList arrayList4 = Lists.newArrayList();
                     arrayList4.addAll(arrayList);
                     arrayList4.addAll(arrayList2);
                     arrayList4.addAll(arrayList3);
                     List list = Lists.reverse(arrayList4);

                     for (CommandClone.StaticCloneData staticCloneData : (Iterable<CommandClone.StaticCloneData>) (list)) {
                        TileEntity tileEntity3 = entityWorld.getTileEntity(staticCloneData.pos);
                        if (tileEntity3 instanceof IInventory) {
                           ((IInventory)tileEntity3).clear();
                        }

                        entityWorld.setBlockState(staticCloneData.pos, Blocks.barrier.getDefaultState(), 2);
                     }

                     n2 = 0;

                     for (CommandClone.StaticCloneData staticCloneData2 : (Iterable<CommandClone.StaticCloneData>) (arrayList4)) {
                        if (entityWorld.setBlockState(staticCloneData2.pos, staticCloneData2.blockState, 2)) {
                           n2++;
                        }
                     }

                     for (CommandClone.StaticCloneData staticCloneData3 : (Iterable<CommandClone.StaticCloneData>) (arrayList2)) {
                        TileEntity tileEntity4 = entityWorld.getTileEntity(staticCloneData3.pos);
                        if (staticCloneData3.compound != null && tileEntity4 != null) {
                           staticCloneData3.compound.setInteger("x", staticCloneData3.pos.getX());
                           staticCloneData3.compound.setInteger("y", staticCloneData3.pos.getY());
                           staticCloneData3.compound.setInteger("z", staticCloneData3.pos.getZ());
                           tileEntity4.readFromNBT(staticCloneData3.compound);
                           tileEntity4.markDirty();
                        }

                        entityWorld.setBlockState(staticCloneData3.pos, staticCloneData3.blockState, 2);
                     }

                     for (CommandClone.StaticCloneData staticCloneData4 : (Iterable<CommandClone.StaticCloneData>) (list)) {
                        entityWorld.notifyNeighborsRespectDebug(staticCloneData4.pos, staticCloneData4.blockState.getBlock());
                     }

                     List list2 = entityWorld.getPendingBlockUpdates(structureBoundingBox, false);
                     if (list2 != null) {
                        for (NextTickListEntry nextTickListEntry : (Iterable<NextTickListEntry>) (list2)) {
                           if (structureBoundingBox.isVecInside(nextTickListEntry.position)) {
                              BlockPos blockPos9 = nextTickListEntry.position.add(blockPos4);
                              entityWorld.scheduleBlockUpdate(
                                 blockPos9, nextTickListEntry.getBlock(), (int)(nextTickListEntry.scheduledTime - entityWorld.getWorldInfo().getWorldTotalTime()), nextTickListEntry.priority
                              );
                           }
                        }
                     }

                     if (n2 <= 0) {
                        throw new CommandException("commands.clone.failed");
                     } else {
                        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, n2);
                        CommandBase.notifyOperators(iCommandSender, this, "commands.clone.success", n2);
                     }
                  } else {
                     throw new CommandException("commands.clone.outOfWorld");
                  }
               } else {
                  throw new CommandException("commands.clone.outOfWorld");
               }
            }
         }
      }
   }

   public static class StaticCloneData {
      public final NBTTagCompound compound;
      public final IBlockState blockState;
      public final BlockPos pos;

      public StaticCloneData(BlockPos pos, IBlockState blockState, NBTTagCompound compound) {
         this.pos = pos;
         this.blockState = blockState;
         this.compound = compound;
      }
   }
}
