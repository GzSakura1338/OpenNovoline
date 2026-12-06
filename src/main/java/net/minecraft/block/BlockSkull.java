package net.minecraft.block;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.block.state.pattern.FactoryBlockPattern;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSkull extends BlockContainer {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", Predicates.alwaysTrue());
   public static final PropertyBool NODROP = PropertyBool.create("nodrop");
   private static final Predicate<BlockWorldState> IS_WITHER_SKELETON = blockWorldState -> blockWorldState.getBlockState() != null
      && blockWorldState.getBlockState().getBlock() == Blocks.skull
      && blockWorldState.getTileEntity() instanceof TileEntitySkull
      && ((TileEntitySkull)blockWorldState.getTileEntity()).getSkullType() == 1;
   private BlockPattern witherPattern;
   private BlockPattern witherBasePattern;

   public BlockPattern getWitherPattern() {
      if (this.witherPattern == null) {
         this.witherPattern = FactoryBlockPattern.start()
            .aisle("^^^", "###", "~#~")
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.soul_sand)))
            .where('^', IS_WITHER_SKELETON)
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.witherPattern;
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      if (entityPlayer.capabilities.isCreativeMode()) {
         iBlockState = iBlockState.withProperty(NODROP, Boolean.TRUE);
         world.setBlockState(blockPos, iBlockState, 4);
      }

      super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
   }

   public boolean canDispenserPlace(World world, BlockPos blockPos, ItemStack itemStack) {
      return itemStack.getMetadata() == 1
         && blockPos.getY() >= 2
         && world.getDifficulty() != EnumDifficulty.PEACEFUL
         && !world.isRemote
         && this.getWitherBasePattern().match(world, blockPos) != null;
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      TileEntity tileEntity = world.getTileEntity(blockPos);
      return tileEntity instanceof TileEntitySkull ? ((TileEntitySkull)tileEntity).getSkullType() : super.getDamageValue(world, blockPos);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.skull;
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntitySkull();
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("tile.skull.skeleton.name");
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         if (!(Boolean)iBlockState.getValue(NODROP)) {
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof TileEntitySkull) {
               TileEntitySkull tileEntitySkull = (TileEntitySkull)tileEntity;
               ItemStack itemStack = new ItemStack(Items.skull, 1, this.getDamageValue(world, blockPos));
               if (tileEntitySkull.getSkullType() == 3 && tileEntitySkull.getPlayerProfile() != null) {
                  itemStack.setTagCompound(new NBTTagCompound());
                  NBTTagCompound nbtTagCompound = new NBTTagCompound();
                  NBTUtil.writeGameProfile(nbtTagCompound, tileEntitySkull.getPlayerProfile());
                  itemStack.getTagCompound().setTag("SkullOwner", nbtTagCompound);
               }

               Block.spawnAsEntity(world, blockPos, itemStack);
            }
         }

         super.breakBlock(world, blockPos, iBlockState);
      }
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, NODROP);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState().withProperty(FACING, entityLivingBase.getHorizontalFacing()).withProperty(NODROP, Boolean.FALSE);
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
   }

   public void checkWitherSpawn(World world, BlockPos blockPos, TileEntitySkull tileEntitySkull) {
      if (tileEntitySkull.getSkullType() == 1 && blockPos.getY() >= 2 && world.getDifficulty() != EnumDifficulty.PEACEFUL && !world.isRemote) {
         BlockPattern witherPattern = this.getWitherPattern();
         BlockPattern.PatternHelper patternHelper = witherPattern.match(world, blockPos);
         if (patternHelper != null) {
            for (int i = 0; i < 3; i++) {
               BlockWorldState blockWorldState = patternHelper.translateOffset(i, 0, 0);
               world.setBlockState(blockWorldState.getPos(), blockWorldState.getBlockState().withProperty(NODROP, Boolean.TRUE), 2);
            }

            for (int j = 0; j < witherPattern.getPalmLength(); j++) {
               for (int k = 0; k < witherPattern.getThumbLength(); k++) {
                  world.setBlockState(patternHelper.translateOffset(j, k, 0).getPos(), Blocks.air.getDefaultState(), 2);
               }
            }

            BlockPos blockPos2 = patternHelper.translateOffset(1, 0, 0).getPos();
            EntityWither entityWither = new EntityWither(world);
            BlockPos pos = patternHelper.translateOffset(1, 2, 0).getPos();
            entityWither.setLocationAndAngles(
               pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5, patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? 0.0F : 90.0F, 0.0F
            );
            entityWither.renderYawOffset = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? 0.0F : 90.0F;
            entityWither.setWitherInvulnerability();

            for (EntityPlayer entityPlayer : world.getEntitiesWithinAABB(EntityPlayer.class, entityWither.getEntityBoundingBox().expand(50.0, 50.0, 50.0))) {
               entityPlayer.triggerAchievement(AchievementList.spawnWither);
            }

            world.spawnEntityInWorld(entityWither);

            for (int l = 0; l < 120; l++) {
               world.spawnParticle(
                  EnumParticleTypes.SNOWBALL,
                  blockPos2.getX() + world.rand.nextDouble(),
                  blockPos2.getY() - 2 + world.rand.nextDouble() * 3.9,
                  blockPos2.getZ() + world.rand.nextDouble(),
                  0.0,
                  0.0,
                  0.0
               );
            }

            for (int m = 0; m < witherPattern.getPalmLength(); m++) {
               for (int index = 0; index < witherPattern.getThumbLength(); index++) {
                  world.notifyNeighborsRespectDebug(patternHelper.translateOffset(m, index, 0).getPos(), Blocks.air);
               }
            }
         }
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
      if ((Boolean)iBlockState.getValue(NODROP)) {
         n |= 8;
      }

      return n;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.skull;
   }

   public BlockPattern getWitherBasePattern() {
      if (this.witherBasePattern == null) {
         this.witherBasePattern = FactoryBlockPattern.start()
            .aisle("   ", "###", "~#~")
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.soul_sand)))
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.witherBasePattern;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      switch ((EnumFacing)iBlockAccess.getBlockState(blockPos).getValue(FACING)) {
         case UP:
         default:
            this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
            break;
         case NORTH:
            this.setBlockBounds(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
            break;
         case SOUTH:
            this.setBlockBounds(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
            break;
         case WEST:
            this.setBlockBounds(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
            break;
         case EAST:
            this.setBlockBounds(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
      }
   }

   public BlockSkull() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(NODROP, Boolean.FALSE));
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.getFront(n & 7)).withProperty(NODROP, (n & 8) > 0);
   }
}
