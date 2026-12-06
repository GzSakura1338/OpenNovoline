package net.minecraft.client.gui;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IntHashMap;

public class GuiPageButtonList extends GuiListExtended {
   private final List<GuiPageButtonList.GuiEntry> entries = Lists.<GuiPageButtonList.GuiEntry>newArrayList();
   private Gui activeComponent;
   private final IntHashMap<Gui> componentMap = new IntHashMap<>();
   private final GuiPageButtonList.GuiListEntry[][] pages;
   private GuiPageButtonList.GuiResponder responder;
   private final List<GuiTextField> editBoxes = Lists.<GuiTextField>newArrayList();
   private int page;

   public void setPage(int n) {
      if (n != this.page) {
         int n2 = this.page;
         this.page = n;
         this.populateEntries();
         this.updatePageVisibility(n2, n);
         this.amountScrolled = 0.0F;
      }
   }

   public GuiPageButtonList(
      Minecraft mc2, int n, int height, int top, int bottom, int slotHeight, GuiPageButtonList.GuiResponder responder, GuiPageButtonList.GuiListEntry[]... pages
   ) {
      super(mc2, n, height, top, bottom, slotHeight);
      this.responder = responder;
      this.pages = pages;
      this.showListBackground = false;
      this.createAllComponents();
      this.populateEntries();
   }

   private void populateEntries() {
      this.entries.clear();

      for (int i = 0; i < this.pages[this.page].length; i += 2) {
         GuiPageButtonList.GuiListEntry guiListEntry = this.pages[this.page][i];
         GuiPageButtonList.GuiListEntry guiListEntry2 = i < this.pages[this.page].length - 1 ? this.pages[this.page][i + 1] : null;
         Gui gui = this.componentMap.lookup(guiListEntry.getId());
         Gui gui2 = guiListEntry2 != null ? this.componentMap.lookup(guiListEntry2.getId()) : null;
         GuiPageButtonList.GuiEntry guiEntry = new GuiPageButtonList.GuiEntry(gui, gui2);
         this.entries.add(guiEntry);
      }
   }

   private GuiListButton createListButton(int n, int n2, GuiPageButtonList.GuiButtonEntry guiButtonEntry) {
      GuiListButton guiListButton = new GuiListButton(this.responder, guiButtonEntry.getId(), n, n2, guiButtonEntry.getName(), guiButtonEntry.getInitialValue());
      guiListButton.visible = guiButtonEntry.isVisible();
      return guiListButton;
   }

   public void nextPage() {
      if (this.page < this.pages.length - 1) {
         this.setPage(this.page + 1);
      }
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3) {
      boolean flag = super.mouseClicked(n, n2, n3);
      int n4 = this.getSlotIndexFromScreenCoords(n, n2);
      if (n4 >= 0) {
         GuiPageButtonList.GuiEntry guiEntry = this.getListEntry(n4);
         if (this.activeComponent != guiEntry.focusedComponent && this.activeComponent != null && this.activeComponent instanceof GuiTextField) {
            ((GuiTextField)this.activeComponent).setFocused(false);
         }

         this.activeComponent = guiEntry.focusedComponent;
      }

      return flag;
   }

   private GuiLabel createLabel(int n, int n2, GuiPageButtonList.GuiLabelEntry guiLabelEntry, boolean flag) {
      GuiLabel guiLabel;
      if (flag) {
         guiLabel = new GuiLabel(this.mc2.fontRendererObj, guiLabelEntry.getId(), n, n2, this.width - n * 2, 20, -1);
      } else {
         guiLabel = new GuiLabel(this.mc2.fontRendererObj, guiLabelEntry.getId(), n, n2, 150, 20, -1);
      }

      guiLabel.visible = guiLabelEntry.isVisible();
      guiLabel.addLine(guiLabelEntry.getName());
      guiLabel.setCentered();
      return guiLabel;
   }

   public void setButtonsEnabled(boolean flag) {
      for (GuiPageButtonList.GuiEntry guiEntry : this.entries) {
         if (guiEntry.leftComponent instanceof GuiButton) {
            ((GuiButton)guiEntry.leftComponent).enabled = flag;
         }

         if (guiEntry.rightComponent instanceof GuiButton) {
            ((GuiButton)guiEntry.rightComponent).enabled = flag;
         }
      }
   }

