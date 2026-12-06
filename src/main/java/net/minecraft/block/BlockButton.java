package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockButton extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", Predicates.alwaysTrue());
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   private final boolean wooden;

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return iBlockState.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if ((Boolean)iBlockState.getValue(POWERED)) {
         this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   @Override
   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return !iBlockState.getValue(POWERED) ? 0 : (iBlockState.getValue(FACING) == enumFacing ? 15 : 0);
   }

   private void checkForArrows(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.updateBlockBounds(iBlockState);
      List list = world.getEntitiesWithinAABB(
         EntityArrow.class,
         new AxisAlignedBB(
            blockPos.getX() + this.minX,
            blockPos.getY() + this.minY,
            blockPos.getZ() + this.minZ,
            blockPos.getX() + this.maxX,
            blockPos.getY() + this.maxY,
            blockPos.getZ() + this.maxZ
         )
      );
      boolean flag = !list.isEmpty();
      boolean flag2 = (Boolean)iBlockState.getValue(POWERED);
      if (flag && !flag2) {
         world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.TRUE));
         this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
         world.markBlockRangeForRenderUpdate(blockPos, blockPos);
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
      }

      if (!flag && flag2) {
         world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.FALSE));
         this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
         world.markBlockRangeForRenderUpdate(blockPos, blockPos);
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
      }

      if (flag) {
         world.scheduleUpdate(blockPos, this, this.tickRate(world));
      }
   }

   @Override
   public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      EnumFacing enumFacing;
      switch (n & 7) {
         case 0:
            enumFacing = EnumFacing.DOWN;
            break;
         case 1:
            enumFacing = EnumFacing.EAST;
            break;
         case 2:
            enumFacing = EnumFacing.WEST;
            break;
         case 3:
            enumFacing = EnumFacing.SOUTH;
            break;
         case 4:
            enumFacing = EnumFacing.NORTH;
            break;
         case 5:
         default:
            enumFacing = EnumFacing.UP;
      }

      return this.getDefaultState().withProperty(FACING, enumFacing).withProperty(POWERED, (n & 8) > 0);
   }

   @Override
   public int tickRate(World world) {
      return this.wooden ? 30 : 20;
   }

   private void notifyNeighbors(World world, BlockPos blockPos, EnumFacing enumFacing) {
      world.notifyNeighborsOfStateChange(blockPos, this);
      world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing.getOpposite()), this);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!(Boolean)iBlockState.getValue(POWERED)) {
         world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.TRUE), 3);
         world.markBlockRangeForRenderUpdate(blockPos, blockPos);
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
         this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
         world.scheduleUpdate(blockPos, this, this.tickRate(world));
      }

      return true;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      byte b;
      switch ((EnumFacing)iBlockState.getValue(FACING)) {
         case EAST:
            b = 1;
            break;
         case WEST:
            b = 2;
            break;
         case SOUTH:
            b = 3;
            break;
         case NORTH:
            b = 4;
            break;
         case UP:
         default:
            b = 5;
            break;
         case DOWN:
            b = 0;
      }

      if ((Boolean)iBlockState.getValue(POWERED)) {
         b |= 8;
      }

      return b;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return canBePlacedOn(world, blockPos, enumFacing.getOpposite())
         ? this.getDefaultState().withProperty(FACING, enumFacing).withProperty(POWERED, Boolean.FALSE)
         : this.getDefaultState().withProperty(FACING, EnumFacing.DOWN).withProperty(POWERED, Boolean.FALSE);
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
      if (!world.isRemote && this.wooden && !(Boolean)iBlockState.getValue(POWERED)) {
         this.checkForArrows(world, blockPos, iBlockState);
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.3125F, 0.375F, 0.375F, 0.6875F, 0.625F, 0.625F);
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return canBePlacedOn(world, blockPos, enumFacing.getOpposite());
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (this.checkForDrop(world, blockPos, iBlockState) && !canBePlacedOn(world, blockPos, ((EnumFacing)iBlockState.getValue(FACING)).getOpposite())) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.updateBlockBounds(iBlockAccess.getBlockState(blockPos));
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, POWERED);
   }

   public BlockButton(boolean wooden) {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, Boolean.FALSE));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.wooden = wooden;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      for (EnumFacing enumFacing : EnumFacing.values()) {
         if (canBePlacedOn(world, blockPos, enumFacing)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote && (Boolean)iBlockState.getValue(POWERED)) {
         if (this.wooden) {
            this.checkForArrows(world, blockPos, iBlockState);
         } else {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.FALSE));
            this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
            world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
            world.markBlockRangeForRenderUpdate(blockPos, blockPos);
         }
      }
   }

   public static boolean canBePlacedOn(World world, BlockPos blockPos, EnumFacing enumFacing) {
      BlockPos blockPos2 = blockPos.offset(enumFacing);
      return enumFacing == EnumFacing.DOWN ? World.doesBlockHaveSolidTopSurface(world, blockPos2) : world.getBlockState(blockPos2).getBlock().isNormalCube();
   }

   private void updateBlockBounds(IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      boolean flag = (Boolean)iBlockState.getValue(POWERED);
      float f = (flag ? 1 : 2) / 16.0F;
      switch (enumFacing) {
         case EAST:
            this.setBlockBounds(0.0F, 0.375F, 0.3125F, f, 0.625F, 0.6875F);
            break;
         case WEST:
            this.setBlockBounds(1.0F - f, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
            break;
         case SOUTH:
            this.setBlockBounds(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, f);
            break;
         case NORTH:
            this.setBlockBounds(0.3125F, 0.375F, 1.0F - f, 0.6875F, 0.625F, 1.0F);
            break;
         case UP:
            this.setBlockBounds(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + f, 0.625F);
            break;
         case DOWN:
            this.setBlockBounds(0.3125F, 1.0F - f, 0.375F, 0.6875F, 1.0F, 0.625F);
      }
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   private boolean checkForDrop(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.canPlaceBlockAt(world, blockPos)) {
         return true;
      } else {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
         return false;
      }
   }
}
