package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

public class SkinManager {
   private static final ExecutorService THREAD_POOL = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue());
   private final TextureManager textureManager;
   private final LoadingCache<GameProfile, Map<Type, MinecraftProfileTexture>> skinCacheLoader;
   private final File skinCacheDir;
   private final MinecraftSessionService sessionService;

   public void loadProfileTextures(GameProfile gameProfile, SkinManager.SkinAvailableCallback skinAvailableCallback, boolean flag) {
      THREAD_POOL.submit(() -> {
         HashMap hashMap = Maps.newHashMap();

         try {
            hashMap.putAll(this.sessionService.getTextures(gameProfile, flag));
         } catch (InsecureTextureException insecureTextureException) {
         }

         if (hashMap.isEmpty() && gameProfile.getId().equals(Minecraft.getMinecraft().getSession().getProfile().getId())) {
            gameProfile.getProperties().clear();
            gameProfile.getProperties().putAll(Minecraft.getMinecraft().getProfileProperties());
            hashMap.putAll(this.sessionService.getTextures(gameProfile, false));
         }

         Minecraft.getMinecraft().addScheduledTask((Runnable)(() -> {
            if (hashMap.containsKey(Type.SKIN)) {
               this.loadSkin((MinecraftProfileTexture)hashMap.get(Type.SKIN), Type.SKIN, skinAvailableCallback);
            }

            if (hashMap.containsKey(Type.CAPE)) {
               this.loadSkin((MinecraftProfileTexture)hashMap.get(Type.CAPE), Type.CAPE, skinAvailableCallback);
            }
         }));
      });
   }

   public SkinManager(TextureManager textureManager, File skinCacheDir, MinecraftSessionService sessionService) {
      this.textureManager = textureManager;
      this.skinCacheDir = skinCacheDir;
      this.sessionService = sessionService;
      this.skinCacheLoader = CacheBuilder.newBuilder()
         .expireAfterAccess(15L, TimeUnit.SECONDS)
         .build(new CacheLoader<GameProfile, Map<Type, MinecraftProfileTexture>>() {
            public Map<Type, MinecraftProfileTexture> load(GameProfile gameProfile) {
               return Minecraft.getMinecraft().getSessionService().getTextures(gameProfile, false);
            }
         });
   }

   public ResourceLocation loadSkin(final MinecraftProfileTexture minecraftProfileTexture, final Type type, final SkinManager.SkinAvailableCallback skinAvailableCallback) {
      final ResourceLocation resourceLocation = new ResourceLocation("skins/" + minecraftProfileTexture.getHash());
      ITextureObject iTextureObject = this.textureManager.getTexture(resourceLocation);
      if (iTextureObject != null) {
         if (skinAvailableCallback != null) {
            skinAvailableCallback.skinAvailable(type, resourceLocation, minecraftProfileTexture);
         }
      } else {
         File file = new File(this.skinCacheDir, minecraftProfileTexture.getHash().length() > 2 ? minecraftProfileTexture.getHash().substring(0, 2) : "xx");
         File file2 = new File(file, minecraftProfileTexture.getHash());
         final ImageBufferDownload imageBufferDownload = type == Type.SKIN ? new ImageBufferDownload() : null;
         ThreadDownloadImageData threadDownloadImageData = new ThreadDownloadImageData(file2, minecraftProfileTexture.getUrl(), DefaultPlayerSkin.TEXTURE_STEVE, new IImageBuffer() {
            @Override
            public BufferedImage parseUserSkin(BufferedImage bufferedImage) {
               return imageBufferDownload != null ? imageBufferDownload.parseUserSkin(bufferedImage) : bufferedImage;
            }

            @Override
            public void skinAvailable() {
               if (imageBufferDownload != null) {
                  imageBufferDownload.skinAvailable();
               }

               if (skinAvailableCallback != null) {
                  skinAvailableCallback.skinAvailable(type, resourceLocation, minecraftProfileTexture);
               }
            }
         });
         this.textureManager.loadTexture(resourceLocation, threadDownloadImageData);
      }

      return resourceLocation;
   }

   public Map<Type, MinecraftProfileTexture> loadSkinFromCache(GameProfile gameProfile) {
      return this.skinCacheLoader.getUnchecked(gameProfile);
   }

   public ResourceLocation loadSkin(MinecraftProfileTexture minecraftProfileTexture, Type type) {
      return this.loadSkin(minecraftProfileTexture, type, null);
   }

   public interface SkinAvailableCallback {
      void skinAvailable(Type type, ResourceLocation resourceLocation, MinecraftProfileTexture minecraftProfileTexture);
   }
}
