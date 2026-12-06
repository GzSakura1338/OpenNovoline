package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.spectator.categories.SpectatorDetails;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class SpectatorMenu {
   private static final ISpectatorMenuObject CLOSE_ITEM = new SpectatorMenu.EndSpectatorObject();
   private static final ISpectatorMenuObject PREVIOUS_PAGE_ITEM = new SpectatorMenu.MoveMenuObject(-1, true);
   private static final ISpectatorMenuObject NEXT_PAGE_ITEM = new SpectatorMenu.MoveMenuObject(1, true);
   private static final ISpectatorMenuObject DISABLED_NEXT_PAGE_ITEM = new SpectatorMenu.MoveMenuObject(1, false);
   public static final ISpectatorMenuObject EMPTY_SLOT = new ISpectatorMenuObject() {
      @Override
      public IChatComponent getSpectatorName() {
         return new ChatComponentText("");
      }

      @Override
      public boolean isEnabled() {
         return false;
      }

      @Override
      public void renderIcon(float f, int n) {
      }

      @Override
      public void selectItem(SpectatorMenu spectatorMenu) {
      }
   };
   private int page;
   private ISpectatorMenuView currentGroup;
   private final ISpectatorMenuRecipient recipient;
   private final List<SpectatorDetails> previousMenus = Lists.<SpectatorDetails>newArrayList();
   private int selectedSlot;

   public int getSelectedSlot() {
      return this.selectedSlot;
   }

   public ISpectatorMenuObject getSelectedItem() {
      return this.getItem(this.selectedSlot);
   }

   public SpectatorMenu(ISpectatorMenuRecipient recipient) {
      this.currentGroup = new BaseSpectatorGroup();
      this.selectedSlot = -1;
      this.recipient = recipient;
   }

   public void exit() {
      this.recipient.onSpectatorMenuClosed(this);
   }

   public void selectSlot(int n) {
      ISpectatorMenuObject iSpectatorMenuObject = this.getItem(n);
      if (iSpectatorMenuObject != EMPTY_SLOT) {
         if (this.selectedSlot == n && iSpectatorMenuObject.isEnabled()) {
            iSpectatorMenuObject.selectItem(this);
         } else {
            this.selectedSlot = n;
         }
      }
   }

   public ISpectatorMenuObject getItem(int n) {
      int n2 = n + this.page * 6;
      return this.page > 0 && n == 0
         ? PREVIOUS_PAGE_ITEM
         : (
            n == 7
               ? (n2 < this.currentGroup.getItems().size() ? NEXT_PAGE_ITEM : DISABLED_NEXT_PAGE_ITEM)
               : (
                  n == 8
                     ? CLOSE_ITEM
                     : (
                        n2 >= 0 && n2 < this.currentGroup.getItems().size()
                           ? Objects.firstNonNull((ISpectatorMenuObject)this.currentGroup.getItems().get(n2), EMPTY_SLOT)
                           : EMPTY_SLOT
                     )
               )
         );
   }

   public static int calculateNumber(SpectatorMenu spectatorMenu, int n) {
      return spectatorMenu.page = n;
   }

   public ISpectatorMenuView getCurrentGroup() {
      return this.currentGroup;
   }

   public List<ISpectatorMenuObject> getItems() {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i <= 8; i++) {
         arrayList.add(this.getItem(i));
      }

      return arrayList;
   }

   public void selectCategory(ISpectatorMenuView iSpectatorMenuView) {
      this.previousMenus.add(this.getCurrentDetails());
      this.currentGroup = iSpectatorMenuView;
      this.selectedSlot = -1;
      this.page = 0;
   }

   public SpectatorDetails getCurrentDetails() {
      return new SpectatorDetails(this.currentGroup, this.getItems(), this.selectedSlot);
   }

   public static class EndSpectatorObject implements ISpectatorMenuObject {
      @Override
      public IChatComponent getSpectatorName() {
         return new ChatComponentText("Close menu");
      }

      @Override
      public boolean isEnabled() {
         return true;
      }

      @Override
      public void renderIcon(float f, int n) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.SPECTATOR_WIDGETS);
         Gui.drawModalRectWithCustomSizedTexture(0, 0, 128.0F, 0.0F, 16, 16, 256.0F, 256.0F);
      }

      public EndSpectatorObject() {
      }

      @Override
      public void selectItem(SpectatorMenu spectatorMenu) {
         spectatorMenu.exit();
      }
   }

   public static class MoveMenuObject implements ISpectatorMenuObject {
      private final boolean enabled;
      private final int direction;

      @Override
      public void renderIcon(float f, int n) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.SPECTATOR_WIDGETS);
         if (this.direction < 0) {
            Gui.drawModalRectWithCustomSizedTexture(0, 0, 144.0F, 0.0F, 16, 16, 256.0F, 256.0F);
         } else {
            Gui.drawModalRectWithCustomSizedTexture(0, 0, 160.0F, 0.0F, 16, 16, 256.0F, 256.0F);
         }
      }

      @Override
      public IChatComponent getSpectatorName() {
         return this.direction < 0 ? new ChatComponentText("Previous Page") : new ChatComponentText("Next Page");
      }

      public MoveMenuObject(int direction, boolean enabled) {
         this.direction = direction;
         this.enabled = enabled;
      }

      @Override
      public void selectItem(SpectatorMenu spectatorMenu) {
         SpectatorMenu.calculateNumber(spectatorMenu, this.direction);
      }

      @Override
      public boolean isEnabled() {
         return this.enabled;
      }
   }
}
