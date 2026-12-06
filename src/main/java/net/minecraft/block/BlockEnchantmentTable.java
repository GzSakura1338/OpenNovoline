package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockEnchantmentTable extends BlockContainer {
   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public BlockEnchantmentTable() {
      super(Material.rock, MapColor.redColor);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
      this.setLightOpacity(0);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      super.randomDisplayTick(world, blockPos, iBlockState, random);

      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            if (i > -2 && i < 2 && j == -1) {
               j = 2;
            }

            if (random.nextInt(16) == 0) {
               for (int k = 0; k <= 1; k++) {
                  BlockPos blockPos2 = blockPos.add(i, k, j);
                  if (world.getBlockState(blockPos2).getBlock() == Blocks.bookshelf) {
                     if (!world.isAirBlock(blockPos.add(i / 2, 0, j / 2))) {
                        break;
                     }

                     world.spawnParticle(
                        EnumParticleTypes.ENCHANTMENT_TABLE,
                        blockPos.getX() + 0.5,
                        blockPos.getY() + 2.0,
                        blockPos.getZ() + 0.5,
                        i + random.nextFloat() - 0.5,
                        k - random.nextFloat() - 1.0F,
                        j + random.nextFloat() - 0.5
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!world.isRemote) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityEnchantmentTable) {
            entityPlayer.displayGui((TileEntityEnchantmentTable)tileEntity);
         }
      }

      return true;
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntityEnchantmentTable();
   }

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      super.onBlockPlacedBy(world, blockPos, iBlockState, entityLivingBase, itemStack);
      if (itemStack.hasDisplayName()) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityEnchantmentTable) {
            ((TileEntityEnchantmentTable)tileEntity).setCustomName(itemStack.getDisplayName());
         }
      }
   }
}
