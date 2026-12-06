/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;

public abstract class BlockFlower
extends BlockBush {
    public PropertyEnum<EnumFlowerType> type;

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(this.getTypeProperty(), EnumFlowerType.getType(this.getBlockType(), n));
    }

    public abstract EnumFlowerColor getBlockType();

    @Override
    public int damageDropped(IBlockState iBlockState) {
        return iBlockState.getValue(this.getTypeProperty()).getMeta();
    }

    public BlockFlower() {
        this.setDefaultState(this.blockState.getBaseState().withProperty(this.getTypeProperty(), this.getBlockType() == EnumFlowerColor.RED ? EnumFlowerType.POPPY : EnumFlowerType.DANDELION));
    }

    public IProperty<EnumFlowerType> getTypeProperty() {
        if (this.type == null) {
            this.type = PropertyEnum.create("type", EnumFlowerType.class, enumFlowerType -> enumFlowerType.getBlockType() == this.getBlockType());
        }
        return this.type;
    }

    @Override
    public BlockState createBlockState() {
        return new BlockState(this, this.getTypeProperty());
    }

    @Override
    public Block.EnumOffsetType getOffsetType() {
        return Block.EnumOffsetType.XZ;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        for (EnumFlowerType enumFlowerType : EnumFlowerType.getTypes(this.getBlockType())) {
            list.add(new ItemStack(item, 1, enumFlowerType.getMeta()));
        }
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(this.getTypeProperty()).getMeta();
    }

    public static enum EnumFlowerType implements IStringSerializable
    {
        DANDELION(EnumFlowerColor.YELLOW, 0, "dandelion"),
        POPPY(EnumFlowerColor.RED, 0, "poppy"),
        BLUE_ORCHID(EnumFlowerColor.RED, 1, "blue_orchid", "blueOrchid"),
        ALLIUM(EnumFlowerColor.RED, 2, "allium"),
        HOUSTONIA(EnumFlowerColor.RED, 3, "houstonia"),
        RED_TULIP(EnumFlowerColor.RED, 4, "red_tulip", "tulipRed"),
        ORANGE_TULIP(EnumFlowerColor.RED, 5, "orange_tulip", "tulipOrange"),
        WHITE_TULIP(EnumFlowerColor.RED, 6, "white_tulip", "tulipWhite"),
        PINK_TULIP(EnumFlowerColor.RED, 7, "pink_tulip", "tulipPink"),
        OXEYE_DAISY(EnumFlowerColor.RED, 8, "oxeye_daisy", "oxeyeDaisy");

        private static final EnumFlowerType[][] TYPES_FOR_BLOCK;
        private final String unlocalizedName;
        private final EnumFlowerColor blockType;
        private final String name2;
        private final int meta;

        public String toString() {
            return this.name2;
        }

        public int getMeta() {
            return this.meta;
        }

        public static EnumFlowerType[] getTypes(EnumFlowerColor enumFlowerColor) {
            return TYPES_FOR_BLOCK[enumFlowerColor.ordinal()];
        }

        static {
            TYPES_FOR_BLOCK = new EnumFlowerType[EnumFlowerColor.values().length][];
            for (EnumFlowerColor enumFlowerColor : EnumFlowerColor.values()) {
                Collection<EnumFlowerType> collection = Collections2.filter(Lists.newArrayList(EnumFlowerType.values()), enumFlowerType -> enumFlowerType.getBlockType() == enumFlowerColor);
                EnumFlowerType.TYPES_FOR_BLOCK[enumFlowerColor.ordinal()] = collection.toArray(new EnumFlowerType[collection.size()]);
            }
        }

        @Override
        public String getName() {
            return this.name2;
        }

        public static EnumFlowerType getType(EnumFlowerColor enumFlowerColor, int n) {
            EnumFlowerType[] enumFlowerTypeArray = TYPES_FOR_BLOCK[enumFlowerColor.ordinal()];
            if (n < 0 || n >= enumFlowerTypeArray.length) {
                n = 0;
            }
            return enumFlowerTypeArray[n];
        }

        private EnumFlowerType(EnumFlowerColor blockType, int meta, String name2, String unlocalizedName) {
            this.blockType = blockType;
            this.meta = meta;
            this.name2 = name2;
            this.unlocalizedName = unlocalizedName;
        }

        public String getUnlocalizedName() {
            return this.unlocalizedName;
        }

        public EnumFlowerColor getBlockType() {
            return this.blockType;
        }

        private EnumFlowerType(EnumFlowerColor blockType, int meta, String unlocalizedName) {
            this(blockType, meta, unlocalizedName, unlocalizedName);
        }
    }

    public static enum EnumFlowerColor {
        YELLOW,
        RED;


        public BlockFlower getBlock() {
            return this == YELLOW ? Blocks.yellow_flower : Blocks.red_flower;
        }
    }
}

