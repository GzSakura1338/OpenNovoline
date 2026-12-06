package net.optifine.shaders;

import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumWorldBlockLayer;
import net.optifine.reflect.Reflector;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class ShadersRender {
   public static void handleEntityRenderer(EntityRenderer entityRenderer, float f) {
      if (Shaders.usedShadowDepthBuffers > 0 && --Shaders.shadowPassCounter <= 0) {
         Minecraft minecraft = Minecraft.getMinecraft();
         minecraft.mcProfiler.endStartSection("shadow pass");
         RenderGlobal renderGlobal = minecraft.renderGlobal;
         Shaders.isShadowPass = true;
         Shaders.shadowPassCounter = Shaders.shadowPassInterval;
         Shaders.intValue2 = minecraft.gameSettings.getNumber();
         minecraft.gameSettings.setNumber(1);
         Shaders.checkGLError("pre shadow");
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         minecraft.mcProfiler.endStartSection("shadow clear");
         EXTFramebufferObject.glBindFramebufferEXT(36160, Shaders.sfb);
         Shaders.checkGLError("shadow bind sfb");
         Shaders.handleNumber(30);
         minecraft.mcProfiler.endStartSection("shadow camera");
         entityRenderer.setupCameraTransform(f, 2);
         Shaders.setCameraShadow(f);
         ActiveRenderInfo.updateRenderInfo(minecraft.thePlayer, minecraft.gameSettings.getNumber() == 2);
         Shaders.checkGLError("shadow camera");
         GL20.glDrawBuffers(Shaders.sfbDrawBuffers);
         Shaders.checkGLError("shadow drawbuffers");
         GL11.glReadBuffer(0);
         Shaders.checkGLError("shadow readbuffer");
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, Shaders.sfbDepthTextures.get(0), 0);
         if (Shaders.usedShadowColorBuffers != 0) {
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, Shaders.sfbColorTextures.get(0), 0);
         }

         Shaders.checkFramebufferStatus("shadow fb");
         GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glClear(Shaders.usedShadowColorBuffers != 0 ? 16640 : 256);
         Shaders.checkGLError("shadow clear");
         minecraft.mcProfiler.endStartSection("shadow frustum");
         ClippingHelper clippingHelper = ClippingHelperShadow.getInstance();
         minecraft.mcProfiler.endStartSection("shadow culling");
         Frustum frustum = new Frustum(clippingHelper);
         Entity renderViewEntity = minecraft.getRenderViewEntity();
         double d = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
         double d2 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
         double d3 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
         frustum.setPosition(d, d2, d3);
         GlStateManager.shadeModel(7425);
         GlStateManager.enableDepth();
         GlStateManager.depthFunc(515);
         GlStateManager.depthMask(true);
         GlStateManager.colorMask(true, true, true, true);
         GlStateManager.disableCull();
         minecraft.mcProfiler.endStartSection("shadow prepareterrain");
         minecraft.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         minecraft.mcProfiler.endStartSection("shadow setupterrain");
         int n = entityRenderer.frameCount++;
         renderGlobal.setupTerrain(renderViewEntity, f, frustum, n, minecraft.thePlayer.isSpectator());
         minecraft.mcProfiler.endStartSection("shadow updatechunks");
         minecraft.mcProfiler.endStartSection("shadow terrain");
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GlStateManager.disableAlpha();
         renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.SOLID, f, 2, renderViewEntity);
         Shaders.checkGLError("shadow terrain solid");
         GlStateManager.enableAlpha();
         renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.CUTOUT_MIPPED, f, 2, renderViewEntity);
         Shaders.checkGLError("shadow terrain cutoutmipped");
         minecraft.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
         renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.CUTOUT, f, 2, renderViewEntity);
         Shaders.checkGLError("shadow terrain cutout");
         minecraft.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
         GlStateManager.shadeModel(7424);
         GlStateManager.alphaFunc(516, 0.1F);
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         minecraft.mcProfiler.endStartSection("shadow entities");
         if (Reflector.reflectorMethod73.isActive()) {
            Reflector.handleReflectorMethod(Reflector.reflectorMethod73, 0);
         }

         renderGlobal.renderEntities(renderViewEntity, frustum, f);
         Shaders.checkGLError("shadow entities");
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GlStateManager.depthMask(true);
         GlStateManager.disableBlend();
         GlStateManager.enableCull();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.alphaFunc(516, 0.1F);
         if (Shaders.usedShadowDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33989);
            Shaders.checkGLError("pre copy shadow depth");
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, Shaders.shadowMapWidth, Shaders.shadowMapHeight);
            Shaders.checkGLError("copy shadow depth");
            GlStateManager.setActiveTexture(33984);
         }

         GlStateManager.disableBlend();
         GlStateManager.depthMask(true);
         minecraft.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         GlStateManager.shadeModel(7425);
         Shaders.checkGLError("shadow pre-translucent");
         GL20.glDrawBuffers(Shaders.sfbDrawBuffers);
         Shaders.checkGLError("shadow drawbuffers pre-translucent");
         Shaders.checkFramebufferStatus("shadow pre-translucent");
         if (Shaders.isRenderShadowTranslucent()) {
            minecraft.mcProfiler.endStartSection("shadow translucent");
            renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.TRANSLUCENT, f, 2, renderViewEntity);
            Shaders.checkGLError("shadow translucent");
         }

         if (Reflector.reflectorMethod73.isActive()) {
            RenderHelper.enableStandardItemLighting();
            Reflector.createObject2(Reflector.reflectorMethod73, 1);
            renderGlobal.renderEntities(renderViewEntity, frustum, f);
            Reflector.createObject2(Reflector.reflectorMethod73, -1);
            GlStateManager.disableLighting();
            GlStateManager.matrixMode(0);
            GlStateManager.matrixMode(1);
            GlStateManager.disableColorMaterial();
            Shaders.checkGLError("shadow entities 1");
         }

         GlStateManager.shadeModel(7424);
         GlStateManager.depthMask(true);
         GlStateManager.enableCull();
         GlStateManager.disableBlend();
         GL11.glFlush();
         Shaders.checkGLError("shadow flush");
         Shaders.isShadowPass = false;
         minecraft.gameSettings.setNumber(Shaders.intValue2);
         minecraft.mcProfiler.endStartSection("shadow postprocess");
         if (Shaders.hasGlGenMipmap) {
            if (Shaders.usedShadowDepthBuffers >= 1) {
               if (Shaders.shadowMipmapEnabled[0]) {
                  GlStateManager.setActiveTexture(33988);
                  GlStateManager.bindTexture(Shaders.sfbDepthTextures.get(0));
                  GL30.glGenerateMipmap(3553);
                  GL11.glTexParameteri(3553, 10241, Shaders.shadowFilterNearest[0] ? 9984 : 9987);
               }

               if (Shaders.usedShadowDepthBuffers >= 2 && Shaders.shadowMipmapEnabled[1]) {
                  GlStateManager.setActiveTexture(33989);
                  GlStateManager.bindTexture(Shaders.sfbDepthTextures.get(1));
                  GL30.glGenerateMipmap(3553);
                  GL11.glTexParameteri(3553, 10241, Shaders.shadowFilterNearest[1] ? 9984 : 9987);
               }

               GlStateManager.setActiveTexture(33984);
            }

            if (Shaders.usedShadowColorBuffers >= 1) {
               if (Shaders.shadowColorMipmapEnabled[0]) {
                  GlStateManager.setActiveTexture(33997);
                  GlStateManager.bindTexture(Shaders.sfbColorTextures.get(0));
                  GL30.glGenerateMipmap(3553);
                  GL11.glTexParameteri(3553, 10241, Shaders.shadowColorFilterNearest[0] ? 9984 : 9987);
               }

               if (Shaders.usedShadowColorBuffers >= 2 && Shaders.shadowColorMipmapEnabled[1]) {
                  GlStateManager.setActiveTexture(33998);
                  GlStateManager.bindTexture(Shaders.sfbColorTextures.get(1));
                  GL30.glGenerateMipmap(3553);
                  GL11.glTexParameteri(3553, 10241, Shaders.shadowColorFilterNearest[1] ? 9984 : 9987);
               }

               GlStateManager.setActiveTexture(33984);
            }
         }

         Shaders.checkGLError("shadow postprocess");
         EXTFramebufferObject.glBindFramebufferEXT(36160, Shaders.dfb);
         GL11.glViewport(0, 0, Shaders.renderWidth, Shaders.renderHeight);
         Shaders.activeDrawBuffers = null;
         minecraft.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         Shaders.handleNumber(7);
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         Shaders.checkGLError("shadow end");
      }
   }

   public static void renderFPOverlay(EntityRenderer entityRenderer, float f, int n) {
      if (!Shaders.isShadowPass) {
         GlStateManager.disableLighting();
         GlStateManager.disableBlend();
         entityRenderer.renderHand(f, n, false, true, false);
         Shaders.endFPOverlay();
      }
   }

   public static void renderEnchantedGlintEnd() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(16);
      } else {
         Shaders.handleNumber(0);
      }
   }

   public static void renderHand0(EntityRenderer entityRenderer, float f, int n) {
      if (!Shaders.isShadowPass) {
         boolean flag = Shaders.renderItemKeepDepthMask;
         if (!flag) {
            Shaders.readCenterDepth();
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glMatrixMode(5889);
            GL11.glPushMatrix();
            GL11.glMatrixMode(5888);
            Shaders.handleNumber(19);
            Shaders.checkGLError("beginHand");
            Shaders.checkFramebufferStatus("beginHand");
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            entityRenderer.renderHand(f, n, true, false, false);
            Shaders.checkGLError("pre endHand");
            Shaders.checkFramebufferStatus("pre endHand");
            GL11.glMatrixMode(5889);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            GlStateManager.blendFunc(770, 771);
            Shaders.checkGLError("endHand");
         }
      }
   }

   public static void postRenderChunkLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      if (OpenGlHelper.useVbo()) {
         GL11.glDisableClientState(32885);
         GL20.glDisableVertexAttribArray(Shaders.midTexCoordAttrib);
         GL20.glDisableVertexAttribArray(Shaders.tangentAttrib);
         GL20.glDisableVertexAttribArray(Shaders.entityAttrib);
      }

      if (Shaders.isRenderBackFace(enumWorldBlockLayer)) {
         GlStateManager.enableCull();
      }
   }

   public static void run3() {
   }

   public static void endTranslucent() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(3);
      }
   }

   public static void endTerrain() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(3);
      }
   }

   public static void endBlockDamage() {
      if (Shaders.isRenderingWorld) {
         GlStateManager.depthMask(true);
         Shaders.handleNumber(3);
      }
   }

   public static void preRenderChunkLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
      if (Shaders.isRenderBackFace(enumWorldBlockLayer)) {
         GlStateManager.disableCull();
      }

      if (OpenGlHelper.useVbo()) {
         GL11.glEnableClientState(32885);
         GL20.glEnableVertexAttribArray(Shaders.midTexCoordAttrib);
         GL20.glEnableVertexAttribArray(Shaders.tangentAttrib);
         GL20.glEnableVertexAttribArray(Shaders.entityAttrib);
      }
   }

   public static void beginTranslucent() {
      if (Shaders.isRenderingWorld) {
         if (Shaders.usedDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33995);
            Shaders.checkGLError("pre copy depth");
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, Shaders.renderWidth, Shaders.renderHeight);
            Shaders.checkGLError("copy depth");
            GlStateManager.setActiveTexture(33984);
         }

         Shaders.handleNumber(12);
      }
   }

   public static void run() {
   }

   public static void beginTerrainSolid() {
      if (Shaders.isRenderingWorld) {
         Shaders.fogEnabled = true;
         Shaders.handleNumber(7);
      }
   }

   public static void renderHand1(EntityRenderer entityRenderer, float f, int n) {
      if (!Shaders.isShadowPass) {
         Shaders.readCenterDepth();
         GlStateManager.enableBlend();
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glMatrixMode(5888);
         Shaders.handleNumber(19);
         Shaders.checkGLError("beginHand");
         Shaders.checkFramebufferStatus("beginHand");
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         entityRenderer.renderHand(f, n, true, false, true);
         Shaders.checkGLError("pre endHand");
         Shaders.checkFramebufferStatus("pre endHand");
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GlStateManager.blendFunc(770, 771);
         Shaders.checkGLError("endHand");
      }
   }

   public static void renderItemFP(ItemRenderer itemRenderer, float f, boolean flag) {
      GlStateManager.depthMask(true);
      if (flag) {
         GlStateManager.depthFunc(519);
         GL11.glPushMatrix();
         IntBuffer intBuffer = Shaders.activeDrawBuffers;
         Shaders.setDrawBuffers(Shaders.drawBuffersNone);
         Shaders.isEntitiesGlowing = true;
         itemRenderer.renderItemInFirstPerson(f);
         Shaders.isEntitiesGlowing = false;
         Shaders.setDrawBuffers(intBuffer);
         GL11.glPopMatrix();
      }

      GlStateManager.depthFunc(515);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      itemRenderer.renderItemInFirstPerson(f);
   }

   public static void beginTerrainCutoutMipped() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(7);
      }
   }

   public static void beginBlockDamage() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(11);
         if (Shaders.intValueArray2[11] == Shaders.intValueArray2[7]) {
            Shaders.setDrawBuffers(Shaders.drawBuffersColorAtt0);
            GlStateManager.depthMask(false);
         }
      }
   }

   public static void run2() {
   }

   public static void beginTerrainCutout() {
      if (Shaders.isRenderingWorld) {
         Shaders.handleNumber(7);
      }
   }
}
