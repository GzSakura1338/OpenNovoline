package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.misc.Optimizations;
import wtf.novoline.module.visuals.ItemPhysic;

public class RenderEntityItem extends Render<EntityItem> {
   public static Random RANDOM = new Random();
   public static double rotation;
   private final Random renderRandom = new Random();
   private final RenderItem itemRenderer;
   public static long longValue;

   private int renderDefaultMode(EntityItem entityItem, double d, double d2, double d3, float f, IBakedModel iBakedModel) {
      ItemStack itemStack = entityItem.getEntityItem();
      Item item = itemStack.getItem();
      if (item == null) {
         return 0;
      } else {
         boolean flag = iBakedModel.isGui3d();
         int n = this.getStackRenderCount(itemStack);
         float f2 = MathHelper.sin((entityItem.getAge() + f) / 10.0F + entityItem.hoverStart) * 0.1F + 0.1F;
         float f3 = iBakedModel.getItemCameraTransforms().getTransform(ItemCameraTransforms.TransformType.GROUND).scale.y;
         GL11.glTranslatef((float)d, (float)d2 + f2 + 0.25F * f3, (float)d3);
         if (flag || this.renderManager.options != null) {
            float f4 = ((entityItem.getAge() + f) / 20.0F + entityItem.hoverStart) * (180.0F / (float)Math.PI);
            GL11.glRotatef(f4, 0.0F, 1.0F, 0.0F);
         }

         if (!flag) {
            float f5 = -0.0F * (n - 1) * 0.5F;
            float f6 = -0.0F * (n - 1) * 0.5F;
            float f7 = -0.046875F * (n - 1) * 0.5F;
            GL11.glTranslatef(f5, f6, f7);
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         return n;
      }
   }

   public void doRender(EntityItem entityItem, double d, double d2, double d3, float f, float f2) {
      if (!Optimizations.isEnabled4()) {
         if (ItemPhysic.flag) {
            this.doRender2(entityItem, d, d2, d3, f, f2);
         } else {
            this.handleEntityItem(entityItem, d, d2, d3, f, f2);
         }
      }
   }

   public ResourceLocation getEntityTexture(EntityItem entityItem) {
      return TextureMap.locationBlocksTexture;
   }

   public RenderEntityItem(RenderManager renderManager, RenderItem itemRenderer) {
      super(renderManager);
      this.itemRenderer = itemRenderer;
      this.shadowSize = 0.15F;
      this.shadowOpaque = 0.75F;
   }

   private int getStackRenderCount(ItemStack itemStack) {
      int n = 1;
      if (itemStack.stackSize > 48) {
         n = 5;
      } else if (itemStack.stackSize > 32) {
         n = 4;
      } else if (itemStack.stackSize > 16) {
         n = 3;
      } else if (itemStack.stackSize > 1) {
         n = 2;
      }

      return n;
   }

   private void doRender2(EntityItem entityItem, double d, double d2, double d3, float f, float f2) {
      Minecraft minecraft = Minecraft.getMinecraft();
      rotation = (System.nanoTime() - longValue) / 5.0E13;
      if (!minecraft.inGameHasFocus) {
         rotation = 0.0;
      }

      ItemStack itemStack = entityItem.getEntityItem();
      int n;
      if (itemStack != null && itemStack.getItem() != null) {
         n = Item.getIdFromItem(itemStack.getItem()) + itemStack.getMetadata();
      } else {
         n = 187;
      }

      RANDOM.setSeed(n);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.getEntityTexture(entityItem));
      Minecraft.getMinecraft().getTextureManager().getTexture(this.getEntityTexture(entityItem)).setBlurMipmap(false, false);
      GlStateManager.enableRescaleNormal();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.enableBlend();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GL11.glPushMatrix();
      IBakedModel iBakedModel = minecraft.getRenderItem().getItemModelMesher().getItemModel(itemStack);
      boolean flag = iBakedModel.isGui3d();
      boolean flag2 = iBakedModel.isGui3d();
      int n2 = this.getStackRenderCount(itemStack);
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      if (iBakedModel.isGui3d()) {
         GL11.glScalef(0.5F, 0.5F, 0.5F);
      }

      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(entityItem.rotationYaw, 0.0F, 0.0F, 1.0F);
      if (flag2) {
         GL11.glTranslated(0.0, 0.0, -0.08);
      } else {
         GL11.glTranslated(0.0, 0.0, -0.04);
      }

      if (flag2 || minecraft.getRenderManager().options != null) {
         if (flag2) {
            if (!entityItem.onGround) {
               double d4 = rotation * 2.0;
               entityItem.rotationPitch = (float)(entityItem.rotationPitch + d4);
            }
         } else if (!Double.isNaN(entityItem.posX) && !Double.isNaN(entityItem.posY) && !Double.isNaN(entityItem.posZ) && entityItem.worldObj != null) {
            if (entityItem.onGround) {
               entityItem.rotationPitch = 0.0F;
            } else {
               double d5 = rotation * 2.0;
               entityItem.rotationPitch = (float)(entityItem.rotationPitch + d5);
            }
         }

         GL11.glRotatef(entityItem.rotationPitch, 1.0F, 0.0F, 0.0F);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < n2; i++) {
         if (flag) {
            GL11.glPushMatrix();
            if (i > 0) {
               float f3 = (RANDOM.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float f4 = (RANDOM.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float f5 = (RANDOM.nextFloat() * 2.0F - 1.0F) * 0.15F;
               GL11.glTranslatef(f3, f4, f5);
            }

            minecraft.getRenderItem().renderItem(itemStack, iBakedModel);
            GL11.glPopMatrix();
         } else {
            GL11.glPushMatrix();
            minecraft.getRenderItem().renderItem(itemStack, iBakedModel);
            GL11.glPopMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.05375F);
         }
      }

      GL11.glPopMatrix();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableBlend();
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.getEntityTexture(entityItem));
      Minecraft.getMinecraft().getTextureManager().getTexture(this.getEntityTexture(entityItem)).restoreLastBlurMipmap();
   }

