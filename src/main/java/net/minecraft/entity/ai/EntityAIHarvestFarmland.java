package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIHarvestFarmland extends EntityAIMoveToBlock {
   private boolean needsFood;
   private int cropAction;
   private boolean hasFarmItem;
   private final EntityVillager theVillager;

   @Override
   public void startExecuting() {
      super.startExecuting();
   }

   public EntityAIHarvestFarmland(EntityVillager theEntity, double movementSpeed) {
      super(theEntity, movementSpeed, 16);
      this.theVillager = theEntity;
   }

   @Override
   public boolean shouldExecute() {
      if (this.runDelay <= 0) {
         if (!this.theVillager.worldObj.getGameRules().getBoolean("mobGriefing")) {
            return false;
         }

         this.cropAction = -1;
         this.hasFarmItem = this.theVillager.isFarmItemInInventory();
         this.needsFood = this.theVillager.needsFood();
      }

      return super.shouldExecute();
   }

   @Override
   public void updateTask() {
      super.updateTask();
      this.theVillager
         .getLookHelper()
         .setLookPosition(
            this.destinationBlock.getX() + 0.5,
            this.destinationBlock.getY() + 1,
            this.destinationBlock.getZ() + 0.5,
            10.0F,
            this.theVillager.getVerticalFaceSpeed()
         );
      if (this.getIsAboveDestination()) {
         World world = this.theVillager.worldObj;
         BlockPos blockPos = this.destinationBlock.up();
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if (this.cropAction == 0 && block instanceof BlockCrops && (Integer)iBlockState.getValue(BlockCrops.AGE) == 7) {
            world.destroyBlock(blockPos, true);
         } else if (this.cropAction == 1 && block == Blocks.air) {
            InventoryBasic villagerInventory = this.theVillager.getVillagerInventory();

            for (int i = 0; i < villagerInventory.getSizeInventory(); i++) {
               ItemStack itemStack = villagerInventory.getStackInSlot(i);
               boolean flag = false;
               if (itemStack != null) {
                  if (itemStack.getItem() == Items.wheat_seeds) {
                     world.setBlockState(blockPos, Blocks.wheat.getDefaultState(), 3);
                     flag = true;
                  } else if (itemStack.getItem() == Items.potato) {
                     world.setBlockState(blockPos, Blocks.potatoes.getDefaultState(), 3);
                     flag = true;
                  } else if (itemStack.getItem() == Items.carrot) {
                     world.setBlockState(blockPos, Blocks.carrots.getDefaultState(), 3);
                     flag = true;
                  }
               }

               if (flag) {
                  itemStack.stackSize--;
                  if (itemStack.stackSize <= 0) {
                     villagerInventory.setInventorySlotContents(i, (ItemStack)null);
                  }
                  break;
               }
            }
         }

         this.cropAction = -1;
         this.runDelay = 10;
      }
   }

   @Override
   public boolean shouldMoveTo(World world, BlockPos blockPos) {
      Block block = world.getBlockState(blockPos).getBlock();
      if (block == Blocks.farmland) {
         blockPos = blockPos.up();
         IBlockState iBlockState = world.getBlockState(blockPos);
         block = iBlockState.getBlock();
         if (block instanceof BlockCrops && (Integer)iBlockState.getValue(BlockCrops.AGE) == 7 && this.needsFood && (this.cropAction == 0 || this.cropAction < 0)) {
            this.cropAction = 0;
            return true;
         }

         if (block == Blocks.air && this.hasFarmItem && (this.cropAction == 1 || this.cropAction < 0)) {
            this.cropAction = 1;
            return true;
         }
      }

      return false;
   }

   @Override
   public void resetTask() {
      super.resetTask();
   }

   @Override
   public boolean continueExecuting() {
      return this.cropAction >= 0 && super.continueExecuting();
   }
}
