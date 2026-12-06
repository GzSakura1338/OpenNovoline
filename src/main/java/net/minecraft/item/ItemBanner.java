package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemBanner extends ItemBlock {
   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
      if (nbtTagCompound != null && nbtTagCompound.hasKey("Patterns")) {
         NBTTagList nbtTagList = nbtTagCompound.getTagList("Patterns", 10);

         for (int i = 0; i < nbtTagList.tagCount() && i < 6; i++) {
            NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
            EnumDyeColor enumDyeColor = EnumDyeColor.byDyeDamage(nbtTagCompound2.getInteger("Color"));
            TileEntityBanner.EnumBannerPattern enumBannerPattern = TileEntityBanner.EnumBannerPattern.getPatternByID(nbtTagCompound2.getString("Pattern"));
            if (enumBannerPattern != null) {
               list.add(StatCollector.translateToLocal("item.banner." + enumBannerPattern.getPatternName() + "." + enumDyeColor.getUnlocalizedName()));
            }
         }
      }
   }

   @Override
   public int getColorFromItemStack(ItemStack itemStack, int n) {
      if (n == 0) {
         return 16777215;
      } else {
         EnumDyeColor enumDyeColor = this.getBaseColor(itemStack);
         return enumDyeColor.getMapColor().colorValue;
      }
   }

   private EnumDyeColor getBaseColor(ItemStack itemStack) {
      NBTTagCompound nbtTagCompound = itemStack.getSubCompound("BlockEntityTag", false);
      EnumDyeColor enumDyeColor;
      if (nbtTagCompound != null && nbtTagCompound.hasKey("Base")) {
         enumDyeColor = EnumDyeColor.byDyeDamage(nbtTagCompound.getInteger("Base"));
      } else {
         enumDyeColor = EnumDyeColor.byDyeDamage(itemStack.getMetadata());
      }

      return enumDyeColor;
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing == EnumFacing.DOWN) {
         return false;
      } else if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
         return false;
      } else {
         blockPos = blockPos.offset(enumFacing);
         if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
            return false;
         } else if (!Blocks.standing_banner.canPlaceBlockAt(world, blockPos)) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            if (enumFacing == EnumFacing.UP) {
               int n = MathHelper.floor_double((entityPlayer.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
               world.setBlockState(blockPos, Blocks.standing_banner.getDefaultState().withProperty(BlockStandingSign.ROTATION, n), 3);
            } else {
               world.setBlockState(blockPos, Blocks.wall_banner.getDefaultState().withProperty(BlockWallSign.FACING, enumFacing), 3);
            }

            itemStack.stackSize--;
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof TileEntityBanner) {
               ((TileEntityBanner)tileEntity).setItemValues(itemStack);
            }

            return true;
         }
      }
   }

   @Override
   public CreativeTabs getCreativeTab() {
      return CreativeTabs.tabDecorations;
   }

   @Override
   public String getItemStackDisplayName(ItemStack itemStack) {
      String string = "item.banner.";
      EnumDyeColor enumDyeColor = this.getBaseColor(itemStack);
      string = string + enumDyeColor.getUnlocalizedName() + ".name";
      return StatCollector.translateToLocal(string);
   }

   public ItemBanner() {
      super(Blocks.standing_banner);
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (EnumDyeColor enumDyeColor : EnumDyeColor.values()) {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         TileEntityBanner.setBaseColorAndPatterns(nbtTagCompound, enumDyeColor.getDyeDamage(), (NBTTagList)null);
         NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
         nbtTagCompound2.setTag("BlockEntityTag", nbtTagCompound);
         ItemStack itemStack = new ItemStack(item, 1, enumDyeColor.getDyeDamage());
         itemStack.setTagCompound(nbtTagCompound2);
         list.add(itemStack);
      }
   }
}