   public void previousPage() {
      if (this.page > 0) {
         this.setPage(this.page - 1);
      }
   }

   public Gui getComponent(int n) {
      return this.componentMap.lookup(n);
   }

   private GuiSlider createSlider(int n, int n2, GuiPageButtonList.GuiSlideEntry guiSlideEntry) {
      GuiSlider guiSlider = new GuiSlider(
         this.responder, guiSlideEntry.getId(), n, n2, guiSlideEntry.getName(), guiSlideEntry.getMin(), guiSlideEntry.getMax(), guiSlideEntry.getDefaultValue(), guiSlideEntry.getFormatHelper()
      );
      guiSlider.visible = guiSlideEntry.isVisible();
      return guiSlider;
   }

   private GuiTextField createEditBox(int n, int n2, GuiPageButtonList.EditBoxEntry editBoxEntry) {
      GuiTextField guiTextField = new GuiTextField(editBoxEntry.getId(), this.mc2.fontRendererObj, n, n2, 150, 20);
      guiTextField.setText(editBoxEntry.getName());
      guiTextField.setGuiResponder(this.responder);
      guiTextField.setVisible(editBoxEntry.isVisible());
      guiTextField.setPredicate(editBoxEntry.getPredicate());
      return guiTextField;
   }

   private void updatePageVisibility(int n, int n2) {
      for (GuiPageButtonList.GuiListEntry guiListEntry : this.pages[n]) {
         if (guiListEntry != null) {
            this.setComponentVisible(this.componentMap.lookup(guiListEntry.getId()), false);
         }
      }

      for (GuiPageButtonList.GuiListEntry guiListEntry2 : this.pages[n2]) {
         if (guiListEntry2 != null) {
            this.setComponentVisible(this.componentMap.lookup(guiListEntry2.getId()), true);
         }
      }
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 32;
   }

   public int getPage() {
      return this.page;
   }

   private void setComponentVisible(Gui gui, boolean flag) {
      if (gui instanceof GuiButton) {
         ((GuiButton)gui).visible = flag;
      } else if (gui instanceof GuiTextField) {
         ((GuiTextField)gui).setVisible(flag);
      } else if (gui instanceof GuiLabel) {
         ((GuiLabel)gui).visible = flag;
      }
   }

   private void createAllComponents() {
      for (GuiPageButtonList.GuiListEntry[] guiListEntryArray : this.pages) {
         for (int i = 0; i < guiListEntryArray.length; i += 2) {
            GuiPageButtonList.GuiListEntry guiListEntry = guiListEntryArray[i];
            GuiPageButtonList.GuiListEntry guiListEntry2 = i < guiListEntryArray.length - 1 ? guiListEntryArray[i + 1] : null;
            Gui gui = this.createComponent(guiListEntry, 0, guiListEntry2 == null);
            Gui gui2 = this.createComponent(guiListEntry2, 160, guiListEntry == null);
            GuiPageButtonList.GuiEntry guiEntry = new GuiPageButtonList.GuiEntry(gui, gui2);
            this.entries.add(guiEntry);
            if (guiListEntry != null && gui != null) {
               this.componentMap.addKey(guiListEntry.getId(), gui);
               if (gui instanceof GuiTextField) {
                  this.editBoxes.add((GuiTextField)gui);
               }
            }

            if (guiListEntry2 != null && gui2 != null) {
               this.componentMap.addKey(guiListEntry2.getId(), gui2);
               if (gui2 instanceof GuiTextField) {
                  this.editBoxes.add((GuiTextField)gui2);
               }
            }
         }
      }
   }

   private Gui createComponent(GuiPageButtonList.GuiListEntry guiListEntry, int n, boolean flag) {
      return (Gui)(guiListEntry instanceof GuiPageButtonList.GuiSlideEntry
         ? this.createSlider(this.width / 2 - 155 + n, 0, (GuiPageButtonList.GuiSlideEntry)guiListEntry)
         : (
            guiListEntry instanceof GuiPageButtonList.GuiButtonEntry
               ? this.createListButton(this.width / 2 - 155 + n, 0, (GuiPageButtonList.GuiButtonEntry)guiListEntry)
               : (
                  guiListEntry instanceof GuiPageButtonList.EditBoxEntry
                     ? this.createEditBox(this.width / 2 - 155 + n, 0, (GuiPageButtonList.EditBoxEntry)guiListEntry)
                     : (
                        guiListEntry instanceof GuiPageButtonList.GuiLabelEntry
                           ? this.createLabel(this.width / 2 - 155 + n, 0, (GuiPageButtonList.GuiLabelEntry)guiListEntry, flag)
                           : null
                     )
               )
         ));
   }

