package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockRedstoneOre extends Block {
   private final boolean isOn;

   private void spawnParticles(World world, BlockPos blockPos) {
      Random random = world.rand;

      for (int i = 0; i < 6; i++) {
         double d = blockPos.getX() + random.nextFloat();
         double d2 = blockPos.getY() + random.nextFloat();
         double d3 = blockPos.getZ() + random.nextFloat();
         if (i == 0 && !world.getBlockState(blockPos.up()).getBlock().isOpaqueCube()) {
            d2 = blockPos.getY() + 0.0625 + 1.0;
         }

         if (i == 1 && !world.getBlockState(blockPos.down()).getBlock().isOpaqueCube()) {
            d2 = blockPos.getY() - 0.0625;
         }

         if (i == 2 && !world.getBlockState(blockPos.south()).getBlock().isOpaqueCube()) {
            d3 = blockPos.getZ() + 0.0625 + 1.0;
         }

         if (i == 3 && !world.getBlockState(blockPos.north()).getBlock().isOpaqueCube()) {
            d3 = blockPos.getZ() - 0.0625;
         }

         if (i == 4 && !world.getBlockState(blockPos.east()).getBlock().isOpaqueCube()) {
            d = blockPos.getX() + 0.0625 + 1.0;
         }

         if (i == 5 && !world.getBlockState(blockPos.west()).getBlock().isOpaqueCube()) {
            d = blockPos.getX() - 0.0625;
         }

         if (d < blockPos.getX() || d > blockPos.getX() + 1 || d2 < 0.0 || d2 > blockPos.getY() + 1 || d3 < blockPos.getZ() || d3 > blockPos.getZ() + 1) {
            world.spawnParticle(EnumParticleTypes.REDSTONE, d, d2, d3, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
      this.activate(world, blockPos);
      super.onBlockClicked(world, blockPos, entityPlayer);
   }

   @Override
   public int quantityDroppedWithBonus(int n, Random random) {
      return this.quantityDropped(random) + random.nextInt(n + 1);
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, Entity entity) {
      this.activate(world, blockPos);
      super.onEntityCollidedWithBlock(world, blockPos, entity);
   }

   @Override
   public int quantityDropped(Random random) {
      return 4 + random.nextInt(2);
   }

   private void activate(World world, BlockPos blockPos) {
      this.spawnParticles(world, blockPos);
      if (this == Blocks.redstone_ore) {
         world.setBlockState(blockPos, Blocks.lit_redstone_ore.getDefaultState());
      }
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.redstone;
   }

   @Override
   public ItemStack createStackedBlock(IBlockState iBlockState) {
      return new ItemStack(Blocks.redstone_ore);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (this == Blocks.lit_redstone_ore) {
         world.setBlockState(blockPos, Blocks.redstone_ore.getDefaultState());
      }
   }

   @Override
   public int tickRate(World world) {
      return 30;
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, n);
      if (this.getItemDropped(iBlockState, world.rand, n) != Item.getItemFromBlock(this)) {
         int n2 = 1 + world.rand.nextInt(5);
         this.dropXpOnBlockBreak(world, blockPos, n2);
      }
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (this.isOn) {
         this.spawnParticles(world, blockPos);
      }
   }

   public BlockRedstoneOre(boolean flag) {
      super(Material.rock);
      if (flag) {
         this.setTickRandomly(true);
      }

      this.isOn = flag;
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      this.activate(world, blockPos);
      return super.onBlockActivated(world, blockPos, iBlockState, entityPlayer, enumFacing, f, f2, f3);
   }
}
