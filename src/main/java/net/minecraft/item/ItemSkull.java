package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemSkull extends Item {
   private static final String[] skullTypes = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};

   @Override
   public int getMetadata(int n) {
      return n;
   }

   public ItemSkull() {
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      int metadata = itemStack.getMetadata();
      if (metadata < 0 || metadata >= skullTypes.length) {
         metadata = 0;
      }

      return super.getUnlocalizedName() + "." + skullTypes[metadata];
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (enumFacing == EnumFacing.DOWN) {
         return false;
      } else {
         IBlockState iBlockState = world.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         boolean flag = block.isReplaceable(world, blockPos);
         if (!flag) {
            if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
               return false;
            }

            blockPos = blockPos.offset(enumFacing);
         }

         if (!entityPlayer.canPlayerEdit(blockPos, enumFacing, itemStack)) {
            return false;
         } else if (!Blocks.skull.canPlaceBlockAt(world, blockPos)) {
            return false;
         } else {
            if (!world.isRemote) {
               world.setBlockState(blockPos, Blocks.skull.getDefaultState().withProperty(BlockSkull.FACING, enumFacing), 3);
               int n = 0;
               if (enumFacing == EnumFacing.UP) {
                  n = MathHelper.floor_double(entityPlayer.rotationYaw * 16.0F / 360.0F + 0.5) & 15;
               }

               TileEntity tileEntity = world.getTileEntity(blockPos);
               if (tileEntity instanceof TileEntitySkull) {
                  TileEntitySkull tileEntitySkull = (TileEntitySkull)tileEntity;
                  if (itemStack.getMetadata() == 3) {
                     GameProfile gameProfile = null;
                     if (itemStack.hasTagCompound()) {
                        NBTTagCompound tagCompound = itemStack.getTagCompound();
                        if (tagCompound.hasKey("SkullOwner", 10)) {
                           gameProfile = NBTUtil.readGameProfileFromNBT(tagCompound.getCompoundTag("SkullOwner"));
                        } else if (tagCompound.hasKey("SkullOwner", 8) && !tagCompound.getString("SkullOwner").isEmpty()) {
                           gameProfile = new GameProfile(null, tagCompound.getString("SkullOwner"));
                        }
                     }

                     tileEntitySkull.setPlayerProfile(gameProfile);
                  } else {
                     tileEntitySkull.setType(itemStack.getMetadata());
                  }

                  tileEntitySkull.setSkullRotation(n);
                  Blocks.skull.checkWitherSpawn(world, blockPos, tileEntitySkull);
               }

               itemStack.stackSize--;
            }

            return true;
         }
      }
   }

   @Override
   public void setNBTTagCompound(NBTTagCompound nbtTagCompound) {
      super.setNBTTagCompound(nbtTagCompound);
      if (nbtTagCompound.hasKey("SkullOwner", 8) && !nbtTagCompound.getString("SkullOwner").isEmpty()) {
         GameProfile gameProfile = new GameProfile(null, nbtTagCompound.getString("SkullOwner"));
         gameProfile = TileEntitySkull.updateGameprofile(gameProfile);
         nbtTagCompound.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), gameProfile));
      }
   }

   @Override
   public String getItemStackDisplayName(ItemStack itemStack) {
      if (itemStack.getMetadata() == 3 && itemStack.hasTagCompound()) {
         if (itemStack.getTagCompound().hasKey("SkullOwner", 8)) {
            return StatCollector.translateToLocalFormatted("item.skull.player.name", itemStack.getTagCompound().getString("SkullOwner"));
         }

         if (itemStack.getTagCompound().hasKey("SkullOwner", 10)) {
            NBTTagCompound nbtTagCompound = itemStack.getTagCompound().getCompoundTag("SkullOwner");
            if (nbtTagCompound.hasKey("Name", 8)) {
               return StatCollector.translateToLocalFormatted("item.skull.player.name", nbtTagCompound.getString("Name"));
            }
         }
      }

      return super.getItemStackDisplayName(itemStack);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (int i = 0; i < skullTypes.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
