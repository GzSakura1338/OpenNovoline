package net.minecraft.block;

import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import wtf.novoline.module.player.BedBreaker;

public class BlockBed extends BlockDirectional {
   public static final PropertyEnum<BlockBed.EnumPartType> PART = PropertyEnum.create("part", BlockBed.EnumPartType.class, Predicates.alwaysTrue());
   public static final PropertyBool OCCUPIED = PropertyBool.create("occupied");
   private int[] intValueArray;
   private int intValue;

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.setBedBounds();
      if (!Novoline.getInstance().isNotInitialized()) {
         BedBreaker module = Modules.BEDBREAKER.getModule();
         if (!module.getList2().contains(blockPos)) {
            this.intValueArray = new int[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()};
            module.getList2().add(new BlockPos(this.intValueArray[0], this.intValueArray[1], this.intValueArray[2]));
         }
      }
   }

   public BlockBed() {
      super(Material.cloth);
      this.setDefaultState(this.blockState.getBaseState().withProperty(PART, BlockBed.EnumPartType.FOOT).withProperty(OCCUPIED, Boolean.FALSE));
      this.setBedBounds();
   }

   public static boolean hasRoomForPlayer(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos.down())
         && !world.getBlockState(blockPos).getBlock().getMaterial().isSolid()
         && !world.getBlockState(blockPos.up()).getBlock().getMaterial().isSolid();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
      if (iBlockState.getValue(PART) == BlockBed.EnumPartType.HEAD) {
         n |= 8;
         if ((Boolean)iBlockState.getValue(OCCUPIED)) {
            n |= 4;
         }
      }

      return n;
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      if (entityPlayer.capabilities.isCreativeMode() && iBlockState.getValue(PART) == BlockBed.EnumPartType.HEAD) {
         BlockPos blockPos2 = blockPos.offset(((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getOpposite());
         if (world.getBlockState(blockPos2).getBlock() == this) {
            world.setBlockToAir(blockPos2);
         }
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      EnumFacing enumFacing = EnumFacing.getHorizontal(n);
      return (n & 8) > 0
         ? this.getDefaultState()
            .withProperty(PART, BlockBed.EnumPartType.HEAD)
            .withProperty(BlockDirectional.FACING, enumFacing)
            .withProperty(OCCUPIED, (n & 4) > 0)
         : this.getDefaultState().withProperty(PART, BlockBed.EnumPartType.FOOT).withProperty(BlockDirectional.FACING, enumFacing);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return iBlockState.getValue(PART) == BlockBed.EnumPartType.HEAD ? null : Items.bed;
   }

   private void setBedBounds() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING, PART, OCCUPIED);
   }

   @Override
   public int getMobilityFlag() {
      return 1;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (iBlockState.getValue(PART) == BlockBed.EnumPartType.FOOT) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.offset(iBlockState.getValue(BlockDirectional.FACING)));
         if (iBlockState2.getBlock() == this) {
            iBlockState = iBlockState.withProperty(OCCUPIED, iBlockState2.getValue(OCCUPIED));
         }
      }

      return iBlockState;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.bed;
   }

   private EntityPlayer getPlayerInBed(World world, BlockPos blockPos) {
      for (EntityPlayer entityPlayer : world.getPlayerEntities()) {
         if (entityPlayer.isPlayerSleeping() && entityPlayer.playerLocation.equals(blockPos)) {
            return entityPlayer;
         }
      }

      return null;
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      if (iBlockState.getValue(PART) == BlockBed.EnumPartType.FOOT) {
         super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
      }
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!world.isRemote) {
         if (iBlockState.getValue(PART) != BlockBed.EnumPartType.HEAD) {
            blockPos = blockPos.offset(iBlockState.getValue(BlockDirectional.FACING));
            iBlockState = world.getBlockState(blockPos);
            if (iBlockState.getBlock() != this) {
               return true;
            }
         }

         if (world.provider.canRespawnHere() && world.getBiomeGenForCoords(blockPos) != BiomeGenBase.hell) {
            if ((Boolean)iBlockState.getValue(OCCUPIED)) {
               EntityPlayer entityPlayer2 = this.getPlayerInBed(world, blockPos);
               if (entityPlayer2 != null) {
                  entityPlayer.addChatMessage(new ChatComponentTranslation("tile.bed.occupied"));
                  return true;
               }

               iBlockState = iBlockState.withProperty(OCCUPIED, Boolean.FALSE);
               world.setBlockState(blockPos, iBlockState, 4);
            }

            EntityPlayer.EnumStatus enumStatus = entityPlayer.trySleep(blockPos);
            if (enumStatus == EntityPlayer.EnumStatus.OK) {
               iBlockState = iBlockState.withProperty(OCCUPIED, Boolean.TRUE);
               world.setBlockState(blockPos, iBlockState, 4);
            } else if (enumStatus == EntityPlayer.EnumStatus.NOT_POSSIBLE_NOW) {
               entityPlayer.addChatMessage(new ChatComponentTranslation("tile.bed.noSleep"));
            } else if (enumStatus == EntityPlayer.EnumStatus.NOT_SAFE) {
               entityPlayer.addChatMessage(new ChatComponentTranslation("tile.bed.notSafe"));
            }
         } else {
            world.setBlockToAir(blockPos);
            BlockPos blockPos2 = blockPos.offset(((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getOpposite());
            if (world.getBlockState(blockPos2).getBlock() == this) {
               world.setBlockToAir(blockPos2);
            }

            world.handleEntity(null, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 5.0F, true, true);
         }
      }

      return true;
   }

   public static BlockPos getSafeExitLocation(World world, BlockPos blockPos, int n) {
      EnumFacing enumFacing = world.getBlockState(blockPos).getValue(BlockDirectional.FACING);
      int n2 = blockPos.getX();
      int n3 = blockPos.getY();
      int n4 = blockPos.getZ();

      for (int i = 0; i <= 1; i++) {
         int n5 = n2 - enumFacing.getFrontOffsetX() * i - 1;
         int n6 = n4 - enumFacing.getFrontOffsetZ() * i - 1;
         int n7 = n5 + 2;
         int n8 = n6 + 2;

         for (int j = n5; j <= n7; j++) {
            for (int k = n6; k <= n8; k++) {
               BlockPos blockPos2 = new BlockPos(j, n3, k);
               if (hasRoomForPlayer(world, blockPos2)) {
                  if (n <= 0) {
                     return blockPos2;
                  }

                  n--;
               }
            }
         }
      }

      return null;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      if (iBlockState.getValue(PART) == BlockBed.EnumPartType.HEAD) {
         if (world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock() != this) {
            world.setBlockToAir(blockPos);
         }
      } else if (world.getBlockState(blockPos.offset(enumFacing)).getBlock() != this) {
         world.setBlockToAir(blockPos);
         if (!world.isRemote) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         }
      }
   }

   public static enum EnumPartType implements IStringSerializable {
      HEAD("head"),
      FOOT("foot");

      private final String name2;

      @Override
      public String getName() {
         return this.name2;
      }

      private EnumPartType(String name2) {
         this.name2 = name2;
      }

      public String toString() {
         return this.name2;
      }
   }
}
