package net.minecraft.client.entity;

import wtf.novoline.utils.chat.ColorCodes;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.optifine.player.CapeUtils;
import net.optifine.player.PlayerConfigurations;
import net.optifine.reflect.Reflector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractClientPlayer extends EntityPlayer {
   private ResourceLocation locationOfCape = null;
   private NetworkPlayerInfo playerInfo;
   private String nameClear;

   public boolean hasPlayerInfo() {
      return this.getPlayerInfo() != null;
   }

   public ResourceLocation getLocationCape() {
      if (!Config.isShowCapes()) {
         return null;
      } else if (this.locationOfCape != null) {
         return this.locationOfCape;
      } else {
         NetworkPlayerInfo playerInfo = this.getPlayerInfo();
         return playerInfo == null ? null : playerInfo.getLocationCape();
      }
   }

   public void setPlayerInfo(NetworkPlayerInfo networkPlayerInfo) {
      this.playerInfo = networkPlayerInfo;
   }

   @NotNull
   public static ResourceLocation getLocationSkin(String string) {
      return new ResourceLocation("skins/" + ColorCodes.createText2(string));
   }

   public String getNameClear() {
      return this.nameClear;
   }

   public AbstractClientPlayer(World world, GameProfile gameProfile) {
      super(world, gameProfile);
      this.nameClear = gameProfile.getName();
      if (this.nameClear != null && !this.nameClear.isEmpty()) {
         this.nameClear = ColorCodes.createText2(this.nameClear);
      }

      CapeUtils.downloadCape(this);
      PlayerConfigurations.getPlayerConfiguration(this);
   }

   public ResourceLocation getLocationOfCape() {
      return this.locationOfCape;
   }

   public NetworkPlayerInfo getPlayerInfo() {
      if (this.playerInfo == null) {
         this.playerInfo = NetHandlerPlayClient.getPlayerInfo(this.getUUID());
      }

      return this.playerInfo;
   }

   public String getSkinType() {
      NetworkPlayerInfo playerInfo = this.getPlayerInfo();
      return playerInfo == null ? DefaultPlayerSkin.getSkinType(this.getUUID()) : playerInfo.getSkinType();
   }

   public float getFovModifier() {
      float f = 1.0F;
      if (this.capabilities.isFlying()) {
         f *= 1.1F;
      }

      IAttributeInstance iAttributeInstance = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      f = (float)(f * ((iAttributeInstance.getAttributeValue() / this.capabilities.getWalkSpeed() + 1.0) / 2.0));
      if (this.capabilities.getWalkSpeed() == 0.0F || Float.isNaN(f) || Float.isInfinite(f)) {
         f = 1.0F;
      }

      if (this.isUsingItem() && this.getItemInUse().getItem() == Items.bow) {
         int itemInUseDuration = this.getItemInUseDuration();
         float f2 = itemInUseDuration / 20.0F;
         if (f2 > 1.0F) {
            f2 = 1.0F;
         } else {
            f2 *= f2;
         }

         f *= 1.0F - f2 * 0.15F;
      }

      return Reflector.reflectorMethod62.isActive() ? Reflector.createFloat2(Reflector.reflectorMethod62, this, f) : f;
   }

   @Override
   public boolean isSpectator() {
      NetworkPlayerInfo networkPlayerInfo = NetHandlerPlayClient.getPlayerInfo(this.getGameProfile().getId());
      return networkPlayerInfo != null && networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR;
   }

   public void setLocationOfCape(@Nullable ResourceLocation resourceLocation) {
      this.locationOfCape = resourceLocation;
   }

   public boolean hasSkin() {
      NetworkPlayerInfo playerInfo = this.getPlayerInfo();
      return playerInfo != null && playerInfo.hasLocationSkin();
   }

   public static void handleResourceLocation(ResourceLocation resourceLocation, String string) {
      TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
      ITextureObject iTextureObject = textureManager.getTexture(resourceLocation);
      if (iTextureObject == null) {
         ThreadDownloadImageData threadDownloadImageData = new ThreadDownloadImageData(
            null,
            String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", ColorCodes.createText2(string)),
            DefaultPlayerSkin.getDefaultSkin(EntityPlayer.getOfflineUUID(string)),
            new ImageBufferDownload()
         );
         textureManager.loadTexture(resourceLocation, threadDownloadImageData);
      }
   }

   public ResourceLocation getLocationSkin() {
      NetworkPlayerInfo playerInfo = this.getPlayerInfo();
      return playerInfo == null ? DefaultPlayerSkin.getDefaultSkin(this.getUUID()) : playerInfo.getLocationSkin();
   }
}
