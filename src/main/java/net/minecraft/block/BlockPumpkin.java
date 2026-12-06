package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.block.state.pattern.FactoryBlockPattern;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockPumpkin extends BlockDirectional {
   private static final Predicate<IBlockState> PUMPKIN_PREDICATE = new Predicate<IBlockState>() {
      public boolean apply(IBlockState iBlockState) {
         return iBlockState != null && (iBlockState.getBlock() == Blocks.pumpkin || iBlockState.getBlock() == Blocks.lit_pumpkin);
      }
   };
   private BlockPattern snowmanBasePattern;
   private BlockPattern golemBasePattern;
   private BlockPattern golemPattern;
   private BlockPattern snowmanPattern;

   public BlockPattern getGolemBasePattern() {
      if (this.golemBasePattern == null) {
         this.golemBasePattern = FactoryBlockPattern.start()
            .aisle("~ ~", "###", "~#~")
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block)))
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.golemBasePattern;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.onBlockAdded(world, blockPos, iBlockState);
      this.trySpawnGolem(world, blockPos);
   }

   public BlockPattern getSnowmanPattern() {
      if (this.snowmanPattern == null) {
         this.snowmanPattern = FactoryBlockPattern.start()
            .aisle("^", "#", "#")
            .where('^', BlockWorldState.hasState(PUMPKIN_PREDICATE))
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow)))
            .build();
      }

      return this.snowmanPattern;
   }

   public boolean canDispenserPlace(World world, BlockPos blockPos) {
      return this.getSnowmanBasePattern().match(world, blockPos) != null || this.getGolemBasePattern().match(world, blockPos) != null;
   }

   public BlockPattern getGolemPattern() {
      if (this.golemPattern == null) {
         this.golemPattern = FactoryBlockPattern.start()
            .aisle("~^~", "###", "~#~")
            .where('^', BlockWorldState.hasState(PUMPKIN_PREDICATE))
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block)))
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.golemPattern;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState().withProperty(BlockDirectional.FACING, entityLivingBase.getHorizontalFacing().getOpposite());
   }

   public BlockPumpkin() {
      super(Material.gourd, MapColor.adobeColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(BlockDirectional.FACING, EnumFacing.NORTH));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(BlockDirectional.FACING, EnumFacing.getHorizontal(n));
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos).getBlock().blockMaterial.isReplaceable() && World.doesBlockHaveSolidTopSurface(world, blockPos.down());
   }

   private void trySpawnGolem(World world, BlockPos blockPos) {
      BlockPattern.PatternHelper patternHelper;
      if ((patternHelper = this.getSnowmanPattern().match(world, blockPos)) != null) {
         for (int i = 0; i < this.getSnowmanPattern().getThumbLength(); i++) {
            BlockWorldState blockWorldState = patternHelper.translateOffset(0, i, 0);
            world.setBlockState(blockWorldState.getPos(), Blocks.air.getDefaultState(), 2);
         }

         EntitySnowman entitySnowman = new EntitySnowman(world);
         BlockPos blockPos2 = patternHelper.translateOffset(0, 2, 0).getPos();
         entitySnowman.setLocationAndAngles(blockPos2.getX() + 0.5, blockPos2.getY() + 0.05, blockPos2.getZ() + 0.5, 0.0F, 0.0F);
         world.spawnEntityInWorld(entitySnowman);

         for (int j = 0; j < 120; j++) {
            world.spawnParticle(
               EnumParticleTypes.SNOW_SHOVEL,
               blockPos2.getX() + world.rand.nextDouble(),
               blockPos2.getY() + world.rand.nextDouble() * 2.5,
               blockPos2.getZ() + world.rand.nextDouble(),
               0.0,
               0.0,
               0.0
            );
         }

         for (int k = 0; k < this.getSnowmanPattern().getThumbLength(); k++) {
            BlockWorldState blockWorldState2 = patternHelper.translateOffset(0, k, 0);
            world.notifyNeighborsRespectDebug(blockWorldState2.getPos(), Blocks.air);
         }
      } else if ((patternHelper = this.getGolemPattern().match(world, blockPos)) != null) {
         for (int l = 0; l < this.getGolemPattern().getPalmLength(); l++) {
            for (int m = 0; m < this.getGolemPattern().getThumbLength(); m++) {
               world.setBlockState(patternHelper.translateOffset(l, m, 0).getPos(), Blocks.air.getDefaultState(), 2);
            }
         }

         BlockPos pos = patternHelper.translateOffset(1, 2, 0).getPos();
         EntityIronGolem entityIronGolem = new EntityIronGolem(world);
         entityIronGolem.setPlayerCreated(true);
         entityIronGolem.setLocationAndAngles(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, 0.0F, 0.0F);
         world.spawnEntityInWorld(entityIronGolem);

         for (int index = 0; index < 120; index++) {
            world.spawnParticle(
               EnumParticleTypes.SNOWBALL,
               pos.getX() + world.rand.nextDouble(),
               pos.getY() + world.rand.nextDouble() * 3.9,
               pos.getZ() + world.rand.nextDouble(),
               0.0,
               0.0,
               0.0
            );
         }

         for (int index2 = 0; index2 < this.getGolemPattern().getPalmLength(); index2++) {
            for (int index3 = 0; index3 < this.getGolemPattern().getThumbLength(); index3++) {
               BlockWorldState blockWorldState3 = patternHelper.translateOffset(index2, index3, 0);
               world.notifyNeighborsRespectDebug(blockWorldState3.getPos(), Blocks.air);
            }
         }
      }
   }

   public BlockPattern getSnowmanBasePattern() {
      if (this.snowmanBasePattern == null) {
         this.snowmanBasePattern = FactoryBlockPattern.start()
            .aisle(" ", "#", "#")
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow)))
            .build();
      }

      return this.snowmanBasePattern;
   }
}
