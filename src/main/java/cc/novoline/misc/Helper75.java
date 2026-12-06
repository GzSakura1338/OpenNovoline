/*
 * Decompiled with CFR 0.152.
 */
package cc.novoline.misc;

import cc.novoline.misc.Helper45;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.util.BlockPos;

public class Helper75 {
    public static Helper75 helper75;

    private static int calculateNumber(Helper45 helper45, BlockPos blockPos) {
        int n = Math.abs(helper45.getNumber3() - blockPos.getX());
        int n2 = Math.abs(helper45.getNumber2() - blockPos.getZ());
        int n3 = 0;
        if (n > 0) {
            for (int i = n; i > 0; --i) {
                n3 += 14;
            }
            if (n2 > 1) {
                n3 += 10 * --n2;
            }
            return n3;
        }
        if (n2 > 0) {
            for (int i = n2; i > 0; --i) {
                n3 += 14;
            }
            if (n > 1) {
                n3 += 10 * --n;
            }
            return n3;
        }
        return 0;
    }

    private int calculateNumber(Helper45 helper45, Helper45 helper452) {
        int n = Math.abs(helper45.getNumber3() - helper452.getNumber3());
        int n2 = Math.abs(helper45.getNumber2() - helper452.getNumber2());
        int n3 = 0;
        if (n > 0) {
            for (int i = n; i > 0; --i) {
                n3 += 14;
            }
            if (n2 > 1) {
                n3 += 10 * --n2;
            }
            return n3;
        }
        if (n2 > 0) {
            for (int i = n2; i > 0; --i) {
                n3 += 14;
            }
            if (n > 1) {
                n3 += 10 * --n;
            }
            return n3;
        }
        return 0;
    }

    public static List<Helper45> createList(BlockPos blockPos, BlockPos blockPos2) {
        CopyOnWriteArrayList<Helper45> copyOnWriteArrayList = new CopyOnWriteArrayList<Helper45>();
        CopyOnWriteArrayList<Helper45> copyOnWriteArrayList2 = new CopyOnWriteArrayList<Helper45>();
        Helper45 helper452 = new Helper45(blockPos.getX(), blockPos.getZ(), 0, 0);
        Helper45 helper453 = new Helper45(blockPos.getX(), blockPos.getZ(), 0, Helper75.calculateNumber(new Helper45(blockPos.getX(), blockPos.getZ(), 0, 0), blockPos2));
        Helper45 helper454 = new Helper45(blockPos2.getX(), blockPos2.getZ(), Helper75.calculateNumber(new Helper45(blockPos2.getX(), blockPos2.getZ(), 0, 0), blockPos), 0);
        for (int i = 0; i < 1000; ++i) {
            CopyOnWriteArrayList<Helper45> copyOnWriteArrayList3 = new CopyOnWriteArrayList<Helper45>();
            for (int j = -1; j < 2; ++j) {
                for (int k = 1; k > -2; --k) {
                    if (Helper75.checkNumber(helper452.intValue2 + j, helper452.intValue5 + k, copyOnWriteArrayList2)) continue;
                    copyOnWriteArrayList3.add(new Helper45(helper452.intValue2 + j, helper452.intValue5 + k, Helper75.calculateNumber(helper453, new BlockPos(helper452.intValue2 + j, 0, helper452.intValue5 + k)), Helper75.calculateNumber(helper454, new BlockPos(helper452.intValue2 + j, 0, helper452.intValue5 + k))));
                }
            }
            copyOnWriteArrayList2.addAll(copyOnWriteArrayList3);
            helper452 = (Helper45)copyOnWriteArrayList3.stream().sorted(Comparator.comparingDouble(helper45 -> helper45.getNumber())).collect(Collectors.toList()).get(0);
            copyOnWriteArrayList.add(helper452);
            if (helper452.intValue == 0) break;
        }
        return copyOnWriteArrayList;
    }

    private static boolean checkNumber(int n, int n2, List<Helper45> list) {
        for (Helper45 helper45 : list) {
            if (helper45.intValue2 != n || helper45.intValue5 != n2) continue;
            return true;
        }
        return false;
    }
}

