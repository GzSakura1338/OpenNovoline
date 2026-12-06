package net.minecraft.world;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class ChunkCache implements IBlockAccess {
   public boolean hasExtendedLevels;
   public World worldObj;
   public Chunk[][] chunkArray;
   public int chunkZ;
   public int chunkX;

   @Override
   public BiomeGenBase getBiomeGenForCoords(BlockPos blockPos) {
      return this.worldObj.getBiomeGenForCoords(blockPos);
   }

   @Override
   public TileEntity getTileEntity(BlockPos blockPos) {
      int n = (blockPos.getX() >> 4) - this.chunkX;
      int n2 = (blockPos.getZ() >> 4) - this.chunkZ;
      return this.chunkArray[n][n2].getTileEntity(blockPos, Chunk.EnumCreateEntityType.IMMEDIATE);
   }

   public ChunkCache(World world, BlockPos blockPos, BlockPos blockPos2, int n) {
      this.worldObj = world;
      this.chunkX = blockPos.getX() - n >> 4;
      this.chunkZ = blockPos.getZ() - n >> 4;
      int n2 = blockPos2.getX() + n >> 4;
      int n3 = blockPos2.getZ() + n >> 4;
      this.chunkArray = new Chunk[n2 - this.chunkX + 1][n3 - this.chunkZ + 1];
      this.hasExtendedLevels = true;

      for (int i = this.chunkX; i <= n2; i++) {
         for (int j = this.chunkZ; j <= n3; j++) {
            this.chunkArray[i - this.chunkX][j - this.chunkZ] = world.getChunkFromChunkCoords(i, j);
         }
      }

      for (int k = blockPos.getX() >> 4; k <= blockPos2.getX() >> 4; k++) {
         for (int l = blockPos.getZ() >> 4; l <= blockPos2.getZ() >> 4; l++) {
            Chunk chunk = this.chunkArray[k - this.chunkX][l - this.chunkZ];
            if (chunk != null && !chunk.getAreLevelsEmpty(blockPos.getY(), blockPos2.getY())) {
               this.hasExtendedLevels = false;
            }
         }
      }
   }

   @Override
   public boolean isAirBlock(BlockPos blockPos) {
      return this.getBlockState(blockPos).getBlock().getMaterial() == Material.air;
   }

   @Override
   public boolean extendedLevelsInChunkCache() {
      return this.hasExtendedLevels;
   }

   @Override
   public IBlockState getBlockState(BlockPos blockPos) {
      if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
         int n = (blockPos.getX() >> 4) - this.chunkX;
         int n2 = (blockPos.getZ() >> 4) - this.chunkZ;
         if (n >= 0 && n < this.chunkArray.length && n2 >= 0 && n2 < this.chunkArray[n].length) {
            Chunk chunk = this.chunkArray[n][n2];
            if (chunk != null) {
               return chunk.getBlockState(blockPos);
            }
         }
      }

      return Blocks.air.getDefaultState();
   }

   @Override
   public WorldType getWorldType() {
      return this.worldObj.getWorldType();
   }

   @Override
   public int getCombinedLight(BlockPos blockPos, int n) {
      int n2 = this.getLightForExt(EnumSkyBlock.SKY, blockPos);
      int n3 = this.getLightForExt(EnumSkyBlock.BLOCK, blockPos);
      if (n3 < n) {
         n3 = n;
      }

      return n2 << 20 | n3 << 4;
   }

   public int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
      if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
         int n = (blockPos.getX() >> 4) - this.chunkX;
         int n2 = (blockPos.getZ() >> 4) - this.chunkZ;
         return this.chunkArray[n][n2].getLightFor(enumSkyBlock, blockPos);
      } else {
         return enumSkyBlock.defaultLightValue;
      }
   }

   @Override
   public int getStrongPower(BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = this.getBlockState(blockPos);
      return iBlockState.getBlock().getStrongPower(this, blockPos, iBlockState, enumFacing);
   }

   private int getLightForExt(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
      if (enumSkyBlock == EnumSkyBlock.SKY && this.worldObj.provider.getHasNoSky()) {
         return 0;
      } else if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
         if (this.getBlockState(blockPos).getBlock().getUseNeighborBrightness()) {
            int n = 0;

            for (EnumFacing enumFacing : EnumFacing.values()) {
               int n2 = this.getLightFor(enumSkyBlock, blockPos.offset(enumFacing));
               if (n2 > n) {
                  n = n2;
               }

               if (n >= 15) {
                  return n;
               }
            }

            return n;
         } else {
            int n3 = (blockPos.getX() >> 4) - this.chunkX;
            int n4 = (blockPos.getZ() >> 4) - this.chunkZ;
            return this.chunkArray[n3][n4].getLightFor(enumSkyBlock, blockPos);
         }
      } else {
         return enumSkyBlock.defaultLightValue;
      }
   }
}
