package net.minecraft.client.gui.spectator.categories;

import com.google.common.base.Objects;
import java.util.List;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.SpectatorMenu;

public class SpectatorDetails {
   private final int selectedSlot;
   private final ISpectatorMenuView group;
   private final List<ISpectatorMenuObject> items;

   public ISpectatorMenuObject getObject(int n) {
      return n >= 0 && n < this.items.size()
         ? Objects.firstNonNull((ISpectatorMenuObject)this.items.get(n), SpectatorMenu.EMPTY_SLOT)
         : SpectatorMenu.EMPTY_SLOT;
   }

   public int getSelectedSlot() {
      return this.selectedSlot;
   }

   public SpectatorDetails(ISpectatorMenuView group, List<ISpectatorMenuObject> items, int selectedSlot) {
      this.group = group;
      this.items = items;
      this.selectedSlot = selectedSlot;
   }
}
