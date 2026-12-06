package net.minecraft.client.gui.spectator;

import net.minecraft.util.IChatComponent;

public interface ISpectatorMenuObject {
   void selectItem(SpectatorMenu spectatorMenu);

   boolean isEnabled();

   IChatComponent getSpectatorName();

   void renderIcon(float f, int n);
}
