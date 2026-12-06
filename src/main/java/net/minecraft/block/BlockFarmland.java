package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFarmland extends Block {
   public static final PropertyInteger MOISTURE = PropertyInteger.create("moisture", 0, 7);

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(MOISTURE, n & 7);
   }

   @Override
   public void onFallenUpon(World world, BlockPos blockPos, Entity entity, float f) {
      if (entity instanceof EntityLivingBase) {
         if (!world.isRemote && world.rand.nextFloat() < f - 0.5F) {
            if (!(entity instanceof EntityPlayer) && !world.getGameRules().getBoolean("mobGriefing")) {
               return;
            }

            world.setBlockState(blockPos, Blocks.dirt.getDefaultState());
         }

         super.onFallenUpon(world, blockPos, entity, f);
      }
   }

   private boolean hasCrops(World world, BlockPos blockPos) {
      Block block = world.getBlockState(blockPos.up()).getBlock();
      return block instanceof BlockCrops || block instanceof BlockStem;
   }

   public BlockFarmland() {
      super(Material.ground);
      this.setDefaultState(this.blockState.getBaseState().withProperty(MOISTURE, 0));
      this.setTickRandomly(true);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
      this.setLightOpacity(255);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return new AxisAlignedBB(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      switch (enumFacing) {
         case UP:
            return true;
         case NORTH:
         case SOUTH:
         case WEST:
         case EAST:
            Block block = iBlockAccess.getBlockState(blockPos).getBlock();
            return !block.isOpaqueCube() && block != Blocks.farmland;
         default:
            return super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
      }
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Item.getItemFromBlock(Blocks.dirt);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      int n = (Integer)iBlockState.getValue(MOISTURE);
      if (!this.hasWater(world, blockPos) && !world.isRainingAt(blockPos.up())) {
         if (n > 0) {
            world.setBlockState(blockPos, iBlockState.withProperty(MOISTURE, n - 1), 2);
         } else if (!this.hasCrops(world, blockPos)) {
            world.setBlockState(blockPos, Blocks.dirt.getDefaultState());
         }
      } else if (n < 7) {
         world.setBlockState(blockPos, iBlockState.withProperty(MOISTURE, 7), 2);
      }
   }

   private boolean hasWater(World world, BlockPos blockPos) {
      for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(blockPos.add(-4, 0, -4), blockPos.add(4, 1, 4))) {
         if (world.getBlockState(mutableBlockPos).getBlock().getMaterial() == Material.water) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      super.onNeighborBlockChange(world, blockPos, iBlockState, block);
      if (world.getBlockState(blockPos.up()).getBlock().getMaterial().isSolid()) {
         world.setBlockState(blockPos, Blocks.dirt.getDefaultState());
      }
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, MOISTURE);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(MOISTURE);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Blocks.dirt.getItemDropped(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT), random, n);
   }
}
