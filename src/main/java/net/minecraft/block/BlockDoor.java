package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDoor extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
   public static final PropertyBool OPEN = PropertyBool.create("open");
   public static final PropertyEnum<BlockDoor.EnumHingePosition> HINGE = PropertyEnum.create(
      "hinge", BlockDoor.EnumHingePosition.class, Predicates.alwaysTrue()
   );
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyEnum<BlockDoor.EnumDoorHalf> HALF = PropertyEnum.create("half", BlockDoor.EnumDoorHalf.class, Predicates.alwaysTrue());

   @Override
   public boolean isFullCube() {
      return false;
   }

   public static int combineMetadata(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      int n = iBlockState.getBlock().getMetaFromState(iBlockState);
      boolean flag = isTop(n);
      IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.down());
      int n2 = iBlockState2.getBlock().getMetaFromState(iBlockState2);
      int n3 = flag ? n2 : n;
      IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.up());
      int n4 = iBlockState3.getBlock().getMetaFromState(iBlockState3);
      int n5 = flag ? n : n4;
      boolean flag2 = (n5 & 1) != 0;
      boolean flag3 = (n5 & 2) != 0;
      return n3 & 7 | (flag ? 8 : 0) | (flag2 ? 16 : 0) | (flag3 ? 32 : 0);
   }

   public static boolean isOpen(int n) {
      return (n & 4) != 0;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      if (iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.UPPER) {
         n |= 8;
         if (iBlockState.getValue(HINGE) == BlockDoor.EnumHingePosition.RIGHT) {
            n |= 1;
         }

         if ((Boolean)iBlockState.getValue(POWERED)) {
            n |= 2;
         }
      } else {
         n |= ((EnumFacing)iBlockState.getValue(FACING)).rotateY().getHorizontalIndex();
         if ((Boolean)iBlockState.getValue(OPEN)) {
            n |= 4;
         }
      }

      return n;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return this.getItem();
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.UPPER) {
         BlockPos blockPos2 = blockPos.down();
         IBlockState iBlockState2 = world.getBlockState(blockPos2);
         if (iBlockState2.getBlock() != this) {
            world.setBlockToAir(blockPos);
         } else if (block != this) {
            this.onNeighborBlockChange(world, blockPos2, iBlockState2, block);
         }
      } else {
         boolean flag = false;
         BlockPos blockPos3 = blockPos.up();
         IBlockState iBlockState3 = world.getBlockState(blockPos3);
         if (iBlockState3.getBlock() != this) {
            world.setBlockToAir(blockPos);
            flag = true;
         }

         if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
            world.setBlockToAir(blockPos);
            flag = true;
            if (iBlockState3.getBlock() == this) {
               world.setBlockToAir(blockPos3);
            }
         }

         if (flag) {
            if (!world.isRemote) {
               this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            }
         } else {
            boolean flag2 = world.isBlockPowered(blockPos) || world.isBlockPowered(blockPos3);
            if ((flag2 || block.canProvidePower()) && block != this && flag2 != (Boolean)iBlockState3.getValue(POWERED)) {
               world.setBlockState(blockPos3, iBlockState3.withProperty(POWERED, flag2), 2);
               if (flag2 != (Boolean)iBlockState.getValue(OPEN)) {
                  world.setBlockState(blockPos, iBlockState.withProperty(OPEN, flag2), 2);
                  world.markBlockRangeForRenderUpdate(blockPos, blockPos);
                  world.playAuxSFXAtEntity(null, flag2 ? 1003 : 1006, blockPos, 0);
               }
            }
         }
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.setBoundBasedOnMeta(combineMetadata(iBlockAccess, blockPos));
   }

   public void toggleDoor(World world, BlockPos blockPos, boolean flag) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() == this) {
         BlockPos blockPos2 = iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.LOWER ? blockPos : blockPos.down();
         IBlockState iBlockState2 = blockPos == blockPos2 ? iBlockState : world.getBlockState(blockPos2);
         if (iBlockState2.getBlock() == this && (Boolean)iBlockState2.getValue(OPEN) != flag) {
            world.setBlockState(blockPos2, iBlockState2.withProperty(OPEN, flag), 2);
            world.markBlockRangeForRenderUpdate(blockPos2, blockPos);
            world.playAuxSFXAtEntity(null, flag ? 1003 : 1006, blockPos, 0);
         }
      }
   }

   @Override
   public int getMobilityFlag() {
      return 1;
   }

   private Item getItem() {
      return this == Blocks.iron_door
         ? Items.iron_door
         : (
            this == Blocks.spruce_door
               ? Items.spruce_door
               : (
                  this == Blocks.birch_door
                     ? Items.birch_door
                     : (
                        this == Blocks.jungle_door
                           ? Items.jungle_door
                           : (this == Blocks.acacia_door ? Items.acacia_door : (this == Blocks.dark_oak_door ? Items.dark_oak_door : Items.oak_door))
                     )
               )
         );
   }

   public static boolean isOpen(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return isOpen(combineMetadata(iBlockAccess, blockPos));
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, HALF, FACING, OPEN, HINGE, POWERED);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal((this.getUnlocalizedName() + ".name").replaceAll("tile", "item"));
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (this.blockMaterial == Material.iron) {
         return true;
      } else {
         BlockPos blockPos2 = iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.LOWER ? blockPos : blockPos.down();
         IBlockState iBlockState2 = blockPos.equals(blockPos2) ? iBlockState : world.getBlockState(blockPos2);
         if (iBlockState2.getBlock() != this) {
            return false;
         } else {
            iBlockState = iBlockState2.cycleProperty(OPEN);
            world.setBlockState(blockPos2, iBlockState, 2);
            world.markBlockRangeForRenderUpdate(blockPos2, blockPos);
            world.playAuxSFXAtEntity(entityPlayer, iBlockState.getValue(OPEN) ? 1003 : 1006, blockPos, 0);
            return true;
         }
      }
   }

   public static boolean isHingeLeft(int n) {
      return (n & 16) != 0;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return blockPos.getY() < 255
         && World.doesBlockHaveSolidTopSurface(world, blockPos.down())
         && super.canPlaceBlockAt(world, blockPos)
         && super.canPlaceBlockAt(world, blockPos.up());
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.collisionRayTrace(world, blockPos, vec3d, vec3d2);
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      BlockPos blockPos2 = blockPos.down();
      if (entityPlayer.capabilities.isCreativeMode() && iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.UPPER && world.getBlockState(blockPos2).getBlock() == this) {
         world.setBlockToAir(blockPos2);
      }
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.UPPER ? null : this.getItem();
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (iBlockState.getValue(HALF) == BlockDoor.EnumDoorHalf.LOWER) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.up());
         if (iBlockState2.getBlock() == this) {
            iBlockState = iBlockState.withProperty(HINGE, iBlockState2.getValue(HINGE)).withProperty(POWERED, iBlockState2.getValue(POWERED));
         }
      } else {
         IBlockState iBlockState3 = iBlockAccess.getBlockState(blockPos.down());
         if (iBlockState3.getBlock() == this) {
            iBlockState = iBlockState.withProperty(FACING, iBlockState3.getValue(FACING)).withProperty(OPEN, iBlockState3.getValue(OPEN));
         }
      }

      return iBlockState;
   }

   public BlockDoor(Material material) {
      super(material);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(OPEN, Boolean.FALSE)
            .withProperty(HINGE, BlockDoor.EnumHingePosition.LEFT)
            .withProperty(POWERED, Boolean.FALSE)
            .withProperty(HALF, BlockDoor.EnumDoorHalf.LOWER)
      );
   }

   private void setBoundBasedOnMeta(int n) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
      EnumFacing enumFacing = EnumFacing.getHorizontal(n & 3).rotateYCCW();
      boolean flag = isOpen(n);
      boolean flag2 = isHingeLeft(n);
      if (flag) {
         if (enumFacing == EnumFacing.EAST) {
            if (!flag2) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
            } else {
               this.setBlockBounds(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
            }
         } else if (enumFacing == EnumFacing.SOUTH) {
            if (!flag2) {
               this.setBlockBounds(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
            }
         } else if (enumFacing == EnumFacing.WEST) {
            if (!flag2) {
               this.setBlockBounds(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
            } else {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
            }
         } else if (enumFacing == EnumFacing.NORTH) {
            if (!flag2) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
            } else {
               this.setBlockBounds(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      } else if (enumFacing == EnumFacing.EAST) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
      } else if (enumFacing == EnumFacing.SOUTH) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
      } else if (enumFacing == EnumFacing.WEST) {
         this.setBlockBounds(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else if (enumFacing == EnumFacing.NORTH) {
         this.setBlockBounds(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   public static boolean isTop(int n) {
      return (n & 8) != 0;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return (n & 8) > 0
         ? this.getDefaultState()
            .withProperty(HALF, BlockDoor.EnumDoorHalf.UPPER)
            .withProperty(HINGE, (n & 1) > 0 ? BlockDoor.EnumHingePosition.RIGHT : BlockDoor.EnumHingePosition.LEFT)
            .withProperty(POWERED, (n & 2) > 0)
         : this.getDefaultState()
            .withProperty(HALF, BlockDoor.EnumDoorHalf.LOWER)
            .withProperty(FACING, EnumFacing.getHorizontal(n & 3).rotateYCCW())
            .withProperty(OPEN, (n & 4) > 0);
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return isOpen(combineMetadata(iBlockAccess, blockPos));
   }

   public static enum EnumDoorHalf implements IStringSerializable {
      UPPER,
      LOWER;

      @Override
      public String getName() {
         return this == UPPER ? "upper" : "lower";
      }

      public String toString() {
         return this.getName();
      }
   }

   public static enum EnumHingePosition implements IStringSerializable {
      LEFT,
      RIGHT;

      @Override
      public String getName() {
         return this == LEFT ? "left" : "right";
      }

      public String toString() {
         return this.getName();
      }
   }
}
