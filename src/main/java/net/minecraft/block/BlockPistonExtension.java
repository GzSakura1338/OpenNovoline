package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonExtension extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", Predicates.alwaysTrue());
   public static final PropertyEnum<BlockPistonExtension.EnumPistonType> TYPE = PropertyEnum.create(
      "type", BlockPistonExtension.EnumPistonType.class, Predicates.alwaysTrue()
   );
   public static final PropertyBool SHORT = PropertyBool.create("short");

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(FACING, getFacing(n))
         .withProperty(TYPE, (n & 8) > 0 ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, TYPE, SHORT);
   }

   public BlockPistonExtension() {
      super(Material.piston);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(TYPE, BlockPistonExtension.EnumPistonType.DEFAULT)
            .withProperty(SHORT, Boolean.FALSE)
      );
      this.setStepSound(Block.soundTypePiston);
      this.setHardness(0.5F);
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return true;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos).getValue(TYPE) == BlockPistonExtension.EnumPistonType.STICKY
         ? Item.getItemFromBlock(Blocks.sticky_piston)
         : Item.getItemFromBlock(Blocks.piston);
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      this.applyHeadBounds(iBlockState);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.applyCoreBounds(iBlockState);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   private void applyCoreBounds(IBlockState iBlockState) {
      switch ((EnumFacing)iBlockState.getValue(FACING)) {
         case DOWN:
            this.setBlockBounds(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
            break;
         case UP:
            this.setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
            break;
         case NORTH:
            this.setBlockBounds(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
            break;
         case SOUTH:
            this.setBlockBounds(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
            break;
         case WEST:
            this.setBlockBounds(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
            break;
         case EAST:
            this.setBlockBounds(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
      }
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      if (entityPlayer.capabilities.isCreativeMode()) {
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         if (enumFacing != null) {
            BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == Blocks.piston || block == Blocks.sticky_piston) {
               world.setBlockToAir(blockPos2);
            }
         }
      }

      super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.breakBlock(world, blockPos, iBlockState);
      EnumFacing opposite = ((EnumFacing)iBlockState.getValue(FACING)).getOpposite();
      blockPos = blockPos.offset(opposite);
      IBlockState iBlockState2 = world.getBlockState(blockPos);
      if ((iBlockState2.getBlock() == Blocks.piston || iBlockState2.getBlock() == Blocks.sticky_piston) && (Boolean)iBlockState2.getValue(BlockPistonBase.EXTENDED)) {
         iBlockState2.getBlock().dropBlockAsItem(world, blockPos, iBlockState2, 0);
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return false;
   }

   public static EnumFacing getFacing(int n) {
      int n2 = n & 7;
      return n2 > 5 ? null : EnumFacing.getFront(n2);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.applyHeadBounds(iBlockAccess.getBlockState(blockPos));
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
      IBlockState iBlockState2 = world.getBlockState(blockPos2);
      if (iBlockState2.getBlock() != Blocks.piston && iBlockState2.getBlock() != Blocks.sticky_piston) {
         world.setBlockToAir(blockPos);
      } else {
         iBlockState2.getBlock().onNeighborBlockChange(world, blockPos2, iBlockState2, block);
      }
   }

   public void applyHeadBounds(IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      if (enumFacing != null) {
         switch (enumFacing) {
            case DOWN:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
               break;
            case UP:
               this.setBlockBounds(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
               break;
            case NORTH:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
               break;
            case SOUTH:
               this.setBlockBounds(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
               break;
            case WEST:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
               break;
            case EAST:
               this.setBlockBounds(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
      if (iBlockState.getValue(TYPE) == BlockPistonExtension.EnumPistonType.STICKY) {
         n |= 8;
      }

      return n;
   }

   public static enum EnumPistonType implements IStringSerializable {
      DEFAULT("normal"),
      STICKY("sticky");

      private final String VARIANT;

      private EnumPistonType(String VARIANT) {
         this.VARIANT = VARIANT;
      }

      public String toString() {
         return this.VARIANT;
      }

      @Override
      public String getName() {
         return this.VARIANT;
      }
   }
}
