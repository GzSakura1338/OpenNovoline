package net.optifine.player;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class PlayerItemModel {
   public static final int ATTACH_HEAD = 1;
   private DynamicTexture texture;
   public static final int ATTACH_LEFT_LEG = 4;
   private boolean usePlayerTexture;
   private ResourceLocation locationMissing;
   public static final int ATTACH_RIGHT_ARM = 3;
   private PlayerItemRenderer[] modelRenderers;
   public static final int ATTACH_RIGHT_LEG = 5;
   public static final int ATTACH_CAPE = 6;
   public static final int ATTACH_BODY = 0;
   private BufferedImage textureImage;
   private Dimension textureSize = null;
   private ResourceLocation textureLocation;
   public static final int ATTACH_LEFT_ARM = 2;

   public static ModelRenderer getAttachModel(ModelBiped modelBiped, int n) {
      switch (n) {
         case 0:
            return modelBiped.bipedBody;
         case 1:
            return modelBiped.bipedHead;
         case 2:
            return modelBiped.bipedLeftArm;
         case 3:
            return modelBiped.bipedRightArm;
         case 4:
            return modelBiped.bipedLeftLeg;
         case 5:
            return modelBiped.bipedRightLeg;
         default:
            return null;
      }
   }

   public void setTextureLocation(ResourceLocation resourceLocation) {
      this.textureLocation = resourceLocation;
   }

   public boolean isUsePlayerTexture() {
      return this.usePlayerTexture;
   }

   public ResourceLocation getTextureLocation() {
      return this.textureLocation;
   }

   public PlayerItemModel(Dimension textureSize, boolean usePlayerTexture, PlayerItemRenderer[] modelRenderers) {
      this.usePlayerTexture = false;
      this.modelRenderers = new PlayerItemRenderer[0];
      this.textureLocation = null;
      this.textureImage = null;
      this.texture = null;
      this.locationMissing = new ResourceLocation("textures/blocks/wool_colored_red.png");
      this.textureSize = textureSize;
      this.usePlayerTexture = usePlayerTexture;
      this.modelRenderers = modelRenderers;
   }

   public BufferedImage getTextureImage() {
      return this.textureImage;
   }

   public DynamicTexture getTexture() {
      return this.texture;
   }

   public void setTextureImage(BufferedImage bufferedImage) {
      this.textureImage = bufferedImage;
   }

   public void render(ModelBiped modelBiped, AbstractClientPlayer abstractClientPlayer, float f, float f2) {
      TextureManager textureManager = Config.getTextureManager();
      if (this.usePlayerTexture) {
         textureManager.bindTexture(abstractClientPlayer.getLocationSkin());
      } else if (this.textureLocation != null) {
         if (this.texture == null && this.textureImage != null) {
            this.texture = new DynamicTexture(this.textureImage);
            Minecraft.getMinecraft().getTextureManager().loadTexture(this.textureLocation, this.texture);
         }

         textureManager.bindTexture(this.textureLocation);
      } else {
         textureManager.bindTexture(this.locationMissing);
      }

      for (int i = 0; i < this.modelRenderers.length; i++) {
         PlayerItemRenderer playerItemRenderer = this.modelRenderers[i];
         GL11.glPushMatrix();
         if (abstractClientPlayer.isSneaking()) {
            GL11.glTranslatef(0.0F, 0.2F, 0.0F);
         }

         playerItemRenderer.render(modelBiped, f);
         GL11.glPopMatrix();
      }
   }
}
