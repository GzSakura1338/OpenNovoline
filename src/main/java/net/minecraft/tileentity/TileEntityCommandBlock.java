package net.minecraft.tileentity;

import wtf.novoline.utils.Vec3d;
import io.netty.buffer.ByteBuf;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class TileEntityCommandBlock extends TileEntity {
   private final CommandBlockLogic commandBlockLogic = new CommandBlockLogic() {
      @Override
      public void writeCommandBlockData(ByteBuf byteBuf) {
         byteBuf.writeInt(TileEntityCommandBlock.this.pos.getX());
         byteBuf.writeInt(TileEntityCommandBlock.this.pos.getY());
         byteBuf.writeInt(TileEntityCommandBlock.this.pos.getZ());
      }

      @Override
      public int getCommandBlockType() {
         return 0;
      }

      @Override
      public BlockPos getPosition() {
         return TileEntityCommandBlock.this.pos;
      }

      @Override
      public void setCommand(String string) {
         super.setCommand(string);
         TileEntityCommandBlock.this.markDirty();
      }

      @Override
      public Vec3d getPositionVector() {
         return new Vec3d(
            TileEntityCommandBlock.this.pos.getX() + 0.5, TileEntityCommandBlock.this.pos.getY() + 0.5, TileEntityCommandBlock.this.pos.getZ() + 0.5
         );
      }

      @Override
      public Entity getCommandSenderEntity() {
         return null;
      }

      @Override
      public void updateCommand() {
         TileEntityCommandBlock.this.getWorld().markBlockForUpdate(TileEntityCommandBlock.this.pos);
      }

      @Override
      public World getEntityWorld() {
         return TileEntityCommandBlock.this.getWorld();
      }
   };

   public CommandBlockLogic getCommandBlockLogic() {
      return this.commandBlockLogic;
   }

   public CommandResultStats getCommandResultStats() {
      return this.commandBlockLogic.getCommandResultStats();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.commandBlockLogic.readDataFromNBT(nbtTagCompound);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      this.commandBlockLogic.writeDataToNBT(nbtTagCompound);
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      this.writeToNBT(nbtTagCompound);
      return new S35PacketUpdateTileEntity(this.pos, 2, nbtTagCompound);
   }

   @Override
   public boolean onlyOpsCanSetNbt() {
      return true;
   }
}
