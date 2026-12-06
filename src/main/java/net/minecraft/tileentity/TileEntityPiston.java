package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityPiston extends TileEntity implements ITickable {
   private EnumFacing pistonFacing;
   private boolean extending;
   private float progress;
   private boolean shouldHeadBeRendered;
   private IBlockState pistonState;
   private float lastProgress;
   private List<Entity> entitiesToMove = Lists.<Entity>newArrayList();

   public IBlockState getPistonState() {
      return this.pistonState;
   }

   public void clearPistonTileEntity() {
      if (this.lastProgress < 1.0F && this.worldObj != null) {
         this.lastProgress = this.progress = 1.0F;
         this.worldObj.removeTileEntity(this.pos);
         this.invalidate();
         if (this.worldObj.getBlockState(this.pos).getBlock() == Blocks.piston_extension) {
            this.worldObj.setBlockState(this.pos, this.pistonState, 3);
            this.worldObj.notifyBlockOfStateChange(this.pos, this.pistonState.getBlock());
         }
      }
   }

   public float getOffsetY(float f) {
      return this.extending
         ? (this.getProgress(f) - 1.0F) * this.pistonFacing.getFrontOffsetY()
         : (1.0F - this.getProgress(f)) * this.pistonFacing.getFrontOffsetY();
   }

   public float getOffsetZ(float f) {
      return this.extending
         ? (this.getProgress(f) - 1.0F) * this.pistonFacing.getFrontOffsetZ()
         : (1.0F - this.getProgress(f)) * this.pistonFacing.getFrontOffsetZ();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.pistonState = Block.getBlockById(nbtTagCompound.getInteger("blockId")).getStateFromMeta(nbtTagCompound.getInteger("blockData"));
      this.pistonFacing = EnumFacing.getFront(nbtTagCompound.getInteger("facing"));
      this.lastProgress = this.progress = nbtTagCompound.getFloat("progress");
      this.extending = nbtTagCompound.getBoolean("extending");
   }

   public boolean isExtending() {
      return this.extending;
   }

   @Override
   public int getBlockMetadata() {
      return 0;
   }

   public boolean shouldPistonHeadBeRendered() {
      return this.shouldHeadBeRendered;
   }

   public TileEntityPiston() {
   }

   public float getOffsetX(float f) {
      return this.extending
         ? (this.getProgress(f) - 1.0F) * this.pistonFacing.getFrontOffsetX()
         : (1.0F - this.getProgress(f)) * this.pistonFacing.getFrontOffsetX();
   }

   public float getProgress(float f) {
      if (f > 1.0F) {
         f = 1.0F;
      }

      return this.lastProgress + (this.progress - this.lastProgress) * f;
   }

   public EnumFacing getFacing() {
      return this.pistonFacing;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("blockId", Block.getIdFromBlock(this.pistonState.getBlock()));
      nbtTagCompound.setInteger("blockData", this.pistonState.getBlock().getMetaFromState(this.pistonState));
      nbtTagCompound.setInteger("facing", this.pistonFacing.getIndex());
      nbtTagCompound.setFloat("progress", this.lastProgress);
      nbtTagCompound.setBoolean("extending", this.extending);
   }

   private void launchWithSlimeBlock(float f, float f2) {
      if (this.extending) {
         f = 1.0F - f;
      } else {
         f--;
      }

      AxisAlignedBB axisAlignedBB = Blocks.piston_extension.getBoundingBox(this.worldObj, this.pos, this.pistonState, f, this.pistonFacing);
      if (axisAlignedBB != null) {
         List list = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)null, axisAlignedBB);
         if (!list.isEmpty()) {
            this.entitiesToMove.addAll(list);

            for (Entity entity : this.entitiesToMove) {
               if (this.pistonState.getBlock() == Blocks.slime_block && this.extending) {
                  switch (this.pistonFacing.getAxis()) {
                     case X:
                        entity.motionX = this.pistonFacing.getFrontOffsetX();
                        break;
                     case Y:
                        entity.motionY = this.pistonFacing.getFrontOffsetY();
                        break;
                     case Z:
                        entity.motionZ = this.pistonFacing.getFrontOffsetZ();
                  }
               } else {
                  entity.moveEntity(
                     f2 * this.pistonFacing.getFrontOffsetX(), f2 * this.pistonFacing.getFrontOffsetY(), f2 * this.pistonFacing.getFrontOffsetZ()
                  );
               }
            }

            this.entitiesToMove.clear();
         }
      }
   }

   public TileEntityPiston(IBlockState pistonState, EnumFacing pistonFacing, boolean extending, boolean shouldHeadBeRendered) {
      this.pistonState = pistonState;
      this.pistonFacing = pistonFacing;
      this.extending = extending;
      this.shouldHeadBeRendered = shouldHeadBeRendered;
   }

   @Override
   public void update() {
      this.lastProgress = this.progress;
      if (this.lastProgress >= 1.0F) {
         this.launchWithSlimeBlock(1.0F, 0.25F);
         this.worldObj.removeTileEntity(this.pos);
         this.invalidate();
         if (this.worldObj.getBlockState(this.pos).getBlock() == Blocks.piston_extension) {
            this.worldObj.setBlockState(this.pos, this.pistonState, 3);
            this.worldObj.notifyBlockOfStateChange(this.pos, this.pistonState.getBlock());
         }
      } else {
         this.progress += 0.5F;
         if (this.progress >= 1.0F) {
            this.progress = 1.0F;
         }

         if (this.extending) {
            this.launchWithSlimeBlock(this.progress, this.progress - this.lastProgress + 0.0625F);
         }
      }
   }
}
