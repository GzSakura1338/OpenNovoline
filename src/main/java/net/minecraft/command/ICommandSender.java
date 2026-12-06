package net.minecraft.command;

import wtf.novoline.utils.Vec3d;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public interface ICommandSender {
   void addChatMessage(IChatComponent iChatComponent);

   BlockPos getPosition();

   boolean canCommandSenderUseCommand(int n, String string);

   Vec3d getPositionVector();

   void setCommandStat(CommandResultStats.Type type, int n);

   String getName();

   World getEntityWorld();

   Entity getCommandSenderEntity();

   IChatComponent getDisplayName();

   boolean sendCommandFeedback();
}
