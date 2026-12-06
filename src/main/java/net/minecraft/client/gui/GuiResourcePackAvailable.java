package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;

public class GuiResourcePackAvailable extends GuiResourcePackList {
   public GuiResourcePackAvailable(Minecraft mc2, int n, int height, List<ResourcePackListEntry> entries) {
      super(mc2, n, height, entries);
   }

   @Override
   public String getListHeader() {
      return I18n.format("resourcePack.available.title");
   }
}
