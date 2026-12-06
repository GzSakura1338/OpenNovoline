package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class TeleportToTeam implements ISpectatorMenuView, ISpectatorMenuObject {
   private final List<ISpectatorMenuObject> teamItems = Lists.<ISpectatorMenuObject>newArrayList();

   @Override
   public void selectItem(SpectatorMenu spectatorMenu) {
      spectatorMenu.selectCategory(this);
   }

   public TeleportToTeam() {
      Minecraft minecraft = Minecraft.getMinecraft();

      for (ScorePlayerTeam scorePlayerTeam : minecraft.theWorld.getScoreboard().getTeams()) {
         this.teamItems.add(new TeleportToTeam.TeamSelectionObject(scorePlayerTeam));
      }
   }

   @Override
   public boolean isEnabled() {
      for (ISpectatorMenuObject iSpectatorMenuObject : this.teamItems) {
         if (iSpectatorMenuObject.isEnabled()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public List<ISpectatorMenuObject> getItems() {
      return this.teamItems;
   }

   @Override
   public IChatComponent getSpectatorName() {
      return new ChatComponentText("Teleport to team member");
   }

   @Override
   public IChatComponent getPrompt() {
      return new ChatComponentText("Select a team to teleport to");
   }

   @Override
   public void renderIcon(float f, int n) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.SPECTATOR_WIDGETS);
      Gui.drawModalRectWithCustomSizedTexture(0, 0, 16.0F, 0.0F, 16, 16, 256.0F, 256.0F);
   }

   public static class TeamSelectionObject implements ISpectatorMenuObject {
      private final ScorePlayerTeam team;
      private final ResourceLocation texture;
      private final List<NetworkPlayerInfo> players;

      @Override
      public IChatComponent getSpectatorName() {
         return new ChatComponentText(this.team.getTeamName());
      }

      @Override
      public void renderIcon(float f, int n) {
         int n2 = -1;
         String string = FontRenderer.getFormatFromString(this.team.getColorPrefix());
         if (string.length() >= 2) {
            n2 = Minecraft.getMinecraft().fontRendererObj.getColorCode(string.charAt(1));
         }

         if (n2 >= 0) {
            float f2 = (n2 >> 16 & 0xFF) / 255.0F;
            float f3 = (n2 >> 8 & 0xFF) / 255.0F;
            float f4 = (n2 & 0xFF) / 255.0F;
            Minecraft.getMinecraft().ingameGUI.handleNumber(1, 1, 15, 15, MathHelper.rgb(f2 * f, f3 * f, f4 * f) | n << 24);
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(this.texture);
         GlStateManager.color(f, f, f, n / 255.0F);
         Gui.drawScaledCustomSizeModalRect(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
         Gui.drawScaledCustomSizeModalRect(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
      }

      @Override
      public void selectItem(SpectatorMenu spectatorMenu) {
         spectatorMenu.selectCategory(new TeleportToPlayer(this.players));
      }

      public TeamSelectionObject(ScorePlayerTeam scorePlayerTeam) {
         this.team = scorePlayerTeam;
         this.players = Lists.<NetworkPlayerInfo>newArrayList();

         for (String string : scorePlayerTeam.getMembershipCollection()) {
            NetworkPlayerInfo networkPlayerInfo = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(string);
            if (networkPlayerInfo != null) {
               this.players.add(networkPlayerInfo);
            }
         }

         if (!this.players.isEmpty()) {
            String name = ((NetworkPlayerInfo)this.players.get(new Random().nextInt(this.players.size()))).getGameProfile().getName();
            this.texture = AbstractClientPlayer.getLocationSkin(name);
            AbstractClientPlayer.handleResourceLocation(this.texture, name);
         } else {
            this.texture = DefaultPlayerSkin.TEXTURE_STEVE;
         }
      }

      @Override
      public boolean isEnabled() {
         return !this.players.isEmpty();
      }
   }
}
