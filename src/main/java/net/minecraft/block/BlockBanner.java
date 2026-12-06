package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockBanner extends BlockContainer {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
   public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);

   public BlockBanner() {
      super(Material.wood);
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public boolean canSpawnInBlock() {
      return true;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.banner;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntityBanner();
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      TileEntity tileEntity = world.getTileEntity(blockPos);
      if (tileEntity instanceof TileEntityBanner) {
         ItemStack itemStack = new ItemStack(Items.banner, 1, ((TileEntityBanner)tileEntity).getBaseColor());
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         tileEntity.writeToNBT(nbtTagCompound);
         nbtTagCompound.removeTag("x");
         nbtTagCompound.removeTag("y");
         nbtTagCompound.removeTag("z");
         nbtTagCompound.removeTag("id");
         itemStack.setTagInfo("BlockEntityTag", nbtTagCompound);
         Block.spawnAsEntity(world, blockPos, itemStack);
      } else {
         super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, n);
      }
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.banner;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return !this.hasInvalidNeighbor(world, blockPos) && super.canPlaceBlockAt(world, blockPos);
   }

   @Override
   public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
      if (tileEntity instanceof TileEntityBanner) {
         TileEntityBanner tileEntityBanner = (TileEntityBanner)tileEntity;
         ItemStack itemStack = new ItemStack(Items.banner, 1, ((TileEntityBanner)tileEntity).getBaseColor());
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         TileEntityBanner.setBaseColorAndPatterns(nbtTagCompound, tileEntityBanner.getBaseColor(), tileEntityBanner.getPatterns());
         itemStack.setTagInfo("BlockEntityTag", nbtTagCompound);
         Block.spawnAsEntity(world, blockPos, itemStack);
      } else {
         super.harvestBlock(world, entityPlayer, blockPos, iBlockState, null);
      }
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.banner.white.name");
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return true;
   }

   public static class BlockBannerHanging extends BlockBanner {
      @Override
      public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
         EnumFacing enumFacing = iBlockState.getValue(BlockBanner.FACING);
         if (!world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock().getMaterial().isSolid()) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
         }

         super.onNeighborBlockChange(world, blockPos, iBlockState, block);
      }

      @Override
      public IBlockState getStateFromMeta(int n) {
         EnumFacing enumFacing = EnumFacing.getFront(n);
         if (enumFacing.getAxis() == EnumFacing.Axis.Y) {
            enumFacing = EnumFacing.NORTH;
         }

         return this.getDefaultState().withProperty(BlockBanner.FACING, enumFacing);
      }

      @Override
      public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
         EnumFacing enumFacing = iBlockAccess.getBlockState(blockPos).getValue(BlockBanner.FACING);
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         switch (enumFacing) {
            case NORTH:
            default:
               this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 0.78125F, 1.0F);
               break;
            case SOUTH:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.78125F, 0.125F);
               break;
            case WEST:
               this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 0.78125F, 1.0F);
               break;
            case EAST:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 0.78125F, 1.0F);
         }
      }

      @Override
      public int getMetaFromState(IBlockState iBlockState) {
         return ((EnumFacing)iBlockState.getValue(BlockBanner.FACING)).getIndex();
      }

      @Override
      public BlockState createBlockState() {
         return new BlockState(this, BlockBanner.FACING);
      }

      public BlockBannerHanging() {
         this.setDefaultState(this.blockState.getBaseState().withProperty(BlockBanner.FACING, EnumFacing.NORTH));
      }
   }

   public static class BlockBannerStanding extends BlockBanner {
      public BlockBannerStanding() {
         this.setDefaultState(this.blockState.getBaseState().withProperty(BlockBanner.ROTATION, 0));
      }

      @Override
      public int getMetaFromState(IBlockState iBlockState) {
         return (Integer)iBlockState.getValue(BlockBanner.ROTATION);
      }

      @Override
      public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
         if (!world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid()) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
         }

         super.onNeighborBlockChange(world, blockPos, iBlockState, block);
      }

      @Override
      public IBlockState getStateFromMeta(int n) {
         return this.getDefaultState().withProperty(BlockBanner.ROTATION, n);
      }

      @Override
      public BlockState createBlockState() {
         return new BlockState(this, BlockBanner.ROTATION);
      }
   }
}
