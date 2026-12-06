package net.minecraft.client.player.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.IInteractionObject;

public class LocalBlockIntercommunication implements IInteractionObject {
   private String guiID;
   private IChatComponent displayName;

   @Override
   public String getName() {
      return this.displayName.getUnformattedText();
   }

   @Override
   public boolean hasCustomName() {
      return true;
   }

   @Override
   public String getGuiID() {
      return this.guiID;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      throw new UnsupportedOperationException();
   }

   public LocalBlockIntercommunication(String guiID, IChatComponent displayName) {
      this.guiID = guiID;
      this.displayName = displayName;
   }

   @Override
   public IChatComponent getDisplayName() {
      return this.displayName;
   }
}
