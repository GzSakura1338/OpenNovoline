package net.minecraft.tileentity;

import wtf.novoline.utils.Vec3d;
import com.google.gson.JsonParseException;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class TileEntitySign extends TileEntity {
   public int lineBeingEdited;
   private boolean isEditable;
   private EntityPlayer player;
   private final CommandResultStats stats;
   public final IChatComponent[] signText = new IChatComponent[]{
      new ChatComponentText(""), new ChatComponentText(""), new ChatComponentText(""), new ChatComponentText("")
   };

   @Override
   public boolean onlyOpsCanSetNbt() {
      return true;
   }

   public void setEditable(boolean flag) {
      this.isEditable = flag;
      if (!flag) {
         this.player = null;
      }
   }

   public CommandResultStats getStats() {
      return this.stats;
   }

   public EntityPlayer getPlayer() {
      return this.player;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.isEditable = false;
      super.readFromNBT(nbtTagCompound);
      ICommandSender iCommandSender = new ICommandSender() {
         @Override
         public boolean sendCommandFeedback() {
            return false;
         }

         @Override
         public World getEntityWorld() {
            return TileEntitySign.this.worldObj;
         }

         @Override
         public IChatComponent getDisplayName() {
            return new ChatComponentText(this.getName());
         }

         @Override
         public BlockPos getPosition() {
            return TileEntitySign.this.pos;
         }

         @Override
         public Entity getCommandSenderEntity() {
            return null;
         }

         @Override
         public void setCommandStat(CommandResultStats.Type type, int n) {
         }

         @Override
         public void addChatMessage(IChatComponent iChatComponent) {
         }

         @Override
         public String getName() {
            return "Sign";
         }

         @Override
         public boolean canCommandSenderUseCommand(int n2, String string) {
            return true;
         }

         @Override
         public Vec3d getPositionVector() {
            return new Vec3d(TileEntitySign.this.pos.getX() + 0.5, TileEntitySign.this.pos.getY() + 0.5, TileEntitySign.this.pos.getZ() + 0.5);
         }
      };

      for (int i = 0; i < 4; i++) {
         String string2 = nbtTagCompound.getString("Text" + (i + 1));

         try {
            IChatComponent iChatComponent2 = IChatComponent.Serializer.jsonToComponent(string2);

            try {
               this.signText[i] = ChatComponentProcessor.processComponent(iCommandSender, iChatComponent2, (Entity)null);
            } catch (CommandException commandException) {
               this.signText[i] = iChatComponent2;
            }
         } catch (JsonParseException jsonParseException) {
            this.signText[i] = new ChatComponentText(string2);
         }
      }

      this.stats.readStatsFromNBT(nbtTagCompound);
   }

   public TileEntitySign() {
      this.lineBeingEdited = -1;
      this.isEditable = true;
      this.stats = new CommandResultStats();
   }

   public boolean executeCommand(final EntityPlayer entityPlayer) {
      ICommandSender iCommandSender = new ICommandSender() {
         @Override
         public Vec3d getPositionVector() {
            return new Vec3d(TileEntitySign.this.pos.getX() + 0.5, TileEntitySign.this.pos.getY() + 0.5, TileEntitySign.this.pos.getZ() + 0.5);
         }

         @Override
         public IChatComponent getDisplayName() {
            return entityPlayer.getDisplayName();
         }

         @Override
         public boolean canCommandSenderUseCommand(int n, String string) {
            return n <= 2;
         }

         @Override
         public BlockPos getPosition() {
            return TileEntitySign.this.pos;
         }

         @Override
         public boolean sendCommandFeedback() {
            return false;
         }

         @Override
         public void setCommandStat(CommandResultStats.Type type, int n2) {
            TileEntitySign.statsOf(TileEntitySign.this).setCommandStatScore(this, type, n2);
         }

         @Override
         public void addChatMessage(IChatComponent iChatComponent) {
         }

         @Override
         public World getEntityWorld() {
            return entityPlayer.getEntityWorld();
         }

         @Override
         public Entity getCommandSenderEntity() {
            return entityPlayer;
         }

         @Override
         public String getName() {
            return entityPlayer.getName();
         }
      };

      for (IChatComponent iChatComponent2 : this.signText) {
         ChatStyle chatStyle = iChatComponent2 == null ? null : iChatComponent2.getChatStyle();
         if (chatStyle != null && chatStyle.getChatClickEvent() != null) {
            ClickEvent chatClickEvent = chatStyle.getChatClickEvent();
            if (chatClickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
               MinecraftServer.getServer().getCommandManager().executeCommand(iCommandSender, chatClickEvent.getValue());
            }
         }
      }

      return true;
   }

   public static CommandResultStats statsOf(TileEntitySign tileEntitySign) {
      return tileEntitySign.stats;
   }

   public boolean getIsEditable() {
      return this.isEditable;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);

      for (int i = 0; i < 4; i++) {
         String string = IChatComponent.Serializer.componentToJson(this.signText[i]);
         nbtTagCompound.setString("Text" + (i + 1), string);
      }

      this.stats.writeStatsToNBT(nbtTagCompound);
   }

   @Override
   public Packet getDescriptionPacket() {
      IChatComponent[] iChatComponentArray = new IChatComponent[4];
      System.arraycopy(this.signText, 0, iChatComponentArray, 0, 4);
      return new S33PacketUpdateSign(this.worldObj, this.pos, iChatComponentArray);
   }

   public void setPlayer(EntityPlayer entityPlayer) {
      this.player = entityPlayer;
   }
}
