package net.minecraft.inventory;

import java.util.Map;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;

public class ContainerRepair extends Container {
   private final EntityPlayer thePlayer;
   public int maximumCost;
   private final BlockPos selfPosition;
   private int materialCost;
   private final IInventory inputSlots;
   private final World theWorld;
   private final IInventory outputSlot = new InventoryCraftResult();
   private String repairedItemName;

   public ContainerRepair(InventoryPlayer inventoryPlayer, World world, EntityPlayer thePlayer) {
      this(inventoryPlayer, world, BlockPos.ORIGIN, thePlayer);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n == 2) {
            if (!this.mergeItemStack(stack, 3, 39, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
         } else if (n != 0 && n != 1) {
            if (n >= 3 && n < 39 && !this.mergeItemStack(stack, 0, 2, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 3, 39, false)) {
            return null;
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

   public static int materialCostOf(ContainerRepair containerRepair) {
      return containerRepair.materialCost;
   }

   public void updateRepairOutput() {
      ItemStack itemStack = this.inputSlots.getStackInSlot(0);
      this.maximumCost = 1;
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      if (itemStack == null) {
         this.outputSlot.setInventorySlotContents(0, null);
         this.maximumCost = 0;
      } else {
         ItemStack itemStack2 = itemStack.copy();
         ItemStack itemStack3 = this.inputSlots.getStackInSlot(1);
         Map map = EnchantmentHelper.getEnchantments(itemStack2);
         n2 = n2 + itemStack.getRepairCost() + (itemStack3 == null ? 0 : itemStack3.getRepairCost());
         this.materialCost = 0;
         if (itemStack3 != null) {
            boolean flag = itemStack3.getItem() == Items.enchanted_book && Items.enchanted_book.getEnchantments(itemStack3).tagCount() > 0;
            if (itemStack2.isItemStackDamageable() && itemStack2.getItem().getIsRepairable(itemStack, itemStack3)) {
               int n4 = Math.min(itemStack2.getItemDamage(), itemStack2.getMaxDamage() / 4);
               if (n4 <= 0) {
                  this.outputSlot.setInventorySlotContents(0, null);
                  this.maximumCost = 0;
                  return;
               }

               int n5;
               for (n5 = 0; n4 > 0 && n5 < itemStack3.stackSize; n5++) {
                  int n6 = itemStack2.getItemDamage() - n4;
                  itemStack2.setItemDamage(n6);
                  n++;
                  n4 = Math.min(itemStack2.getItemDamage(), itemStack2.getMaxDamage() / 4);
               }

               this.materialCost = n5;
            } else {
               if (!flag && (itemStack2.getItem() != itemStack3.getItem() || !itemStack2.isItemStackDamageable())) {
                  this.outputSlot.setInventorySlotContents(0, null);
                  this.maximumCost = 0;
                  return;
               }

               if (itemStack2.isItemStackDamageable() && !flag) {
                  int n7 = itemStack.getMaxDamage() - itemStack.getItemDamage();
                  int n8 = itemStack3.getMaxDamage() - itemStack3.getItemDamage();
                  int n9 = n8 + itemStack2.getMaxDamage() * 12 / 100;
                  int n10 = n7 + n9;
                  int n11 = itemStack2.getMaxDamage() - n10;
                  if (n11 < 0) {
                     n11 = 0;
                  }

                  if (n11 < itemStack2.getMetadata()) {
                     itemStack2.setItemDamage(n11);
                     n += 2;
                  }
               }

               Map map2 = EnchantmentHelper.getEnchantments(itemStack3);

               for (int n12 : (Iterable<Integer>) (map2.keySet())) {
                  Enchantment enchantment = Enchantment.getEnchantmentById(n12);
                  if (enchantment != null) {
                     int n13 = (Integer)map.getOrDefault(n12, 0);
                     int n14 = (Integer)map2.get(n12);
                     int n15;
                     if (n13 == n14) {
                        n15 = ++n14;
                     } else {
                        n15 = Math.max(n14, n13);
                     }

                     n14 = n15;
                     boolean flag2 = enchantment.canApply(itemStack);
                     if (this.thePlayer.capabilities.isCreativeMode() || itemStack.getItem() == Items.enchanted_book) {
                        flag2 = true;
                     }

                     for (int n16 : (Iterable<Integer>) (map.keySet())) {
                        if (n16 != n12 && !enchantment.canApplyTogether(Enchantment.getEnchantmentById(n16))) {
                           flag2 = false;
                           n++;
                        }
                     }

                     if (flag2) {
                        if (n15 > enchantment.getMaxLevel()) {
                           n14 = enchantment.getMaxLevel();
                        }

                        map.put(n12, n14);
                        int n17 = 0;
                        switch (enchantment.getWeight()) {
                           case 1:
                              n17 = 8;
                              break;
                           case 2:
                              n17 = 4;
                           case 3:
                           case 4:
                           case 6:
                           case 7:
                           case 8:
                           case 9:
                           default:
                              break;
                           case 5:
                              n17 = 2;
                              break;
                           case 10:
                              n17 = 1;
                        }

                        if (flag) {
                           n17 = Math.max(1, n17 / 2);
                        }

                        n += n17 * n14;
                     }
                  }
               }
            }
         }

         if (StringUtils.isBlank(this.repairedItemName)) {
            if (itemStack.hasDisplayName()) {
               n3 = 1;
               n += n3;
               itemStack2.clearCustomName();
            }
         } else if (!this.repairedItemName.equals(itemStack.getDisplayName())) {
            n3 = 1;
            n += n3;
            itemStack2.setStackDisplayName(this.repairedItemName);
         }

         this.maximumCost = n2 + n;
         if (n <= 0) {
            itemStack2 = null;
         }

         if (n3 == n && n3 > 0 && this.maximumCost >= 40) {
            this.maximumCost = 39;
         }

         if (this.maximumCost >= 40 && !this.thePlayer.capabilities.isCreativeMode()) {
            itemStack2 = null;
         }

         if (itemStack2 != null) {
            int repairCost = itemStack2.getRepairCost();
            if (itemStack3 != null && repairCost < itemStack3.getRepairCost()) {
               repairCost = itemStack3.getRepairCost();
            }

            repairCost = repairCost * 2 + 1;
            itemStack2.setRepairCost(repairCost);
            EnchantmentHelper.setEnchantments(map, itemStack2);
         }

         this.outputSlot.setInventorySlotContents(0, itemStack2);
         this.detectAndSendChanges();
      }
   }

   @Override
   public void updateProgressBar(int n, int n2) {
      if (n == 0) {
         this.maximumCost = n2;
      }
   }

   public void updateItemName(String string) {
      this.repairedItemName = string;
      if (this.getSlot(2).getHasStack()) {
         ItemStack stack = this.getSlot(2).getStack();
         if (StringUtils.isBlank(string)) {
            stack.clearCustomName();
         } else {
            stack.setStackDisplayName(this.repairedItemName);
         }
      }

      this.updateRepairOutput();
   }

   @Override
   public void onCraftMatrixChanged(IInventory iInventory) {
      super.onCraftMatrixChanged(iInventory);
      if (iInventory == this.inputSlots) {
         this.updateRepairOutput();
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.theWorld.getBlockState(this.selfPosition).getBlock() == Blocks.anvil
         && entityPlayer.getDistanceSq(this.selfPosition.getX() + 0.5, this.selfPosition.getY() + 0.5, this.selfPosition.getZ() + 0.5) <= 64.0;
   }

   public static IInventory inputSlotsOf(ContainerRepair containerRepair) {
      return containerRepair.inputSlots;
   }

   public ContainerRepair(InventoryPlayer inventoryPlayer, final World world, final BlockPos blockPos, EntityPlayer thePlayer) {
      this.inputSlots = new InventoryBasic("Repair", true, 2) {
         @Override
         public void markDirty() {
            super.markDirty();
            ContainerRepair.this.onCraftMatrixChanged(this);
         }
      };
      this.selfPosition = blockPos;
      this.theWorld = world;
      this.thePlayer = thePlayer;
      this.addSlotToContainer(new Slot(this.inputSlots, 0, 27, 47));
      this.addSlotToContainer(new Slot(this.inputSlots, 1, 76, 47));
      this.addSlotToContainer(
         new Slot(this.outputSlot, 2, 134, 47) {
            @Override
            public boolean canTakeStack(EntityPlayer entityPlayer) {
               return (entityPlayer.capabilities.isCreativeMode() || entityPlayer.experienceLevel >= ContainerRepair.this.maximumCost)
                  && ContainerRepair.this.maximumCost > 0
                  && this.getHasStack();
            }

            @Override
            public boolean isItemValid(ItemStack itemStack) {
               return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer entityPlayer3, ItemStack itemStack2) {
               if (!entityPlayer3.capabilities.isCreativeMode()) {
                  entityPlayer3.addExperienceLevel(-ContainerRepair.this.maximumCost);
               }

               ContainerRepair.inputSlotsOf(ContainerRepair.this).setInventorySlotContents(0, null);
               if (ContainerRepair.materialCostOf(ContainerRepair.this) > 0) {
                  ItemStack itemStack3 = ContainerRepair.inputSlotsOf(ContainerRepair.this).getStackInSlot(1);
                  if (itemStack3 != null && itemStack3.stackSize > ContainerRepair.materialCostOf(ContainerRepair.this)) {
                     itemStack3.stackSize = itemStack3.stackSize - ContainerRepair.materialCostOf(ContainerRepair.this);
                     ContainerRepair.inputSlotsOf(ContainerRepair.this).setInventorySlotContents(1, itemStack3);
                  } else {
                     ContainerRepair.inputSlotsOf(ContainerRepair.this).setInventorySlotContents(1, null);
                  }
               } else {
                  ContainerRepair.inputSlotsOf(ContainerRepair.this).setInventorySlotContents(1, null);
               }

               ContainerRepair.this.maximumCost = 0;
               IBlockState iBlockState = world.getBlockState(blockPos);
               if (!entityPlayer3.capabilities.isCreativeMode() && !world.isRemote && iBlockState.getBlock() == Blocks.anvil && entityPlayer3.getRNG().nextFloat() < 0.12F) {
                  int n = (Integer)iBlockState.getValue(BlockAnvil.DAMAGE);
                  if (++n > 2) {
                     world.setBlockToAir(blockPos);
                     world.playAuxSFX(1020, blockPos, 0);
                  } else {
                     world.setBlockState(blockPos, iBlockState.withProperty(BlockAnvil.DAMAGE, n), 2);
                     world.playAuxSFX(1021, blockPos, 0);
                  }
               } else if (!world.isRemote) {
                  world.playAuxSFX(1021, blockPos, 0);
               }
            }
         }
      );

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, k, 8 + k * 18, 142));
      }
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      if (!this.theWorld.isRemote) {
         for (int i = 0; i < this.inputSlots.getSizeInventory(); i++) {
            ItemStack itemStack = this.inputSlots.removeStackFromSlot(i);
            if (itemStack != null) {
               entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
            }
         }
      }
   }

   @Override
   public void onCraftGuiOpened(ICrafting iCrafting) {
      super.onCraftGuiOpened(iCrafting);
      iCrafting.sendProgressBarUpdate(this, 0, this.maximumCost);
   }
}
