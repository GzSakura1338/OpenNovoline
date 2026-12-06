/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.utils.pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

public class AStarPathFinder {
    private static PathVec3[] pathVec3Array = new PathVec3[]{new PathVec3(1.0, 0.0, 0.0), new PathVec3(-1.0, 0.0, 0.0), new PathVec3(0.0, 0.0, 1.0), new PathVec3(0.0, 0.0, -1.0)};
    private PathVec3 pathVec3;
    private PathVec3 pathVec32;
    private ArrayList<PathVec3> list = new ArrayList();
    private double doubleValue = 9.0;
    private ArrayList<PathHub> list2 = new ArrayList();
    private boolean flag = true;
    private ArrayList<PathHub> list3 = new ArrayList();

    public AStarPathFinder(PathVec3 helper39, PathVec3 helper392) {
        this.pathVec3 = helper39.computePathVec3(0.0, 0.0, 0.0).getPathVec3();
        this.pathVec32 = helper392.computePathVec3(0.0, 0.0, 0.0).getPathVec3();
    }

    public static boolean checkPathVec3(PathVec3 helper39, boolean bl) {
        return AStarPathFinder.checkNumber((int)helper39.getAmount2(), (int)helper39.getAmount(), (int)helper39.getAmount3(), bl);
    }

    private static boolean checkBlockPos2(BlockPos blockPos) {
        return !(Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockFence) && !(Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockWall);
    }

    public void run() {
        this.handleNumber(1000, 4);
    }

    public void handleNumber(int n, int n2) {
        this.list.clear();
        this.list3.clear();
        ArrayList<PathVec3> arrayList = new ArrayList<PathVec3>();
        arrayList.add(this.pathVec3);
        this.list3.add(new PathHub(this, this.pathVec3, null, arrayList, this.pathVec3.calculateAmount(this.pathVec32), 0.0, 0.0));
        block0: for (int i = 0; i < n; ++i) {
            Collections.sort(this.list3, new PathHubComparator(this));
            int n3 = 0;
            if (this.list3.size() == 0) break;
            for (PathHub helper39Holder2 : new ArrayList<PathHub>(this.list3)) {
                PathVec3 helper39;
                if (++n3 > n2) continue block0;
                this.list3.remove(helper39Holder2);
                this.list2.add(helper39Holder2);
                for (PathVec3 helper392 : pathVec3Array) {
                    PathVec3 helper393 = helper39Holder2.getPathVec3().computePathVec3(helper392).getPathVec3();
                    if (AStarPathFinder.checkPathVec3(helper393, false) && this.checkPathHub(helper39Holder2, helper393, 0.0)) break block0;
                }
                PathVec3 object = helper39Holder2.getPathVec3().computePathVec3(0.0, 1.0, 0.0).getPathVec3();
                if ((!AStarPathFinder.checkPathVec3(object, false) || !this.checkPathHub(helper39Holder2, object, 0.0)) && (!AStarPathFinder.checkPathVec3(helper39 = helper39Holder2.getPathVec3().computePathVec3(0.0, -1.0, 0.0).getPathVec3(), false) || !this.checkPathHub(helper39Holder2, helper39, 0.0))) continue;
                break block0;
            }
        }
        if (this.flag) {
            Collections.sort(this.list2, new PathHubComparator(this));
            this.list = this.list2.get(0).getArrayList();
        }
    }

    public boolean checkPathHub(PathHub helper39Holder2, PathVec3 helper39, double d) {
        PathHub helper39Holder22 = this.computePathHub(helper39);
        double d2 = d;
        if (helper39Holder2 != null) {
            d2 += helper39Holder2.getAmount2();
        }
        if (helper39Holder22 == null) {
            if (helper39.getAmount2() == this.pathVec32.getAmount2() && helper39.getAmount() == this.pathVec32.getAmount() && helper39.getAmount3() == this.pathVec32.getAmount3() || this.doubleValue != 0.0 && helper39.calculateAmount(this.pathVec32) <= this.doubleValue) {
                this.list.clear();
                this.list = helper39Holder2.getArrayList();
                this.list.add(helper39);
                return true;
            }
            ArrayList<PathVec3> arrayList = new ArrayList<PathVec3>(helper39Holder2.getArrayList());
            arrayList.add(helper39);
            this.list3.add(new PathHub(this, helper39, helper39Holder2, arrayList, helper39.calculateAmount(this.pathVec32), d, d2));
        } else if (helper39Holder22.getAmount() > d) {
            ArrayList<PathVec3> arrayList = new ArrayList<PathVec3>(helper39Holder2.getArrayList());
            arrayList.add(helper39);
            helper39Holder22.setPathVec3(helper39);
            helper39Holder22.setPathHub(helper39Holder2);
            helper39Holder22.setArrayList(arrayList);
            helper39Holder22.setAmount3(helper39.calculateAmount(this.pathVec32));
            helper39Holder22.setAmount2(d);
            helper39Holder22.setAmount(d2);
        }
        return false;
    }

    public static boolean checkNumber(int n, int n2, int n3, boolean bl) {
        BlockPos blockPos = new BlockPos(n, n2, n3);
        BlockPos blockPos2 = new BlockPos(n, n2 + 1, n3);
        BlockPos blockPos3 = new BlockPos(n, n2 - 1, n3);
        return !AStarPathFinder.checkBlockPos(blockPos) && !AStarPathFinder.checkBlockPos(blockPos2) && (AStarPathFinder.checkBlockPos(blockPos3) || !bl) && AStarPathFinder.checkBlockPos2(blockPos3);
    }

    public ArrayList<PathVec3> getArrayList() {
        return this.list;
    }

    private static boolean checkBlockPos(BlockPos blockPos) {
        return Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()).isEnabled() || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockSlab || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockStairs || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockCactus || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockChest || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockEnderChest || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockSkull || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockPane || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockFence || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockWall || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockGlass || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockPistonBase || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockPistonExtension || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockPistonMoving || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockStainedGlass || Minecraft.getMinecraft().theWorld.computeBlock(blockPos.getX(), blockPos.getY(), blockPos.getZ()) instanceof BlockTrapDoor;
    }

    public PathHub computePathHub(PathVec3 helper39) {
        for (PathHub helper39Holder2 : this.list2) {
            if (helper39Holder2.getPathVec3().getAmount2() != helper39.getAmount2() || helper39Holder2.getPathVec3().getAmount() != helper39.getAmount() || helper39Holder2.getPathVec3().getAmount3() != helper39.getAmount3()) continue;
            return helper39Holder2;
        }
        for (PathHub helper39Holder2 : this.list3) {
            if (helper39Holder2.getPathVec3().getAmount2() != helper39.getAmount2() || helper39Holder2.getPathVec3().getAmount() != helper39.getAmount() || helper39Holder2.getPathVec3().getAmount3() != helper39.getAmount3()) continue;
            return helper39Holder2;
        }
        return null;
    }
}

