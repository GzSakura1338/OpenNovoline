/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.EntityVillager;

public class EntityAIPlay
extends EntityAIBase {
    private int playTime;
    private EntityLivingBase targetVillager;
    private EntityVillager villagerObj;
    private double speed;

    @Override
    public void startExecuting() {
        if (this.targetVillager != null) {
            this.villagerObj.setPlaying(true);
        }
        this.playTime = 1000;
    }

    @Override
    public void updateTask() {
        --this.playTime;
        if (this.targetVillager != null) {
            if (this.villagerObj.getDistanceSqToEntity(this.targetVillager) > 4.0) {
                this.villagerObj.getNavigator().tryMoveToEntityLiving(this.targetVillager, this.speed);
            }
        } else if (this.villagerObj.getNavigator().noPath()) {
            Vec3d helper19 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
            if (helper19 == null) {
                return;
            }
            this.villagerObj.getNavigator().tryMoveToXYZ(helper19.doubleValue, helper19.doubleValue3, helper19.doubleValue2, this.speed);
        }
    }

    @Override
    public void resetTask() {
        this.villagerObj.setPlaying(false);
        this.targetVillager = null;
    }

    @Override
    public boolean shouldExecute() {
        if (this.villagerObj.getGrowingAge() >= 0) {
            return false;
        }
        if (this.villagerObj.getRNG().nextInt(400) != 0) {
            return false;
        }
        List<EntityVillager> list = this.villagerObj.worldObj.getEntitiesWithinAABB(EntityVillager.class, this.villagerObj.getEntityBoundingBox().expand(6.0, 3.0, 6.0));
        double d = Double.MAX_VALUE;
        for (EntityVillager entityVillager : list) {
            double d2;
            if (entityVillager == this.villagerObj || entityVillager.isPlaying() || entityVillager.getGrowingAge() >= 0 || !((d2 = entityVillager.getDistanceSqToEntity(this.villagerObj)) <= d)) continue;
            d = d2;
            this.targetVillager = entityVillager;
        }
        if (this.targetVillager == null) {
            Vec3d helper19 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
            return helper19 != null;
        }
        return true;
    }

    public EntityAIPlay(EntityVillager villagerObj, double speed) {
        this.villagerObj = villagerObj;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean continueExecuting() {
        return this.playTime > 0;
    }
}

