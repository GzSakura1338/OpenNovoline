package net.minecraft.entity;

import wtf.novoline.utils.Vec3d;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class EntityMinecartCommandBlock extends EntityMinecart {
   private final CommandBlockLogic commandBlockLogic = new CommandBlockLogic() {
      @Override
      public BlockPos getPosition() {
         return new BlockPos(EntityMinecartCommandBlock.this.posX, EntityMinecartCommandBlock.this.posY + 0.5, EntityMinecartCommandBlock.this.posZ);
      }

      @Override
      public Vec3d getPositionVector() {
         return new Vec3d(EntityMinecartCommandBlock.this.posX, EntityMinecartCommandBlock.this.posY, EntityMinecartCommandBlock.this.posZ);
      }

      @Override
      public int getCommandBlockType() {
         return 1;
      }

      @Override
      public void updateCommand() {
         EntityMinecartCommandBlock.this.getDataWatcher().updateObject(23, this.getCommand());
         EntityMinecartCommandBlock.this.getDataWatcher().updateObject(24, IChatComponent.Serializer.componentToJson(this.getLastOutput()));
      }

      @Override
      public void writeCommandBlockData(ByteBuf byteBuf) {
         byteBuf.writeInt(EntityMinecartCommandBlock.this.getEntityId());
      }

      @Override
      public World getEntityWorld() {
         return EntityMinecartCommandBlock.this.worldObj;
      }

      @Override
      public Entity getCommandSenderEntity() {
         return EntityMinecartCommandBlock.this;
      }
   };
   private int activatorRailCooldown = 0;

   @Override
   public boolean interactFirst(EntityPlayer entityPlayer) {
      this.commandBlockLogic.tryOpenEditCommandBlock(entityPlayer);
      return false;
   }

   @Override
   public void onDataWatcherUpdate(int n) {
      super.onDataWatcherUpdate(n);
      if (n == 24) {
         try {
            this.commandBlockLogic.setLastOutput(IChatComponent.Serializer.jsonToComponent(this.getDataWatcher().getWatchableObjectString(24)));
         } catch (Throwable throwable) {
         }
      } else if (n == 23) {
         this.commandBlockLogic.setCommand(this.getDataWatcher().getWatchableObjectString(23));
      }
   }

   public EntityMinecartCommandBlock(World world) {
      super(world);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      this.commandBlockLogic.writeDataToNBT(nbtTagCompound);
   }

   @Override
   public void onActivatorRailPass(int n, int n2, int n3, boolean flag) {
      if (flag && this.ticksExisted - this.activatorRailCooldown >= 4) {
         this.getCommandBlockLogic().trigger(this.worldObj);
         this.activatorRailCooldown = this.ticksExisted;
      }
   }

   @Override
   public EntityMinecart.EnumMinecartType getMinecartType() {
      return EntityMinecart.EnumMinecartType.COMMAND_BLOCK;
   }

   @Override
   public IBlockState getDefaultDisplayTile() {
      return Blocks.command_block.getDefaultState();
   }

   public EntityMinecartCommandBlock(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(23, "");
      this.getDataWatcher().addObject(24, "");
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.commandBlockLogic.readDataFromNBT(nbtTagCompound);
      this.getDataWatcher().updateObject(23, this.getCommandBlockLogic().getCommand());
      this.getDataWatcher().updateObject(24, IChatComponent.Serializer.componentToJson(this.getCommandBlockLogic().getLastOutput()));
   }

   public CommandBlockLogic getCommandBlockLogic() {
      return this.commandBlockLogic;
   }
}
