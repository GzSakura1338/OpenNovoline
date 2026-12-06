package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRailBase extends Block {
   public final boolean isPowered;

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         iBlockState = this.getStateForPlacement(world, blockPos, iBlockState, true);
         if (this.isPowered) {
            this.onNeighborBlockChange(world, blockPos, iBlockState, this);
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!world.isRemote) {
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(this.getShapeProperty());
         boolean flag = false;
         if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
            flag = true;
         }

         if (enumRailDirection == BlockRailBase.EnumRailDirection.ASCENDING_EAST && !World.doesBlockHaveSolidTopSurface(world, blockPos.east())) {
            flag = true;
         } else if (enumRailDirection == BlockRailBase.EnumRailDirection.ASCENDING_WEST && !World.doesBlockHaveSolidTopSurface(world, blockPos.west())) {
            flag = true;
         } else if (enumRailDirection == BlockRailBase.EnumRailDirection.ASCENDING_NORTH && !World.doesBlockHaveSolidTopSurface(world, blockPos.north())) {
            flag = true;
         } else if (enumRailDirection == BlockRailBase.EnumRailDirection.ASCENDING_SOUTH && !World.doesBlockHaveSolidTopSurface(world, blockPos.south())) {
            flag = true;
         }

         if (flag) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
         } else {
            this.onNeighborChangedInternal(world, blockPos, iBlockState, block);
         }
      }
   }

   public void onNeighborChangedInternal(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
   }

   public abstract IProperty<BlockRailBase.EnumRailDirection> getShapeProperty();

   @Override
   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.collisionRayTrace(world, blockPos, vec3d, vec3d2);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getMobilityFlag() {
      return 0;
   }

   public IBlockState getStateForPlacement(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return world.isRemote ? iBlockState : new BlockRailBase.Rail(world, blockPos, iBlockState).determineAndUpdateState(world.isBlockPowered(blockPos), flag).getBlockState();
   }

   public BlockRailBase(boolean isPowered) {
      super(Material.circuits);
      this.isPowered = isPowered;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   public static boolean isRailBlock(IBlockState iBlockState) {
      Block block = iBlockState.getBlock();
      return block == Blocks.rail || block == Blocks.golden_rail || block == Blocks.detector_rail || block == Blocks.activator_rail;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.breakBlock(world, blockPos, iBlockState);
      if (((BlockRailBase.EnumRailDirection)iBlockState.getValue(this.getShapeProperty())).isAscending()) {
         world.notifyNeighborsOfStateChange(blockPos.up(), this);
      }

      if (this.isPowered) {
         world.notifyNeighborsOfStateChange(blockPos, this);
         world.notifyNeighborsOfStateChange(blockPos.down(), this);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos.down());
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getBlock() == this ? iBlockState.getValue(this.getShapeProperty()) : null;
      if (enumRailDirection != null && enumRailDirection.isAscending()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
      }
   }

   public static enum EnumRailDirection implements IStringSerializable {
      NORTH_SOUTH(0, "north_south"),
      EAST_WEST(1, "east_west"),
      ASCENDING_EAST(2, "ascending_east"),
      ASCENDING_WEST(3, "ascending_west"),
      ASCENDING_NORTH(4, "ascending_north"),
      ASCENDING_SOUTH(5, "ascending_south"),
      SOUTH_EAST(6, "south_east"),
      SOUTH_WEST(7, "south_west"),
      NORTH_WEST(8, "north_west"),
      NORTH_EAST(9, "north_east");

      private static final BlockRailBase.EnumRailDirection[] META_LOOKUP = new BlockRailBase.EnumRailDirection[values().length];
      private final int meta;
      private final String name2;

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }

      public boolean isAscending() {
         return this == ASCENDING_NORTH || this == ASCENDING_EAST || this == ASCENDING_SOUTH || this == ASCENDING_WEST;
      }

      private EnumRailDirection(int meta, String name2) {
         this.meta = meta;
         this.name2 = name2;
      }

      public static BlockRailBase.EnumRailDirection byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public int getMetadata() {
         return this.meta;
      }

      static {
         for (BlockRailBase.EnumRailDirection enumRailDirection : values()) {
            META_LOOKUP[enumRailDirection.getMetadata()] = enumRailDirection;
         }
      }
   }

   public class Rail {
      private IBlockState state;
      private final BlockRailBase block;
      private final boolean isPowered;
      private final List<BlockPos> connectedPositions = Lists.<BlockPos>newArrayList();
      private final BlockPos pos;
      private final World world;

      private void updateConnectedRails(BlockRailBase.EnumRailDirection enumRailDirection) {
         this.connectedPositions.clear();
         switch (enumRailDirection) {
            case NORTH_SOUTH:
               this.connectedPositions.add(this.pos.north());
               this.connectedPositions.add(this.pos.south());
               break;
            case EAST_WEST:
               this.connectedPositions.add(this.pos.west());
               this.connectedPositions.add(this.pos.east());
               break;
            case ASCENDING_EAST:
               this.connectedPositions.add(this.pos.west());
               this.connectedPositions.add(this.pos.east().up());
               break;
            case ASCENDING_WEST:
               this.connectedPositions.add(this.pos.west().up());
               this.connectedPositions.add(this.pos.east());
               break;
            case ASCENDING_NORTH:
               this.connectedPositions.add(this.pos.north().up());
               this.connectedPositions.add(this.pos.south());
               break;
            case ASCENDING_SOUTH:
               this.connectedPositions.add(this.pos.north());
               this.connectedPositions.add(this.pos.south().up());
               break;
            case SOUTH_EAST:
               this.connectedPositions.add(this.pos.east());
               this.connectedPositions.add(this.pos.south());
               break;
            case SOUTH_WEST:
               this.connectedPositions.add(this.pos.west());
               this.connectedPositions.add(this.pos.south());
               break;
            case NORTH_WEST:
               this.connectedPositions.add(this.pos.west());
               this.connectedPositions.add(this.pos.north());
               break;
            case NORTH_EAST:
               this.connectedPositions.add(this.pos.east());
               this.connectedPositions.add(this.pos.north());
         }
      }

      private void determineStateAndConnect(BlockRailBase.Rail rail) {
         this.connectedPositions.add(rail.pos);
         BlockPos blockPos = this.pos.north();
         BlockPos blockPos2 = this.pos.south();
         BlockPos blockPos3 = this.pos.west();
         BlockPos blockPos4 = this.pos.east();
         boolean flag = this.isInConnectedList(blockPos);
         boolean flag2 = this.isInConnectedList(blockPos2);
         boolean flag3 = this.isInConnectedList(blockPos3);
         boolean flag4 = this.isInConnectedList(blockPos4);
         BlockRailBase.EnumRailDirection enumRailDirection = null;
         if (flag || flag2) {
            enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         }

         if (flag3 || flag4) {
            enumRailDirection = BlockRailBase.EnumRailDirection.EAST_WEST;
         }

         if (!this.isPowered) {
            if (flag2 && flag4 && !flag && !flag3) {
               enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_EAST;
            }

            if (flag2 && flag3 && !flag && !flag4) {
               enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_WEST;
            }

            if (flag && flag3 && !flag2 && !flag4) {
               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_WEST;
            }

            if (flag && flag4 && !flag2 && !flag3) {
               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_EAST;
            }
         }

         if (enumRailDirection == BlockRailBase.EnumRailDirection.NORTH_SOUTH) {
            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_NORTH;
            }

            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos2.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_SOUTH;
            }
         }

         if (enumRailDirection == BlockRailBase.EnumRailDirection.EAST_WEST) {
            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos4.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_EAST;
            }

            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos3.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_WEST;
            }
         }

         if (enumRailDirection == null) {
            enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         }

         this.state = this.state.withProperty(this.block.getShapeProperty(), enumRailDirection);
         this.world.setBlockState(this.pos, this.state, 3);
      }

      public Rail(World world, BlockPos pos, IBlockState iBlockState) {
         this.world = world;
         this.pos = pos;
         this.state = iBlockState;
         this.block = (BlockRailBase)iBlockState.getBlock();
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(BlockRailBase.this.getShapeProperty());
         this.isPowered = this.block.isPowered;
         this.updateConnectedRails(enumRailDirection);
      }

      private boolean tryConnectTo(BlockPos blockPos) {
         BlockRailBase.Rail rail = this.findRailAt(blockPos);
         if (rail == null) {
            return false;
         } else {
            rail.refreshConnectedRails();
            return rail.canConnectTo(this);
         }
      }

      private boolean canConnectTo(BlockRailBase.Rail rail) {
         return this.isConnectedTo(rail) || this.connectedPositions.size() != 2;
      }

      public BlockRailBase.Rail determineAndUpdateState(boolean flag, boolean flag2) {
         BlockPos blockPos = this.pos.north();
         BlockPos blockPos2 = this.pos.south();
         BlockPos blockPos3 = this.pos.west();
         BlockPos blockPos4 = this.pos.east();
         boolean flag3 = this.tryConnectTo(blockPos);
         boolean flag4 = this.tryConnectTo(blockPos2);
         boolean flag5 = this.tryConnectTo(blockPos3);
         boolean flag6 = this.tryConnectTo(blockPos4);
         BlockRailBase.EnumRailDirection enumRailDirection = null;
         if ((flag3 || flag4) && !flag5 && !flag6) {
            enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         }

         if ((flag5 || flag6) && !flag3 && !flag4) {
            enumRailDirection = BlockRailBase.EnumRailDirection.EAST_WEST;
         }

         if (!this.isPowered) {
            if (flag4 && flag6 && !flag3 && !flag5) {
               enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_EAST;
            }

            if (flag4 && flag5 && !flag3 && !flag6) {
               enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_WEST;
            }

            if (flag3 && flag5 && !flag4 && !flag6) {
               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_WEST;
            }

            if (flag3 && flag6 && !flag4 && !flag5) {
               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_EAST;
            }
         }

         if (enumRailDirection == null) {
            if (flag3 || flag4) {
               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
            }

            if (flag5 || flag6) {
               enumRailDirection = BlockRailBase.EnumRailDirection.EAST_WEST;
            }

            if (!this.isPowered) {
               if (flag) {
                  if (flag4 && flag6) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_EAST;
                  }

                  if (flag5 && flag4) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_WEST;
                  }

                  if (flag6 && flag3) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_EAST;
                  }

                  if (flag3 && flag5) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_WEST;
                  }
               } else {
                  if (flag3 && flag5) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_WEST;
                  }

                  if (flag6 && flag3) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_EAST;
                  }

                  if (flag5 && flag4) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_WEST;
                  }

                  if (flag4 && flag6) {
                     enumRailDirection = BlockRailBase.EnumRailDirection.SOUTH_EAST;
                  }
               }
            }
         }

         if (enumRailDirection == BlockRailBase.EnumRailDirection.NORTH_SOUTH) {
            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_NORTH;
            }

            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos2.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_SOUTH;
            }
         }

         if (enumRailDirection == BlockRailBase.EnumRailDirection.EAST_WEST) {
            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos4.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_EAST;
            }

            if (BlockRailBase.isRailBlock(this.world.getBlockState(blockPos3.up()))) {
               enumRailDirection = BlockRailBase.EnumRailDirection.ASCENDING_WEST;
            }
         }

         if (enumRailDirection == null) {
            enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         }

         this.updateConnectedRails(enumRailDirection);
         this.state = this.state.withProperty(this.block.getShapeProperty(), enumRailDirection);
         if (flag2 || this.world.getBlockState(this.pos) != this.state) {
            this.world.setBlockState(this.pos, this.state, 3);

            for (BlockPos blockPos5 : this.connectedPositions) {
               BlockRailBase.Rail rail = this.findRailAt(blockPos5);
               if (rail != null) {
                  rail.refreshConnectedRails();
                  if (rail.canConnectTo(this)) {
                     rail.determineStateAndConnect(this);
                  }
               }
            }
         }

         return this;
      }

      public int countAdjacentRails() {
         int n = 0;

         for (Object object : EnumFacing.Plane.HORIZONTAL) {
            if (this.hasRailAt(this.pos.offset((EnumFacing)object))) {
               n++;
            }
         }

         return n;
      }

      private boolean isInConnectedList(BlockPos blockPos) {
         for (BlockPos blockPos2 : this.connectedPositions) {
            if (blockPos2.getX() == blockPos.getX() && blockPos2.getZ() == blockPos.getZ()) {
               return true;
            }
         }

         return false;
      }

      private boolean isConnectedTo(BlockRailBase.Rail rail) {
         return this.isInConnectedList(rail.pos);
      }

      private boolean hasRailAt(BlockPos blockPos) {
         return BlockRailBase.isRailBlock(this.world.getBlockState(blockPos))
            || BlockRailBase.isRailBlock(this.world.getBlockState(blockPos.up()))
            || BlockRailBase.isRailBlock(this.world.getBlockState(blockPos.down()));
      }

      private BlockRailBase.Rail findRailAt(BlockPos blockPos) {
         IBlockState iBlockState = this.world.getBlockState(blockPos);
         if (BlockRailBase.isRailBlock(iBlockState)) {
            return BlockRailBase.this.new Rail(this.world, blockPos, iBlockState);
         } else {
            BlockPos blockPos2 = blockPos.up();
            iBlockState = this.world.getBlockState(blockPos2);
            if (BlockRailBase.isRailBlock(iBlockState)) {
               return BlockRailBase.this.new Rail(this.world, blockPos2, iBlockState);
            } else {
               blockPos2 = blockPos.down();
               iBlockState = this.world.getBlockState(blockPos2);
               return BlockRailBase.isRailBlock(iBlockState) ? BlockRailBase.this.new Rail(this.world, blockPos2, iBlockState) : null;
            }
         }
      }

      private void refreshConnectedRails() {
         for (int i = 0; i < this.connectedPositions.size(); i++) {
            BlockRailBase.Rail rail = this.findRailAt((BlockPos)this.connectedPositions.get(i));
            if (rail != null && rail.isConnectedTo(this)) {
               this.connectedPositions.set(i, rail.pos);
            } else {
               this.connectedPositions.remove(i--);
            }
         }
      }

      public IBlockState getBlockState() {
         return this.state;
      }
   }
}
