package net.minecraft.network.rcon;

import wtf.novoline.utils.Vec3d;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class RConConsoleSource implements ICommandSender {
   private static final RConConsoleSource instance = new RConConsoleSource();
   private StringBuffer buffer = new StringBuffer();

   @Override
   public void addChatMessage(IChatComponent iChatComponent) {
      this.buffer.append(iChatComponent.getUnformattedText());
   }

   @Override
   public boolean sendCommandFeedback() {
      return true;
   }

   @Override
   public Entity getCommandSenderEntity() {
      return null;
   }

   @Override
   public String getName() {
      return "Rcon";
   }

   @Override
   public IChatComponent getDisplayName() {
      return new ChatComponentText(this.getName());
   }

   @Override
   public void setCommandStat(CommandResultStats.Type type, int n) {
   }

   @Override
   public Vec3d getPositionVector() {
      return new Vec3d(0.0, 0.0, 0.0);
   }

   @Override
   public BlockPos getPosition() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public boolean canCommandSenderUseCommand(int n, String string) {
      return true;
   }

   @Override
   public World getEntityWorld() {
      return MinecraftServer.getServer().getEntityWorld();
   }
}