   public void handleEntityItem(EntityItem entityItem, double d, double d2, double d3, float f, float f2) {
      ItemStack itemStack = entityItem.getEntityItem();
      this.renderRandom.setSeed(187L);
      boolean flag = false;
      if (this.bindEntityTexture(entityItem)) {
         this.renderManager.renderEngine.getTexture(this.getEntityTexture(entityItem)).setBlurMipmap(false, false);
         flag = true;
      }

      GlStateManager.enableRescaleNormal();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GL11.glPushMatrix();
      IBakedModel iBakedModel = this.itemRenderer.getItemModelMesher().getItemModel(itemStack);
      int n = this.renderDefaultMode(entityItem, d, d2, d3, f2, iBakedModel);

      for (int i = 0; i < n; i++) {
         if (iBakedModel.isGui3d()) {
            GL11.glPushMatrix();
            if (i > 0) {
               float f3 = (this.renderRandom.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float f4 = (this.renderRandom.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float f5 = (this.renderRandom.nextFloat() * 2.0F - 1.0F) * 0.15F;
               GL11.glTranslatef(f3, f4, f5);
            }

            GL11.glScalef(0.5F, 0.5F, 0.5F);
            iBakedModel.getItemCameraTransforms().applyTransform(ItemCameraTransforms.TransformType.GROUND);
            this.itemRenderer.renderItem(itemStack, iBakedModel);
            GL11.glPopMatrix();
         } else {
            GL11.glPushMatrix();
            iBakedModel.getItemCameraTransforms().applyTransform(ItemCameraTransforms.TransformType.GROUND);
            this.itemRenderer.renderItem(itemStack, iBakedModel);
            GL11.glPopMatrix();
            float f6 = iBakedModel.getItemCameraTransforms().ground.scale.x;
            float f7 = iBakedModel.getItemCameraTransforms().ground.scale.y;
            float f8 = iBakedModel.getItemCameraTransforms().ground.scale.z;
            GL11.glTranslatef(0.0F * f6, 0.0F * f7, 0.046875F * f8);
         }
      }

      GL11.glPopMatrix();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableBlend();
      this.bindEntityTexture(entityItem);
      if (flag) {
         this.renderManager.renderEngine.getTexture(this.getEntityTexture(entityItem)).restoreLastBlurMipmap();
      }

      super.doRender(entityItem, d, d2, d3, f, f2);
   }
}
