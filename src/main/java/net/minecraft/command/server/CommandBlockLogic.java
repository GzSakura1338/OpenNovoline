package net.minecraft.command.server;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.Callable;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;

public abstract class CommandBlockLogic implements ICommandSender {
   private static final SimpleDateFormat timestampFormat = new SimpleDateFormat("HH:mm:ss");
   private String customName;
   private boolean trackOutput = true;
   private IChatComponent lastOutput = null;
   private final CommandResultStats resultStats;
   private int successCount;
   private String commandStored = "";

   public CommandResultStats getCommandResultStats() {
      return this.resultStats;
   }

   public IChatComponent getLastOutput() {
      return this.lastOutput;
   }

   public void trigger(World world) {
      if (world.isRemote) {
         this.successCount = 0;
      }

      MinecraftServer server = MinecraftServer.getServer();
      if (server != null && server.isAnvilFileSet() && server.isCommandBlockEnabled()) {
         ICommandManager commandManager = server.getCommandManager();

         try {
            this.lastOutput = null;
            this.successCount = commandManager.executeCommand(this, this.commandStored);
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Executing command block");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Command to be executed");
            crashReportCategory.addCrashSectionCallable("Command", new Callable<String>() {
               public String call() throws Exception {
                  return CommandBlockLogic.this.getCommand();
               }
            });
            crashReportCategory.addCrashSectionCallable("Name", new Callable<String>() {
               public String call() throws Exception {
                  return CommandBlockLogic.this.getName();
               }
            });
            throw new ReportedException(crashReport);
         }
      } else {
         this.successCount = 0;
      }
   }

   public boolean shouldTrackOutput() {
      return this.trackOutput;
   }

   @Override
   public IChatComponent getDisplayName() {
      return new ChatComponentText(this.getName());
   }

   @Override
   public boolean canCommandSenderUseCommand(int n, String string) {
      return n <= 2;
   }

   @Override
   public String getName() {
      return this.customName;
   }

   public abstract void writeCommandBlockData(ByteBuf byteBuf);

   @Override
   public void addChatMessage(IChatComponent iChatComponent) {
      if (this.trackOutput && this.getEntityWorld() != null && !this.getEntityWorld().isRemote) {
         this.lastOutput = new ChatComponentText("[" + timestampFormat.format(new Date()) + "] ").appendSibling(iChatComponent);
         this.updateCommand();
      }
   }

   public CommandBlockLogic() {
      this.customName = "@";
      this.resultStats = new CommandResultStats();
   }

   public void readDataFromNBT(NBTTagCompound nbtTagCompound) {
      this.commandStored = nbtTagCompound.getString("Command");
      this.successCount = nbtTagCompound.getInteger("SuccessCount");
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }

      if (nbtTagCompound.hasKey("TrackOutput", 1)) {
         this.trackOutput = nbtTagCompound.getBoolean("TrackOutput");
      }

      if (nbtTagCompound.hasKey("LastOutput", 8) && this.trackOutput) {
         this.lastOutput = IChatComponent.Serializer.jsonToComponent(nbtTagCompound.getString("LastOutput"));
      }

      this.resultStats.readStatsFromNBT(nbtTagCompound);
   }

   public void setLastOutput(IChatComponent iChatComponent) {
      this.lastOutput = iChatComponent;
   }

   public void setName(String string) {
      this.customName = string;
   }

   public void setCommand(String string) {
      this.commandStored = string;
      this.successCount = 0;
   }

   public boolean tryOpenEditCommandBlock(EntityPlayer entityPlayer) {
      if (!entityPlayer.capabilities.isCreativeMode()) {
         return false;
      } else {
         if (entityPlayer.getEntityWorld().isRemote) {
            entityPlayer.openEditCommandBlock(this);
         }

         return true;
      }
   }

   @Override
   public void setCommandStat(CommandResultStats.Type type, int n) {
      this.resultStats.setCommandStatScore(this, type, n);
   }

   public void setTrackOutput(boolean flag) {
      this.trackOutput = flag;
   }

   public int getSuccessCount() {
      return this.successCount;
   }

   public String getCommand() {
      return this.commandStored;
   }

   @Override
   public boolean sendCommandFeedback() {
      MinecraftServer server = MinecraftServer.getServer();
      return server == null || !server.isAnvilFileSet() || server.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
   }

   public void writeDataToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setString("Command", this.commandStored);
      nbtTagCompound.setInteger("SuccessCount", this.successCount);
      nbtTagCompound.setString("CustomName", this.customName);
      nbtTagCompound.setBoolean("TrackOutput", this.trackOutput);
      if (this.lastOutput != null && this.trackOutput) {
         nbtTagCompound.setString("LastOutput", IChatComponent.Serializer.componentToJson(this.lastOutput));
      }

      this.resultStats.writeStatsToNBT(nbtTagCompound);
   }

   public abstract void updateCommand();

   public abstract int getCommandBlockType();
}
