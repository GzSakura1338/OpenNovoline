package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicates;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStairs extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
   public static final PropertyEnum<BlockStairs.EnumHalf> HALF = PropertyEnum.create("half", BlockStairs.EnumHalf.class, Predicates.alwaysTrue());
   public static final PropertyEnum<BlockStairs.EnumShape> SHAPE = PropertyEnum.create("shape", BlockStairs.EnumShape.class, Predicates.alwaysTrue());
   private static final int[][] cornerIndexLookup = new int[][]{{4, 5}, {5, 7}, {6, 7}, {4, 6}, {0, 1}, {1, 3}, {2, 3}, {0, 2}};
   private boolean hasRaytraced;
   private final Block modelBlock;
   private final IBlockState modelState;
   private int rayTracePass;

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return this.modelBlock.canPlaceBlockAt(world, blockPos);
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, Entity entity) {
      this.modelBlock.onEntityCollidedWithBlock(world, blockPos, entity);
   }

   public BlockStairs(IBlockState iBlockState) {
      super(iBlockState.getBlock().blockMaterial);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(HALF, BlockStairs.EnumHalf.BOTTOM)
            .withProperty(SHAPE, BlockStairs.EnumShape.STRAIGHT)
      );
      this.modelBlock = iBlockState.getBlock();
      this.modelState = iBlockState;
      this.setHardness(this.modelBlock.blockHardness);
      this.setResistance(this.modelBlock.blockResistance / 3.0F);
      this.setStepSound(this.modelBlock.stepSound);
      this.setLightOpacity(255);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public int getMixedBrightnessForBlock(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return this.modelBlock.getMixedBrightnessForBlock(iBlockAccess, blockPos);
   }

   @Override
   public float getExplosionResistance(Entity entity) {
      return this.modelBlock.getExplosionResistance(entity);
   }

   @Override
   public int tickRate(World world) {
      return this.modelBlock.tickRate(world);
   }

   @Override
   public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
      this.modelBlock.onBlockClicked(world, blockPos, entityPlayer);
   }

   public boolean setPrimaryCollisionBounds(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      BlockStairs.EnumHalf enumHalf = iBlockState.getValue(HALF);
      boolean flag = enumHalf == BlockStairs.EnumHalf.TOP;
      float f = 0.5F;
      float f2 = 1.0F;
      if (flag) {
         f = 0.0F;
         f2 = 0.5F;
      }

      float f3 = 0.0F;
      float f4 = 1.0F;
      float f5 = 0.0F;
      float f6 = 0.5F;
      boolean flag2 = true;
      if (enumFacing == EnumFacing.EAST) {
         f3 = 0.5F;
         f6 = 1.0F;
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.east());
         Block block = iBlockState2.getBlock();
         if (block instanceof BlockStairs && enumHalf == iBlockState2.getValue(HALF)) {
            EnumFacing enumFacing2 = iBlockState2.getValue(FACING);
            if (enumFacing2 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               f6 = 0.5F;
               flag2 = false;
            } else if (enumFacing2 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               f5 = 0.5F;
               flag2 = false;
            }
         }
      } else if (enumFacing == EnumFacing.WEST) {
         f4 = 0.5F;
         f6 = 1.0F;
         IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.west());
         Block block2 = iBlockState3.getBlock();
         if (block2 instanceof BlockStairs && enumHalf == iBlockState3.getValue(HALF)) {
            EnumFacing enumFacing3 = iBlockState3.getValue(FACING);
            if (enumFacing3 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               f6 = 0.5F;
               flag2 = false;
            } else if (enumFacing3 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               f5 = 0.5F;
               flag2 = false;
            }
         }
      } else if (enumFacing == EnumFacing.SOUTH) {
         f5 = 0.5F;
         f6 = 1.0F;
         IBlockState iBlockState4 = iBlockAccess.getBlockState(blockPos.south());
         Block block3 = iBlockState4.getBlock();
         if (block3 instanceof BlockStairs && enumHalf == iBlockState4.getValue(HALF)) {
            EnumFacing enumFacing4 = iBlockState4.getValue(FACING);
            if (enumFacing4 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               f4 = 0.5F;
               flag2 = false;
            } else if (enumFacing4 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               f3 = 0.5F;
               flag2 = false;
            }
         }
      } else if (enumFacing == EnumFacing.NORTH) {
         IBlockState iBlockState5 = iBlockAccess.getBlockState(blockPos.north());
         Block block4 = iBlockState5.getBlock();
         if (block4 instanceof BlockStairs && enumHalf == iBlockState5.getValue(HALF)) {
            EnumFacing enumFacing5 = iBlockState5.getValue(FACING);
            if (enumFacing5 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               f4 = 0.5F;
               flag2 = false;
            } else if (enumFacing5 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               f3 = 0.5F;
               flag2 = false;
            }
         }
      }

      this.setBlockBounds(f3, f, f5, f4, f2, f6);
      return flag2;
   }

   @Override
   public boolean canCollideCheck(IBlockState iBlockState, boolean flag) {
      return this.modelBlock.canCollideCheck(iBlockState, flag);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      return this.modelBlock.onBlockActivated(world, blockPos, this.modelState, entityPlayer, EnumFacing.DOWN, 0.0F, 0.0F, 0.0F);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      this.modelBlock.updateTick(world, blockPos, iBlockState, random);
   }

   public boolean setCornerCollisionBounds(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      BlockStairs.EnumHalf enumHalf = iBlockState.getValue(HALF);
      boolean flag = enumHalf == BlockStairs.EnumHalf.TOP;
      float f = 0.5F;
      float f2 = 1.0F;
      if (flag) {
         f = 0.0F;
         f2 = 0.5F;
      }

      float f3 = 0.0F;
      float f4 = 0.5F;
      float f5 = 0.5F;
      float f6 = 1.0F;
      boolean flag2 = false;
      if (enumFacing == EnumFacing.EAST) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.west());
         Block block = iBlockState2.getBlock();
         if (block instanceof BlockStairs && enumHalf == iBlockState2.getValue(HALF)) {
            EnumFacing enumFacing2 = iBlockState2.getValue(FACING);
            if (enumFacing2 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               f5 = 0.0F;
               f6 = 0.5F;
               flag2 = true;
            } else if (enumFacing2 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               f5 = 0.5F;
               f6 = 1.0F;
               flag2 = true;
            }
         }
      } else if (enumFacing == EnumFacing.WEST) {
         IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.east());
         Block block2 = iBlockState3.getBlock();
         if (block2 instanceof BlockStairs && enumHalf == iBlockState3.getValue(HALF)) {
            f3 = 0.5F;
            f4 = 1.0F;
            EnumFacing enumFacing3 = iBlockState3.getValue(FACING);
            if (enumFacing3 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               f5 = 0.0F;
               f6 = 0.5F;
               flag2 = true;
            } else if (enumFacing3 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               f5 = 0.5F;
               f6 = 1.0F;
               flag2 = true;
            }
         }
      } else if (enumFacing == EnumFacing.SOUTH) {
         IBlockState iBlockState4 = iBlockAccess.getBlockState(blockPos.north());
         Block block3 = iBlockState4.getBlock();
         if (block3 instanceof BlockStairs && enumHalf == iBlockState4.getValue(HALF)) {
            f5 = 0.0F;
            f6 = 0.5F;
            EnumFacing enumFacing4 = iBlockState4.getValue(FACING);
            if (enumFacing4 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               flag2 = true;
            } else if (enumFacing4 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               f3 = 0.5F;
               f4 = 1.0F;
               flag2 = true;
            }
         }
      } else if (enumFacing == EnumFacing.NORTH) {
         IBlockState iBlockState5 = iBlockAccess.getBlockState(blockPos.south());
         Block block4 = iBlockState5.getBlock();
         if (block4 instanceof BlockStairs && enumHalf == iBlockState5.getValue(HALF)) {
            EnumFacing enumFacing5 = iBlockState5.getValue(FACING);
            if (enumFacing5 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               flag2 = true;
            } else if (enumFacing5 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               f3 = 0.5F;
               f4 = 1.0F;
               flag2 = true;
            }
         }
      }

      if (flag2) {
         this.setBlockBounds(f3, f, f5, f4, f2, f6);
      }

      return flag2;
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return this.modelBlock.getMapColor(this.modelState);
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      MovingObjectPosition[] movingObjectPositionArray = new MovingObjectPosition[8];
      IBlockState iBlockState = world.getBlockState(blockPos);
      int horizontalIndex = ((EnumFacing)iBlockState.getValue(FACING)).getHorizontalIndex();
      boolean flag = iBlockState.getValue(HALF) == BlockStairs.EnumHalf.TOP;
      int[] nArray = cornerIndexLookup[horizontalIndex + (flag ? 4 : 0)];
      this.hasRaytraced = true;

      for (int i = 0; i < 8; i++) {
         this.rayTracePass = i;
         if (Arrays.binarySearch(nArray, i) < 0) {
            movingObjectPositionArray[i] = super.collisionRayTrace(world, blockPos, vec3d, vec3d2);
         }
      }

      for (int n : nArray) {
         movingObjectPositionArray[n] = null;
      }

      MovingObjectPosition movingObjectPosition = null;
      double d = 0.0;

      for (MovingObjectPosition movingObjectPosition2 : movingObjectPositionArray) {
         if (movingObjectPosition2 != null) {
            double d2 = movingObjectPosition2.hitVec.calculateAmount2(vec3d2);
            if (d2 > d) {
               movingObjectPosition = movingObjectPosition2;
               d = d2;
            }
         }
      }

      return movingObjectPosition;
   }

   @Override
   public boolean isCollidable() {
      return this.modelBlock.isCollidable();
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      this.modelBlock.randomDisplayTick(world, blockPos, iBlockState, random);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      return this.modelBlock.getSelectedBoundingBox(world, blockPos);
   }

   public static boolean isSameStair(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos);
      Block block = iBlockState2.getBlock();
      return block instanceof BlockStairs && iBlockState2.getValue(HALF) == iBlockState.getValue(HALF) && iBlockState2.getValue(FACING) == iBlockState.getValue(FACING);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      if (iBlockState.getValue(HALF) == BlockStairs.EnumHalf.TOP) {
         n |= 4;
      }

      return n | 5 - ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, HALF, SHAPE);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return this.modelBlock.getBlockLayer();
   }

   public int getInnerShape(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      BlockStairs.EnumHalf enumHalf = iBlockState.getValue(HALF);
      boolean flag = enumHalf == BlockStairs.EnumHalf.TOP;
      if (enumFacing == EnumFacing.EAST) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.west());
         Block block = iBlockState2.getBlock();
         if (block instanceof BlockStairs && enumHalf == iBlockState2.getValue(HALF)) {
            EnumFacing enumFacing2 = iBlockState2.getValue(FACING);
            if (enumFacing2 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               return flag ? 1 : 2;
            }

            if (enumFacing2 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               return flag ? 2 : 1;
            }
         }
      } else if (enumFacing == EnumFacing.WEST) {
         IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.east());
         Block block2 = iBlockState3.getBlock();
         if (block2 instanceof BlockStairs && enumHalf == iBlockState3.getValue(HALF)) {
            EnumFacing enumFacing3 = iBlockState3.getValue(FACING);
            if (enumFacing3 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               return flag ? 2 : 1;
            }

            if (enumFacing3 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               return flag ? 1 : 2;
            }
         }
      } else if (enumFacing == EnumFacing.SOUTH) {
         IBlockState iBlockState4 = iBlockAccess.getBlockState(blockPos.north());
         Block block3 = iBlockState4.getBlock();
         if (block3 instanceof BlockStairs && enumHalf == iBlockState4.getValue(HALF)) {
            EnumFacing enumFacing4 = iBlockState4.getValue(FACING);
            if (enumFacing4 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               return flag ? 2 : 1;
            }

            if (enumFacing4 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               return flag ? 1 : 2;
            }
         }
      } else if (enumFacing == EnumFacing.NORTH) {
         IBlockState iBlockState5 = iBlockAccess.getBlockState(blockPos.south());
         Block block4 = iBlockState5.getBlock();
         if (block4 instanceof BlockStairs && enumHalf == iBlockState5.getValue(HALF)) {
            EnumFacing enumFacing5 = iBlockState5.getValue(FACING);
            if (enumFacing5 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               return flag ? 1 : 2;
            }

            if (enumFacing5 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               return flag ? 2 : 1;
            }
         }
      }

      return 0;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.onNeighborBlockChange(world, blockPos, this.modelState, Blocks.air);
      this.modelBlock.onBlockAdded(world, blockPos, this.modelState);
   }

   @Override
   public Vec3d modifyAcceleration(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
      return this.modelBlock.modifyAcceleration(world, blockPos, entity, vec3d);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (this.hasRaytraced) {
         this.setBlockBounds(
            0.5F * (this.rayTracePass % 2),
            0.5F * (this.rayTracePass / 4 % 2),
            0.5F * (this.rayTracePass / 2 % 2),
            0.5F + 0.5F * (this.rayTracePass % 2),
            0.5F + 0.5F * (this.rayTracePass / 4 % 2),
            0.5F + 0.5F * (this.rayTracePass / 2 % 2)
         );
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void setBaseCollisionBounds(IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (iBlockAccess.getBlockState(blockPos).getValue(HALF) == BlockStairs.EnumHalf.TOP) {
         this.setBlockBounds(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      }
   }

   @Override
   public void onBlockDestroyedByPlayer(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.modelBlock.onBlockDestroyedByPlayer(world, blockPos, iBlockState);
   }

   public int getOuterShape(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      BlockStairs.EnumHalf enumHalf = iBlockState.getValue(HALF);
      boolean flag = enumHalf == BlockStairs.EnumHalf.TOP;
      if (enumFacing == EnumFacing.EAST) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.east());
         Block block = iBlockState2.getBlock();
         if (block instanceof BlockStairs && enumHalf == iBlockState2.getValue(HALF)) {
            EnumFacing enumFacing2 = iBlockState2.getValue(FACING);
            if (enumFacing2 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               return flag ? 1 : 2;
            }

            if (enumFacing2 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               return flag ? 2 : 1;
            }
         }
      } else if (enumFacing == EnumFacing.WEST) {
         IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.west());
         Block block2 = iBlockState3.getBlock();
         if (block2 instanceof BlockStairs && enumHalf == iBlockState3.getValue(HALF)) {
            EnumFacing enumFacing3 = iBlockState3.getValue(FACING);
            if (enumFacing3 == EnumFacing.NORTH && !isSameStair(iBlockAccess, blockPos.south(), iBlockState)) {
               return flag ? 2 : 1;
            }

            if (enumFacing3 == EnumFacing.SOUTH && !isSameStair(iBlockAccess, blockPos.north(), iBlockState)) {
               return flag ? 1 : 2;
            }
         }
      } else if (enumFacing == EnumFacing.SOUTH) {
         IBlockState iBlockState4 = iBlockAccess.getBlockState(blockPos.south());
         Block block3 = iBlockState4.getBlock();
         if (block3 instanceof BlockStairs && enumHalf == iBlockState4.getValue(HALF)) {
            EnumFacing enumFacing4 = iBlockState4.getValue(FACING);
            if (enumFacing4 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               return flag ? 2 : 1;
            }

            if (enumFacing4 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               return flag ? 1 : 2;
            }
         }
      } else if (enumFacing == EnumFacing.NORTH) {
         IBlockState iBlockState5 = iBlockAccess.getBlockState(blockPos.north());
         Block block4 = iBlockState5.getBlock();
         if (block4 instanceof BlockStairs && enumHalf == iBlockState5.getValue(HALF)) {
            EnumFacing enumFacing5 = iBlockState5.getValue(FACING);
            if (enumFacing5 == EnumFacing.WEST && !isSameStair(iBlockAccess, blockPos.east(), iBlockState)) {
               return flag ? 1 : 2;
            }

            if (enumFacing5 == EnumFacing.EAST && !isSameStair(iBlockAccess, blockPos.west(), iBlockState)) {
               return flag ? 2 : 1;
            }
         }
      }

      return 0;
   }

   @Override
   public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
      this.setBaseCollisionBounds(world, blockPos);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      boolean flag = this.setPrimaryCollisionBounds(world, blockPos);
      super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      if (flag && this.setCornerCollisionBounds(world, blockPos)) {
         super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
      }

      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void onBlockDestroyedByExplosion(World world, BlockPos blockPos, Explosion explosion) {
      this.modelBlock.onBlockDestroyedByExplosion(world, blockPos, explosion);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState iBlockState = super.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, n, entityLivingBase);
      iBlockState = iBlockState.withProperty(FACING, entityLivingBase.getHorizontalFacing()).withProperty(SHAPE, BlockStairs.EnumShape.STRAIGHT);
      return enumFacing == EnumFacing.DOWN || enumFacing != EnumFacing.UP && !(f2 <= 0.5)
         ? iBlockState.withProperty(HALF, BlockStairs.EnumHalf.TOP)
         : iBlockState.withProperty(HALF, BlockStairs.EnumHalf.BOTTOM);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (this.setPrimaryCollisionBounds(iBlockAccess, blockPos)) {
         switch (this.getInnerShape(iBlockAccess, blockPos)) {
            case 0:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.STRAIGHT);
               break;
            case 1:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.INNER_RIGHT);
               break;
            case 2:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.INNER_LEFT);
         }
      } else {
         switch (this.getOuterShape(iBlockAccess, blockPos)) {
            case 0:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.STRAIGHT);
               break;
            case 1:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.OUTER_RIGHT);
               break;
            case 2:
               iBlockState = iBlockState.withProperty(SHAPE, BlockStairs.EnumShape.OUTER_LEFT);
         }
      }

      return iBlockState;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.modelBlock.breakBlock(world, blockPos, this.modelState);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      IBlockState iBlockState = this.getDefaultState().withProperty(HALF, (n & 4) > 0 ? BlockStairs.EnumHalf.TOP : BlockStairs.EnumHalf.BOTTOM);
      return iBlockState.withProperty(FACING, EnumFacing.getFront(5 - (n & 3)));
   }

   public static enum EnumHalf implements IStringSerializable {
      TOP("top"),
      BOTTOM("bottom");

      private final String name2;

      public String toString() {
         return this.name2;
      }

      private EnumHalf(String name2) {
         this.name2 = name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }

   public static enum EnumShape implements IStringSerializable {
      STRAIGHT("straight"),
      INNER_LEFT("inner_left"),
      INNER_RIGHT("inner_right"),
      OUTER_LEFT("outer_left"),
      OUTER_RIGHT("outer_right");

      private final String name2;

      private EnumShape(String name2) {
         this.name2 = name2;
      }

      public String toString() {
         return this.name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }
}
