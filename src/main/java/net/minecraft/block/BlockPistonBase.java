package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockPistonStructureHelper;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonBase extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", Predicates.alwaysTrue());
   public static final PropertyBool EXTENDED = PropertyBool.create("extended");
   private final boolean isSticky;

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      world.setBlockState(blockPos, iBlockState.withProperty(FACING, getFacingFromEntity(world, blockPos, entityLivingBase)), 2);
      if (!world.isRemote) {
         this.checkForMove(world, blockPos, iBlockState);
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
      if ((Boolean)iBlockState.getValue(EXTENDED)) {
         n |= 8;
      }

      return n;
   }

   private boolean doMove(World world, BlockPos blockPos, EnumFacing enumFacing, boolean flag) {
      if (!flag) {
         world.setBlockToAir(blockPos.offset(enumFacing));
      }

      BlockPistonStructureHelper blockPistonStructureHelper = new BlockPistonStructureHelper(world, blockPos, enumFacing, flag);
      List blocksToMove = blockPistonStructureHelper.getBlocksToMove();
      List blocksToDestroy = blockPistonStructureHelper.getBlocksToDestroy();
      if (!blockPistonStructureHelper.canMove()) {
         return false;
      } else {
         int n = blocksToMove.size() + blocksToDestroy.size();
         Block[] blockArray = new Block[n];
         EnumFacing enumFacing2 = flag ? enumFacing : enumFacing.getOpposite();

         for (int i = blocksToDestroy.size() - 1; i >= 0; i--) {
            BlockPos blockPos2 = (BlockPos)blocksToDestroy.get(i);
            Block block = world.getBlockState(blockPos2).getBlock();
            block.dropBlockAsItem(world, blockPos2, world.getBlockState(blockPos2), 0);
            world.setBlockToAir(blockPos2);
            blockArray[--n] = block;
         }

         for (int j = blocksToMove.size() - 1; j >= 0; j--) {
            BlockPos blockPos3 = (BlockPos)blocksToMove.get(j);
            IBlockState iBlockState = world.getBlockState(blockPos3);
            Block block2 = iBlockState.getBlock();
            block2.getMetaFromState(iBlockState);
            world.setBlockToAir(blockPos3);
            blockPos3 = blockPos3.offset(enumFacing2);
            world.setBlockState(blockPos3, Blocks.piston_extension.getDefaultState().withProperty(FACING, enumFacing), 4);
            world.setTileEntity(blockPos3, BlockPistonMoving.newTileEntity(iBlockState, enumFacing, flag, false));
            blockArray[--n] = block2;
         }

         BlockPos blockPos4 = blockPos.offset(enumFacing);
         if (flag) {
            BlockPistonExtension.EnumPistonType enumPistonType = this.isSticky
               ? BlockPistonExtension.EnumPistonType.STICKY
               : BlockPistonExtension.EnumPistonType.DEFAULT;
            IBlockState iBlockState2 = Blocks.piston_head
               .getDefaultState()
               .withProperty(BlockPistonExtension.FACING, enumFacing)
               .withProperty(BlockPistonExtension.TYPE, enumPistonType);
            IBlockState iBlockState3 = Blocks.piston_extension
               .getDefaultState()
               .withProperty(BlockPistonMoving.FACING, enumFacing)
               .withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT);
            world.setBlockState(blockPos4, iBlockState3, 4);
            world.setTileEntity(blockPos4, BlockPistonMoving.newTileEntity(iBlockState2, enumFacing, true, false));
         }

         for (int k = blocksToDestroy.size() - 1; k >= 0; k--) {
            world.notifyNeighborsOfStateChange((BlockPos)blocksToDestroy.get(k), blockArray[n++]);
         }

         for (int l = blocksToMove.size() - 1; l >= 0; l--) {
            world.notifyNeighborsOfStateChange((BlockPos)blocksToMove.get(l), blockArray[n++]);
         }

         if (flag) {
            world.notifyNeighborsOfStateChange(blockPos4, Blocks.piston_head);
            world.notifyNeighborsOfStateChange(blockPos, this);
         }

         return true;
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(FACING, getFacing(n)).withProperty(EXTENDED, (n & 8) > 0);
   }

   public static EnumFacing getFacingFromEntity(World world, BlockPos blockPos, EntityLivingBase entityLivingBase) {
      if (MathHelper.abs((float)entityLivingBase.posX - blockPos.getX()) < 2.0F && MathHelper.abs((float)entityLivingBase.posZ - blockPos.getZ()) < 2.0F) {
         double d = entityLivingBase.posY + entityLivingBase.getEyeHeight();
         if (d - blockPos.getY() > 2.0) {
            return EnumFacing.UP;
         }

         if (blockPos.getY() - d > 0.0) {
            return EnumFacing.DOWN;
         }
      }

      return entityLivingBase.getHorizontalFacing().getOpposite();
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState().withProperty(FACING, getFacingFromEntity(world, blockPos, entityLivingBase)).withProperty(EXTENDED, Boolean.FALSE);
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
   }

   private boolean shouldBeExtended(World world, BlockPos blockPos, EnumFacing enumFacing) {
      for (EnumFacing enumFacing2 : EnumFacing.values()) {
         if (enumFacing2 != enumFacing && world.isSidePowered(blockPos.offset(enumFacing2), enumFacing2)) {
            return true;
         }
      }

      if (world.isSidePowered(blockPos, EnumFacing.DOWN)) {
         return true;
      } else {
         BlockPos blockPos2 = blockPos.up();

         for (EnumFacing enumFacing3 : EnumFacing.values()) {
            if (enumFacing3 != EnumFacing.DOWN && world.isSidePowered(blockPos2.offset(enumFacing3), enumFacing3)) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      if (iBlockState.getBlock() == this && (Boolean)iBlockState.getValue(EXTENDED)) {
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         if (enumFacing != null) {
            switch (enumFacing) {
               case DOWN:
                  this.setBlockBounds(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case UP:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                  break;
               case NORTH:
                  this.setBlockBounds(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                  break;
               case SOUTH:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                  break;
               case WEST:
                  this.setBlockBounds(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case EAST:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
            }
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public static EnumFacing getFacing(int n) {
      int n2 = n & 7;
      return n2 > 5 ? null : EnumFacing.getFront(n2);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote && world.getTileEntity(blockPos) == null) {
         this.checkForMove(world, blockPos, iBlockState);
      }
   }

   private void checkForMove(World world, BlockPos blockPos, IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      boolean flag = this.shouldBeExtended(world, blockPos, enumFacing);
      if (flag && !(Boolean)iBlockState.getValue(EXTENDED)) {
         if (new BlockPistonStructureHelper(world, blockPos, enumFacing, true).canMove()) {
            world.addBlockEvent(blockPos, this, 0, enumFacing.getIndex());
         }
      } else if (!flag && (Boolean)iBlockState.getValue(EXTENDED)) {
         world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, Boolean.FALSE), 2);
         world.addBlockEvent(blockPos, this, 1, enumFacing.getIndex());
      }
   }

   @Override
   public boolean onBlockEventReceived(World world, BlockPos blockPos, IBlockState iBlockState, int n, int n2) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      if (!world.isRemote) {
         boolean flag = this.shouldBeExtended(world, blockPos, enumFacing);
         if (flag && n == 1) {
            world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, Boolean.TRUE), 2);
            return false;
         }

         if (!flag && n == 0) {
            return false;
         }
      }

      if (n == 0) {
         if (!this.doMove(world, blockPos, enumFacing, true)) {
            return false;
         }

         world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, Boolean.TRUE), 2);
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "tile.piston.out", 0.5F, world.rand.nextFloat() * 0.25F + 0.6F);
      } else if (n == 1) {
         TileEntity tileEntity = world.getTileEntity(blockPos.offset(enumFacing));
         if (tileEntity instanceof TileEntityPiston) {
            ((TileEntityPiston)tileEntity).clearPistonTileEntity();
         }

         world.setBlockState(
            blockPos,
            Blocks.piston_extension
               .getDefaultState()
               .withProperty(BlockPistonMoving.FACING, enumFacing)
               .withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT),
            3
         );
         world.setTileEntity(blockPos, BlockPistonMoving.newTileEntity(this.getStateFromMeta(n2), enumFacing, false, true));
         if (this.isSticky) {
            BlockPos blockPos2 = blockPos.add(enumFacing.getFrontOffsetX() * 2, enumFacing.getFrontOffsetY() * 2, enumFacing.getFrontOffsetZ() * 2);
            Block block = world.getBlockState(blockPos2).getBlock();
            boolean flag2 = false;
            if (block == Blocks.piston_extension) {
               TileEntity tileEntity2 = world.getTileEntity(blockPos2);
               if (tileEntity2 instanceof TileEntityPiston) {
                  TileEntityPiston tileEntityPiston = (TileEntityPiston)tileEntity2;
                  if (tileEntityPiston.getFacing() == enumFacing && tileEntityPiston.isExtending()) {
                     tileEntityPiston.clearPistonTileEntity();
                     flag2 = true;
                  }
               }
            }

            if (!flag2
               && block.getMaterial() != Material.air
               && canPush(block, world, blockPos2, enumFacing.getOpposite(), false)
               && (block.getMobilityFlag() == 0 || block == Blocks.piston || block == Blocks.sticky_piston)) {
               this.doMove(world, blockPos, enumFacing, false);
            }
         } else {
            world.setBlockToAir(blockPos.offset(enumFacing));
         }

         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "tile.piston.in", 0.5F, world.rand.nextFloat() * 0.15F + 0.6F);
      }

      return true;
   }

   public static boolean canPush(Block block, World world, BlockPos blockPos, EnumFacing enumFacing, boolean flag) {
      if (block == Blocks.obsidian) {
         return false;
      } else if (!world.getWorldBorder().contains(blockPos)) {
         return false;
      } else if (blockPos.getY() >= 0 && (enumFacing != EnumFacing.DOWN || blockPos.getY() != 0)) {
         if (blockPos.getY() <= world.getHeight() - 1 && (enumFacing != EnumFacing.UP || blockPos.getY() != world.getHeight() - 1)) {
            if (block != Blocks.piston && block != Blocks.sticky_piston) {
               if (block.getBlockHardness(world, blockPos) == -1.0F) {
                  return false;
               }

               if (block.getMobilityFlag() == 2) {
                  return false;
               }

               if (block.getMobilityFlag() == 1) {
                  return flag;
               }
            } else if ((Boolean)world.getBlockState(blockPos).getValue(EXTENDED)) {
               return false;
            }

            return !(block instanceof ITileEntityProvider);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public IBlockState getStateForEntityRender(IBlockState iBlockState) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.UP);
   }

   public BlockPistonBase(boolean isSticky) {
      super(Material.piston);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(EXTENDED, Boolean.FALSE));
      this.isSticky = isSticky;
      this.setStepSound(Block.soundTypePiston);
      this.setHardness(0.5F);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, EXTENDED);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!world.isRemote) {
         this.checkForMove(world, blockPos, iBlockState);
      }
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }
}
