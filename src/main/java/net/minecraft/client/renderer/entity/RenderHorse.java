package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHorse extends RenderLiving<EntityHorse> {
   private static final Map<String, ResourceLocation> horseTextureCache = Maps.<String, ResourceLocation>newHashMap();
   private static final ResourceLocation whiteHorseTextures = new ResourceLocation("textures/entity/horse/horse_white.png");
   private static final ResourceLocation muleTextures = new ResourceLocation("textures/entity/horse/mule.png");
   private static final ResourceLocation donkeyTextures = new ResourceLocation("textures/entity/horse/donkey.png");
   private static final ResourceLocation zombieHorseTextures = new ResourceLocation("textures/entity/horse/horse_zombie.png");
   private static final ResourceLocation skeletonHorseTextures = new ResourceLocation("textures/entity/horse/horse_skeleton.png");

   private ResourceLocation getHorseTexture(EntityHorse entityHorse) {
      String horseTexture = entityHorse.getHorseTexture();
      if (!entityHorse.hasValidTexturePaths()) {
         return null;
      } else {
         ResourceLocation resourceLocation = (ResourceLocation)horseTextureCache.get(horseTexture);
         if (resourceLocation == null) {
            resourceLocation = new ResourceLocation(horseTexture);
            Minecraft.getMinecraft().getTextureManager().loadTexture(resourceLocation, new LayeredTexture(entityHorse.getVariantTexturePaths()));
            horseTextureCache.put(horseTexture, resourceLocation);
         }

         return resourceLocation;
      }
   }

   public RenderHorse(RenderManager renderManager, ModelHorse mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
   }

   public void preRenderCallback(EntityHorse entityHorse, float f) {
      float f2 = 1.0F;
      int horseType = entityHorse.getHorseType();
      if (horseType == 1) {
         f2 *= 0.87F;
      } else if (horseType == 2) {
         f2 *= 0.92F;
      }

      GL11.glScalef(f2, f2, f2);
      super.preRenderCallback(entityHorse, f);
   }

   public ResourceLocation getEntityTexture(EntityHorse entityHorse) {
      if (!entityHorse.canWearArmor()) {
         switch (entityHorse.getHorseType()) {
            case 0:
            default:
               return whiteHorseTextures;
            case 1:
               return donkeyTextures;
            case 2:
               return muleTextures;
            case 3:
               return zombieHorseTextures;
            case 4:
               return skeletonHorseTextures;
         }
      } else {
         return this.getHorseTexture(entityHorse);
      }
   }
}