   public void handleKeyTyped(char c, int n) {
      if (this.activeComponent instanceof GuiTextField) {
         GuiTextField guiTextField = (GuiTextField)this.activeComponent;
         if (!GuiScreen.isKeyComboCtrlV(n)) {
            if (n == 15) {
               guiTextField.setFocused(false);
               int n2 = this.editBoxes.indexOf(this.activeComponent);
               if (GuiScreen.isShiftKeyDown()) {
                  if (n2 == 0) {
                     n2 = this.editBoxes.size() - 1;
                  } else {
                     n2--;
                  }
               } else if (n2 == this.editBoxes.size() - 1) {
                  n2 = 0;
               } else {
                  n2++;
               }

               this.activeComponent = (Gui)this.editBoxes.get(n2);
               guiTextField = (GuiTextField)this.activeComponent;
               guiTextField.setFocused(true);
               int n3 = (int)guiTextField.floatValue + this.slotHeight;
               int n4 = (int)guiTextField.floatValue;
               if (n3 > this.bottom) {
                  this.amountScrolled = this.amountScrolled + (n3 - this.bottom);
               } else if (n4 < this.top) {
                  this.amountScrolled = n4;
               }
            } else {
               guiTextField.textboxKeyTyped(c, n);
            }
         } else {
            String clipboardString = GuiScreen.getClipboardString();
            String[] stringArray = clipboardString.split(";");
            int n5 = this.editBoxes.indexOf(this.activeComponent);
            int n6 = n5;

            for (String string : stringArray) {
               ((GuiTextField)this.editBoxes.get(n6)).setText(string);
               if (n6 == this.editBoxes.size() - 1) {
                  n6 = 0;
               } else {
                  n6++;
               }

               if (n6 == n5) {
                  break;
               }
            }
         }
      }
   }

   public int getPageCount() {
      return this.pages.length;
   }

   @Override
   public int getSize() {
      return this.entries.size();
   }

   public Gui getActiveComponent() {
      return this.activeComponent;
   }

   @Override
   public int getListWidth() {
      return 400;
   }

   public GuiPageButtonList.GuiEntry getListEntry(int n) {
      return (GuiPageButtonList.GuiEntry)this.entries.get(n);
   }

   public static class EditBoxEntry extends GuiPageButtonList.GuiListEntry {
      private final Predicate<String> predicate;

      public Predicate<String> getPredicate() {
         return this.predicate;
      }

      public EditBoxEntry(int id, String name, boolean visible, Predicate<String> predicate) {
         super(id, name, visible);
         this.predicate = Objects.firstNonNull(predicate, string -> true);
      }
   }

   public static class GuiButtonEntry extends GuiPageButtonList.GuiListEntry {
      private final boolean initialValue;

      public GuiButtonEntry(int id, String name, boolean visible, boolean initialValue) {
         super(id, name, visible);
         this.initialValue = initialValue;
      }

      public boolean getInitialValue() {
         return this.initialValue;
      }
   }

   public static class GuiEntry implements GuiListExtended.IGuiListEntry {
      private final Minecraft mc = Minecraft.getMinecraft();
      private final Gui leftComponent;
      private Gui focusedComponent;
      private final Gui rightComponent;

      private void mousePressedTextField(GuiTextField guiTextField, int n, int n2, int n3) {
         guiTextField.mouseClicked(n, n2, n3);
         if (guiTextField.isFocused()) {
            this.focusedComponent = guiTextField;
         }
      }

      private void drawTextField(GuiTextField guiTextField, int n, boolean flag) {
         guiTextField.floatValue = n;
         if (!flag) {
            guiTextField.drawTextBox();
         }
      }

      public Gui getRightComponent() {
         return this.rightComponent;
      }

      @Override
      public void setSelected(int n, int n2, int n3) {
         this.drawComponent(this.leftComponent, n3, 0, 0, true);
         this.drawComponent(this.rightComponent, n3, 0, 0, true);
      }

