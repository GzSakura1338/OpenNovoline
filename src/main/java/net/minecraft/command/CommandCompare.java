package net.minecraft.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandCompare extends CommandBase {
   @Override
   public String getCommandName() {
      return "testforblocks";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 9) {
         throw new WrongUsageException("commands.compare.usage");
      } else {
         iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, 0);
         BlockPos blockPos = CommandBase.parseBlockPos(iCommandSender, stringArray, 0, false);
         BlockPos blockPos2 = CommandBase.parseBlockPos(iCommandSender, stringArray, 3, false);
         BlockPos blockPos3 = CommandBase.parseBlockPos(iCommandSender, stringArray, 6, false);
         StructureBoundingBox structureBoundingBox = new StructureBoundingBox(blockPos, blockPos2);
         StructureBoundingBox structureBoundingBox2 = new StructureBoundingBox(blockPos3, blockPos3.add(structureBoundingBox.getLength()));
         int n2 = structureBoundingBox.getXSize() * structureBoundingBox.getYSize() * structureBoundingBox.getZSize();
         if (n2 > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", n2, 524288);
         } else if (structureBoundingBox.minY >= 0 && structureBoundingBox.maxY < 256 && structureBoundingBox2.minY >= 0 && structureBoundingBox2.maxY < 256) {
            World entityWorld = iCommandSender.getEntityWorld();
            if (entityWorld.isAreaLoaded(structureBoundingBox) && entityWorld.isAreaLoaded(structureBoundingBox2)) {
               boolean flag = false;
               if (stringArray.length > 9 && stringArray[9].equals("masked")) {
                  flag = true;
               }

               n2 = 0;
               BlockPos blockPos4 = new BlockPos(structureBoundingBox2.minX - structureBoundingBox.minX, structureBoundingBox2.minY - structureBoundingBox.minY, structureBoundingBox2.minZ - structureBoundingBox.minZ);
               BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
               BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

               for (int i = structureBoundingBox.minZ; i <= structureBoundingBox.maxZ; i++) {
                  for (int j = structureBoundingBox.minY; j <= structureBoundingBox.maxY; j++) {
                     for (int k = structureBoundingBox.minX; k <= structureBoundingBox.maxX; k++) {
                        mutableBlockPos.set(k, j, i);
                        mutableBlockPos2.set(k + blockPos4.getX(), j + blockPos4.getY(), i + blockPos4.getZ());
                        boolean flag2 = false;
                        IBlockState iBlockState = entityWorld.getBlockState(mutableBlockPos);
                        if (!flag || iBlockState.getBlock() != Blocks.air) {
                           if (iBlockState == entityWorld.getBlockState(mutableBlockPos2)) {
                              TileEntity tileEntity = entityWorld.getTileEntity(mutableBlockPos);
                              TileEntity tileEntity2 = entityWorld.getTileEntity(mutableBlockPos2);
                              if (tileEntity != null && tileEntity2 != null) {
                                 NBTTagCompound nbtTagCompound = new NBTTagCompound();
                                 tileEntity.writeToNBT(nbtTagCompound);
                                 nbtTagCompound.removeTag("x");
                                 nbtTagCompound.removeTag("y");
                                 nbtTagCompound.removeTag("z");
                                 NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
                                 tileEntity2.writeToNBT(nbtTagCompound2);
                                 nbtTagCompound2.removeTag("x");
                                 nbtTagCompound2.removeTag("y");
                                 nbtTagCompound2.removeTag("z");
                                 if (!nbtTagCompound.equals(nbtTagCompound2)) {
                                    flag2 = true;
                                 }
                              } else if (tileEntity != null) {
                                 flag2 = true;
                              }
                           } else {
                              flag2 = true;
                           }

                           n2++;
                           if (flag2) {
                              throw new CommandException("commands.compare.failed");
                           }
                        }
                     }
                  }
               }

               iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, n2);
               CommandBase.notifyOperators(iCommandSender, this, "commands.compare.success", n2);
            } else {
               throw new CommandException("commands.compare.outOfWorld");
            }
         } else {
            throw new CommandException("commands.compare.outOfWorld");
         }
      }
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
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
                     : (stringArray.length == 10 ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList("masked", "all")) : null)
               )
         );
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.compare.usage";
   }
}
