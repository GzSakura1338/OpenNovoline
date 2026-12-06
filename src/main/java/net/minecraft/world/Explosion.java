/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class Explosion {
    private final Map<EntityPlayer, Vec3d> playerKnockbackMap;
    private final Entity exploder;
    private final boolean isSmoking;
    private final double explosionY;
    private final List<BlockPos> affectedBlockPositions;
    private final double explosionX;
    private final float explosionSize;
    private final boolean isFlaming;
    private final double explosionZ;
    private final Random explosionRNG = new Random();
    private final World worldObj;

    public Explosion(World worldObj, Entity exploder, double explosionX, double explosionY, double explosionZ, float explosionSize, boolean bl, boolean bl2, List<BlockPos> list) {
        this(worldObj, exploder, explosionX, explosionY, explosionZ, explosionSize, bl, bl2);
        this.affectedBlockPositions.addAll(list);
    }

    public List<BlockPos> getAffectedBlockPositions() {
        return this.affectedBlockPositions;
    }

    public void doExplosionA() {
        double d;
        double d2;
        double d3;
        int n;
        int n2;
        HashSet<BlockPos> hashSet = Sets.newHashSet();
        for (int i = 0; i < 16; ++i) {
            for (n2 = 0; n2 < 16; ++n2) {
                for (n = 0; n < 16; ++n) {
                    if (i != 0 && i != 15 && n2 != 0 && n2 != 15 && n != 0 && n != 15) continue;
                    double d4 = (float)i / 15.0f * 2.0f - 1.0f;
                    double d5 = (float)n2 / 15.0f * 2.0f - 1.0f;
                    double d6 = (float)n / 15.0f * 2.0f - 1.0f;
                    double d7 = Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
                    d4 /= d7;
                    d5 /= d7;
                    d6 /= d7;
                    d3 = this.explosionX;
                    d2 = this.explosionY;
                    d = this.explosionZ;
                    for (float f = this.explosionSize * (0.7f + this.worldObj.rand.nextFloat() * 0.6f); f > 0.0f; f -= 0.22500001f) {
                        BlockPos blockPos = new BlockPos(d3, d2, d);
                        IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
                        if (iBlockState.getBlock().getMaterial() != Material.air) {
                            float f2 = this.exploder != null ? this.exploder.getExplosionResistance(this, this.worldObj, blockPos, iBlockState) : iBlockState.getBlock().getExplosionResistance(null);
                            f -= (f2 + 0.3f) * 0.3f;
                        }
                        if (f > 0.0f && (this.exploder == null || this.exploder.verifyExplosion(this, this.worldObj, blockPos, iBlockState, f))) {
                            hashSet.add(blockPos);
                        }
                        d3 += d4 * (double)0.3f;
                        d2 += d5 * (double)0.3f;
                        d += d6 * (double)0.3f;
                    }
                }
            }
        }
        this.affectedBlockPositions.addAll(hashSet);
        float f = this.explosionSize * 2.0f;
        n2 = MathHelper.floor_double(this.explosionX - (double)f - 1.0);
        n = MathHelper.floor_double(this.explosionX + (double)f + 1.0);
        int n3 = MathHelper.floor_double(this.explosionY - (double)f - 1.0);
        int n4 = MathHelper.floor_double(this.explosionY + (double)f + 1.0);
        int n5 = MathHelper.floor_double(this.explosionZ - (double)f - 1.0);
        int n6 = MathHelper.floor_double(this.explosionZ + (double)f + 1.0);
        List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, new AxisAlignedBB(n2, n3, n5, n, n4, n6));
        Vec3d helper19 = new Vec3d(this.explosionX, this.explosionY, this.explosionZ);
        for (Entity entity : list) {
            double d8;
            double d9;
            Entity entity2 = entity;
            if (entity2.isImmuneToExplosions() || !((d3 = entity2.getDistance(this.explosionX, this.explosionY, this.explosionZ) / (double)f) <= 1.0) || (d9 = (double)((float)Math.sqrt((d2 = entity2.posX - this.explosionX) * d2 + (d = entity2.posY + (double)entity2.getEyeHeight() - this.explosionY) * d + (d8 = entity2.posZ - this.explosionZ) * d8))) == 0.0) continue;
            d2 /= d9;
            d /= d9;
            d8 /= d9;
            double d10 = this.worldObj.getBlockDensity(helper19, entity2.getEntityBoundingBox());
            double d11 = (1.0 - d3) * d10;
            entity2.attackEntityFrom(DamageSource.setExplosionSource(this), (int)((d11 * d11 + d11) / 2.0 * 8.0 * (double)f + 1.0));
            double d12 = EnchantmentProtection.getBlastDamageReduction(entity2, d11);
            entity2.motionX += d2 * d12;
            entity2.motionY += d * d12;
            entity2.motionZ += d8 * d12;
            if (!(entity2 instanceof EntityPlayer) || ((EntityPlayer)entity2).capabilities.isDisableDamage()) continue;
            this.playerKnockbackMap.put((EntityPlayer)entity2, new Vec3d(d2 * d11, d * d11, d8 * d11));
        }
    }

    public Explosion(World worldObj, Entity exploder, double explosionX, double explosionY, double explosionZ, float explosionSize, List<BlockPos> list) {
        this(worldObj, exploder, explosionX, explosionY, explosionZ, explosionSize, false, true, list);
    }

    public void doExplosionB(boolean bl) {
        this.worldObj.playSoundEffect(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 4.0f, (1.0f + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2f) * 0.7f);
        if (this.explosionSize >= 2.0f && this.isSmoking) {
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0, new int[0]);
        } else {
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0, new int[0]);
        }
        if (this.isSmoking) {
            for (BlockPos blockPos : this.affectedBlockPositions) {
                Block block = this.worldObj.getBlockState(blockPos).getBlock();
                if (bl) {
                    double d = (float)blockPos.getX() + this.worldObj.rand.nextFloat();
                    double d2 = (float)blockPos.getY() + this.worldObj.rand.nextFloat();
                    double d3 = (float)blockPos.getZ() + this.worldObj.rand.nextFloat();
                    double d4 = d - this.explosionX;
                    double d5 = d2 - this.explosionY;
                    double d6 = d3 - this.explosionZ;
                    double d7 = (float)Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
                    d4 /= d7;
                    d5 /= d7;
                    d6 /= d7;
                    double d8 = 0.5 / (d7 / (double)this.explosionSize + 0.1);
                    this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, (d + this.explosionX * 1.0) / 2.0, (d2 + this.explosionY * 1.0) / 2.0, (d3 + this.explosionZ * 1.0) / 2.0, d4 *= (d8 *= (double)(this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3f)), d5 *= d8, d6 *= d8, new int[0]);
                    this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, d2, d3, d4, d5, d6, new int[0]);
                }
                if (block.getMaterial() == Material.air) continue;
                if (block.canDropFromExplosion(this)) {
                    block.dropBlockAsItemWithChance(this.worldObj, blockPos, this.worldObj.getBlockState(blockPos), 1.0f / this.explosionSize, 0);
                }
                this.worldObj.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
                block.onBlockDestroyedByExplosion(this.worldObj, blockPos, this);
            }
        }
        if (this.isFlaming) {
            for (BlockPos blockPos : this.affectedBlockPositions) {
                if (this.worldObj.getBlockState(blockPos).getBlock().getMaterial() != Material.air || !this.worldObj.getBlockState(blockPos.down()).getBlock().isFullBlock() || this.explosionRNG.nextInt(3) != 0) continue;
                this.worldObj.setBlockState(blockPos, Blocks.fire.getDefaultState());
            }
        }
    }

    public void clearAffectedBlockPositions() {
        this.affectedBlockPositions.clear();
    }

    public EntityLivingBase getExplosivePlacedBy() {
        return this.exploder == null ? null : (this.exploder instanceof EntityTNTPrimed ? ((EntityTNTPrimed)this.exploder).getTntPlacedBy() : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase)this.exploder : null));
    }

    public Explosion(World worldObj, Entity exploder, double explosionX, double explosionY, double explosionZ, float explosionSize, boolean bl, boolean bl2) {
        this.affectedBlockPositions = Lists.newArrayList();
        this.playerKnockbackMap = Maps.newHashMap();
        this.worldObj = worldObj;
        this.exploder = exploder;
        this.explosionSize = explosionSize;
        this.explosionX = explosionX;
        this.explosionY = explosionY;
        this.explosionZ = explosionZ;
        this.isFlaming = bl;
        this.isSmoking = bl2;
    }

    public Map<EntityPlayer, Vec3d> getPlayerKnockbackMap() {
        return this.playerKnockbackMap;
    }
}

