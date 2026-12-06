package net.minecraft.client.resources;

import net.minecraft.client.gui.GuiScreenResourcePacks;

public class ResourcePackListEntryFound extends ResourcePackListEntry {
   private final ResourcePackRepository.Entry resourcePackEntry;

   @Override
   public String getName() {
      return this.resourcePackEntry.getResourcePackName();
   }

   public ResourcePackListEntryFound(GuiScreenResourcePacks resourcePacksGUI, ResourcePackRepository.Entry resourcePackEntry) {
      super(resourcePacksGUI);
      this.resourcePackEntry = resourcePackEntry;
   }

   @Override
   public String getDescription() {
      return this.resourcePackEntry.getTexturePackDescription();
   }

   @Override
   public int getCompatibility() {
      return this.resourcePackEntry.getCompatibility();
   }

   @Override
   public void bindTexture() {
      this.resourcePackEntry.bindTexturePackIcon(this.mc.getTextureManager());
   }

   public ResourcePackRepository.Entry getResourcePackEntry() {
      return this.resourcePackEntry;
   }
}
