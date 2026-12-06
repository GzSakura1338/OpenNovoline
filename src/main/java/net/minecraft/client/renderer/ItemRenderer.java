package net.minecraft.client.renderer;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.module.Modules;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import net.optifine.DynamicLights;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.visuals.Animations;
import wtf.novoline.module.visuals.Chams;

public class ItemRenderer {
   private static final ResourceLocation RES_MAP_BACKGROUND = new ResourceLocation("textures/map/map_background.png");
   private static final ResourceLocation RES_UNDERWATER_OVERLAY = new ResourceLocation("textures/misc/underwater.png");
   private final RenderItem itemRenderer;
   private final Minecraft mc;
   private int intValue = -1;
   private int intValue2 = 0;
   public ItemStack itemToRender;
   private float prevEquippedProgress;
   private final RenderManager renderManager;
   private float equippedProgress;

   private void rotateArroundXAndY(float f, float f2) {
      GL11.glPushMatrix();
      GL11.glRotatef(f, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(f2, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
   }

   public ItemRenderer(Minecraft minecraft) {
      this.mc = minecraft;
      this.renderManager = minecraft.getRenderManager();
      this.itemRenderer = minecraft.getRenderItem();
   }

   private void rotateWithPlayerRotations(EntityPlayerSP entityPlayerSP, float f) {
      float f2 = entityPlayerSP.prevRenderArmPitch + (entityPlayerSP.renderArmPitch - entityPlayerSP.prevRenderArmPitch) * f;
      float f3 = entityPlayerSP.prevRenderArmYaw + (entityPlayerSP.renderArmYaw - entityPlayerSP.prevRenderArmYaw) * f;
      GL11.glRotatef((entityPlayerSP.rotationPitch - f2) * 0.1F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((entityPlayerSP.rotationYaw - f3) * 0.1F, 0.0F, 1.0F, 0.0F);
   }

   public void updateEquippedItem() {
      this.prevEquippedProgress = this.equippedProgress;
      EntityPlayerSP entityPlayerSP = this.mc.thePlayer;
      ItemStack currentItem = entityPlayerSP.inventory.getCurrentItem();
      boolean flag = false;
      if (this.itemToRender != null && currentItem != null) {
         if (!this.itemToRender.getIsItemStackEqual(currentItem)) {
            if (Reflector.reflectorMethod78.isActive()) {
               boolean flag2 = Reflector.checkObject(
                  this.itemToRender.getItem(), Reflector.reflectorMethod78, this.itemToRender, currentItem, this.intValue != entityPlayerSP.inventory.currentItem
               );
               if (!flag2) {
                  this.itemToRender = currentItem;
                  this.intValue = entityPlayerSP.inventory.currentItem;
                  return;
               }
            }

            flag = true;
         }
      } else {
         flag = this.itemToRender != null || currentItem != null;
      }

      float f = 0.4F;
      float f2 = flag ? 0.0F : 1.0F;
      float f3 = MathHelper.clamp_float(f2 - this.equippedProgress, -f, f);
      this.equippedProgress += f3;
      if (this.equippedProgress < 0.1F) {
         if (Shaders.shaderPackLoaded) {
            Shaders.setItemToRenderMain(currentItem);
         }

         this.itemToRender = currentItem;
         this.intValue = entityPlayerSP.inventory.currentItem;
      }
   }

   private void doBowTransformations(float f, AbstractClientPlayer abstractClientPlayer) {
      GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
      float f2 = this.itemToRender.getMaxItemUseDuration() - (abstractClientPlayer.getItemInUseCount() - f + 1.0F);
      float f3 = f2 / 20.0F;
      f3 = (f3 * f3 + f3 * 2.0F) / 3.0F;
      if (f3 > 1.0F) {
         f3 = 1.0F;
      }

      if (f3 > 0.1F) {
         float f4 = MathHelper.sin((f2 - 0.1F) * 1.3F);
         float f5 = f3 - 0.1F;
         float f6 = f4 * f5;
         GL11.glTranslatef(f6 * 0.0F, f6 * 0.01F, f6 * 0.0F);
      }

      GL11.glTranslatef(f3 * 0.0F, f3 * 0.0F, f3 * 0.1F);
      GL11.glScalef(1.0F, 1.0F, 1.0F + f3 * 0.2F);
   }

   private void renderBlockInHand(float f, TextureAtlasSprite textureAtlasSprite) {
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.color(0.1F, 0.1F, 0.1F, 0.5F);
      GL11.glPushMatrix();
      float minU = textureAtlasSprite.getMinU();
      float maxU = textureAtlasSprite.getMaxU();
      float minV = textureAtlasSprite.getMinV();
      float maxV = textureAtlasSprite.getMaxV();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(-1.0, -1.0, -0.5).tex(maxU, maxV).endVertex();
      worldRenderer.pos(1.0, -1.0, -0.5).tex(minU, maxV).endVertex();
      worldRenderer.pos(1.0, 1.0, -0.5).tex(minU, minV).endVertex();
      worldRenderer.pos(-1.0, 1.0, -0.5).tex(maxU, minV).endVertex();
      tessellator.draw();
      GL11.glPopMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderItem(EntityLivingBase entityLivingBase, ItemStack itemStack, ItemCameraTransforms.TransformType transformType) {
      if (itemStack != null) {
         Item item = itemStack.getItem();
         Block block = Block.getBlockFromItem(item);
         GL11.glPushMatrix();
         if (this.itemRenderer.shouldRenderItemIn3D(itemStack)) {
            GL11.glScalef(2.0F, 2.0F, 2.0F);
            if (this.isBlockTranslucent(block) && (!Shaders.shaderPackLoaded || !Shaders.isEntitiesGlowing)) {
               GlStateManager.depthMask(false);
            }
         } else {
            Animations module = Modules.ANIMATIONS.getModule();
            if (module.isEnabled()) {
               double d = 1.0 - module.getDownscale().getValue();
               GL11.glScaled(d, d, d);
            }
         }

         this.itemRenderer.renderItemModelForEntity(itemStack, entityLivingBase, transformType);
         if (this.isBlockTranslucent(block)) {
            GlStateManager.depthMask(true);
         }

         GL11.glPopMatrix();
      }
   }

   private void renderItemMap(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3) {
      float f4 = -0.4F * MathHelper.sin((float)Math.sqrt(f3) * (float) Math.PI);
      float f5 = 0.2F * MathHelper.sin((float)Math.sqrt(f3) * (float) Math.PI * 2.0F);
      float f6 = -0.2F * MathHelper.sin(f3 * (float) Math.PI);
      GL11.glTranslatef(f4, f5, f6);
      float f7 = this.getMapAngleFromPitch(f);
      GL11.glTranslatef(0.0F, 0.04F, -0.72F);
      GL11.glTranslatef(0.0F, f2 * -1.2F, 0.0F);
      GL11.glTranslatef(0.0F, f7 * -0.5F, 0.0F);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f7 * -85.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
      this.renderPlayerArms(abstractClientPlayer);
      float f8 = MathHelper.sin(f3 * f3 * (float) Math.PI);
      float f9 = MathHelper.sin((float)Math.sqrt(f3) * (float) Math.PI);
      GL11.glRotatef(f8 * -20.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f9 * -20.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(f9 * -80.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(0.38F, 0.38F, 0.38F);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
      GL11.glScalef(0.015625F, 0.015625F, 0.015625F);
      this.mc.getTextureManager().bindTexture(RES_MAP_BACKGROUND);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GL11.glNormal3f(0.0F, 0.0F, -1.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(-7.0, 135.0, 0.0).tex(0.0, 1.0).endVertex();
      worldRenderer.pos(135.0, 135.0, 0.0).tex(1.0, 1.0).endVertex();
      worldRenderer.pos(135.0, -7.0, 0.0).tex(1.0, 0.0).endVertex();
      worldRenderer.pos(-7.0, -7.0, 0.0).tex(0.0, 0.0).endVertex();
      tessellator.draw();
      MapData mapData = Items.filled_map.getMapData(this.itemToRender, this.mc.theWorld);
      if (mapData != null) {
         this.mc.entityRenderer.getMapItemRenderer().renderMap(mapData, false);
      }
   }

   private void renderCrossbowCharged(AbstractClientPlayer abstractClientPlayer, float f, float f2) {
      Chams module = Modules.CHAMS.getModule();
      if (module.isEnabled() && (module.getMode().checkText2("Basic") || module.isEnabled2()) && module.getHand().getValue()) {
         int rgb = module.getChamsHand().getColor().getRGB();
         GL11.glPushAttrib(-1);
         GlStateManager.enableBlend();
         GL11.glBlendFunc(770, 771);
         GlStateManager.disableTexture2D();
         GlStateManager.handleState2(!module.getChamsMaterial().getValue());
         GL11.glColor4f((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, Math.max(0.11764706F, module.getAlpha() / 255.0F));
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GlStateManager.disableDepth();
         this.renderPlayerArm(abstractClientPlayer, f, f2);
         GlStateManager.handleState(!module.getChamsMaterial().getValue());
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         GlStateManager.enableDepth();
         GL11.glPopAttrib();
      } else {
         this.renderPlayerArm(abstractClientPlayer, f, f2);
      }
   }

   public void resetEquippedProgress() {
      this.equippedProgress = 0.0F;
   }

   public void renderOverlays(float f) {
      GlStateManager.disableAlpha();
      if (this.mc.thePlayer.isEntityInsideOpaqueBlock()) {
         IBlockState iBlockState = this.mc.theWorld.getBlockState(new BlockPos(this.mc.thePlayer));
         BlockPos blockPos = new BlockPos(this.mc.thePlayer);
         EntityPlayerSP entityPlayerSP = this.mc.thePlayer;

         for (int i = 0; i < 8; i++) {
            double d = entityPlayerSP.posX + (i % 2 - 0.5F) * entityPlayerSP.width * 0.8F;
            double d2 = entityPlayerSP.posY + ((i >> 1) % 2 - 0.5F) * 0.1F;
            double d3 = entityPlayerSP.posZ + ((i >> 2) % 2 - 0.5F) * entityPlayerSP.width * 0.8F;
            BlockPos blockPos2 = new BlockPos(d, d2 + entityPlayerSP.getEyeHeight(), d3);
            IBlockState iBlockState2 = this.mc.theWorld.getBlockState(blockPos2);
            if (iBlockState2.getBlock().isVisuallyOpaque()) {
               iBlockState = iBlockState2;
               blockPos = blockPos2;
            }
         }

         if (iBlockState.getBlock().getRenderType() != -1) {
            Object object = Reflector.createObject(Reflector.reflectorField21);
            if (!Reflector.checkReflectorMethod(Reflector.reflectorMethod39, this.mc.thePlayer, f, object, iBlockState, blockPos)) {
               this.renderBlockInHand(f, this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(iBlockState));
            }
         }
      }

      if (!this.mc.thePlayer.isSpectator()) {
         if (this.mc.thePlayer.isInsideOfMaterial(Material.water) && !Reflector.checkReflectorMethod(Reflector.reflectorMethod3, this.mc.thePlayer, f)) {
            this.renderWaterOverlayTexture(f);
         }

         if (this.mc.thePlayer.isBurning() && !Reflector.checkReflectorMethod(Reflector.reflectorMethod5, this.mc.thePlayer, f)) {
            this.renderFireInFirstPerson(f);
         }
      }

      GlStateManager.enableAlpha();
   }

   private void renderPlayerArms(AbstractClientPlayer abstractClientPlayer) {
      this.mc.getTextureManager().bindTexture(abstractClientPlayer.getLocationSkin());
      Render render = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
      RenderPlayer renderPlayer = (RenderPlayer)render;
      if (!abstractClientPlayer.isInvisible()) {
         GlStateManager.disableCull();
         this.renderRightArm(renderPlayer);
         this.renderLeftArm(renderPlayer);
         GlStateManager.enableCull();
      }
   }

   private void renderRightArm(RenderPlayer renderPlayer) {
      GL11.glPushMatrix();
      GL11.glRotatef(54.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(64.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-62.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.25F, -0.85F, 0.75F);
      renderPlayer.renderRightArm(this.mc.thePlayer);
      GL11.glPopMatrix();
   }

   private void doItemSwingTransformations(float f) {
      float f2 = -0.4F * MathHelper.sin((float)Math.sqrt(f) * (float) Math.PI);
      float f3 = 0.2F * MathHelper.sin((float)Math.sqrt(f) * (float) Math.PI * 2.0F);
      float f4 = -0.2F * MathHelper.sin(f * (float) Math.PI);
      GL11.glTranslatef(f2, f3, f4);
   }

   private void renderPlayerArm(AbstractClientPlayer abstractClientPlayer, float f, float f2) {
      float f3 = -0.3F * MathHelper.sin((float)Math.sqrt(f2) * (float) Math.PI);
      float f4 = 0.4F * MathHelper.sin((float)Math.sqrt(f2) * (float) Math.PI * 2.0F);
      float f5 = -0.4F * MathHelper.sin(f2 * (float) Math.PI);
      GL11.glTranslatef(f3, f4, f5);
      GL11.glTranslatef(0.64000005F, -0.6F, -0.71999997F);
      GL11.glTranslatef(0.0F, f * -0.6F, 0.0F);
      GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
      float f6 = MathHelper.sin(f2 * f2 * (float) Math.PI);
      float f7 = MathHelper.sin((float)Math.sqrt(f2) * (float) Math.PI);
      GL11.glRotatef(f7 * 70.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f6 * -20.0F, 0.0F, 0.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(abstractClientPlayer.getLocationSkin());
      GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
      GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
      GL11.glScalef(1.0F, 1.0F, 1.0F);
      GL11.glTranslatef(5.6F, 0.0F, 0.0F);
      Render render = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
      GlStateManager.disableCull();
      RenderPlayer renderPlayer = (RenderPlayer)render;
      renderPlayer.renderRightArm(this.mc.thePlayer);
      GlStateManager.enableCull();
   }

   private void doItemUsedTransformations(float f) {
      GL11.glTranslatef(-0.5F, f, 0.0F);
      GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
   }

   public void resetEquippedProgress2() {
      this.equippedProgress = 0.0F;
   }

   private boolean isBlockTranslucent(Block block) {
      return block != null && block.getBlockLayer() == EnumWorldBlockLayer.TRANSLUCENT;
   }

   private void renderFireInFirstPerson(float f) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.9F);
      GlStateManager.depthFunc(519);
      GlStateManager.depthMask(false);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      float f2 = 1.0F;

      for (int i = 0; i < 2; i++) {
         GL11.glPushMatrix();
         TextureAtlasSprite textureAtlasSprite = this.mc.getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_1");
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         float minU = textureAtlasSprite.getMinU();
         float maxU = textureAtlasSprite.getMaxU();
         float minV = textureAtlasSprite.getMinV();
         float maxV = textureAtlasSprite.getMaxV();
         float f7 = (0.0F - f2) / 2.0F;
         float f8 = f7 + f2;
         float f9 = 0.0F - f2 / 2.0F;
         float f10 = f9 + f2;
         float f11 = -0.5F;
         GL11.glTranslatef(-(i * 2 - 1) * 0.24F, -0.3F, 0.0F);
         GL11.glRotatef((i * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.pos(f7, f9, f11).tex(maxU, maxV).endVertex();
         worldRenderer.pos(f8, f9, f11).tex(minU, maxV).endVertex();
         worldRenderer.pos(f8, f10, f11).tex(minU, minV).endVertex();
         worldRenderer.pos(f7, f10, f11).tex(maxU, minV).endVertex();
         tessellator.draw();
         GL11.glPopMatrix();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.depthMask(true);
      GlStateManager.depthFunc(515);
   }

   private void performDrinking(AbstractClientPlayer abstractClientPlayer, float f) {
      float f2 = abstractClientPlayer.getItemInUseCount() - f + 1.0F;
      float f3 = f2 / this.itemToRender.getMaxItemUseDuration();
      float f4 = MathHelper.abs(MathHelper.cos(f2 / 4.0F * (float) Math.PI) * 0.1F);
      if (f3 >= 0.8F) {
         f4 = 0.0F;
      }

      GL11.glTranslatef(0.0F, f4, 0.0F);
      float f5 = 1.0F - (float)Math.pow(f3, 27.0);
      GL11.glTranslatef(f5 * 0.6F, f5 * -0.5F, f5 * 0.0F);
      GL11.glRotatef(f5 * 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f5 * 10.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(f5 * 30.0F, 0.0F, 0.0F, 1.0F);
   }

   private float getMapAngleFromPitch(float f) {
      float f2 = 1.0F - f / 45.0F + 0.1F;
      f2 = MathHelper.clamp_float(f2, 0.0F, 1.0F);
      return -MathHelper.cos(f2 * (float) Math.PI) * 0.5F + 0.5F;
   }

   private void setLightMapFromPlayer(AbstractClientPlayer abstractClientPlayer) {
      int n = this.mc.theWorld.getCombinedLight(new BlockPos(abstractClientPlayer.posX, abstractClientPlayer.posY + abstractClientPlayer.getEyeHeight(), abstractClientPlayer.posZ), 0);
      if (Config.isDynamicLights()) {
         n = DynamicLights.getCombinedLight(this.mc.getRenderViewEntity(), n);
      }

      float f = n & 65535;
      float f2 = n >> 16;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f, f2);
   }

   private void transformFirstPersonItem(float f, float f2) {
      GL11.glTranslatef(0.56F, -0.52F, -0.71999997F);
      GL11.glTranslatef(0.0F, f * -0.6F, 0.0F);
      GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
      float f3 = MathHelper.sin(f2 * f2 * (float) Math.PI);
      float f4 = MathHelper.sin((float)Math.sqrt(f2) * (float) Math.PI);
      GL11.glRotatef(f3 * -20.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(f4 * -20.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(f4 * -80.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(0.4F, 0.4F, 0.4F);
   }

   private void handleAnimations(Animations animations, float f, float f2, float f3) {
      if (animations.isEnabled2()) {
         GL11.glRotated(this.intValue2, 0.0, 0.0, 1.0);
      }

      String string = animations.getType().getValue();
      switch (string) {
         case "Punch":
            this.transformFirstPersonItem(f, 0.0F);
            this.doItemUsedTransformations(0.2F);
            GL11.glTranslatef(0.1F, 0.2F, 0.3F);
            GL11.glRotatef(-f3 * 30.0F, -5.0F, 0.0F, 9.0F);
            GL11.glRotatef(-f3 * 10.0F, 1.0F, -0.4F, -0.5F);
            break;
         case "Stella":
            this.transformFirstPersonItem(-0.1F, f2);
            GL11.glTranslatef(-0.5F, 0.4F, -0.2F);
            GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-70.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 1.0F, 0.0F);
            break;
         case "1.7":
            this.transformFirstPersonItem(-0.1F, f2);
            this.doItemUsedTransformations(0.2F);
            break;
         case "Styles":
            this.transformFirstPersonItem(f, 0.0F);
            this.doItemUsedTransformations(0.2F);
            float f4 = MathHelper.calculateAmount((float)Math.sqrt(f2) * Math.PI);
            GL11.glTranslatef(-0.05F, 0.2F, 0.0F);
            GL11.glRotatef(-f4 * 70.0F / 2.0F, -8.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f4 * 70.0F, 1.0F, -0.4F, -0.0F);
            break;
         case "Swank":
            this.transformFirstPersonItem(f / 2.0F, f2);
            float f5 = MathHelper.calculateAmount((float)Math.sqrt(f2) * Math.PI);
            GL11.glRotatef(f5 * 30.0F, -f5, -0.0F, 9.0F);
            GL11.glRotatef(f5 * 40.0F, 1.0F, -f5, -0.0F);
            this.doItemUsedTransformations(0.4F);
            break;
         case "Swang":
            this.transformFirstPersonItem(f / 2.0F, f2);
            float f6 = MathHelper.calculateAmount((float)Math.sqrt(f2) * Math.PI);
            GL11.glRotatef(f6 * 30.0F / 2.0F, -f6, -0.0F, 9.0F);
            GL11.glRotatef(f6 * 40.0F, 1.0F, -f6 / 2.0F, -0.0F);
            this.doItemUsedTransformations(0.4F);
            break;
         case "Swong":
            this.transformFirstPersonItem(f / 2.0F, 0.0F);
            float f7 = MathHelper.calculateAmount(f2 * f2 * Math.PI);
            GL11.glRotatef(-f7 * 40.0F / 2.0F, f7 / 2.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f7 * 30.0F, 1.0F, f7 / 2.0F, -0.0F);
            this.doItemUsedTransformations(0.4F);
            break;
         case "Swaing":
            this.transformFirstPersonItem(f / 2.0F, -0.2F);
            float f8 = MathHelper.calculateAmount(f2 * f2 * Math.PI);
            GL11.glRotatef(-f8 / 19.0F, f8 / 20.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f8 * 30.0F, 10.0F, f8 / 50.0F, 0.0F);
            this.doItemUsedTransformations(0.4F);
            break;
         case "Swing":
            this.transformFirstPersonItem(f / 2.0F, f2);
            this.doItemUsedTransformations(0.4F);
            break;
         case "Smooth":
            this.transformFirstPersonItem(f / 1.5F, 0.0F);
            this.doItemUsedTransformations(0.2F);
            GL11.glTranslatef(-0.05F, 0.3F, 0.3F);
            GL11.glRotatef(-f3 * 140.0F, 8.0F, 0.0F, 8.0F);
            GL11.glRotatef(f3 * 90.0F, 8.0F, 0.0F, 8.0F);
            break;
         case "Sigma":
            this.transformFirstPersonItem(f * 0.5F, 0.0F);
            GL11.glRotatef(-f3 * 55.0F / 2.0F, -8.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f3 * 45.0F, 1.0F, f3 / 2.0F, -0.0F);
            this.doItemUsedTransformations(0.2F);
            GL11.glTranslated(1.2, 0.3, 0.5);
            GL11.glTranslatef(-1.0F, this.mc.thePlayer.isSneaking() ? -0.1F : -0.2F, 0.2F);
            break;
         case "Slide":
            this.transformFirstPersonItem(f, 0.0F);
            this.doItemUsedTransformations(0.2F);
            GL11.glTranslatef(-0.4F, 0.3F, 0.0F);
            GL11.glRotatef(-f3 * 35.0F, -8.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f3 * 70.0F, 1.0F, -0.4F, -0.0F);
            GL11.glTranslatef(-0.05F, this.mc.thePlayer.isSneaking() ? -0.2F : 0.0F, 0.1F);
            break;
         case "Interia":
            this.transformFirstPersonItem(0.05F, f2);
            GL11.glTranslatef(-0.5F, 0.5F, 0.0F);
            GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
            break;
         case "Ethereal":
            this.transformFirstPersonItem(f, 0.0F);
            this.doItemUsedTransformations(0.2F);
            GL11.glTranslatef(-0.05F, 0.2F, 0.2F);
            GL11.glRotatef(-f3 * 70.0F / 2.0F, -8.0F, -0.0F, 9.0F);
            GL11.glRotatef(-f3 * 70.0F, 1.0F, -0.4F, -0.0F);
            break;
         case "Exhibition":
            GL11.glTranslated(-0.04, 0.13, 0.0);
            this.transformFirstPersonItem(f / 2.5F, 0.0F);
            GL11.glRotatef(-f3 * 40.0F / 2.0F, f3 / 2.0F, 1.0F, 4.0F);
            GL11.glRotatef(-f3 * 30.0F, 1.0F, f3 / 3.0F, -0.0F);
            this.doItemUsedTransformations(0.2F);
            break;
         case "Spinning":
            GL11.glTranslated(-0.04, 0.1, 0.0);
            this.transformFirstPersonItem(f / 2.5F, 0.0F);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.2F);
            GL11.glRotatef(this.intValue2, 0.0F, -1.0F, 0.0F);
      }
   }

   private void renderLeftArm(RenderPlayer renderPlayer) {
      GL11.glPushMatrix();
      GL11.glRotatef(92.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(41.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(-0.3F, -1.1F, 0.45F);
      renderPlayer.renderLeftArm(this.mc.thePlayer);
      GL11.glPopMatrix();
   }

   public void renderItemInFirstPerson(float f) {
      Animations animations = Modules.ANIMATIONS.getModule();
      float f2 = animations.isEnabled() ? 0.8F + animations.getAnimatedHeight() / 100.0F : 1.0F;
      float f3 = f2 - (this.prevEquippedProgress + (this.equippedProgress - this.prevEquippedProgress) * f);
      EntityPlayerSP entityPlayerSP = this.mc.thePlayer;
      float f4 = entityPlayerSP.getSwingProgress(f);
      float f5 = entityPlayerSP.prevRotationPitch + (entityPlayerSP.rotationPitch - entityPlayerSP.prevRotationPitch) * f;
      float f6 = entityPlayerSP.prevRotationYaw + (entityPlayerSP.rotationYaw - entityPlayerSP.prevRotationYaw) * f;
      float f7 = MathHelper.sin((float)Math.sqrt(f4) * (float) Math.PI);
      this.rotateArroundXAndY(f5, f6);
      this.setLightMapFromPlayer(entityPlayerSP);
      this.rotateWithPlayerRotations(entityPlayerSP, f);
      GlStateManager.enableRescaleNormal();
      GL11.glPushMatrix();
      this.intValue2++;
      if (this.itemToRender != null) {
         if (this.itemToRender.getItem() instanceof ItemMap) {
            this.renderItemMap(entityPlayerSP, f5, f3, f4);
         } else if (entityPlayerSP.getItemInUseCount() > 0) {
            EnumAction itemUseAction = this.itemToRender.getItemUseAction();
            switch (itemUseAction) {
               case NONE:
                  this.transformFirstPersonItem(f3, 0.0F);
                  break;
               case EAT:
               case DRINK:
                  this.performDrinking(entityPlayerSP, f);
                  this.transformFirstPersonItem(f3, 0.0F);
                  break;
               case BLOCK:
                  if (animations.isEnabled()) {
                     this.handleAnimations(animations, f3, f4, f7);
                  } else {
                     this.transformFirstPersonItem(f3, 0.0F);
                     this.doItemUsedTransformations(0.2F);
                  }
                  break;
               case BOW:
                  this.transformFirstPersonItem(f3, 0.0F);
                  this.doBowTransformations(f, entityPlayerSP);
            }
         } else {
            KillAura module = Modules.KILLAURA.getModule();
            if (module.shouldAutoblock()) {
               if (animations.isEnabled()) {
                  this.handleAnimations(animations, f3, f4, f7);
               } else {
                  this.transformFirstPersonItem(f3, 0.0F);
                  this.doItemUsedTransformations(0.2F);
               }
            } else {
               if (!animations.isEnabled() || !animations.getHit().checkText2("Smooth")) {
                  this.doItemSwingTransformations(f4);
               }

               this.transformFirstPersonItem(f3 - 0.05F, f4);
            }
         }

         this.renderItem(entityPlayerSP, this.itemToRender, ItemCameraTransforms.TransformType.FIRST_PERSON);
      } else if (!entityPlayerSP.isInvisible()) {
         this.renderCrossbowCharged(entityPlayerSP, f3, f4);
      }

      GL11.glPopMatrix();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
   }

   private void renderWaterOverlayTexture(float f) {
      if (!Shaders.shaderPackLoaded || Shaders.isUnderwaterOverlay()) {
         this.mc.getTextureManager().bindTexture(RES_UNDERWATER_OVERLAY);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         float f2 = this.mc.thePlayer.getBrightness(f);
         GlStateManager.color(f2, f2, f2, 0.5F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GL11.glPushMatrix();
         float f3 = -this.mc.thePlayer.rotationYaw / 64.0F;
         float f4 = this.mc.thePlayer.rotationPitch / 64.0F;
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.pos(-1.0, -1.0, -0.5).tex(4.0F + f3, 4.0F + f4).endVertex();
         worldRenderer.pos(1.0, -1.0, -0.5).tex(0.0F + f3, 4.0F + f4).endVertex();
         worldRenderer.pos(1.0, 1.0, -0.5).tex(0.0F + f3, 0.0F + f4).endVertex();
         worldRenderer.pos(-1.0, 1.0, -0.5).tex(4.0F + f3, 0.0F + f4).endVertex();
         tessellator.draw();
         GL11.glPopMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
      }
   }
}
