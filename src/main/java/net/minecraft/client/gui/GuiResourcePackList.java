package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.util.EnumChatFormatting;

public abstract class GuiResourcePackList extends GuiListExtended {
   public final Minecraft mc;
   public final List<ResourcePackListEntry> entries;

   public List<ResourcePackListEntry> getList() {
      return this.entries;
   }

   @Override
   public int getScrollBarX() {
      return this.right - 6;
   }

   @Override
   public int getSize() {
      return this.getList().size();
   }

   public ResourcePackListEntry getListEntry(int n) {
      return (ResourcePackListEntry)this.getList().get(n);
   }

   @Override
   public int getListWidth() {
      return this.width;
   }

   public abstract String getListHeader();

   @Override
   public void drawListHeader(int n, int n2, Tessellator tessellator) {
      String string = EnumChatFormatting.UNDERLINE + "" + EnumChatFormatting.BOLD + this.getListHeader();
      this.mc
         .fontRendererObj
         .drawString(string, n + this.width / 2 - this.mc.fontRendererObj.calculateNumber(string) / 2, Math.min(this.top + 3, n2), 16777215);
   }

   public GuiResourcePackList(Minecraft mc2, int n, int height, List<ResourcePackListEntry> entries) {
      super(mc2, n, height, 32, height - 55 + 4, 36);
      this.mc = mc2;
      this.entries = entries;
      this.showListBackground = false;
      this.setHasListHeader(true, (int)(mc2.fontRendererObj.getHeight() * 1.5F));
   }
}
