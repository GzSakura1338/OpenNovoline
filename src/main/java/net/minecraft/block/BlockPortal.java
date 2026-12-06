package net.minecraft.block;

import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPortal extends BlockBreakable {
   public static final PropertyEnum<EnumFacing.Axis> AXIS = PropertyEnum.create(
      "axis", EnumFacing.Axis.class, Lists.<EnumFacing.Axis>newArrayList(EnumFacing.Axis.X, EnumFacing.Axis.Z)
   );

   public static int getMetaForAxis(EnumFacing.Axis axis) {
      return axis == EnumFacing.Axis.X ? 1 : (axis == EnumFacing.Axis.Z ? 2 : 0);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(AXIS, (n & 3) == 2 ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, AXIS);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.TRANSLUCENT;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return getMetaForAxis(iBlockState.getValue(AXIS));
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      super.updateTick(world, blockPos, iBlockState, random);
      if (world.provider.isSurfaceWorld() && world.getGameRules().getBoolean("doMobSpawning") && random.nextInt(2000) < world.getDifficulty().getDifficultyId()) {
         int n = blockPos.getY();
         BlockPos blockPos2 = blockPos;

         while (!World.doesBlockHaveSolidTopSurface(world, blockPos2) && blockPos2.getY() > 0) {
            blockPos2 = blockPos2.down();
         }

         if (n > 0 && !world.getBlockState(blockPos2.up()).getBlock().isNormalCube()) {
            Entity entity = ItemMonsterPlacer.spawnCreature(world, 57, blockPos2.getX() + 0.5, blockPos2.getY() + 1.1, blockPos2.getZ() + 0.5);
            if (entity != null) {
               entity.timeUntilPortal = entity.getPortalCooldown();
            }
         }
      }
   }

   public BlockPattern.PatternHelper getPortalPattern(World world, BlockPos blockPos) {
      EnumFacing.Axis axis = EnumFacing.Axis.Z;
      BlockPortal.Size size = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.X);
      LoadingCache loadingCache = BlockPattern.createLoadingCache(world, true);
      if (!size.isValid()) {
         axis = EnumFacing.Axis.X;
         size = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.Z);
      }

      if (!size.isValid()) {
         return new BlockPattern.PatternHelper(blockPos, EnumFacing.NORTH, EnumFacing.UP, loadingCache, 1, 1, 1);
      } else {
         int[] nArray = new int[EnumFacing.AxisDirection.values().length];
         EnumFacing enumFacing = size.leftDir.rotateYCCW();
         BlockPos blockPos2 = size.bottomLeft.up(size.getHeight() - 1);

         for (EnumFacing.AxisDirection axisDirection : EnumFacing.AxisDirection.values()) {
            BlockPattern.PatternHelper patternHelper = new BlockPattern.PatternHelper(
               enumFacing.getAxisDirection() == axisDirection ? blockPos2 : blockPos2.offset(size.leftDir, size.getWidth() - 1),
               EnumFacing.getFacingFromAxis(axisDirection, axis),
               EnumFacing.UP,
               loadingCache,
               size.getWidth(),
               size.getHeight(),
               1
            );

            for (int i = 0; i < size.getWidth(); i++) {
               for (int j = 0; j < size.getHeight(); j++) {
                  BlockWorldState blockWorldState = patternHelper.translateOffset(i, j, 1);
                  if (blockWorldState.getBlockState() != null && blockWorldState.getBlockState().getBlock().getMaterial() != Material.air) {
                     nArray[axisDirection.ordinal()]++;
                  }
               }
            }
         }

         EnumFacing.AxisDirection axisDirection2 = EnumFacing.AxisDirection.POSITIVE;

         for (EnumFacing.AxisDirection axisDirection3 : EnumFacing.AxisDirection.values()) {
            if (nArray[axisDirection3.ordinal()] < nArray[axisDirection2.ordinal()]) {
               axisDirection2 = axisDirection3;
            }
         }

         return new BlockPattern.PatternHelper(
            enumFacing.getAxisDirection() == axisDirection2 ? blockPos2 : blockPos2.offset(size.leftDir, size.getWidth() - 1),
            EnumFacing.getFacingFromAxis(axisDirection2, axis),
            EnumFacing.UP,
            loadingCache,
            size.getWidth(),
            size.getHeight(),
            1
         );
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   public boolean tryPlacePortal(World world, BlockPos blockPos) {
      BlockPortal.Size size = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.X);
      if (size.isValid() && size.portalBlockCount == 0) {
         size.placePortalBlocks();
         return true;
      } else {
         BlockPortal.Size size2 = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.Z);
         if (size2.isValid() && size2.portalBlockCount == 0) {
            size2.placePortalBlocks();
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (random.nextInt(100) == 0) {
         world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "portal.portal", 0.5F, random.nextFloat() * 0.4F + 0.8F, false);
      }

      for (int i = 0; i < 4; i++) {
         double d = blockPos.getX() + random.nextFloat();
         double d2 = blockPos.getY() + random.nextFloat();
         double d3 = blockPos.getZ() + random.nextFloat();
         double d4 = (random.nextFloat() - 0.5) * 0.5;
         double d5 = (random.nextFloat() - 0.5) * 0.5;
         double d6 = (random.nextFloat() - 0.5) * 0.5;
         int n = random.nextInt(2) * 2 - 1;
         if (world.getBlockState(blockPos.west()).getBlock() != this && world.getBlockState(blockPos.east()).getBlock() != this) {
            d = blockPos.getX() + 0.5 + 0.25 * n;
            d4 = random.nextFloat() * 2.0F * n;
         } else {
            d3 = blockPos.getZ() + 0.5 + 0.25 * n;
            d6 = random.nextFloat() * 2.0F * n;
         }

         world.spawnParticle(EnumParticleTypes.PORTAL, d, d2, d3, d4, d5, d6);
      }
   }

   public BlockPortal() {
      super(Material.portal, false);
      this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.X));
      this.setTickRandomly(true);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      EnumFacing.Axis axis = iBlockState.getValue(AXIS);
      if (axis == EnumFacing.Axis.X) {
         BlockPortal.Size size = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.X);
         if (!size.isValid() || size.portalBlockCount < size.width * size.height) {
            world.setBlockState(blockPos, Blocks.air.getDefaultState());
         }
      } else if (axis == EnumFacing.Axis.Z) {
         BlockPortal.Size size2 = new BlockPortal.Size(world, blockPos, EnumFacing.Axis.Z);
         if (!size2.isValid() || size2.portalBlockCount < size2.width * size2.height) {
            world.setBlockState(blockPos, Blocks.air.getDefaultState());
         }
      }
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      EnumFacing.Axis axis = null;
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      if (iBlockAccess.getBlockState(blockPos).getBlock() == this) {
         axis = iBlockState.getValue(AXIS);
         if (axis == null) {
            return false;
         }

         if (axis == EnumFacing.Axis.Z && enumFacing != EnumFacing.EAST && enumFacing != EnumFacing.WEST) {
            return false;
         }

         if (axis == EnumFacing.Axis.X && enumFacing != EnumFacing.SOUTH && enumFacing != EnumFacing.NORTH) {
            return false;
         }
      }

      boolean flag = iBlockAccess.getBlockState(blockPos.west()).getBlock() == this && iBlockAccess.getBlockState(blockPos.west(2)).getBlock() != this;
      boolean flag2 = iBlockAccess.getBlockState(blockPos.east()).getBlock() == this && iBlockAccess.getBlockState(blockPos.east(2)).getBlock() != this;
      boolean flag3 = iBlockAccess.getBlockState(blockPos.north()).getBlock() == this && iBlockAccess.getBlockState(blockPos.north(2)).getBlock() != this;
      boolean flag4 = iBlockAccess.getBlockState(blockPos.south()).getBlock() == this && iBlockAccess.getBlockState(blockPos.south(2)).getBlock() != this;
      boolean flag5 = flag || flag2 || axis == EnumFacing.Axis.X;
      boolean flag6 = flag3 || flag4 || axis == EnumFacing.Axis.Z;
      return flag5 && enumFacing == EnumFacing.WEST || flag5 && enumFacing == EnumFacing.EAST || flag6 && enumFacing == EnumFacing.NORTH || flag6 && enumFacing == EnumFacing.SOUTH;
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
      if (entity.ridingEntity == null && entity.riddenByEntity == null) {
         entity.setPortal(blockPos);
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      EnumFacing.Axis axis = iBlockAccess.getBlockState(blockPos).getValue(AXIS);
      float f = 0.125F;
      float f2 = 0.125F;
      if (axis == EnumFacing.Axis.X) {
         f = 0.5F;
      }

      if (axis == EnumFacing.Axis.Z) {
         f2 = 0.5F;
      }

      this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f2, 0.5F + f, 1.0F, 0.5F + f2);
   }

   public static class Size {
      private final EnumFacing.Axis axis;
      private final EnumFacing leftDir;
      private int portalBlockCount = 0;
      private int width;
      private int height;
      private final EnumFacing rightDir;
      private final World world;
      private BlockPos bottomLeft;

      public Size(World world, BlockPos blockPos, EnumFacing.Axis axis) {
         this.world = world;
         this.axis = axis;
         if (axis == EnumFacing.Axis.X) {
            this.rightDir = EnumFacing.EAST;
            this.leftDir = EnumFacing.WEST;
         } else {
            this.rightDir = EnumFacing.NORTH;
            this.leftDir = EnumFacing.SOUTH;
         }

         BlockPos blockPos2 = blockPos;

         while (blockPos.getY() > blockPos2.getY() - 21 && blockPos.getY() > 0 && this.canPlacePortalBlock(world.getBlockState(blockPos.down()).getBlock())) {
            blockPos = blockPos.down();
         }

         int n = this.getDistanceUntilObsidian(blockPos, this.rightDir) - 1;
         if (n >= 0) {
            this.bottomLeft = blockPos.offset(this.rightDir, n);
            this.width = this.getDistanceUntilObsidian(this.bottomLeft, this.leftDir);
            if (this.width < 2 || this.width > 21) {
               this.bottomLeft = null;
               this.width = 0;
            }
         }

         if (this.bottomLeft != null) {
            this.height = this.calculatePortalHeight();
         }
      }

      public int getHeight() {
         return this.height;
      }

      public void placePortalBlocks() {
         for (int i = 0; i < this.width; i++) {
            BlockPos blockPos = this.bottomLeft.offset(this.leftDir, i);

            for (int j = 0; j < this.height; j++) {
               this.world.setBlockState(blockPos.up(j), Blocks.portal.getDefaultState().withProperty(BlockPortal.AXIS, this.axis), 2);
            }
         }
      }

      public int calculatePortalHeight() {
         label56:
         for (this.height = 0; this.height < 21; this.height++) {
            for (int i = 0; i < this.width; i++) {
               BlockPos blockPos = this.bottomLeft.offset(this.leftDir, i).up(this.height);
               Block block = this.world.getBlockState(blockPos).getBlock();
               if (!this.canPlacePortalBlock(block)) {
                  break label56;
               }

               if (block == Blocks.portal) {
                  this.portalBlockCount++;
               }

               if (i == 0) {
                  block = this.world.getBlockState(blockPos.offset(this.rightDir)).getBlock();
                  if (block != Blocks.obsidian) {
                     break label56;
                  }
               } else if (i == this.width - 1) {
                  block = this.world.getBlockState(blockPos.offset(this.leftDir)).getBlock();
                  if (block != Blocks.obsidian) {
                     break label56;
                  }
               }
            }
         }

         for (int j = 0; j < this.width; j++) {
            if (this.world.getBlockState(this.bottomLeft.offset(this.leftDir, j).up(this.height)).getBlock() != Blocks.obsidian) {
               this.height = 0;
               break;
            }
         }

         if (this.height <= 21 && this.height >= 3) {
            return this.height;
         } else {
            this.bottomLeft = null;
            this.width = 0;
            this.height = 0;
            return 0;
         }
      }

      public int getDistanceUntilObsidian(BlockPos blockPos, EnumFacing enumFacing) {
         int n;
         for (n = 0; n < 22; n++) {
            BlockPos blockPos2 = blockPos.offset(enumFacing, n);
            if (!this.canPlacePortalBlock(this.world.getBlockState(blockPos2).getBlock()) || this.world.getBlockState(blockPos2.down()).getBlock() != Blocks.obsidian) {
               break;
            }
         }

         Block block = this.world.getBlockState(blockPos.offset(enumFacing, n)).getBlock();
         return block == Blocks.obsidian ? n : 0;
      }

      public boolean canPlacePortalBlock(Block block) {
         return block.blockMaterial == Material.air || block == Blocks.fire || block == Blocks.portal;
      }

      public int getWidth() {
         return this.width;
      }

      public boolean isValid() {
         return this.bottomLeft != null && this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
      }
   }
}
