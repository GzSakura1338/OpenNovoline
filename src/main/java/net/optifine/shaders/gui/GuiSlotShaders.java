package net.optifine.shaders.gui;

import java.util.ArrayList;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.resources.I18n;
import net.optifine.shaders.Shaders;

public class GuiSlotShaders extends GuiSlot {
   private ArrayList shaderslist;
   private long lastClickedCached = 0L;
   private int selectedIndex;
   public final GuiShaders shadersGui;

   @Override
   public int getListWidth() {
      return this.width - 20;
   }

   @Override
   public void drawBackground() {
   }

   public void updateList() {
      this.shaderslist = Shaders.listOfShaders();
      boolean flag = true;
      this.selectedIndex = 0;
      int n = 0;

      for (int i = this.shaderslist.size(); n < i; n++) {
         if (((String)this.shaderslist.get(n)).equals(Shaders.currentShaderName)) {
            this.selectedIndex = n;
            break;
         }
      }
   }

   public GuiSlotShaders(GuiShaders guiShaders, int n, int height, int top, int bottom, int slotHeight) {
      super(guiShaders.getMc(), n, height, top, bottom, slotHeight);
      this.shadersGui = guiShaders;
      this.updateList();
      this.amountScrolled = 0.0F;
      int n6 = this.selectedIndex * slotHeight;
      int n7 = (bottom - top) / 2;
      if (n6 > n7) {
         this.scrollBy(n6 - n7);
      }
   }

   public int getSelectedIndex() {
      return this.selectedIndex;
   }

   @Override
   public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
      String string = (String)this.shaderslist.get(n);
      boolean flag = false;
      if (string.equals(Shaders.text)) {
         string = I18n.format("of.options.shaders.packNone");
      } else if (string.equals(Shaders.text4)) {
         string = I18n.format("of.options.shaders.packDefault");
      }

      this.shadersGui.drawCenteredString(string, this.width / 2, n3 + 1, 16777215);
   }

   @Override
   public void elementClicked(int n, boolean flag, int n2, int n3) {
      if (n != this.selectedIndex || this.lastClicked != this.lastClickedCached) {
         this.selectedIndex = n;
         this.lastClickedCached = this.lastClicked;
         Shaders.setShaderPack((String)this.shaderslist.get(n));
         Shaders.uninit();
         this.shadersGui.updateButtons();
      }
   }

   @Override
   public int getScrollBarX() {
      return this.width - 6;
   }

   @Override
   public boolean isSelected(int n) {
      return n == this.selectedIndex;
   }

   @Override
   public int getSize() {
      return this.shaderslist.size();
   }

   @Override
   public int getContentHeight() {
      return this.getSize() * 18;
   }
}
