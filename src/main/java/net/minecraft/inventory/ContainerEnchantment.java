/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.inventory;

import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerEnchantment
extends Container {
    private BlockPos position;
    public int xpSeed;
    private Random rand;
    public int[] enchantmentIds;
    public int[] enchantLevels;
    public IInventory tableInventory = new InventoryBasic("Enchant", true, 2){

        @Override
        public void markDirty() {
            super.markDirty();
            ContainerEnchantment.this.onCraftMatrixChanged(this);
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }
    };
    private World worldPointer;

    @Override
    public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = null;
        Slot slot = (Slot)this.inventorySlots.get(n);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            itemStack = stack.copy();
            if (n == 0) {
                if (!this.mergeItemStack(stack, 2, 38, true)) {
                    return null;
                }
            } else if (n == 1) {
                if (!this.mergeItemStack(stack, 2, 38, true)) {
                    return null;
                }
            } else if (stack.getItem() == Items.dye && EnumDyeColor.byDyeDamage(stack.getMetadata()) == EnumDyeColor.BLUE) {
                if (!this.mergeItemStack(stack, 1, 2, true)) {
                    return null;
                }
            } else {
                if (((Slot)this.inventorySlots.get(0)).getHasStack() || !((Slot)this.inventorySlots.get(0)).isItemValid(stack)) {
                    return null;
                }
                if (stack.hasTagCompound() && stack.stackSize == 1) {
                    ((Slot)this.inventorySlots.get(0)).putStack(stack.copy());
                    stack.stackSize = 0;
                } else if (stack.stackSize >= 1) {
                    ((Slot)this.inventorySlots.get(0)).putStack(new ItemStack(stack.getItem(), 1, stack.getMetadata()));
                    --stack.stackSize;
                }
            }
            if (stack.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }
            if (stack.stackSize == itemStack.stackSize) {
                return null;
            }
            slot.onPickupFromSlot(entityPlayer, stack);
        }
        return itemStack;
    }

    public int getLapisAmount() {
        ItemStack itemStack = this.tableInventory.getStackInSlot(1);
        return itemStack == null ? 0 : itemStack.stackSize;
    }

    private List<EnchantmentData> buildEnchantmentList(ItemStack itemStack, int n, int n2) {
        this.rand.setSeed(this.xpSeed + n);
        List<EnchantmentData> list = EnchantmentHelper.buildEnchantmentList(this.rand, itemStack, n2);
        if (itemStack.getItem() == Items.book && list != null && list.size() > 1) {
            list.remove(this.rand.nextInt(list.size()));
        }
        return list;
    }

    public ContainerEnchantment(InventoryPlayer inventoryPlayer, World worldPointer) {
        this(inventoryPlayer, worldPointer, BlockPos.ORIGIN);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        Iterator iterator = this.crafters.iterator();
        while (iterator.hasNext()) {
            ICrafting iCrafting;
            ICrafting iCrafting2 = iCrafting = (ICrafting)iterator.next();
            iCrafting2.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
            iCrafting2.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
            iCrafting2.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
            iCrafting2.sendProgressBarUpdate(this, 3, this.xpSeed & 0xFFFFFFF0);
            iCrafting2.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
            iCrafting2.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
            iCrafting2.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
        }
    }

    public ContainerEnchantment(InventoryPlayer inventoryPlayer, World worldPointer, BlockPos position) {
        int n;
        this.rand = new Random();
        this.enchantLevels = new int[3];
        this.enchantmentIds = new int[]{-1, -1, -1};
        this.worldPointer = worldPointer;
        this.position = position;
        this.xpSeed = inventoryPlayer.player.getXPSeed();
        this.addSlotToContainer(new Slot(this.tableInventory, 0, 15, 47){

            @Override
            public int getSlotStackLimit() {
                return 1;
            }

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return true;
            }
        });
        this.addSlotToContainer(new Slot(this.tableInventory, 1, 35, 47){

            @Override
            public boolean isItemValid(ItemStack itemStack) {
                return itemStack.getItem() == Items.dye && EnumDyeColor.byDyeDamage(itemStack.getMetadata()) == EnumDyeColor.BLUE;
            }
        });
        for (n = 0; n < 3; ++n) {
            for (int i = 0; i < 9; ++i) {
                this.addSlotToContainer(new Slot(inventoryPlayer, i + n * 9 + 9, 8 + i * 18, 84 + n * 18));
            }
        }
        for (n = 0; n < 9; ++n) {
            this.addSlotToContainer(new Slot(inventoryPlayer, n, 8 + n * 18, 142));
        }
    }

    @Override
    public void updateProgressBar(int n, int n2) {
        if (n >= 0 && n <= 2) {
            this.enchantLevels[n] = n2;
        } else if (n == 3) {
            this.xpSeed = n2;
        } else if (n >= 4 && n <= 6) {
            this.enchantmentIds[n - 4] = n2;
        } else {
            super.updateProgressBar(n, n2);
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer entityPlayer, int n) {
        ItemStack itemStack = this.tableInventory.getStackInSlot(0);
        ItemStack itemStack2 = this.tableInventory.getStackInSlot(1);
        int n2 = n + 1;
        if (!(itemStack2 != null && itemStack2.stackSize >= n2 || entityPlayer.capabilities.isCreativeMode())) {
            return false;
        }
        if (this.enchantLevels[n] > 0 && itemStack != null && (entityPlayer.experienceLevel >= n2 && entityPlayer.experienceLevel >= this.enchantLevels[n] || entityPlayer.capabilities.isCreativeMode())) {
            if (!this.worldPointer.isRemote) {
                boolean bl;
                List<EnchantmentData> list = this.buildEnchantmentList(itemStack, n, this.enchantLevels[n]);
                boolean bl2 = bl = itemStack.getItem() == Items.book;
                if (list != null) {
                    entityPlayer.removeExperienceLevel(n2);
                    if (bl) {
                        itemStack.setItem(Items.enchanted_book);
                    }
                    Iterator<EnchantmentData> iterator = list.iterator();
                    while (iterator.hasNext()) {
                        EnchantmentData enchantmentData;
                        EnchantmentData enchantmentData2 = enchantmentData = iterator.next();
                        if (bl) {
                            Items.enchanted_book.addEnchantment(itemStack, enchantmentData2);
                            continue;
                        }
                        itemStack.addEnchantment(enchantmentData2.enchantmentobj, enchantmentData2.enchantmentLevel);
                    }
                    if (!entityPlayer.capabilities.isCreativeMode()) {
                        itemStack2.stackSize -= n2;
                        if (itemStack2.stackSize <= 0) {
                            this.tableInventory.setInventorySlotContents(1, null);
                        }
                    }
                    entityPlayer.triggerAchievement(StatList.itemEnchantedStat);
                    this.tableInventory.markDirty();
                    this.xpSeed = entityPlayer.getXPSeed();
                    this.onCraftMatrixChanged(this.tableInventory);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void onCraftMatrixChanged(IInventory iInventory) {
        if (iInventory == this.tableInventory) {
            ItemStack itemStack = iInventory.getStackInSlot(0);
            if (itemStack != null && itemStack.isItemEnchantable()) {
                if (!this.worldPointer.isRemote) {
                    int n;
                    int n2 = 0;
                    for (n = -1; n <= 1; ++n) {
                        for (int i = -1; i <= 1; ++i) {
                            if (n == 0 && i == 0 || !this.worldPointer.isAirBlock(this.position.add(i, 0, n)) || !this.worldPointer.isAirBlock(this.position.add(i, 1, n))) continue;
                            if (this.worldPointer.getBlockState(this.position.add(i * 2, 0, n * 2)).getBlock() == Blocks.bookshelf) {
                                ++n2;
                            }
                            if (this.worldPointer.getBlockState(this.position.add(i * 2, 1, n * 2)).getBlock() == Blocks.bookshelf) {
                                ++n2;
                            }
                            if (i == 0 || n == 0) continue;
                            if (this.worldPointer.getBlockState(this.position.add(i * 2, 0, n)).getBlock() == Blocks.bookshelf) {
                                ++n2;
                            }
                            if (this.worldPointer.getBlockState(this.position.add(i * 2, 1, n)).getBlock() == Blocks.bookshelf) {
                                ++n2;
                            }
                            if (this.worldPointer.getBlockState(this.position.add(i, 0, n * 2)).getBlock() == Blocks.bookshelf) {
                                ++n2;
                            }
                            if (this.worldPointer.getBlockState(this.position.add(i, 1, n * 2)).getBlock() != Blocks.bookshelf) continue;
                            ++n2;
                        }
                    }
                    this.rand.setSeed(this.xpSeed);
                    for (n = 0; n < 3; ++n) {
                        this.enchantLevels[n] = EnchantmentHelper.calcItemStackEnchantability(this.rand, n, n2, itemStack);
                        this.enchantmentIds[n] = -1;
                        if (this.enchantLevels[n] >= n + 1) continue;
                        this.enchantLevels[n] = 0;
                    }
                    for (n = 0; n < 3; ++n) {
                        List<EnchantmentData> list;
                        if (this.enchantLevels[n] <= 0 || (list = this.buildEnchantmentList(itemStack, n, this.enchantLevels[n])) == null || list.isEmpty()) continue;
                        EnchantmentData enchantmentData = list.get(this.rand.nextInt(list.size()));
                        this.enchantmentIds[n] = enchantmentData.enchantmentobj.effectId | enchantmentData.enchantmentLevel << 8;
                    }
                    this.detectAndSendChanges();
                }
            } else {
                for (int i = 0; i < 3; ++i) {
                    this.enchantLevels[i] = 0;
                    this.enchantmentIds[i] = -1;
                }
            }
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityPlayer) {
        return this.worldPointer.getBlockState(this.position).getBlock() == Blocks.enchanting_table && entityPlayer.getDistanceSq((double)this.position.getX() + 0.5, (double)this.position.getY() + 0.5, (double)this.position.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void onContainerClosed(EntityPlayer entityPlayer) {
        super.onContainerClosed(entityPlayer);
        if (!this.worldPointer.isRemote) {
            for (int i = 0; i < this.tableInventory.getSizeInventory(); ++i) {
                ItemStack itemStack = this.tableInventory.removeStackFromSlot(i);
                if (itemStack == null) continue;
                entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
            }
        }
    }

    @Override
    public void onCraftGuiOpened(ICrafting iCrafting) {
        super.onCraftGuiOpened(iCrafting);
        iCrafting.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
        iCrafting.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
        iCrafting.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
        iCrafting.sendProgressBarUpdate(this, 3, this.xpSeed & 0xFFFFFFF0);
        iCrafting.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
        iCrafting.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
        iCrafting.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
    }
}

