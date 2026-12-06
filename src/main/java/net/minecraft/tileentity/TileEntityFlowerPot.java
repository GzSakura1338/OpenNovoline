package net.minecraft.tileentity;

import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.ResourceLocation;

public class TileEntityFlowerPot extends TileEntity {
   private Item flowerPotItem;
   private int flowerPotData;

   public void setFlowerPotData(Item item, int n) {
      this.flowerPotItem = item;
      this.flowerPotData = n;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("Item", 8)) {
         this.flowerPotItem = Item.getByNameOrId(nbtTagCompound.getString("Item"));
      } else {
         this.flowerPotItem = Item.getItemById(nbtTagCompound.getInteger("Item"));
      }

      this.flowerPotData = nbtTagCompound.getInteger("Data");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      ResourceLocation resourceLocation = Item.itemRegistry.getNameForObject(this.flowerPotItem);
      nbtTagCompound.setString("Item", resourceLocation == null ? "" : resourceLocation.toString());
      nbtTagCompound.setInteger("Data", this.flowerPotData);
   }

   public TileEntityFlowerPot(Item flowerPotItem, int flowerPotData) {
      this.flowerPotItem = flowerPotItem;
      this.flowerPotData = flowerPotData;
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      this.writeToNBT(nbtTagCompound);
      nbtTagCompound.removeTag("Item");
      nbtTagCompound.setInteger("Item", Item.getIdFromItem(this.flowerPotItem));
      return new S35PacketUpdateTileEntity(this.pos, 5, nbtTagCompound);
   }

   public Item getFlowerPotItem() {
      return this.flowerPotItem;
   }

   public int getFlowerPotData() {
      return this.flowerPotData;
   }

   public TileEntityFlowerPot() {
   }
}
