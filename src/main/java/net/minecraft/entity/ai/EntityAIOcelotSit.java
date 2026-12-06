package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIOcelotSit extends EntityAIMoveToBlock {
   private final EntityOcelot ocelot;

   @Override
   public void updateTask() {
      super.updateTask();
      this.ocelot.getAISit().setSitting(false);
      if (!this.getIsAboveDestination()) {
         this.ocelot.setSitting(false);
      } else if (!this.ocelot.isSitting()) {
         this.ocelot.setSitting(true);
      }
   }

   public EntityAIOcelotSit(EntityOcelot theEntity, double movementSpeed) {
      super(theEntity, movementSpeed, 8);
      this.ocelot = theEntity;
   }

   @Override
   public void resetTask() {
      super.resetTask();
      this.ocelot.setSitting(false);
   }

   @Override
   public boolean shouldExecute() {
      return this.ocelot.isTamed() && !this.ocelot.isSitting() && super.shouldExecute();
   }

   @Override
   public boolean continueExecuting() {
      return super.continueExecuting();
   }

   @Override
   public void startExecuting() {
      super.startExecuting();
      this.ocelot.getAISit().setSitting(false);
   }

   @Override
   public boolean shouldMoveTo(World world, BlockPos blockPos) {
      if (!world.isAirBlock(blockPos.up())) {
         return false;
      } else {
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if (block == Blocks.chest) {
            TileEntity tileEntity = world.getTileEntity(blockPos);
            return tileEntity instanceof TileEntityChest && ((TileEntityChest)tileEntity).numPlayersUsing < 1;
         } else {
            return block == Blocks.lit_furnace ? true : block == Blocks.bed && iBlockState.getValue(BlockBed.PART) != BlockBed.EnumPartType.HEAD;
         }
      }
   }
}
