package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.PlayerMenuObject;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;

public class TeleportToPlayer implements ISpectatorMenuView, ISpectatorMenuObject {
   private static final Ordering<NetworkPlayerInfo> PLAYER_ORDERING = Ordering.from(
      (networkPlayerInfo, networkPlayerInfo2) -> ComparisonChain.start().compare(networkPlayerInfo.getGameProfile().getId(), networkPlayerInfo2.getGameProfile().getId()).result()
   );
   private final List<ISpectatorMenuObject> playerItems = Lists.<ISpectatorMenuObject>newArrayList();

   @Override
   public IChatComponent getPrompt() {
      return new ChatComponentText("Select a player to teleport to");
   }

   @Override
   public List<ISpectatorMenuObject> getItems() {
      return this.playerItems;
   }

   @Override
   public void selectItem(SpectatorMenu spectatorMenu) {
      spectatorMenu.selectCategory(this);
   }

   public TeleportToPlayer(Collection<NetworkPlayerInfo> collection) {
      for (NetworkPlayerInfo networkPlayerInfo : PLAYER_ORDERING.sortedCopy(collection)) {
         if (networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR) {
            this.playerItems.add(new PlayerMenuObject(networkPlayerInfo.getGameProfile()));
         }
      }
   }

   @Override
   public IChatComponent getSpectatorName() {
      return new ChatComponentText("Teleport to player");
   }

   @Override
   public boolean isEnabled() {
      return !this.playerItems.isEmpty();
   }

   public TeleportToPlayer() {
      this(PLAYER_ORDERING.<NetworkPlayerInfo>sortedCopy(Minecraft.getMinecraft().getNetHandler().getPlayerInfoMap()));
   }

   @Override
   public void renderIcon(float f, int n) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.SPECTATOR_WIDGETS);
      Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, 16, 16, 256.0F, 256.0F);
   }
}
