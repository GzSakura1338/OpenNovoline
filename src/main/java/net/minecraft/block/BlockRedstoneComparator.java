package net.minecraft.block;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityComparator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneComparator extends BlockRedstoneDiode implements ITileEntityProvider {
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyEnum<BlockRedstoneComparator.Mode> MODE = PropertyEnum.create(
      "mode", BlockRedstoneComparator.Mode.class, Predicates.alwaysTrue()
   );

   private int calculateOutput(World world, BlockPos blockPos, IBlockState iBlockState) {
      return iBlockState.getValue(MODE) == BlockRedstoneComparator.Mode.SUBTRACT
         ? Math.max(this.calculateInputStrength(world, blockPos, iBlockState) - this.getPowerOnSides(world, blockPos, iBlockState), 0)
         : this.calculateInputStrength(world, blockPos, iBlockState);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(BlockDirectional.FACING, EnumFacing.getHorizontal(n))
         .withProperty(POWERED, (n & 8) > 0)
         .withProperty(MODE, (n & 4) > 0 ? BlockRedstoneComparator.Mode.SUBTRACT : BlockRedstoneComparator.Mode.COMPARE);
   }

   @Override
   public int calculateInputStrength(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = super.calculateInputStrength(world, blockPos, iBlockState);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      BlockPos blockPos2 = blockPos.offset(enumFacing);
      Block block = world.getBlockState(blockPos2).getBlock();
      if (block.hasComparatorInputOverride()) {
         n = block.getComparatorInputOverride(world, blockPos2);
      } else if (n < 15 && block.isNormalCube()) {
         blockPos2 = blockPos2.offset(enumFacing);
         block = world.getBlockState(blockPos2).getBlock();
         if (block.hasComparatorInputOverride()) {
            n = block.getComparatorInputOverride(world, blockPos2);
         } else if (block.getMaterial() == Material.air) {
            EntityItemFrame entityItemFrame = this.findItemFrame(world, enumFacing, blockPos2);
            if (entityItemFrame != null) {
               n = entityItemFrame.getAnalogOutput();
            }
         }
      }

      return n;
   }

   @Override
   public boolean onBlockEventReceived(World world, BlockPos blockPos, IBlockState iBlockState, int n, int n2) {
      super.onBlockEventReceived(world, blockPos, iBlockState, n, n2);
      TileEntity tileEntity = world.getTileEntity(blockPos);
      return tileEntity != null && tileEntity.receiveClientEvent(n, n2);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.comparator;
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.comparator.name");
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
      if ((Boolean)iBlockState.getValue(POWERED)) {
         n |= 8;
      }

      if (iBlockState.getValue(MODE) == BlockRedstoneComparator.Mode.SUBTRACT) {
         n |= 4;
      }

      return n;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.breakBlock(world, blockPos, iBlockState);
      world.removeTileEntity(blockPos);
      this.notifyNeighbors(world, blockPos, iBlockState);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING, MODE, POWERED);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (this.isRepeaterPowered) {
         world.setBlockState(blockPos, this.getUnpoweredState(iBlockState).withProperty(POWERED, Boolean.TRUE), 4);
      }

      this.onStateChange(world, blockPos, iBlockState);
   }

   private void onStateChange(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = this.calculateOutput(world, blockPos, iBlockState);
      TileEntity tileEntity = world.getTileEntity(blockPos);
      int n2 = 0;
      if (tileEntity instanceof TileEntityComparator) {
         TileEntityComparator tileEntityComparator = (TileEntityComparator)tileEntity;
         n2 = tileEntityComparator.getOutputSignal();
         tileEntityComparator.setOutputSignal(n);
      }

      if (n2 != n || iBlockState.getValue(MODE) == BlockRedstoneComparator.Mode.COMPARE) {
         boolean flag = this.shouldBePowered(world, blockPos, iBlockState);
         boolean flag2 = this.isPowered(iBlockState);
         if (flag2 && !flag) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.FALSE), 2);
         } else if (!flag2 && flag) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, Boolean.TRUE), 2);
         }

         this.notifyNeighbors(world, blockPos, iBlockState);
      }
   }

   @Override
   public IBlockState getPoweredState(IBlockState iBlockState) {
      Boolean booleanValue = iBlockState.getValue(POWERED);
      BlockRedstoneComparator.Mode mode = iBlockState.getValue(MODE);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      return Blocks.powered_comparator.getDefaultState().withProperty(BlockDirectional.FACING, enumFacing).withProperty(POWERED, booleanValue).withProperty(MODE, mode);
   }

   @Override
   public boolean isPowered(IBlockState iBlockState) {
      return this.isRepeaterPowered || (Boolean)iBlockState.getValue(POWERED);
   }

   public BlockRedstoneComparator(boolean isRepeaterPowered) {
      super(isRepeaterPowered);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(BlockDirectional.FACING, EnumFacing.NORTH)
            .withProperty(POWERED, Boolean.FALSE)
            .withProperty(MODE, BlockRedstoneComparator.Mode.COMPARE)
      );
      this.isBlockContainer = true;
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntityComparator();
   }

   @Override
   public int getActiveSignal(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      TileEntity tileEntity = iBlockAccess.getTileEntity(blockPos);
      return tileEntity instanceof TileEntityComparator ? ((TileEntityComparator)tileEntity).getOutputSignal() : 0;
   }

   @Override
   public void updateState(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isBlockTickPending(blockPos, this)) {
         int n = this.calculateOutput(world, blockPos, iBlockState);
         TileEntity tileEntity = world.getTileEntity(blockPos);
         int n2 = tileEntity instanceof TileEntityComparator ? ((TileEntityComparator)tileEntity).getOutputSignal() : 0;
         if (n != n2 || this.isPowered(iBlockState) != this.shouldBePowered(world, blockPos, iBlockState)) {
            if (this.isFacingTowardsRepeater(world, blockPos, iBlockState)) {
               world.updateBlockTick(blockPos, this, 2, -1);
            } else {
               world.updateBlockTick(blockPos, this, 2, 0);
            }
         }
      }
   }

   private EntityItemFrame findItemFrame(World world, final EnumFacing enumFacing, BlockPos blockPos) {
      List list = world.getEntitiesWithinAABB(
         EntityItemFrame.class,
         new AxisAlignedBB(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1),
         new Predicate<Entity>() {
            public boolean apply(Entity entity) {
               return entity != null && entity.getHorizontalFacing() == enumFacing;
            }
         }
      );
      return list.size() == 1 ? (EntityItemFrame)list.get(0) : null;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.comparator;
   }

   @Override
   public int getDelay(IBlockState iBlockState) {
      return 2;
   }

   @Override
   public IBlockState getUnpoweredState(IBlockState iBlockState) {
      Boolean booleanValue = iBlockState.getValue(POWERED);
      BlockRedstoneComparator.Mode mode = iBlockState.getValue(MODE);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      return Blocks.unpowered_comparator.getDefaultState().withProperty(BlockDirectional.FACING, enumFacing).withProperty(POWERED, booleanValue).withProperty(MODE, mode);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!entityPlayer.capabilities.isAllowEdit()) {
         return false;
      } else {
         iBlockState = iBlockState.cycleProperty(MODE);
         world.playSoundEffect(
            blockPos.getX() + 0.5,
            blockPos.getY() + 0.5,
            blockPos.getZ() + 0.5,
            "random.click",
            0.3F,
            iBlockState.getValue(MODE) == BlockRedstoneComparator.Mode.SUBTRACT ? 0.55F : 0.5F
         );
         world.setBlockState(blockPos, iBlockState, 2);
         this.onStateChange(world, blockPos, iBlockState);
         return true;
      }
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.onBlockAdded(world, blockPos, iBlockState);
      world.setTileEntity(blockPos, this.createNewTileEntity(world, 0));
   }

   @Override
   public boolean shouldBePowered(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = this.calculateInputStrength(world, blockPos, iBlockState);
      if (n >= 15) {
         return true;
      } else if (n == 0) {
         return false;
      } else {
         int n2 = this.getPowerOnSides(world, blockPos, iBlockState);
         return n2 == 0 || n >= n2;
      }
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState()
         .withProperty(BlockDirectional.FACING, entityLivingBase.getHorizontalFacing().getOpposite())
         .withProperty(POWERED, Boolean.FALSE)
         .withProperty(MODE, BlockRedstoneComparator.Mode.COMPARE);
   }

   public static enum Mode implements IStringSerializable {
      COMPARE("compare"),
      SUBTRACT("subtract");

      private final String name2;

      public String toString() {
         return this.name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      private Mode(String name2) {
         this.name2 = name2;
      }
   }
}
