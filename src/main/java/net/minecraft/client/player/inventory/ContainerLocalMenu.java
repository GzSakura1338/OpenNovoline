package net.minecraft.client.player.inventory;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.LockCode;

public class ContainerLocalMenu extends InventoryBasic implements ILockableContainer {
   private Map<Integer, Integer> fields = Maps.<Integer, Integer>newHashMap();
   private String guiID;

   public ContainerLocalMenu(String guiID, IChatComponent iChatComponent, int n) {
      super(iChatComponent, n);
      this.guiID = guiID;
   }

   @Override
   public LockCode getLockCode() {
      return LockCode.EMPTY_CODE;
   }

   @Override
   public boolean isLocked() {
      return false;
   }

   @Override
   public void setLockCode(LockCode lockCode) {
   }

   @Override
   public int getField(int n) {
      return this.fields.containsKey(n) ? (Integer)this.fields.get(n) : 0;
   }

   @Override
   public String getGuiID() {
      return this.guiID;
   }

   @Override
   public void setField(int n, int n2) {
      this.fields.put(n, n2);
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int getFieldCount() {
      return this.fields.size();
   }
}
