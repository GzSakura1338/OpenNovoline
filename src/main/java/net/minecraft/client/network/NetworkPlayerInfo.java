package net.minecraft.client.network;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldSettings;

public class NetworkPlayerInfo {
   private boolean playerTexturesLoaded = false;
   private ResourceLocation locationCape;
   private final GameProfile gameProfile;
   private int responseTime;
   private WorldSettings.GameType gameType;
   private int lastHealth = 0;
   private ResourceLocation locationSkin;
   private String skinType;
   private IChatComponent displayName;
   private long healthBlinkTime;
   private long lastHealthTime;
   private long renderVisibilityId;
   private int displayHealth = 0;

   public long getHealthBlinkTime() {
      return this.healthBlinkTime;
   }

   public long getRenderVisibilityId() {
      return this.renderVisibilityId;
   }

   public ScorePlayerTeam getPlayerTeam() {
      return Minecraft.getMinecraft().theWorld.getScoreboard().getPlayersTeam(this.getGameProfile().getName());
   }

   public NetworkPlayerInfo(GameProfile gameProfile) {
      this.lastHealthTime = 0L;
      this.healthBlinkTime = 0L;
      this.renderVisibilityId = 0L;
      this.gameProfile = gameProfile;
   }

   public void setLastHealthTime(long l) {
      this.lastHealthTime = l;
   }

   public String getSkinType() {
      return this.skinType == null ? DefaultPlayerSkin.getSkinType(this.gameProfile.getId()) : this.skinType;
   }

   public void setLastHealth(int n) {
      this.lastHealth = n;
   }

   public void setRenderVisibilityId(long l) {
      this.renderVisibilityId = l;
   }

   public NetworkPlayerInfo(S38PacketPlayerListItem.AddPlayerData addPlayerData) {
      this.lastHealthTime = 0L;
      this.healthBlinkTime = 0L;
      this.renderVisibilityId = 0L;
      this.gameProfile = addPlayerData.getProfile();
      this.gameType = addPlayerData.getGameMode();
      this.responseTime = addPlayerData.getPing();
      this.displayName = addPlayerData.getDisplayName();
   }

   public void setGameType(WorldSettings.GameType gameType) {
      this.gameType = gameType;
   }

   public boolean hasLocationSkin() {
      return this.locationSkin != null;
   }

   public void setDisplayName(IChatComponent iChatComponent) {
      this.displayName = iChatComponent;
   }

   public void setResponseTime(int n) {
      this.responseTime = n;
   }

   public int getDisplayHealth() {
      return this.displayHealth;
   }

   public int getLastHealth() {
      return this.lastHealth;
   }

   public IChatComponent getDisplayName() {
      return this.displayName;
   }

   public ResourceLocation getLocationSkin() {
      if (this.locationSkin == null) {
         this.loadPlayerTextures();
      }

      return Objects.firstNonNull(this.locationSkin, DefaultPlayerSkin.getDefaultSkin(this.gameProfile.getId()));
   }

   public ResourceLocation getResourceLocation() {
      if (this.locationSkin == null) {
         this.loadPlayerTextures();
      }

      return this.locationSkin != null ? this.locationSkin : DefaultPlayerSkin.getDefaultSkin(this.gameProfile.getId());
   }

   public void setHealthBlinkTime(long l) {
      this.healthBlinkTime = l;
   }

   public long getLastHealthTime() {
      return this.lastHealthTime;
   }

   public WorldSettings.GameType getGameType() {
      return this.gameType;
   }

   public void loadPlayerTextures() {
      synchronized (this) {
         if (!this.playerTexturesLoaded) {
            this.playerTexturesLoaded = true;
            Minecraft.getMinecraft().getSkinManager().loadProfileTextures(this.gameProfile, (type, resourceLocation, minecraftProfileTexture) -> {
               switch (type) {
                  case SKIN:
                     this.locationSkin = resourceLocation;
                     this.skinType = minecraftProfileTexture.getMetadata("model");
                     if (this.skinType == null) {
                        this.skinType = "default";
                     }
                     break;
                  case CAPE:
                     this.locationCape = resourceLocation;
               }
            }, true);
         }
      }
   }

   public void setDisplayHealth(int n) {
      this.displayHealth = n;
   }

   public ResourceLocation getLocationCape() {
      if (this.locationCape == null) {
         this.loadPlayerTextures();
      }

      return this.locationCape;
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public int getResponseTime() {
      return this.responseTime;
   }
}
