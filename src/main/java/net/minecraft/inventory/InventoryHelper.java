package net.minecraft.inventory;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class InventoryHelper {
   private static final Random RANDOM = new Random();

   public static void dropInventoryItems(World world, BlockPos blockPos, IInventory iInventory) {
      dropInventoryItems(world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), iInventory);
   }

   private static void spawnItemStack(World world, double d, double d2, double d3, ItemStack itemStack) {
      float f = RANDOM.nextFloat() * 0.8F + 0.1F;
      float f2 = RANDOM.nextFloat() * 0.8F + 0.1F;
      float f3 = RANDOM.nextFloat() * 0.8F + 0.1F;

      while (itemStack.stackSize > 0) {
         int n = RANDOM.nextInt(21) + 10;
         if (n > itemStack.stackSize) {
            n = itemStack.stackSize;
         }

         itemStack.stackSize -= n;
         EntityItem entityItem = new EntityItem(world, d + f, d2 + f2, d3 + f3, new ItemStack(itemStack.getItem(), n, itemStack.getMetadata()));
         if (itemStack.hasTagCompound()) {
            entityItem.getEntityItem().setTagCompound((NBTTagCompound)itemStack.getTagCompound().copy());
         }

         float f4 = 0.05F;
         entityItem.motionX = RANDOM.nextGaussian() * f4;
         entityItem.motionY = RANDOM.nextGaussian() * f4 + 0.2F;
         entityItem.motionZ = RANDOM.nextGaussian() * f4;
         world.spawnEntityInWorld(entityItem);
      }
   }

   public static void dropInventoryItems(World world, Entity entity, IInventory iInventory) {
      dropInventoryItems(world, entity.posX, entity.posY, entity.posZ, iInventory);
   }

   private static void dropInventoryItems(World world, double d, double d2, double d3, IInventory iInventory) {
      for (int i = 0; i < iInventory.getSizeInventory(); i++) {
         ItemStack itemStack = iInventory.getStackInSlot(i);
         if (itemStack != null) {
            spawnItemStack(world, d, d2, d3, itemStack);
         }
      }
   }
}
