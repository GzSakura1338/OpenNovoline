package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;

public class WeightedRandomChestContent extends WeightedRandom.Item {
   private ItemStack theItemId;
   private int minStackSize;
   private int maxStackSize;

   public WeightedRandomChestContent(Item item, int n, int minStackSize, int maxStackSize, int itemWeight) {
      super(itemWeight);
      this.theItemId = new ItemStack(item, 1, n);
      this.minStackSize = minStackSize;
      this.maxStackSize = maxStackSize;
   }

   public static List<WeightedRandomChestContent> copyWithAddition(List<WeightedRandomChestContent> list, WeightedRandomChestContent... weightedRandomChestContentArray) {
      ArrayList arrayList = Lists.newArrayList(list);
      Collections.addAll(arrayList, weightedRandomChestContentArray);
      return arrayList;
   }

   public WeightedRandomChestContent(ItemStack theItemId, int minStackSize, int maxStackSize, int itemWeight) {
      super(itemWeight);
      this.theItemId = theItemId;
      this.minStackSize = minStackSize;
      this.maxStackSize = maxStackSize;
   }

   public static void generateDispenserContents(Random random, List<WeightedRandomChestContent> list, TileEntityDispenser tileEntityDispenser, int n) {
      for (int i = 0; i < n; i++) {
         WeightedRandomChestContent weightedRandomChestContent = WeightedRandom.getRandomItem(random, list);
         int n2 = weightedRandomChestContent.minStackSize + random.nextInt(weightedRandomChestContent.maxStackSize - weightedRandomChestContent.minStackSize + 1);
         if (weightedRandomChestContent.theItemId.getMaxStackSize() >= n2) {
            ItemStack itemStack = weightedRandomChestContent.theItemId.copy();
            itemStack.stackSize = n2;
            tileEntityDispenser.setInventorySlotContents(random.nextInt(tileEntityDispenser.getSizeInventory()), itemStack);
         } else {
            for (int j = 0; j < n2; j++) {
               ItemStack itemStack2 = weightedRandomChestContent.theItemId.copy();
               itemStack2.stackSize = 1;
               tileEntityDispenser.setInventorySlotContents(random.nextInt(tileEntityDispenser.getSizeInventory()), itemStack2);
            }
         }
      }
   }

   public static void generateChestContents(Random random, List<WeightedRandomChestContent> list, IInventory iInventory, int n) {
      for (int i = 0; i < n; i++) {
         WeightedRandomChestContent weightedRandomChestContent = WeightedRandom.getRandomItem(random, list);
         int n2 = weightedRandomChestContent.minStackSize + random.nextInt(weightedRandomChestContent.maxStackSize - weightedRandomChestContent.minStackSize + 1);
         if (weightedRandomChestContent.theItemId.getMaxStackSize() >= n2) {
            ItemStack itemStack = weightedRandomChestContent.theItemId.copy();
            itemStack.stackSize = n2;
            iInventory.setInventorySlotContents(random.nextInt(iInventory.getSizeInventory()), itemStack);
         } else {
            for (int j = 0; j < n2; j++) {
               ItemStack itemStack2 = weightedRandomChestContent.theItemId.copy();
               itemStack2.stackSize = 1;
               iInventory.setInventorySlotContents(random.nextInt(iInventory.getSizeInventory()), itemStack2);
            }
         }
      }
   }
}
