package net.minecraft.inventory;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

public abstract class Container {
   private static int dragEvent;
   public int windowId;
   private int dragMode;
   public List<Slot> inventorySlots;
   private short transactionID;
   public List<ItemStack> inventoryItemStacks = Lists.<ItemStack>newArrayList();
   private final Set<EntityPlayer> playerList;
   public List<ICrafting> crafters;
   private final Set<Slot> dragSlots;

   public void putStacksInSlots(ItemStack[] itemStackArray) {
      for (int i = 0; i < itemStackArray.length; i++) {
         this.getSlot(i).putStack(itemStackArray[i]);
      }
   }

   public List<ItemStack> getInventory() {
      ArrayList arrayList = Lists.newArrayList();

      for (Slot slot : this.inventorySlots) {
         arrayList.add(slot.getStack());
      }

      return arrayList;
   }

   public boolean canDragIntoSlot(Slot slot) {
      return true;
   }

   public void retrySlotClick(int n, int n2, boolean flag, EntityPlayer entityPlayer) {
      this.slotClick(n, n2, 1, entityPlayer);
   }

   public void onCraftMatrixChanged(IInventory iInventory) {
      this.detectAndSendChanges();
   }

   public ItemStack slotClick(int n, int n2, int n3, EntityPlayer entityPlayer) {
      ItemStack itemStack = null;
      InventoryPlayer inventoryPlayer = entityPlayer.inventory;
      if (n3 == 5) {
         int n4 = dragEvent;
         dragEvent = n2 & 3;
         if ((n4 != 1 || dragEvent != 2) && n4 != dragEvent) {
            this.resetDrag();
         } else if (inventoryPlayer.getItemStack() == null) {
            this.resetDrag();
         } else if (dragEvent == 0) {
            this.dragMode = n2 >> 2 & 3;
            if (isValidDragMode(this.dragMode, entityPlayer)) {
               dragEvent = 1;
               this.dragSlots.clear();
            } else {
               this.resetDrag();
            }
         } else if (dragEvent == 1) {
            Slot slot = (Slot)this.inventorySlots.get(n);
            if (slot != null
               && canAddItemToSlot(slot, inventoryPlayer.getItemStack(), true)
               && slot.isItemValid(inventoryPlayer.getItemStack())
               && inventoryPlayer.getItemStack().stackSize > this.dragSlots.size()
               && this.canDragIntoSlot(slot)) {
               this.dragSlots.add(slot);
            }
         } else if (dragEvent == 2) {
            if (!this.dragSlots.isEmpty()) {
               ItemStack itemStack2 = inventoryPlayer.getItemStack().copy();
               int n5 = inventoryPlayer.getItemStack().stackSize;

               for (Slot slot2 : this.dragSlots) {
                  if (slot2 != null
                     && canAddItemToSlot(slot2, inventoryPlayer.getItemStack(), true)
                     && slot2.isItemValid(inventoryPlayer.getItemStack())
                     && inventoryPlayer.getItemStack().stackSize >= this.dragSlots.size()
                     && this.canDragIntoSlot(slot2)) {
                     ItemStack itemStack3 = itemStack2.copy();
                     int n6 = slot2.getHasStack() ? slot2.getStack().stackSize : 0;
                     computeStackSize(this.dragSlots, this.dragMode, itemStack3, n6);
                     if (itemStack3.stackSize > itemStack3.getMaxStackSize()) {
                        itemStack3.stackSize = itemStack3.getMaxStackSize();
                     }

                     if (itemStack3.stackSize > slot2.getItemStackLimit(itemStack3)) {
                        itemStack3.stackSize = slot2.getItemStackLimit(itemStack3);
                     }

                     n5 -= itemStack3.stackSize - n6;
                     slot2.putStack(itemStack3);
                  }
               }

               itemStack2.stackSize = n5;
               if (itemStack2.stackSize <= 0) {
                  itemStack2 = null;
               }

               inventoryPlayer.setItemStack(itemStack2);
            }

            this.resetDrag();
         } else {
            this.resetDrag();
         }
      } else if (dragEvent != 0) {
         this.resetDrag();
      } else if ((n3 == 0 || n3 == 1) && (n2 == 0 || n2 == 1)) {
         if (n == -999) {
            if (inventoryPlayer.getItemStack() != null) {
               if (n2 == 0) {
                  entityPlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack(), true);
                  inventoryPlayer.setItemStack(null);
               }

               if (n2 == 1) {
                  entityPlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack().splitStack(1), true);
                  if (inventoryPlayer.getItemStack().stackSize == 0) {
                     inventoryPlayer.setItemStack(null);
                  }
               }
            }
         } else if (n3 == 1) {
            if (n < 0) {
               return null;
            }

            Slot slot3 = (Slot)this.inventorySlots.get(n);
            if (slot3 != null && slot3.canTakeStack(entityPlayer)) {
               ItemStack itemStack4 = this.transferStackInSlot(entityPlayer, n);
               if (itemStack4 != null) {
                  Item item = itemStack4.getItem();
                  itemStack = itemStack4.copy();
                  if (slot3.getStack() != null && slot3.getStack().getItem() == item) {
                     this.retrySlotClick(n, n2, true, entityPlayer);
                  }
               }
            }
         } else {
            if (n < 0) {
               return null;
            }

            Slot slot4 = (Slot)this.inventorySlots.get(n);
            if (slot4 != null) {
               ItemStack itemStack5 = slot4.getStack();
               ItemStack itemStack6 = inventoryPlayer.getItemStack();
               if (itemStack5 != null) {
                  itemStack = itemStack5.copy();
               }

               if (itemStack5 == null) {
                  if (itemStack6 != null && slot4.isItemValid(itemStack6)) {
                     int n7 = n2 == 0 ? itemStack6.stackSize : 1;
                     if (n7 > slot4.getItemStackLimit(itemStack6)) {
                        n7 = slot4.getItemStackLimit(itemStack6);
                     }

                     if (itemStack6.stackSize >= n7) {
                        slot4.putStack(itemStack6.splitStack(n7));
                     }

                     if (itemStack6.stackSize == 0) {
                        inventoryPlayer.setItemStack(null);
                     }
                  }
               } else if (slot4.canTakeStack(entityPlayer)) {
                  if (itemStack6 == null) {
                     int n8 = n2 == 0 ? itemStack5.stackSize : (itemStack5.stackSize + 1) / 2;
                     ItemStack itemStack7 = slot4.decrStackSize(n8);
                     inventoryPlayer.setItemStack(itemStack7);
                     if (itemStack5.stackSize == 0) {
                        slot4.putStack(null);
                     }

                     slot4.onPickupFromSlot(entityPlayer, inventoryPlayer.getItemStack());
                  } else if (slot4.isItemValid(itemStack6)) {
                     if (itemStack5.getItem() == itemStack6.getItem() && itemStack5.getMetadata() == itemStack6.getMetadata() && ItemStack.areItemStackTagsEqual(itemStack5, itemStack6)) {
                        int n9 = n2 == 0 ? itemStack6.stackSize : 1;
                        if (n9 > slot4.getItemStackLimit(itemStack6) - itemStack5.stackSize) {
                           n9 = slot4.getItemStackLimit(itemStack6) - itemStack5.stackSize;
                        }

                        if (n9 > itemStack6.getMaxStackSize() - itemStack5.stackSize) {
                           n9 = itemStack6.getMaxStackSize() - itemStack5.stackSize;
                        }

                        itemStack6.splitStack(n9);
                        if (itemStack6.stackSize == 0) {
                           inventoryPlayer.setItemStack(null);
                        }

                        itemStack5.stackSize += n9;
                     } else if (itemStack6.stackSize <= slot4.getItemStackLimit(itemStack6)) {
                        slot4.putStack(itemStack6);
                        inventoryPlayer.setItemStack(itemStack5);
                     }
                  } else if (itemStack5.getItem() == itemStack6.getItem()
                     && itemStack6.getMaxStackSize() > 1
                     && (!itemStack5.getHasSubtypes() || itemStack5.getMetadata() == itemStack6.getMetadata())
                     && ItemStack.areItemStackTagsEqual(itemStack5, itemStack6)) {
                     int n10 = itemStack5.stackSize;
                     if (n10 > 0 && n10 + itemStack6.stackSize <= itemStack6.getMaxStackSize()) {
                        itemStack6.stackSize += n10;
                        itemStack5 = slot4.decrStackSize(n10);
                        if (itemStack5.stackSize == 0) {
                           slot4.putStack(null);
                        }

                        slot4.onPickupFromSlot(entityPlayer, inventoryPlayer.getItemStack());
                     }
                  }
               }

               slot4.onSlotChanged();
            }
         }
      } else if (n3 == 2 && n2 >= 0 && n2 < 9) {
         Slot slot5 = (Slot)this.inventorySlots.get(n);
         if (slot5.canTakeStack(entityPlayer)) {
            ItemStack itemStack8 = inventoryPlayer.getStackInSlot(n2);
            boolean flag = itemStack8 == null || slot5.inventory == inventoryPlayer && slot5.isItemValid(itemStack8);
            int n11 = -1;
            if (!flag) {
               n11 = inventoryPlayer.getFirstEmptyStack();
               flag |= n11 > -1;
            }

            if (slot5.getHasStack() && flag) {
               ItemStack stack = slot5.getStack();
               inventoryPlayer.setInventorySlotContents(n2, stack.copy());
               if ((slot5.inventory != inventoryPlayer || !slot5.isItemValid(itemStack8)) && itemStack8 != null) {
                  if (n11 > -1) {
                     inventoryPlayer.addItemStackToInventory(itemStack8);
                     slot5.decrStackSize(stack.stackSize);
                     slot5.putStack(null);
                     slot5.onPickupFromSlot(entityPlayer, stack);
                  }
               } else {
                  slot5.decrStackSize(stack.stackSize);
                  slot5.putStack(itemStack8);
                  slot5.onPickupFromSlot(entityPlayer, stack);
               }
            } else if (!slot5.getHasStack() && itemStack8 != null && slot5.isItemValid(itemStack8)) {
               inventoryPlayer.setInventorySlotContents(n2, null);
               slot5.putStack(itemStack8);
            }
         }
      } else if (n3 == 3 && entityPlayer.capabilities.isCreativeMode() && inventoryPlayer.getItemStack() == null && n >= 0) {
         Slot slot6 = (Slot)this.inventorySlots.get(n);
         if (slot6 != null && slot6.getHasStack()) {
            ItemStack itemStack10 = slot6.getStack().copy();
            itemStack10.stackSize = itemStack10.getMaxStackSize();
            inventoryPlayer.setItemStack(itemStack10);
         }
      } else if (n3 == 4 && inventoryPlayer.getItemStack() == null && n >= 0) {
         Slot slot7 = (Slot)this.inventorySlots.get(n);
         if (slot7 != null && slot7.getHasStack() && slot7.canTakeStack(entityPlayer)) {
            ItemStack itemStack11 = slot7.decrStackSize(n2 == 0 ? 1 : slot7.getStack().stackSize);
            slot7.onPickupFromSlot(entityPlayer, itemStack11);
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack11, true);
         }
      } else if (n3 == 6 && n >= 0) {
         Slot slot8 = (Slot)this.inventorySlots.get(n);
         ItemStack itemStack12 = inventoryPlayer.getItemStack();
         if (itemStack12 != null && (slot8 == null || !slot8.getHasStack() || !slot8.canTakeStack(entityPlayer))) {
            int n12 = n2 == 0 ? 0 : this.inventorySlots.size() - 1;
            int n13 = n2 == 0 ? 1 : -1;

            for (int i = 0; i < 2; i++) {
               for (int j = n12; j >= 0 && j < this.inventorySlots.size() && itemStack12.stackSize < itemStack12.getMaxStackSize(); j += n13) {
                  Slot slot9 = (Slot)this.inventorySlots.get(j);
                  if (slot9.getHasStack()
                     && canAddItemToSlot(slot9, itemStack12, true)
                     && slot9.canTakeStack(entityPlayer)
                     && this.canMergeSlot(itemStack12, slot9)
                     && (i != 0 || slot9.getStack().stackSize != slot9.getStack().getMaxStackSize())) {
                     int n14 = Math.min(itemStack12.getMaxStackSize() - itemStack12.stackSize, slot9.getStack().stackSize);
                     ItemStack itemStack13 = slot9.decrStackSize(n14);
                     itemStack12.stackSize += n14;
                     if (itemStack13.stackSize <= 0) {
                        slot9.putStack(null);
                     }

                     slot9.onPickupFromSlot(entityPlayer, itemStack13);
                  }
               }
            }
         }

         this.detectAndSendChanges();
      }

      return itemStack;
   }

   public static boolean canAddItemToSlot(Slot slot, ItemStack itemStack, boolean flag) {
      boolean flag2 = slot == null || !slot.getHasStack();
      if (slot != null && slot.getHasStack() && itemStack != null && itemStack.isItemEqual(slot.getStack()) && ItemStack.areItemStackTagsEqual(slot.getStack(), itemStack)) {
         int n = flag ? 0 : itemStack.stackSize;
         flag2 |= slot.getStack().stackSize + n <= itemStack.getMaxStackSize();
      }

      return flag2;
   }

   public void detectAndSendChanges() {
      for (int i = 0; i < this.inventorySlots.size(); i++) {
         ItemStack stack = ((Slot)this.inventorySlots.get(i)).getStack();
         ItemStack itemStack = (ItemStack)this.inventoryItemStacks.get(i);
         if (!ItemStack.areItemStacksEqual(itemStack, stack)) {
            itemStack = stack == null ? null : stack.copy();
            this.inventoryItemStacks.set(i, itemStack);

            for (ICrafting iCrafting : this.crafters) {
               iCrafting.sendSlotContents(this, i, itemStack);
            }
         }
      }
   }

   public boolean getCanCraft(EntityPlayer entityPlayer) {
      return !this.playerList.contains(entityPlayer);
   }

   public Slot getSlot(int n) {
      return (Slot)this.inventorySlots.get(n);
   }

   public static int calcRedstoneFromInventory(IInventory iInventory) {
      if (iInventory == null) {
         return 0;
      } else {
         int n = 0;
         float f = 0.0F;

         for (int i = 0; i < iInventory.getSizeInventory(); i++) {
            ItemStack itemStack = iInventory.getStackInSlot(i);
            if (itemStack != null) {
               f += (float)itemStack.stackSize / Math.min(iInventory.getInventoryStackLimit(), itemStack.getMaxStackSize());
               n++;
            }
         }

         f /= iInventory.getSizeInventory();
         return MathHelper.floor_float(f * 14.0F) + (n > 0 ? 1 : 0);
      }
   }

   public abstract boolean canInteractWith(EntityPlayer entityPlayer);

   public boolean mergeItemStack(ItemStack itemStack, int n, int n2, boolean flag) {
      boolean flag2 = false;
      int n3 = n;
      if (flag) {
         n3 = n2 - 1;
      }

      if (itemStack.isStackable()) {
         while (itemStack.stackSize > 0 && (!flag && n3 < n2 || flag && n3 >= n)) {
            Slot slot = (Slot)this.inventorySlots.get(n3);
            ItemStack itemStack2 = slot.getStack();
            if (itemStack2 != null
               && itemStack2.getItem() == itemStack.getItem()
               && (!itemStack.getHasSubtypes() || itemStack.getMetadata() == itemStack2.getMetadata())
               && ItemStack.areItemStackTagsEqual(itemStack, itemStack2)) {
               int n4 = itemStack2.stackSize + itemStack.stackSize;
               if (n4 <= itemStack.getMaxStackSize()) {
                  itemStack.stackSize = 0;
                  itemStack2.stackSize = n4;
                  slot.onSlotChanged();
                  flag2 = true;
               } else if (itemStack2.stackSize < itemStack.getMaxStackSize()) {
                  itemStack.stackSize = itemStack.stackSize - (itemStack.getMaxStackSize() - itemStack2.stackSize);
                  itemStack2.stackSize = itemStack.getMaxStackSize();
                  slot.onSlotChanged();
                  flag2 = true;
               }
            }

            if (flag) {
               n3--;
            } else {
               n3++;
            }
         }
      }

      if (itemStack.stackSize > 0) {
         if (flag) {
            n3 = n2 - 1;
         } else {
            n3 = n;
         }

         while (!flag && n3 < n2 || flag && n3 >= n) {
            Slot slot2 = (Slot)this.inventorySlots.get(n3);
            ItemStack stack = slot2.getStack();
            if (stack == null) {
               slot2.putStack(itemStack.copy());
               slot2.onSlotChanged();
               itemStack.stackSize = 0;
               flag2 = true;
               break;
            }

            if (flag) {
               n3--;
            } else {
               n3++;
            }
         }
      }

      return flag2;
   }

   public boolean enchantItem(EntityPlayer entityPlayer, int n) {
      return false;
   }

   public static int calcRedstone(TileEntity tileEntity) {
      return tileEntity instanceof IInventory ? calcRedstoneFromInventory((IInventory)tileEntity) : 0;
   }

   public Slot addSlotToContainer(Slot slot) {
      slot.slotNumber = this.inventorySlots.size();
      this.inventorySlots.add(slot);
      this.inventoryItemStacks.add(null);
      return slot;
   }

   public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
      return true;
   }

   public void setCanCraft(EntityPlayer entityPlayer, boolean flag) {
      if (flag) {
         this.playerList.remove(entityPlayer);
      } else {
         this.playerList.add(entityPlayer);
      }
   }

   public Slot getSlotFromInventory(IInventory iInventory, int n) {
      for (Slot slot : this.inventorySlots) {
         if (slot.isHere(iInventory, n)) {
            return slot;
         }
      }

      return null;
   }

   public Container() {
      this.inventorySlots = Lists.<Slot>newArrayList();
      this.dragMode = -1;
      this.dragSlots = Sets.<Slot>newHashSet();
      this.crafters = Lists.<ICrafting>newArrayList();
      this.playerList = Sets.<EntityPlayer>newHashSet();
   }

   public void resetDrag() {
      dragEvent = 0;
      this.dragSlots.clear();
   }

   public short getNumber() {
      this.transactionID++;
      return this.transactionID;
   }

   public static void computeStackSize(Set<Slot> set, int n, ItemStack itemStack, int n2) {
      switch (n) {
         case 0:
            itemStack.stackSize = MathHelper.floor_float((float)itemStack.stackSize / set.size());
            break;
         case 1:
            itemStack.stackSize = 1;
            break;
         case 2:
            itemStack.stackSize = itemStack.getItem().getItemStackLimit();
      }

      itemStack.stackSize += n2;
   }

   public static int getQuickcraftMask(int n, int n2) {
      return n & 3 | (n2 & 3) << 2;
   }

   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      Slot slot = (Slot)this.inventorySlots.get(n);
      return slot != null ? slot.getStack() : null;
   }

   public void putStackInSlot(int n, ItemStack itemStack) {
      this.getSlot(n).putStack(itemStack);
   }

   public void onCraftGuiOpened(ICrafting iCrafting) {
      if (this.crafters.contains(iCrafting)) {
         throw new IllegalArgumentException("Listener already listening");
      } else {
         this.crafters.add(iCrafting);
         iCrafting.updateCraftingInventory(this, this.getInventory());
         this.detectAndSendChanges();
      }
   }

   public void updateProgressBar(int n, int n2) {
   }

   public void onContainerClosed(EntityPlayer entityPlayer) {
      InventoryPlayer inventoryPlayer = entityPlayer.inventory;
      if (inventoryPlayer.getItemStack() != null) {
         entityPlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack(), false);
         inventoryPlayer.setItemStack(null);
      }
   }

   public void removeCraftingFromCrafters(ICrafting iCrafting) {
      this.crafters.remove(iCrafting);
   }

   public static boolean isValidDragMode(int n, EntityPlayer entityPlayer) {
      return n == 0 || n == 1 || n == 2 && entityPlayer.capabilities.isCreativeMode();
   }
}
