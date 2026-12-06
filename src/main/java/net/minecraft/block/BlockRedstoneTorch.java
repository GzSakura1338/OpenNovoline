/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneTorch
extends BlockTorch {
    private static final Map<World, List<Toggle>> toggles = Maps.newHashMap();
    private final boolean isOn;

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Item.getItemFromBlock(Blocks.redstone_torch);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.isOn) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!this.onNeighborChangeInternal(world, blockPos, iBlockState) && this.isOn == this.shouldBeOff(world, blockPos, iBlockState)) {
            world.scheduleUpdate(blockPos, this, this.tickRate(world));
        }
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return this.isOn && iBlockState.getValue(BlockTorch.FACING) != enumFacing ? 15 : 0;
    }

    @Override
    public boolean isAssociatedBlock(Block block) {
        return block == Blocks.unlit_redstone_torch || block == Blocks.redstone_torch;
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.isOn) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (this.isOn) {
            double d = (double)blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double d2 = (double)blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            double d3 = (double)blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            EnumFacing enumFacing = iBlockState.getValue(BlockTorch.FACING);
            if (enumFacing.getAxis().isHorizontal()) {
                EnumFacing opposite = enumFacing.getOpposite();
                d += 0.27 * (double)opposite.getFrontOffsetX();
                d2 += 0.22;
                d3 += 0.27 * (double)opposite.getFrontOffsetZ();
            }
            world.spawnParticle(EnumParticleTypes.REDSTONE, d, d2, d3, 0.0, 0.0, 0.0, new int[0]);
        }
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        boolean bl = this.shouldBeOff(world, blockPos, iBlockState);
        List<Toggle> list = toggles.get(world);
        while (list != null && !list.isEmpty() && world.getTotalWorldTime() - list.get((int)0).time > 60L) {
            list.remove(0);
        }
        if (this.isOn) {
            if (bl) {
                world.setBlockState(blockPos, Blocks.unlit_redstone_torch.getDefaultState().withProperty(BlockTorch.FACING, iBlockState.getValue(BlockTorch.FACING)), 3);
                if (this.isBurnedOut(world, blockPos, true)) {
                    world.playSoundEffect((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, "random.fizz", 0.5f, 2.6f + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8f);
                    for (int i = 0; i < 5; ++i) {
                        double d = (double)blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                        double d2 = (double)blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                        double d3 = (double)blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                        world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, d2, d3, 0.0, 0.0, 0.0, new int[0]);
                    }
                    world.scheduleUpdate(blockPos, world.getBlockState(blockPos).getBlock(), 160);
                }
            }
        } else if (!bl && !this.isBurnedOut(world, blockPos, false)) {
            world.setBlockState(blockPos, Blocks.redstone_torch.getDefaultState().withProperty(BlockTorch.FACING, iBlockState.getValue(BlockTorch.FACING)), 3);
        }
    }

    @Override
    public int tickRate(World world) {
        return 2;
    }

    private boolean isBurnedOut(World world, BlockPos blockPos, boolean bl) {
        if (!toggles.containsKey(world)) {
            toggles.put(world, Lists.newArrayList());
        }
        List<Toggle> list = toggles.get(world);
        if (bl) {
            list.add(new Toggle(blockPos, world.getTotalWorldTime()));
        }
        int n = 0;
        Iterator<Toggle> iterator = list.iterator();
        while (iterator.hasNext()) {
            Toggle toggle;
            Toggle toggle2 = toggle = iterator.next();
            if (!toggle2.pos.equals(blockPos) || ++n < 8) continue;
            return true;
        }
        return false;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return enumFacing == EnumFacing.DOWN ? this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing) : 0;
    }

    private boolean shouldBeOff(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing opposite = iBlockState.getValue(BlockTorch.FACING).getOpposite();
        return world.isSidePowered(blockPos.offset(opposite), opposite);
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Item.getItemFromBlock(Blocks.redstone_torch);
    }

    public BlockRedstoneTorch(boolean bl) {
        this.isOn = bl;
        this.setTickRandomly(true);
        this.setCreativeTab(null);
    }

    public static class Toggle {
        public BlockPos pos;
        public long time;

        public Toggle(BlockPos pos, long time) {
            this.pos = pos;
            this.time = time;
        }
    }
}

