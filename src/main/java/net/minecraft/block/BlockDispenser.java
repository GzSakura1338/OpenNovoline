package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.RegistryDefaulted;
import net.minecraft.world.World;

public class BlockDispenser extends BlockContainer {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", Predicates.alwaysTrue());
   public static final PropertyBool TRIGGERED = PropertyBool.create("triggered");
   public static final RegistryDefaulted<Item, IBehaviorDispenseItem> dispenseBehaviorRegistry = new RegistryDefaulted<>(new BehaviorDefaultDispenseItem());
   public Random rand = new Random();

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      TileEntity tileEntity = world.getTileEntity(blockPos);
      if (tileEntity instanceof TileEntityDispenser) {
         InventoryHelper.dropInventoryItems(world, blockPos, (TileEntityDispenser)tileEntity);
         world.updateComparatorOutputLevel(blockPos, this);
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
      if ((Boolean)iBlockState.getValue(TRIGGERED)) {
         n |= 8;
      }

      return n;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.onBlockAdded(world, blockPos, iBlockState);
      this.setDefaultDirection(world, blockPos, iBlockState);
   }

   public IBehaviorDispenseItem getBehavior(ItemStack itemStack) {
      return dispenseBehaviorRegistry.getObject(itemStack == null ? null : itemStack.getItem());
   }

   private void setDefaultDirection(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         boolean flag = world.getBlockState(blockPos.north()).getBlock().isFullBlock();
         boolean flag2 = world.getBlockState(blockPos.south()).getBlock().isFullBlock();
         if (enumFacing == EnumFacing.NORTH && flag && !flag2) {
            enumFacing = EnumFacing.SOUTH;
         } else if (enumFacing == EnumFacing.SOUTH && flag2 && !flag) {
            enumFacing = EnumFacing.NORTH;
         } else {
            boolean fullBlock = world.getBlockState(blockPos.west()).getBlock().isFullBlock();
            boolean flag4 = world.getBlockState(blockPos.east()).getBlock().isFullBlock();
            if (enumFacing == EnumFacing.WEST && fullBlock && !flag4) {
               enumFacing = EnumFacing.EAST;
            } else if (enumFacing == EnumFacing.EAST && flag4 && !fullBlock) {
               enumFacing = EnumFacing.WEST;
            }
         }

         world.setBlockState(blockPos, iBlockState.withProperty(FACING, enumFacing).withProperty(TRIGGERED, Boolean.FALSE), 2);
      }
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, TRIGGERED);
   }

   @Override
   public int tickRate(World world) {
      return 4;
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.getFront(n & 7)).withProperty(TRIGGERED, (n & 8) > 0);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!world.isRemote) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityDispenser) {
            entityPlayer.displayGUIChest((TileEntityDispenser)tileEntity);
            if (tileEntity instanceof TileEntityDropper) {
               entityPlayer.triggerAchievement(StatList.dropperInspectedStat);
            } else {
               entityPlayer.triggerAchievement(StatList.dispenserInspectedStat);
            }
         }
      }

      return true;
   }

   @Override
   public IBlockState getStateForEntityRender(IBlockState iBlockState) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.SOUTH);
   }

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      world.setBlockState(blockPos, iBlockState.withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)), 2);
      if (itemStack.hasDisplayName()) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityDispenser) {
            ((TileEntityDispenser)tileEntity).setCustomName(itemStack.getDisplayName());
         }
      }
   }

   public void dispense(World world, BlockPos blockPos) {
      BlockSourceImpl blockSourceImpl = new BlockSourceImpl(world, blockPos);
      TileEntityDispenser blockTileEntity = blockSourceImpl.getBlockTileEntity();
      if (blockTileEntity != null) {
         int dispenseSlot = blockTileEntity.getDispenseSlot();
         if (dispenseSlot < 0) {
            world.playAuxSFX(1001, blockPos, 0);
         } else {
            ItemStack itemStack = blockTileEntity.getStackInSlot(dispenseSlot);
            IBehaviorDispenseItem iBehaviorDispenseItem = this.getBehavior(itemStack);
            if (iBehaviorDispenseItem != IBehaviorDispenseItem.itemDispenseBehaviorProvider) {
               ItemStack itemStack2 = iBehaviorDispenseItem.dispense(blockSourceImpl, itemStack);
               blockTileEntity.setInventorySlotContents(dispenseSlot, itemStack2.stackSize <= 0 ? null : itemStack2);
            }
         }
      }
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      boolean flag = world.isBlockPowered(blockPos) || world.isBlockPowered(blockPos.up());
      boolean flag2 = (Boolean)iBlockState.getValue(TRIGGERED);
      if (flag && !flag2) {
         world.scheduleUpdate(blockPos, this, this.tickRate(world));
         world.setBlockState(blockPos, iBlockState.withProperty(TRIGGERED, Boolean.TRUE), 4);
      } else if (!flag && flag2) {
         world.setBlockState(blockPos, iBlockState.withProperty(TRIGGERED, Boolean.FALSE), 4);
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote) {
         this.dispense(world, blockPos);
      }
   }

   @Override
   public int getComparatorInputOverride(World world, BlockPos blockPos) {
      return Container.calcRedstone(world.getTileEntity(blockPos));
   }

   public BlockDispenser() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TRIGGERED, Boolean.FALSE));
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   public static IPosition getDispensePosition(IBlockSource iBlockSource) {
      EnumFacing enumFacing = EnumFacing.getFront(iBlockSource.getBlockMetadata() & 7);
      double d = iBlockSource.getX() + 0.7 * enumFacing.getFrontOffsetX();
      double d2 = iBlockSource.getY() + 0.7 * enumFacing.getFrontOffsetY();
      double d3 = iBlockSource.getZ() + 0.7 * enumFacing.getFrontOffsetZ();
      return new PositionImpl(d, d2, d3);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState().withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)).withProperty(TRIGGERED, Boolean.FALSE);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntityDispenser();
   }
}
