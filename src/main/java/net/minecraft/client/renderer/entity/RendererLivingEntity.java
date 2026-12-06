package net.minecraft.client.renderer.entity;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.event.RenderLivingEvent;
import wtf.novoline.event.RenderNameTagEvent;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.event.RenderStage;
import wtf.novoline.module.Modules;
import cc.novoline.misc.Util15;
import wtf.novoline.utils.render.RenderUtils;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.combat.KillAura;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.visuals.Chams;
import wtf.novoline.module.visuals.CustomHitGlint;
import wtf.novoline.module.visuals.Glow;

public abstract class RendererLivingEntity<T extends EntityLivingBase> extends Render<T> {
   private static final Logger logger = LogManager.getLogger();
   private static final DynamicTexture textureBrightness = new DynamicTexture(16, 16);
   public static float NAME_TAG_RANGE = 64.0F;
   public static float NAME_TAG_RANGE_SNEAK = 32.0F;
   public boolean renderOutlines;
   public ModelBase mainModel;
   public List<LayerRenderer<T>> layerRenderers;
   public FloatBuffer brightnessBuffer = ByteBuffer.allocateDirect(4 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();

   public void renderLayers(T t, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      for (LayerRenderer layerRenderer : this.layerRenderers) {
         boolean flag = this.setBrightness((T)t, f3, layerRenderer.shouldCombineTextures());
         layerRenderer.doRenderLayer(t, f, f2, f3, f4, f5, f6, f7);
         if (flag) {
            this.run();
         }
      }
   }

   public void unsetScoreTeamColor() {
      GlStateManager.enableLighting();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   public void renderLivingAt(T t, double d, double d2, double d3) {
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
   }

   public void setRenderOutlines(boolean flag) {
      this.renderOutlines = flag;
   }

   public float interpolateRotation(float f, float f2, float f3) {
      float f4 = f2 - f;

      while (f4 < -180.0F) {
         f4 += 360.0F;
      }

      while (f4 >= 180.0F) {
         f4 -= 360.0F;
      }

      return f + f3 * f4;
   }

   public <V extends EntityLivingBase, U extends LayerRenderer<V>> boolean addLayer(U u) {
      return this.layerRenderers.add((LayerRenderer<T>)(LayerRenderer)u);
   }

   public float getDeathMaxRotation(T t) {
      return 90.0F;
   }

   private void setNumber(int n) {
      ARBMultitexture.glActiveTextureARB(OpenGlHelper.defaultTexUnit);
      GlStateManager.enableTexture2D();
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.defaultTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PRIMARY_COLOR);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, n);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.defaultTexUnit);
   }

   public float getSwingProgress(T t, float f) {
      return t.getSwingProgress(f);
   }

   private void run() {
      this.setNumber(8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_ALPHA, OpenGlHelper.GL_PRIMARY_COLOR);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_ALPHA, 770);
      ARBMultitexture.glActiveTextureARB(OpenGlHelper.lightmapTexUnit);
      this.unsetBrightness();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      ARBMultitexture.glActiveTextureARB(OpenGlHelper.GL_TEXTURE2);
      GlStateManager.bindTexture(0);
      this.unsetBrightness();
      ARBMultitexture.glActiveTextureARB(OpenGlHelper.defaultTexUnit);
      if (Shaders.shaderPackLoaded) {
         Shaders.setEntityColor(0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   public ModelBase getMainModel() {
      return this.mainModel;
   }

   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      if (WorldClient.flag
         && (
            !Reflector.reflectorConstructor10.isActive()
               || !Reflector.checkReflectorConstructor(Reflector.reflectorConstructor10, t, this, d, d2, d3)
         )) {
         RenderLivingEvent renderLivingEvent = new RenderLivingEvent(this, t, d, d2, d3, RenderStage.PRE);
         EventBus.post(renderLivingEvent);
         if (renderLivingEvent.isCancelled()) {
            return;
         }

         GL11.glPushMatrix();
         GlStateManager.disableCull();
         this.mainModel.swingProgress = this.getSwingProgress((T)t, f2);
         this.mainModel.isRiding = t.isRiding();
         if (Reflector.reflectorMethod38.isActive()) {
            this.mainModel.isRiding = t.isRiding() && t.ridingEntity != null && Reflector.checkObject(t.ridingEntity, Reflector.reflectorMethod38);
         }

         this.mainModel.isChild = t.isChild();

         try {
            float f3 = this.interpolateRotation(t.prevRenderYawOffset, t.renderYawOffset, f2);
            float f4 = this.interpolateRotation(t.prevRotationYawHead, t.rotationYawHead, f2);
            float f5 = t.prevRotationPitch + (t.rotationPitch - t.prevRotationPitch) * f2;
            float f6 = f4 - f3;
            if (this.mainModel.isRiding && t.ridingEntity instanceof EntityLivingBase) {
               EntityLivingBase entityLivingBase = (EntityLivingBase)t.ridingEntity;
               f3 = this.interpolateRotation(entityLivingBase.prevRenderYawOffset, entityLivingBase.renderYawOffset, f2);
               f6 = f4 - f3;
               float f7 = MathHelper.wrapAngleTo180_float(f6);
               if (f7 < -85.0F) {
                  f7 = -85.0F;
               }

               if (f7 >= 85.0F) {
                  f7 = 85.0F;
               }

               f3 = f4 - f7;
               if (f7 * f7 > 2500.0F) {
                  f3 += f7 * 0.2F;
               }
            }

            if (t instanceof EntityPlayerSP) {
               Scaffold module = Modules.SCAFFOLD.getModule();
               KillAura killAura = Modules.KILLAURA.getModule();
               if (module.isEnabled()) {
                  f3 = this.interpolateRotation(module.getPrevYaw(), module.getYaw(), f2);
                  float f8 = this.interpolateRotation(module.getPrevYaw(), module.getYaw(), f2) - f3;
                  float f9 = this.interpolateRotation(module.getPrevPitch(), module.getPitch(), f2);
                  f6 = f8;
                  f5 = f9;
               } else if (killAura.shouldRotate()) {
                  f3 = this.interpolateRotation(killAura.getPrevYaw(), killAura.getYaw(), f2);
                  float f10 = this.interpolateRotation(killAura.getPrevYaw(), killAura.getYaw(), f2) - f3;
                  float f11 = this.interpolateRotation(killAura.getPrevPitch(), killAura.getPitch(), f2);
                  f6 = f10;
                  f5 = f11;
               }
            }

            this.renderLivingAt((T)t, d, d2, d3);
            float f12 = this.handleRotationFloat((T)t, f2);
            this.rotateCorpse((T)t, f12, f3, f2);
            GlStateManager.enableRescaleNormal();
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.preRenderCallback((T)t, f2);
            GL11.glTranslatef(0.0F, -1.5078125F, 0.0F);
            float f13 = t.prevLimbSwingAmount + (t.limbSwingAmount - t.prevLimbSwingAmount) * f2;
            float f14 = t.limbSwing - t.limbSwingAmount * (1.0F - f2);
            if (t.isChild()) {
               f14 *= 3.0F;
            }

            if (f13 > 1.0F) {
               f13 = 1.0F;
            }

            GlStateManager.enableAlpha();
            this.mainModel.setLivingAnimations(t, f14, f13, f2);
            this.mainModel.setRotationAngles(f14, f13, f12, f6, f5, 0.0625F, t);
            if (this.renderOutlines) {
               boolean flag = this.setScoreTeamColor(t);
               this.renderModel((T)t, f14, f13, f12, f6, f5, 0.0625F);
               if (flag) {
                  this.unsetScoreTeamColor();
               }
            } else {
               boolean flag2 = this.setDoRenderBrightness((T)t, f2);
               this.renderModel((T)t, f14, f13, f12, f6, f5, 0.0625F);
               if (flag2) {
                  this.run();
               }

               GlStateManager.depthMask(true);
               CustomHitGlint customHitGlint = Modules.CUSTOMHITGLINT.getModule();
               if (customHitGlint.getLegacyRender().getValue()) {
                  this.renderLayers((T)t, f14, f13, f2, f12, f6, f5, 0.0625F);
               } else {
                  boolean flag3 = this.setBrightness((T)t, f2, true);
                  this.renderLayers((T)t, f14, f13, f2, f12, f6, f5, 0.0625F);
                  if (flag3) {
                     this.run();
                  }
               }
            }

            GlStateManager.disableRescaleNormal();
         } catch (Exception exception) {
            logger.error("Couldn't render entity", exception);
         }

         ARBMultitexture.glActiveTextureARB(OpenGlHelper.lightmapTexUnit);
         GlStateManager.enableTexture2D();
         ARBMultitexture.glActiveTextureARB(OpenGlHelper.defaultTexUnit);
         GlStateManager.enableCull();
         GL11.glPopMatrix();
         if (!this.renderOutlines) {
            super.doRender((T)t, d, d2, d3, f, f2);
         }

         if (Reflector.reflectorConstructor11.isActive()) {
            Reflector.checkReflectorConstructor(Reflector.reflectorConstructor11, t, this, d, d2, d3);
         }
      }

      RenderLivingEvent renderLivingEvent2 = new RenderLivingEvent(this, t, d, d2, d3, RenderStage.POST);
      EventBus.post(renderLivingEvent2);
   }

   public boolean canRenderName(T t) {
      EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
      if (t instanceof EntityPlayer && t != entityPlayerSP) {
         Team team = t.getTeam();
         if (team != null) {
            Team.EnumVisible nameTagVisibility = team.getNameTagVisibility();
            Team team2 = entityPlayerSP.getTeam();
            switch (nameTagVisibility) {
               case ALWAYS:
                  return true;
               case NEVER:
                  return false;
               case HIDE_FOR_OTHER_TEAMS:
                  return team2 == null || team.isSameTeam(team2);
               case HIDE_FOR_OWN_TEAM:
                  return team2 == null || !team.isSameTeam(team2);
               default:
                  return true;
            }
         }
      }

      return Minecraft.isGuiEnabled() && t != this.renderManager.livingPlayer && !t.isInvisibleToPlayer(entityPlayerSP) && t.riddenByEntity == null;
   }

   public float handleRotationFloat(T t, float f) {
      return t.ticksExisted + f;
   }

   public <V extends EntityLivingBase, U extends LayerRenderer<V>> boolean removeLayer(U u) {
      return this.layerRenderers.remove(u);
   }

   public void transformHeldFull3DItemLayer() {
   }

   private boolean setDoRenderBrightness(T t, float f) {
      return this.setBrightness((T)t, f, true);
   }

   private boolean setBrightness(T t, float f, boolean flag) {
      float f2 = t.getBrightness(f);
      int n = this.getColorMultiplier((T)t, f2, f);
      boolean flag2 = (n >> 24 & 0xFF) > 0;
      boolean flag3 = t.hurtTime > 0 || t.deathTime > 0;
      if (!flag2 && !flag3) {
         return false;
      } else if (!flag2 && !flag) {
         return false;
      } else {
         this.setNumber(7681);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
         ARBMultitexture.glActiveTextureARB(OpenGlHelper.lightmapTexUnit);
         GlStateManager.enableTexture2D();
         GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, OpenGlHelper.GL_INTERPOLATE);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.GL_CONSTANT);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PREVIOUS);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE2_RGB, OpenGlHelper.GL_CONSTANT);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_RGB, 768);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND2_RGB, 770);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 7681);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.GL_PREVIOUS);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
         this.brightnessBuffer.position(0);
         float f3 = 1.0F;
         float f4 = 0.0F;
         float f5 = 0.0F;
         CustomHitGlint module = Modules.CUSTOMHITGLINT.getModule();
         if (module.isEnabled()) {
            Color color = module.getColor();
            f3 = color.getRed() / 255.0F;
            f4 = color.getGreen() / 255.0F;
            f5 = color.getBlue() / 255.0F;
         }

         if (flag3) {
            this.brightnessBuffer.put(f3);
            this.brightnessBuffer.put(f4);
            this.brightnessBuffer.put(f5);
            this.brightnessBuffer.put(0.3F);
            if (Shaders.shaderPackLoaded) {
               Shaders.setEntityColor(1.0F, 0.0F, 0.0F, 0.3F);
            }
         } else {
            float f6 = (n >> 24 & 0xFF) / 255.0F;
            float f7 = (n >> 16 & 0xFF) / 255.0F;
            float f8 = (n >> 8 & 0xFF) / 255.0F;
            float f9 = (n & 0xFF) / 255.0F;
            this.brightnessBuffer.put(f7);
            this.brightnessBuffer.put(f8);
            this.brightnessBuffer.put(f9);
            this.brightnessBuffer.put(1.0F - f6);
            if (Shaders.shaderPackLoaded) {
               Shaders.setEntityColor(f7, f8, f9, 1.0F - f6);
            }
         }

         this.brightnessBuffer.flip();
         GL11.glTexEnv(8960, 8705, this.brightnessBuffer);
         ARBMultitexture.glActiveTextureARB(OpenGlHelper.GL_TEXTURE2);
         GlStateManager.enableTexture2D();
         GlStateManager.bindTexture(textureBrightness.getGlTextureId());
         GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.GL_PREVIOUS);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.lightmapTexUnit);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_RGB, 768);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 7681);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.GL_PREVIOUS);
         GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
         ARBMultitexture.glActiveTextureARB(OpenGlHelper.defaultTexUnit);
         return true;
      }
   }

   public void renderModel(T t, float f, float f2, float f3, float f4, float f5, float f6) {
      boolean flag = !t.isInvisible();
      boolean flag2 = !flag && !t.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer);
      if (flag || flag2) {
         if (!this.bindEntityTexture((T)t)) {
            return;
         }

         if (flag2) {
            GL11.glPushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 0.15F);
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.alphaFunc(516, 0.003921569F);
         }

         Glow glow = Modules.GLOW.getModule();
         if (glow.isEnabled() && glow.getMode().checkText2("Outline") && !glow.getTargets().isEmpty() && glow.checkEntity2(t)) {
            GL11.glPushMatrix();
            GlStateManager.depthMask(true);
            Util15.run();
            GL11.glPushAttrib(1048575);
            GL11.glDisable(3008);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glLineWidth(3.0F);
            GL11.glEnable(2848);
            GL11.glEnable(2960);
            GL11.glClear(1024);
            GL11.glClearStencil(15);
            GL11.glStencilFunc(512, 1, 15);
            GL11.glStencilOp(7681, 7681, 7681);
            GL11.glPolygonMode(1032, 6913);
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
            GL11.glStencilFunc(512, 0, 15);
            GL11.glStencilOp(7681, 7681, 7681);
            GL11.glPolygonMode(1032, 6914);
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
            GL11.glStencilFunc(514, 1, 15);
            GL11.glStencilOp(7680, 7680, 7680);
            GL11.glPolygonMode(1032, 6913);
            Util15.handleGlow(glow, t, t.ticksElytraFlying -= 9);
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
            GL11.glPolygonOffset(1.0F, 2000000.0F);
            GL11.glDisable(10754);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            GL11.glDisable(2960);
            GL11.glDisable(2848);
            GL11.glHint(3154, 4352);
            GL11.glEnable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            GL11.glPopAttrib();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
         }

         Chams module = Modules.CHAMS.getModule();
         if (module.isEnabled()
            && (module.getMode().checkText2("Basic") || module.isEnabled2())
            && !module.getTargets().isEmpty()
            && module.shouldRender(t)) {
            int n = module.getRainbow().getValue() ? Colors.hudRainbow(0L) : module.getChamsHidden().getColor().getRGB();
            GL11.glPushAttrib(-1);
            GlStateManager.enableBlend();
            GL11.glBlendFunc(770, 771);
            if (module.getMode().checkText2("Basic")) {
               GlStateManager.disableTexture2D();
            }

            GlStateManager.handleState2(!module.getChamsMaterial().getValue());
            GL11.glColor4f(
               (n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, Math.max(0.11764706F, module.getAlpha() / 255.0F)
            );
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GlStateManager.disableDepth();
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
            GlStateManager.enableDepth();
            n = module.getRainbow().getValue() ? RenderUtils.getRainbowColor() : module.getChamsVisible().getColor().getRGB();
            GL11.glColor4f(
               (n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, Math.max(0.11764706F, module.getAlpha() / 255.0F)
            );
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
            GlStateManager.handleState(!module.getChamsMaterial().getValue());
            if (module.getMode().checkText2("Basic")) {
               GlStateManager.enableTexture2D();
            }

            GlStateManager.disableBlend();
            GL11.glPopAttrib();
         } else {
            this.mainModel.render(t, f, f2, f3, f4, f5, f6);
         }

         if (flag2) {
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            GL11.glPopMatrix();
            GlStateManager.depthMask(true);
         }
      }
   }

   public void renderName(T t, double d, double d2, double d3) {
      RenderNameTagEvent renderNameTagEvent = new RenderNameTagEvent(t);
      EventBus.post(renderNameTagEvent);
      if (!renderNameTagEvent.isCancelled()) {
         if (!Reflector.reflectorConstructor12.isActive()
            || !Reflector.checkReflectorConstructor(Reflector.reflectorConstructor12, t, this, d, d2, d3)) {
            if (this.canRenderName((T)t)) {
               double d4 = t.getDistanceSqToEntity(this.renderManager.livingPlayer);
               float f = t.isSneaking() ? NAME_TAG_RANGE_SNEAK : NAME_TAG_RANGE;
               if (d4 < f * f) {
                  String formattedText = t.getDisplayName().getFormattedText();
                  GlStateManager.alphaFunc(516, 0.1F);
                  if (t.isSneaking()) {
                     FontRenderer fontRendererFromRenderManager = this.getFontRendererFromRenderManager();
                     GL11.glPushMatrix();
                     GL11.glTranslatef((float)d, (float)d2 + t.height + 0.5F - (t.isChild() ? t.height / 2.0F : 0.0F), (float)d3);
                     GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
                     GL11.glScalef(-0.02666667F, -0.02666667F, 0.02666667F);
                     GL11.glTranslatef(0.0F, 9.374999F, 0.0F);
                     GlStateManager.disableLighting();
                     GlStateManager.depthMask(false);
                     GlStateManager.enableBlend();
                     GlStateManager.disableTexture2D();
                     GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                     int n = fontRendererFromRenderManager.calculateNumber(formattedText) / 2;
                     Tessellator tessellator = Tessellator.getInstance();
                     WorldRenderer worldRenderer = tessellator.getWorldRenderer();
                     worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
                     worldRenderer.pos(-n - 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
                     worldRenderer.pos(-n - 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
                     worldRenderer.pos(n + 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
                     worldRenderer.pos(n + 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
                     tessellator.draw();
                     GlStateManager.enableTexture2D();
                     GlStateManager.depthMask(true);
                     fontRendererFromRenderManager.drawString(formattedText, -fontRendererFromRenderManager.calculateNumber(formattedText) / 2, 0.0F, 553648127);
                     GlStateManager.enableLighting();
                     GlStateManager.disableBlend();
                     GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                     GL11.glPopMatrix();
                  } else {
                     this.renderOffsetLivingLabel((T)t, d, d2 - (t.isChild() ? t.height / 2.0F : 0.0), d3, formattedText, 0.02666667F, d4);
                  }
               }
            }

            if (Reflector.reflectorConstructor13.isActive()) {
               Reflector.checkReflectorConstructor(Reflector.reflectorConstructor13, t, this, d, d2, d3);
            }
         }
      }
   }

   static {
      int[] textureData = textureBrightness.getTextureData();

      for (int i = 0; i < 256; i++) {
         textureData[i] = -1;
      }

      textureBrightness.updateDynamicTexture();
   }

   public RendererLivingEntity(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager);
      this.layerRenderers = Lists.<LayerRenderer<T>>newArrayList();
      this.renderOutlines = false;
      this.mainModel = mainModel;
      this.shadowSize = shadowSize;
   }

   public void preRenderCallback(T t, float f) {
   }

   private void unsetBrightness() {
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, 5890);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, 5890);
   }

   public int getColorMultiplier(T t, float f, float f2) {
      return 0;
   }

   public void rotateCorpse(T t, float f, float f2, float f3) {
      GL11.glRotatef(180.0F - f2, 0.0F, 1.0F, 0.0F);
      if (t.deathTime > 0) {
         float f4 = (t.deathTime + f3 - 1.0F) / 20.0F * 1.6F;
         f4 = (float)Math.sqrt(f4);
         if (f4 > 1.0F) {
            f4 = 1.0F;
         }

         GL11.glRotatef(f4 * this.getDeathMaxRotation((T)t), 0.0F, 0.0F, 1.0F);
      } else {
         String string = EnumChatFormatting.getTextWithoutFormattingCodes(t.getName());
         if (string != null
            && (string.equals("Dinnerbone") || string.equals("Grumm"))
            && (!(t instanceof EntityPlayer) || ((EntityPlayer)t).isWearing(EnumPlayerModelParts.CAPE))) {
            GL11.glTranslatef(0.0F, t.height + 0.1F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         }
      }
   }

   public boolean setScoreTeamColor(EntityLivingBase entityLivingBase) {
      int n = 16777215;
      if (entityLivingBase instanceof EntityPlayer) {
         ScorePlayerTeam scorePlayerTeam = (ScorePlayerTeam)entityLivingBase.getTeam();
         if (scorePlayerTeam != null) {
            String string = FontRenderer.getFormatFromString(scorePlayerTeam.getColorPrefix());
            if (string.length() >= 2) {
               n = this.getFontRendererFromRenderManager().getColorCode(string.charAt(1));
            }
         }
      }

      float f = (n >> 16 & 0xFF) / 255.0F;
      float f2 = (n >> 8 & 0xFF) / 255.0F;
      float f3 = (n & 0xFF) / 255.0F;
      GlStateManager.disableLighting();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.color(f, f2, f3, 1.0F);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      return true;
   }
}
