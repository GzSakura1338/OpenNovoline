package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockVine extends Block {
   public static final PropertyBool UP = PropertyBool.create("up");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyBool[] ALL_FACES = new PropertyBool[]{UP, NORTH, SOUTH, WEST, EAST};

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, UP, NORTH, EAST, SOUTH, WEST);
   }

   public static int getNumGrownFaces(IBlockState iBlockState) {
      int n = 0;

      for (PropertyBool propertyBool : ALL_FACES) {
         if ((Boolean)iBlockState.getValue(propertyBool)) {
            n++;
         }
      }

      return n;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return iBlockAccess.getBiomeGenForCoords(blockPos).getFoliageColorAtPos(blockPos);
   }

   @Override
   public int getBlockColor() {
      return 4764952;
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote && world.rand.nextInt(4) == 0) {
         int n = 5;
         boolean flag = false;

         label182:
         for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) {
               for (int k = -1; k <= 1; k++) {
                  if (world.getBlockState(blockPos.add(i, k, j)).getBlock() == this) {
                     if (--n <= 0) {
                        flag = true;
                        break label182;
                     }
                  }
               }
            }
         }

         EnumFacing enumFacing = EnumFacing.random(random);
         BlockPos blockPos2 = blockPos.up();
         if (enumFacing == EnumFacing.UP && blockPos.getY() < 255 && world.isAirBlock(blockPos2)) {
            if (!flag) {
               IBlockState iBlockState2 = iBlockState;

               for (Object object : EnumFacing.Plane.HORIZONTAL) {
                  if (random.nextBoolean() || !this.canPlaceOn(world.getBlockState(blockPos2.offset((EnumFacing)object)).getBlock())) {
                     iBlockState2 = iBlockState2.withProperty(getPropertyFor((EnumFacing)object), Boolean.FALSE);
                  }
               }

               if ((Boolean)iBlockState2.getValue(NORTH) || (Boolean)iBlockState2.getValue(EAST) || (Boolean)iBlockState2.getValue(SOUTH) || (Boolean)iBlockState2.getValue(WEST)) {
                  world.setBlockState(blockPos2, iBlockState2, 2);
               }
            }
         } else if (!enumFacing.getAxis().isHorizontal() || (Boolean)iBlockState.getValue(getPropertyFor(enumFacing))) {
            if (blockPos.getY() > 1) {
               BlockPos blockPos3 = blockPos.down();
               IBlockState iBlockState3 = world.getBlockState(blockPos3);
               Block block = iBlockState3.getBlock();
               if (block.blockMaterial == Material.air) {
                  IBlockState iBlockState4 = iBlockState;

                  for (Object object2 : EnumFacing.Plane.HORIZONTAL) {
                     if (random.nextBoolean()) {
                        iBlockState4 = iBlockState4.withProperty(getPropertyFor((EnumFacing)object2), Boolean.FALSE);
                     }
                  }

                  if ((Boolean)iBlockState4.getValue(NORTH) || (Boolean)iBlockState4.getValue(EAST) || (Boolean)iBlockState4.getValue(SOUTH) || (Boolean)iBlockState4.getValue(WEST)) {
                     world.setBlockState(blockPos3, iBlockState4, 2);
                  }
               } else if (block == this) {
                  IBlockState iBlockState5 = iBlockState3;

                  for (Object object3 : EnumFacing.Plane.HORIZONTAL) {
                     PropertyBool propertyBool = getPropertyFor((EnumFacing)object3);
                     if (random.nextBoolean() && (Boolean)iBlockState.getValue(propertyBool)) {
                        iBlockState5 = iBlockState5.withProperty(propertyBool, Boolean.TRUE);
                     }
                  }

                  if ((Boolean)iBlockState5.getValue(NORTH) || (Boolean)iBlockState5.getValue(EAST) || (Boolean)iBlockState5.getValue(SOUTH) || (Boolean)iBlockState5.getValue(WEST)) {
                     world.setBlockState(blockPos3, iBlockState5, 2);
                  }
               }
            }
         } else if (!flag) {
            BlockPos blockPos4 = blockPos.offset(enumFacing);
            Block block2 = world.getBlockState(blockPos4).getBlock();
            if (block2.blockMaterial == Material.air) {
               EnumFacing enumFacing2 = enumFacing.rotateY();
               EnumFacing enumFacing3 = enumFacing.rotateYCCW();
               boolean flag2 = (Boolean)iBlockState.getValue(getPropertyFor(enumFacing2));
               boolean flag3 = (Boolean)iBlockState.getValue(getPropertyFor(enumFacing3));
               BlockPos blockPos5 = blockPos4.offset(enumFacing2);
               BlockPos blockPos6 = blockPos4.offset(enumFacing3);
               if (flag2 && this.canPlaceOn(world.getBlockState(blockPos5).getBlock())) {
                  world.setBlockState(blockPos4, this.getDefaultState().withProperty(getPropertyFor(enumFacing2), Boolean.TRUE), 2);
               } else if (flag3 && this.canPlaceOn(world.getBlockState(blockPos6).getBlock())) {
                  world.setBlockState(blockPos4, this.getDefaultState().withProperty(getPropertyFor(enumFacing3), Boolean.TRUE), 2);
               } else if (flag2 && world.isAirBlock(blockPos5) && this.canPlaceOn(world.getBlockState(blockPos.offset(enumFacing2)).getBlock())) {
                  world.setBlockState(blockPos5, this.getDefaultState().withProperty(getPropertyFor(enumFacing.getOpposite()), Boolean.TRUE), 2);
               } else if (flag3 && world.isAirBlock(blockPos6) && this.canPlaceOn(world.getBlockState(blockPos.offset(enumFacing3)).getBlock())) {
                  world.setBlockState(blockPos6, this.getDefaultState().withProperty(getPropertyFor(enumFacing.getOpposite()), Boolean.TRUE), 2);
               } else if (this.canPlaceOn(world.getBlockState(blockPos4.up()).getBlock())) {
                  world.setBlockState(blockPos4, this.getDefaultState(), 2);
               }
            } else if (block2.blockMaterial.isOpaque() && block2.isFullCube()) {
               world.setBlockState(blockPos, iBlockState.withProperty(getPropertyFor(enumFacing), Boolean.TRUE), 2);
            }
         }
      }
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
      if (!world.isRemote && entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears) {
         entityPlayer.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
         Block.spawnAsEntity(world, blockPos, new ItemStack(Blocks.vine, 1, 0));
      } else {
         super.harvestBlock(world, entityPlayer, blockPos, iBlockState, tileEntity);
      }
   }

   private boolean recheckGrownSides(World world, BlockPos blockPos, IBlockState iBlockState) {
      IBlockState iBlockState2 = iBlockState;

      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         PropertyBool propertyBool = getPropertyFor((EnumFacing)object);
         if ((Boolean)iBlockState.getValue(propertyBool) && !this.canPlaceOn(world.getBlockState(blockPos.offset((EnumFacing)object)).getBlock())) {
            IBlockState iBlockState3 = world.getBlockState(blockPos.up());
            if (iBlockState3.getBlock() != this || !(Boolean)iBlockState3.getValue(propertyBool)) {
               iBlockState = iBlockState.withProperty(propertyBool, Boolean.FALSE);
            }
         }
      }

      if (getNumGrownFaces(iBlockState) == 0) {
         return false;
      } else {
         if (iBlockState2 != iBlockState) {
            world.setBlockState(blockPos, iBlockState, 2);
         }

         return true;
      }
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState iBlockState = this.getDefaultState()
         .withProperty(UP, Boolean.FALSE)
         .withProperty(NORTH, Boolean.FALSE)
         .withProperty(EAST, Boolean.FALSE)
         .withProperty(SOUTH, Boolean.FALSE)
         .withProperty(WEST, Boolean.FALSE);
      return enumFacing.getAxis().isHorizontal() ? iBlockState.withProperty(getPropertyFor(enumFacing.getOpposite()), Boolean.TRUE) : iBlockState;
   }

   public static PropertyBool getPropertyFor(EnumFacing enumFacing) {
      switch (enumFacing) {
         case UP:
            return UP;
         case NORTH:
            return NORTH;
         case SOUTH:
            return SOUTH;
         case EAST:
            return EAST;
         case WEST:
            return WEST;
         default:
            throw new IllegalArgumentException(enumFacing + " is an invalid choice");
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      float f = 1.0F;
      float f2 = 1.0F;
      float f3 = 1.0F;
      float f4 = 0.0F;
      float f5 = 0.0F;
      float f6 = 0.0F;
      boolean flag = false;
      if ((Boolean)iBlockAccess.getBlockState(blockPos).getValue(WEST)) {
         f4 = Math.max(f4, 0.0625F);
         f = 0.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         flag = true;
      }

      if ((Boolean)iBlockAccess.getBlockState(blockPos).getValue(EAST)) {
         f = Math.min(f, 0.9375F);
         f4 = 1.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
         flag = true;
      }

      if ((Boolean)iBlockAccess.getBlockState(blockPos).getValue(NORTH)) {
         f6 = Math.max(f6, 0.0625F);
         f3 = 0.0F;
         f = 0.0F;
         f4 = 1.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         flag = true;
      }

      if ((Boolean)iBlockAccess.getBlockState(blockPos).getValue(SOUTH)) {
         f3 = Math.min(f3, 0.9375F);
         f6 = 1.0F;
         f = 0.0F;
         f4 = 1.0F;
         f2 = 0.0F;
         f5 = 1.0F;
         flag = true;
      }

      if (!flag && this.canPlaceOn(iBlockAccess.getBlockState(blockPos.up()).getBlock())) {
         f2 = Math.min(f2, 0.9375F);
         f5 = 1.0F;
         f = 0.0F;
         f4 = 1.0F;
         f3 = 0.0F;
         f6 = 1.0F;
      }

      this.setBlockBounds(f, f2, f3, f4, f5, f6);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      if ((Boolean)iBlockState.getValue(SOUTH)) {
         n |= 1;
      }

      if ((Boolean)iBlockState.getValue(WEST)) {
         n |= 2;
      }

      if ((Boolean)iBlockState.getValue(NORTH)) {
         n |= 4;
      }

      if ((Boolean)iBlockState.getValue(EAST)) {
         n |= 8;
      }

      return n;
   }

   private boolean canPlaceOn(Block block) {
      return block.isFullCube() && block.blockMaterial.blocksMovement();
   }

   public BlockVine() {
      super(Material.vine);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(UP, Boolean.FALSE)
            .withProperty(NORTH, Boolean.FALSE)
            .withProperty(EAST, Boolean.FALSE)
            .withProperty(SOUTH, Boolean.FALSE)
            .withProperty(WEST, Boolean.FALSE)
      );
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(SOUTH, (n & 1) > 0)
         .withProperty(WEST, (n & 2) > 0)
         .withProperty(NORTH, (n & 4) > 0)
         .withProperty(EAST, (n & 8) > 0);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!world.isRemote && !this.recheckGrownSides(world, blockPos, iBlockState)) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public boolean isReplaceable(World world, BlockPos blockPos) {
      return true;
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      switch (enumFacing) {
         case UP:
            return this.canPlaceOn(world.getBlockState(blockPos.up()).getBlock());
         case NORTH:
         case SOUTH:
         case EAST:
         case WEST:
            return this.canPlaceOn(world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock());
         default:
            return false;
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(UP, iBlockAccess.getBlockState(blockPos.up()).getBlock().isBlockNormalCube());
   }

   @Override
   public int getRenderColor(IBlockState iBlockState) {
      return 4764952;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }
}
