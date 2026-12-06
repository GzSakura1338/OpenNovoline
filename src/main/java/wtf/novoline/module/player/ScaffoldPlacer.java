/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.module.player;

import wtf.novoline.utils.Vec3d;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class ScaffoldPlacer {
    private static List<Block> list = Arrays.asList(Blocks.anvil, Blocks.air, Blocks.water, Blocks.fire, Blocks.flowing_water, Blocks.lava, Blocks.skull, Blocks.trapped_chest, Blocks.flowing_lava, Blocks.chest, Blocks.enchanting_table, Blocks.ender_chest, Blocks.crafting_table);
    private BlockPos blockPos;
    private EnumFacing enumFacing;

    public static ScaffoldPlacer createScaffoldPlacer3(BlockPos blockPos) {
        Object object;
        Object object2;
        int n = 5;
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (int i = -n; i <= n; ++i) {
            for (int j = 0; j <= n; ++j) {
                for (int k = -n; k <= n; ++k) {
                    object2 = new BlockPos(blockPos.getX() - i, blockPos.getY() - j, blockPos.getZ() - k);
                    object = Minecraft.getMinecraft().theWorld.getBlockState((BlockPos)object2).getBlock();
                    if (!((Block)object).isFullBlock() || !((Block)object).isCollidable() || object == Blocks.air) continue;
                    arrayList.add((BlockPos)object2);
                }
            }
        }
        if (arrayList.size() > 0) {
            BlockPos blockPos3 = (BlockPos)arrayList.stream().sorted(Comparator.comparingDouble(blockPos2 -> ScaffoldPlacer.calculateAmount(blockPos, blockPos2))).collect(Collectors.toList()).get(0);
            Vec3d helper19 = new Vec3d((double)blockPos3.getX() + 0.5, (double)blockPos3.getY() + 0.5, (double)blockPos3.getZ() + 0.5);
            Vec3d helper192 = new Vec3d(helper19.getAmount3(), helper19.getAmount2(), helper19.getAmount() + 0.5);
            object2 = new Vec3d(helper19.getAmount3(), helper19.getAmount2(), helper19.getAmount() - 0.5);
            object = new Vec3d(helper19.getAmount3() - 0.5, helper19.getAmount2(), helper19.getAmount());
            Vec3d helper193 = new Vec3d(helper19.getAmount3() + 0.5, helper19.getAmount2(), helper19.getAmount());
            Vec3d helper194 = new Vec3d(helper19.getAmount3(), helper19.getAmount2() + 0.5, helper19.getAmount());
            Vec3d helper195 = new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
            double d = ScaffoldPlacer.calculateAmount(helper195, helper192);
            double d2 = ScaffoldPlacer.calculateAmount(helper195, (Vec3d)object2);
            double d3 = ScaffoldPlacer.calculateAmount(helper195, (Vec3d)object);
            double d4 = ScaffoldPlacer.calculateAmount(helper195, helper193);
            double d5 = ScaffoldPlacer.calculateAmount(helper195, helper194);
            EnumFacing enumFacing = null;
            double d6 = ScaffoldPlacer.calculateAmount(d, d2, d3, d4, d5);
            if (d6 == d) {
                enumFacing = EnumFacing.SOUTH;
            } else if (d6 == d2) {
                enumFacing = EnumFacing.NORTH;
            } else if (d6 == d5) {
                enumFacing = EnumFacing.UP;
            } else if (d6 == d3) {
                enumFacing = EnumFacing.WEST;
            } else if (d6 == d4) {
                enumFacing = EnumFacing.EAST;
            }
            return new ScaffoldPlacer(blockPos3, enumFacing);
        }
        return null;
    }

    public static double calculateAmount(Vec3d helper19, Vec3d helper192) {
        double d = Math.abs(helper19.getAmount3() - helper192.getAmount3());
        double d2 = Math.abs(helper19.getAmount2() - helper192.getAmount2());
        double d3 = Math.abs(helper19.getAmount() - helper192.getAmount());
        return Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }

    private static boolean checkBlockPos(BlockPos blockPos) {
        return !list.contains(Minecraft.getMinecraft().theWorld.getBlockState(blockPos).getBlock());
    }

    public EnumFacing getEnumFacing() {
        return this.enumFacing;
    }

    public static double calculateAmount(BlockPos blockPos, BlockPos blockPos2) {
        double d = Math.abs(blockPos.getX() - blockPos2.getX());
        double d2 = Math.abs(blockPos.getY() - blockPos2.getY());
        double d3 = Math.abs(blockPos.getZ() - blockPos2.getZ());
        return Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }

    public ScaffoldPlacer(BlockPos blockPos, EnumFacing enumFacing) {
        this.blockPos = blockPos;
        this.enumFacing = enumFacing;
    }

    public static double calculateAmount(double ... dArray) {
        double d = dArray[0];
        double[] dArray2 = dArray;
        int n = dArray2.length;
        boolean bl = false;
        for (int i = 0; i < n; ++i) {
            double d2 = dArray2[i];
            if (!(d2 < d)) continue;
            d = d2;
        }
        return d;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public static ScaffoldPlacer createScaffoldPlacer2(BlockPos blockPos) {
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos2 = blockPos.add(-1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos2.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos3 = blockPos.add(1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos3.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos4 = blockPos.add(0, 0, 1);
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos4.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos5 = blockPos.add(0, 0, -1);
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos5.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos6 = blockPos.add(-2, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos2.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos7 = blockPos.add(2, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos3.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos8 = blockPos.add(0, 0, 2);
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos4.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos9 = blockPos.add(0, 0, -2);
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos5.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos10 = blockPos.add(0, -1, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos10.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos10.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos10.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos10.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos10.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos10.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos10.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos10.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos10.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos10.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos11 = blockPos10.add(1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos11.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos11.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos11.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos11.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos11.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos11.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos11.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos11.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos11.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos11.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos12 = blockPos10.add(-1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos12.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos12.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos12.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos12.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos12.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos12.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos12.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos12.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos12.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos12.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos13 = blockPos10.add(0, 0, 1);
        if (ScaffoldPlacer.checkBlockPos(blockPos13.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos13.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos13.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos13.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos13.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos13.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos13.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos13.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos13.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos13.add(0, 0, -1), EnumFacing.SOUTH);
        }
        BlockPos blockPos14 = blockPos10.add(0, 0, -1);
        if (ScaffoldPlacer.checkBlockPos(blockPos14.add(0, -1, 0))) {
            return new ScaffoldPlacer(blockPos14.add(0, -1, 0), EnumFacing.UP);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos14.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos14.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos14.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos14.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos14.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos14.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos14.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos14.add(0, 0, -1), EnumFacing.SOUTH);
        }
        return null;
    }

    public static ScaffoldPlacer createScaffoldPlacer(BlockPos blockPos) {
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 1, 0))) {
            return new ScaffoldPlacer(blockPos.add(0, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 1, 1))) {
            return new ScaffoldPlacer(blockPos.add(0, 1, 1), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(-1, 1, 0))) {
            return new ScaffoldPlacer(blockPos.add(-1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(1, 1, 0))) {
            return new ScaffoldPlacer(blockPos.add(1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos.add(0, 0, -1), EnumFacing.SOUTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(0, 1, -1))) {
            return new ScaffoldPlacer(blockPos.add(0, 1, -1), EnumFacing.DOWN);
        }
        BlockPos blockPos2 = blockPos.add(-1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(-1, 1, 0))) {
            return new ScaffoldPlacer(blockPos2.add(-1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos2.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(1, 1, 0))) {
            return new ScaffoldPlacer(blockPos2.add(1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, -1), EnumFacing.SOUTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 1, -1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 1, -1), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos2.add(0, 1, 1))) {
            return new ScaffoldPlacer(blockPos2.add(0, 1, 1), EnumFacing.DOWN);
        }
        BlockPos blockPos3 = blockPos.add(1, 0, 0);
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(-1, 1, 0))) {
            return new ScaffoldPlacer(blockPos3.add(-1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos3.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(1, 1, 0))) {
            return new ScaffoldPlacer(blockPos3.add(1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, -1), EnumFacing.SOUTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 1, -1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 1, -1), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos3.add(0, 1, 1))) {
            return new ScaffoldPlacer(blockPos3.add(0, 1, 1), EnumFacing.DOWN);
        }
        BlockPos blockPos4 = blockPos.add(0, 0, -1);
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos.add(-1, 1, 0))) {
            return new ScaffoldPlacer(blockPos4.add(-1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos4.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(1, 1, 0))) {
            return new ScaffoldPlacer(blockPos4.add(1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, -1), EnumFacing.SOUTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 1, -1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 1, -1), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos4.add(0, 1, 1))) {
            return new ScaffoldPlacer(blockPos4.add(0, 1, 1), EnumFacing.DOWN);
        }
        BlockPos blockPos5 = blockPos.add(0, 0, 1);
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(-1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(-1, 0, 0), EnumFacing.EAST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(-1, 1, 0))) {
            return new ScaffoldPlacer(blockPos5.add(-1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(1, 0, 0))) {
            return new ScaffoldPlacer(blockPos5.add(1, 0, 0), EnumFacing.WEST);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(1, 1, 0))) {
            return new ScaffoldPlacer(blockPos5.add(1, 1, 0), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, -1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, -1), EnumFacing.SOUTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 1, -1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 1, -1), EnumFacing.DOWN);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 0, 1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 0, 1), EnumFacing.NORTH);
        }
        if (ScaffoldPlacer.checkBlockPos(blockPos5.add(0, 1, 1))) {
            return new ScaffoldPlacer(blockPos5.add(0, 1, 1), EnumFacing.DOWN);
        }
        return null;
    }
}

