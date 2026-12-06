package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

public class CommandShowSeed extends CommandBase {
   @Override
   public String getCommandName() {
      return "seed";
   }

   @Override
   public void processCommand(ICommandSender iCommandSender, long l, int n, String[] stringArray) throws CommandException {
      Object object = iCommandSender instanceof EntityPlayer ? ((EntityPlayer)iCommandSender).worldObj : MinecraftServer.getServer().worldServerForDimension(0);
      iCommandSender.addChatMessage(new ChatComponentTranslation("commands.seed.success", ((World)object).getSeed()));
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
      return MinecraftServer.getServer().isSinglePlayer() || super.canCommandSenderUseCommand(iCommandSender);
   }

   @Override
   public String getCommandUsage(ICommandSender iCommandSender) {
      return "commands.seed.usage";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }
}
