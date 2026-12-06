/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.pathfinding;

import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class PathNavigate {
    private final PathFinder pathFinder;
    public double speed;
    private int ticksAtLastPos;
    private int totalTicks;
    public PathEntity currentPath;
    public World worldObj;
    private float heightRequirement = 1.0f;
    private final IAttributeInstance pathSearchRange;
    private Vec3d lastPosCheck = new Vec3d(0.0, 0.0, 0.0);
    public EntityLiving theEntity;

    public PathEntity getPath() {
        return this.currentPath;
    }

    public boolean noPath() {
        return this.currentPath == null || this.currentPath.isFinished();
    }

    public void checkForStuck(Vec3d helper19) {
        if (this.totalTicks - this.ticksAtLastPos > 100) {
            if (helper19.calculateAmount2(this.lastPosCheck) < 2.25) {
                this.clearPathEntity();
            }
            this.ticksAtLastPos = this.totalTicks;
            this.lastPosCheck = helper19;
        }
    }

    public boolean isInLiquid() {
        return this.theEntity.isInWater() || this.theEntity.isInLava();
    }

    public boolean tryMoveToEntityLiving(Entity entity, double d) {
        PathEntity pathEntity = this.getPathToEntityLiving(entity);
        return pathEntity != null && this.setPath(pathEntity, d);
    }

    public void setSpeed(double d) {
        this.speed = d;
    }

    public boolean setPath(PathEntity pathEntity, double d) {
        if (pathEntity == null) {
            this.currentPath = null;
            return false;
        }
        if (!pathEntity.isSamePath(this.currentPath)) {
            this.currentPath = pathEntity;
        }
        this.removeSunnyPath();
        if (this.currentPath.getCurrentPathLength() == 0) {
            return false;
        }
        this.speed = d;
        Vec3d helper19 = this.getEntityPosition();
        this.ticksAtLastPos = this.totalTicks;
        this.lastPosCheck = helper19;
        return true;
    }

    public float getPathSearchRange() {
        return (float)this.pathSearchRange.getAttributeValue();
    }

    public void onUpdateNavigation() {
        ++this.totalTicks;
        if (!this.noPath()) {
            Object object;
            Vec3d helper19;
            if (this.canNavigate()) {
                this.pathFollow();
            } else if (this.currentPath != null && this.currentPath.getCurrentPathIndex() < this.currentPath.getCurrentPathLength()) {
                helper19 = this.getEntityPosition();
                object = this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex());
                if (helper19.doubleValue3 > ((Vec3d)object).doubleValue3 && !this.theEntity.onGround && MathHelper.floor_double(helper19.doubleValue) == MathHelper.floor_double(((Vec3d)object).doubleValue) && MathHelper.floor_double(helper19.doubleValue2) == MathHelper.floor_double(((Vec3d)object).doubleValue2)) {
                    this.currentPath.setCurrentPathIndex(this.currentPath.getCurrentPathIndex() + 1);
                }
            }
            if (!this.noPath() && (helper19 = this.currentPath.getPosition(this.theEntity)) != null) {
                object = new AxisAlignedBB(helper19.doubleValue, helper19.doubleValue3, helper19.doubleValue2, helper19.doubleValue, helper19.doubleValue3, helper19.doubleValue2).expand(0.5, 0.5, 0.5);
                List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this.theEntity, ((AxisAlignedBB)object).addCoord(0.0, -1.0, 0.0));
                double d = -1.0;
                object = ((AxisAlignedBB)object).offset(0.0, 1.0, 0.0);
                for (AxisAlignedBB axisAlignedBB : list) {
                    d = axisAlignedBB.calculateYOffset((AxisAlignedBB)object, d);
                }
                this.theEntity.getMoveHelper().setMoveTo(helper19.doubleValue, helper19.doubleValue3 + d, helper19.doubleValue2, this.speed);
            }
        }
    }

    public PathNavigate(EntityLiving entityLiving, World worldObj) {
        this.theEntity = entityLiving;
        this.worldObj = worldObj;
        this.pathSearchRange = entityLiving.getEntityAttribute(SharedMonsterAttributes.followRange);
        this.pathFinder = this.getPathFinder();
    }

    public void removeSunnyPath() {
    }

    public abstract Vec3d getEntityPosition();

    public abstract boolean canNavigate();

    public boolean tryMoveToXYZ(double d, double d2, double d3, double d4) {
        PathEntity pathEntity = this.getPathToXYZ(MathHelper.floor_double(d), (int)d2, MathHelper.floor_double(d3));
        return this.setPath(pathEntity, d4);
    }

    public final PathEntity getPathToXYZ(double d, double d2, double d3) {
        return this.getPathToPos(new BlockPos(MathHelper.floor_double(d), (int)d2, MathHelper.floor_double(d3)));
    }

    public PathEntity getPathToPos(BlockPos blockPos) {
        if (!this.canNavigate()) {
            return null;
        }
        float pathSearchRange = this.getPathSearchRange();
        this.worldObj.theProfiler.startSection("pathfind");
        BlockPos blockPos2 = new BlockPos(this.theEntity);
        int n = (int)(pathSearchRange + 8.0f);
        ChunkCache chunkCache = new ChunkCache(this.worldObj, blockPos2.add(-n, -n, -n), blockPos2.add(n, n, n), 0);
        PathEntity pathEntity = this.pathFinder.createEntityPathTo((IBlockAccess)chunkCache, (Entity)this.theEntity, blockPos, pathSearchRange);
        this.worldObj.theProfiler.endSection();
        return pathEntity;
    }

    public void clearPathEntity() {
        this.currentPath = null;
    }

    public void setHeightRequirement(float f) {
        this.heightRequirement = f;
    }

    public abstract PathFinder getPathFinder();

    public PathEntity getPathToEntityLiving(Entity entity) {
        if (!this.canNavigate()) {
            return null;
        }
        float pathSearchRange = this.getPathSearchRange();
        this.worldObj.theProfiler.startSection("pathfind");
        BlockPos blockPos = new BlockPos(this.theEntity).up();
        int n = (int)(pathSearchRange + 16.0f);
        ChunkCache chunkCache = new ChunkCache(this.worldObj, blockPos.add(-n, -n, -n), blockPos.add(n, n, n), 0);
        PathEntity pathEntity = this.pathFinder.createEntityPathTo((IBlockAccess)chunkCache, (Entity)this.theEntity, entity, pathSearchRange);
        this.worldObj.theProfiler.endSection();
        return pathEntity;
    }

    public void pathFollow() {
        int n;
        Vec3d helper19 = this.getEntityPosition();
        int currentPathLength = this.currentPath.getCurrentPathLength();
        for (int i = this.currentPath.getCurrentPathIndex(); i < this.currentPath.getCurrentPathLength(); ++i) {
            if (this.currentPath.getPathPointFromIndex((int)i).yCoord == (int)helper19.doubleValue3) continue;
            currentPathLength = i;
            break;
        }
        float f = this.theEntity.width * this.theEntity.width * this.heightRequirement;
        for (n = this.currentPath.getCurrentPathIndex(); n < currentPathLength; ++n) {
            Vec3d helper192 = this.currentPath.getVectorFromIndex(this.theEntity, n);
            if (!(helper19.calculateAmount2(helper192) < (double)f)) continue;
            this.currentPath.setCurrentPathIndex(n + 1);
        }
        n = MathHelper.ceiling_float_int(this.theEntity.width);
        int n3 = (int)this.theEntity.height + 1;
        int n4 = n;
        for (int i = currentPathLength - 1; i >= this.currentPath.getCurrentPathIndex(); --i) {
            if (!this.isDirectPathBetweenPoints(helper19, this.currentPath.getVectorFromIndex(this.theEntity, i), n, n3, n4)) continue;
            this.currentPath.setCurrentPathIndex(i);
            break;
        }
        this.checkForStuck(helper19);
    }

    public abstract boolean isDirectPathBetweenPoints(Vec3d vec3d, Vec3d vec3d2, int n, int n2, int n3);
}

