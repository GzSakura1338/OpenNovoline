/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.entity;

import wtf.novoline.event.PushOutOfBlocksEvent;
import wtf.novoline.event.SprintStateEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.OpenContainerEvent;
import wtf.novoline.event.CancellableEvent;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.event.EventBus;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecartRiding;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.potion.Potion;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.event.SlowdownEvent;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.combat.Criticals;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.misc.GuiMove;
import wtf.novoline.platform.ViaMCP;

public class EntityPlayerSP
extends AbstractClientPlayer {
    public float timeInPortal;
    private double lastReportedPosY;
    public float prevRenderArmPitch;
    private double lastReportedPosX;
    private String[] commandPrefixes = new String[]{".dt", ".kick", ".msg", ".binding", ".dm", ".conf", ".bind", ".friend", ".reply", ".tar", ".vc", ".users", ".panic", ".name", ".status", ".binds", ".waypoint", ".hide", ".configs", ".sults", ".configuration", ".ping", ".killsults", ".setbind", ".modulerename", ".waypoints", ".wp", ".irc", ".b", ".c", ".cfg", ".f", ".h", ".ks", ".i", ".toggle", ".configure", ".vclip", ".message", ".m", ".target", ".p", ".hide", ".r", ".names", ".t", ".rename", ".chat", ".keybind", ".Online", ".config", ".tp", ".teleport", ".fb", ".findbounty", ".ign", ".font", ".spec", ".spectate", ".script", ".s", ".online", ".onlinelist", ".report", ".wdr", ".claim", ".r", ".reg", ".register"};
    private int intValue4 = 1;
    public boolean serverSneakState;
    private MovementInput movementInput;
    public int sprintToggleTimer;
    private float horseJumpPower;
    private int horseJumpPowerCounter;
    public float lastReportedPitch;
    public int velocityTicks;
    private String clientBrand;
    private boolean hasValidHealth;
    public float prevRenderArmYaw;
    public int positionUpdateTicks;
    public float lastReportedYaw;
    public float renderArmYaw;
    private double lastReportedPosZ;
    public Minecraft mc;
    public float renderArmPitch;
    private final StatFileWriter statWriter;
    public final NetHandlerPlayClient sendQueue;
    private int sprintingTicksLeft;
    public float prevTimeInPortal;
    public boolean serverSprintState;

    public void shiftClickSlot(int n) {
        this.mc.playerController.handleNumber2(this.inventoryContainer.windowId, n, 0, 1, this);
    }

    @Override
    public void displayGUIBook(ItemStack itemStack) {
        Item item = itemStack.getItem();
        if (item == Items.writable_book) {
            this.mc.displayGuiScreen(new GuiScreenBook(this, itemStack, true));
        }
    }

    public int findHotbarSlot(Item item) {
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || itemStack.getItem() != item) continue;
            return i;
        }
        return -1;
    }

    public double getBlocksPerSecond() {
        return this.getHorizontalMovement() * 20.0;
    }

    public boolean isCurrentViewEntity() {
        return this.mc.getRenderViewEntity() == this;
    }

    public void handleChatInput(String string) {
        for (String string2 : this.commandPrefixes) {
            if (!string.toLowerCase().startsWith(string2)) continue;
            String[] stringArray = string.split(" ");
            String string3 = stringArray[0].toLowerCase() + string.replace(stringArray[0], "");
            this.mc.getNovoline().getCommandHandler().executeCommand(this, string3);
            return;
        }
        this.sendQueue.addToSendQueue(new C01PacketChatMessage(string));
    }

    @Override
    public void joinEntityItemWithWorld(EntityItem entityItem) {
    }

    public boolean checkMotionUpdateEvent2(MotionUpdateEvent baseSub24) {
        double d = baseSub24.getYaw() - this.lastReportedYaw;
        double d2 = baseSub24.getPitch() - this.lastReportedPitch;
        return d != 0.0 || d2 != 0.0;
    }

    public void closeWindowAndDisplay(GuiScreen guiScreen, int n) {
        this.sendQueue.addToSendQueueUnregistered(new C0DPacketCloseWindow(n));
        this.setGuiScreen(guiScreen);
    }

    public int countItem(Item item) {
        int n = 0;
        for (Slot slot : this.inventoryContainer.inventorySlots) {
            if (!slot.getHasStack() || !slot.checkItem(item)) continue;
            n += slot.getStack().stackSize;
        }
        return n;
    }

    public int countItem(Item item, int n) {
        int n2 = 0;
        for (Slot slot : this.inventoryContainer.inventorySlots) {
            if (!slot.getHasStack() || !slot.checkItem(item) || slot.getStack().getMetadata() != n) continue;
            n2 += slot.getStack().stackSize;
        }
        return n2;
    }

    public int findSlot(Item item) {
        for (int i = 0; i < this.inventoryContainer.inventorySlots.size(); ++i) {
            Slot slot = this.inventoryContainer.inventorySlots.get(i);
            if (!slot.getHasStack() || !slot.checkItem(item)) continue;
            return i + 1;
        }
        return -1;
    }

    public double getBaseMoveSpeed(boolean bl, double d) {
        double d2 = this.getBaseMoveSpeed(bl);
        if (this.isPotionActive(Potion.moveSpeed)) {
            int n = this.calculateNumber(Potion.moveSpeed) - this.calculateNumber(Potion.moveSlowdown);
            d2 *= 1.0 + d * (double)n;
        }
        return d2;
    }

    public boolean isMovementKeyDown() {
        GameSettings gameSettings = this.mc.gameSettings;
        KeyBinding keyBinding = gameSettings.keyBindForward;
        KeyBinding keyBinding2 = gameSettings.keyBindBack;
        KeyBinding keyBinding3 = gameSettings.keyBindLeft;
        KeyBinding keyBinding4 = gameSettings.keyBindRight;
        return Keyboard.isKeyDown(keyBinding.getKeyCode()) || Keyboard.isKeyDown(keyBinding2.getKeyCode()) || Keyboard.isKeyDown(keyBinding3.getKeyCode()) || Keyboard.isKeyDown(keyBinding4.getKeyCode());
    }

    @Override
    public void displayGui(IInteractionObject iInteractionObject) {
        String guiID = iInteractionObject.getGuiID();
        if ("minecraft:crafting_table".equals(guiID)) {
            this.mc.displayGuiScreen(new GuiCrafting(this.inventory, this.worldObj));
        } else if ("minecraft:enchanting_table".equals(guiID)) {
            this.mc.displayGuiScreen(new GuiEnchantment(this.inventory, this.worldObj, iInteractionObject));
        } else if ("minecraft:anvil".equals(guiID)) {
            this.mc.displayGuiScreen(new GuiRepair(this.inventory, this.worldObj));
        }
    }

    public float getMoveYaw(float f) {
        float f2 = MathHelper.wrapAngleTo180_float(this.mc.thePlayer.rotationYaw);
        MovementInput movementInput = this.mc.thePlayer.getMovementInput();
        float f3 = movementInput.getAmount2();
        float f4 = movementInput.getAmount();
        if (f4 != 0.0f) {
            if (f3 < 0.0f) {
                f2 += f4 < 0.0f ? 135.0f : 45.0f;
            } else if (f3 > 0.0f) {
                f2 -= f4 < 0.0f ? 135.0f : 45.0f;
            } else if (f3 == 0.0f && f4 < 0.0f) {
                f2 -= 180.0f;
            }
        } else if (f3 < 0.0f) {
            f2 += 90.0f;
        } else if (f3 > 0.0f) {
            f2 -= 90.0f;
        }
        return MathHelper.wrapAngleTo180_float(f2 + f);
    }

    public void onUpdateWalkingPlayer() {
        boolean bl;
        SprintStateEvent baseSub22 = new SprintStateEvent();
        EventBus.post(baseSub22);
        if (!baseSub22.isCancelled() && (bl = this.isSprinting()) != this.serverSneakState) {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, bl ? C0BPacketEntityAction.Action.START_SPRINTING : C0BPacketEntityAction.Action.STOP_SPRINTING));
            this.serverSneakState = bl;
        }
        if ((bl = this.isSneaking()) != this.serverSprintState) {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, bl ? C0BPacketEntityAction.Action.START_SNEAKING : C0BPacketEntityAction.Action.STOP_SNEAKING));
            this.serverSprintState = bl;
        }
        if (this.isCurrentViewEntity()) {
            boolean bl2;
            MotionUpdateEvent baseSub24 = new MotionUpdateEvent(this, this.posX, this.getEntityBoundingBox().minY, this.posZ, this.rotationYaw, this.rotationPitch, this.onGround, EventState.PRE);
            EventBus.post(baseSub24);
            if (baseSub24.isCancelled()) {
                EventBus.post(new MotionUpdateEvent(this, EventState.POST));
                return;
            }
            double d = baseSub24.getX() - this.lastReportedPosX;
            double d2 = baseSub24.getY() - this.lastReportedPosY;
            double d3 = baseSub24.getZ() - this.lastReportedPosZ;
            double d4 = baseSub24.getYaw() - this.lastReportedYaw;
            double d5 = baseSub24.getPitch() - this.lastReportedPitch;
            Criticals criticals = (Criticals)Modules.CRITICALS.getModule();
            boolean bl3 = criticals.isEnabled3() && (criticals.getMode().checkText2("Edit") || criticals.getMode().checkText2("Hypixel"));
            boolean bl4 = d * d + d2 * d2 + d3 * d3 > 9.0E-4 || this.positionUpdateTicks >= 20 || bl3;
            boolean bl5 = bl2 = d4 != 0.0 || d5 != 0.0;
            if (this.ridingEntity == null && Display.getTitle().endsWith("\u0000\n")) {
                if (bl4 && bl2) {
                    this.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(baseSub24.getX(), baseSub24.getY(), baseSub24.getZ(), baseSub24.getYaw(), baseSub24.getPitch(), baseSub24.isOnGround()));
                } else if (bl4) {
                    this.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(baseSub24.getX(), baseSub24.getY(), baseSub24.getZ(), baseSub24.isOnGround()));
                } else if (bl2) {
                    this.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(baseSub24.getYaw(), baseSub24.getPitch(), baseSub24.isOnGround()));
                } else if (ViaMCP.getViaMCP().getVersion() <= 47) {
                    this.sendQueue.addToSendQueue(new C03PacketPlayer(baseSub24.isOnGround()));
                }
            } else {
                this.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(this.motionX, -999.0, this.motionZ, baseSub24.getYaw(), baseSub24.getPitch(), baseSub24.isOnGround()));
                bl4 = false;
            }
            ++this.positionUpdateTicks;
            if (bl4) {
                this.lastReportedPosX = baseSub24.getX();
                this.lastReportedPosY = baseSub24.getY();
                this.lastReportedPosZ = baseSub24.getZ();
                this.positionUpdateTicks = 0;
            }
            if (bl2) {
                this.lastReportedYaw = baseSub24.getYaw();
                this.lastReportedPitch = baseSub24.getPitch();
            }
            EventBus.post(new MotionUpdateEvent(this, EventState.POST));
        }
    }

    @Override
    public boolean pushOutOfBlocks(double d, double d2, double d3) {
        PushOutOfBlocksEvent baseSub17 = new PushOutOfBlocksEvent();
        EventBus.post(baseSub17);
        if (!this.noClip && !baseSub17.isCancelled()) {
            BlockPos blockPos = new BlockPos(d, d2, d3);
            double d4 = d - (double)blockPos.getX();
            double d5 = d3 - (double)blockPos.getZ();
            if (!this.isOpenBlockSpace(blockPos)) {
                int n = -1;
                double d6 = 9999.0;
                if (this.isOpenBlockSpace(blockPos.west()) && d4 < d6) {
                    d6 = d4;
                    n = 0;
                }
                if (this.isOpenBlockSpace(blockPos.east()) && 1.0 - d4 < d6) {
                    d6 = 1.0 - d4;
                    n = 1;
                }
                if (this.isOpenBlockSpace(blockPos.north()) && d5 < d6) {
                    d6 = d5;
                    n = 4;
                }
                if (this.isOpenBlockSpace(blockPos.south()) && 1.0 - d5 < d6) {
                    n = 5;
                }
                double d7 = 0.1f;
                if (n == 0) {
                    this.motionX = -d7;
                }
                if (n == 1) {
                    this.motionX = d7;
                }
                if (n == 4) {
                    this.motionZ = -d7;
                }
                if (n == 5) {
                    this.motionZ = d7;
                }
            }
        }
        return false;
    }

    public void setRotationYaw(float f) {
        this.rotationYaw = f;
    }

    @Override
    public void onLivingUpdate() {
        CancellableEvent marker19Impl5;
        if (this.sprintingTicksLeft > 0) {
            --this.sprintingTicksLeft;
            if (this.sprintingTicksLeft == 0) {
                this.setSprinting(false);
            }
        }
        if (this.sprintToggleTimer > 0) {
            --this.sprintToggleTimer;
        }
        this.prevTimeInPortal = this.timeInPortal;
        if (this.inPortal) {
            if (this.mc.currentScreen != null && !this.mc.currentScreen.doesGuiPauseGame()) {
                this.mc.displayGuiScreen(null);
            }
            if (this.timeInPortal == 0.0f) {
                this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("portal.trigger"), this.rand.nextFloat() * 0.4f + 0.8f));
            }
            this.timeInPortal += 0.0125f;
            if (this.timeInPortal >= 1.0f) {
                this.timeInPortal = 1.0f;
            }
            this.inPortal = false;
        } else if (this.isPotionActive(Potion.confusion) && this.getActivePotionEffect(Potion.confusion).getDuration() > 60) {
            this.timeInPortal += 0.006666667f;
            if (this.timeInPortal > 1.0f) {
                this.timeInPortal = 1.0f;
            }
        } else {
            if (this.timeInPortal > 0.0f) {
                this.timeInPortal -= 0.05f;
            }
            if (this.timeInPortal < 0.0f) {
                this.timeInPortal = 0.0f;
            }
        }
        if (this.timeUntilPortal > 0) {
            --this.timeUntilPortal;
        }
        boolean bl = this.getMovementInput().isEnabled();
        boolean bl2 = this.getMovementInput().isEnabled2();
        boolean bl3 = this.getMovementInput().getAmount() >= 0.8f;
        GuiMove guiMove = (GuiMove)Modules.GUIMOVE.getModule();
        if (guiMove.isEnabled() && !(this.mc.currentScreen instanceof GuiChat)) {
            guiMove.run();
        } else {
            this.getMovementInput().updatePlayerMoveState();
        }
        if (this.checkKillAura((KillAura)Modules.KILLAURA.getModule()) && !this.isRiding()) {
            marker19Impl5 = new SlowdownEvent();
            EventBus.post(marker19Impl5);
            if (!marker19Impl5.isCancelled()) {
                this.getMovementInput().setAmount(this.getMovementInput().getAmount2() * 0.2f);
                this.getMovementInput().setAmount2(this.getMovementInput().getAmount() * 0.2f);
                this.sprintToggleTimer = 0;
            } else if (!this.mc.getNovoline().getModuleManager().isAnyEnabled(Modules.SPRINT) && this.isSprinting()) {
                this.setSprinting(false);
            }
        }
        this.pushOutOfBlocks(this.posX - (double)this.width * 0.35, this.getEntityBoundingBox().minY + 0.5, this.posZ + (double)this.width * 0.35);
        this.pushOutOfBlocks(this.posX - (double)this.width * 0.35, this.getEntityBoundingBox().minY + 0.5, this.posZ - (double)this.width * 0.35);
        this.pushOutOfBlocks(this.posX + (double)this.width * 0.35, this.getEntityBoundingBox().minY + 0.5, this.posZ - (double)this.width * 0.35);
        this.pushOutOfBlocks(this.posX + (double)this.width * 0.35, this.getEntityBoundingBox().minY + 0.5, this.posZ + (double)this.width * 0.35);
        marker19Impl5 = new SprintStateEvent();
        EventBus.post(marker19Impl5);
        if (!marker19Impl5.isCancelled()) {
            boolean bl4;
            boolean bl5 = bl4 = (float)this.getFoodStats().getFoodLevel() > 6.0f || this.capabilities.isAllowFlying();
            if (this.onGround && !bl2 && !bl3 && this.getMovementInput().getAmount() >= 0.8f && !this.isSprinting() && bl4 && !this.isUsingItem() && !this.isPotionActive(Potion.blindness)) {
                if (this.sprintToggleTimer <= 0 && !this.mc.gameSettings.keyBindSprint.isKeyDown()) {
                    this.sprintToggleTimer = 7;
                } else {
                    this.setSprinting(true);
                }
            }
            if (!this.isSprinting() && this.getMovementInput().getAmount() >= 0.8f && bl4 && !this.isUsingItem() && !this.isPotionActive(Potion.blindness) && this.mc.gameSettings.keyBindSprint.isKeyDown()) {
                this.setSprinting(true);
            }
            if (this.isSprinting() && (this.getMovementInput().getAmount() < 0.8f || this.isCollidedHorizontally || !bl4)) {
                this.setSprinting(false);
            }
        }
        if (this.capabilities.isAllowFlying()) {
            if (this.mc.playerController.isSpectatorMode()) {
                if (!this.capabilities.isFlying()) {
                    this.capabilities.setIsFlying(true);
                    this.sendPlayerAbilities();
                }
            } else if (!bl && this.getMovementInput().isEnabled()) {
                if (this.flyToggleTimer == 0) {
                    this.flyToggleTimer = 7;
                } else {
                    this.capabilities.setIsFlying(!this.capabilities.isFlying());
                    this.sendPlayerAbilities();
                    this.flyToggleTimer = 0;
                }
            }
        }
        if (this.capabilities.isFlying() && this.isCurrentViewEntity()) {
            if (this.getMovementInput().isEnabled2()) {
                this.motionY -= (double)(this.capabilities.getFlySpeed() * 3.0f);
            }
            if (this.getMovementInput().isEnabled()) {
                this.motionY += (double)(this.capabilities.getFlySpeed() * 3.0f);
            }
        }
        if (this.isRidingHorse()) {
            if (this.horseJumpPowerCounter < 0) {
                ++this.horseJumpPowerCounter;
                if (this.horseJumpPowerCounter == 0) {
                    this.horseJumpPower = 0.0f;
                }
            }
            if (bl && !this.getMovementInput().isEnabled()) {
                this.horseJumpPowerCounter = -10;
                this.sendHorseJump();
            } else if (!bl && this.getMovementInput().isEnabled()) {
                this.horseJumpPowerCounter = 0;
                this.horseJumpPower = 0.0f;
            } else if (bl) {
                ++this.horseJumpPowerCounter;
                this.horseJumpPower = this.horseJumpPowerCounter < 10 ? (float)this.horseJumpPowerCounter * 0.1f : 0.8f + 2.0f / (float)(this.horseJumpPowerCounter - 9) * 0.1f;
            }
        } else {
            this.horseJumpPower = 0.0f;
        }
        super.onLivingUpdate();
        if (this.onGround && this.capabilities.isFlying() && !this.mc.playerController.isSpectatorMode()) {
            this.capabilities.setIsFlying(false);
            this.sendPlayerAbilities();
        }
    }

    public void setPlayerSPHealth(float f) {
        if (this.hasValidHealth) {
            float f2 = this.getHealth() - f;
            if (f2 <= 0.0f) {
                this.setHealth(f);
                if (f2 < 0.0f) {
                    this.hurtResistantTime = this.maxHurtResistantTime / 2;
                }
            } else {
                this.lastDamage = f2;
                this.setHealth(this.getHealth());
                this.hurtResistantTime = this.maxHurtResistantTime;
                this.damageEntity(DamageSource.generic, f2);
                this.maxHurtTime = 10;
                this.hurtTime = 10;
            }
        } else {
            this.setHealth(f);
            this.hasValidHealth = true;
        }
    }

    @Override
    public void sendPlayerAbilities() {
        this.sendQueue.addToSendQueue(new C13PacketPlayerAbilities(this.capabilities));
    }

    @Override
    public void openEditSign(TileEntitySign tileEntitySign) {
        this.mc.displayGuiScreen(new GuiEditSign(tileEntitySign));
    }

    public void setXPStats(float f, int n, int n2) {
        this.experience = f;
        this.experienceTotal = n;
        this.experienceLevel = n2;
    }

    public boolean isInLiquid() {
        double d = this.posY + 0.01;
        for (int i = MathHelper.floor_double(this.posX); i < MathHelper.ceiling_double_int(this.posX); ++i) {
            for (int j = MathHelper.floor_double(this.posZ); j < MathHelper.ceiling_double_int(this.posZ); ++j) {
                BlockPos blockPos = new BlockPos(i, (int)d, j);
                if (!(this.mc.theWorld.getBlockState(blockPos).getBlock() instanceof BlockLiquid)) continue;
                return true;
            }
        }
        return false;
    }

    public boolean checkMotionUpdateEvent(MotionUpdateEvent baseSub24) {
        double d;
        double d2;
        double d3 = baseSub24.getX() - this.lastReportedPosX;
        return d3 * d3 + (d2 = baseSub24.getY() - this.lastReportedPosY) * d2 + (d = baseSub24.getZ() - this.lastReportedPosZ) * d > 9.0E-4;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5);
    }

    @Override
    public void closeScreen() {
        this.sendQueue.addToSendQueue(new C0DPacketCloseWindow(this.openContainer.windowId));
        this.closeAllScreens();
    }

    public EntityPlayerSP(Minecraft mc, World world, NetHandlerPlayClient netHandlerPlayClient, StatFileWriter statWriter) {
        super(world, netHandlerPlayClient.getGameProfile());
        this.sendQueue = netHandlerPlayClient;
        this.statWriter = statWriter;
        this.mc = mc;
        this.dimension = 0;
        this.setSprinting(false);
    }

    public StatFileWriter getStatWriter() {
        return this.statWriter;
    }

    public int findBestToolSlot(BlockPos blockPos) {
        Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
        float f = 1.0f;
        int n = -1;
        for (int i = 0; i < this.inventory.mainInventory.length; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getStrVsBlock(block) > f)) continue;
            n = i;
            f = itemStack.getStrVsBlock(block);
        }
        return n;
    }

    @Override
    public void displayVillagerTradeGui(IMerchant iMerchant) {
        this.mc.displayGuiScreen(new GuiMerchant(this.inventory, iMerchant, this.worldObj));
    }

    public void closeWindow(int n) {
        this.sendQueue.addToSendQueue(new C0DPacketCloseWindow(n));
        this.closeAllScreens();
    }

    @Override
    public boolean isServerWorld() {
        return true;
    }

    public void swapWithHotbar(int n, int n2, int n3, boolean bl) {
        if (bl) {
            this.mc.playerController.handleNumber2(n, n2, n3, 2, this);
        } else {
            this.mc.playerController.handleNumber(n, n2, n3, 2, this);
        }
    }

    public int countOccurrences(Item[] itemArray, Item item) {
        int n = 0;
        for (Item item2 : itemArray) {
            if (item2 == null || item2 != item) continue;
            ++n;
        }
        return n;
    }

    public void setMotionAlongMoveYaw(double d) {
        double moveYaw = this.mc.thePlayer.getMoveYaw();
        this.mc.thePlayer.motionX = (double)(-MathHelper.calculateAmount(Math.toRadians(moveYaw))) * d;
        this.mc.thePlayer.motionZ = (double)MathHelper.calculateAmount2(Math.toRadians(moveYaw)) * d;
    }

    public float getMoveYaw() {
        float f = MathHelper.wrapAngleTo180_float(this.mc.thePlayer.rotationYaw);
        MovementInput movementInput = this.mc.thePlayer.getMovementInput();
        float f2 = movementInput.getAmount2();
        float f3 = movementInput.getAmount();
        if (f3 != 0.0f) {
            if (f2 < 0.0f) {
                f += f3 < 0.0f ? 135.0f : 45.0f;
            } else if (f2 > 0.0f) {
                f -= f3 < 0.0f ? 135.0f : 45.0f;
            } else if (f2 == 0.0f && f3 < 0.0f) {
                f -= 180.0f;
            }
        } else if (f2 < 0.0f) {
            f += 90.0f;
        } else if (f2 > 0.0f) {
            f -= 90.0f;
        }
        return MathHelper.wrapAngleTo180_float(f);
    }

    public void printChatMessage(IChatComponent iChatComponent) {
        this.mc.ingameGUI.getChatGUI().printChatMessage(iChatComponent);
    }

    public void swingItemWithoutEvent() {
        super.swingItem();
    }

    public int findBestToolSlot(Block block) {
        float f = 1.0f;
        int n = -1;
        for (int i = 0; i < this.inventory.mainInventory.length; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getStrVsBlock(block) > f)) continue;
            n = i;
            f = itemStack.getStrVsBlock(block);
        }
        return n;
    }

    @Override
    public void displayGUIHorse(EntityHorse entityHorse, IInventory iInventory) {
        this.mc.displayGuiScreen(new GuiScreenHorseInventory(this.inventory, iInventory, entityHorse));
    }

    public int findBowSlot() {
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getItem() instanceof ItemBow)) continue;
            return i;
        }
        return -1;
    }

    public BlockPos findNearbyBlock(Block block) {
        int n = MathHelper.floor_double(this.posX);
        int n2 = MathHelper.floor_double(this.posY);
        int n3 = MathHelper.floor_double(this.posZ);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (int i = n - 5; i <= n + 5; ++i) {
            for (int j = n3 - 5; j <= n3 + 5; ++j) {
                for (int k = n2 - 3; k <= n2 + 3; ++k) {
                    BlockPos blockPos2 = new BlockPos(i, k, j);
                    Block block2 = this.mc.theWorld.getBlockState(blockPos2).getBlock();
                    if (block2 != block) continue;
                    arrayList.add(blockPos2);
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        return arrayList.stream().min(Comparator.comparing(blockPos -> this.mc.thePlayer.distanceTo((BlockPos)blockPos))).get();
    }

    public double getInputDependentSpeed() {
        return this.getMovementInput().isEnabled2() ? 0.02940000465343299 : 0.09799999956493638;
    }

    @Override
    public void heal(float f) {
    }

    public void setClientBrand(String string) {
        this.clientBrand = string;
    }

    public void shiftClick(int n, int n2, boolean bl) {
        if (bl) {
            this.mc.playerController.handleNumber2(n, n2, 0, 1, this);
        } else {
            this.mc.playerController.handleNumber(n, n2, 0, 1, this);
        }
    }

    public boolean hasRotationChanged() {
        return this.rotationYaw - this.lastReportedYaw != 0.0f || this.rotationPitch - this.lastReportedPitch != 0.0f;
    }

    public void setRotationPitch(float f) {
        this.rotationPitch = f;
    }

    @Override
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        this.sprintingTicksLeft = bl ? 600 : 0;
    }

    public int findHotbarBlockSlot() {
        for (int i = 36; i < 45; ++i) {
            Block block;
            ItemStack stack = this.mc.thePlayer.inventoryContainer.getSlot(i).getStack();
            if (stack == null || !(stack.getItem() instanceof ItemBlock) || stack.stackSize <= 0 || !(block = ((ItemBlock)stack.getItem()).getBlock()).isFullBlock() && !(block instanceof BlockGlass) && !(block instanceof BlockStainedGlass)) continue;
            return i - 36;
        }
        return -1;
    }

    public void moveInDirection(double d, double d2, double d3) {
        double[] dArray = this.getDirectionVector(0.0f);
        double d4 = dArray[0];
        double d5 = dArray[1];
        this.moveEntity(d4 * d, d2, d5 * d3);
    }

    public double applySpeedEffect(double d, double d2) {
        if (this.isPotionActive(Potion.moveSpeed)) {
            int n = this.calculateNumber(Potion.moveSpeed) - this.calculateNumber(Potion.moveSlowdown);
            d *= 1.0 + d2 * (double)n;
        }
        return d;
    }

    public MovementInput getMovementInput() {
        return this.movementInput;
    }

    @Override
    public void onEnchantmentCritical(Entity entity) {
        this.mc.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT_MAGIC);
    }

    public double getBaseMoveSpeed(boolean bl) {
        return bl ? 0.28630206268501246 : 0.2202643217126144;
    }

    public double getStrafeBaseSpeed() {
        return 0.09158124432567855;
    }

    public float getSpeedRatio() {
        return (float)(0.099999994 / this.getBaseMoveSpeed(true) * this.getHorizontalMovement());
    }

    @Override
    public void respawnPlayer() {
        this.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
    }

    public void setMotionAlongMoveYawCompensated(double d) {
        this.setMotionAlongMoveYaw(d - 0.1275 - 0.0255 * (double)this.calculateNumber(Potion.moveSpeed));
    }

    @Override
    public void moveEntity(double d, double d2, double d3) {
        PlayerMoveEvent playerMoveEvent = new PlayerMoveEvent(d, d2, d3);
        EventBus.post(playerMoveEvent);
        super.moveEntity(playerMoveEvent.getX(), playerMoveEvent.getY(), playerMoveEvent.getZ());
    }

    @Override
    public void onUpdate() {
        if (this.worldObj.isBlockLoaded(new BlockPos(this.posX, 0.0, this.posZ))) {
            EventBus.post(new UpdateEvent());
            if (this.velocityTicks > 0) {
                --this.velocityTicks;
            }
            if (!this.mc.getNovoline().isNotInitialized()) {
                this.mc.getNovoline().getTaskScheduler().getTasks().stream().filter(uPDATEKindHolder -> uPDATEKindHolder.getTiming() == TaskTiming.UPDATE).forEach(uPDATEKindHolder -> {
                    if (uPDATEKindHolder.isDue()) {
                        uPDATEKindHolder.execute();
                        this.mc.getNovoline().getTaskScheduler().getTasks().remove(uPDATEKindHolder);
                        EventBus.unregister(uPDATEKindHolder);
                    } else {
                        uPDATEKindHolder.tick();
                    }
                });
            }
            super.onUpdate();
            if (this.isRiding()) {
                this.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(this.rotationYaw, this.rotationPitch, this.onGround));
                this.sendQueue.addToSendQueue(new C0CPacketInput(this.moveStrafing, this.moveForward, this.getMovementInput().isEnabled(), this.getMovementInput().isEnabled2()));
            } else {
                this.onUpdateWalkingPlayer();
            }
        }
    }

    public int findBestHotbarToolSlot(BlockPos blockPos) {
        Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
        float f = 1.0f;
        int n = -1;
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getStrVsBlock(block) > f)) continue;
            n = i;
            f = itemStack.getStrVsBlock(block);
        }
        return n;
    }

    public boolean isBlockBelow(double d) {
        return !this.mc.theWorld.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(0.0, -d, 0.0)).isEmpty();
    }

    public int findSlot(Item item, int n) {
        for (int i = 0; i < this.inventoryContainer.inventorySlots.size(); ++i) {
            Slot slot = this.inventoryContainer.inventorySlots.get(i);
            if (!slot.getHasStack() || !slot.checkItem(item) || slot.getStack().getMetadata() != n) continue;
            return i + 1;
        }
        return -1;
    }

    @Override
    public boolean isSneaking() {
        boolean bl = this.getMovementInput() != null && this.getMovementInput().isEnabled2();
        return bl && !this.sleeping;
    }

    @Override
    public void updateEntityActionState() {
        super.updateEntityActionState();
        if (this.isCurrentViewEntity()) {
            this.moveStrafing = this.getMovementInput().getAmount2();
            this.moveForward = this.getMovementInput().getAmount();
            this.isJumping2 = this.getMovementInput().isEnabled();
            this.prevRenderArmYaw = this.renderArmYaw;
            this.prevRenderArmPitch = this.renderArmPitch;
            this.renderArmPitch = (float)((double)this.renderArmPitch + (double)(this.rotationPitch - this.renderArmPitch) * 0.5);
            this.renderArmYaw = (float)((double)this.renderArmYaw + (double)(this.rotationYaw - this.renderArmYaw) * 0.5);
        }
    }

    public void setMotionTowardsYawCompensated(double d, float f) {
        this.setMotionTowardsYaw(d - 0.1275 - 0.0255 * (double)this.calculateNumber(Potion.moveSpeed), f);
    }

    public boolean isRidingHorse() {
        return this.ridingEntity != null && this.ridingEntity instanceof EntityHorse && ((EntityHorse)this.ridingEntity).isHorseSaddled();
    }

    public Block[] getBlocksAtHeadAndFeet() {
        Block block = this.mc.theWorld.getBlockState(new BlockPos(this.mc.thePlayer.posX, this.mc.thePlayer.getEntityBoundingBox().maxY, this.mc.thePlayer.posZ)).getBlock();
        Block block2 = this.mc.theWorld.getBlockState(new BlockPos(this.mc.thePlayer.posX, this.mc.thePlayer.getEntityBoundingBox().minY, this.mc.thePlayer.posZ)).getBlock();
        return new Block[]{block, block2};
    }

    public double[] getDirectionVector(float f) {
        float f2 = this.rotationYaw + f;
        if (this.moveForward < 0.0f) {
            f2 += 180.0f;
        }
        if (this.moveStrafing > 0.0f) {
            f2 -= 90.0f * (this.moveForward < 0.0f ? -0.5f : (this.moveForward > 0.0f ? 0.5f : 1.0f));
        }
        if (this.moveStrafing < 0.0f) {
            f2 += 90.0f * (this.moveForward < 0.0f ? -0.5f : (this.moveForward > 0.0f ? 0.5f : 1.0f));
        }
        float f3 = MathHelper.calculateAmount2((double)(f2 + 90.0f) * Math.PI / 180.0);
        float f4 = MathHelper.calculateAmount((double)(f2 + 90.0f) * Math.PI / 180.0);
        return new double[]{f3, f4};
    }

    public double getSpeedInBps() {
        return this.getHorizontalMovement() * 20.0;
    }

    public double getSpeedWithBonus(double d, int n) {
        double baseWalkSpeed = this.getBaseWalkSpeed();
        if (this.isPotionActive(Potion.moveSpeed)) {
            baseWalkSpeed *= 1.0 + d * (double)n;
        }
        return baseWalkSpeed;
    }

    public double getHorizontalSpeed() {
        return Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
    }

    @Override
    public void playSound(String string, float f, float f2) {
        this.worldObj.playSound(this.posX, this.posY, this.posZ, string, f, f2, false);
    }

    public void multiplyMotion(double d) {
        this.motionX *= d;
        this.motionZ *= d;
    }

    public int countItemById(int n) {
        int n2 = 0;
        for (Slot slot : this.inventoryContainer.inventorySlots) {
            if (!slot.getHasStack() || Item.getIdFromItem(slot.getStack().getItem()) != n) continue;
            n2 += slot.getStack().stackSize;
        }
        return n2;
    }

    public int getNumber4() {
        return this.intValue4;
    }

    @Override
    public void addChatMessage(IChatComponent iChatComponent) {
        this.mc.ingameGUI.getChatGUI().printChatMessage(iChatComponent);
    }

    private boolean isOpenBlockSpace(BlockPos blockPos) {
        return !this.worldObj.getBlockState(blockPos).getBlock().isNormalCube() && !this.worldObj.getBlockState(blockPos.up()).getBlock().isNormalCube();
    }

    public int getEmptyHotbarSlot() {
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack != null) continue;
            return i;
        }
        return -1;
    }

    public BlockPos getNearestBlockPos() {
        int n = MathHelper.floor_double(this.posX);
        int n2 = MathHelper.floor_double(this.posY);
        int n3 = MathHelper.floor_double(this.posZ);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (int i = n - 5; i <= n + 5; ++i) {
            for (int j = n3 - 5; j <= n3 + 5; ++j) {
                for (int k = n2 - 3; k <= n2 + 3; ++k) {
                    BlockPos blockPos2 = new BlockPos(i, k, j);
                    Block block = this.mc.theWorld.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.air || block.getMaterial().isLiquid()) continue;
                    arrayList.add(blockPos2);
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        return arrayList.stream().min(Comparator.comparing(blockPos -> this.mc.thePlayer.distanceTo((BlockPos)blockPos))).get();
    }

    public String getClientBrand() {
        return this.clientBrand;
    }

    public void closeAllScreens() {
        this.inventory.setItemStack(null);
        super.closeScreen();
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void openEditCommandBlock(CommandBlockLogic commandBlockLogic) {
        this.mc.displayGuiScreen(new GuiCommandBlock(commandBlockLogic));
    }

    public void setMotionTowardsYaw(double d, float f) {
        this.mc.thePlayer.motionX = (double)(-MathHelper.calculateAmount(Math.toRadians(f))) * d;
        this.mc.thePlayer.motionZ = (double)MathHelper.calculateAmount2(Math.toRadians(f)) * d;
    }

    public void setMotionTowardsYawRadians(double d, double d2) {
        this.mc.thePlayer.motionX = (double)(-MathHelper.calculateAmount(d2)) * d;
        this.mc.thePlayer.motionZ = (double)MathHelper.calculateAmount2(d2) * d;
    }

    public void dropSlot(int n, int n2, boolean bl) {
        if (bl) {
            this.mc.playerController.handleNumber2(n, n2, 1, 4, this);
        } else {
            this.mc.playerController.handleNumber(n, n2, 1, 4, this);
        }
    }

    public boolean isVanillaGroundOffset(double d) {
        return d % 1.0 == 0.015625 || d % 1.0 == 0.0625 || d % 0.125 == 0.0;
    }

    @Override
    public void swingItem() {
        super.swingItem();
        this.sendQueue.addToSendQueue(new C0APacketAnimation());
    }

    public double getRoundedBlocksPerSecond(int n) {
        return MathHelper.calculateAmount3(this.getHorizontalMovement() * 20.0, n);
    }

    public boolean isInWeb() {
        return this.isInWeb;
    }

    public boolean isMoving() {
        return this.moveForward != 0.0f || this.moveStrafing != 0.0f;
    }

    public int getSwordSlot() {
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getItem() instanceof ItemSword)) continue;
            return i;
        }
        return -1;
    }

    public double getSpeedWithPotionDelta(double d) {
        double baseWalkSpeed = this.getBaseWalkSpeed();
        if (this.isPotionActive(Potion.moveSpeed)) {
            int n = this.calculateNumber(Potion.moveSpeed) - this.calculateNumber(Potion.moveSlowdown);
            baseWalkSpeed *= 1.0 + d * (double)n;
        }
        return baseWalkSpeed;
    }

    public double getPotionAdjustedMoveSpeed(boolean bl) {
        double d = this.getBaseMoveSpeed(bl);
        if (this.isPotionActive(Potion.moveSpeed)) {
            int n = this.calculateNumber(Potion.moveSpeed) - this.calculateNumber(Potion.moveSlowdown);
            d *= 1.0 + 0.2 * (double)n;
        }
        return d;
    }

    public boolean isCollidingWithBlock(Block block) {
        for (int i = MathHelper.floor_double(this.getEntityBoundingBox().minX); i < MathHelper.floor_double(this.getEntityBoundingBox().maxX) + 1; ++i) {
            for (int j = MathHelper.floor_double(this.getEntityBoundingBox().minY); j < MathHelper.floor_double(this.getEntityBoundingBox().maxY) + 1; ++j) {
                for (int k = MathHelper.floor_double(this.getEntityBoundingBox().minZ); k < MathHelper.floor_double(this.getEntityBoundingBox().maxZ) + 1; ++k) {
                    AxisAlignedBB axisAlignedBB;
                    Block block2 = this.mc.theWorld.getBlockState(new BlockPos(i, j, k)).getBlock();
                    if (block2 != block || block2 == null || block2 instanceof BlockAir || (axisAlignedBB = block2.getCollisionBoundingBox(this.mc.theWorld, new BlockPos(i, j, k), this.mc.theWorld.getBlockState(new BlockPos(i, j, k)))) == null || !this.getEntityBoundingBox().intersectsWith(axisAlignedBB)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public String[] getCommandPrefixes() {
        return this.commandPrefixes;
    }

    public void sendHorseInventory() {
        this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction.Action.OPEN_INVENTORY));
    }

    public void sendAbilitiesPacket() {
        if (this != null) {
            this.sendQueue.addToSendQueue(new C13PacketPlayerAbilities(this.capabilities.getFlySpeed(), this.capabilities.getWalkSpeed(), true, true, this.capabilities.isCreativeMode(), this.capabilities.isDisableDamage()));
        }
    }

    @Override
    public void setFakePlayer(boolean bl) {
        C07PacketPlayerDigging.Action action = bl ? C07PacketPlayerDigging.Action.DROP_ALL_ITEMS : C07PacketPlayerDigging.Action.DROP_ITEM;
        this.sendQueue.addToSendQueue(new C07PacketPlayerDigging(action, BlockPos.ORIGIN, EnumFacing.DOWN));
    }

    public float getHorseJumpPower() {
        return this.horseJumpPower;
    }

    @Override
    public void displayGUIChest(IInventory iInventory) {
        String string;
        String string2 = string = iInventory instanceof IInteractionObject ? ((IInteractionObject)((Object)iInventory)).getGuiID() : "minecraft:container";
        if (string.equals("minecraft:chest")) {
            this.mc.displayGuiScreen(new GuiChest(this.inventory, iInventory));
        } else if (string.equals("minecraft:hopper")) {
            this.mc.displayGuiScreen(new GuiHopper(this.inventory, iInventory));
        } else if (string.equals("minecraft:furnace")) {
            this.mc.displayGuiScreen(new GuiFurnace(this.inventory, iInventory));
        } else if (string.equals("minecraft:brewing_stand")) {
            this.mc.displayGuiScreen(new GuiBrewingStand(this.inventory, iInventory));
        } else if (string.equals("minecraft:beacon")) {
            this.mc.displayGuiScreen(new GuiBeacon(this.inventory, iInventory));
        } else if (!string.equals("minecraft:dispenser") && !string.equals("minecraft:dropper")) {
            this.mc.displayGuiScreen(new GuiChest(this.inventory, iInventory));
        } else {
            this.mc.displayGuiScreen(new GuiDispenser(this.inventory, iInventory));
        }
        EventBus.post(new OpenContainerEvent(string));
    }

    public void selectBestToolFor(BlockPos blockPos) {
        Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
        float f = 1.0f;
        int n = -1;
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack == null || !(itemStack.getStrVsBlock(block) > f)) continue;
            n = i;
            f = itemStack.getStrVsBlock(block);
        }
        if (n != -1 && this.mc.thePlayer.inventory.getStackInSlot(this.inventory.currentItem) != this.inventory.getStackInSlot(n)) {
            this.inventory.currentItem = n;
        }
    }

    public double addJumpBoost(double d) {
        return d + 0.1 * (double)this.calculateNumber(Potion.jump);
    }

    public boolean isCollidingWithAnyBlock() {
        for (int i = MathHelper.floor_double(this.getEntityBoundingBox().minX); i < MathHelper.floor_double(this.getEntityBoundingBox().maxX) + 1; ++i) {
            for (int j = MathHelper.floor_double(this.getEntityBoundingBox().minY); j < MathHelper.floor_double(this.getEntityBoundingBox().maxY) + 1; ++j) {
                for (int k = MathHelper.floor_double(this.getEntityBoundingBox().minZ); k < MathHelper.floor_double(this.getEntityBoundingBox().maxZ) + 1; ++k) {
                    AxisAlignedBB axisAlignedBB;
                    Block block = this.mc.theWorld.getBlockState(new BlockPos(i, j, k)).getBlock();
                    if (block == null || block instanceof BlockAir || (axisAlignedBB = block.getCollisionBoundingBox(this.mc.theWorld, new BlockPos(i, j, k), this.mc.theWorld.getBlockState(new BlockPos(i, j, k)))) == null || !this.getEntityBoundingBox().intersectsWith(axisAlignedBB)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public Slot getSlotFromPlayerContainer(int n) {
        return this.inventoryContainer.getSlot(n);
    }

    public void swap(int n, int n2) {
        this.mc.playerController.handleNumber2(this.inventoryContainer.windowId, n, n2, 2, this);
    }

    public double getPotionAdjustedBaseSpeed() {
        double baseWalkSpeed = this.getBaseWalkSpeed();
        if (this.isPotionActive(Potion.moveSpeed)) {
            int n = this.calculateNumber(Potion.moveSpeed) - this.calculateNumber(Potion.moveSlowdown);
            baseWalkSpeed *= 1.0 + 0.2 * (double)n;
        }
        return baseWalkSpeed;
    }

    public float getClampedSpeedRatio(double d) {
        return (float)Math.min(0.099999994, (double)((float)(0.099999994 / this.getBaseMoveSpeed(true) * d)));
    }

    @Override
    public void onCriticalHit(Entity entity) {
        this.mc.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        return false;
    }

    public boolean isOnLiquid() {
        double d = this.posY - 0.001;
        return this.mc.theWorld.getBlockState(new BlockPos(this.posX, d, this.posZ)).getBlock().getMaterial().isLiquid();
    }

    @Override
    public boolean canCommandSenderUseCommand(int n, String string) {
        return n <= 0;
    }

    @Override
    public void mountEntity(Entity entity) {
        super.mountEntity(entity);
        if (entity instanceof EntityMinecart) {
            this.mc.getSoundHandler().playSound(new MovingSoundMinecartRiding(this, (EntityMinecart)entity));
        }
    }

    @Override
    public void damageEntity(DamageSource damageSource, float f) {
        if (!this.isEntityInvulnerable(damageSource)) {
            this.setHealth(this.getHealth() - f);
        }
    }

    public void setNumber4(int n) {
        this.intValue4 = n;
    }

    public void dropSlotInOwnContainer(int n) {
        this.mc.playerController.handleNumber2(this.inventoryContainer.windowId, n, 1, 4, this);
    }

    public double getBaseWalkSpeed() {
        return this.isSprinting() ? 0.28630206268501246 : 0.2202643217126144;
    }

    public double getWaterFloorY() {
        if (this.handleWaterMovement()) {
            for (double d = this.posY; d > 0.0; d -= 0.5) {
                BlockPos blockPos = new BlockPos(this.posX, d, this.posZ);
                Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
                if (!block.getMaterial().isSolid()) continue;
                return this.verticalDistanceTo((double)blockPos.getY()) - block.getAmount();
            }
        }
        return 999.0;
    }

    public boolean isOnWater() {
        double d = this.posY - 0.001;
        return this.mc.theWorld.getBlockState(new BlockPos(this.posX, d, this.posZ)).getBlock() == Blocks.water;
    }

    public void sendHorseJump() {
        this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction.Action.RIDING_JUMP, (int)(this.getHorseJumpPower() * 100.0f)));
    }

    public void setGuiScreen(GuiScreen guiScreen) {
        this.inventory.setItemStack(null);
        super.closeScreen();
        this.mc.displayGuiScreen(guiScreen);
    }

    public Block getBlockUnderFeet() {
        double d = this.posY - 0.001;
        return this.mc.theWorld.getBlockState(new BlockPos(this.posX, d, this.posZ)).getBlock();
    }

    @Override
    public void addStat(StatBase statBase, int n) {
        if (statBase != null && statBase.isIndependent) {
            super.addStat(statBase, n);
        }
    }

    public double getJumpMotion() {
        return (double)0.42f + 0.1 * (double)this.calculateNumber(Potion.jump);
    }

    public void setMovementInput(MovementInput movementInput) {
        this.movementInput = movementInput;
    }
}

