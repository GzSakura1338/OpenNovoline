package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

public class BlockFire extends Block {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 15);
   public static final PropertyBool FLIP = PropertyBool.create("flip");
   public static final PropertyBool ALT = PropertyBool.create("alt");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyInteger UPPER = PropertyInteger.create("upper", 0, 2);
   private final Map<Block, Integer> flammabilities;
   private final Map<Block, Integer> encouragements = Maps.<Block, Integer>newIdentityHashMap();

   public BlockFire() {
      super(Material.fire);
      this.flammabilities = Maps.<Block, Integer>newIdentityHashMap();
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(AGE, 0)
            .withProperty(FLIP, Boolean.FALSE)
            .withProperty(ALT, Boolean.FALSE)
            .withProperty(NORTH, Boolean.FALSE)
            .withProperty(EAST, Boolean.FALSE)
            .withProperty(SOUTH, Boolean.FALSE)
            .withProperty(WEST, Boolean.FALSE)
            .withProperty(UPPER, 0)
      );
      this.setTickRandomly(true);
   }

   @Override
   public boolean isCollidable() {
      return false;
   }

   private int getNeighborEncouragement(World world, BlockPos blockPos) {
      if (!world.isAirBlock(blockPos)) {
         return 0;
      } else {
         int n = 0;

         for (EnumFacing enumFacing : EnumFacing.values()) {
            n = Math.max(this.getEncouragement(world.getBlockState(blockPos.offset(enumFacing)).getBlock()), n);
         }

         return n;
      }
   }

   public boolean canCatchFire(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return this.getEncouragement(iBlockAccess.getBlockState(blockPos).getBlock()) > 0;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      if (!World.doesBlockHaveSolidTopSurface(iBlockAccess, blockPos.down()) && !Blocks.fire.canCatchFire(iBlockAccess, blockPos.down())) {
         boolean flag = (n + n2 + n3 & 1) == 1;
         boolean flag2 = (n / 2 + n2 / 2 + n3 / 2 & 1) == 1;
         int n4 = 0;
         if (this.canCatchFire(iBlockAccess, blockPos.up())) {
            n4 = flag ? 1 : 2;
         }

         return iBlockState.withProperty(NORTH, this.canCatchFire(iBlockAccess, blockPos.north()))
            .withProperty(EAST, this.canCatchFire(iBlockAccess, blockPos.east()))
            .withProperty(SOUTH, this.canCatchFire(iBlockAccess, blockPos.south()))
            .withProperty(WEST, this.canCatchFire(iBlockAccess, blockPos.west()))
            .withProperty(UPPER, n4)
            .withProperty(FLIP, flag2)
            .withProperty(ALT, flag);
      } else {
         return this.getDefaultState();
      }
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return MapColor.tntColor;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) || this.canNeighborCatchFire(world, blockPos);
   }

   private int getEncouragement(Block block) {
      Integer integer = (Integer)this.encouragements.get(block);
      return integer == null ? 0 : integer;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !this.canNeighborCatchFire(world, blockPos)) {
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (world.getGameRules().getBoolean("doFireTick")) {
         if (!this.canPlaceBlockAt(world, blockPos)) {
            world.setBlockToAir(blockPos);
         }

         Block block = world.getBlockState(blockPos.down()).getBlock();
         boolean flag = block == Blocks.netherrack;
         if (world.provider instanceof WorldProviderEnd && block == Blocks.bedrock) {
            flag = true;
         }

         if (!flag && world.isRaining() && this.canDie(world, blockPos)) {
            world.setBlockToAir(blockPos);
         } else {
            int n = (Integer)iBlockState.getValue(AGE);
            if (n < 15) {
               iBlockState = iBlockState.withProperty(AGE, n + random.nextInt(3) / 2);
               world.setBlockState(blockPos, iBlockState, 4);
            }

            world.scheduleUpdate(blockPos, this, this.tickRate(world) + random.nextInt(10));
            if (!flag) {
               if (!this.canNeighborCatchFire(world, blockPos)) {
                  if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) || n > 3) {
                     world.setBlockToAir(blockPos);
                  }

                  return;
               }

               if (!this.canCatchFire(world, blockPos.down()) && n == 15 && random.nextInt(4) == 0) {
                  world.setBlockToAir(blockPos);
                  return;
               }
            }

            boolean flag2 = world.isBlockinHighHumidity(blockPos);
            int n2 = 0;
            if (flag2) {
               n2 = -50;
            }

            this.catchOnFire(world, blockPos.east(), 300 + n2, random, n);
            this.catchOnFire(world, blockPos.west(), 300 + n2, random, n);
            this.catchOnFire(world, blockPos.down(), 250 + n2, random, n);
            this.catchOnFire(world, blockPos.up(), 250 + n2, random, n);
            this.catchOnFire(world, blockPos.north(), 300 + n2, random, n);
            this.catchOnFire(world, blockPos.south(), 300 + n2, random, n);

            for (int i = -1; i <= 1; i++) {
               for (int j = -1; j <= 1; j++) {
                  for (int k = -1; k <= 4; k++) {
                     if (i != 0 || k != 0 || j != 0) {
                        int n3 = 100;
                        if (k > 1) {
                           n3 += (k - 1) * 100;
                        }

                        BlockPos blockPos2 = blockPos.add(i, k, j);
                        int n4 = this.getNeighborEncouragement(world, blockPos2);
                        if (n4 > 0) {
                           int n5 = (n4 + 40 + world.getDifficulty().getDifficultyId() * 7) / (n + 30);
                           if (flag2) {
                              n5 /= 2;
                           }

                           if (n5 > 0 && random.nextInt(n3) <= n5 && (!world.isRaining() || !this.canDie(world, blockPos2))) {
                              int n6 = n + random.nextInt(5) / 4;
                              if (n6 > 15) {
                                 n6 = 15;
                              }

                              world.setBlockState(blockPos2, iBlockState.withProperty(AGE, n6), 3);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private int getFlammability(Block block) {
      Integer integer = (Integer)this.flammabilities.get(block);
      return integer == null ? 0 : integer;
   }

   @Override
   public boolean requiresUpdates() {
      return false;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, AGE, NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT);
   }

   @Override
   public int tickRate(World world) {
      return 30;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(AGE, n);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(AGE);
   }

   public void setFireInfo(Block block, int n, int n2) {
      this.encouragements.put(block, n);
      this.flammabilities.put(block, n2);
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (world.provider.getDimensionId() > 0 || !Blocks.portal.tryPlacePortal(world, blockPos)) {
         if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !this.canNeighborCatchFire(world, blockPos)) {
            world.setBlockToAir(blockPos);
         } else {
            world.scheduleUpdate(blockPos, this, this.tickRate(world) + world.rand.nextInt(10));
         }
      }
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   private boolean canNeighborCatchFire(World world, BlockPos blockPos) {
      for (EnumFacing enumFacing : EnumFacing.values()) {
         if (this.canCatchFire(world, blockPos.offset(enumFacing))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (random.nextInt(24) == 0) {
         world.playSound(blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, "fire.fire", 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
      }

      if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !Blocks.fire.canCatchFire(world, blockPos.down())) {
         if (Blocks.fire.canCatchFire(world, blockPos.west())) {
            for (int i = 0; i < 2; i++) {
               double d = blockPos.getX() + random.nextDouble() * 0.1F;
               double d2 = blockPos.getY() + random.nextDouble();
               double d3 = blockPos.getZ() + random.nextDouble();
               world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, d2, d3, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canCatchFire(world, blockPos.east())) {
            for (int j = 0; j < 2; j++) {
               double d4 = blockPos.getX() + 1 - random.nextDouble() * 0.1F;
               double d5 = blockPos.getY() + random.nextDouble();
               double d6 = blockPos.getZ() + random.nextDouble();
               world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d4, d5, d6, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canCatchFire(world, blockPos.north())) {
            for (int k = 0; k < 2; k++) {
               double d7 = blockPos.getX() + random.nextDouble();
               double d8 = blockPos.getY() + random.nextDouble();
               double d9 = blockPos.getZ() + random.nextDouble() * 0.1F;
               world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d7, d8, d9, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canCatchFire(world, blockPos.south())) {
            for (int l = 0; l < 2; l++) {
               double d10 = blockPos.getX() + random.nextDouble();
               double d11 = blockPos.getY() + random.nextDouble();
               double d12 = blockPos.getZ() + 1 - random.nextDouble() * 0.1F;
               world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d10, d11, d12, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canCatchFire(world, blockPos.up())) {
            for (int m = 0; m < 2; m++) {
               double d13 = blockPos.getX() + random.nextDouble();
               double d14 = blockPos.getY() + 1 - random.nextDouble() * 0.1F;
               double d15 = blockPos.getZ() + random.nextDouble();
               world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d13, d14, d15, 0.0, 0.0, 0.0);
            }
         }
      } else {
         for (int index = 0; index < 3; index++) {
            double d16 = blockPos.getX() + random.nextDouble();
            double d17 = blockPos.getY() + random.nextDouble() * 0.5 + 0.5;
            double d18 = blockPos.getZ() + random.nextDouble();
            world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d16, d17, d18, 0.0, 0.0, 0.0);
         }
      }
   }

   private void catchOnFire(World world, BlockPos blockPos, int n, Random random, int n2) {
      int n3 = this.getFlammability(world.getBlockState(blockPos).getBlock());
      if (random.nextInt(n) < n3) {
         IBlockState iBlockState = world.getBlockState(blockPos);
         if (random.nextInt(n2 + 10) < 5 && !world.isRainingAt(blockPos)) {
            int n4 = n2 + random.nextInt(5) / 4;
            if (n4 > 15) {
               n4 = 15;
            }

            world.setBlockState(blockPos, this.getDefaultState().withProperty(AGE, n4), 3);
         } else {
            world.setBlockToAir(blockPos);
         }

         if (iBlockState.getBlock() == Blocks.tnt) {
            Blocks.tnt.onBlockDestroyedByPlayer(world, blockPos, iBlockState.withProperty(BlockTNT.EXPLODE, Boolean.TRUE));
         }
      }
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public boolean canDie(World world, BlockPos blockPos) {
      return world.isRainingAt(blockPos)
         || world.isRainingAt(blockPos.west())
         || world.isRainingAt(blockPos.east())
         || world.isRainingAt(blockPos.north())
         || world.isRainingAt(blockPos.south());
   }
}
