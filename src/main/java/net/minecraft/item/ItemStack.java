/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public final class ItemStack {
    public static final DecimalFormat DECIMALFORMAT = new DecimalFormat("#.###");
    private boolean canDestroyCacheResult = false;
    private Item item;
    private Block canDestroyCacheBlock = null;
    private EntityItemFrame itemFrame;
    private boolean canPlaceOnCacheResult = false;
    private int itemDamage;
    public int animationsToGo;
    private Block canPlaceOnCacheBlock = null;
    private NBTTagCompound stackTagCompound;
    public int stackSize;

    public String getUnlocalizedName() {
        return this.item.getUnlocalizedName(this);
    }

    public boolean attemptDamageItem(int n, Random random) {
        if (!this.isItemStackDamageable()) {
            return false;
        }
        if (n > 0) {
            int n2 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, this);
            int n3 = 0;
            for (int i = 0; n2 > 0 && i < n; ++i) {
                if (!EnchantmentDurability.negateDamage(this, n2, random)) continue;
                ++n3;
            }
            if ((n -= n3) <= 0) {
                return false;
            }
        }
        this.itemDamage += n;
        return this.itemDamage > this.getMaxDamage();
    }

    public boolean interactWithEntity(EntityPlayer entityPlayer, EntityLivingBase entityLivingBase) {
        return this.item.itemInteractionForEntity(this, entityPlayer, entityLivingBase);
    }

    public void onBlockDestroyed(World world, Block block, BlockPos blockPos, EntityPlayer entityPlayer) {
        boolean bl = this.item.onBlockDestroyed(this, world, block, blockPos, entityPlayer);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
    }

    public void setItemDamage(int n) {
        this.itemDamage = n;
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
    }

    public void hitEntity(EntityLivingBase entityLivingBase, EntityPlayer entityPlayer) {
        boolean bl = this.item.hitEntity(this, entityLivingBase, entityPlayer);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
    }

    public int getMetadata() {
        return this.itemDamage;
    }

    public void addEnchantment(Enchantment enchantment, int n) {
        if (this.stackTagCompound == null) {
            this.setTagCompound(new NBTTagCompound());
        }
        if (!this.stackTagCompound.hasKey("ench", 9)) {
            this.stackTagCompound.setTag("ench", new NBTTagList());
        }
        NBTTagList nBTTagList = this.stackTagCompound.getTagList("ench", 10);
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        nBTTagCompound.setShort("id", (short)enchantment.effectId);
        nBTTagCompound.setShort("lvl", (byte)n);
        nBTTagList.appendTag(nBTTagCompound);
    }

    public void setItemFrame(EntityItemFrame entityItemFrame) {
        this.itemFrame = entityItemFrame;
    }

    public ItemStack(Block block, int stackSize) {
        this(block, stackSize, 0);
    }

    public ItemStack(Block block) {
        this(block, 1);
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public boolean getIsItemStackEqual(ItemStack itemStack) {
        return this.isItemStackEqual(itemStack);
    }

    public Item getItem() {
        return this.item;
    }

    public ItemStack onItemUseFinish(World world, EntityPlayer entityPlayer) {
        return this.item.onItemUseFinish(this, world, entityPlayer);
    }

    public void handleEntityPlayer(EntityPlayer entityPlayer, World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos).getBlock();
        boolean bl = this.item.onBlockDestroyed(this, world, block, blockPos, entityPlayer);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
    }

    private ItemStack() {
    }

    public float getStrVsBlock(Block block) {
        return this.item.getStrVsBlock(this, block);
    }

    public ItemStack(Item item, int stackSize, int itemDamage) {
        this.item = item;
        this.stackSize = stackSize;
        this.itemDamage = itemDamage;
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
    }

    public EnumRarity getRarity() {
        return this.item.getRarity(this);
    }

    public static ItemStack loadItemStackFromNBT(NBTTagCompound nBTTagCompound) {
        ItemStack itemStack = new ItemStack();
        itemStack.readFromNBT(nBTTagCompound);
        return itemStack.item != null ? itemStack : null;
    }

    public void setTagInfo(String string, NBTBase nBTBase) {
        if (this.stackTagCompound == null) {
            this.setTagCompound(new NBTTagCompound());
        }
        this.stackTagCompound.setTag(string, nBTBase);
    }

    public NBTTagCompound getSubCompound(String string, boolean bl) {
        if (this.stackTagCompound != null && this.stackTagCompound.hasKey(string, 10)) {
            return this.stackTagCompound.getCompoundTag(string);
        }
        if (bl) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            this.setTagInfo(string, nBTTagCompound);
            return nBTTagCompound;
        }
        return null;
    }

    public ItemStack(Item item) {
        this(item, 1);
    }

    public boolean hasDisplayName() {
        return this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10) && this.stackTagCompound.getCompoundTag("display").hasKey("Name", 8);
    }

    public void damageItem(int n, EntityLivingBase entityLivingBase) {
        if ((!(entityLivingBase instanceof EntityPlayer) || !((EntityPlayer)entityLivingBase).capabilities.isCreativeMode()) && this.isItemStackDamageable() && this.attemptDamageItem(n, entityLivingBase.getRNG())) {
            entityLivingBase.renderBrokenItemStack(this);
            --this.stackSize;
            if (entityLivingBase instanceof EntityPlayer) {
                EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
                entityPlayer.triggerAchievement(StatList.objectBreakStats[Item.getIdFromItem(this.item)]);
                if (this.stackSize == 0 && this.item instanceof ItemBow) {
                    entityPlayer.destroyCurrentEquippedItem();
                }
            }
            if (this.stackSize < 0) {
                this.stackSize = 0;
            }
            this.itemDamage = 0;
        }
    }

    public Multimap<String, AttributeModifier> getAttributeModifiers() {
        Multimap<String, AttributeModifier> multimap;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("AttributeModifiers", 9)) {
            multimap = HashMultimap.create();
            NBTTagList nBTTagList = this.stackTagCompound.getTagList("AttributeModifiers", 10);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                NBTTagCompound nBTTagCompound = nBTTagList.getCompoundTagAt(i);
                AttributeModifier attributeModifier = SharedMonsterAttributes.readAttributeModifierFromNBT(nBTTagCompound);
                if (attributeModifier == null || attributeModifier.getID().getLeastSignificantBits() == 0L || attributeModifier.getID().getMostSignificantBits() == 0L) continue;
                multimap.put(nBTTagCompound.getString("AttributeName"), attributeModifier);
            }
        } else {
            multimap = this.item.getItemAttributeModifiers();
        }
        return multimap;
    }

    public void onCrafting(World world, EntityPlayer entityPlayer, int n) {
        entityPlayer.addStat(StatList.objectCraftStats[Item.getIdFromItem(this.item)], n);
        this.item.onCreated(this, world, entityPlayer);
    }

    public void updateAnimation(World world, Entity entity, int n, boolean bl) {
        if (this.animationsToGo > 0) {
            --this.animationsToGo;
        }
        this.item.onUpdate(this, world, entity, n, bl);
    }

    public boolean canPlaceOn(Block block) {
        if (block == this.canPlaceOnCacheBlock) {
            return this.canPlaceOnCacheResult;
        }
        this.canPlaceOnCacheBlock = block;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanPlaceOn", 9)) {
            NBTTagList nBTTagList = this.stackTagCompound.getTagList("CanPlaceOn", 8);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                Block block2 = Block.getBlockFromName(nBTTagList.getStringTagAt(i));
                if (block2 != block) continue;
                this.canPlaceOnCacheResult = true;
                return true;
            }
        }
        this.canPlaceOnCacheResult = false;
        return false;
    }

    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        this.item = nBTTagCompound.hasKey("id", 8) ? Item.getByNameOrId(nBTTagCompound.getString("id")) : Item.getItemById(nBTTagCompound.getShort("id"));
        this.stackSize = nBTTagCompound.getByte("Count");
        this.itemDamage = nBTTagCompound.getShort("Damage");
        if (this.itemDamage < 0) {
            this.itemDamage = 0;
        }
        if (nBTTagCompound.hasKey("tag", 10)) {
            this.stackTagCompound = nBTTagCompound.getCompoundTag("tag");
            if (this.item != null) {
                this.item.setNBTTagCompound(this.stackTagCompound);
            }
        }
    }

    public EnumAction getItemUseAction() {
        return this.item.getItemUseAction(this);
    }

    public void onPlayerStoppedUsing(World world, EntityPlayer entityPlayer, int n) {
        this.item.onPlayerStoppedUsing(this, world, entityPlayer, n);
    }

    public void setRepairCost(int n) {
        if (!this.hasTagCompound()) {
            this.stackTagCompound = new NBTTagCompound();
        }
        this.stackTagCompound.setInteger("RepairCost", n);
    }

    public boolean isItemEqual(ItemStack itemStack) {
        return itemStack != null && this.item == itemStack.item && this.itemDamage == itemStack.itemDamage;
    }

    public int getRepairCost() {
        return this.hasTagCompound() && this.stackTagCompound.hasKey("RepairCost", 3) ? this.stackTagCompound.getInteger("RepairCost") : 0;
    }

    private boolean isItemStackEqual(ItemStack itemStack) {
        return !(this.stackSize != itemStack.stackSize || this.item != itemStack.item || this.itemDamage != itemStack.itemDamage || this.stackTagCompound == null && itemStack.stackTagCompound != null || this.stackTagCompound != null && !this.stackTagCompound.equals(itemStack.stackTagCompound));
    }

    public boolean canEditBlocks() {
        return this.item.canItemEditBlocks();
    }

    public ItemStack(Block block, int stackSize, int itemDamage) {
        this(Item.getItemFromBlock(block), stackSize, itemDamage);
    }

    public String toString() {
        return this.stackSize + "x" + this.item.getUnlocalizedName() + "@" + this.itemDamage;
    }

    public ItemStack setStackDisplayName(String string) {
        if (this.stackTagCompound == null) {
            this.stackTagCompound = new NBTTagCompound();
        }
        if (!this.stackTagCompound.hasKey("display", 10)) {
            this.stackTagCompound.setTag("display", new NBTTagCompound());
        }
        this.stackTagCompound.getCompoundTag("display").setString("Name", string);
        return this;
    }

    public int getMaxDamage() {
        return this.item.getMaxDamage();
    }

    public static ItemStack copyItemStack(ItemStack itemStack) {
        return itemStack == null ? null : itemStack.copy();
    }

    public ItemStack(Item item, int stackSize) {
        this(item, stackSize, 0);
    }

    public boolean isOnItemFrame() {
        return this.itemFrame != null;
    }

    public static boolean areItemsEqual(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack == null && itemStack2 == null || itemStack != null && itemStack2 != null && itemStack.isItemEqual(itemStack2);
    }

    public boolean isItemEnchanted() {
        return this.stackTagCompound != null && this.stackTagCompound.hasKey("ench", 9);
    }

    public boolean isItemStackDamageable() {
        return this.item != null && this.item.getMaxDamage() > 0 && (!this.hasTagCompound() || !this.stackTagCompound.getBoolean("Unbreakable"));
    }

    public ItemStack splitStack(int n) {
        ItemStack itemStack = new ItemStack(this.item, n, this.itemDamage);
        if (this.stackTagCompound != null) {
            itemStack.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
        }
        this.stackSize -= n;
        return itemStack;
    }

    public NBTTagList getEnchantmentTagList() {
        return this.stackTagCompound == null ? null : this.stackTagCompound.getTagList("ench", 10);
    }

    public boolean hasTagCompound() {
        return this.stackTagCompound != null;
    }

    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isItemStackDamageable() || !this.isItemDamaged());
    }

    public void clearCustomName() {
        if (this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10)) {
            NBTTagCompound nBTTagCompound = this.stackTagCompound.getCompoundTag("display");
            nBTTagCompound.removeTag("Name");
            if (nBTTagCompound.hasNoTags()) {
                this.stackTagCompound.removeTag("display");
                if (this.stackTagCompound.hasNoTags()) {
                    this.setTagCompound(null);
                }
            }
        }
    }

    public ItemStack useItemRightClick(World world, EntityPlayer entityPlayer) {
        return this.item.onItemRightClick(this, world, entityPlayer);
    }

    public void setTagCompound(NBTTagCompound nBTTagCompound) {
        this.stackTagCompound = nBTTagCompound;
    }

    public boolean canHarvestBlock(Block block) {
        return this.item.canHarvestBlock(block);
    }

    public boolean onItemUse(EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        boolean bl = this.item.onItemUse(this, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
        if (bl) {
            entityPlayer.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this.item)]);
        }
        return bl;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound nBTTagCompound) {
        ResourceLocation resourceLocation = Item.itemRegistry.getNameForObject(this.item);
        nBTTagCompound.setString("id", resourceLocation == null ? "minecraft:air" : resourceLocation.toString());
        nBTTagCompound.setByte("Count", (byte)this.stackSize);
        nBTTagCompound.setShort("Damage", (short)this.itemDamage);
        if (this.stackTagCompound != null) {
            nBTTagCompound.setTag("tag", this.stackTagCompound);
        }
        return nBTTagCompound;
    }

    public static boolean areItemStacksEqual(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack == null && itemStack2 == null || itemStack != null && itemStack2 != null && itemStack.isItemStackEqual(itemStack2);
    }

    public int getMaxItemUseDuration() {
        return this.item.getMaxItemUseDuration(this);
    }

    public List<String> getTooltip(EntityPlayer entityPlayer, boolean bl) {
        NBTTagList nBTTagList;
        NBTTagList nBTTagList2;
        Multimap<String, AttributeModifier> multimap;
        ArrayList<String> arrayList = Lists.newArrayList();
        String displayName = this.getDisplayName();
        if (this.hasDisplayName()) {
            displayName = (Object)((Object)EnumChatFormatting.ITALIC) + displayName;
        }
        displayName = displayName + (Object)((Object)EnumChatFormatting.RESET);
        if (bl) {
            String string = "";
            if (!displayName.isEmpty()) {
                displayName = displayName + " (";
                string = ")";
            }
            int n = Item.getIdFromItem(this.item);
            displayName = this.getHasSubtypes() ? displayName + String.format("#%04d/%d%s", n, this.itemDamage, string) : displayName + String.format("#%04d%s", n, string);
        } else if (!this.hasDisplayName() && this.item == Items.filled_map) {
            displayName = displayName + " #" + this.itemDamage;
        }
        arrayList.add(displayName);
        int n = 0;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("HideFlags", 99)) {
            n = this.stackTagCompound.getInteger("HideFlags");
        }
        if ((n & 0x20) == 0) {
            this.item.addInformation(this, entityPlayer, arrayList, bl);
        }
        if (this.hasTagCompound()) {
            int n2;
            NBTTagList nBTTagList3;
            if ((n & 1) == 0 && (nBTTagList3 = this.getEnchantmentTagList()) != null) {
                for (int i = 0; i < nBTTagList3.tagCount(); ++i) {
                    n2 = nBTTagList3.getCompoundTagAt(i).getShort("id");
                    short s = nBTTagList3.getCompoundTagAt(i).getShort("lvl");
                    if (Enchantment.getEnchantmentById(n2) == null) continue;
                    arrayList.add(Enchantment.getEnchantmentById(n2).getTranslatedName(s));
                }
            }
            if (this.stackTagCompound.hasKey("display", 10)) {
                NBTTagList nBTTagList4;
                NBTTagCompound nBTTagCompound = this.stackTagCompound.getCompoundTag("display");
                if (nBTTagCompound.hasKey("color", 3)) {
                    if (bl) {
                        arrayList.add("Color: #" + Integer.toHexString(nBTTagCompound.getInteger("color")).toUpperCase());
                    } else {
                        arrayList.add((Object)((Object)EnumChatFormatting.ITALIC) + StatCollector.translateToLocal("item.dyed"));
                    }
                }
                if (nBTTagCompound.getTagId("Lore") == 9 && (nBTTagList4 = nBTTagCompound.getTagList("Lore", 8)).tagCount() > 0) {
                    for (n2 = 0; n2 < nBTTagList4.tagCount(); ++n2) {
                        arrayList.add((Object)((Object)EnumChatFormatting.DARK_PURPLE) + "" + (Object)((Object)EnumChatFormatting.ITALIC) + nBTTagList4.getStringTagAt(n2));
                    }
                }
            }
        }
        if (!(multimap = this.getAttributeModifiers()).isEmpty() && (n & 2) == 0) {
            arrayList.add("");
            for (Map.Entry<String, AttributeModifier> entry : multimap.entries()) {
                AttributeModifier attributeModifier = entry.getValue();
                double d = attributeModifier.getAmount();
                if (attributeModifier.getID() == Item.itemModifierUUID) {
                    d += (double)EnchantmentHelper.getModifierForCreature(this, EnumCreatureAttribute.UNDEFINED);
                }
                double d2 = attributeModifier.getOperation() != 1 && attributeModifier.getOperation() != 2 ? d : d * 100.0;
                if (d > 0.0) {
                    arrayList.add((Object)((Object)EnumChatFormatting.BLUE) + StatCollector.translateToLocalFormatted("attribute.modifier.plus." + attributeModifier.getOperation(), DECIMALFORMAT.format(d2), StatCollector.translateToLocal("attribute.name." + entry.getKey())));
                    continue;
                }
                if (!(d < 0.0)) continue;
                arrayList.add((Object)((Object)EnumChatFormatting.RED) + StatCollector.translateToLocalFormatted("attribute.modifier.take." + attributeModifier.getOperation(), DECIMALFORMAT.format(d2 *= -1.0), StatCollector.translateToLocal("attribute.name." + entry.getKey())));
            }
        }
        if (this.hasTagCompound() && this.stackTagCompound.getBoolean("Unbreakable") && (n & 4) == 0) {
            arrayList.add((Object)((Object)EnumChatFormatting.BLUE) + StatCollector.translateToLocal("item.unbreakable"));
        }
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanDestroy", 9) && (n & 8) == 0 && (nBTTagList2 = this.stackTagCompound.getTagList("CanDestroy", 8)).tagCount() > 0) {
            arrayList.add("");
            arrayList.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocal("item.canBreak"));
            for (int i = 0; i < nBTTagList2.tagCount(); ++i) {
                Block block = Block.getBlockFromName(nBTTagList2.getStringTagAt(i));
                if (block != null) {
                    arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + block.getLocalizedName());
                    continue;
                }
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "missingno");
            }
        }
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanPlaceOn", 9) && (n & 0x10) == 0 && (nBTTagList = this.stackTagCompound.getTagList("CanPlaceOn", 8)).tagCount() > 0) {
            arrayList.add("");
            arrayList.add((Object)((Object)EnumChatFormatting.GRAY) + StatCollector.translateToLocal("item.canPlace"));
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                Block block = Block.getBlockFromName(nBTTagList.getStringTagAt(i));
                if (block != null) {
                    arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + block.getLocalizedName());
                    continue;
                }
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "missingno");
            }
        }
        if (bl) {
            if (this.isItemDamaged()) {
                arrayList.add("Durability: " + (this.getMaxDamage() - this.itemDamage) + " / " + this.getMaxDamage());
            }
            arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + Item.itemRegistry.getNameForObject(this.item).toString());
            if (this.hasTagCompound()) {
                arrayList.add((Object)((Object)EnumChatFormatting.DARK_GRAY) + "NBT: " + this.stackTagCompound.getKeySet().size() + " tag(s)");
            }
        }
        return arrayList;
    }

    public boolean getHasSubtypes() {
        return this.item.getHasSubtypes();
    }

    public static boolean areItemStackTagsEqual(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack == null && itemStack2 == null || itemStack != null && itemStack2 != null && (itemStack.stackTagCompound != null || itemStack2.stackTagCompound == null) && (itemStack.stackTagCompound == null || itemStack.stackTagCompound.equals(itemStack2.stackTagCompound));
    }

    public ItemStack copy() {
        ItemStack itemStack = new ItemStack(this.item, this.stackSize, this.itemDamage);
        if (this.stackTagCompound != null) {
            itemStack.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
        }
        return itemStack;
    }

    public int getMaxStackSize() {
        return this.item.getItemStackLimit();
    }

    public boolean isItemEnchantable() {
        return this.item.isItemTool(this) && !this.isItemEnchanted();
    }

    public boolean canDestroy(Block block) {
        if (block == this.canDestroyCacheBlock) {
            return this.canDestroyCacheResult;
        }
        this.canDestroyCacheBlock = block;
        if (this.hasTagCompound() && this.stackTagCompound.hasKey("CanDestroy", 9)) {
            NBTTagList nBTTagList = this.stackTagCompound.getTagList("CanDestroy", 8);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                Block block2 = Block.getBlockFromName(nBTTagList.getStringTagAt(i));
                if (block2 != block) continue;
                this.canDestroyCacheResult = true;
                return true;
            }
        }
        this.canDestroyCacheResult = false;
        return false;
    }

    public IChatComponent getChatComponent() {
        ChatComponentText chatComponentText = new ChatComponentText(this.getDisplayName());
        if (this.hasDisplayName()) {
            chatComponentText.getChatStyle().setItalic(Boolean.TRUE);
        }
        IChatComponent iChatComponent = new ChatComponentText("[").appendSibling(chatComponentText).appendText("]");
        if (this.item != null) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            this.writeToNBT(nBTTagCompound);
            iChatComponent.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new ChatComponentText(nBTTagCompound.toString())));
            iChatComponent.getChatStyle().setColor(this.getRarity().rarityColor);
        }
        return iChatComponent;
    }

    public boolean hasEffect() {
        return this.item.hasEffect(this);
    }

    public String getDisplayName() {
        NBTTagCompound nBTTagCompound;
        String string = this.item.getItemStackDisplayName(this);
        if (this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10) && (nBTTagCompound = this.stackTagCompound.getCompoundTag("display")).hasKey("Name", 8)) {
            string = nBTTagCompound.getString("Name");
        }
        return string;
    }

    public EntityItemFrame getItemFrame() {
        return this.itemFrame;
    }

    public int getItemDamage() {
        return this.itemDamage;
    }

    public NBTTagCompound getTagCompound() {
        return this.stackTagCompound;
    }

    public boolean isItemDamaged() {
        return this.isItemStackDamageable() && this.itemDamage > 0;
    }
}

