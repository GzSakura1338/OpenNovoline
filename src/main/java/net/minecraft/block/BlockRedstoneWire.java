/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneWire
extends Block {
    public static final PropertyEnum<EnumAttachPosition> NORTH = PropertyEnum.create("north", EnumAttachPosition.class, Predicates.alwaysTrue());
    public static final PropertyEnum<EnumAttachPosition> EAST = PropertyEnum.create("east", EnumAttachPosition.class, Predicates.alwaysTrue());
    public static final PropertyEnum<EnumAttachPosition> SOUTH = PropertyEnum.create("south", EnumAttachPosition.class, Predicates.alwaysTrue());
    public static final PropertyEnum<EnumAttachPosition> WEST = PropertyEnum.create("west", EnumAttachPosition.class, Predicates.alwaysTrue());
    public static final PropertyInteger POWER = PropertyInteger.create("power", 0, 15);
    private boolean canProvidePower = true;
    private final Set<BlockPos> blocksNeedingUpdate = Sets.newHashSet();

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!world.isRemote) {
            if (this.canPlaceBlockAt(world, blockPos)) {
                this.updateSurroundingRedstone(world, blockPos, iBlockState);
            } else {
                this.dropBlockAsItem(world, blockPos, iBlockState, 0);
                world.setBlockToAir(blockPos);
            }
        }
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Items.redstone;
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!this.canProvidePower) {
            return 0;
        }
        int n = iBlockState.getValue(POWER);
        if (n == 0) {
            return 0;
        }
        if (enumFacing == EnumFacing.UP) {
            return n;
        }
        EnumSet<EnumFacing> enumSet = EnumSet.noneOf(EnumFacing.class);
        for (Object e : EnumFacing.Plane.HORIZONTAL) {
            if (!this.canProvidePowerTo(iBlockAccess, blockPos, (EnumFacing)e)) continue;
            enumSet.add((EnumFacing)e);
        }
        if (enumFacing.getAxis().isHorizontal() && enumSet.isEmpty()) {
            return n;
        }
        if (enumSet.contains(enumFacing) && !enumSet.contains(enumFacing.rotateYCCW()) && !enumSet.contains(enumFacing.rotateY())) {
            return n;
        }
        return 0;
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        super.breakBlock(world, blockPos, iBlockState);
        if (!world.isRemote) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
            this.updateSurroundingRedstone(world, blockPos, iBlockState);
            for (Object e : EnumFacing.Plane.HORIZONTAL) {
                this.notifyWireNeighborsOfStateChange(world, blockPos.offset((EnumFacing)e));
            }
            for (Object e : EnumFacing.Plane.HORIZONTAL) {
                BlockPos blockPos2 = blockPos.offset((EnumFacing)e);
                if (world.getBlockState(blockPos2).getBlock().isNormalCube()) {
                    this.notifyWireNeighborsOfStateChange(world, blockPos2.up());
                    continue;
                }
                this.notifyWireNeighborsOfStateChange(world, blockPos2.down());
            }
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Items.redstone;
    }

    private EnumAttachPosition getAttachPosition(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        Block block = iBlockAccess.getBlockState(blockPos.offset(enumFacing)).getBlock();
        if (!(BlockRedstoneWire.canConnectTo(iBlockAccess.getBlockState(blockPos2), enumFacing) || !block.isBlockNormalCube() && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos2.down())))) {
            Block block2 = iBlockAccess.getBlockState(blockPos.up()).getBlock();
            return !block2.isBlockNormalCube() && block.isBlockNormalCube() && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos2.up())) ? EnumAttachPosition.UP : EnumAttachPosition.NONE;
        }
        return EnumAttachPosition.SIDE;
    }

    private int getMaxCurrentStrength(World world, BlockPos blockPos, int n) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return n;
        }
        int n2 = world.getBlockState(blockPos).getValue(POWER);
        return n2 > n ? n2 : n;
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        int n = iBlockState.getValue(POWER);
        if (n != 0) {
            double d = (double)blockPos.getX() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
            double d2 = (float)blockPos.getY() + 0.0625f;
            double d3 = (double)blockPos.getZ() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
            float f = (float)n / 15.0f;
            float f2 = f * 0.6f + 0.4f;
            float f3 = Math.max(0.0f, f * f * 0.7f - 0.5f);
            float f4 = Math.max(0.0f, f * f * 0.6f - 0.7f);
            world.spawnParticle(EnumParticleTypes.REDSTONE, d, d2, d3, (double)f2, (double)f3, (double)f4, new int[0]);
        }
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return !this.canProvidePower ? 0 : this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
    }

    @Override
    public BlockState createBlockState() {
        return new BlockState(this, NORTH, EAST, SOUTH, WEST, POWER);
    }

    private IBlockState updateSurroundingRedstone(World world, BlockPos blockPos, IBlockState iBlockState) {
        iBlockState = this.calculateCurrentChanges(world, blockPos, blockPos, iBlockState);
        ArrayList<BlockPos> arrayList = Lists.newArrayList(this.blocksNeedingUpdate);
        this.blocksNeedingUpdate.clear();
        for (BlockPos blockPos2 : arrayList) {
            world.notifyNeighborsOfStateChange(blockPos2, this);
        }
        return iBlockState;
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        return iBlockState.getBlock() != this ? super.colorMultiplier(iBlockAccess, blockPos, n) : this.colorMultiplier(iBlockState.getValue(POWER));
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(POWER);
    }

    public static boolean canConnectUpwardsTo(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess.getBlockState(blockPos));
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!world.isRemote) {
            EnumFacing enumFacing;
            this.updateSurroundingRedstone(world, blockPos, iBlockState);
            for (Object e : EnumFacing.Plane.VERTICAL) {
                world.notifyNeighborsOfStateChange(blockPos.offset((EnumFacing)e), this);
            }
            for (Object e : EnumFacing.Plane.HORIZONTAL) {
                enumFacing = (EnumFacing)e;
                this.notifyWireNeighborsOfStateChange(world, blockPos.offset(enumFacing));
            }
            for (Object e : EnumFacing.Plane.HORIZONTAL) {
                enumFacing = (EnumFacing)e;
                BlockPos blockPos2 = blockPos.offset(enumFacing);
                if (world.getBlockState(blockPos2).getBlock().isNormalCube()) {
                    this.notifyWireNeighborsOfStateChange(world, blockPos2.up());
                    continue;
                }
                this.notifyWireNeighborsOfStateChange(world, blockPos2.down());
            }
        }
    }

    private int colorMultiplier(int n) {
        float f = (float)n / 15.0f;
        float f2 = f * 0.6f + 0.4f;
        if (n == 0) {
            f2 = 0.3f;
        }
        float f3 = f * f * 0.7f - 0.5f;
        float f4 = f * f * 0.6f - 0.7f;
        if (f3 < 0.0f) {
            f3 = 0.0f;
        }
        if (f4 < 0.0f) {
            f4 = 0.0f;
        }
        int n2 = MathHelper.clamp_int((int)(f2 * 255.0f), 0, 255);
        int n3 = MathHelper.clamp_int((int)(f3 * 255.0f), 0, 255);
        int n4 = MathHelper.clamp_int((int)(f4 * 255.0f), 0, 255);
        return 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    @Override
    public boolean canProvidePower() {
        return this.canProvidePower;
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        iBlockState = iBlockState.withProperty(WEST, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.WEST));
        iBlockState = iBlockState.withProperty(EAST, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.EAST));
        iBlockState = iBlockState.withProperty(NORTH, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.NORTH));
        iBlockState = iBlockState.withProperty(SOUTH, this.getAttachPosition(iBlockAccess, blockPos, EnumFacing.SOUTH));
        return iBlockState;
    }

    private IBlockState calculateCurrentChanges(World world, BlockPos blockPos, BlockPos blockPos2, IBlockState iBlockState) {
        IBlockState iBlockState2 = iBlockState;
        int n = iBlockState.getValue(POWER);
        int n2 = 0;
        n2 = this.getMaxCurrentStrength(world, blockPos2, n2);
        this.canProvidePower = false;
        int n3 = world.isBlockIndirectlyGettingPowered(blockPos);
        this.canProvidePower = true;
        if (n3 > 0 && n3 > n2 - 1) {
            n2 = n3;
        }
        int n4 = 0;
        for (Object e : EnumFacing.Plane.HORIZONTAL) {
            boolean bl;
            BlockPos blockPos3 = blockPos.offset((EnumFacing)e);
            boolean bl2 = bl = blockPos3.getX() != blockPos2.getX() || blockPos3.getZ() != blockPos2.getZ();
            if (bl) {
                n4 = this.getMaxCurrentStrength(world, blockPos3, n4);
            }
            if (world.getBlockState(blockPos3).getBlock().isNormalCube() && !world.getBlockState(blockPos.up()).getBlock().isNormalCube()) {
                if (!bl || blockPos.getY() < blockPos2.getY()) continue;
                n4 = this.getMaxCurrentStrength(world, blockPos3.up(), n4);
                continue;
            }
            if (world.getBlockState(blockPos3).getBlock().isNormalCube() || !bl || blockPos.getY() > blockPos2.getY()) continue;
            n4 = this.getMaxCurrentStrength(world, blockPos3.down(), n4);
        }
        n2 = n4 > n2 ? n4 - 1 : (n2 > 0 ? --n2 : 0);
        if (n3 > n2 - 1) {
            n2 = n3;
        }
        if (n != n2) {
            iBlockState = iBlockState.withProperty(POWER, n2);
            if (world.getBlockState(blockPos) == iBlockState2) {
                world.setBlockState(blockPos, iBlockState, 2);
            }
            this.blocksNeedingUpdate.add(blockPos);
            for (EnumFacing enumFacing : EnumFacing.values()) {
                this.blocksNeedingUpdate.add(blockPos.offset(enumFacing));
            }
        }
        return iBlockState;
    }

    public static boolean canConnectTo(IBlockState iBlockState, EnumFacing enumFacing) {
        Block block = iBlockState.getBlock();
        if (block == Blocks.redstone_wire) {
            return true;
        }
        if (Blocks.unpowered_repeater.isAssociated(block)) {
            EnumFacing enumFacing2 = iBlockState.getValue(BlockDirectional.FACING);
            return enumFacing2 == enumFacing || enumFacing2.getOpposite() == enumFacing;
        }
        return block.canProvidePower() && enumFacing != null;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(POWER, n);
    }

    public BlockRedstoneWire() {
        super(Material.circuits);
        this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, EnumAttachPosition.NONE).withProperty(EAST, EnumAttachPosition.NONE).withProperty(SOUTH, EnumAttachPosition.NONE).withProperty(WEST, EnumAttachPosition.NONE).withProperty(POWER, 0));
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.0625f, 1.0f);
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) || world.getBlockState(blockPos.down()).getBlock() == Blocks.glowstone;
    }

    private boolean canProvidePowerTo(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos2);
        Block block = iBlockState.getBlock();
        boolean bl = block.isNormalCube();
        boolean bl2 = iBlockAccess.getBlockState(blockPos.up()).getBlock().isNormalCube();
        return !bl2 && bl && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess, blockPos2.up()) || BlockRedstoneWire.canConnectTo(iBlockState, enumFacing) || block == Blocks.powered_repeater && iBlockState.getValue(BlockDirectional.FACING) == enumFacing || !bl && BlockRedstoneWire.canConnectUpwardsTo(iBlockAccess, blockPos2.down());
    }

    private void notifyWireNeighborsOfStateChange(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() == this) {
            world.notifyNeighborsOfStateChange(blockPos, this);
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
    }

    public static boolean canConnectUpwardsTo(IBlockState iBlockState) {
        return BlockRedstoneWire.canConnectTo(iBlockState, null);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    public static enum EnumAttachPosition implements IStringSerializable
    {
        UP("up"),
        SIDE("side"),
        NONE("none");

        private final String name2;

        private EnumAttachPosition(String name2) {
            this.name2 = name2;
        }

        @Override
        public String getName() {
            return this.name2;
        }

        public String toString() {
            return this.getName();
        }
    }
}

