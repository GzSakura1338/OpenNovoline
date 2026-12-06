/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.LivingUpdateEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import com.google.common.base.Predicates;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.CombatTracker;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.event.JumpEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.visuals.Animations;

public abstract class EntityLivingBase
extends Entity {
    private static final UUID sprintingSpeedBoostModifierUUID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier sprintingSpeedBoostModifier = new AttributeModifier(sprintingSpeedBoostModifierUUID, "Sprinting speed boost", 0.3f, 2).setSaved(false);
    public float prevRenderYawOffset;
    public float renderYawOffset;
    public float prevRenderPitch;
    private float absorptionAmount;
    public float prevMovedDistance;
    public int maxHurtTime;
    public double newRotationYaw;
    private double doubleValue = 0.42f;
    public int scoreValue;
    public double newPosZ;
    private final CombatTracker _combatTracker = new CombatTracker(this);
    public float swingProgress;
    private int revengeTimer;
    private boolean potionsNeedUpdate = true;
    public double newPosY;
    public int swingProgressInt;
    public float onGroundSpeedFactor;
    public double newRotationPitch;
    public float renderPitch;
    public float attackedAtYaw;
    public int newPosRotationIncrements;
    public float cameraPitch;
    public float rotationYawHead;
    private float landMovementFactor;
    public int hurtTime;
    private final ItemStack[] previousEquipment;
    public boolean isJumping2;
    private EntityLivingBase entityLivingToAttack;
    public int ticksElytraFlying;
    public float moveForward;
    public int arrowHitTimer;
    public int maxHurtResistantTime = 20;
    public boolean dead;
    public int deathTime;
    public double newPosX;
    private int lastAttackerTime;
    public float limbSwing;
    public float jumpMovementFactor = 0.02f;
    public boolean isJumping;
    public float prevLimbSwingAmount;
    public float prevOnGroundSpeedFactor;
    private BaseAttributeMap attributeMap;
    public float limbSwingAmount;
    public boolean isSwingInProgress;
    public float movedDistance;
    public EntityPlayer attackingPlayer;
    public float prevSwingProgress;
    private int jumpTicks;
    public float lastDamage;
    public int recentlyHit;
    private final Map<Integer, PotionEffect> activePotionsMap = Maps.newHashMap();
    public float prevCameraPitch;
    public float randomYawVelocity;
    private EntityLivingBase lastAttacker;
    public float moveStrafing;
    public int entityAge;
    public float prevRotationYawHead;

    @Override
    public void performHurtAnimation() {
        this.maxHurtTime = 10;
        this.hurtTime = 10;
        this.attackedAtYaw = 0.0f;
    }

    @Override
    public void setRotationYawHead(float f) {
        this.rotationYawHead = f;
    }

    @Override
    public void setBeenAttacked() {
        this.velocityChanged = this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
    }

    public void onFinishedPotionEffect(PotionEffect potionEffect) {
        this.potionsNeedUpdate = true;
        if (!this.worldObj.isRemote) {
            Potion.potionTypes[potionEffect.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), potionEffect.getAmplifier());
        }
    }

    public abstract ItemStack getEquipmentInSlot(int n);

    public float getAbsorptionAmount() {
        return this.absorptionAmount;
    }

    @Override
    public void onKillCommand() {
        this.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
    }

    public void setLastAttacker(Entity entity) {
        this.lastAttacker = entity instanceof EntityLivingBase ? (EntityLivingBase)entity : null;
        this.lastAttackerTime = this.ticksExisted;
    }

    @Override
    public boolean canBePushed() {
        return !this.isDead;
    }

    public int getAge() {
        return this.entityAge;
    }

    public int getLastAttackerTime() {
        return this.lastAttackerTime;
    }

    public void renderBrokenItemStack(ItemStack itemStack) {
        this.playSound("random.break", 0.8f, 0.8f + this.worldObj.rand.nextFloat() * 0.4f);
        for (int i = 0; i < 5; ++i) {
            Vec3d helper19 = new Vec3d(((double)this.rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            helper19 = helper19.computeVec3d(-this.rotationPitch * (float)Math.PI / 180.0f);
            helper19 = helper19.computeVec3d2(-this.rotationYaw * (float)Math.PI / 180.0f);
            double d = (double)(-this.rand.nextFloat()) * 0.6 - 0.3;
            Vec3d helper192 = new Vec3d(((double)this.rand.nextFloat() - 0.5) * 0.3, d, 0.6);
            helper192 = helper192.computeVec3d(-this.rotationPitch * (float)Math.PI / 180.0f);
            helper192 = helper192.computeVec3d2(-this.rotationYaw * (float)Math.PI / 180.0f);
            helper192 = helper192.computeVec3d2(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
            this.worldObj.spawnParticle(EnumParticleTypes.ITEM_CRACK, helper192.doubleValue, helper192.doubleValue3, helper192.doubleValue2, helper19.doubleValue, helper19.doubleValue3 + 0.05, helper19.doubleValue2, Item.getIdFromItem(itemStack.getItem()));
        }
    }

    public PotionEffect getActivePotionEffect(Potion potion) {
        return this.activePotionsMap.get(potion.getId());
    }

    public void onNewPotionEffect(PotionEffect potionEffect) {
        this.potionsNeedUpdate = true;
        if (!this.worldObj.isRemote) {
            Potion.potionTypes[potionEffect.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), potionEffect.getAmplifier());
        }
    }

    public abstract ItemStack getHeldItem();

    public void sendEnterCombat() {
    }

    public void dropFewItems(boolean bl, int n) {
    }

    public void onDeath(DamageSource damageSource) {
        Entity entity = damageSource.getEntity();
        EntityLivingBase attackingEntity = this.getAttackingEntity();
        if (this.scoreValue >= 0 && attackingEntity != null) {
            attackingEntity.addToPlayerScore(this, this.scoreValue);
        }
        if (entity != null) {
            entity.onKillEntity(this);
        }
        this.dead = true;
        this.getCombatTracker().reset();
        if (!this.worldObj.isRemote) {
            int n = 0;
            if (entity instanceof EntityPlayer) {
                n = EnchantmentHelper.getLootingModifier((EntityLivingBase)entity);
            }
            if (this.canDropLoot() && this.worldObj.getGameRules().getBoolean("doMobLoot")) {
                this.dropFewItems(this.recentlyHit > 0, n);
                this.dropEquipment(this.recentlyHit > 0, n);
                if (this.recentlyHit > 0 && this.rand.nextFloat() < 0.025f + (float)n * 0.01f) {
                    this.addRandomDrop();
                }
            }
        }
        this.worldObj.setEntityState(this, (byte)3);
    }

    public float getAIMoveSpeed() {
        return this.landMovementFactor;
    }

    public void setAmount(double d) {
        this.motionY = d;
        if (this.isPotionActive(Potion.jump)) {
            d += (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1f);
        }
        if (this.isSprinting()) {
            float f = (float)Math.toRadians(this.rotationYaw);
            this.motionX -= (double)(MathHelper.sin(f) * 0.2f);
            this.motionZ += (double)(MathHelper.cos(f) * 0.2f);
        }
        this.isAirBorne = true;
    }

    public void setRenderPitch(float f) {
        this.renderPitch = f;
    }

    public void addPotionEffect(PotionEffect potionEffect) {
        if (this.isPotionApplicable(potionEffect)) {
            if (this.activePotionsMap.containsKey(potionEffect.getPotionID())) {
                this.activePotionsMap.get(potionEffect.getPotionID()).combine(potionEffect);
                this.onChangedPotionEffect(this.activePotionsMap.get(potionEffect.getPotionID()), true);
            } else {
                this.activePotionsMap.put(potionEffect.getPotionID(), potionEffect);
                this.onNewPotionEffect(potionEffect);
            }
        }
    }

    @Override
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        IAttributeInstance iAttributeInstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (iAttributeInstance.getModifier(sprintingSpeedBoostModifierUUID) != null) {
            iAttributeInstance.removeModifier(sprintingSpeedBoostModifier);
        }
        if (bl) {
            iAttributeInstance.applyModifier(sprintingSpeedBoostModifier);
        }
    }

    public void updateAITick() {
        this.motionY += (double)0.04f;
    }

    public boolean attackEntityAsMob(Entity entity) {
        this.setLastAttacker(entity);
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.worldObj.isRemote) {
            int arrowCountInEntity = this.getArrowCountInEntity();
            if (arrowCountInEntity > 0) {
                if (this.arrowHitTimer <= 0) {
                    this.arrowHitTimer = 20 * (30 - arrowCountInEntity);
                }
                --this.arrowHitTimer;
                if (this.arrowHitTimer <= 0) {
                    this.setArrowCountInEntity(arrowCountInEntity - 1);
                }
            }
            for (int i = 0; i < 5; ++i) {
                ItemStack itemStack = this.previousEquipment[i];
                ItemStack itemStack2 = this.getEquipmentInSlot(i);
                if (ItemStack.areItemStacksEqual(itemStack2, itemStack)) continue;
                ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S04PacketEntityEquipment(this.getEntityId(), i, itemStack2));
                if (itemStack != null) {
                    this.attributeMap.removeAttributeModifiers(itemStack.getAttributeModifiers());
                }
                if (itemStack2 != null) {
                    this.attributeMap.applyAttributeModifiers(itemStack2.getAttributeModifiers());
                }
                this.previousEquipment[i] = itemStack2 == null ? null : itemStack2.copy();
            }
            if (this.ticksExisted % 20 == 0) {
                this.getCombatTracker().reset();
            }
        }
        this.onLivingUpdate();
        double d = this.posX - this.prevPosX;
        double d2 = this.posZ - this.prevPosZ;
        float f = (float)(d * d + d2 * d2);
        float f2 = this.renderYawOffset;
        float f3 = 0.0f;
        this.prevOnGroundSpeedFactor = this.onGroundSpeedFactor;
        float f4 = 0.0f;
        if (f > 0.0025000002f) {
            f4 = 1.0f;
            f3 = (float)Math.sqrt(f) * 3.0f;
            f2 = (float)MathHelper.atan2(d2, d) * 180.0f / (float)Math.PI - 90.0f;
        }
        if (this.swingProgress > 0.0f) {
            f2 = this.rotationYaw;
        }
        if (!this.onGround) {
            f4 = 0.0f;
        }
        this.onGroundSpeedFactor += (f4 - this.onGroundSpeedFactor) * 0.3f;
        this.worldObj.theProfiler.startSection("headTurn");
        f3 = this.updateDistance(f2, f3);
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("rangeChecks");
        while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
            this.prevRotationYaw -= 360.0f;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
            this.prevRotationYaw += 360.0f;
        }
        while (this.renderYawOffset - this.prevRenderYawOffset < -180.0f) {
            this.prevRenderYawOffset -= 360.0f;
        }
        while (this.renderYawOffset - this.prevRenderYawOffset >= 180.0f) {
            this.prevRenderYawOffset += 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
            this.prevRotationPitch -= 360.0f;
        }
        while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
            this.prevRotationPitch += 360.0f;
        }
        while (this.rotationYawHead - this.prevRotationYawHead < -180.0f) {
            this.prevRotationYawHead -= 360.0f;
        }
        while (this.rotationYawHead - this.prevRotationYawHead >= 180.0f) {
            this.prevRotationYawHead += 360.0f;
        }
        this.worldObj.theProfiler.endSection();
        this.movedDistance += f3;
    }

    private int getArmSwingAnimationEnd() {
        int n;
        if (this instanceof EntityPlayerSP) {
            Animations animations = (Animations)Modules.ANIMATIONS.getModule();
            Scaffold scaffold = (Scaffold)Modules.SCAFFOLD.getModule();
            n = animations.isEnabled() && !scaffold.isEnabled() ? 6 + (Integer)animations.getSlowdown().getValue() : (this.isPotionActive(Potion.digSpeed) ? 6 - (1 + this.getActivePotionEffect(Potion.digSpeed).getAmplifier()) : (this.isPotionActive(Potion.digSlowdown) ? 6 + (1 + this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) * 2 : 6));
        } else {
            n = this.isPotionActive(Potion.digSpeed) ? 6 - (1 + this.getActivePotionEffect(Potion.digSpeed).getAmplifier()) : (this.isPotionActive(Potion.digSlowdown) ? 6 + (1 + this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) * 2 : 6);
        }
        return n;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        NBTBase nBTBase;
        this.setAbsorptionAmount(nBTTagCompound.getFloat("AbsorptionAmount"));
        if (nBTTagCompound.hasKey("Attributes", 9) && this.worldObj != null && !this.worldObj.isRemote) {
            SharedMonsterAttributes.setAttributeModifiers(this.getAttributeMap(), nBTTagCompound.getTagList("Attributes", 10));
        }
        if (nBTTagCompound.hasKey("ActiveEffects", 9)) {
            nBTBase = nBTTagCompound.getTagList("ActiveEffects", 10);
            for (int i = 0; i < ((NBTTagList)nBTBase).tagCount(); ++i) {
                NBTTagCompound nBTTagCompound2 = ((NBTTagList)nBTBase).getCompoundTagAt(i);
                PotionEffect potionEffect = PotionEffect.readCustomPotionEffectFromNBT(nBTTagCompound2);
                if (potionEffect == null) continue;
                this.activePotionsMap.put(potionEffect.getPotionID(), potionEffect);
            }
        }
        if (nBTTagCompound.hasKey("HealF", 99)) {
            this.setHealth(nBTTagCompound.getFloat("HealF"));
        } else {
            nBTBase = nBTTagCompound.getTag("Health");
            if (nBTBase == null) {
                this.setHealth(this.getMaxHealth());
            } else if (nBTBase.getId() == 5) {
                this.setHealth(((NBTTagFloat)nBTBase).getFloat());
            } else if (nBTBase.getId() == 2) {
                this.setHealth(((NBTTagShort)nBTBase).getShort());
            }
        }
        this.hurtTime = nBTTagCompound.getShort("HurtTime");
        this.deathTime = nBTTagCompound.getShort("DeathTime");
        this.revengeTimer = nBTTagCompound.getInteger("HurtByTimestamp");
    }

    public boolean isOnTeam(Team team) {
        return this.getTeam() != null && this.getTeam().isSameTeam(team);
    }

    public boolean isPotionApplicable(PotionEffect potionEffect) {
        if (this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD) {
            int potionID = potionEffect.getPotionID();
            return potionID != Potion.regeneration.getId() && potionID != Potion.poison.getId();
        }
        return true;
    }

    public void updatePotionEffects() {
        boolean bl;
        Iterator<Integer> iterator = this.activePotionsMap.keySet().iterator();
        while (iterator.hasNext()) {
            Integer n = iterator.next();
            PotionEffect potionEffect = this.activePotionsMap.get(n);
            if (!potionEffect.onUpdate(this)) {
                if (this.worldObj.isRemote) continue;
                iterator.remove();
                this.onFinishedPotionEffect(potionEffect);
                continue;
            }
            if (potionEffect.getDuration() % 600 != 0) continue;
            this.onChangedPotionEffect(potionEffect, false);
        }
        if (this.potionsNeedUpdate) {
            if (!this.worldObj.isRemote) {
                this.updatePotionMetadata();
            }
            this.potionsNeedUpdate = false;
        }
        int n = this.dataWatcher.getWatchableObjectInt(7);
        boolean bl2 = bl = this.dataWatcher.getWatchableObjectByte(8) > 0;
        if (n > 0) {
            boolean bl3;
            if (!this.isInvisible()) {
                bl3 = this.rand.nextBoolean();
            } else {
                boolean bl4 = bl3 = this.rand.nextInt(15) == 0;
            }
            if (bl) {
                bl3 &= this.rand.nextInt(5) == 0;
            }
            if (bl3 && n > 0) {
                double d = (double)(n >> 16 & 0xFF) / 255.0;
                double d2 = (double)(n >> 8 & 0xFF) / 255.0;
                double d3 = (double)(n & 0xFF) / 255.0;
                this.worldObj.spawnParticle(bl ? EnumParticleTypes.SPELL_MOB_AMBIENT : EnumParticleTypes.SPELL_MOB, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width, d, d2, d3, new int[0]);
            }
        }
    }

    @Override
    public boolean isEntityAlive() {
        return !this.isDead && this.getHealth() > 0.0f;
    }

    public void damageArmor(float f) {
    }

    public int decreaseAirSupply(int n) {
        int n2 = EnchantmentHelper.getRespiration(this);
        return n2 > 0 && this.rand.nextInt(n2 + 1) > 0 ? n : n - 1;
    }

    public float applyPotionDamageCalculations(DamageSource damageSource, float f) {
        float f2;
        int n;
        int n2;
        if (damageSource.isDamageAbsolute()) {
            return f;
        }
        if (this.isPotionActive(Potion.resistance) && damageSource != DamageSource.outOfWorld) {
            n2 = (this.getActivePotionEffect(Potion.resistance).getAmplifier() + 1) * 5;
            n = 25 - n2;
            f2 = f * (float)n;
            f = f2 / 25.0f;
        }
        if (f <= 0.0f) {
            return 0.0f;
        }
        n2 = EnchantmentHelper.getEnchantmentModifierDamage(this.getInventory(), damageSource);
        if (n2 > 20) {
            n2 = 20;
        }
        if (n2 > 0 && n2 <= 20) {
            n = 25 - n2;
            f2 = f * (float)n;
            f = f2 / 25.0f;
        }
        return f;
    }

    public void setJumping(boolean bl) {
        this.isJumping2 = bl;
    }

    public int getTotalArmorValue() {
        int n = 0;
        for (ItemStack itemStack : this.getInventory()) {
            if (itemStack == null || !(itemStack.getItem() instanceof ItemArmor)) continue;
            int n2 = ((ItemArmor)itemStack.getItem()).damageReduceAmount;
            n += n2;
        }
        return n;
    }

    public float getSwingProgress(float f) {
        float f2 = this.swingProgress - this.prevSwingProgress;
        if (f2 < 0.0f) {
            f2 += 1.0f;
        }
        return this.prevSwingProgress + f2 * f;
    }

    @Override
    public void updateFallState(double d, boolean bl, Block block, BlockPos blockPos) {
        if (!this.isInWater()) {
            this.updateWaterState();
        }
        if (!this.worldObj.isRemote && this.fallDistance > 3.0f && bl) {
            IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
            Block block2 = iBlockState.getBlock();
            float f = MathHelper.ceiling_float_int(this.fallDistance - 3.0f);
            if (block2.getMaterial() != Material.air) {
                double d2 = Math.min(0.2f + f / 15.0f, 10.0f);
                if (d2 > 2.5) {
                    d2 = 2.5;
                }
                int n = (int)(150.0 * d2);
                ((WorldServer)this.worldObj).spawnParticle(EnumParticleTypes.BLOCK_DUST, this.posX, this.posY, this.posZ, n, 0.0, 0.0, 0.0, (double)0.15f, Block.getStateId(iBlockState));
            }
        }
        super.updateFallState(d, bl, block, blockPos);
    }

    public float updateDistance(float f, float f2) {
        boolean bl;
        float f3 = MathHelper.wrapAngleTo180_float(f - this.renderYawOffset);
        this.renderYawOffset += f3 * 0.3f;
        float f4 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.renderYawOffset);
        boolean bl2 = bl = f4 < -90.0f || f4 >= 90.0f;
        if (f4 < -75.0f) {
            f4 = -75.0f;
        }
        if (f4 >= 75.0f) {
            f4 = 75.0f;
        }
        this.renderYawOffset = this.rotationYaw - f4;
        if (f4 * f4 > 2500.0f) {
            this.renderYawOffset += f4 * 0.2f;
        }
        if (bl) {
            f2 *= -1.0f;
        }
        return f2;
    }

    public final float getMaxHealth() {
        return (float)this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getAttributeValue();
    }

    public EntityLivingBase getAttackingEntity() {
        return this._combatTracker.getAttacker() != null ? this._combatTracker.getAttacker() : (this.attackingPlayer != null ? this.attackingPlayer : this.entityLivingToAttack);
    }

    public float getSoundVolume() {
        return 1.0f;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    public boolean canEntityBeSeen(@NotNull Entity entity) {
        return this.worldObj.rayTraceBlocks(new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ), new Vec3d(entity.posX, entity.posY + (double)entity.getEyeHeight(), entity.posZ)) == null;
    }

    public Collection<PotionEffect> getActivePotionEffects() {
        return this.activePotionsMap.values();
    }

    public boolean isOnSameTeam(EntityLivingBase entityLivingBase) {
        return this.isOnTeam(entityLivingBase.getTeam());
    }

    public void setAbsorptionAmount(float f) {
        if (f < 0.0f) {
            f = 0.0f;
        }
        this.absorptionAmount = f;
    }

    @Override
    public void setRenderYawOffset(float f) {
        this.renderYawOffset = f;
    }

    public final void setArrowCountInEntity(int n) {
        this.dataWatcher.updateObject(9, (byte)n);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setFloat("HealF", this.getHealth());
        nBTTagCompound.setShort("Health", (short)Math.ceil(this.getHealth()));
        nBTTagCompound.setShort("HurtTime", (short)this.hurtTime);
        nBTTagCompound.setInteger("HurtByTimestamp", this.revengeTimer);
        nBTTagCompound.setShort("DeathTime", (short)this.deathTime);
        nBTTagCompound.setFloat("AbsorptionAmount", this.getAbsorptionAmount());
        for (ItemStack itemStack : this.getInventory()) {
            if (itemStack == null) continue;
            this.attributeMap.removeAttributeModifiers(itemStack.getAttributeModifiers());
        }
        nBTTagCompound.setTag("Attributes", SharedMonsterAttributes.writeBaseAttributeMapToNBT(this.getAttributeMap()));
        for (ItemStack itemStack : this.getInventory()) {
            if (itemStack == null) continue;
            this.attributeMap.applyAttributeModifiers(itemStack.getAttributeModifiers());
        }
        if (!this.activePotionsMap.isEmpty()) {
            NBTTagList nBTTagList = new NBTTagList();
            for (PotionEffect potionEffect : this.activePotionsMap.values()) {
                nBTTagList.appendTag(potionEffect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
            }
            nBTTagCompound.setTag("ActiveEffects", nBTTagList);
        }
    }

    public EntityLivingBase(World world) {
        super(world);
        this.ticksElytraFlying = ThreadLocalRandom.current().nextInt();
        this.previousEquipment = new ItemStack[5];
        this.applyEntityAttributes();
        this.setHealth(this.getMaxHealth());
        this.preventEntitySpawning = true;
        this.setPosition(this.posX, this.posY, this.posZ);
        this.rotationYawHead = this.rotationYaw = (float)(Math.random() * Math.PI * 2.0);
        this.renderPitch = this.rotationPitch;
        this.stepHeight = 0.6f;
    }

    public void collideWithEntity(Entity entity) {
        entity.applyEntityCollision(this);
    }

    public CombatTracker getCombatTracker() {
        return this._combatTracker;
    }

    public void dropEquipment(boolean bl, int n) {
    }

    public String getDeathSound() {
        return "game.neutral.die";
    }

    public boolean isMovementBlocked() {
        return this.getHealth() <= 0.0f;
    }

    @Override
    public void handleStatusUpdate(byte by) {
        if (by == 2) {
            this.limbSwingAmount = 1.5f;
            this.hurtResistantTime = this.maxHurtResistantTime;
            this.maxHurtTime = 10;
            this.hurtTime = 10;
            this.attackedAtYaw = 0.0f;
            String hurtSound = this.getHurtSound();
            if (hurtSound != null) {
                this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f);
            }
            this.attackEntityFrom(DamageSource.generic, 0.0f);
        } else if (by == 3) {
            String deathSound = this.getDeathSound();
            if (deathSound != null) {
                this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f);
            }
            this.setHealth(0.0f);
            this.onDeath(DamageSource.generic);
        } else {
            super.handleStatusUpdate(by);
        }
    }

    public int calculateNumber(Potion potion) {
        return this.isPotionActive(potion) ? this.activePotionsMap.get(potion.getId()).getAmplifier() + 1 : 0;
    }

    public boolean checkTileEntity(@NotNull TileEntity tileEntity) {
        return this.worldObj.rayTraceBlocks(new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ), new Vec3d(tileEntity.getPos().getX(), tileEntity.getPos().getY(), tileEntity.getPos().getZ())) == null;
    }

    public boolean canDropLoot() {
        return !this.isChild();
    }

    public abstract ItemStack getCurrentArmor(int n);

    public boolean isPotionActive(Potion potion) {
        return this.activePotionsMap.containsKey(potion.getId());
    }

    public void setRevengeTarget(EntityLivingBase entityLivingBase) {
        this.entityLivingToAttack = entityLivingBase;
        this.revengeTimer = this.ticksExisted;
    }

    @Override
    public void mountEntity(Entity entity) {
        if (this.ridingEntity != null && entity == null) {
            if (!this.worldObj.isRemote) {
                this.dismountEntity(this.ridingEntity);
            }
            if (this.ridingEntity != null) {
                this.ridingEntity.riddenByEntity = null;
            }
            this.ridingEntity = null;
        } else {
            super.mountEntity(entity);
        }
    }

    public void swingItem() {
        if (!this.isSwingInProgress || this.swingProgressInt >= this.getArmSwingAnimationEnd() / 2 || this.swingProgressInt < 0) {
            this.swingProgressInt = -1;
            this.isSwingInProgress = true;
            if (this.worldObj instanceof WorldServer) {
                ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S0BPacketAnimation(this, 0));
            }
        }
    }

    public void jump() {
        this.motionY = 0.42f;
        boolean bl = this.isSprinting();
        if (this instanceof EntityPlayerSP) {
            JumpEvent jumpEvent = new JumpEvent(this.motionY, bl);
            EventBus.post(jumpEvent);
            if (jumpEvent.isCancelled()) {
                return;
            }
            this.motionY = jumpEvent.getMotionY();
            bl = jumpEvent.isSprinting();
        }
        if (this.isPotionActive(Potion.jump)) {
            this.motionY += (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1f);
        }
        if (bl) {
            float f = (float)Math.toRadians(this.rotationYaw);
            this.motionX -= (double)(MathHelper.sin(f) * 0.2f);
            this.motionZ += (double)(MathHelper.cos(f) * 0.2f);
        }
        this.isAirBorne = true;
    }

    public void setAIMoveSpeed(float f) {
        this.landMovementFactor = f;
    }

    public void removePotionEffect(int n) {
        PotionEffect potionEffect = this.activePotionsMap.remove(n);
        if (potionEffect != null) {
            this.onFinishedPotionEffect(potionEffect);
        }
    }

    public EntityLivingBase getAITarget() {
        return this.entityLivingToAttack;
    }

    public boolean isEntityUndead() {
        return this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
    }

    public String getFallSoundString(int n) {
        return n > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    public IAttributeInstance getEntityAttribute(IAttribute iAttribute) {
        return this.getAttributeMap().getAttributeInstance(iAttribute);
    }

    public void setHealth(float f) {
        this.dataWatcher.updateObject(6, Float.valueOf(MathHelper.clamp_float(f, 0.0f, this.getMaxHealth())));
    }

    public void onLivingUpdate() {
        if (this.jumpTicks > 0) {
            --this.jumpTicks;
        }
        if (this.newPosRotationIncrements > 0) {
            double d = this.posX + (this.newPosX - this.posX) / (double)this.newPosRotationIncrements;
            double d2 = this.posY + (this.newPosY - this.posY) / (double)this.newPosRotationIncrements;
            double d3 = this.posZ + (this.newPosZ - this.posZ) / (double)this.newPosRotationIncrements;
            double d4 = MathHelper.wrapAngleTo180_double(this.newRotationYaw - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + d4 / (double)this.newPosRotationIncrements);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.newRotationPitch - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
            --this.newPosRotationIncrements;
            this.setPosition(d, d2, d3);
            this.setRotation(this.rotationYaw, this.rotationPitch);
        } else if (!this.isServerWorld()) {
            this.motionX *= 0.98;
            this.motionY *= 0.98;
            this.motionZ *= 0.98;
        }
        if (Math.abs(this.motionX) < 0.005) {
            this.motionX = 0.0;
        }
        if (Math.abs(this.motionY) < 0.005) {
            this.motionY = 0.0;
        }
        if (Math.abs(this.motionZ) < 0.005) {
            this.motionZ = 0.0;
        }
        this.worldObj.theProfiler.startSection("ai");
        if (this.isMovementBlocked()) {
            this.isJumping2 = false;
            this.moveStrafing = 0.0f;
            this.moveForward = 0.0f;
            this.randomYawVelocity = 0.0f;
        } else if (this.isServerWorld()) {
            this.worldObj.theProfiler.startSection("newAi");
            this.updateEntityActionState();
            this.worldObj.theProfiler.endSection();
        }
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("jump");
        if (this.isJumping2) {
            if (this.isInWater()) {
                this.updateAITick();
            } else if (this.isInLava()) {
                this.handleJumpLava();
            } else if (this.onGround && this.jumpTicks == 0) {
                this.jump();
                this.jumpTicks = ((Module)Modules.NOJUMPDELAY.getModule()).isEnabled() ? 0 : 10;
            }
        } else {
            this.jumpTicks = 0;
        }
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("travel");
        this.moveStrafing *= 0.98f;
        this.moveForward *= 0.98f;
        this.randomYawVelocity *= 0.9f;
        this.moveEntityWithHeading(this.moveStrafing, this.moveForward);
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("push");
        if (!this.worldObj.isRemote) {
            this.collideWithNearbyEntities();
        }
        this.worldObj.theProfiler.endSection();
    }

    public boolean isPlayerSleeping() {
        return false;
    }

    public void applyEntityAttributes() {
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.maxHealth);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.knockbackResistance);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.movementSpeed);
    }

    public void markPotionsDirty() {
        this.potionsNeedUpdate = true;
    }

    public int calculateNumber2(Potion potion) {
        return this.isPotionActive(potion) ? this.activePotionsMap.get(potion.getId()).getDuration() : 0;
    }

    public void knockBack(Entity entity, float f, double d, double d2) {
        if (this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue()) {
            this.isAirBorne = true;
            float f2 = (float)Math.sqrt(d * d + d2 * d2);
            this.motionX /= 2.0;
            this.motionY /= 2.0;
            this.motionZ /= 2.0;
            this.motionX -= d / (double)f2 * (double)0.4f;
            this.motionY += (double)0.4f;
            this.motionZ -= d2 / (double)f2 * (double)0.4f;
            if (this.motionY > (double)0.4f) {
                this.motionY = 0.4f;
            }
        }
    }

    public Team getTeam() {
        return this.worldObj.getScoreboard().getPlayersTeam(this.getUUID().toString());
    }

    public void updateArmSwingProgress() {
        int armSwingAnimationEnd = this.getArmSwingAnimationEnd();
        if (this.isSwingInProgress) {
            ++this.swingProgressInt;
            if (this.swingProgressInt >= armSwingAnimationEnd) {
                this.swingProgressInt = 0;
                this.isSwingInProgress = false;
            }
        } else {
            this.swingProgressInt = 0;
        }
        this.swingProgress = (float)this.swingProgressInt / (float)armSwingAnimationEnd;
    }

    public boolean isOnLadder() {
        int n;
        int n2;
        int n3 = MathHelper.floor_double(this.posX);
        Block block = this.worldObj.getBlockState(new BlockPos(n3, n2 = MathHelper.floor_double(this.getEntityBoundingBox().minY), n = MathHelper.floor_double(this.posZ))).getBlock();
        return !(block != Blocks.ladder && block != Blocks.vine || this instanceof EntityPlayer && ((EntityPlayer)this).isSpectator());
    }

    public boolean canBreatheUnderwater() {
        return false;
    }

    @Override
    public void fall(float f, float f2) {
        super.fall(f, f2);
        PotionEffect potionEffect = this.getActivePotionEffect(Potion.jump);
        float f3 = potionEffect != null ? (float)(potionEffect.getAmplifier() + 1) : 0.0f;
        int n = MathHelper.ceiling_float_int((f - 3.0f - f3) * f2);
        if (n > 0) {
            this.playSound(this.getFallSoundString(n), 1.0f, 1.0f);
            this.attackEntityFrom(DamageSource.fall, n);
            int n2 = MathHelper.floor_double(this.posX);
            int n3 = MathHelper.floor_double(this.posY - (double)0.2f);
            int n4 = MathHelper.floor_double(this.posZ);
            Block block = this.worldObj.getBlockState(new BlockPos(n2, n3, n4)).getBlock();
            if (block.getMaterial() != Material.air) {
                Block.SoundType soundType = block.stepSound;
                this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.5f, soundType.getFrequency() * 0.75f);
            }
        }
    }

    @Override
    public Vec3d getLookVec() {
        return this.getLook(1.0f);
    }

    public final float getHealth() {
        return this.dataWatcher.getWatchableObjectFloat(6);
    }

    @Override
    public void onEntityUpdate() {
        boolean bl;
        this.prevSwingProgress = this.swingProgress;
        super.onEntityUpdate();
        this.worldObj.theProfiler.startSection("livingEntityBaseTick");
        boolean bl2 = this instanceof EntityPlayer;
        if (this.isEntityAlive()) {
            double d;
            if (this.isEntityInsideOpaqueBlock()) {
                this.attackEntityFrom(DamageSource.inWall, 1.0f);
            } else if (bl2 && !this.worldObj.getWorldBorder().contains(this.getEntityBoundingBox()) && (d = this.worldObj.getWorldBorder().getClosestDistance(this) + this.worldObj.getWorldBorder().getDamageBuffer()) < 0.0) {
                this.attackEntityFrom(DamageSource.inWall, Math.max(1, MathHelper.floor_double(-d * this.worldObj.getWorldBorder().getDamageAmount())));
            }
        }
        if (this.isImmuneToFire() || this.worldObj.isRemote) {
            this.extinguish();
        }
        boolean bl3 = bl = bl2 && ((EntityPlayer)this).capabilities.isDisableDamage();
        if (this.isEntityAlive()) {
            if (this.isInsideOfMaterial(Material.water)) {
                if (!(this.canBreatheUnderwater() || this.isPotionActive(Potion.waterBreathing.getId()) || bl)) {
                    this.setAir(this.decreaseAirSupply(this.getAir()));
                    if (this.getAir() == -20) {
                        this.setAir(0);
                        for (int i = 0; i < 8; ++i) {
                            float f = this.rand.nextFloat() - this.rand.nextFloat();
                            float f2 = this.rand.nextFloat() - this.rand.nextFloat();
                            float f3 = this.rand.nextFloat() - this.rand.nextFloat();
                            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (double)f, this.posY + (double)f2, this.posZ + (double)f3, this.motionX, this.motionY, this.motionZ, new int[0]);
                        }
                        this.attackEntityFrom(DamageSource.drown, 2.0f);
                    }
                }
                if (!this.worldObj.isRemote && this.isRiding() && this.ridingEntity instanceof EntityLivingBase) {
                    this.mountEntity(null);
                }
            } else {
                this.setAir(300);
            }
        }
        if (this.isEntityAlive() && this.isWet()) {
            this.extinguish();
        }
        this.prevCameraPitch = this.cameraPitch;
        if (this.hurtTime > 0) {
            --this.hurtTime;
        }
        if (this.hurtResistantTime > 0 && !(this instanceof EntityPlayerMP)) {
            --this.hurtResistantTime;
        }
        if (this.getHealth() <= 0.0f) {
            this.onDeathUpdate();
        }
        if (this.recentlyHit > 0) {
            --this.recentlyHit;
        } else {
            this.attackingPlayer = null;
        }
        if (this.lastAttacker != null && !this.lastAttacker.isEntityAlive()) {
            this.lastAttacker = null;
        }
        if (this.entityLivingToAttack != null) {
            if (!this.entityLivingToAttack.isEntityAlive()) {
                this.setRevengeTarget(null);
            } else if (this.ticksExisted - this.revengeTimer > 100) {
                this.setRevengeTarget(null);
            }
        }
        this.updatePotionEffects();
        this.prevMovedDistance = this.movedDistance;
        this.prevRenderYawOffset = this.renderYawOffset;
        this.prevRotationYawHead = this.rotationYawHead;
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        this.prevRenderPitch = this.renderPitch;
        this.worldObj.theProfiler.endSection();
        EventBus.post(new LivingUpdateEvent(this));
    }

    public boolean isChild() {
        return false;
    }

    public int getExperiencePoints(EntityPlayer entityPlayer) {
        return 0;
    }

    public boolean isServerWorld() {
        return !this.worldObj.isRemote;
    }

    public final int getArrowCountInEntity() {
        return this.dataWatcher.getWatchableObjectByte(9);
    }

    @Override
    public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.newPosX = d;
        this.newPosY = d2;
        this.newPosZ = d3;
        this.newRotationYaw = f;
        this.newRotationPitch = f2;
        this.newPosRotationIncrements = n;
    }

    public void damageEntity(DamageSource damageSource, float f) {
        if (!this.isEntityInvulnerable(damageSource)) {
            f = this.applyArmorCalculations(damageSource, f);
            float f2 = f = this.applyPotionDamageCalculations(damageSource, f);
            f = Math.max(f - this.getAbsorptionAmount(), 0.0f);
            this.setAbsorptionAmount(this.getAbsorptionAmount() - (f2 - f));
            if (f != 0.0f) {
                float health = this.getHealth();
                this.setHealth(health - f);
                this.getCombatTracker().trackDamage(damageSource, health, f);
                this.setAbsorptionAmount(this.getAbsorptionAmount() - f);
            }
        }
    }

    public void setRenderYawOffset2(float f) {
        this.renderYawOffset = f;
    }

    public void collideWithNearbyEntities() {
        List<Entity> list = this.worldObj.getEntitiesInAABBexcluding(this, this.getEntityBoundingBox().expand(0.2f, 0.0, 0.2f), Predicates.and(EntitySelectors.NOT_SPECTATING, Entity::canBePushed));
        if (!list.isEmpty()) {
            for (Entity entity : list) {
                this.collideWithEntity(entity);
            }
        }
    }

    @Override
    public float getRotationYawHead() {
        return this.rotationYawHead;
    }

    public Random getRNG() {
        return this.rand;
    }

    public void removePotionEffectClient(int n) {
        this.activePotionsMap.remove(n);
    }

    public void sendEndCombat() {
    }

    @Override
    public abstract ItemStack[] getInventory();

    public EntityLivingBase getLastAttacker() {
        return this.lastAttacker;
    }

    @Override
    public void updateRidden() {
        super.updateRidden();
        this.prevOnGroundSpeedFactor = this.onGroundSpeedFactor;
        this.onGroundSpeedFactor = 0.0f;
        this.fallDistance = 0.0f;
    }

    public boolean isPotionActive(int n) {
        return this.activePotionsMap.containsKey(n);
    }

    public Map<Integer, PotionEffect> getActivePotionsMap() {
        return this.activePotionsMap;
    }

    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    public void moveEntityWithHeading(float f, float f2) {
        if (this.isServerWorld()) {
            float f3;
            if (!this.isInWater() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying()) {
                if (!this.isInLava() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying()) {
                    float f4 = 0.91f;
                    if (this.onGround) {
                        f4 = this.worldObj.getBlockState((BlockPos)new BlockPos((int)MathHelper.floor_double((double)this.posX), (int)(MathHelper.floor_double((double)this.getEntityBoundingBox().minY) - 1), (int)MathHelper.floor_double((double)this.posZ))).getBlock().slipperiness * 0.91f;
                    }
                    float f5 = 0.16277136f / (f4 * f4 * f4);
                    f3 = this.onGround ? this.getAIMoveSpeed() * f5 : this.jumpMovementFactor;
                    this.moveFlying(f, f2, f3);
                    f4 = 0.91f;
                    if (this.onGround) {
                        f4 = this.worldObj.getBlockState((BlockPos)new BlockPos((int)MathHelper.floor_double((double)this.posX), (int)(MathHelper.floor_double((double)this.getEntityBoundingBox().minY) - 1), (int)MathHelper.floor_double((double)this.posZ))).getBlock().slipperiness * 0.91f;
                    }
                    if (this.isOnLadder()) {
                        boolean bl;
                        this.motionX = MathHelper.clamp_double(this.motionX, -0.15f, 0.15f);
                        this.motionZ = MathHelper.clamp_double(this.motionZ, -0.15f, 0.15f);
                        this.fallDistance = 0.0f;
                        if (this.motionY < -0.15) {
                            this.motionY = -0.15;
                        }
                        boolean bl2 = bl = this.isSneaking() && this instanceof EntityPlayer;
                        if (bl && this.motionY < 0.0) {
                            this.motionY = 0.0;
                        }
                    }
                    this.moveEntity(this.motionX, this.motionY, this.motionZ);
                    if (this.isCollidedHorizontally && this.isOnLadder()) {
                        this.motionY = 0.2;
                    }
                    this.motionY = !(!this.worldObj.isRemote || this.worldObj.isBlockLoaded(new BlockPos((int)this.posX, 0, (int)this.posZ)) && this.worldObj.getChunkFromBlockCoords(new BlockPos((int)this.posX, 0, (int)this.posZ)).isLoaded()) ? (this.posY > 0.0 ? -0.1 : 0.0) : (this.motionY -= 0.08);
                    this.motionY *= (double)0.98f;
                    this.motionX *= (double)f4;
                    this.motionZ *= (double)f4;
                } else {
                    double d = this.posY;
                    this.moveFlying(f, f2, 0.02f);
                    this.moveEntity(this.motionX, this.motionY, this.motionZ);
                    this.motionX *= 0.5;
                    this.motionY *= 0.5;
                    this.motionZ *= 0.5;
                    this.motionY -= 0.02;
                    if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6f - this.posY + d, this.motionZ)) {
                        this.motionY = 0.3f;
                    }
                }
            } else {
                double d = this.posY;
                f3 = 0.8f;
                float f6 = 0.02f;
                float f7 = EnchantmentHelper.getDepthStriderModifier(this);
                if (f7 > 3.0f) {
                    f7 = 3.0f;
                }
                if (!this.onGround) {
                    f7 *= 0.5f;
                }
                if (f7 > 0.0f) {
                    f3 += (0.54600006f - f3) * f7 / 3.0f;
                    f6 += (this.getAIMoveSpeed() - f6) * f7 / 3.0f;
                }
                this.moveFlying(f, f2, f6);
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
                this.motionX *= (double)f3;
                this.motionY *= (double)0.8f;
                this.motionZ *= (double)f3;
                this.motionY -= 0.02;
                if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6f - this.posY + d, this.motionZ)) {
                    this.motionY = 0.3f;
                }
            }
        }
        this.prevLimbSwingAmount = this.limbSwingAmount;
        double d = this.posX - this.prevPosX;
        double d2 = this.posZ - this.prevPosZ;
        float f8 = (float)Math.sqrt(d * d + d2 * d2) * 4.0f;
        if (f8 > 1.0f) {
            f8 = 1.0f;
        }
        this.limbSwingAmount += (f8 - this.limbSwingAmount) * 0.4f;
        this.limbSwing += this.limbSwingAmount;
    }

    public void clearActivePotions() {
        Iterator<Integer> iterator = this.activePotionsMap.keySet().iterator();
        while (iterator.hasNext()) {
            Integer n = iterator.next();
            PotionEffect potionEffect = this.activePotionsMap.get(n);
            if (this.worldObj.isRemote) continue;
            iterator.remove();
            this.onFinishedPotionEffect(potionEffect);
        }
    }

    public BaseAttributeMap getAttributeMap() {
        if (this.attributeMap == null) {
            this.attributeMap = new ServersideAttributeMap();
        }
        return this.attributeMap;
    }

    public PotionEffect computePotionEffect(int n) {
        return this.activePotionsMap.get(n);
    }

    @Override
    public boolean getAlwaysRenderNameTagForRender() {
        return false;
    }

    @Override
    public void entityInit() {
        this.dataWatcher.addObject(7, 0);
        this.dataWatcher.addObject(8, (byte)0);
        this.dataWatcher.addObject(9, (byte)0);
        this.dataWatcher.addObject(6, Float.valueOf(1.0f));
    }

    public void dismountEntity(Entity entity) {
        double d = entity.posX;
        double d2 = entity.getEntityBoundingBox().minY + (double)entity.height;
        double d3 = entity.posZ;
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j < 1; ++j) {
                if (i == 0 && j == 0) continue;
                int n = (int)(this.posX + (double)i);
                int n2 = (int)(this.posZ + (double)j);
                AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox().offset(i, 1.0, j);
                if (!this.worldObj.getCollisionBoxes(axisAlignedBB).isEmpty()) continue;
                if (World.doesBlockHaveSolidTopSurface(this.worldObj, new BlockPos(n, (int)this.posY, n2))) {
                    this.setPositionAndUpdate(this.posX + (double)i, this.posY + 1.0, this.posZ + (double)j);
                    return;
                }
                if (!World.doesBlockHaveSolidTopSurface(this.worldObj, new BlockPos(n, (int)this.posY - 1, n2)) && this.worldObj.getBlockState(new BlockPos(n, (int)this.posY - 1, n2)).getBlock().getMaterial() != Material.water) continue;
                d = this.posX + (double)i;
                d2 = this.posY + 1.0;
                d3 = this.posZ + (double)j;
            }
        }
        this.setPositionAndUpdate(d, d2, d3);
    }

    public void addRandomDrop() {
    }

    public boolean isPlayer() {
        return false;
    }

    public String getHurtSound() {
        return "game.neutral.hurt";
    }

    public void onDeathUpdate() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            int n;
            if (!this.worldObj.isRemote && (this.recentlyHit > 0 || this.isPlayer()) && this.canDropLoot() && this.worldObj.getGameRules().getBoolean("doMobLoot")) {
                int n2;
                for (n = this.getExperiencePoints(this.attackingPlayer); n > 0; n -= n2) {
                    n2 = EntityXPOrb.getXPSplit(n);
                    this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, n2));
                }
            }
            this.setDead();
            for (n = 0; n < 20; ++n) {
                double d = this.rand.nextGaussian() * 0.02;
                double d2 = this.rand.nextGaussian() * 0.02;
                double d3 = this.rand.nextGaussian() * 0.02;
                this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, this.posY + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, d, d2, d3, new int[0]);
            }
        }
    }

    public void updatePotionMetadata() {
        if (this.activePotionsMap.isEmpty()) {
            this.resetPotionEffectMetadata();
            this.setInvisible(false);
        } else {
            int n = PotionHelper.calcPotionLiquidColor(this.activePotionsMap.values());
            this.dataWatcher.updateObject(8, (byte)(PotionHelper.getAreAmbient(this.activePotionsMap.values()) ? 1 : 0));
            this.dataWatcher.updateObject(7, n);
            this.setInvisible(this.isPotionActive(Potion.invisibility.getId()));
        }
    }

    @Override
    public abstract void setCurrentItemOrArmor(int n, ItemStack itemStack);

    public void resetPotionEffectMetadata() {
        this.dataWatcher.updateObject(8, (byte)0);
        this.dataWatcher.updateObject(7, 0);
    }

    @Override
    public void kill() {
        this.attackEntityFrom(DamageSource.outOfWorld, 4.0f);
    }

    public int getRevengeTimer() {
        return this.revengeTimer;
    }

    public float applyArmorCalculations(DamageSource damageSource, float f) {
        if (!damageSource.isUnblockable()) {
            int n = 25 - this.getTotalArmorValue();
            float f2 = f * (float)n;
            this.damageArmor(f);
            f = f2 / 25.0f;
        }
        return f;
    }

    public void handleJumpLava() {
        this.motionY += (double)0.04f;
    }

    public float getSoundPitch() {
        return this.isChild() ? (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.5f : (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f;
    }

    @Override
    public Vec3d getLook(float f) {
        return this.getVectorForRotation(this.rotationPitch, this.rotationYawHead);
    }

    public void onItemPickup(Entity entity, int n) {
        if (!entity.isDead && !this.worldObj.isRemote) {
            EntityTracker entityTracker = ((WorldServer)this.worldObj).getEntityTracker();
            if (entity instanceof EntityItem) {
                entityTracker.sendToAllTrackingEntity(entity, new S0DPacketCollectItem(entity.getEntityId(), this.getEntityId()));
            }
            if (entity instanceof EntityArrow) {
                entityTracker.sendToAllTrackingEntity(entity, new S0DPacketCollectItem(entity.getEntityId(), this.getEntityId()));
            }
            if (entity instanceof EntityXPOrb) {
                entityTracker.sendToAllTrackingEntity(entity, new S0DPacketCollectItem(entity.getEntityId(), this.getEntityId()));
            }
        }
    }

    public void updateEntityActionState() {
    }

    public void heal(float f) {
        float health = this.getHealth();
        if (health > 0.0f) {
            this.setHealth(health + f);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        Object object;
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (this.worldObj.isRemote) {
            return false;
        }
        this.entityAge = 0;
        if (this.getHealth() <= 0.0f) {
            return false;
        }
        if (damageSource.isFireDamage() && this.isPotionActive(Potion.fireResistance)) {
            return false;
        }
        if ((damageSource == DamageSource.anvil || damageSource == DamageSource.fallingBlock) && this.getEquipmentInSlot(4) != null) {
            this.getEquipmentInSlot(4).damageItem((int)(f * 4.0f + this.rand.nextFloat() * f * 2.0f), this);
            f *= 0.75f;
        }
        this.limbSwingAmount = 1.5f;
        boolean bl = true;
        if ((float)this.hurtResistantTime > (float)this.maxHurtResistantTime / 2.0f) {
            if (f <= this.lastDamage) {
                return false;
            }
            this.damageEntity(damageSource, f - this.lastDamage);
            this.lastDamage = f;
            bl = false;
        } else {
            this.lastDamage = f;
            this.hurtResistantTime = this.maxHurtResistantTime;
            this.damageEntity(damageSource, f);
            this.maxHurtTime = 10;
            this.hurtTime = 10;
        }
        this.attackedAtYaw = 0.0f;
        Entity entity = damageSource.getEntity();
        if (entity != null) {
            if (entity instanceof EntityLivingBase) {
                this.setRevengeTarget((EntityLivingBase)entity);
            }
            if (entity instanceof EntityPlayer) {
                this.recentlyHit = 100;
                this.attackingPlayer = (EntityPlayer)entity;
            } else if (entity instanceof EntityWolf && ((EntityTameable)(object = (EntityWolf)entity)).isTamed()) {
                this.recentlyHit = 100;
                this.attackingPlayer = null;
            }
        }
        if (bl) {
            this.worldObj.setEntityState(this, (byte)2);
            if (damageSource != DamageSource.drown) {
                this.setBeenAttacked();
            }
            if (entity != null) {
                double d = entity.posX - this.posX;
                double d2 = entity.posZ - this.posZ;
                while (d * d + d2 * d2 < 1.0E-4) {
                    d = (Math.random() - Math.random()) * 0.01;
                    d2 = (Math.random() - Math.random()) * 0.01;
                }
                this.attackedAtYaw = (float)(MathHelper.atan2(d2, d) * 180.0 / Math.PI - (double)this.rotationYaw);
                this.knockBack(entity, f, d, d2);
            } else {
                this.attackedAtYaw = (int)(Math.random() * 2.0) * 180;
            }
        }
        if (this.getHealth() <= 0.0f) {
            object = this.getDeathSound();
            if (bl && object != null) {
                this.playSound((String)object, this.getSoundVolume(), this.getSoundPitch());
            }
            this.onDeath(damageSource);
        } else {
            object = this.getHurtSound();
            if (bl && object != null) {
                this.playSound((String)object, this.getSoundVolume(), this.getSoundPitch());
            }
        }
        return true;
    }

    public void onChangedPotionEffect(PotionEffect potionEffect, boolean bl) {
        this.potionsNeedUpdate = true;
        if (bl && !this.worldObj.isRemote) {
            Potion.potionTypes[potionEffect.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), potionEffect.getAmplifier());
            Potion.potionTypes[potionEffect.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), potionEffect.getAmplifier());
        }
    }
}

