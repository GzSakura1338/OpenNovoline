package net.minecraft.inventory;

import net.minecraft.util.IChatComponent;

public class AnimalChest extends InventoryBasic {
   public AnimalChest(String inventoryTitle, int n) {
      super(inventoryTitle, false, n);
   }

   public AnimalChest(IChatComponent iChatComponent, int n) {
      super(iChatComponent, n);
   }
}
