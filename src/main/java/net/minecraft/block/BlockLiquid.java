package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLiquid extends Block {
   public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 15);

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   public void triggerMixEffects(World world, BlockPos blockPos) {
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      world.playSoundEffect(d + 0.5, d2 + 0.5, d3 + 0.5, "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);

      for (int i = 0; i < 8; i++) {
         world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d + Math.random(), d2 + 1.2, d3 + Math.random(), 0.0, 0.0, 0.0);
      }
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return this.blockMaterial != Material.lava;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.checkForMixing(world, blockPos, iBlockState);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(LEVEL);
   }

   public int getLevel(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockAccess.getBlockState(blockPos).getBlock().getMaterial() == this.blockMaterial ? (Integer)iBlockAccess.getBlockState(blockPos).getValue(LEVEL) : -1;
   }

   public int getEffectiveFlowDecay(IBlockAccess iBlockAccess, BlockPos blockPos) {
      int n = this.getLevel(iBlockAccess, blockPos);
      return n >= 8 ? 0 : n;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, LEVEL);
   }

   @Override
   public int getMixedBrightnessForBlock(IBlockAccess iBlockAccess, BlockPos blockPos) {
      int n = iBlockAccess.getCombinedLight(blockPos, 0);
      int n2 = iBlockAccess.getCombinedLight(blockPos.up(), 0);
      int n3 = n & 0xFF;
      int n4 = n2 & 0xFF;
      int n5 = n >> 16 & 0xFF;
      int n6 = n2 >> 16 & 0xFF;
      return (n3 > n4 ? n3 : n4) | (n5 > n6 ? n5 : n6) << 16;
   }

   public boolean shouldRenderSides(IBlockAccess iBlockAccess, BlockPos blockPos) {
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            IBlockState iBlockState = iBlockAccess.getBlockState(blockPos.add(i, 0, j));
            Block block = iBlockState.getBlock();
            Material material = block.getMaterial();
            if (material != this.blockMaterial && !block.isFullBlock()) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      if (this.blockMaterial == Material.water) {
         int n = (Integer)iBlockState.getValue(LEVEL);
         if (n > 0 && n < 8) {
            if (random.nextInt(64) == 0) {
               world.playSound(d + 0.5, d2 + 0.5, d3 + 0.5, "liquid.water", random.nextFloat() * 0.25F + 0.75F, random.nextFloat() * 1.0F + 0.5F, false);
            }
         } else if (random.nextInt(10) == 0) {
            world.spawnParticle(EnumParticleTypes.SUSPENDED, d + random.nextFloat(), d2 + random.nextFloat(), d3 + random.nextFloat(), 0.0, 0.0, 0.0);
         }
      }

      if (this.blockMaterial == Material.lava
         && world.getBlockState(blockPos.up()).getBlock().getMaterial() == Material.air
         && !world.getBlockState(blockPos.up()).getBlock().isOpaqueCube()) {
         if (random.nextInt(100) == 0) {
            double d4 = d + random.nextFloat();
            double d5 = d2 + this.maxY;
            double d6 = d3 + random.nextFloat();
            world.spawnParticle(EnumParticleTypes.LAVA, d4, d5, d6, 0.0, 0.0, 0.0);
            world.playSound(d4, d5, d6, "liquid.lavapop", 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
         }

         if (random.nextInt(200) == 0) {
            world.playSound(d, d2, d3, "liquid.lava", 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
         }
      }

      if (random.nextInt(10) == 0 && World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
         Material material = world.getBlockState(blockPos.down(2)).getBlock().getMaterial();
         if (!material.blocksMovement() && !material.isLiquid()) {
            double d7 = d + random.nextFloat();
            double d8 = d2 - 1.05;
            double d9 = d3 + random.nextFloat();
            if (this.blockMaterial == Material.water) {
               world.spawnParticle(EnumParticleTypes.DRIP_WATER, d7, d8, d9, 0.0, 0.0, 0.0);
            } else {
               world.spawnParticle(EnumParticleTypes.DRIP_LAVA, d7, d8, d9, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   @Override
   public int getRenderType() {
      return 1;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return this.blockMaterial == Material.water ? EnumWorldBlockLayer.TRANSLUCENT : EnumWorldBlockLayer.SOLID;
   }

   @Override
   public boolean canCollideCheck(IBlockState iBlockState, boolean flag) {
      return flag && (Integer)iBlockState.getValue(LEVEL) == 0;
   }

   public Vec3d getFlowVector(IBlockAccess iBlockAccess, BlockPos blockPos) {
      Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
      int n = this.getEffectiveFlowDecay(iBlockAccess, blockPos);

      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         BlockPos blockPos2 = blockPos.offset((EnumFacing)object);
         int n2 = this.getEffectiveFlowDecay(iBlockAccess, blockPos2);
         if (n2 < 0) {
            if (!iBlockAccess.getBlockState(blockPos2).getBlock().getMaterial().blocksMovement()) {
               n2 = this.getEffectiveFlowDecay(iBlockAccess, blockPos2.down());
               if (n2 >= 0) {
                  int n3 = n2 - (n - 8);
                  vec3d = vec3d.computeVec3d2((blockPos2.getX() - blockPos.getX()) * n3, (blockPos2.getY() - blockPos.getY()) * n3, (blockPos2.getZ() - blockPos.getZ()) * n3);
               }
            }
         } else if (n2 >= 0) {
            int n4 = n2 - n;
            vec3d = vec3d.computeVec3d2((blockPos2.getX() - blockPos.getX()) * n4, (blockPos2.getY() - blockPos.getY()) * n4, (blockPos2.getZ() - blockPos.getZ()) * n4);
         }
      }

      if ((Integer)iBlockAccess.getBlockState(blockPos).getValue(LEVEL) >= 8) {
         for (Object object2 : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos3 = blockPos.offset((EnumFacing)object2);
            if (this.isBlockSolid(iBlockAccess, blockPos3, (EnumFacing)object2) || this.isBlockSolid(iBlockAccess, blockPos3.up(), (EnumFacing)object2)) {
               vec3d = vec3d.getVec3d().computeVec3d2(0.0, -6.0, 0.0);
               break;
            }
         }
      }

      return vec3d.getVec3d();
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return this.blockMaterial == Material.water ? BiomeColorHelper.getWaterColorAtPos(iBlockAccess, blockPos) : 16777215;
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return iBlockAccess.getBlockState(blockPos).getBlock().getMaterial() != this.blockMaterial
         && (enumFacing == EnumFacing.UP || super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing));
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(LEVEL, n);
   }

   public static float getLiquidHeightPercent(int n) {
      if (n >= 8) {
         n = 0;
      }

      return (n + 1) / 9.0F;
   }

   public static double getFlowDirection(IBlockAccess iBlockAccess, BlockPos blockPos, Material material) {
      Vec3d vec3d = getFlowingBlock(material).getFlowVector(iBlockAccess, blockPos);
      return vec3d.doubleValue == 0.0 && vec3d.doubleValue2 == 0.0 ? -1000.0 : MathHelper.atan2(vec3d.doubleValue2, vec3d.doubleValue) - (Math.PI / 2);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return null;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public static BlockStaticLiquid getStaticBlock(Material material) {
      if (material == Material.water) {
         return Blocks.water;
      } else if (material == Material.lava) {
         return Blocks.lava;
      } else {
         throw new IllegalArgumentException("Invalid material");
      }
   }

   @Override
   public int tickRate(World world) {
      return this.blockMaterial == Material.water ? 5 : (this.blockMaterial == Material.lava ? (world.provider.getHasNoSky() ? 10 : 30) : 0);
   }

   @Override
   public Vec3d modifyAcceleration(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
      return vec3d.computeVec3d(this.getFlowVector(world, blockPos));
   }

   public boolean checkForMixing(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.blockMaterial == Material.lava) {
         boolean flag = false;

         for (EnumFacing enumFacing : EnumFacing.values()) {
            if (enumFacing != EnumFacing.DOWN && world.getBlockState(blockPos.offset(enumFacing)).getBlock().getMaterial() == Material.water) {
               flag = true;
               break;
            }
         }

         if (flag) {
            Integer integer = iBlockState.getValue(LEVEL);
            if (integer == 0) {
               world.setBlockState(blockPos, Blocks.obsidian.getDefaultState());
               this.triggerMixEffects(world, blockPos);
               return true;
            }

            if (integer <= 4) {
               world.setBlockState(blockPos, Blocks.cobblestone.getDefaultState());
               this.triggerMixEffects(world, blockPos);
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      this.checkForMixing(world, blockPos, iBlockState);
   }

   public BlockLiquid(Material material) {
      super(material);
      this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.setTickRandomly(true);
   }

   public static BlockDynamicLiquid getFlowingBlock(Material material) {
      if (material == Material.water) {
         return Blocks.flowing_water;
      } else if (material == Material.lava) {
         return Blocks.flowing_lava;
      } else {
         throw new IllegalArgumentException("Invalid material");
      }
   }

   @Override
   public boolean isBlockSolid(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      Material material = iBlockAccess.getBlockState(blockPos).getBlock().getMaterial();
      return material != this.blockMaterial && (enumFacing == EnumFacing.UP || material != Material.ice && super.isBlockSolid(iBlockAccess, blockPos, enumFacing));
   }
}
