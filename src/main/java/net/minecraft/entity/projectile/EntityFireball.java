/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.projectile;

import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class EntityFireball
extends Entity {
    private int ticksInAir;
    private int ticksAlive;
    public double accelerationY;
    public double accelerationX;
    public double accelerationZ;
    private int zTile = -1;
    private boolean inGround;
    public EntityLivingBase shootingEntity;
    private Block inTile;
    private int yTile = -1;
    private int xTile = -1;

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setShort("xTile", (short)this.xTile);
        nBTTagCompound.setShort("yTile", (short)this.yTile);
        nBTTagCompound.setShort("zTile", (short)this.zTile);
        ResourceLocation resourceLocation = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
        nBTTagCompound.setString("inTile", resourceLocation == null ? "" : resourceLocation.toString());
        nBTTagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
        nBTTagCompound.setTag("direction", this.newDoubleNBTList(this.motionX, this.motionY, this.motionZ));
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public float getCollisionBorderSize() {
        return 1.0f;
    }

    public EntityFireball(World world, double d, double d2, double d3, double d4, double d5, double d6) {
        super(world);
        this.setSize(1.0f, 1.0f);
        this.setLocationAndAngles(d, d2, d3, this.rotationYaw, this.rotationPitch);
        this.setPosition(d, d2, d3);
        double d7 = (float)Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
        this.accelerationX = d4 / d7 * 0.1;
        this.accelerationY = d5 / d7 * 0.1;
        this.accelerationZ = d6 / d7 * 0.1;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        this.setBeenAttacked();
        if (damageSource.getEntity() != null) {
            Vec3d helper19 = damageSource.getEntity().getLookVec();
            if (helper19 != null) {
                this.motionX = helper19.doubleValue;
                this.motionY = helper19.doubleValue3;
                this.motionZ = helper19.doubleValue2;
                this.accelerationX = this.motionX * 0.1;
                this.accelerationY = this.motionY * 0.1;
                this.accelerationZ = this.motionZ * 0.1;
            }
            if (damageSource.getEntity() instanceof EntityLivingBase) {
                this.shootingEntity = (EntityLivingBase)damageSource.getEntity();
            }
            return true;
        }
        return false;
    }

    public float getMotionFactor() {
        return 0.95f;
    }

    @Override
    public float getBrightness(float f) {
        return 1.0f;
    }

    public EntityFireball(World world) {
        super(world);
        this.setSize(1.0f, 1.0f);
    }

    public abstract void onImpact(MovingObjectPosition movingObjectPosition);

    public EntityFireball(World world, EntityLivingBase entityLivingBase, double d, double d2, double d3) {
        super(world);
        this.shootingEntity = entityLivingBase;
        this.setSize(1.0f, 1.0f);
        this.setLocationAndAngles(entityLivingBase.posX, entityLivingBase.posY, entityLivingBase.posZ, entityLivingBase.rotationYaw, entityLivingBase.rotationPitch);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.motionZ = 0.0;
        this.motionY = 0.0;
        this.motionX = 0.0;
        double d4 = (float)Math.sqrt((d += this.rand.nextGaussian() * 0.4) * d + (d2 += this.rand.nextGaussian() * 0.4) * d2 + (d3 += this.rand.nextGaussian() * 0.4) * d3);
        this.accelerationX = d / d4 * 0.1;
        this.accelerationY = d2 / d4 * 0.1;
        this.accelerationZ = d3 / d4 * 0.1;
    }

    @Override
    public void entityInit() {
    }

    @Override
    public void onUpdate() {
        if (this.worldObj.isRemote || (this.shootingEntity == null || !this.shootingEntity.isDead) && this.worldObj.isBlockLoaded(new BlockPos(this))) {
            float f;
            super.onUpdate();
            this.setFire(1);
            if (this.inGround) {
                if (this.worldObj.getBlockState(new BlockPos(this.xTile, this.yTile, this.zTile)).getBlock() == this.inTile) {
                    ++this.ticksAlive;
                    if (this.ticksAlive == 600) {
                        this.setDead();
                    }
                    return;
                }
                this.inGround = false;
                this.motionX *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionY *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionZ *= (double)(this.rand.nextFloat() * 0.2f);
                this.ticksAlive = 0;
                this.ticksInAir = 0;
            } else {
                ++this.ticksInAir;
            }
            Vec3d helper19 = new Vec3d(this.posX, this.posY, this.posZ);
            Vec3d helper192 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            MovingObjectPosition movingObjectPosition = this.worldObj.rayTraceBlocks(helper19, helper192);
            helper19 = new Vec3d(this.posX, this.posY, this.posZ);
            helper192 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            if (movingObjectPosition != null) {
                helper192 = new Vec3d(movingObjectPosition.hitVec.doubleValue, movingObjectPosition.hitVec.doubleValue3, movingObjectPosition.hitVec.doubleValue2);
            }
            Entity entity = null;
            List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
            double d = 0.0;
            for (Entity entity2 : list) {
                double d2;
                Entity entity3 = entity2;
                if (!entity3.canBeCollidedWith() || entity3.isEntityEqual(this.shootingEntity) && this.ticksInAir < 25) continue;
                f = 0.3f;
                AxisAlignedBB axisAlignedBB = entity3.getEntityBoundingBox().expand(f, f, f);
                MovingObjectPosition movingObjectPosition2 = axisAlignedBB.calculateIntercept(helper19, helper192);
                if (movingObjectPosition2 == null || !((d2 = helper19.calculateAmount2(movingObjectPosition2.hitVec)) < d) && d != 0.0) continue;
                entity = entity3;
                d = d2;
            }
            if (entity != null) {
                movingObjectPosition = new MovingObjectPosition(entity);
            }
            if (movingObjectPosition != null) {
                this.onImpact(movingObjectPosition);
            }
            this.posX += this.motionX;
            this.posY += this.motionY;
            this.posZ += this.motionZ;
            float f2 = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
            this.rotationYaw = (float)(MathHelper.atan2(this.motionZ, this.motionX) * 180.0 / Math.PI) + 90.0f;
            this.rotationPitch = (float)(MathHelper.atan2(f2, this.motionY) * 180.0 / Math.PI) - 90.0f;
            while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
                this.prevRotationPitch -= 360.0f;
            }
            while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
                this.prevRotationPitch += 360.0f;
            }
            while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
                this.prevRotationYaw -= 360.0f;
            }
            while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
                this.prevRotationYaw += 360.0f;
            }
            this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2f;
            this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2f;
            float motionFactor = this.getMotionFactor();
            if (this.isInWater()) {
                for (int i = 0; i < 4; ++i) {
                    f = 0.25f;
                    this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)f, this.posY - this.motionY * (double)f, this.posZ - this.motionZ * (double)f, this.motionX, this.motionY, this.motionZ, new int[0]);
                }
                motionFactor = 0.8f;
            }
            this.motionX += this.accelerationX;
            this.motionY += this.accelerationY;
            this.motionZ += this.accelerationZ;
            this.motionX *= (double)motionFactor;
            this.motionY *= (double)motionFactor;
            this.motionZ *= (double)motionFactor;
            this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + 0.5, this.posZ, 0.0, 0.0, 0.0, new int[0]);
            this.setPosition(this.posX, this.posY, this.posZ);
        } else {
            this.setDead();
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        this.xTile = nBTTagCompound.getShort("xTile");
        this.yTile = nBTTagCompound.getShort("yTile");
        this.zTile = nBTTagCompound.getShort("zTile");
        this.inTile = nBTTagCompound.hasKey("inTile", 8) ? Block.getBlockFromName(nBTTagCompound.getString("inTile")) : Block.getBlockById(nBTTagCompound.getByte("inTile") & 0xFF);
        boolean bl = this.inGround = nBTTagCompound.getByte("inGround") == 1;
        if (nBTTagCompound.hasKey("direction", 9)) {
            NBTTagList nBTTagList = nBTTagCompound.getTagList("direction", 6);
            this.motionX = nBTTagList.getDoubleAt(0);
            this.motionY = nBTTagList.getDoubleAt(1);
            this.motionZ = nBTTagList.getDoubleAt(2);
        } else {
            this.setDead();
        }
    }

    @Override
    public int getBrightnessForRender(float f) {
        return 0xF000F0;
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        double d2 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
        if (Double.isNaN(d2)) {
            d2 = 4.0;
        }
        return d < (d2 *= 64.0) * d2;
    }
}

