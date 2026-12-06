package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

public class GuiOptionsRowList extends GuiListExtended {
   private final List<GuiOptionsRowList.Row> rows = Lists.<GuiOptionsRowList.Row>newArrayList();

   public GuiOptionsRowList(Minecraft mc2, int n, int height, int top, int bottom, int slotHeight, GameSettings.Options... optionsArray) {
      super(mc2, n, height, top, bottom, slotHeight);
      this.showListBackground = false;

      for (int i = 0; i < optionsArray.length; i += 2) {
         GameSettings.Options options = optionsArray[i];
         GameSettings.Options options2 = i < optionsArray.length - 1 ? optionsArray[i + 1] : null;
         GuiButton guiButton = this.createOptionButton(mc2, n / 2 - 155, 0, options);
         GuiButton guiButton2 = this.createOptionButton(mc2, n / 2 - 155 + 160, 0, options2);
         this.rows.add(new GuiOptionsRowList.Row(guiButton, guiButton2));
      }
   }

   private GuiButton createOptionButton(Minecraft minecraft, int n, int n2, GameSettings.Options options) {
      if (options == null) {
         return null;
      } else {
         int n3 = options.returnEnumOrdinal();
         return (GuiButton)(options.getEnumFloat()
            ? new GuiOptionSlider(n3, n, n2, options)
            : new GuiOptionButton(n3, n, n2, options, minecraft.gameSettings.getKeyBinding(options)));
      }
   }

   public GuiOptionsRowList.Row getListEntry(int n) {
      return (GuiOptionsRowList.Row)this.rows.get(n);
   }

   @Override
   public int getSize() {
      return this.rows.size();
   }

   @Override
   public int getListWidth() {
      return 400;
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 32;
   }

   public static class Row implements GuiListExtended.IGuiListEntry {
      private final GuiButton leftButton;
      private final GuiButton rightButton;
      private final Minecraft mc = Minecraft.getMinecraft();

      @Override
      public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
         if (this.leftButton != null) {
            this.leftButton.mouseReleased(n2, n3);
         }

         if (this.rightButton != null) {
            this.rightButton.mouseReleased(n2, n3);
         }
      }

      @Override
      public void setSelected(int n, int n2, int n3) {
      }

      @Override
      public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
         if (this.leftButton != null) {
            this.leftButton.doubleValue = n3;
            this.leftButton.drawButton(this.mc, n6, n7);
         }

         if (this.rightButton != null) {
            this.rightButton.doubleValue = n3;
            this.rightButton.drawButton(this.mc, n6, n7);
         }
      }

      public Row(GuiButton leftButton, GuiButton rightButton) {
         this.leftButton = leftButton;
         this.rightButton = rightButton;
      }

      @Override
      public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
         if (this.leftButton.mousePressed(this.mc, n2, n3)) {
            if (this.leftButton instanceof GuiOptionButton) {
               this.mc.gameSettings.setOptionValue(((GuiOptionButton)this.leftButton).returnEnumOptions(), 1);
               this.leftButton.displayString = this.mc.gameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(this.leftButton.id));
            }

            return true;
         } else if (this.rightButton != null && this.rightButton.mousePressed(this.mc, n2, n3)) {
            if (this.rightButton instanceof GuiOptionButton) {
               this.mc.gameSettings.setOptionValue(((GuiOptionButton)this.rightButton).returnEnumOptions(), 1);
               this.rightButton.displayString = this.mc.gameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(this.rightButton.id));
            }

            return true;
         } else {
            return false;
         }
      }
   }
}
