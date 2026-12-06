package net.minecraft.item;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemMinecart extends Item {
   private static final IBehaviorDispenseItem dispenserMinecartBehavior = new BehaviorDefaultDispenseItem() {
      private final BehaviorDefaultDispenseItem behaviourDefaultDispenseItem = new BehaviorDefaultDispenseItem();

      @Override
      public void playDispenseSound(IBlockSource iBlockSource) {
         iBlockSource.getWorld().playAuxSFX(1000, iBlockSource.getBlockPos(), 0);
      }

      @Override
      public ItemStack dispenseStack(IBlockSource iBlockSource2, ItemStack itemStack) {
         EnumFacing enumFacing = EnumFacing.getFront(iBlockSource2.getBlockMetadata() & 7);
         World world = iBlockSource2.getWorld();
         double d = iBlockSource2.getX() + enumFacing.getFrontOffsetX() * 1.125;
         double d2 = Math.floor(iBlockSource2.getY()) + enumFacing.getFrontOffsetY();
         double d3 = iBlockSource2.getZ() + enumFacing.getFrontOffsetZ() * 1.125;
         BlockPos blockPos = iBlockSource2.getBlockPos().offset(enumFacing);
         IBlockState iBlockState = world.getBlockState(blockPos);
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getBlock() instanceof BlockRailBase
            ? iBlockState.getValue(((BlockRailBase)iBlockState.getBlock()).getShapeProperty())
            : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         double d4;
         if (BlockRailBase.isRailBlock(iBlockState)) {
            if (enumRailDirection.isAscending()) {
               d4 = 0.6;
            } else {
               d4 = 0.1;
            }
         } else {
            if (iBlockState.getBlock().getMaterial() != Material.air || !BlockRailBase.isRailBlock(world.getBlockState(blockPos.down()))) {
               return this.behaviourDefaultDispenseItem.dispense(iBlockSource2, itemStack);
            }

            IBlockState iBlockState2 = world.getBlockState(blockPos.down());
            BlockRailBase.EnumRailDirection enumRailDirection2 = iBlockState2.getBlock() instanceof BlockRailBase
               ? iBlockState2.getValue(((BlockRailBase)iBlockState2.getBlock()).getShapeProperty())
               : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
            if (enumFacing != EnumFacing.DOWN && enumRailDirection2.isAscending()) {
               d4 = -0.4;
            } else {
               d4 = -0.9;
            }
         }

         EntityMinecart entityMinecart = EntityMinecart.getMinecart(world, d, d2 + d4, d3, ItemMinecart.minecartTypeOf((ItemMinecart)itemStack.getItem()));
         if (itemStack.hasDisplayName()) {
            entityMinecart.setCustomNameTag(itemStack.getDisplayName());
         }

         world.spawnEntityInWorld(entityMinecart);
         itemStack.splitStack(1);
         return itemStack;
      }
   };
   private final EntityMinecart.EnumMinecartType minecartType;

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (BlockRailBase.isRailBlock(iBlockState)) {
         if (!world.isRemote) {
            BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getBlock() instanceof BlockRailBase
               ? iBlockState.getValue(((BlockRailBase)iBlockState.getBlock()).getShapeProperty())
               : BlockRailBase.EnumRailDirection.NORTH_SOUTH;
            double d = 0.0;
            if (enumRailDirection.isAscending()) {
               d = 0.5;
            }

            EntityMinecart entityMinecart = EntityMinecart.getMinecart(world, blockPos.getX() + 0.5, blockPos.getY() + 0.0625 + d, blockPos.getZ() + 0.5, this.minecartType);
            if (itemStack.hasDisplayName()) {
               entityMinecart.setCustomNameTag(itemStack.getDisplayName());
            }

            world.spawnEntityInWorld(entityMinecart);
         }

         itemStack.stackSize--;
         return true;
      } else {
         return false;
      }
   }

   public static EntityMinecart.EnumMinecartType minecartTypeOf(ItemMinecart itemMinecart) {
      return itemMinecart.minecartType;
   }

   public ItemMinecart(EntityMinecart.EnumMinecartType minecartType) {
      this.maxStackSize = 1;
      this.minecartType = minecartType;
      this.setCreativeTab(CreativeTabs.tabTransport);
      BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserMinecartBehavior);
   }
}
