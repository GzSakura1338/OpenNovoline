package net.minecraft.item;

import cc.novoline.synthetic.PlaceBlockCall;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemBlock extends Item {
   public final Block block;

   @Override
   public String getUnlocalizedName(ItemStack itemStack) {
      return this.block.getUnlocalizedName();
   }

   @Override
   public CreativeTabs getCreativeTab() {
      return this.block.getCreativeTabToDisplayOn();
   }

   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing, EntityPlayer entityPlayer, ItemStack itemStack) {
      Block block = world.getBlockState(blockPos).getBlock();
      if (block == Blocks.snow_layer) {
         enumFacing = EnumFacing.UP;
      } else if (!block.isReplaceable(world, blockPos)) {
         blockPos = blockPos.offset(enumFacing);
      }

      return world.canBlockBePlaced(this.block, blockPos, false, enumFacing, null, itemStack);
   }

   public ItemBlock setUnlocalizedName(String string) {
      super.setUnlocalizedName(string);
      return this;
   }

   @Override
   public String getUnlocalizedName() {
      return this.block.getUnlocalizedName();
   }

   @Override
   public void getSubItems(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      this.block.getSubBlocks(item, creativeTabs, list);
   }

   public Block getBlock() {
      return this.block;
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      return PlaceBlockCall.placeBlock(this, itemStack, entityPlayer, world, blockPos, enumFacing, f, f2, f3);
   }

   public ItemBlock(Block block) {
      this.block = block;
   }

   public static boolean setTileEntityNBT(World world, EntityPlayer entityPlayer, BlockPos blockPos, ItemStack itemStack) {
      MinecraftServer server = MinecraftServer.getServer();
      if (server != null && itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("BlockEntityTag", 10)) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity != null) {
            if (!world.isRemote && tileEntity.onlyOpsCanSetNbt() && !server.getConfigurationManager().canSendCommands(entityPlayer.getGameProfile())) {
               return false;
            }

            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtTagCompound.copy();
            tileEntity.writeToNBT(nbtTagCompound);
            NBTTagCompound nbtTagCompound3 = (NBTTagCompound)itemStack.getTagCompound().getTag("BlockEntityTag");
            nbtTagCompound.merge(nbtTagCompound3);
            nbtTagCompound.setInteger("x", blockPos.getX());
            nbtTagCompound.setInteger("y", blockPos.getY());
            nbtTagCompound.setInteger("z", blockPos.getZ());
            if (!nbtTagCompound.equals(nbtTagCompound2)) {
               tileEntity.readFromNBT(nbtTagCompound);
               tileEntity.markDirty();
               return true;
            }
         }
      }

      return false;
   }
}
