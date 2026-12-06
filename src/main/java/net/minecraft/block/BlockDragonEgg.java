package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDragonEgg extends Block {
   @Override
   public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
      this.teleport(world, blockPos);
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return null;
   }

   @Override
   public int tickRate(World world) {
      return 5;
   }

   private void teleport(World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() == this) {
         for (int i = 0; i < 1000; i++) {
            BlockPos blockPos2 = blockPos.add(
               world.rand.nextInt(16) - world.rand.nextInt(16), world.rand.nextInt(8) - world.rand.nextInt(8), world.rand.nextInt(16) - world.rand.nextInt(16)
            );
            if (world.getBlockState(blockPos2).getBlock().blockMaterial == Material.air) {
               if (world.isRemote) {
                  for (int j = 0; j < 128; j++) {
                     double d = world.rand.nextDouble();
                     float f = (world.rand.nextFloat() - 0.5F) * 0.2F;
                     float f2 = (world.rand.nextFloat() - 0.5F) * 0.2F;
                     float f3 = (world.rand.nextFloat() - 0.5F) * 0.2F;
                     double d2 = blockPos2.getX() + (blockPos.getX() - blockPos2.getX()) * d + (world.rand.nextDouble() - 0.5) * 1.0 + 0.5;
                     double d3 = blockPos2.getY() + (blockPos.getY() - blockPos2.getY()) * d + world.rand.nextDouble() * 1.0 - 0.5;
                     double d4 = blockPos2.getZ() + (blockPos.getZ() - blockPos2.getZ()) * d + (world.rand.nextDouble() - 0.5) * 1.0 + 0.5;
                     world.spawnParticle(EnumParticleTypes.PORTAL, d2, d3, d4, f, f2, f3);
                  }
               } else {
                  world.setBlockState(blockPos2, iBlockState, 2);
                  world.setBlockToAir(blockPos);
               }

               return;
            }
         }
      }
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      this.teleport(world, blockPos);
      return true;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return true;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      world.scheduleUpdate(blockPos, this, this.tickRate(world));
   }

   private void checkFall(World world, BlockPos blockPos) {
      if (BlockFalling.canFallInto(world, blockPos.down()) && blockPos.getY() >= 0) {
         if (!BlockFalling.fallInstantly && world.isAreaLoaded(blockPos.add(-32, -32, -32), blockPos.add(32, 32, 32))) {
            world.spawnEntityInWorld(new EntityFallingBlock(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, this.getDefaultState()));
         } else {
            world.setBlockToAir(blockPos);
            BlockPos blockPos2 = blockPos;

            while (BlockFalling.canFallInto(world, blockPos2) && blockPos2.getY() > 0) {
               blockPos2 = blockPos2.down();
            }

            if (blockPos2.getY() > 0) {
               world.setBlockState(blockPos2, this.getDefaultState(), 2);
            }
         }
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      this.checkFall(world, blockPos);
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      world.scheduleUpdate(blockPos, this, this.tickRate(world));
   }

   public BlockDragonEgg() {
      super(Material.dragonEgg, MapColor.blackColor);
      this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
   }
}
