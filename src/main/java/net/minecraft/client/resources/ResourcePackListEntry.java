package net.minecraft.client.resources;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

public abstract class ResourcePackListEntry implements GuiListExtended.IGuiListEntry {
   private static final ResourceLocation RESOURCE_PACKS_TEXTURE = new ResourceLocation("textures/gui/resource_packs.png");
   private static final IChatComponent INCOMPATIBLE_TITLE = new ChatComponentTranslation("resourcePack.incompatible");
   private static final IChatComponent INCOMPATIBLE_OLD_TEXT = new ChatComponentTranslation("resourcePack.incompatible.old");
   private static final IChatComponent INCOMPATIBLE_NEW_TEXT = new ChatComponentTranslation("resourcePack.incompatible.new");
   public final Minecraft mc;
   public final GuiScreenResourcePacks resourcePacksGUI;

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.canBeSelected() && n5 <= 32) {
         if (this.canAddToSelected()) {
            this.resourcePacksGUI.markChanged();
            int compatibility = this.getCompatibility();
            if (compatibility != 1) {
               String string = I18n.format("resourcePack.incompatible.confirm.title");
               String string2 = I18n.format("resourcePack.incompatible.confirm." + (compatibility > 1 ? "new" : "old"));
               this.mc.displayGuiScreen(new GuiYesNo(new GuiYesNoCallback() {
                  @Override
                  public void confirmClicked(boolean flag, int n8) {
                     List list = ResourcePackListEntry.this.resourcePacksGUI.getListContaining(ResourcePackListEntry.this);
                     ResourcePackListEntry.this.mc.displayGuiScreen(ResourcePackListEntry.this.resourcePacksGUI);
                     if (flag) {
                        list.remove(ResourcePackListEntry.this);
                        ResourcePackListEntry.this.resourcePacksGUI.getSelectedResourcePacks().add(0, ResourcePackListEntry.this);
                     }
                  }
               }, string, string2, 0));
            } else {
               this.resourcePacksGUI.getListContaining(this).remove(this);
               this.resourcePacksGUI.getSelectedResourcePacks().add(0, this);
            }

            return true;
         }

         if (n5 < 16 && this.canRemoveFromSelected()) {
            this.resourcePacksGUI.getListContaining(this).remove(this);
            this.resourcePacksGUI.getAvailableResourcePacks().add(0, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }

         if (n5 > 16 && n6 < 16 && this.canMoveUp()) {
            List list2 = this.resourcePacksGUI.getListContaining(this);
            int n9 = list2.indexOf(this);
            list2.remove(this);
            list2.add(n9 - 1, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }

         if (n5 > 16 && n6 > 16 && this.canMoveDown()) {
            List list3 = this.resourcePacksGUI.getListContaining(this);
            int n10 = list3.indexOf(this);
            list3.remove(this);
            list3.add(n10 + 1, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }
      }

      return false;
   }

   @Override
   public void setSelected(int n, int n2, int n3) {
   }

   public ResourcePackListEntry(GuiScreenResourcePacks resourcePacksGUI) {
      this.resourcePacksGUI = resourcePacksGUI;
      this.mc = Minecraft.getMinecraft();
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public abstract String getName();

   public abstract String getDescription();

   public boolean canMoveDown() {
      List list = this.resourcePacksGUI.getListContaining(this);
      int n = list.indexOf(this);
      return n >= 0 && n < list.size() - 1 && ((ResourcePackListEntry)list.get(n + 1)).canBeSelected();
   }

   public boolean canRemoveFromSelected() {
      return this.resourcePacksGUI.hasResourcePackEntry(this);
   }

   public boolean canMoveUp() {
      List list = this.resourcePacksGUI.getListContaining(this);
      int n = list.indexOf(this);
      return n > 0 && ((ResourcePackListEntry)list.get(n - 1)).canBeSelected();
   }

   public boolean canBeSelected() {
      return true;
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      int compatibility = this.getCompatibility();
      if (compatibility != 1) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.ingameGUI.handleNumber(n2 - 1, n3 - 1, n2 + n4 - 9, n3 + n5 + 1, -8978432);
      }

      this.bindTexture();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      String name = this.getName();
      String description = this.getDescription();
      if ((this.mc.gameSettings.touchscreen || flag) && this.canBeSelected()) {
         this.mc.getTextureManager().bindTexture(RESOURCE_PACKS_TEXTURE);
         this.mc.ingameGUI.handleNumber(n2, n3, n2 + 32, n3 + 32, -1601138544);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         int n9 = n6 - n2;
         int n10 = n7 - n3;
         if (compatibility < 1) {
            name = INCOMPATIBLE_TITLE.getFormattedText();
            description = INCOMPATIBLE_OLD_TEXT.getFormattedText();
         } else if (compatibility > 1) {
            name = INCOMPATIBLE_TITLE.getFormattedText();
            description = INCOMPATIBLE_NEW_TEXT.getFormattedText();
         }

         if (this.canAddToSelected()) {
            if (n9 < 32) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         } else {
            if (this.canRemoveFromSelected()) {
               if (n9 < 16) {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
               }
            }

            if (this.canMoveUp()) {
               if (n9 < 32 && n9 > 16 && n10 < 16) {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
               }
            }

            if (this.canMoveDown()) {
               if (n9 < 32 && n9 > 16 && n10 > 16) {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
               }
            }
         }
      }

      int n11 = this.mc.fontRendererObj.calculateNumber(name);
      if (n11 > 157) {
         name = this.mc.fontRendererObj.trimStringToWidth(name, 157 - this.mc.fontRendererObj.calculateNumber("...")) + "...";
      }

      this.mc.fontRendererObj.drawStringWithShadow(name, n2 + 32 + 2, n3 + 1, 16777215);
      List list = this.mc.fontRendererObj.listFormattedStringToWidth(description, 157);

      for (int i = 0; i < 2 && i < list.size(); i++) {
         this.mc.fontRendererObj.drawStringWithShadow((String)list.get(i), n2 + 32 + 2, n3 + 12 + 10 * i, 8421504);
      }
   }

   public abstract int getCompatibility();

   public boolean canAddToSelected() {
      return !this.resourcePacksGUI.hasResourcePackEntry(this);
   }

   public abstract void bindTexture();
}
