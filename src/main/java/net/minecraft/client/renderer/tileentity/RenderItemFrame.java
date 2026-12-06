package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersTex;
import org.lwjgl.opengl.GL11;

public class RenderItemFrame extends Render<EntityItemFrame> {
   private static final ResourceLocation mapBackgroundTextures = new ResourceLocation("textures/map/map_background.png");
   private final ModelResourceLocation itemFrameModel;
   private final Minecraft mc = Minecraft.getMinecraft();
   private final ModelResourceLocation mapModel;
   private RenderItem itemRenderer;

   public ResourceLocation getEntityTexture(EntityItemFrame entityItemFrame) {
      return null;
   }

   public void renderName(EntityItemFrame entityItemFrame, double d, double d2, double d3) {
      if (Minecraft.isGuiEnabled() && entityItemFrame.getDisplayedItem() != null && entityItemFrame.getDisplayedItem().hasDisplayName() && this.renderManager.pointedEntity == entityItemFrame) {
         float f = 1.6F;
         float f2 = 0.016666668F * f;
         double d4 = entityItemFrame.getDistanceSqToEntity(this.renderManager.livingPlayer);
         float f3 = entityItemFrame.isSneaking() ? 32.0F : 64.0F;
         if (d4 < f3 * f3) {
            String displayName = entityItemFrame.getDisplayedItem().getDisplayName();
            if (entityItemFrame.isSneaking()) {
               FontRenderer fontRendererFromRenderManager = this.getFontRendererFromRenderManager();
               GL11.glPushMatrix();
               GL11.glTranslatef((float)d + 0.0F, (float)d2 + entityItemFrame.height + 0.5F, (float)d3);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(-f2, -f2, f2);
               GlStateManager.disableLighting();
               GL11.glTranslatef(0.0F, 0.25F / f2, 0.0F);
               GlStateManager.depthMask(false);
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               Tessellator tessellator = Tessellator.getInstance();
               WorldRenderer worldRenderer = tessellator.getWorldRenderer();
               int n = fontRendererFromRenderManager.calculateNumber(displayName) / 2;
               GlStateManager.disableTexture2D();
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
               worldRenderer.pos(-n - 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               worldRenderer.pos(-n - 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               worldRenderer.pos(n + 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               worldRenderer.pos(n + 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               tessellator.draw();
               GlStateManager.enableTexture2D();
               GlStateManager.depthMask(true);
               fontRendererFromRenderManager.drawString(displayName, -fontRendererFromRenderManager.calculateNumber(displayName) / 2, 0.0F, 553648127);
               GlStateManager.enableLighting();
               GlStateManager.disableBlend();
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            } else {
               this.renderLivingLabel(entityItemFrame, displayName, d, d2, d3, 64);
            }
         }
      }
   }

   public RenderItemFrame(RenderManager renderManager, RenderItem itemRenderer) {
      super(renderManager);
      this.itemFrameModel = new ModelResourceLocation("item_frame", "normal");
      this.mapModel = new ModelResourceLocation("item_frame", "map");
      this.itemRenderer = itemRenderer;
   }

   private void renderItem(EntityItemFrame entityItemFrame) {
      ItemStack displayedItem = entityItemFrame.getDisplayedItem();
      if (displayedItem != null) {
         EntityItem entityItem = new EntityItem(entityItemFrame.worldObj, 0.0, 0.0, 0.0, displayedItem);
         Item item = entityItem.getEntityItem().getItem();
         entityItem.getEntityItem().stackSize = 1;
         entityItem.hoverStart = 0.0F;
         GL11.glPushMatrix();
         GlStateManager.disableLighting();
         int rotation = entityItemFrame.getRotation();
         if (item instanceof ItemMap) {
            rotation = rotation % 4 * 2;
         }

         GL11.glRotatef(rotation * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
         if (!Reflector.checkReflectorConstructor(Reflector.reflectorConstructor9, entityItemFrame, this)) {
            if (item instanceof ItemMap) {
               this.renderManager.renderEngine.bindTexture(mapBackgroundTextures);
               GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
               float f = 0.0078125F;
               GL11.glScalef(f, f, f);
               GL11.glTranslatef(-64.0F, -64.0F, 0.0F);
               MapData mapData = Items.filled_map.getMapData(entityItem.getEntityItem(), entityItemFrame.worldObj);
               GL11.glTranslatef(0.0F, 0.0F, -1.0F);
               if (mapData != null) {
                  this.mc.entityRenderer.getMapItemRenderer().renderMap(mapData, true);
               }
            } else {
               TextureAtlasSprite textureAtlasSprite = null;
               if (item == Items.compass) {
                  textureAtlasSprite = this.mc.getTextureMapBlocks().getAtlasSprite(TextureCompass.locationSprite);
                  if (Shaders.shaderPackLoaded) {
                     ShadersTex.handleTextureManager(this.mc.getTextureManager(), TextureMap.locationBlocksTexture);
                  } else {
                     this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                  }

                  if (textureAtlasSprite instanceof TextureCompass) {
                     TextureCompass textureCompass = (TextureCompass)textureAtlasSprite;
                     double d = textureCompass.currentAngle;
                     double d2 = textureCompass.angleDelta;
                     textureCompass.currentAngle = 0.0;
                     textureCompass.angleDelta = 0.0;
                     textureCompass.updateCompass(
                        entityItemFrame.worldObj, entityItemFrame.posX, entityItemFrame.posZ, MathHelper.wrapAngleTo180_float(180 + entityItemFrame.facingDirection.getHorizontalIndex() * 90), false, true
                     );
                     textureCompass.currentAngle = d;
                     textureCompass.angleDelta = d2;
                  } else {
                     textureAtlasSprite = null;
                  }
               }

               GL11.glScalef(0.5F, 0.5F, 0.5F);
               if (!this.itemRenderer.shouldRenderItemIn3D(entityItem.getEntityItem()) || item instanceof ItemSkull) {
                  GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               }

               GL11.glPushAttrib(8256);
               RenderHelper.enableStandardItemLighting();
               this.itemRenderer.renderItem(entityItem.getEntityItem(), ItemCameraTransforms.TransformType.FIXED);
               GlStateManager.disableLighting();
               GlStateManager.matrixMode(0);
               GlStateManager.matrixMode(1);
               GlStateManager.disableColorMaterial();
               GL11.glPopAttrib();
               if (textureAtlasSprite != null && textureAtlasSprite.getFrameCount() > 0) {
                  textureAtlasSprite.updateAnimation();
               }
            }
         }

         GlStateManager.enableLighting();
         GL11.glPopMatrix();
      }
   }

   public void doRender(EntityItemFrame entityItemFrame, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      BlockPos hangingPosition = entityItemFrame.getHangingPosition();
      double d4 = hangingPosition.getX() - entityItemFrame.posX + d;
      double d5 = hangingPosition.getY() - entityItemFrame.posY + d2;
      double d6 = hangingPosition.getZ() - entityItemFrame.posZ + d3;
      GL11.glTranslated(d4 + 0.5, d5 + 0.5, d6 + 0.5);
      GL11.glRotatef(180.0F - entityItemFrame.rotationYaw, 0.0F, 1.0F, 0.0F);
      this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      BlockRendererDispatcher blockRendererDispatcher = this.mc.getBlockRendererDispatcher();
      ModelManager modelManager = blockRendererDispatcher.getBlockModelShapes().getModelManager();
      IBakedModel iBakedModel;
      if (entityItemFrame.getDisplayedItem() != null && entityItemFrame.getDisplayedItem().getItem() == Items.filled_map) {
         iBakedModel = modelManager.getModel(this.mapModel);
      } else {
         iBakedModel = modelManager.getModel(this.itemFrameModel);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      blockRendererDispatcher.getBlockModelRenderer().renderModelBrightnessColor(iBakedModel, 1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      GL11.glTranslatef(0.0F, 0.0F, 0.4375F);
      this.renderItem(entityItemFrame);
      GL11.glPopMatrix();
      this.renderName(entityItemFrame, d + entityItemFrame.facingDirection.getFrontOffsetX() * 0.3F, d2 - 0.25, d3 + entityItemFrame.facingDirection.getFrontOffsetZ() * 0.3F);
   }
}