      private void drawComponent(Gui gui, int n, int n2, int n3, boolean flag) {
         if (gui != null) {
            if (gui instanceof GuiButton) {
               this.drawButton((GuiButton)gui, n, n2, n3, flag);
            } else if (gui instanceof GuiTextField) {
               this.drawTextField((GuiTextField)gui, n, flag);
            } else if (gui instanceof GuiLabel) {
               this.drawLabel((GuiLabel)gui, n, n2, n3, flag);
            }
         }
      }

      private boolean mousePressedComponent(Gui gui, int n, int n2, int n3) {
         if (gui == null) {
            return false;
         } else if (gui instanceof GuiButton) {
            return this.checkGuiButton((GuiButton)gui, n, n2);
         } else {
            if (gui instanceof GuiTextField) {
               this.mousePressedTextField((GuiTextField)gui, n, n2, n3);
            }

            return false;
         }
      }

      @Override
      public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
         this.drawComponent(this.leftComponent, n3, n6, n7, false);
         this.drawComponent(this.rightComponent, n3, n6, n7, false);
      }

      @Override
      public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
         this.handleGui(this.leftComponent, n2, n3);
         this.handleGui(this.rightComponent, n2, n3);
      }

      private void drawButton(GuiButton guiButton, int n, int n2, int n3, boolean flag) {
         guiButton.doubleValue = n;
         if (!flag) {
            guiButton.drawButton(this.mc, n2, n3);
         }
      }

      private boolean checkGuiButton(GuiButton guiButton, int n, int n2) {
         boolean flag = guiButton.mousePressed(this.mc, n, n2);
         if (flag) {
            this.focusedComponent = guiButton;
         }

         return flag;
      }

      public GuiEntry(Gui leftComponent, Gui rightComponent) {
         this.leftComponent = leftComponent;
         this.rightComponent = rightComponent;
      }

      private void handleGuiButton(GuiButton guiButton, int n, int n2) {
         guiButton.mouseReleased(n, n2);
      }

      @Override
      public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
         boolean flag = this.mousePressedComponent(this.leftComponent, n2, n3, n4);
         boolean flag2 = this.mousePressedComponent(this.rightComponent, n2, n3, n4);
         return flag || flag2;
      }

      private void handleGui(Gui gui, int n, int n2) {
         if (gui != null && gui instanceof GuiButton) {
            this.handleGuiButton((GuiButton)gui, n, n2);
         }
      }

      private void drawLabel(GuiLabel guiLabel, int n, int n2, int n3, boolean flag) {
         guiLabel.yPosition = n;
         if (!flag) {
            guiLabel.drawLabel(this.mc, n2, n3);
         }
      }

      public Gui getLeftComponent() {
         return this.leftComponent;
      }
   }

   public static class GuiLabelEntry extends GuiPageButtonList.GuiListEntry {
      public GuiLabelEntry(int id, String name, boolean visible) {
         super(id, name, visible);
      }
   }

   public static class GuiListEntry {
      private final int id;
      private final boolean visible;
      private final String name;

      public boolean isVisible() {
         return this.visible;
      }

      public String getName() {
         return this.name;
      }

      public GuiListEntry(int id, String name, boolean visible) {
         this.id = id;
         this.name = name;
         this.visible = visible;
      }

      public int getId() {
         return this.id;
      }
   }

   public interface GuiResponder {
      void setEntryValue(int n, String string);

      void setEntryValue(int n, float f);

      void setEntryValue(int n, boolean flag);
   }

   public static class GuiSlideEntry extends GuiPageButtonList.GuiListEntry {
      private final float max;
      private final float defaultValue;
      private final GuiSliderFormatHelper formatHelper;
      private final float min;

      public float getMax() {
         return this.max;
      }

      public GuiSliderFormatHelper getFormatHelper() {
         return this.formatHelper;
      }

      public float getDefaultValue() {
         return this.defaultValue;
      }

      public GuiSlideEntry(int id, String name, boolean visible, GuiSliderFormatHelper hasText5, float min, float max, float defaultValue) {
         super(id, name, visible);
         this.formatHelper = hasText5;
         this.min = min;
         this.max = max;
         this.defaultValue = defaultValue;
      }

      public float getMin() {
         return this.min;
      }
   }
}
