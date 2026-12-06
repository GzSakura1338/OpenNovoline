package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemFirework extends Item {
   @Override
   public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean flag) {
      if (itemStack.hasTagCompound()) {
         NBTTagCompound nbtTagCompound = itemStack.getTagCompound().getCompoundTag("Fireworks");
         if (nbtTagCompound != null) {
            if (nbtTagCompound.hasKey("Flight", 99)) {
               list.add(StatCollector.translateToLocal("item.fireworks.flight") + " " + nbtTagCompound.getByte("Flight"));
            }

            NBTTagList nbtTagList = nbtTagCompound.getTagList("Explosions", 10);
            if (nbtTagList != null && nbtTagList.tagCount() > 0) {
               for (int i = 0; i < nbtTagList.tagCount(); i++) {
                  NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
                  ArrayList arrayList = Lists.newArrayList();
                  ItemFireworkCharge.addExplosionInfo(nbtTagCompound2, arrayList);
                  if (!arrayList.isEmpty()) {
                     for (int j = 1; j < arrayList.size(); j++) {
                        arrayList.set(j, "  " + (String)arrayList.get(j));
                     }

                     list.addAll(arrayList);
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean onItemUse(ItemStack itemStack, EntityPlayer entityPlayer, World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!world.isRemote) {
         EntityFireworkRocket entityFireworkRocket = new EntityFireworkRocket(world, blockPos.getX() + f, blockPos.getY() + f2, blockPos.getZ() + f3, itemStack);
         world.spawnEntityInWorld(entityFireworkRocket);
         if (!entityPlayer.capabilities.isCreativeMode()) {
            itemStack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }
}
