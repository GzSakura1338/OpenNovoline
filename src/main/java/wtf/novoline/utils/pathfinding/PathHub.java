/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.utils.pathfinding;

import java.util.ArrayList;

public class PathHub {
    private PathVec3 pathVec3;
    private ArrayList<PathVec3> list;
    private double doubleValue;
    private double doubleValue2;
    private PathHub pathHub;
    private double doubleValue3;
    public final AStarPathFinder aStarPathFinder;

    /*
     * Ignored method signature, as it can't be verified against descriptor
     */
    public PathHub(AStarPathFinder helper39Holder, PathVec3 helper39, PathHub helper39Holder2, ArrayList list, double doubleValue3, double doubleValue, double doubleValue2) {
        this.aStarPathFinder = helper39Holder;
        this.pathVec3 = null;
        this.pathHub = null;
        this.pathVec3 = helper39;
        this.pathHub = helper39Holder2;
        this.list = list;
        this.doubleValue3 = doubleValue3;
        this.doubleValue = doubleValue;
        this.doubleValue2 = doubleValue2;
    }

    public PathHub getPathHub() {
        return this.pathHub;
    }

    public double getAmount2() {
        return this.doubleValue2;
    }

    public void setAmount3(double d) {
        this.doubleValue3 = d;
    }

    public double getAmount() {
        return this.doubleValue;
    }

    public void setAmount2(double d) {
        this.doubleValue = d;
    }

    public PathVec3 getPathVec3() {
        return this.pathVec3;
    }

    public ArrayList<PathVec3> getArrayList() {
        return this.list;
    }

    public void setAmount(double d) {
        this.doubleValue2 = d;
    }

    public void setArrayList(ArrayList<PathVec3> arrayList) {
        this.list = arrayList;
    }

    public void setPathHub(PathHub helper39Holder2) {
        this.pathHub = helper39Holder2;
    }

    public double getAmount3() {
        return this.doubleValue3;
    }

    public void setPathVec3(PathVec3 helper39) {
        this.pathVec3 = helper39;
    }
}

