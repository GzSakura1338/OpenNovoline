package net.minecraft.client.gui;

import cc.novoline.synthetic.GuiKeyBindingListAccess;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.lang3.ArrayUtils;

public class GuiKeyBindingList extends GuiListExtended {
   private int maxListLabelWidth = 0;
   private final GuiListExtended.IGuiListEntry[] listEntries;
   private final Minecraft mc;
   private final GuiControls controlsScreen;

   public static Minecraft mcOf(GuiKeyBindingList guiKeyBindingList) {
      return guiKeyBindingList.mc;
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 15;
   }

   public static GuiControls controlsScreenOf(GuiKeyBindingList guiKeyBindingList) {
      return guiKeyBindingList.controlsScreen;
   }

   public static int maxListLabelWidthOf(GuiKeyBindingList guiKeyBindingList) {
      return guiKeyBindingList.maxListLabelWidth;
   }

   @Override
   public int getSize() {
      return this.listEntries.length;
   }

   @Override
   public GuiListExtended.IGuiListEntry getListEntry(int n) {
      return this.listEntries[n];
   }

   public GuiKeyBindingList(GuiControls guiControls, Minecraft mc2) {
      super(mc2, guiControls.width, guiControls.height, 63, guiControls.height - 32, 20);
      this.controlsScreen = guiControls;
      this.mc = mc2;
      KeyBinding[] keyBindingArray = ArrayUtils.clone(mc2.gameSettings.keyBindings);
      this.listEntries = new GuiListExtended.IGuiListEntry[keyBindingArray.length + KeyBinding.getKeybinds().size()];
      Arrays.sort(keyBindingArray);
      int n = 0;
      String string = null;

      for (KeyBinding keyBinding : keyBindingArray) {
         String keyCategory = keyBinding.getKeyCategory();
         if (!keyCategory.equals(string)) {
            string = keyCategory;
            this.listEntries[n++] = new GuiKeyBindingList.CategoryEntry(keyCategory);
         }

         int n2 = mc2.fontRendererObj.calculateNumber(I18n.format(keyBinding.getKeyDescription()));
         if (n2 > this.maxListLabelWidth) {
            this.maxListLabelWidth = n2;
         }

         this.listEntries[n++] = new GuiKeyBindingList.KeyEntry(keyBinding, null);
      }
   }

   @Override
   public int getListWidth() {
      return super.getListWidth() + 32;
   }

   public class CategoryEntry implements GuiListExtended.IGuiListEntry {
      private final String labelText;
      private final int labelWidth;

      public CategoryEntry(String string) {
         this.labelText = I18n.format(string);
         this.labelWidth = GuiKeyBindingList.mcOf(GuiKeyBindingList.this).fontRendererObj.calculateNumber(this.labelText);
      }

      @Override
      public void setSelected(int n, int n2, int n3) {
      }

      @Override
      public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
         GuiKeyBindingList.mcOf(GuiKeyBindingList.this)
            .fontRendererObj
            .drawString(
               this.labelText,
               GuiKeyBindingList.mcOf(GuiKeyBindingList.this).currentScreen.width / 2 - this.labelWidth / 2,
               n3 + n5 - GuiKeyBindingList.mcOf(GuiKeyBindingList.this).fontRendererObj.getHeight() - 1,
               16777215
            );
      }

      @Override
      public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
         return false;
      }

      @Override
      public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
      }
   }

   public class KeyEntry implements GuiListExtended.IGuiListEntry {
      private final GuiButton btnReset;
      private final GuiButton btnChangeKeyBinding;
      private final KeyBinding keybinding;
      private final String keyDesc;

      private KeyEntry(KeyBinding keyBinding) {
         this.keybinding = keyBinding;
         this.keyDesc = I18n.format(keyBinding.getKeyDescription());
         this.btnChangeKeyBinding = new GuiButton(0, 0, 0, 75, 20, I18n.format(keyBinding.getKeyDescription()));
         this.btnReset = new GuiButton(0, 0, 0, 50, 20, I18n.format("controls.reset"));
      }

      @Override
      public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
         if (this.btnChangeKeyBinding.mousePressed(GuiKeyBindingList.mcOf(GuiKeyBindingList.this), n2, n3)) {
            GuiKeyBindingList.controlsScreenOf(GuiKeyBindingList.this).buttonId = this.keybinding;
            return true;
         } else if (this.btnReset.mousePressed(GuiKeyBindingList.mcOf(GuiKeyBindingList.this), n2, n3)) {
            GuiKeyBindingList.mcOf(GuiKeyBindingList.this).gameSettings.setOptionKeyBinding(this.keybinding, this.keybinding.getKeyCodeDefault());
            KeyBinding.resetKeyBindingArrayAndHash();
            return true;
         } else {
            return false;
         }
      }

      public KeyEntry(KeyBinding keyBinding, GuiKeyBindingListAccess guiKeyBindingListAccess) {
         this(keyBinding);
      }

      @Override
      public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
         this.btnChangeKeyBinding.mouseReleased(n2, n3);
         this.btnReset.mouseReleased(n2, n3);
      }

      @Override
      public void setSelected(int n, int n2, int n3) {
      }

      @Override
      public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
         boolean flag2 = GuiKeyBindingList.controlsScreenOf(GuiKeyBindingList.this).buttonId == this.keybinding;
         GuiKeyBindingList.mcOf(GuiKeyBindingList.this)
            .fontRendererObj
            .drawString(
               this.keyDesc,
               n2 + 90 - GuiKeyBindingList.maxListLabelWidthOf(GuiKeyBindingList.this),
               n3 + n5 / 2 - GuiKeyBindingList.mcOf(GuiKeyBindingList.this).fontRendererObj.getHeight() / 2,
               16777215
            );
         this.btnReset.doubleValue2 = n2 + 190;
         this.btnReset.doubleValue = n3;
         this.btnReset.enabled = this.keybinding.getKeyCode() != this.keybinding.getKeyCodeDefault();
         this.btnReset.drawButton(GuiKeyBindingList.mcOf(GuiKeyBindingList.this), n6, n7);
         this.btnChangeKeyBinding.doubleValue2 = n2 + 105;
         this.btnChangeKeyBinding.doubleValue = n3;
         this.btnChangeKeyBinding.displayString = GameSettings.getKeyDisplayString(this.keybinding.getKeyCode());
         boolean flag3 = false;
         if (this.keybinding.getKeyCode() != 0) {
            for (KeyBinding keyBinding : GuiKeyBindingList.mcOf(GuiKeyBindingList.this).gameSettings.keyBindings) {
               if (keyBinding != this.keybinding && keyBinding.getKeyCode() == this.keybinding.getKeyCode()) {
                  flag3 = true;
                  break;
               }
            }
         }

         if (flag2) {
            this.btnChangeKeyBinding.displayString = EnumChatFormatting.WHITE
               + "> "
               + EnumChatFormatting.YELLOW
               + this.btnChangeKeyBinding.displayString
               + EnumChatFormatting.WHITE
               + " <";
         } else if (flag3) {
            this.btnChangeKeyBinding.displayString = EnumChatFormatting.RED + this.btnChangeKeyBinding.displayString;
         }

         this.btnChangeKeyBinding.drawButton(GuiKeyBindingList.mcOf(GuiKeyBindingList.this), n6, n7);
      }
   }
}
