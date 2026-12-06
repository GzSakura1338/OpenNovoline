/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.event.StepEvent;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.event.StepStage;
import wtf.novoline.module.Modules;
import wtf.novoline.event.EventBus;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.StatCollector;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import wtf.novoline.event.MoveFlyingEvent;
import wtf.novoline.module.combat.HitBox;
import wtf.novoline.module.misc.Optimizations;
import wtf.novoline.module.player.Freecam;
import wtf.novoline.module.player.SafeWalk;
import wtf.novoline.module.visuals.Camera;

public abstract class Entity
implements ICommandSender {
    private static final AxisAlignedBB ZERO_AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    public float freeLookYaw;
    private boolean invulnerable;
    public int chunkCoordY;
    public int chunkCoordZ;
    @ScriptApi
    public float prevRotationPitch;
    @ScriptApi
    public int hurtResistantTime;
    @ScriptApi
    public double posY;
    @ScriptApi
    public float rotationYaw;
    @ScriptApi
    public boolean onGround;
    public boolean isAirBorne;
    @ScriptApi
    public double motionY;
    public float floatValue2;
    public double renderDistanceWeight = 1.0;
    public float prevDistanceWalkedModified;
    private AxisAlignedBB boundingBox;
    @ScriptApi
    public float prevRotationYaw;
    public Vec3d lastPortalVec;
    @ScriptApi
    public double lastTickPosY;
    @ScriptApi
    public float fallDistance;
    public int portalCounter;
    public int chunkCoordX;
    public Random rand;
    public float distanceWalkedOnStepModified;
    @ScriptApi
    public float rotationPitch;
    public boolean velocityChanged;
    @ScriptApi
    public boolean isDead;
    public boolean inPortal;
    public int onGroundTicks;
    private boolean isOutsideBorder;
    public int offGroundTicks;
    public float freeLookPitch;
    @ScriptApi
    public double posZ;
    @ScriptApi
    public int ticksExisted;
    @ScriptApi
    public double prevPosY;
    public int prevOffGroundTicks;
    public int serverPosZ;
    public boolean firstUpdate = true;
    private double entityRiderYawDelta;
    public boolean ignoreFrustumCheck;
    public int fireResistance = 1;
    @ScriptApi
    public double lastTickPosZ;
    public World worldObj;
    private double entityRiderPitchDelta;
    public boolean isCollided;
    public boolean preventEntitySpawning;
    public float stepHeight;
    public BlockPos lastPortalPos;
    public boolean isInWeb;
    public int serverPosY;
    public float height = 1.8f;
    public boolean forceSpawn;
    @ScriptApi
    public double motionZ;
    public EnumFacing teleportDirection;
    public boolean noClip;
    public float floatValue4;
    public boolean isCollidedVertically;
    private int entityId = nextEntityID++;
    public float entityCollisionReduction;
    public boolean isCollidedHorizontally;
    public int dimension;
    public boolean inWater;
    private final CommandResultStats cmdResultStats;
    public int timeUntilPortal;
    public boolean isImmuneToFire;
    private int fire;
    public float width = 0.6f;
    @ScriptApi
    public double posX;
    public boolean addedToChunk;
    public float distanceWalkedModified;
    private static int nextEntityID;
    @ScriptApi
    public double motionX;
    public boolean prevOnGround;
    private UUID entityUniqueID;
    public DataWatcher dataWatcher;
    public Entity ridingEntity;
    private int nextStepDistance = 1;
    public Entity riddenByEntity;
    @ScriptApi
    public double lastTickPosX;
    public int serverPosX;
    @ScriptApi
    public double prevPosX;
    @ScriptApi
    public double prevPosZ;

    public Entity[] getParts() {
        return null;
    }

    public double getDistanceSqToCenter(BlockPos blockPos) {
        return blockPos.distanceSqToCenter(this.posX, this.posY, this.posZ);
    }

    public double verticalDistanceTo(double d) {
        double d2 = this.posY - d;
        return (float)Math.sqrt(d2 * d2);
    }

    public void copyLocationAndAnglesFrom(Entity entity) {
        this.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
    }

    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    public MovingObjectPosition rayTrace(double d, float f) {
        Vec3d helper19 = this.getPositionEyes(f);
        Vec3d helper192 = this.getLook(f);
        Vec3d helper193 = helper19.computeVec3d2(helper192.doubleValue * d, helper192.doubleValue3 * d, helper192.doubleValue2 * d);
        return this.worldObj.rayTraceBlocks(helper19, helper193, false, false, true);
    }

    public void setRotationYawHead(float f) {
    }

    public boolean getAlwaysRenderNameTagForRender() {
        return this.getAlwaysRenderNameTag();
    }

    public void doBlockCollisions() {
        BlockPos blockPos = new BlockPos(this.getEntityBoundingBox().minX + 0.001, this.getEntityBoundingBox().minY + 0.001, this.getEntityBoundingBox().minZ + 0.001);
        BlockPos blockPos2 = new BlockPos(this.getEntityBoundingBox().maxX - 0.001, this.getEntityBoundingBox().maxY - 0.001, this.getEntityBoundingBox().maxZ - 0.001);
        if (this.worldObj.isAreaLoaded(blockPos, blockPos2)) {
            for (int i = blockPos.getX(); i <= blockPos2.getX(); ++i) {
                for (int j = blockPos.getY(); j <= blockPos2.getY(); ++j) {
                    for (int k = blockPos.getZ(); k <= blockPos2.getZ(); ++k) {
                        BlockPos blockPos3 = new BlockPos(i, j, k);
                        IBlockState iBlockState = this.worldObj.getBlockState(blockPos3);
                        try {
                            iBlockState.getBlock().onEntityCollidedWithBlock(this.worldObj, blockPos3, iBlockState, this);
                            continue;
                        }
                        catch (Throwable throwable) {
                            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Colliding entity with block");
                            CrashReportCategory crashReportCategory = crashReport.makeCategory("Block being collided with");
                            CrashReportCategory.addBlockInfo(crashReportCategory, blockPos3, iBlockState);
                            throw new ReportedException(crashReport);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void setCommandStat(CommandResultStats.Type type, int n) {
        this.cmdResultStats.setCommandStatScore(this, type, n);
    }

    public boolean canBePushed() {
        return false;
    }

    public void handleStatusUpdate(byte by) {
    }

    public float getExplosionResistance(Explosion explosion, World world, BlockPos blockPos, IBlockState iBlockState) {
        return iBlockState.getBlock().getExplosionResistance(this);
    }

    public void moveEntity(double d, double d2, double d3) {
        if (this.noClip) {
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(d, d2, d3));
            this.resetPositionToBB();
        } else {
            Block block;
            Object object;
            double d4;
            boolean bl;
            this.worldObj.theProfiler.startSection("move");
            double d5 = this.posX;
            double d6 = this.posY;
            double d7 = this.posZ;
            if (this.isInWeb) {
                this.isInWeb = false;
                d *= 0.25;
                d2 *= (double)0.05f;
                d3 *= 0.25;
                this.motionX = 0.0;
                this.motionY = 0.0;
                this.motionZ = 0.0;
            }
            double d8 = d;
            double d9 = d2;
            double d10 = d3;
            SafeWalk safeWalk = (SafeWalk)Modules.SAFEWALK.getModule();
            boolean bl2 = this instanceof EntityPlayer && this.onGround && this.isSneaking();
            boolean bl3 = bl = this instanceof EntityPlayerSP && safeWalk.isEnabled() && safeWalk.isEnabled3() && safeWalk.isEnabled2();
            if (bl2 || bl) {
                double d11 = 0.05;
                while (d != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(d, -1.0, 0.0)).isEmpty()) {
                    d = d < d11 && d >= -d11 ? 0.0 : (d > 0.0 ? (d -= d11) : (d += d11));
                    d8 = d;
                }
                while (d3 != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(0.0, -1.0, d3)).isEmpty()) {
                    d3 = d3 < d11 && d3 >= -d11 ? 0.0 : (d3 > 0.0 ? (d3 -= d11) : (d3 += d11));
                    d10 = d3;
                }
                while (d != 0.0 && d3 != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(d, -1.0, d3)).isEmpty()) {
                    d = d < d11 && d >= -d11 ? 0.0 : (d > 0.0 ? (d -= d11) : (d += d11));
                    d8 = d;
                    d3 = d3 < d11 && d3 >= -d11 ? 0.0 : (d3 > 0.0 ? (d3 -= d11) : (d3 += d11));
                    d10 = d3;
                }
            }
            List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(d, d2, d3));
            AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox();
            for (AxisAlignedBB object2 : list) {
                d2 = object2.calculateYOffset(this.getEntityBoundingBox(), d2);
            }
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, d2, 0.0));
            boolean bl4 = this.onGround || d9 != d2 && d9 < 0.0;
            for (AxisAlignedBB axisAlignedBB2 : list) {
                d = axisAlignedBB2.calculateXOffset(this.getEntityBoundingBox(), d);
            }
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(d, 0.0, 0.0));
            for (AxisAlignedBB axisAlignedBB2 : list) {
                d3 = axisAlignedBB2.calculateZOffset(this.getEntityBoundingBox(), d3);
            }
            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, 0.0, d3));
            if (this.stepHeight > 0.0f && bl4 && (d8 != d || d10 != d3)) {
                StepEvent baseSub16 = new StepEvent(StepStage.PROCESS);
                EventBus.post(baseSub16);
                if (!baseSub16.isCancelled()) {
                    double d11 = d;
                    double d12 = d2;
                    d4 = d3;
                    object = this.getEntityBoundingBox();
                    this.setEntityBoundingBox(axisAlignedBB);
                    d2 = this.stepHeight;
                    List<AxisAlignedBB> list2 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(d8, d2, d10));
                    AxisAlignedBB axisAlignedBB3 = this.getEntityBoundingBox();
                    AxisAlignedBB axisAlignedBB4 = axisAlignedBB3.addCoord(d8, 0.0, d10);
                    double d13 = d2;
                    for (AxisAlignedBB axisAlignedBB5 : list2) {
                        d13 = axisAlignedBB5.calculateYOffset(axisAlignedBB4, d13);
                    }
                    axisAlignedBB3 = axisAlignedBB3.offset(0.0, d13, 0.0);
                    double d14 = d8;
                    for (AxisAlignedBB axisAlignedBB6 : list2) {
                        d14 = axisAlignedBB6.calculateXOffset(axisAlignedBB3, d14);
                    }
                    axisAlignedBB3 = axisAlignedBB3.offset(d14, 0.0, 0.0);
                    double d15 = d10;
                    for (AxisAlignedBB axisAlignedBB7 : list2) {
                        d15 = axisAlignedBB7.calculateZOffset(axisAlignedBB3, d15);
                    }
                    axisAlignedBB3 = axisAlignedBB3.offset(0.0, 0.0, d15);
                    Object entityBoundingBox = this.getEntityBoundingBox();
                    double d16 = d2;
                    for (AxisAlignedBB axisAlignedBB8 : list2) {
                        d16 = axisAlignedBB8.calculateYOffset((AxisAlignedBB)entityBoundingBox, d16);
                    }
                    entityBoundingBox = ((AxisAlignedBB)entityBoundingBox).offset(0.0, d16, 0.0);
                    double d17 = d8;
                    for (AxisAlignedBB axisAlignedBB9 : list2) {
                        d17 = axisAlignedBB9.calculateXOffset((AxisAlignedBB)entityBoundingBox, d17);
                    }
                    entityBoundingBox = ((AxisAlignedBB)entityBoundingBox).offset(d17, 0.0, 0.0);
                    double d18 = d10;
                    for (AxisAlignedBB axisAlignedBB10 : list2) {
                        d18 = axisAlignedBB10.calculateZOffset((AxisAlignedBB)entityBoundingBox, d18);
                    }
                    entityBoundingBox = ((AxisAlignedBB)entityBoundingBox).offset(0.0, 0.0, d18);
                    double d19 = d14 * d14 + d15 * d15;
                    double d20 = d17 * d17 + d18 * d18;
                    if (d19 > d20) {
                        d = d14;
                        d3 = d15;
                        d2 = -d13;
                        this.setEntityBoundingBox(axisAlignedBB3);
                    } else {
                        d = d17;
                        d3 = d18;
                        d2 = -d16;
                        this.setEntityBoundingBox((AxisAlignedBB)entityBoundingBox);
                    }
                    for (AxisAlignedBB axisAlignedBB11 : list2) {
                        d2 = axisAlignedBB11.calculateYOffset(this.getEntityBoundingBox(), d2);
                    }
                    this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0, d2, 0.0));
                    if (d11 * d11 + d4 * d4 >= d * d + d3 * d3) {
                        d = d11;
                        d2 = d12;
                        d3 = d4;
                        this.setEntityBoundingBox((AxisAlignedBB)object);
                    } else if (this instanceof EntityPlayerSP) {
                        EventBus.post(new StepEvent(StepStage.CONFIRM));
                    }
                }
            }
            this.worldObj.theProfiler.endSection();
            this.worldObj.theProfiler.startSection("rest");
            this.resetPositionToBB();
            this.isCollidedHorizontally = d8 != d || d10 != d3;
            this.isCollidedVertically = d9 != d2;
            this.prevOnGround = this.onGround;
            this.onGround = this.isCollidedVertically && d9 < 0.0;
            this.onGroundTicks = this.onGround ? this.onGroundTicks + 1 : 0;
            this.prevOffGroundTicks = this.offGroundTicks;
            this.offGroundTicks = this.onGround ? 0 : this.offGroundTicks + 1;
            this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
            int n = MathHelper.floor_double(this.posX);
            int n2 = MathHelper.floor_double(this.posY - (double)0.2f);
            int n3 = MathHelper.floor_double(this.posZ);
            BlockPos blockPos = new BlockPos(n, n2, n3);
            Block block2 = this.worldObj.getBlockState(blockPos).getBlock();
            if (block2.getMaterial() == Material.air && ((block = this.worldObj.getBlockState(blockPos.down()).getBlock()) instanceof BlockFence || block instanceof BlockWall || block instanceof BlockFenceGate)) {
                block2 = block;
                blockPos = blockPos.down();
            }
            this.updateFallState(d2, this.onGround, block2, blockPos);
            if (d8 != d) {
                this.motionX = 0.0;
            }
            if (d10 != d3) {
                this.motionZ = 0.0;
            }
            if (d9 != d2) {
                block2.onLanded(this.worldObj, this);
            }
            if (this.canTriggerWalking() && !bl2 && this.ridingEntity == null || this instanceof EntityPlayerSP && bl2) {
                d4 = this.posX - d5;
                double d21 = this.posY - d6;
                double d22 = this.posZ - d7;
                if (block2 != Blocks.ladder) {
                    d21 = 0.0;
                }
                if (block2 != null && this.onGround) {
                    block2.onEntityCollidedWithBlock(this.worldObj, blockPos, this);
                }
                this.distanceWalkedModified = (float)((double)this.distanceWalkedModified + (double)((float)Math.sqrt(d4 * d4 + d22 * d22)) * 0.6);
                this.distanceWalkedOnStepModified = (float)((double)this.distanceWalkedOnStepModified + (double)((float)Math.sqrt(d4 * d4 + d21 * d21 + d22 * d22)) * 0.6);
                if (this.distanceWalkedOnStepModified > (float)this.nextStepDistance && block2.getMaterial() != Material.air) {
                    this.nextStepDistance = (int)this.distanceWalkedOnStepModified + 1;
                    if (this.isInWater()) {
                        float f = (float)Math.sqrt(this.motionX * this.motionX * (double)0.2f + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2f) * 0.35f;
                        if (f > 1.0f) {
                            f = 1.0f;
                        }
                        this.playSound(this.getSwimSound(), f, 1.0f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
                    }
                    this.playStepSound(blockPos, block2);
                }
            }
            try {
                this.doBlockCollisions();
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Checking entity block collision");
                object = crashReport.makeCategory("Entity being checked for collision");
                this.addEntityCrashInfo((CrashReportCategory)object);
                throw new ReportedException(crashReport);
            }
            boolean bl5 = this.isWet();
            if (this.worldObj.isFlammableWithin(this.getEntityBoundingBox().contract(0.001, 0.001, 0.001))) {
                this.dealFireDamage(1);
                if (!bl5) {
                    ++this.fire;
                    if (this.fire == 0) {
                        this.setFire(8);
                    }
                }
            } else if (this.fire <= 0) {
                this.fire = -this.fireResistance;
            }
            if (bl5 && this.fire > 0) {
                this.playSound("random.fizz", 0.7f, 1.6f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
                this.fire = -this.fireResistance;
            }
            this.worldObj.theProfiler.endSection();
        }
    }

    public final Vec3d getVectorForRotation(float f, float f2) {
        float f3 = MathHelper.cos(-f2 * ((float)Math.PI / 180) - (float)Math.PI);
        float f4 = MathHelper.sin(-f2 * ((float)Math.PI / 180) - (float)Math.PI);
        float f5 = -MathHelper.cos(-f * ((float)Math.PI / 180));
        float f6 = MathHelper.sin(-f * ((float)Math.PI / 180));
        return new Vec3d(f4 * f5, f6, f3 * f5);
    }

    public boolean isInvisibleToPlayer(EntityPlayer entityPlayer) {
        return !entityPlayer.isSpectator() && this.isInvisible();
    }

    public void onKillEntity(EntityLivingBase entityLivingBase) {
    }

    public boolean handleWaterMovement() {
        for (int i = (int)(this.posY - 1.0); i > 0; --i) {
            BlockPos blockPos = new BlockPos(this.posX, (double)i, this.posZ);
            if (Minecraft.getMinecraft().theWorld.getBlockState(blockPos).getBlock() instanceof BlockAir) continue;
            return true;
        }
        return false;
    }

    public boolean isEating() {
        return this.getFlag(4);
    }

    public float getEyeHeight() {
        return this.height * 0.85f;
    }

    public String toString() {
        return String.format("%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]", this.getClass().getCanonicalName(), this.getName(), this.entityId, this.worldObj == null ? "~NULL~" : this.worldObj.getWorldInfo().getWorldName(), this.posX, this.posY, this.posZ);
    }

    public void onEntityUpdate() {
        this.worldObj.theProfiler.startSection("entityBaseTick");
        if (this.ridingEntity != null && this.ridingEntity.isDead) {
            this.ridingEntity = null;
        }
        this.prevDistanceWalkedModified = this.distanceWalkedModified;
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.prevRotationPitch = this.rotationPitch;
        this.prevRotationYaw = this.rotationYaw;
        if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
            this.worldObj.theProfiler.startSection("portal");
            MinecraftServer minecraftServer = ((WorldServer)this.worldObj).getMinecraftServer();
            int maxInPortalTime = this.getMaxInPortalTime();
            if (this.inPortal) {
                if (minecraftServer.getAllowNether()) {
                    if (this.ridingEntity == null && this.portalCounter++ >= maxInPortalTime) {
                        this.portalCounter = maxInPortalTime;
                        this.timeUntilPortal = this.getPortalCooldown();
                        int n = this.worldObj.provider.getDimensionId() == -1 ? 0 : -1;
                        this.travelToDimension(n);
                    }
                    this.inPortal = false;
                }
            } else {
                if (this.portalCounter > 0) {
                    this.portalCounter -= 4;
                }
                if (this.portalCounter < 0) {
                    this.portalCounter = 0;
                }
            }
            if (this.timeUntilPortal > 0) {
                --this.timeUntilPortal;
            }
            this.worldObj.theProfiler.endSection();
        }
        this.spawnRunningParticles();
        this.updateWaterState();
        if (this.worldObj.isRemote) {
            this.fire = 0;
        } else if (this.fire > 0) {
            if (this.isImmuneToFire) {
                this.fire -= 4;
                if (this.fire < 0) {
                    this.fire = 0;
                }
            } else {
                if (this.fire % 20 == 0) {
                    this.attackEntityFrom(DamageSource.onFire, 1.0f);
                }
                --this.fire;
            }
        }
        if (this.isInLava()) {
            this.setOnFireFromLava();
            this.fallDistance *= 0.5f;
        }
        if (this.posY < -64.0) {
            this.kill();
        }
        if (!this.worldObj.isRemote) {
            this.setFlag(0, this.fire > 0);
        }
        this.firstUpdate = false;
        this.worldObj.theProfiler.endSection();
    }

    public int hashCode() {
        return this.entityId;
    }

    public Vec3d getPositionEyes(float f) {
        if (f == 1.0f) {
            return new Vec3d(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        }
        double d = this.prevPosX + (this.posX - this.prevPosX) * (double)f;
        double d2 = this.prevPosY + (this.posY - this.prevPosY) * (double)f + (double)this.getEyeHeight();
        double d3 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f;
        return new Vec3d(d, d2, d3);
    }

    public int getAir() {
        return this.dataWatcher.getWatchableObjectShort(1);
    }

    public void updateRiderPosition() {
        if (this.riddenByEntity != null) {
            this.riddenByEntity.setPosition(this.posX, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ);
        }
    }

    public abstract void entityInit();

    public void setSize(float f, float f2) {
        if (f != this.width || f2 != this.height) {
            float f3 = this.width;
            this.width = f;
            this.height = f2;
            this.setEntityBoundingBox(new AxisAlignedBB(this.getEntityBoundingBox().minX, this.getEntityBoundingBox().minY, this.getEntityBoundingBox().minZ, this.getEntityBoundingBox().minX + (double)this.width, this.getEntityBoundingBox().minY + (double)this.height, this.getEntityBoundingBox().minZ + (double)this.width));
            if (this.width > f3 && !this.firstUpdate && !this.worldObj.isRemote) {
                this.moveEntity(f3 - this.width, 0.0, f3 - this.width);
            }
        }
    }

    public boolean isSpectatedByPlayer(EntityPlayerMP entityPlayerMP) {
        return true;
    }

    public boolean isInRangeToRender3d(double d, double d2, double d3) {
        double d4 = this.posX - d;
        double d5 = this.posY - d2;
        double d6 = this.posZ - d3;
        double d7 = d4 * d4 + d5 * d5 + d6 * d6;
        return this.isInRangeToRenderDist(d7);
    }

    public void updateWaterState() {
        if (this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox().expand(0.0, -0.4f, 0.0).contract(0.001, 0.001, 0.001), Material.water, this)) {
            if (!this.inWater && !this.firstUpdate) {
                this.resetHeight();
            }
            this.fallDistance = 0.0f;
            this.inWater = true;
            this.fire = 0;
        } else {
            this.inWater = false;
        }
    }

    public int getPortalCooldown() {
        return 300;
    }

    public double horizontalDistanceFromPrevPos(C03PacketPlayer c03PacketPlayer) {
        return Math.hypot(c03PacketPlayer.getPositionX() - this.prevPosX, c03PacketPlayer.getPositionZ() - this.prevPosZ);
    }

    public void addVelocity(double d, double d2, double d3) {
        this.motionX += d;
        this.motionY += d2;
        this.motionZ += d3;
        this.isAirBorne = true;
    }

    public double getYOffset() {
        return 0.0;
    }

    @Override
    public Entity getCommandSenderEntity() {
        return this;
    }

    public boolean hitByEntity(Entity entity) {
        return false;
    }

    public void setTimeout() {
        this.prevPosX = this.posX;
        this.prevPosZ = this.posZ;
    }

    public boolean isInWater() {
        return this.inWater;
    }

    public boolean isInsideOfMaterial(Material material) {
        double d = this.posY + (double)this.getEyeHeight();
        BlockPos blockPos = new BlockPos(this.posX, d, this.posZ);
        IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
        Block block = iBlockState.getBlock();
        if (block.getMaterial() == material) {
            float f = BlockLiquid.getLiquidHeightPercent(iBlockState.getBlock().getMetaFromState(iBlockState)) - 0.11111111f;
            float f2 = (float)(blockPos.getY() + 1) - f;
            return d < (double)f2;
        }
        return false;
    }

    public double getDistance(double d, double d2, double d3) {
        double d4 = this.posX - d;
        double d5 = this.posY - d2;
        double d6 = this.posZ - d3;
        return (float)Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
    }

    public CommandResultStats getCommandStats() {
        return this.cmdResultStats;
    }

    public Entity getEntity() {
        return null;
    }

    public EntityItem entityDropItem(ItemStack itemStack, float f) {
        if (itemStack.stackSize != 0 && itemStack.getItem() != null) {
            EntityItem entityItem = new EntityItem(this.worldObj, this.posX, this.posY + (double)f, this.posZ, itemStack);
            entityItem.setDefaultPickupDelay();
            this.worldObj.spawnEntityInWorld(entityItem);
            return entityItem;
        }
        return null;
    }

    public abstract void writeEntityToNBT(NBTTagCompound nbtTagCompound);

    public Vec3d getLastPortalVec() {
        return this.lastPortalVec;
    }

    public boolean isEntityInsideOpaqueBlock() {
        Freecam freecam = (Freecam)Modules.FREECAM.getModule();
        if (!this.noClip && !freecam.isEnabled()) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
            for (int i = 0; i < 8; ++i) {
                int n = MathHelper.floor_double(this.posY + (double)(((float)(i % 2) - 0.5f) * 0.1f) + (double)this.getEyeHeight());
                int n2 = MathHelper.floor_double(this.posX + (double)(((float)((i >> 1) % 2) - 0.5f) * this.width * 0.8f));
                int n3 = MathHelper.floor_double(this.posZ + (double)(((float)((i >> 2) % 2) - 0.5f) * this.width * 0.8f));
                if (mutableBlockPos.getX() == n2 && mutableBlockPos.getY() == n && mutableBlockPos.getZ() == n3) continue;
                mutableBlockPos.set(n2, n, n3);
                if (!this.worldObj.getBlockState(mutableBlockPos).getBlock().isVisuallyOpaque()) continue;
                return true;
            }
        }
        return false;
    }

    public void setLocationAndAngles(double d, double d2, double d3, float f, float f2) {
        this.prevPosX = this.posX = d;
        this.lastTickPosX = this.posX;
        this.prevPosY = this.posY = d2;
        this.lastTickPosY = this.posY;
        this.prevPosZ = this.posZ = d3;
        this.lastTickPosZ = this.posZ;
        this.rotationYaw = f;
        this.rotationPitch = f2;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    public boolean verifyExplosion(Explosion explosion, World world, BlockPos blockPos, IBlockState iBlockState, float f) {
        return true;
    }

    public void addToPlayerScore(Entity entity, int n) {
    }

    public boolean getAlwaysRenderNameTag() {
        return this.dataWatcher.getWatchableObjectByte(3) == 1;
    }

    public void onCollideWithPlayer(EntityPlayer entityPlayer) {
    }

    public void onChunkLoad() {
    }

    public boolean isImmuneToExplosions() {
        return false;
    }

    public double getDistanceSq(double d, double d2, double d3) {
        double d4 = this.posX - d;
        double d5 = this.posY - d2;
        double d6 = this.posZ - d3;
        return d4 * d4 + d5 * d5 + d6 * d6;
    }

    public void setPosition(double d, double d2, double d3) {
        this.posX = d;
        this.posY = d2;
        this.posZ = d3;
        float f = this.width / 2.0f;
        float f2 = this.height;
        this.setEntityBoundingBox(new AxisAlignedBB(d - (double)f, d2, d3 - (double)f, d + (double)f, d2 + (double)f2, d3 + (double)f));
    }

    public double distanceTo(BlockPos blockPos) {
        double d = this.posX - (double)blockPos.getX();
        double d2 = this.posY - (double)blockPos.getY();
        double d3 = this.posZ - (double)blockPos.getZ();
        return (float)Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }

    public String getCustomNameTag() {
        return this.dataWatcher.getWatchableObjectString(2);
    }

    public AxisAlignedBB getCollisionBox(Entity entity) {
        return null;
    }

    @Override
    @ScriptApi
    public IChatComponent getDisplayName() {
        ChatComponentText chatComponentText = new ChatComponentText(this.getName());
        chatComponentText.getChatStyle().setChatHoverEvent(this.getHoverEvent());
        chatComponentText.getChatStyle().setInsertion(this.getUUID().toString());
        return chatComponentText;
    }

    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (!this.isEntityInvulnerable(damageSource)) {
            this.setBeenAttacked();
        }
        return false;
    }

    public boolean isEntityAlive() {
        return !this.isDead;
    }

    public double getMountedYOffset() {
        return (double)this.height * 0.75;
    }

    public void resetHeight() {
        float f;
        float f2;
        float f3 = (float)Math.sqrt(this.motionX * this.motionX * (double)0.2f + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2f) * 0.2f;
        if (f3 > 1.0f) {
            f3 = 1.0f;
        }
        this.playSound(this.getSplashSound(), f3, 1.0f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4f);
        float f4 = MathHelper.floor_double(this.getEntityBoundingBox().minY);
        int n = 0;
        while ((float)n < 1.0f + this.width * 20.0f) {
            f2 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            f = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (double)f2, (double)(f4 + 1.0f), this.posZ + (double)f, this.motionX, this.motionY - (double)(this.rand.nextFloat() * 0.2f), this.motionZ, new int[0]);
            ++n;
        }
        n = 0;
        while ((float)n < 1.0f + this.width * 20.0f) {
            f2 = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            f = (this.rand.nextFloat() * 2.0f - 1.0f) * this.width;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, this.posX + (double)f2, (double)(f4 + 1.0f), this.posZ + (double)f, this.motionX, this.motionY, this.motionZ, new int[0]);
            ++n;
        }
    }

    public void setWorld(World world) {
        this.worldObj = world;
    }

    public EntityItem dropItem(Item item, int n) {
        return this.dropItemWithOffset(item, n, 0.0f);
    }

    public boolean interactFirst(EntityPlayer entityPlayer) {
        return false;
    }

    public void addEntityCrashInfo(CrashReportCategory crashReportCategory) {
        crashReportCategory.addCrashSectionCallable("Entity Type", () -> EntityList.getEntityString(this) + " (" + this.getClass().getCanonicalName() + ")");
        crashReportCategory.addCrashSection("Entity ID", this.entityId);
        crashReportCategory.addCrashSectionCallable("Entity Name", this::getName);
        crashReportCategory.addCrashSection("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.posX, this.posY, this.posZ));
        crashReportCategory.addCrashSection("Entity's Block location", CrashReportCategory.getCoordinateInfo(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)));
        crashReportCategory.addCrashSection("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.motionX, this.motionY, this.motionZ));
        crashReportCategory.addCrashSectionCallable("Entity's Rider", () -> this.riddenByEntity.toString());
        crashReportCategory.addCrashSectionCallable("Entity's Vehicle", () -> this.ridingEntity.toString());
    }

    public void copyDataFromOld(Entity entity) {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        entity.writeToNBT(nBTTagCompound);
        this.readFromNBT(nBTTagCompound);
        this.timeUntilPortal = entity.timeUntilPortal;
        this.lastPortalPos = entity.lastPortalPos;
        this.lastPortalVec = entity.lastPortalVec;
        this.teleportDirection = entity.teleportDirection;
    }

    public void setSilent(boolean bl) {
        this.dataWatcher.updateObject(4, (byte)(bl ? 1 : 0));
    }

    public boolean interactAt(EntityPlayer entityPlayer, Vec3d helper19) {
        return false;
    }

    public void moveFlying(float f, float f2, float f3) {
        float f4 = f * f + f2 * f2;
        float f5 = this.rotationYaw;
        if (f4 >= 1.0E-4f) {
            if ((f4 = (float)Math.sqrt(f4)) < 1.0f) {
                f4 = 1.0f;
            }
            f4 = f3 / f4;
            f *= f4;
            f2 *= f4;
            if (this instanceof EntityPlayerSP) {
                MoveFlyingEvent moveFlyingEvent = new MoveFlyingEvent(f, f2, f5);
                EventBus.post(moveFlyingEvent);
                if (moveFlyingEvent.isCancelled()) {
                    return;
                }
                f2 = moveFlyingEvent.getForward();
                f = moveFlyingEvent.getStrafe();
                f5 = moveFlyingEvent.getYaw();
            }
            float f6 = MathHelper.calculateAmount(Math.toRadians(f5));
            float f7 = MathHelper.calculateAmount2(Math.toRadians(f5));
            this.motionX += (double)(f * f7 - f2 * f6);
            this.motionZ += (double)(f2 * f7 + f * f6);
        }
    }

    public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
    }

    public Entity(World world) {
        this.boundingBox = ZERO_AABB;
        this.rand = new Random();
        this.setEntityUniqueID(MathHelper.getRandomUuid(this.rand));
        this.cmdResultStats = new CommandResultStats();
        this.worldObj = world;
        this.setPosition(0.0, 0.0, 0.0);
        if (world != null) {
            this.dimension = world.provider.getDimensionId();
        }
        this.dataWatcher = new DataWatcher(this);
        this.dataWatcher.addObject(0, (byte)0);
        this.dataWatcher.addObject(1, (short)300);
        this.dataWatcher.addObject(3, (byte)0);
        this.dataWatcher.addObject(2, "");
        this.dataWatcher.addObject(4, (byte)0);
        this.entityInit();
    }

    public final String getEntityString() {
        return EntityList.getEntityString(this);
    }

    public void playStepSound(BlockPos blockPos, Block block) {
        Block.SoundType soundType = block.stepSound;
        if (this.worldObj.getBlockState(blockPos.up()).getBlock() == Blocks.snow_layer) {
            soundType = Blocks.snow_layer.stepSound;
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getFrequency());
        } else if (!block.getMaterial().isLiquid()) {
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getFrequency());
        }
    }

    public void applyEntityCollision(Entity entity) {
        double d;
        double d2;
        double d3;
        if (entity.riddenByEntity != this && entity.ridingEntity != this && !entity.noClip && !this.noClip && (d3 = MathHelper.abs_max(d2 = entity.posX - this.posX, d = entity.posZ - this.posZ)) >= (double)0.01f) {
            d3 = (float)Math.sqrt(d3);
            d2 /= d3;
            d /= d3;
            double d4 = 1.0 / d3;
            if (d4 > 1.0) {
                d4 = 1.0;
            }
            d2 *= d4;
            d *= d4;
            d2 *= (double)0.05f;
            d *= (double)0.05f;
            d2 *= (double)(1.0f - this.entityCollisionReduction);
            d *= (double)(1.0f - this.entityCollisionReduction);
            if (this.riddenByEntity == null) {
                this.addVelocity(-d2, 0.0, -d);
            }
            if (entity.riddenByEntity == null) {
                entity.addVelocity(d2, 0.0, d);
            }
        }
    }

    public boolean getFlag(int n) {
        return (this.dataWatcher.getWatchableObjectByte(0) & 1 << n) != 0;
    }

    private void resetPositionToBB() {
        this.posX = (this.getEntityBoundingBox().minX + this.getEntityBoundingBox().maxX) / 2.0;
        this.posY = this.getEntityBoundingBox().minY;
        this.posZ = (this.getEntityBoundingBox().minZ + this.getEntityBoundingBox().maxZ) / 2.0;
    }

    public AxisAlignedBB getEntityBoundingBox() {
        return this.boundingBox;
    }

    public NBTTagList newDoubleNBTList(double ... dArray) {
        NBTTagList nBTTagList = new NBTTagList();
        for (double d : dArray) {
            nBTTagList.appendTag(new NBTTagDouble(d));
        }
        return nBTTagList;
    }

    public boolean isSneaking() {
        return this.getFlag(1);
    }

    public boolean isInRangeToRenderDist(double d) {
        double averageEdgeLength = this.getEntityBoundingBox().getAverageEdgeLength();
        if (Double.isNaN(averageEdgeLength)) {
            averageEdgeLength = 1.0;
        }
        return d < (averageEdgeLength = averageEdgeLength * 64.0 * this.renderDistanceWeight) * averageEdgeLength;
    }

    public void setSprinting(boolean bl) {
        this.setFlag(3, bl);
    }

    public boolean isEntityEqual(Entity entity) {
        return this == entity;
    }

    public UUID getUniqueID() {
        return this.entityUniqueID;
    }

    public boolean isPushedByWater() {
        return true;
    }

    public boolean isEntityInvulnerable(DamageSource damageSource) {
        return this.invulnerable && damageSource != DamageSource.outOfWorld && !damageSource.isCreativePlayer();
    }

    public boolean isWet() {
        return this.inWater || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY, this.posZ)) || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY + (double)this.height, this.posZ));
    }

    public void updateFallState(double d, boolean bl, Block block, BlockPos blockPos) {
        if (bl) {
            if (this.fallDistance > 0.0f) {
                if (block != null) {
                    block.onFallenUpon(this.worldObj, blockPos, this, this.fallDistance);
                } else {
                    this.fall(this.fallDistance, 1.0f);
                }
                this.fallDistance = 0.0f;
            }
        } else if (d < 0.0) {
            this.fallDistance = (float)((double)this.fallDistance - d);
        }
    }

    public void setSneaking(boolean bl) {
        this.setFlag(1, bl);
    }

    public EntityItem dropItemWithOffset(Item item, int n, float f) {
        return this.entityDropItem(new ItemStack(item, n, 0), f);
    }

    public void setEntityId(int n) {
        this.entityId = n;
    }

    public boolean writeToNBTOptional(NBTTagCompound nBTTagCompound) {
        String entityString = this.getEntityString();
        if (!this.isDead && entityString != null && this.riddenByEntity == null) {
            nBTTagCompound.setString("id", entityString);
            this.writeToNBT(nBTTagCompound);
            return true;
        }
        return false;
    }

    public void setEntityBoundingBox(AxisAlignedBB axisAlignedBB) {
        this.boundingBox = axisAlignedBB;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public boolean hasCustomName() {
        return this.dataWatcher.getWatchableObjectString(2).length() > 0;
    }

    public boolean replaceItemInInventory(int n, ItemStack itemStack) {
        return false;
    }

    public void setRenderYawOffset(float f) {
    }

    public void moveToBlockPosAndAngles(BlockPos blockPos, float f, float f2) {
        this.setLocationAndAngles((double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5, f, f2);
    }

    public boolean canAttackWithItem() {
        return true;
    }

    @Override
    @ScriptApi
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomNameTag();
        }
        String string = EntityList.getEntityString(this);
        if (string == null) {
            string = "generic";
        }
        return StatCollector.translateToLocal("entity." + string + ".name");
    }

    public boolean isOutsideBorder() {
        return this.isOutsideBorder;
    }

    public void fall(float f, float f2) {
        if (this.riddenByEntity != null) {
            this.riddenByEntity.fall(f, f2);
        }
    }

    public DataWatcher getDataWatcher() {
        return this.dataWatcher;
    }

    public boolean shouldSetPosAfterLoading() {
        return true;
    }

    public void dealFireDamage(int n) {
        if (!this.isImmuneToFire) {
            this.attackEntityFrom(DamageSource.inFire, n);
        }
    }

    public boolean writeMountToNBT(NBTTagCompound nBTTagCompound) {
        String entityString = this.getEntityString();
        if (!this.isDead && entityString != null) {
            nBTTagCompound.setString("id", entityString);
            this.writeToNBT(nBTTagCompound);
            return true;
        }
        return false;
    }

    @Override
    public Vec3d getPositionVector() {
        return new Vec3d(this.posX, this.posY, this.posZ);
    }

    @Override
    public void addChatMessage(IChatComponent iChatComponent) {
    }

    public void setCommandStats(Entity entity) {
        this.cmdResultStats.addAllStats(entity.getCommandStats());
    }

    public boolean doesEntityNotTriggerPressurePlate() {
        return false;
    }

    public void setRotation(float f, float f2) {
        this.rotationYaw = f % 360.0f;
        this.rotationPitch = f2 % 360.0f;
    }

    public double distanceBetween(BlockPos blockPos, BlockPos blockPos2) {
        double d = blockPos.getX() - blockPos2.getX();
        double d2 = blockPos.getY() - blockPos2.getY();
        double d3 = blockPos.getZ() - blockPos2.getZ();
        return (float)Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }

    public void updateRidden() {
        if (this.ridingEntity.isDead) {
            this.ridingEntity = null;
        } else {
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            this.onUpdate();
            if (this.ridingEntity != null) {
                this.ridingEntity.updateRiderPosition();
                this.entityRiderYawDelta += (double)(this.ridingEntity.rotationYaw - this.ridingEntity.prevRotationYaw);
                this.entityRiderPitchDelta += (double)(this.ridingEntity.rotationPitch - this.ridingEntity.prevRotationPitch);
                while (this.entityRiderYawDelta >= 180.0) {
                    this.entityRiderYawDelta -= 360.0;
                }
                while (this.entityRiderYawDelta < -180.0) {
                    this.entityRiderYawDelta += 360.0;
                }
                while (this.entityRiderPitchDelta >= 180.0) {
                    this.entityRiderPitchDelta -= 360.0;
                }
                while (this.entityRiderPitchDelta < -180.0) {
                    this.entityRiderPitchDelta += 360.0;
                }
                double d = this.entityRiderYawDelta * 0.5;
                double d2 = this.entityRiderPitchDelta * 0.5;
                float f = 10.0f;
                if (d > (double)f) {
                    d = f;
                }
                if (d < (double)(-f)) {
                    d = -f;
                }
                if (d2 > (double)f) {
                    d2 = f;
                }
                if (d2 < (double)(-f)) {
                    d2 = -f;
                }
                this.entityRiderYawDelta -= d;
                this.entityRiderPitchDelta -= d2;
            }
        }
    }

    public EnumFacing getTeleportDirection() {
        return this.teleportDirection;
    }

    public void onUpdate() {
        this.onEntityUpdate();
    }

    public void setPositionAndUpdate(double d, double d2, double d3) {
        this.setLocationAndAngles(d, d2, d3, this.rotationYaw, this.rotationPitch);
    }

    public double getDistanceSq(BlockPos blockPos) {
        return blockPos.distanceSq(this.posX, this.posY, this.posZ);
    }

    public double roundedDistanceFromPrevPos(C03PacketPlayer c03PacketPlayer, int n) {
        return MathHelper.calculateAmount3(Math.hypot(c03PacketPlayer.getPositionX() - this.prevPosX, c03PacketPlayer.getPositionZ() - this.prevPosZ) * 20.0, n);
    }

    public HoverEvent getHoverEvent() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        String string = EntityList.getEntityString(this);
        nBTTagCompound.setString("id", this.getUUID().toString());
        if (string != null) {
            nBTTagCompound.setString("type", string);
        }
        nBTTagCompound.setString("name", this.getName());
        return new HoverEvent(HoverEvent.Action.SHOW_ENTITY, new ChatComponentText(nBTTagCompound.toString()));
    }

    public double horizontalDistanceFromPacketTo(C03PacketPlayer c03PacketPlayer, double d, double d2) {
        return Math.hypot(c03PacketPlayer.getPositionX() - d, c03PacketPlayer.getPositionZ() - d2);
    }

    public final boolean isImmuneToFire() {
        return this.isImmuneToFire;
    }

    public void createRunningParticles() {
        int n;
        int n2;
        int n3 = MathHelper.floor_double(this.posX);
        BlockPos blockPos = new BlockPos(n3, n2 = MathHelper.floor_double(this.posY - (double)0.2f), n = MathHelper.floor_double(this.posZ));
        IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
        Block block = iBlockState.getBlock();
        if (block.getRenderType() != -1) {
            this.worldObj.spawnParticle(EnumParticleTypes.BLOCK_CRACK, this.posX + ((double)this.rand.nextFloat() - 0.5) * (double)this.width, this.getEntityBoundingBox().minY + 0.1, this.posZ + ((double)this.rand.nextFloat() - 0.5) * (double)this.width, -this.motionX * 4.0, 1.5, -this.motionZ * 4.0, Block.getStateId(iBlockState));
        }
    }

    public boolean isSprinting() {
        return this.getFlag(3);
    }

    public boolean canRenderOnFire() {
        return this.isBurning();
    }

    public boolean isBurning() {
        boolean bl = this.worldObj != null && this.worldObj.isRemote;
        return !this.isImmuneToFire && (this.fire > 0 || bl && this.getFlag(0));
    }

    public double getDistanceSqToEntity(Entity entity) {
        double d = this.posX - entity.posX;
        double d2 = this.posY - entity.posY;
        double d3 = this.posZ - entity.posZ;
        return d * d + d2 * d2 + d3 * d3;
    }

    public void setInvisible(boolean bl) {
        this.setFlag(5, bl);
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isOffsetPositionInLiquid(double d, double d2, double d3) {
        AxisAlignedBB axisAlignedBB = this.getEntityBoundingBox().offset(d, d2, d3);
        return this.isLiquidPresentInAABB(axisAlignedBB);
    }

    public void setPortal(BlockPos blockPos) {
        if (this.timeUntilPortal > 0) {
            this.timeUntilPortal = this.getPortalCooldown();
        } else {
            if (!this.worldObj.isRemote && !blockPos.equals(this.lastPortalPos)) {
                this.lastPortalPos = blockPos;
                BlockPattern.PatternHelper patternHelper = Blocks.portal.getPortalPattern(this.worldObj, blockPos);
                double d = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? (double)patternHelper.getPos().getZ() : (double)patternHelper.getPos().getX();
                double d2 = patternHelper.getFinger().getAxis() == EnumFacing.Axis.X ? this.posZ : this.posX;
                d2 = Math.abs(MathHelper.inverseLerp(d2 - (double)(patternHelper.getFinger().rotateY().getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE ? 1 : 0), d, d - (double)patternHelper.getPalmLength()));
                double d3 = MathHelper.inverseLerp(this.posY - 1.0, patternHelper.getPos().getY(), patternHelper.getPos().getY() - patternHelper.getThumbLength());
                this.lastPortalVec = new Vec3d(d2, d3, 0.0);
                this.teleportDirection = patternHelper.getFinger();
            }
            this.inPortal = true;
        }
    }

    public void kill() {
        this.setDead();
    }

    @Override
    public World getEntityWorld() {
        return this.worldObj;
    }

    public void travelToDimension(int n) {
        if (!this.worldObj.isRemote && !this.isDead) {
            this.worldObj.theProfiler.startSection("changeDimension");
            MinecraftServer server = MinecraftServer.getServer();
            int n2 = this.dimension;
            WorldServer worldServer = server.worldServerForDimension(n2);
            WorldServer worldServer2 = server.worldServerForDimension(n);
            this.dimension = n;
            if (n2 == 1 && n == 1) {
                worldServer2 = server.worldServerForDimension(0);
                this.dimension = 0;
            }
            this.worldObj.removeEntity(this);
            this.isDead = false;
            this.worldObj.theProfiler.startSection("reposition");
            server.getConfigurationManager().transferEntityToWorld(this, n2, worldServer, worldServer2);
            this.worldObj.theProfiler.endStartSection("reloading");
            Entity entity = EntityList.createEntityByName(EntityList.getEntityString(this), worldServer2);
            if (entity != null) {
                entity.copyDataFromOld(this);
                if (n2 == 1 && n == 1) {
                    BlockPos blockPos = this.worldObj.getTopSolidOrLiquidBlock(worldServer2.getSpawnPoint());
                    entity.moveToBlockPosAndAngles(blockPos, entity.rotationYaw, entity.rotationPitch);
                }
                worldServer2.spawnEntityInWorld(entity);
            }
            this.isDead = true;
            this.worldObj.theProfiler.endSection();
            worldServer.resetUpdateEntityTick();
            worldServer2.resetUpdateEntityTick();
            this.worldObj.theProfiler.endSection();
        }
    }

    public float getRotationYawHead() {
        return 0.0f;
    }

    public void setOnFireFromLava() {
        if (!this.isImmuneToFire) {
            this.attackEntityFrom(DamageSource.lava, 4.0f);
            this.setFire(15);
        }
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.posX, this.posY + 0.5, this.posZ);
    }

    public boolean isInLava() {
        return this.worldObj.isMaterialInBB(this.getEntityBoundingBox().expand(-0.1f, -0.4f, -0.1f), Material.lava);
    }

    public void setVelocity(double d, double d2, double d3) {
        this.motionX = d;
        this.motionY = d2;
        this.motionZ = d3;
    }

    public void setInWeb() {
        this.isInWeb = true;
        this.fallDistance = 0.0f;
    }

    private boolean isLiquidPresentInAABB(AxisAlignedBB axisAlignedBB) {
        return this.worldObj.getCollidingBoundingBoxes(this, axisAlignedBB).isEmpty() && !this.worldObj.isAnyLiquid(axisAlignedBB);
    }

    @Override
    public boolean canCommandSenderUseCommand(int n, String string) {
        return true;
    }

    public NBTTagCompound getNBTTagCompound() {
        return null;
    }

    @Override
    public boolean sendCommandFeedback() {
        return false;
    }

    public float getHorizonDistanceToEntity(Entity entity) {
        float f = (float)(this.posX - entity.posX);
        float f2 = (float)(this.posZ - entity.posZ);
        return (float)Math.sqrt(f * f + f2 * f2);
    }

    public void setEntityUniqueID(UUID uUID) {
        this.entityUniqueID = uUID;
    }

    public void setBeenAttacked() {
        this.velocityChanged = true;
    }

    public void mountEntity(Entity entity) {
        this.entityRiderPitchDelta = 0.0;
        this.entityRiderYawDelta = 0.0;
        if (entity == null) {
            if (this.ridingEntity != null) {
                this.setLocationAndAngles(this.ridingEntity.posX, this.ridingEntity.getEntityBoundingBox().minY + (double)this.ridingEntity.height, this.ridingEntity.posZ, this.rotationYaw, this.rotationPitch);
                this.ridingEntity.riddenByEntity = null;
            }
            this.ridingEntity = null;
        } else {
            if (this.ridingEntity != null) {
                this.ridingEntity.riddenByEntity = null;
            }
            Entity entity2 = entity.ridingEntity;
            while (entity2 != null) {
                if (entity2 == this) {
                    return;
                }
                entity2 = entity2.ridingEntity;
            }
            this.ridingEntity = entity;
            entity.riddenByEntity = this;
        }
    }

    public boolean isRiding() {
        return this.ridingEntity != null;
    }

    public float getDistanceToEntity(Entity entity) {
        float f = (float)(this.posX - entity.posX);
        float f2 = (float)(this.posY - entity.posY);
        float f3 = (float)(this.posZ - entity.posZ);
        return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
    }

    public ItemStack[] getInventory() {
        return null;
    }

    public void performHurtAnimation() {
    }

    public abstract void readEntityFromNBT(NBTTagCompound nbtTagCompound);

    public double verticalDistanceTo(BlockPos blockPos) {
        double d = this.posY - (double)blockPos.getY();
        return (float)Math.sqrt(d * d);
    }

    public float getBrightness(float f) {
        if (Optimizations.isEnabled2()) {
            int n;
            int n2;
            int n3 = MathHelper.floor_double(this.posX);
            return this.worldObj.isBlockLoaded(new BlockPos(n3, n2 = MathHelper.floor_double(this.posY + (double)this.getEyeHeight()), n = MathHelper.floor_double(this.posZ))) ? this.worldObj.getLightBrightness(new BlockPos(n3, n2, n)) : 0.0f;
        }
        BlockPos blockPos = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        return this.worldObj.isBlockLoaded(blockPos) ? this.worldObj.getLightBrightness(blockPos) : 0.0f;
    }

    public void setFire(int n) {
        int n2 = n * 20;
        if (this.fire < (n2 = EnchantmentProtection.getFireTimeForEntity(this, n2))) {
            this.fire = n2;
        }
    }

    public void setDead() {
        this.isDead = true;
    }

    public void onStruckByLightning(EntityLightningBolt entityLightningBolt) {
        this.attackEntityFrom(DamageSource.lightningBolt, 5.0f);
        ++this.fire;
        if (this.fire == 0) {
            this.setFire(8);
        }
    }

    public void setAir(int n) {
        this.dataWatcher.updateObject(1, (short)n);
    }

    public void setCustomNameTag(String string) {
        this.dataWatcher.updateObject(2, string);
    }

    public void extinguish() {
        this.fire = 0;
    }

    public boolean pushOutOfBlocks(double d, double d2, double d3) {
        BlockPos blockPos = new BlockPos(d, d2, d3);
        double d4 = d - (double)blockPos.getX();
        double d5 = d2 - (double)blockPos.getY();
        double d6 = d3 - (double)blockPos.getZ();
        List<AxisAlignedBB> list = this.worldObj.getCollisionBoxes(this.getEntityBoundingBox());
        if (list.isEmpty() && !this.worldObj.isBlockFullCube(blockPos)) {
            return false;
        }
        int n = 3;
        double d7 = 9999.0;
        if (!this.worldObj.isBlockFullCube(blockPos.west()) && d4 < d7) {
            d7 = d4;
            n = 0;
        }
        if (!this.worldObj.isBlockFullCube(blockPos.east()) && 1.0 - d4 < d7) {
            d7 = 1.0 - d4;
            n = 1;
        }
        if (!this.worldObj.isBlockFullCube(blockPos.up()) && 1.0 - d5 < d7) {
            d7 = 1.0 - d5;
            n = 3;
        }
        if (!this.worldObj.isBlockFullCube(blockPos.north()) && d6 < d7) {
            d7 = d6;
            n = 4;
        }
        if (!this.worldObj.isBlockFullCube(blockPos.south()) && 1.0 - d6 < d7) {
            d7 = 1.0 - d6;
            n = 5;
        }
        float f = this.rand.nextFloat() * 0.2f + 0.1f;
        switch (n) {
            case 0: {
                this.motionX = -f;
                break;
            }
            case 1: {
                this.motionX = f;
                break;
            }
            case 3: {
                this.motionY = f;
                break;
            }
            case 4: {
                this.motionZ = -f;
                break;
            }
            case 5: {
                this.motionZ = f;
            }
        }
        return true;
    }

    public int getMaxFallHeight() {
        return 3;
    }

    public void playSound(String string, float f, float f2) {
        if (!this.isSilent()) {
            this.worldObj.playSoundAtEntity(this, string, f, f2);
        }
    }

    public NBTTagList newFloatNBTList(float ... fArray) {
        NBTTagList nBTTagList = new NBTTagList();
        for (float f : fArray) {
            nBTTagList.appendTag(new NBTTagFloat(f));
        }
        return nBTTagList;
    }

    public boolean isInvisible() {
        return this.getFlag(5);
    }

    public void setEating(boolean bl) {
        this.setFlag(4, bl);
    }

    public boolean equals(Object object) {
        return object instanceof Entity && ((Entity)object).entityId == this.entityId;
    }

    public int getBrightnessForRender(float f) {
        BlockPos blockPos = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
        return this.worldObj.isBlockLoaded(blockPos) ? this.worldObj.getCombinedLight(blockPos, 0) : 0;
    }

    public EnumFacing getHorizontalFacing() {
        return EnumFacing.getHorizontal(MathHelper.floor_double((double)(this.rotationYaw * 4.0f / 360.0f) + 0.5) & 3);
    }

    public void setPositionAndRotation(double d, double d2, double d3, float f, float f2) {
        this.prevPosX = this.posX = d;
        this.prevPosY = this.posY = d2;
        this.prevPosZ = this.posZ = d3;
        this.prevRotationYaw = this.rotationYaw = f;
        this.prevRotationPitch = this.rotationPitch = f2;
        double d4 = this.prevRotationYaw - f;
        if (d4 < -180.0) {
            this.prevRotationYaw += 360.0f;
        }
        if (d4 >= 180.0) {
            this.prevRotationYaw -= 360.0f;
        }
        this.setPosition(this.posX, this.posY, this.posZ);
        this.setRotation(f, f2);
    }

    public void writeToNBT(NBTTagCompound nBTTagCompound) {
        try {
            NBTTagCompound nBTTagCompound2;
            nBTTagCompound.setTag("Pos", this.newDoubleNBTList(this.posX, this.posY, this.posZ));
            nBTTagCompound.setTag("Motion", this.newDoubleNBTList(this.motionX, this.motionY, this.motionZ));
            nBTTagCompound.setTag("Rotation", this.newFloatNBTList(this.rotationYaw, this.rotationPitch));
            nBTTagCompound.setFloat("FallDistance", this.fallDistance);
            nBTTagCompound.setShort("Fire", (short)this.fire);
            nBTTagCompound.setShort("Air", (short)this.getAir());
            nBTTagCompound.setBoolean("OnGround", this.onGround);
            nBTTagCompound.setInteger("Dimension", this.dimension);
            nBTTagCompound.setBoolean("Invulnerable", this.invulnerable);
            nBTTagCompound.setInteger("PortalCooldown", this.timeUntilPortal);
            nBTTagCompound.setLong("UUIDMost", this.getUUID().getMostSignificantBits());
            nBTTagCompound.setLong("UUIDLeast", this.getUUID().getLeastSignificantBits());
            if (this.getCustomNameTag() != null && this.getCustomNameTag().length() > 0) {
                nBTTagCompound.setString("CustomName", this.getCustomNameTag());
                nBTTagCompound.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
            }
            this.cmdResultStats.writeStatsToNBT(nBTTagCompound);
            if (this.isSilent()) {
                nBTTagCompound.setBoolean("Silent", this.isSilent());
            }
            this.writeEntityToNBT(nBTTagCompound);
            if (this.ridingEntity != null && this.ridingEntity.writeMountToNBT(nBTTagCompound2 = new NBTTagCompound())) {
                nBTTagCompound.setTag("Riding", nBTTagCompound2);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Saving entity NBT");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Entity being saved");
            this.addEntityCrashInfo(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    public void setAlwaysRenderNameTag(boolean bl) {
        this.dataWatcher.updateObject(3, (byte)(bl ? 1 : 0));
    }

    public float distanceTo(TileEntity tileEntity) {
        BlockPos pos = tileEntity.getPos();
        double d = this.posX - (double)pos.getX() + 0.5;
        double d2 = this.posY - (double)pos.getY() + 0.5;
        double d3 = this.posZ - (double)pos.getZ() + 0.5;
        return (float)Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }

    public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean bl) {
        this.setPosition(d, d2, d3);
        this.setRotation(f, f2);
        List<AxisAlignedBB> list = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().contract(0.03125, 0.0, 0.03125));
        if (!list.isEmpty()) {
            double d4 = 0.0;
            for (AxisAlignedBB axisAlignedBB : list) {
                if (!(axisAlignedBB.maxY > d4)) continue;
                d4 = axisAlignedBB.maxY;
            }
            this.setPosition(d, d2 += d4 - this.getEntityBoundingBox().minY, d3);
        }
    }

    public void clientUpdateEntityNBT(NBTTagCompound nBTTagCompound) {
    }

    public int getMaxInPortalTime() {
        return 0;
    }

    public Vec3d getLookVec() {
        return null;
    }

    public Vec3d getLook(float f) {
        return this.getVectorForRotation(this.rotationPitch, this.rotationYaw);
    }

    public void spawnRunningParticles() {
        if (this.isSprinting() && !this.isInWater()) {
            this.createRunningParticles();
        }
    }

    public void setAngles(float f, float f2) {
        float f3 = this.rotationPitch;
        float f4 = this.rotationYaw;
        Camera camera = (Camera)Modules.CAMERA.getModule();
        if (camera == null || !camera.isEnabled() || !camera.isEnabled3() || ((Boolean)camera.getRotateCamera().getValue()).booleanValue()) {
            this.rotationYaw = (float)((double)this.rotationYaw + (double)f * 0.15);
            this.rotationPitch = (float)((double)this.rotationPitch - (double)f2 * 0.15);
            this.rotationPitch = MathHelper.clamp_float(this.rotationPitch, -90.0f, 90.0f);
            this.prevRotationPitch += this.rotationPitch - f3;
            this.prevRotationYaw += this.rotationYaw - f4;
            this.freeLookYaw = this.rotationYaw;
            this.freeLookPitch = this.rotationPitch;
        }
        this.freeLookPitch = (float)((double)this.freeLookPitch - (double)f2 * 0.15);
        this.freeLookPitch = MathHelper.clamp_float(this.freeLookPitch, -90.0f, 90.0f);
        this.freeLookYaw = (float)((double)this.freeLookYaw + (double)f * 0.15);
    }

    public void setOutsideBorder(boolean bl) {
        this.isOutsideBorder = bl;
    }

    public boolean canTriggerWalking() {
        return true;
    }

    public String getSwimSound() {
        return "game.neutral.swim";
    }

    public void setFlag(int n, boolean bl) {
        byte by = this.dataWatcher.getWatchableObjectByte(0);
        if (bl) {
            this.dataWatcher.updateObject(0, (byte)(by | 1 << n));
        } else {
            this.dataWatcher.updateObject(0, (byte)(by & ~(1 << n)));
        }
    }

    public float getCollisionBorderSize() {
        HitBox hitBox = (HitBox)Modules.HITBOX.getModule();
        if (hitBox.isEnabled() && !(this instanceof EntityArmorStand)) {
            return ((Float)hitBox.getSize().getValue()).floatValue();
        }
        return 0.1f;
    }

    public UUID getUUID() {
        return this.getUniqueID();
    }

    public String getSplashSound() {
        return "game.neutral.swim.splash";
    }

    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        try {
            NBTTagList nBTTagList = nBTTagCompound.getTagList("Pos", 6);
            NBTTagList nBTTagList2 = nBTTagCompound.getTagList("Motion", 6);
            NBTTagList nBTTagList3 = nBTTagCompound.getTagList("Rotation", 5);
            this.motionX = nBTTagList2.getDoubleAt(0);
            this.motionY = nBTTagList2.getDoubleAt(1);
            this.motionZ = nBTTagList2.getDoubleAt(2);
            if (Math.abs(this.motionX) > 10.0) {
                this.motionX = 0.0;
            }
            if (Math.abs(this.motionY) > 10.0) {
                this.motionY = 0.0;
            }
            if (Math.abs(this.motionZ) > 10.0) {
                this.motionZ = 0.0;
            }
            this.lastTickPosX = this.posX = nBTTagList.getDoubleAt(0);
            this.prevPosX = this.posX;
            this.lastTickPosY = this.posY = nBTTagList.getDoubleAt(1);
            this.prevPosY = this.posY;
            this.lastTickPosZ = this.posZ = nBTTagList.getDoubleAt(2);
            this.prevPosZ = this.posZ;
            this.prevRotationYaw = this.rotationYaw = nBTTagList3.getFloatAt(0);
            this.prevRotationPitch = this.rotationPitch = nBTTagList3.getFloatAt(1);
            this.setRotationYawHead(this.rotationYaw);
            this.setRenderYawOffset(this.rotationYaw);
            this.fallDistance = nBTTagCompound.getFloat("FallDistance");
            this.fire = nBTTagCompound.getShort("Fire");
            this.setAir(nBTTagCompound.getShort("Air"));
            this.onGround = nBTTagCompound.getBoolean("OnGround");
            this.dimension = nBTTagCompound.getInteger("Dimension");
            this.invulnerable = nBTTagCompound.getBoolean("Invulnerable");
            this.timeUntilPortal = nBTTagCompound.getInteger("PortalCooldown");
            if (nBTTagCompound.hasKey("UUIDMost", 4) && nBTTagCompound.hasKey("UUIDLeast", 4)) {
                this.setEntityUniqueID(new UUID(nBTTagCompound.getLong("UUIDMost"), nBTTagCompound.getLong("UUIDLeast")));
            } else if (nBTTagCompound.hasKey("UUID", 8)) {
                this.setEntityUniqueID(UUID.fromString(nBTTagCompound.getString("UUID")));
            }
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
            if (nBTTagCompound.hasKey("CustomName", 8) && nBTTagCompound.getString("CustomName").length() > 0) {
                this.setCustomNameTag(nBTTagCompound.getString("CustomName"));
            }
            this.setAlwaysRenderNameTag(nBTTagCompound.getBoolean("CustomNameVisible"));
            this.cmdResultStats.readStatsFromNBT(nBTTagCompound);
            this.setSilent(nBTTagCompound.getBoolean("Silent"));
            this.readEntityFromNBT(nBTTagCompound);
            if (this.shouldSetPosAfterLoading()) {
                this.setPosition(this.posX, this.posY, this.posZ);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Loading entity NBT");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Entity being loaded");
            this.addEntityCrashInfo(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    public double horizontalDistanceTo(BlockPos blockPos) {
        double d = this.posX - (double)blockPos.getX();
        double d2 = this.posZ - (double)blockPos.getZ();
        return (float)Math.sqrt(d * d + d2 * d2);
    }

    public boolean isSilent() {
        return this.dataWatcher.getWatchableObjectByte(4) == 1;
    }

    public double getHorizontalMovement() {
        return Math.hypot(this.posX - this.prevPosX, this.posZ - this.prevPosZ);
    }

    public void onKillCommand() {
        this.setDead();
    }

    public void applyEnchantments(EntityLivingBase entityLivingBase, Entity entity) {
        if (entity instanceof EntityLivingBase) {
            EnchantmentHelper.applyThornEnchantments((EntityLivingBase)entity, entityLivingBase);
        }
        EnchantmentHelper.applyArthropodEnchantments(entityLivingBase, entity);
    }

    public void onDataWatcherUpdate(int n) {
    }

    public double horizontalDistanceTo(double d, double d2) {
        double d3 = this.posX - d;
        double d4 = this.posZ - d2;
        return (float)Math.sqrt(d3 * d3 + d4 * d4);
    }

    public void preparePlayerToSpawn() {
        if (this.worldObj != null) {
            while (this.posY > 0.0 && this.posY < 256.0) {
                this.setPosition(this.posX, this.posY, this.posZ);
                if (this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) break;
                this.posY += 1.0;
            }
            this.motionZ = 0.0;
            this.motionY = 0.0;
            this.motionX = 0.0;
            this.rotationPitch = 0.0f;
        }
    }

    public double horizontalDistanceTo(Entity entity) {
        double d = Math.abs(entity.posX - this.posX);
        double d2 = Math.abs(entity.posZ - this.posZ);
        return Math.sqrt(d * d + d2 * d2);
    }
}

