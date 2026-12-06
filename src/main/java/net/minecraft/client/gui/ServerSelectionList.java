package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector$LanServer;

public class ServerSelectionList extends GuiListExtended {
   private final GuiMultiplayer owner;
   private final GuiListExtended.IGuiListEntry lanScanEntry;
   private final List<ServerListEntryLanDetected> serverListLan;
   private final List<ServerListEntryNormal> serverListInternet = Lists.<ServerListEntryNormal>newArrayList();
   private int selectedSlotIndex;

   @Override
   public int getSize() {
      return this.serverListInternet.size() + 1 + this.serverListLan.size();
   }

   @Override
   public int getListWidth() {
      return super.getListWidth() + 85;
   }

   public void updateServerList(ServerList serverList) {
      this.serverListInternet.clear();

      for (int i = 0; i < serverList.countServers(); i++) {
         this.serverListInternet.add(new ServerListEntryNormal(this.owner, serverList.getServerData(i)));
      }
   }

   @Override
   public GuiListExtended.IGuiListEntry getListEntry(int n) {
      if (n < this.serverListInternet.size()) {
         return (GuiListExtended.IGuiListEntry)this.serverListInternet.get(n);
      } else {
         n -= this.serverListInternet.size();
         return n == 0 ? this.lanScanEntry : (GuiListExtended.IGuiListEntry)this.serverListLan.get(--n);
      }
   }

   public void setSelectedSlotIndex(int n) {
      this.selectedSlotIndex = n;
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 30;
   }

   @Override
   public boolean isSelected(int n) {
      return n == this.selectedSlotIndex;
   }

   public int getSelectedSlotIndex() {
      return this.selectedSlotIndex;
   }

   public ServerSelectionList(GuiMultiplayer owner, Minecraft mc2, int n, int height, int top, int bottom, int slotHeight) {
      super(mc2, n, height, top, bottom, slotHeight);
      this.serverListLan = Lists.<ServerListEntryLanDetected>newArrayList();
      this.lanScanEntry = new ServerListEntryLanScan();
      this.selectedSlotIndex = -1;
      this.owner = owner;
   }

   public void updateLanServers(List<LanServerDetector$LanServer> list) {
      this.serverListLan.clear();

      for (LanServerDetector$LanServer lanServerDetector$LanServer : list) {
         this.serverListLan.add(new ServerListEntryLanDetected(this.owner, lanServerDetector$LanServer));
      }
   }
}
