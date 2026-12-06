package net.minecraft.command;

import wtf.novoline.utils.Vec3d;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class CommandExecuteAt extends CommandBase {
   @Override
   public boolean isUsernameIndex(String[] stringArray, int n) {
      return n == 0;
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void processCommand(final ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      if (stringArray.length < 5) {
         throw new WrongUsageException("commands.execute.usage");
      } else {
         final Entity entity = CommandBase.getEntity(iCommandSender, stringArray[0], Entity.class);
         final double d = CommandBase.parseDouble(entity.posX, stringArray[1], false);
         final double d2 = CommandBase.parseDouble(entity.posY, stringArray[2], false);
         final double d3 = CommandBase.parseDouble(entity.posZ, stringArray[3], false);
         final BlockPos blockPos = new BlockPos(d, d2, d3);
         int n2 = 4;
         if ("detect".equals(stringArray[4]) && stringArray.length > 10) {
            World entityWorld = entity.getEntityWorld();
            double d4 = CommandBase.parseDouble(d, stringArray[5], false);
            double d5 = CommandBase.parseDouble(d2, stringArray[6], false);
            double d6 = CommandBase.parseDouble(d3, stringArray[7], false);
            Block block = CommandBase.getBlockByText(iCommandSender, stringArray[8]);
            int n3 = CommandBase.parseInt(stringArray[9], -1, 15);
            BlockPos blockPos2 = new BlockPos(d4, d5, d6);
            IBlockState iBlockState = entityWorld.getBlockState(blockPos2);
            if (iBlockState.getBlock() != block || n3 >= 0 && iBlockState.getBlock().getMetaFromState(iBlockState) != n3) {
               throw new CommandException("commands.execute.failed", "detect", entity.getName());
            }

            n2 = 10;
         }

         String string = CommandBase.buildString(stringArray, n2);
         ICommandSender iCommandSender2 = new ICommandSender() {
            @Override
            public void setCommandStat(CommandResultStats.Type type, int n4) {
               entity.setCommandStat(type, n4);
            }

            @Override
            public World getEntityWorld() {
               return entity.worldObj;
            }

            @Override
            public void addChatMessage(IChatComponent iChatComponent) {
               iCommandSender.addChatMessage(iChatComponent);
            }

            @Override
            public IChatComponent getDisplayName() {
               return entity.getDisplayName();
            }

            @Override
            public boolean canCommandSenderUseCommand(int n5, String string2) {
               return iCommandSender.canCommandSenderUseCommand(n5, string2);
            }

            @Override
            public BlockPos getPosition() {
               return blockPos;
            }

            @Override
            public boolean sendCommandFeedback() {
               MinecraftServer server = MinecraftServer.getServer();
               return server == null || server.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
            }

            @Override
            public String getName() {
               return entity.getName();
            }

            @Override
            public Entity getCommandSenderEntity() {
               return entity;
            }

            @Override
            public Vec3d getPositionVector() {
               return new Vec3d(d, d2, d3);
            }
         };
         ICommandManager commandManager = MinecraftServer.getServer().getCommandManager();

         try {
            int n6 = commandManager.executeCommand(iCommandSender2, string);
            if (n6 < 1) {
               throw new CommandException("commands.execute.allInvocationsFailed", string);
            }
         } catch (Throwable throwable) {
            throw new CommandException("commands.execute.failed", string, entity.getName());
         }
      }
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.execute.usage";
   }

   @Override
   public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
      return stringArray.length == 1
         ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Arrays.asList(MinecraftServer.getServer().getAllUsernames()))
         : (
            stringArray.length > 1 && stringArray.length <= 4
               ? CommandBase.getCoordinateTabCompletion(stringArray, 1, blockPos)
               : (
                  stringArray.length > 5 && stringArray.length <= 8 && "detect".equals(stringArray[4])
                     ? CommandBase.getCoordinateTabCompletion(stringArray, 5, blockPos)
                     : (stringArray.length == 9 && "detect".equals(stringArray[4]) ? CommandBase.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys()) : null)
               )
         );
   }

   @Override
   public String getCommandName() {
      return "execute";
   }
}
