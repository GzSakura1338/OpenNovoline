package net.minecraft.client.renderer;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.gui.NovolineMainMenu;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.Novoline;
import wtf.novoline.event.Render3DEvent;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.CustomShaderGroup;
import cc.novoline.synthetic.SpawnParticleCall;
import wtf.novoline.event.EventBus;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseFilter;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.CustomColors;
import net.optifine.Lagometer;
import net.optifine.RandomEntities;
import net.optifine.reflect.Reflector;
import net.optifine.reflect.ReflectorForge;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersRender;
import net.optifine.util.TextureUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;
import wtf.novoline.module.Module;
import wtf.novoline.module.combat.Reach;
import wtf.novoline.module.player.ChestStealer;
import wtf.novoline.module.visuals.Atmosphere;
import wtf.novoline.module.visuals.Brightness;
import wtf.novoline.module.visuals.Camera;

public class EntityRenderer implements IResourceManagerReloadListener {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation RESOURCE_LOCATION = new ResourceLocation("textures/environment/rain.png");
   private static final ResourceLocation RESOURCE_LOCATION2 = new ResourceLocation("textures/environment/snow.png");
   private static final ResourceLocation[] shaderResourceLocations = new ResourceLocation[]{
      new ResourceLocation("shaders/post/notch.json"),
      new ResourceLocation("shaders/post/fxaa.json"),
      new ResourceLocation("shaders/post/art.json"),
      new ResourceLocation("shaders/post/bumpy.json"),
      new ResourceLocation("shaders/post/blobs2.json"),
      new ResourceLocation("shaders/post/pencil.json"),
      new ResourceLocation("shaders/post/color_convolve.json"),
      new ResourceLocation("shaders/post/deconverge.json"),
      new ResourceLocation("shaders/post/flip.json"),
      new ResourceLocation("shaders/post/invert.json"),
      new ResourceLocation("shaders/post/ntsc.json"),
      new ResourceLocation("shaders/post/outline.json"),
      new ResourceLocation("shaders/post/phosphor.json"),
      new ResourceLocation("shaders/post/scan_pincushion.json"),
      new ResourceLocation("shaders/post/sobel.json"),
      new ResourceLocation("shaders/post/bits.json"),
      new ResourceLocation("shaders/post/desaturate.json"),
      new ResourceLocation("shaders/post/green.json"),
      new ResourceLocation("shaders/post/blur.json"),
      new ResourceLocation("shaders/post/wobble.json"),
      new ResourceLocation("shaders/post/blobs.json"),
      new ResourceLocation("shaders/post/antialias.json"),
      new ResourceLocation("shaders/post/creeper.json"),
      new ResourceLocation("shaders/post/spider.json")
   };
   public static final int shaderCount = shaderResourceLocations.length;
   public static int anaglyphField;
   private int rainSoundCounter;
   public float fogColorGreen;
   public float fogColorRed;
   private boolean drawBlockOutline;
   private final ResourceLocation locationLightMap;
   public ShaderGroup theShaderGroup;
   private int serverWaitTime;
   private float floatValue;
   private float fogColor1;
   private float bossColorModifier;
   private float smoothCamPartialTicks;
   private long lastServerTime;
   private boolean initialized;
   private boolean renderHand;
   private float fovModifierHand;
   private ShaderGroup[] fxaaShaders;
   private final DynamicTexture lightmapTexture;
   public float fogColorBlue;
   private final int[] lightmapColors;
   private boolean lightmapUpdateNeeded;
   public ItemRenderer itemRenderer;
   private Entity pointedEntity;
   private final MapItemRenderer theMapItemRenderer;
   private float[] rainYCoords;
   private double cameraPitch;
   private float clipDistance;
   private float smoothCamYaw;
   private int rendererUpdateCount;
   private Minecraft mc;
   private long renderEndNanoTime;
   private boolean cloudFog;
   private float avgServerTickDiff;
   private long prevFrameTime;
   private float smoothCamFilterY;
   private float torchFlickerX;
   private float bossColorModifierPrev;
   private float fogColor2;
   private int lastServerTicks;
   private boolean debugView;
   private Random random = new Random();
   private final IResourceManager resourceManager;
   private float fovModifierHandPrev;
   public boolean flag;
   private float smoothCamPitch;
   public static boolean anaglyphEnable;
   private float[] rainXCoords;
   private FloatBuffer fogColorBuffer;
   private MouseFilter mouseFilterYAxis;
   private float torchFlickerDX;
   private float thirdPersonDistanceTemp;
   private float floatValue2;
   private double doubleValue;
   private int debugViewDirection;
   private double doubleValue2;
   private long longValue;
   private boolean useShader;
   private boolean fogStandard;
   private float avgServerTimeDiff;
   private int shaderIndex;
   private float smoothCamFilterX;
   private int serverWaitTimeCurrent;
   private World updatedWorld;
   private MouseFilter mouseFilterXAxis = new MouseFilter();
   private float farPlaneDistance;
   public int frameCount;

   private void renderHand(float f, int n) {
      this.renderHand(f, n, true, true, false);
   }

   public void setupCameraTransform(float f, int n) {
      this.farPlaneDistance = this.mc.gameSettings.renderDistanceChunks * 16;
      if (Config.isEnabled8()) {
         this.farPlaneDistance *= 0.95F;
      }

      if (Config.isFogFast()) {
         this.farPlaneDistance *= 0.83F;
      }

      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      float f2 = 0.07F;
      if (this.mc.gameSettings.anaglyph) {
         GL11.glTranslatef(-(n * 2 - 1) * f2, 0.0F, 0.0F);
      }

      this.clipDistance = this.farPlaneDistance * 2.0F;
      if (this.clipDistance < 173.0F) {
         this.clipDistance = 173.0F;
      }

      if (this.mc.theWorld.provider.getDimensionId() == 1) {
         this.clipDistance = 256.0F;
      }

      if (this.doubleValue2 != 1.0) {
         GL11.glTranslatef((float)this.cameraPitch, (float)(-this.doubleValue), 0.0F);
         GL11.glScaled(this.doubleValue2, this.doubleValue2, 1.0);
      }

      Project.gluPerspective(this.getFOVModifier(f, true), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.clipDistance);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      if (this.mc.gameSettings.anaglyph) {
         GL11.glTranslatef((n * 2 - 1) * 0.1F, 0.0F, 0.0F);
      }

      this.hurtCameraEffect(f);
      if (this.mc.gameSettings.viewBobbing) {
         this.setupViewBobbing(f);
      }

      float f3 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * f;
      if (f3 > 0.0F) {
         int n2 = 20;
         if (this.mc.thePlayer.isPotionActive(Potion.confusion)) {
            n2 = 7;
         }

         float f4 = 5.0F / (f3 * f3 + 5.0F) - f3 * 0.04F;
         f4 *= f4;
         GL11.glRotatef((this.rendererUpdateCount + f) * n2, 0.0F, 1.0F, 1.0F);
         GL11.glScalef(1.0F / f4, 1.0F, 1.0F);
         GL11.glRotatef(-(this.rendererUpdateCount + f) * n2, 0.0F, 1.0F, 1.0F);
      }

      this.orientCamera(f);
      if (this.debugView) {
         switch (this.debugViewDirection) {
            case 0:
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 1:
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 2:
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 3:
               GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
               break;
            case 4:
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         }
      }
   }

   public void updateCameraAndRender(float f, long l) {
      this.frameInit();
      boolean active = Display.isActive();
      if (!active && this.mc.gameSettings.pauseOnLostFocus && (!this.mc.gameSettings.touchscreen || !Mouse.isButtonDown(1))) {
         if (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.prevFrameTime > 500L) {
            this.mc.displayInGameMenu();
         }
      } else {
         this.prevFrameTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      }

      this.mc.mcProfiler.startSection("mouse");
      if (active && Minecraft.isRunningOnMac && this.mc.inGameHasFocus && !Mouse.isInsideWindow()) {
         Mouse.setGrabbed(false);
         Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
         Mouse.setGrabbed(true);
      }

      ChestStealer chestStealer = Novoline.getInstance().isNotInitialized() ? null : Modules.CHESTSTEALER.getModule();
      if ((this.mc.inGameHasFocus || chestStealer != null && chestStealer.shouldRotateCamera()) && active) {
         this.mc.mouseHelper.mouseXYChange();
         float f2 = this.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
         float f3 = f2 * f2 * f2 * 8.0F;
         float f4 = this.mc.mouseHelper.deltaX * f3;
         float f5 = this.mc.mouseHelper.deltaY * f3;
         int n = 1;
         if (this.mc.gameSettings.invertMouse) {
            n = -1;
         }

         if (this.mc.gameSettings.smoothCamera) {
            this.smoothCamYaw += f4;
            this.smoothCamPitch += f5;
            float f6 = f - this.smoothCamPartialTicks;
            this.smoothCamPartialTicks = f;
            f4 = this.smoothCamFilterX * f6;
            f5 = this.smoothCamFilterY * f6;
         } else {
            this.smoothCamYaw = 0.0F;
            this.smoothCamPitch = 0.0F;
         }

         this.mc.thePlayer.setAngles(f4, f5 * n);
      }

      this.mc.mcProfiler.endSection();
      if (!this.mc.skipRenderWorld) {
         anaglyphEnable = this.mc.gameSettings.anaglyph;
         ScaledResolution scaledResolution = new ScaledResolution(this.mc);
         int scaledWidth = scaledResolution.getScaledWidth();
         int scaledHeight = scaledResolution.getScaledHeight();
         int n4 = Mouse.getX() * scaledWidth / this.mc.displayWidth;
         int n5 = scaledHeight - Mouse.getY() * scaledHeight / this.mc.displayHeight - 1;
         int n6 = this.mc.gameSettings.limitFramerate;
         if (this.mc.theWorld != null) {
            this.mc.mcProfiler.startSection("level");
            int n7 = Math.min(this.mc.getRightClickDelayTimer(), n6);
            n7 = Math.max(n7, 60);
            long l2 = System.nanoTime() - l;
            long l3 = Math.max(1000000000 / n7 / 4 - l2, 0L);
            this.renderWorld(f, System.nanoTime() + l3);
            if (OpenGlHelper.shadersSupported) {
               this.mc.renderGlobal.renderEntityOutlineFramebuffer();
               if (this.theShaderGroup != null && this.useShader) {
                  GL11.glMatrixMode(5890);
                  GL11.glPushMatrix();
                  GL11.glLoadIdentity();
                  this.theShaderGroup.loadShaderGroup(f);
                  GL11.glPopMatrix();
               }

               this.mc.getFramebuffer().bindFramebuffer(true);
            }

            this.renderEndNanoTime = System.nanoTime();
            this.mc.mcProfiler.endStartSection("gui");
            if (!this.mc.gameSettings.hideGUI || this.mc.currentScreen != null) {
               GlStateManager.alphaFunc(516, 0.1F);
               this.mc.ingameGUI.renderGameOverlay(f);
               if (this.mc.gameSettings.ofShowFps && !this.mc.gameSettings.showDebugInfo) {
                  Config.drawFps();
               }

               if (this.mc.gameSettings.showDebugInfo) {
                  Lagometer.showLagometer(scaledResolution);
               }
            }

            this.mc.mcProfiler.endSection();
         } else {
            GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            this.setupOverlayRendering();
            this.renderEndNanoTime = System.nanoTime();
            TileEntityRendererDispatcher.instance.renderEngine = this.mc.getTextureManager();
         }

         if (this.mc.currentScreen != null) {
            GlStateManager.clear(256);

            try {
               if (Reflector.reflectorMethod54.isActive()) {
                  Reflector.handleReflectorMethod(Reflector.reflectorMethod54, this.mc.currentScreen, n4, n5, f);
               } else {
                  this.mc.currentScreen.drawScreen(n4, n5, f);
               }
            } catch (Throwable throwable) {
               CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Rendering screen");
               CrashReportCategory crashReportCategory = crashReport.makeCategory("Screen render details");
               crashReportCategory.addCrashSectionCallable("Screen name", new Callable<String>() {
                  public String call() throws Exception {
                     return Minecraft.getMinecraft().currentScreen.getClass().getCanonicalName();
                  }
               });
               crashReportCategory.addCrashSectionCallable(
                  "Mouse location", () -> String.format("Scaled: (%d, %d). Absolute: (%d, %d)", n4, n5, Mouse.getX(), Mouse.getY())
               );
               crashReportCategory.addCrashSectionCallable(
                  "Screen size",
                  () -> String.format(
                     "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
                     scaledResolution.getScaledWidth(),
                     scaledResolution.getScaledHeight(),
                     this.mc.displayWidth,
                     this.mc.displayHeight,
                     scaledResolution.getScaleFactor()
                  )
               );
               throw new ReportedException(crashReport);
            }
         }
      }

      this.frameFinish();
      this.waitForServerThread();
      Lagometer.updateLagometer();
      if (this.mc.gameSettings.ofProfiler) {
         this.mc.gameSettings.showDebugProfilerChart = true;
      }
   }

   private void updateTorchFlicker() {
      this.torchFlickerDX = (float)(this.torchFlickerDX + (Math.random() - Math.random()) * Math.random() * Math.random());
      this.torchFlickerDX = (float)(this.torchFlickerDX * 0.9);
      this.torchFlickerX = this.torchFlickerX + (this.torchFlickerDX - this.torchFlickerX);
      this.lightmapUpdateNeeded = true;
   }

   private void renderWorldPass(int n, float f, long l) {
      boolean flag2 = Shaders.shaderPackLoaded;
      if (flag2) {
         Shaders.beginRenderPass(n, f, l);
      }

      RenderGlobal renderGlobal = this.mc.renderGlobal;
      EffectRenderer effectRenderer = this.mc.effectRenderer;
      boolean drawBlockOutline = this.isDrawBlockOutline();
      GlStateManager.enableCull();
      this.mc.mcProfiler.endStartSection("clear");
      if (flag2) {
         Shaders.setViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      } else {
         GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      }

      this.updateFogColor(f);
      GlStateManager.clear(16640);
      if (flag2) {
         Shaders.clearRenderBuffer();
      }

      this.mc.mcProfiler.endStartSection("camera");
      this.setupCameraTransform(f, n);
      if (flag2) {
         Shaders.setCamera(f);
      }

      ActiveRenderInfo.updateRenderInfo(this.mc.thePlayer, this.mc.gameSettings.getNumber() == 2);
      this.mc.mcProfiler.endStartSection("frustum");
      ClippingHelperImpl.getInstance();
      this.mc.mcProfiler.endStartSection("culling");
      Frustum frustum = new Frustum();
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      double d = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
      double d2 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
      double d3 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
      if (flag2) {
         frustum.setPosition(d, d2, d3);
      } else {
         frustum.setPosition(d, d2, d3);
      }

      if ((Config.isSkyEnabled() || Config.isSunMoonEnabled() || Config.isStarsEnabled()) && !Shaders.isShadowPass) {
         this.setupFog(-1, f);
         this.mc.mcProfiler.endStartSection("sky");
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         Project.gluPerspective(this.getFOVModifier(f, true), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.clipDistance);
         GL11.glMatrixMode(5888);
         if (flag2) {
            Shaders.isRenderingSky = true;
            Shaders.fogEnabled = true;
            Shaders.setDrawBuffers(Shaders.dfbDrawBuffers);
            Shaders.handleNumber(5);
            Shaders.pushEntity(-2, 0);
         }

         renderGlobal.renderSky(f, n);
         if (flag2) {
            Shaders.endSky();
         }

         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         Project.gluPerspective(this.getFOVModifier(f, true), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.clipDistance);
         GL11.glMatrixMode(5888);
      } else {
         GlStateManager.disableBlend();
      }

      this.setupFog(0, f);
      GlStateManager.shadeModel(7425);
      if (renderViewEntity.posY + renderViewEntity.getEyeHeight() < 128.0 + this.mc.gameSettings.ofCloudsHeight * 128.0F) {
         this.renderCloudsCheck(renderGlobal, f, n);
      }

      this.mc.mcProfiler.endStartSection("prepareterrain");
      this.setupFog(0, f);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      this.mc.mcProfiler.endStartSection("terrain_setup");
      if (flag2) {
         renderGlobal.setupTerrain(renderViewEntity, f, frustum, this.frameCount++, this.mc.thePlayer.isSpectator());
      } else {
         renderGlobal.setupTerrain(renderViewEntity, f, frustum, this.frameCount++, this.mc.thePlayer.isSpectator());
      }

      if (n == 0 || n == 2) {
         this.mc.mcProfiler.endStartSection("updatechunks");
         Lagometer.timerChunkUpload.start();
         this.mc.renderGlobal.updateChunks(l);
         Lagometer.timerChunkUpload.end();
      }

      this.mc.mcProfiler.endStartSection("terrain");
      Lagometer.timerTerrain.start();
      if (this.mc.gameSettings.ofSmoothFps && n > 0) {
         this.mc.mcProfiler.endStartSection("finish");
         GL11.glFinish();
         this.mc.mcProfiler.endStartSection("terrain");
      }

      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GlStateManager.disableAlpha();
      if (flag2) {
         ShadersRender.beginTerrainSolid();
      }

      renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.SOLID, f, n, renderViewEntity);
      GlStateManager.enableAlpha();
      if (flag2) {
         ShadersRender.beginTerrainCutoutMipped();
      }

      renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.CUTOUT_MIPPED, f, n, renderViewEntity);
      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
      if (flag2) {
         ShadersRender.beginTerrainCutout();
      }

      renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.CUTOUT, f, n, renderViewEntity);
      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
      if (flag2) {
         ShadersRender.endTerrain();
      }

      Lagometer.timerTerrain.end();
      GlStateManager.shadeModel(7424);
      GlStateManager.alphaFunc(516, 0.1F);
      if (!this.debugView) {
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         RenderHelper.enableStandardItemLighting();
         this.mc.mcProfiler.endStartSection("entities");
         if (Reflector.reflectorMethod73.isActive()) {
            Reflector.handleReflectorMethod(Reflector.reflectorMethod73, 0);
         }

         renderGlobal.renderEntities(renderViewEntity, frustum, f);
         if (Reflector.reflectorMethod73.isActive()) {
            Reflector.handleReflectorMethod(Reflector.reflectorMethod73, -1);
         }

         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         this.disableLightmap();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         if (this.mc.objectMouseOver != null && renderViewEntity.isInsideOfMaterial(Material.water) && drawBlockOutline) {
            EntityPlayer entityPlayer = (EntityPlayer)renderViewEntity;
            GlStateManager.disableAlpha();
            this.mc.mcProfiler.endStartSection("outline");
            if ((
                  !Reflector.reflectorMethod642.isActive()
                     || !Reflector.checkReflectorMethod(Reflector.reflectorMethod642, renderGlobal, entityPlayer, this.mc.objectMouseOver, 0, entityPlayer.getHeldItem(), f)
               )
               && !this.mc.gameSettings.hideGUI) {
               renderGlobal.drawSelectionBox(entityPlayer, this.mc.objectMouseOver, 0, f);
            }

            GlStateManager.enableAlpha();
         }
      }

      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      if (drawBlockOutline && this.mc.objectMouseOver != null && !renderViewEntity.isInsideOfMaterial(Material.water)) {
         EntityPlayer entityPlayer2 = (EntityPlayer)renderViewEntity;
         GlStateManager.disableAlpha();
         this.mc.mcProfiler.endStartSection("outline");
         if ((
               !Reflector.reflectorMethod642.isActive()
                  || !Reflector.checkReflectorMethod(Reflector.reflectorMethod642, renderGlobal, entityPlayer2, this.mc.objectMouseOver, 0, entityPlayer2.getHeldItem(), f)
            )
            && !this.mc.gameSettings.hideGUI) {
            renderGlobal.drawSelectionBox(entityPlayer2, this.mc.objectMouseOver, 0, f);
         }

         GlStateManager.enableAlpha();
      }

      if (!renderGlobal.damagedBlocks.isEmpty()) {
         this.mc.mcProfiler.endStartSection("destroyProgress");
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
         renderGlobal.drawBlockDamageTexture(Tessellator.getInstance(), Tessellator.getInstance().getWorldRenderer(), renderViewEntity, f);
         this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
         GlStateManager.disableBlend();
      }

      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableBlend();
      if (!this.debugView) {
         this.enableLightmap();
         this.mc.mcProfiler.endStartSection("litParticles");
         if (flag2) {
            Shaders.handleNumber(3);
         }

         effectRenderer.renderLitParticles(renderViewEntity, f);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         this.setupFog(0, f);
         this.mc.mcProfiler.endStartSection("particles");
         if (flag2) {
            Shaders.handleNumber(2);
         }

         effectRenderer.renderParticles(renderViewEntity, f);
         if (flag2) {
            Shaders.handleNumber(3);
         }

         this.disableLightmap();
      }

      GlStateManager.depthMask(false);
      GlStateManager.enableCull();
      this.mc.mcProfiler.endStartSection("weather");
      if (flag2) {
         Shaders.beginWeather();
      }

      this.renderRainSnow(f);
      if (flag2) {
         GlStateManager.disableBlend();
         Shaders.handleNumber(3);
      }

      GlStateManager.depthMask(true);
      renderGlobal.renderWorldBorder(renderViewEntity, f);
      if (flag2) {
         ShadersRender.renderHand0(this, f, n);
         Shaders.preWater();
      }

      GlStateManager.disableBlend();
      GlStateManager.enableCull();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.alphaFunc(516, 0.1F);
      this.setupFog(0, f);
      GlStateManager.enableBlend();
      GlStateManager.depthMask(false);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GlStateManager.shadeModel(7425);
      this.mc.mcProfiler.endStartSection("translucent");
      if (flag2) {
         Shaders.beginWater();
      }

      renderGlobal.handleEnumWorldBlockLayer(EnumWorldBlockLayer.TRANSLUCENT, f, n, renderViewEntity);
      if (flag2) {
         Shaders.endWater();
      }

      if (Reflector.reflectorMethod73.isActive() && !this.debugView) {
         RenderHelper.enableStandardItemLighting();
         this.mc.mcProfiler.endStartSection("entities");
         Reflector.handleReflectorMethod(Reflector.reflectorMethod73, 1);
         this.mc.renderGlobal.renderEntities(renderViewEntity, frustum, f);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         Reflector.handleReflectorMethod(Reflector.reflectorMethod73, -1);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
      }

      GlStateManager.shadeModel(7424);
      GlStateManager.depthMask(true);
      GlStateManager.enableCull();
      GlStateManager.disableBlend();
      GlStateManager.disableFog();
      if (renderViewEntity.posY + renderViewEntity.getEyeHeight() >= 128.0 + this.mc.gameSettings.ofCloudsHeight * 128.0F) {
         this.mc.mcProfiler.endStartSection("aboveClouds");
         this.renderCloudsCheck(renderGlobal, f, n);
      }

      if (Reflector.reflectorMethod53.isActive()) {
         this.mc.mcProfiler.endStartSection("forge_render_last");
         Reflector.handleReflectorMethod(Reflector.reflectorMethod53, renderGlobal, f);
      }

      GL11.glPushMatrix();
      EventBus.post(new Render3DEvent(f));
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      this.mc.mcProfiler.endStartSection("hand");
      boolean flag = ReflectorForge.checkRenderGlobal(this.mc.renderGlobal, f, n);
      if (!flag && this.renderHand && !Shaders.isShadowPass) {
         if (flag2) {
            ShadersRender.renderHand1(this, f, n);
            Shaders.renderCompositeFinal();
         }

         GlStateManager.clear(256);
         if (flag2) {
            ShadersRender.renderFPOverlay(this, f, n);
         } else {
            this.renderHand(f, n);
         }

         this.renderWorldDirections(f);
      }

      if (flag2) {
         Shaders.endRender();
      }
   }

   public void updateRenderer() {
      if (OpenGlHelper.shadersSupported && ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
         ShaderLinkHelper.setNewStaticShaderLinkHelper();
      }

      this.updateFovModifierHand();
      this.updateTorchFlicker();
      this.fogColor2 = this.fogColor1;
      this.floatValue2 = this.thirdPersonDistanceTemp;
      if (this.mc.gameSettings.smoothCamera) {
         float f = this.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
         float f2 = f * f * f * 8.0F;
         this.smoothCamFilterX = this.mouseFilterXAxis.smooth(this.smoothCamYaw, 0.05F * f2);
         this.smoothCamFilterY = this.mouseFilterYAxis.smooth(this.smoothCamPitch, 0.05F * f2);
         this.smoothCamPartialTicks = 0.0F;
         this.smoothCamYaw = 0.0F;
         this.smoothCamPitch = 0.0F;
      } else {
         this.smoothCamFilterX = 0.0F;
         this.smoothCamFilterY = 0.0F;
         this.mouseFilterXAxis.reset();
         this.mouseFilterYAxis.reset();
      }

      if (this.mc.getRenderViewEntity() == null) {
         this.mc.setRenderViewEntity(this.mc.thePlayer);
      }

      Entity renderViewEntity = this.mc.getRenderViewEntity();
      double d = renderViewEntity.posX;
      double d2 = renderViewEntity.posY + renderViewEntity.getEyeHeight();
      double d3 = renderViewEntity.posZ;
      float f3 = this.mc.theWorld.getLightBrightness(new BlockPos(d, d2, d3));
      float f4 = this.mc.gameSettings.renderDistanceChunks / 16.0F;
      f4 = MathHelper.clamp_float(f4, 0.0F, 1.0F);
      float f5 = f3 * (1.0F - f4) + f4;
      this.fogColor1 = this.fogColor1 + (f5 - this.fogColor1) * 0.1F;
      this.rendererUpdateCount++;
      this.itemRenderer.updateEquippedItem();
      this.addRainParticles();
      this.bossColorModifierPrev = this.bossColorModifier;
      if (BossStatus.hasColorModifier) {
         this.bossColorModifier += 0.05F;
         if (this.bossColorModifier > 1.0F) {
            this.bossColorModifier = 1.0F;
         }

         BossStatus.hasColorModifier = false;
      } else if (this.bossColorModifier > 0.0F) {
         this.bossColorModifier -= 0.0125F;
      }
   }

   public EntityRenderer(Minecraft minecraft, IResourceManager resourceManager) {
      this.mouseFilterYAxis = new MouseFilter();
      this.thirdPersonDistanceTemp = 4.0F;
      this.floatValue2 = 4.0F;
      this.renderHand = true;
      this.drawBlockOutline = true;
      this.prevFrameTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.rainXCoords = new float[1024];
      this.rainYCoords = new float[1024];
      this.fogColorBuffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
      this.debugViewDirection = 0;
      this.debugView = false;
      this.doubleValue2 = 1.0;
      this.initialized = false;
      this.updatedWorld = null;
      this.fogStandard = false;
      this.flag = false;
      this.clipDistance = 128.0F;
      this.lastServerTime = 0L;
      this.lastServerTicks = 0;
      this.serverWaitTime = 0;
      this.serverWaitTimeCurrent = 0;
      this.avgServerTimeDiff = 0.0F;
      this.avgServerTickDiff = 0.0F;
      this.longValue = 0L;
      this.fxaaShaders = new ShaderGroup[10];
      this.floatValue = 1.0F;
      this.shaderIndex = shaderCount;
      this.useShader = false;
      this.frameCount = 0;
      this.mc = minecraft;
      this.resourceManager = resourceManager;
      this.itemRenderer = minecraft.getItemRenderer();
      this.theMapItemRenderer = new MapItemRenderer(minecraft.getTextureManager());
      this.lightmapTexture = new DynamicTexture(16, 16);
      this.locationLightMap = minecraft.getTextureManager().getDynamicTextureLocation("lightMap", this.lightmapTexture);
      this.lightmapColors = this.lightmapTexture.getTextureData();
      this.theShaderGroup = null;

      for (int i = 0; i < 32; i++) {
         for (int j = 0; j < 32; j++) {
            float f = j - 16;
            float f2 = i - 16;
            float f3 = (float)Math.sqrt(f * f + f2 * f2);
            this.rainXCoords[i << 5 | j] = -f2 / f3;
            this.rainYCoords[i << 5 | j] = f / f3;
         }
      }
   }

   private FloatBuffer setFogColorBuffer(float f, float f2, float f3, float f4) {
      if (Shaders.shaderPackLoaded) {
         Shaders.setFogColor(f, f2, f3);
      }

      this.fogColorBuffer.clear();
      this.fogColorBuffer.put(f).put(f2).put(f3).put(f4);
      this.fogColorBuffer.flip();
      return this.fogColorBuffer;
   }

   public ShaderGroup getShaderGroup() {
      return this.theShaderGroup;
   }

   public MovingObjectPosition computeMovingObjectPosition(double d, float f) {
      MovingObjectPosition movingObjectPosition = null;
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      if (renderViewEntity != null && this.mc.theWorld != null) {
         movingObjectPosition = renderViewEntity.rayTrace(d, f);
         Vec3d vec3d = renderViewEntity.getPositionEyes(f);
         double d2 = d;
         if (movingObjectPosition != null) {
            d2 = movingObjectPosition.hitVec.calculateAmount(vec3d);
         }

         Vec3d vec3d2 = renderViewEntity.getLook(f);
         Vec3d vec3d3 = vec3d.computeVec3d2(vec3d2.doubleValue * d, vec3d2.doubleValue3 * d, vec3d2.doubleValue2 * d);
         Entity entity2 = null;
         Vec3d vec3d4 = null;
         float f2 = 1.0F;
         List list = this.mc
            .theWorld
            .getEntitiesInAABBexcluding(
               renderViewEntity,
               renderViewEntity.getEntityBoundingBox().addCoord(vec3d2.doubleValue * d, vec3d2.doubleValue3 * d, vec3d2.doubleValue2 * d).expand(f2, f2, f2),
               Predicates.and(EntitySelectors.NOT_SPECTATING, new Predicate<Entity>() {
                  public boolean apply(Entity entity3) {
                     return entity3.canBeCollidedWith();
                  }
               })
            );
         double d3 = d2;

         for (Object object : list) {
            Entity entity = (Entity)object;
            float collisionBorderSize = entity.getCollisionBorderSize();
            AxisAlignedBB axisAlignedBB = entity.getEntityBoundingBox().expand(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            MovingObjectPosition movingObjectPosition2 = axisAlignedBB.calculateIntercept(vec3d, vec3d3);
            if (axisAlignedBB.isVecInside(vec3d)) {
               if (d3 >= 0.0) {
                  entity2 = entity;
                  vec3d4 = movingObjectPosition2 == null ? vec3d : movingObjectPosition2.hitVec;
                  d3 = 0.0;
               }
            } else if (movingObjectPosition2 != null) {
               double d4 = vec3d.calculateAmount(movingObjectPosition2.hitVec);
               if (d4 < d3 || d3 == 0.0) {
                  boolean flag = false;
                  if (Reflector.reflectorMethod34.isActive()) {
                     flag = Reflector.checkObject(entity, Reflector.reflectorMethod34);
                  }

                  if (entity != renderViewEntity.ridingEntity || flag) {
                     entity2 = entity;
                     vec3d4 = movingObjectPosition2.hitVec;
                     d3 = d4;
                  } else if (d3 == 0.0) {
                     entity2 = entity;
                     vec3d4 = movingObjectPosition2.hitVec;
                  }
               }
            }
         }

         if (entity2 != null) {
         }

         if (entity2 != null && (d3 < d2 || movingObjectPosition == null)) {
            movingObjectPosition = new MovingObjectPosition(entity2, vec3d4);
         }
      }

      return movingObjectPosition;
   }

   private void updateFogColor(float f) {
      WorldClient worldClient = this.mc.theWorld;
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      float f2 = 0.25F + 0.75F * this.mc.gameSettings.renderDistanceChunks / 32.0F;
      f2 = 1.0F - (float)Math.pow(f2, 0.25);
      Vec3d vec3d = worldClient.getSkyColor(this.mc.getRenderViewEntity(), f);
      vec3d = CustomColors.getWorldSkyColor(vec3d, worldClient, this.mc.getRenderViewEntity(), f);
      float f3 = (float)vec3d.doubleValue;
      float f4 = (float)vec3d.doubleValue3;
      float f5 = (float)vec3d.doubleValue2;
      Vec3d vec3d2 = worldClient.getFogColor(f);
      vec3d2 = CustomColors.createVec3d(vec3d2, worldClient, this.mc.getRenderViewEntity(), f);
      this.fogColorRed = (float)vec3d2.doubleValue;
      this.fogColorGreen = (float)vec3d2.doubleValue3;
      this.fogColorBlue = (float)vec3d2.doubleValue2;
      if (this.mc.gameSettings.renderDistanceChunks >= 4) {
         double d = -1.0;
         Vec3d vec3d3 = MathHelper.sin(worldClient.getCelestialAngleRadians(f)) > 0.0F ? new Vec3d(d, 0.0, 0.0) : new Vec3d(1.0, 0.0, 0.0);
         float f6 = (float)renderViewEntity.getLook(f).calculateAmount3(vec3d3);
         if (f6 < 0.0F) {
            f6 = 0.0F;
         }

         if (f6 > 0.0F) {
            float[] fArray = worldClient.provider.calcSunriseSunsetColors(worldClient.getCelestialAngle(f), f);
            if (fArray != null) {
               f6 *= fArray[3];
               this.fogColorRed = this.fogColorRed * (1.0F - f6) + fArray[0] * f6;
               this.fogColorGreen = this.fogColorGreen * (1.0F - f6) + fArray[1] * f6;
               this.fogColorBlue = this.fogColorBlue * (1.0F - f6) + fArray[2] * f6;
            }
         }
      }

      this.fogColorRed = this.fogColorRed + (f3 - this.fogColorRed) * f2;
      this.fogColorGreen = this.fogColorGreen + (f4 - this.fogColorGreen) * f2;
      this.fogColorBlue = this.fogColorBlue + (f5 - this.fogColorBlue) * f2;
      float f7 = worldClient.getRainStrength(f);
      if (f7 > 0.0F) {
         float f8 = 1.0F - f7 * 0.5F;
         float f9 = 1.0F - f7 * 0.4F;
         this.fogColorRed *= f8;
         this.fogColorGreen *= f8;
         this.fogColorBlue *= f9;
      }

      float f10 = worldClient.getThunderStrength(f);
      if (f10 > 0.0F) {
         float f11 = 1.0F - f10 * 0.5F;
         this.fogColorRed *= f11;
         this.fogColorGreen *= f11;
         this.fogColorBlue *= f11;
      }

      Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, renderViewEntity, f);
      if (this.cloudFog) {
         Vec3d vec3d4 = worldClient.getCloudColour(f);
         this.fogColorRed = (float)vec3d4.doubleValue;
         this.fogColorGreen = (float)vec3d4.doubleValue3;
         this.fogColorBlue = (float)vec3d4.doubleValue2;
      } else if (block.getMaterial() == Material.water) {
         float f12 = EnchantmentHelper.getRespiration(renderViewEntity) * 0.2F;
         if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPotionActive(Potion.waterBreathing)) {
            f12 = f12 * 0.3F + 0.6F;
         }

         this.fogColorRed = 0.02F + f12;
         this.fogColorGreen = 0.02F + f12;
         this.fogColorBlue = 0.2F + f12;
         Vec3d vec3d5 = CustomColors.createVec3d(
            this.mc.theWorld, this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY + 1.0, this.mc.getRenderViewEntity().posZ
         );
         if (vec3d5 != null) {
            this.fogColorRed = (float)vec3d5.doubleValue;
            this.fogColorGreen = (float)vec3d5.doubleValue3;
            this.fogColorBlue = (float)vec3d5.doubleValue2;
         }
      } else if (block.getMaterial() == Material.lava) {
         this.fogColorRed = 0.6F;
         this.fogColorGreen = 0.1F;
         this.fogColorBlue = 0.0F;
      }

      float f13 = this.fogColor2 + (this.fogColor1 - this.fogColor2) * f;
      this.fogColorRed *= f13;
      this.fogColorGreen *= f13;
      this.fogColorBlue *= f13;
      double voidFogYFactor = worldClient.provider.getVoidFogYFactor();
      double d3 = (renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f) * voidFogYFactor;
      if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPotionActive(Potion.blindness)) {
         int duration = ((EntityLivingBase)renderViewEntity).getActivePotionEffect(Potion.blindness).getDuration();
         if (duration < 20) {
            d3 *= 1.0F - duration / 20.0F;
         } else {
            d3 = 0.0;
         }
      }

      if (d3 < 1.0) {
         if (d3 < 0.0) {
            d3 = 0.0;
         }

         d3 *= d3;
         this.fogColorRed = (float)(this.fogColorRed * d3);
         this.fogColorGreen = (float)(this.fogColorGreen * d3);
         this.fogColorBlue = (float)(this.fogColorBlue * d3);
      }

      if (this.bossColorModifier > 0.0F) {
         float f14 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * f;
         this.fogColorRed = this.fogColorRed * (1.0F - f14) + this.fogColorRed * 0.7F * f14;
         this.fogColorGreen = this.fogColorGreen * (1.0F - f14) + this.fogColorGreen * 0.6F * f14;
         this.fogColorBlue = this.fogColorBlue * (1.0F - f14) + this.fogColorBlue * 0.6F * f14;
      }

      if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPotionActive(Potion.nightVision)) {
         float f15 = this.getNightVisionBrightness((EntityLivingBase)renderViewEntity, f);
         float f16 = 1.0F / this.fogColorRed;
         if (f16 > 1.0F / this.fogColorGreen) {
            f16 = 1.0F / this.fogColorGreen;
         }

         if (f16 > 1.0F / this.fogColorBlue) {
            f16 = 1.0F / this.fogColorBlue;
         }

         this.fogColorRed = this.fogColorRed * (1.0F - f15) + this.fogColorRed * f16 * f15;
         this.fogColorGreen = this.fogColorGreen * (1.0F - f15) + this.fogColorGreen * f16 * f15;
         this.fogColorBlue = this.fogColorBlue * (1.0F - f15) + this.fogColorBlue * f16 * f15;
      }

      if (this.mc.gameSettings.anaglyph) {
         float f17 = (this.fogColorRed * 30.0F + this.fogColorGreen * 59.0F + this.fogColorBlue * 11.0F) / 100.0F;
         float f18 = (this.fogColorRed * 30.0F + this.fogColorGreen * 70.0F) / 100.0F;
         float f19 = (this.fogColorRed * 30.0F + this.fogColorBlue * 70.0F) / 100.0F;
         this.fogColorRed = f17;
         this.fogColorGreen = f18;
         this.fogColorBlue = f19;
      }

      if (Reflector.reflectorConstructor5.isActive()) {
         Object object = Reflector.createObject5(
            Reflector.reflectorConstructor5, this, renderViewEntity, block, f, this.fogColorRed, this.fogColorGreen, this.fogColorBlue
         );
         Reflector.checkObject2(object);
         this.fogColorRed = Reflector.createFloat(object, Reflector.reflectorField4, this.fogColorRed);
         this.fogColorGreen = Reflector.createFloat(object, Reflector.reflectorField5, this.fogColorGreen);
         this.fogColorBlue = Reflector.createFloat(object, Reflector.reflectorField62, this.fogColorBlue);
      }

      Shaders.setClearColor(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 0.0F);
   }

   private static <T extends Throwable> T createThrowable(T t) {
      return t;
   }

   private boolean isDrawBlockOutline() {
      if (!this.drawBlockOutline) {
         return false;
      } else {
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         boolean flag = renderViewEntity instanceof EntityPlayer && !this.mc.gameSettings.hideGUI;
         if (flag && !((EntityPlayer)renderViewEntity).capabilities.isAllowEdit()) {
            ItemStack currentEquippedItem = ((EntityPlayer)renderViewEntity).getCurrentEquippedItem();
            if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
               BlockPos blockPos = this.mc.objectMouseOver.getBlockPos();
               IBlockState iBlockState = this.mc.theWorld.getBlockState(blockPos);
               Block block = iBlockState.getBlock();
               if (this.mc.playerController.getCurrentGameType() == WorldSettings.GameType.SPECTATOR) {
                  flag = ReflectorForge.checkIBlockState(iBlockState) && this.mc.theWorld.getTileEntity(blockPos) instanceof IInventory;
               } else {
                  flag = currentEquippedItem != null && (currentEquippedItem.canDestroy(block) || currentEquippedItem.canPlaceOn(block));
               }
            }
         }

         return flag;
      }
   }

   private void updateFovModifierHand() {
      float f = 1.0F;
      if (this.mc.getRenderViewEntity() instanceof AbstractClientPlayer) {
         AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)this.mc.getRenderViewEntity();
         f = abstractClientPlayer.getFovModifier();
      }

      this.fovModifierHandPrev = this.fovModifierHand;
      this.fovModifierHand = this.fovModifierHand + (f - this.fovModifierHand) * 0.5F;
      if (this.fovModifierHand > 1.5F) {
         this.fovModifierHand = 1.5F;
      }

      if (this.fovModifierHand < 0.1F) {
         this.fovModifierHand = 0.1F;
      }
   }

   public void stopUseShader() {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      this.shaderIndex = shaderCount;
   }

   private void setupFog(int n, float f) {
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      this.flag = false;
      GL11.glFog(2918, this.setFogColorBuffer(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 1.0F));
      GL11.glNormal3f(0.0F, -1.0F, 0.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, renderViewEntity, f);
      float f2 = -1.0F;
      if (Reflector.reflectorMethod59.isActive()) {
         f2 = Reflector.createFloat2(Reflector.reflectorMethod59, this, renderViewEntity, block, f, 0.1F);
      }

      if (f2 >= 0.0F) {
         GlStateManager.setFogDensity(f2);
      } else if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPotionActive(Potion.blindness)) {
         float f3 = 5.0F;
         int duration = ((EntityLivingBase)renderViewEntity).getActivePotionEffect(Potion.blindness).getDuration();
         if (duration < 20) {
            f3 = 5.0F + (this.farPlaneDistance - 5.0F) * (1.0F - duration / 20.0F);
         }

         if (Shaders.shaderPackLoaded) {
            Shaders.setFogMode(9729);
         } else {
            GlStateManager.setFog(9729);
         }

         if (n == -1) {
            GlStateManager.setFogStart(0.0F);
            GlStateManager.setFogEnd(f3 * 0.8F);
         } else {
            GlStateManager.setFogStart(f3 * 0.25F);
            GlStateManager.setFogEnd(f3);
         }

         if (GLContext.getCapabilities().GL_NV_fog_distance && Config.isEnabled8()) {
            GL11.glFogi(34138, 34139);
         }
      } else if (this.cloudFog) {
         if (Shaders.shaderPackLoaded) {
            Shaders.setFogMode(2048);
         } else {
            GlStateManager.setFog(2048);
         }

         GlStateManager.setFogDensity(0.1F);
      } else if (block.getMaterial() == Material.water) {
         if (Shaders.shaderPackLoaded) {
            Shaders.setFogMode(2048);
         } else {
            GlStateManager.setFog(2048);
         }

         if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPotionActive(Potion.waterBreathing)) {
            GlStateManager.setFogDensity(0.01F);
         } else {
            GlStateManager.setFogDensity(0.1F - EnchantmentHelper.getRespiration(renderViewEntity) * 0.03F);
         }

         if (Config.isClearWater()) {
            GlStateManager.setFogDensity(0.02F);
         }
      } else if (block.getMaterial() == Material.lava) {
         if (Shaders.shaderPackLoaded) {
            Shaders.setFogMode(2048);
         } else {
            GlStateManager.setFog(2048);
         }

         GlStateManager.setFogDensity(2.0F);
      } else {
         float f4 = this.farPlaneDistance;
         this.flag = true;
         if (Shaders.shaderPackLoaded) {
            Shaders.setFogMode(9729);
         } else {
            GlStateManager.setFog(9729);
         }

         if (n == -1) {
            GlStateManager.setFogStart(0.0F);
            GlStateManager.setFogEnd(f4);
         } else {
            GlStateManager.setFogStart(f4 * Config.getFogStart());
            GlStateManager.setFogEnd(f4);
         }

         if (GLContext.getCapabilities().GL_NV_fog_distance) {
            if (Config.isEnabled8()) {
               GL11.glFogi(34138, 34139);
            }

            if (Config.isFogFast()) {
               GL11.glFogi(34138, 34140);
            }
         }

         if (this.mc.theWorld.provider.doesXZShowFog((int)renderViewEntity.posX, (int)renderViewEntity.posZ)) {
            GlStateManager.setFogStart(f4 * 0.05F);
            GlStateManager.setFogEnd(f4);
         }

         if (Reflector.reflectorMethod65.isActive()) {
            Reflector.handleReflectorMethod(Reflector.reflectorMethod65, this, renderViewEntity, block, f, n, f4);
         }
      }

      GlStateManager.enableColorMaterial();
      GlStateManager.enableFog();
      GlStateManager.colorMaterial(1028, 4608);
   }

   private void renderCloudsCheck(RenderGlobal renderGlobal, float f, int n) {
      if (this.mc.gameSettings.renderDistanceChunks >= 4 && !Config.isCloudsOff() && Shaders.shouldRenderClouds(this.mc.gameSettings)) {
         this.mc.mcProfiler.endStartSection("clouds");
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         Project.gluPerspective(this.getFOVModifier(f, true), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.clipDistance * 4.0F);
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         this.setupFog(0, f);
         renderGlobal.renderClouds(f, n);
         GlStateManager.disableFog();
         GL11.glPopMatrix();
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         Project.gluPerspective(this.getFOVModifier(f, true), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.clipDistance);
         GL11.glMatrixMode(5888);
      }
   }

   public MapItemRenderer getMapItemRenderer() {
      return this.theMapItemRenderer;
   }

   @Override
   public void onResourceManagerReload(IResourceManager iResourceManager) {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      if (this.shaderIndex != shaderCount) {
         this.loadShader(shaderResourceLocations[this.shaderIndex]);
      } else {
         this.loadEntityShader(this.mc.getRenderViewEntity());
      }
   }

   private void hurtCameraEffect(float f) {
      if (this.mc.getRenderViewEntity() instanceof EntityLivingBase) {
         Camera module = Modules.CAMERA.getModule();
         if (module.isEnabled() && module.getNoHurtCam().getValue()) {
            return;
         }

         EntityLivingBase entityLivingBase = (EntityLivingBase)this.mc.getRenderViewEntity();
         float f2 = entityLivingBase.hurtTime - f;
         if (entityLivingBase.getHealth() <= 0.0F) {
            float f3 = entityLivingBase.deathTime + f;
            GL11.glRotatef(40.0F - 8000.0F / (f3 + 200.0F), 0.0F, 0.0F, 1.0F);
         }

         if (f2 < 0.0F) {
            return;
         }

         f2 /= entityLivingBase.maxHurtTime;
         f2 = MathHelper.sin(f2 * f2 * f2 * f2 * (float) Math.PI);
         float f4 = entityLivingBase.attackedAtYaw;
         GL11.glRotatef(-f4, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-f2 * 14.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(f4, 0.0F, 1.0F, 0.0F);
      }
   }

   public void renderWorld(float f, long l) {
      this.updateLightmap(f);
      if (this.mc.getRenderViewEntity() == null) {
         this.mc.setRenderViewEntity(this.mc.thePlayer);
      }

      this.getMouseOver(f);
      if (Shaders.shaderPackLoaded) {
         Shaders.handleMinecraft(this.mc, f);
      }

      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      this.mc.mcProfiler.startSection("center");
      if (this.mc.gameSettings.anaglyph) {
         anaglyphField = 0;
         GlStateManager.colorMask(false, true, true, false);
         this.renderWorldPass(0, f, l);
         anaglyphField = 1;
         GlStateManager.colorMask(true, false, false, false);
         this.renderWorldPass(1, f, l);
         GlStateManager.colorMask(true, true, true, false);
      } else {
         this.renderWorldPass(2, f, l);
      }

      this.mc.mcProfiler.endSection();
   }

   private void frameInit() {
      if (!this.initialized) {
         TextureUtils.registerResourceListener();
         if (Config.getBitsOs() == 64 && Config.getBitsJre() == 32) {
         }

         this.initialized = true;
      }

      Config.checkDisplayMode();
      WorldClient worldClient = this.mc.theWorld;
      if (worldClient != null) {
      }

      if (this.mc.currentScreen instanceof NovolineMainMenu) {
         this.updateMainMenu((NovolineMainMenu)this.mc.currentScreen);
      }

      if (this.updatedWorld != worldClient) {
         RandomEntities.worldChanged(this.updatedWorld, worldClient);
         Config.updateThreadPriorities();
         this.lastServerTime = 0L;
         this.lastServerTicks = 0;
         this.updatedWorld = worldClient;
      }

      if (!this.setFxaaShader(Shaders.configAntialiasingLevel)) {
         Shaders.configAntialiasingLevel = 0;
      }
   }

   private void renderWorldDirections(float f) {
      if (this.mc.gameSettings.showDebugInfo && !this.mc.gameSettings.hideGUI && !this.mc.thePlayer.hasReducedDebug() && !this.mc.gameSettings.reducedDebugInfo
         )
       {
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         GlStateManager.depthMask(false);
         GL11.glPushMatrix();
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         this.orientCamera(f);
         GL11.glTranslatef(0.0F, renderViewEntity.getEyeHeight(), 0.0F);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), 255, 0, 0, 255);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), 0, 0, 255, 255);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), 0, 255, 0, 255);
         GL11.glPopMatrix();
         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
      }
   }

   private void waitForServerThread() {
      this.serverWaitTimeCurrent = 0;
      if (!Config.isSmoothWorld() || !Config.isSingleProcessor()) {
         this.lastServerTime = 0L;
         this.lastServerTicks = 0;
      } else if (this.mc.isIntegratedServerRunning()) {
         IntegratedServer integratedServer = this.mc.getIntegratedServer();
         if (integratedServer != null) {
            boolean gamePaused = this.mc.isGamePaused();
            if (!gamePaused && !(this.mc.currentScreen instanceof GuiDownloadTerrain)) {
               if (this.serverWaitTime > 0) {
                  Lagometer.timerServer.start();
                  Config.sleep(this.serverWaitTime);
                  Lagometer.timerServer.end();
                  this.serverWaitTimeCurrent = this.serverWaitTime;
               }

               long l = System.nanoTime() / 1000000L;
               if (this.lastServerTime != 0L && this.lastServerTicks != 0) {
                  long l2 = l - this.lastServerTime;
                  if (l2 < 0L) {
                     this.lastServerTime = l;
                     l2 = 0L;
                  }

                  if (l2 >= 50L) {
                     this.lastServerTime = l;
                     int tickCounter = integratedServer.getTickCounter();
                     int n = tickCounter - this.lastServerTicks;
                     if (n < 0) {
                        this.lastServerTicks = tickCounter;
                        n = 0;
                     }

                     if (n < 1 && this.serverWaitTime < 100) {
                        this.serverWaitTime += 2;
                     }

                     if (n > 1 && this.serverWaitTime > 0) {
                        this.serverWaitTime--;
                     }

                     this.lastServerTicks = tickCounter;
                  }
               } else {
                  this.lastServerTime = l;
                  this.lastServerTicks = integratedServer.getTickCounter();
                  this.avgServerTickDiff = 1.0F;
                  this.avgServerTimeDiff = 50.0F;
               }
            } else {
               if (this.mc.currentScreen instanceof GuiDownloadTerrain) {
                  Config.sleep(20L);
               }

               this.lastServerTime = 0L;
               this.lastServerTicks = 0;
            }
         }
      }
   }

   private void updateMainMenu(NovolineMainMenu novolineMainMenu) {
      try {
         String string = null;
         Calendar calendar = Calendar.getInstance();
         calendar.setTime(new Date());
         int n = calendar.get(5);
         int n2 = calendar.get(2) + 1;
         if (n == 8 && n2 == 4) {
            string = "Happy birthday, OptiFine!";
         }

         if (n == 14 && n2 == 8) {
            string = "Happy birthday, sp614x!";
         }

         if (string == null) {
            return;
         }

         Field[] declaredFields = NovolineMainMenu.class.getDeclaredFields();

         for (Field field : declaredFields) {
            if (field.getType() == String.class) {
               field.setAccessible(true);
               field.set(novolineMainMenu, string);
               break;
            }
         }
      } catch (Throwable throwable) {
      }
   }

   private float getFOVModifier(float f, boolean flag2) {
      if (this.debugView) {
         return 90.0F;
      } else {
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         float f2 = 70.0F;
         if (flag2) {
            f2 = this.mc.gameSettings.fovSetting;
            if (Config.isDynamicFov()) {
               f2 *= this.fovModifierHandPrev + (this.fovModifierHand - this.fovModifierHandPrev) * f;
            }
         }

         Camera module = Modules.CAMERA.getModule();
         boolean flag = false;
         if (this.mc.currentScreen == null) {
            flag = GameSettings.isKeyDown(this.mc.gameSettings.ofKeyBindZoom);
         }

         if (flag) {
            if (!Config.zoomMode) {
               Config.zoomMode = true;
               this.mc.gameSettings.smoothCamera = true;
            }

            if (Config.zoomMode) {
               if (module != null && module.isEnabled2()) {
                  if (this.floatValue < 4.0F) {
                     this.floatValue = (float)(this.floatValue + 0.01);
                  }

                  f2 /= this.floatValue;
               } else {
                  f2 /= 4.0F;
               }
            }
         } else if (Config.zoomMode) {
            Config.zoomMode = false;
            this.mc.gameSettings.smoothCamera = false;
            this.mouseFilterXAxis = new MouseFilter();
            this.mouseFilterYAxis = new MouseFilter();
            this.mc.renderGlobal.displayListEntitiesDirty = true;
         } else if (module == null || !module.isEnabled2()) {
            f2 /= 1.0F;
         } else if (this.floatValue > 1.0F) {
            this.floatValue = (float)(this.floatValue - 0.01);
            f2 /= this.floatValue;
         }

         if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).getHealth() <= 0.0F) {
            float f3 = ((EntityLivingBase)renderViewEntity).deathTime + f;
            f2 /= (1.0F - 500.0F / (f3 + 500.0F)) * 2.0F + 1.0F;
         }

         Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, renderViewEntity, f);
         if (block.getMaterial() == Material.water) {
            f2 = f2 * 60.0F / 70.0F;
         }

         return f2;
      }
   }

   private void updateLightmap(float f) {
      if (this.lightmapUpdateNeeded) {
         this.mc.mcProfiler.startSection("lightTex");
         WorldClient worldClient = this.mc.theWorld;
         if (worldClient != null) {
            if (Config.isCustomColors()
               && CustomColors.checkWorld(worldClient, this.torchFlickerX, this.lightmapColors, this.mc.thePlayer.isPotionActive(Potion.nightVision))) {
               this.lightmapTexture.updateDynamicTexture();
               this.lightmapUpdateNeeded = false;
               this.mc.mcProfiler.endSection();
               return;
            }

            float f2 = worldClient.getSunBrightness(1.0F);
            float f3 = f2 * 0.95F + 0.05F;

            for (int i = 0; i < 256; i++) {
               float f4 = worldClient.provider.getLightBrightnessTable()[i / 16] * f3;
               float f5 = worldClient.provider.getLightBrightnessTable()[i % 16] * (this.torchFlickerX * 0.1F + 1.5F);
               if (worldClient.getLastLightningBolt() > 0) {
                  f4 = worldClient.provider.getLightBrightnessTable()[i / 16];
               }

               float f6 = f4 * (f2 * 0.65F + 0.35F);
               float f7 = f4 * (f2 * 0.65F + 0.35F);
               float f8 = f5 * ((f5 * 0.6F + 0.4F) * 0.6F + 0.4F);
               float f9 = f5 * (f5 * f5 * 0.6F + 0.4F);
               float f10 = f6 + f5;
               float f11 = f7 + f8;
               float f12 = f4 + f9;
               f10 = f10 * 0.96F + 0.03F;
               f11 = f11 * 0.96F + 0.03F;
               f12 = f12 * 0.96F + 0.03F;
               if (this.bossColorModifier > 0.0F) {
                  float f13 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * f;
                  f10 = f10 * (1.0F - f13) + f10 * 0.7F * f13;
                  f11 = f11 * (1.0F - f13) + f11 * 0.6F * f13;
                  f12 = f12 * (1.0F - f13) + f12 * 0.6F * f13;
               }

               if (worldClient.provider.getDimensionId() == 1) {
                  f10 = 0.22F + f5 * 0.75F;
                  f11 = 0.28F + f8 * 0.75F;
                  f12 = 0.25F + f9 * 0.75F;
               }

               if (this.mc.thePlayer.isPotionActive(Potion.nightVision) || Modules.BRIGHTNESS.<Brightness>getModule().checkText("Effect")) {
                  float f14 = this.getNightVisionBrightness(this.mc.thePlayer, f);
                  float f15 = 1.0F / f10;
                  if (f15 > 1.0F / f11) {
                     f15 = 1.0F / f11;
                  }

                  if (f15 > 1.0F / f12) {
                     f15 = 1.0F / f12;
                  }

                  f10 = f10 * (1.0F - f14) + f10 * f15 * f14;
                  f11 = f11 * (1.0F - f14) + f11 * f15 * f14;
                  f12 = f12 * (1.0F - f14) + f12 * f15 * f14;
               }

               if (f10 > 1.0F) {
                  f10 = 1.0F;
               }

               if (f11 > 1.0F) {
                  f11 = 1.0F;
               }

               if (f12 > 1.0F) {
                  f12 = 1.0F;
               }

               float f16 = !Modules.XRAY.<Module>getModule().isEnabled()
                     && !Modules.BRIGHTNESS.<Brightness>getModule().checkText("Gamma")
                  ? this.mc.gameSettings.gammaSetting
                  : 10000.0F;
               float f17 = 1.0F - f10;
               float f18 = 1.0F - f11;
               float f19 = 1.0F - f12;
               f17 = 1.0F - f17 * f17 * f17 * f17;
               f18 = 1.0F - f18 * f18 * f18 * f18;
               f19 = 1.0F - f19 * f19 * f19 * f19;
               f10 = f10 * (1.0F - f16) + f17 * f16;
               f11 = f11 * (1.0F - f16) + f18 * f16;
               f12 = f12 * (1.0F - f16) + f19 * f16;
               f10 = f10 * 0.96F + 0.03F;
               f11 = f11 * 0.96F + 0.03F;
               f12 = f12 * 0.96F + 0.03F;
               if (f10 > 1.0F) {
                  f10 = 1.0F;
               }

               if (f11 > 1.0F) {
                  f11 = 1.0F;
               }

               if (f12 > 1.0F) {
                  f12 = 1.0F;
               }

               if (f10 < 0.0F) {
                  f10 = 0.0F;
               }

               if (f11 < 0.0F) {
                  f11 = 0.0F;
               }

               if (f12 < 0.0F) {
                  f12 = 0.0F;
               }

               int n = 255;
               int n2 = (int)(f10 * 255.0F);
               int n3 = (int)(f11 * 255.0F);
               int n4 = (int)(f12 * 255.0F);
               this.lightmapColors[i] = n << 24 | n2 << 16 | n3 << 8 | n4;
            }

            this.lightmapTexture.updateDynamicTexture();
            this.lightmapUpdateNeeded = false;
            this.mc.mcProfiler.endSection();
         }
      }
   }

   public void activateNextShader() {
      if (OpenGlHelper.shadersSupported && this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         this.shaderIndex = (this.shaderIndex + 1) % (shaderResourceLocations.length + 1);
         if (this.shaderIndex != shaderCount) {
            this.loadShader(shaderResourceLocations[this.shaderIndex]);
         } else {
            this.theShaderGroup = null;
         }
      }
   }

   private void addRainParticles() {
      float f = this.mc.theWorld.getRainStrength(1.0F);
      if (!Config.isRainFancy()) {
         f /= 2.0F;
      }

      if (f != 0.0F && Config.isRainSplash()) {
         Atmosphere module = Modules.ATMOSPHERE.getModule();
         if (module.isEnabled() && (module.getWeatherMode().checkText2("Snowfall") || module.getWeatherMode().checkText2("Snowstorm"))) {
            return;
         }

         this.random.setSeed(this.rendererUpdateCount * 312987231L);
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         WorldClient worldClient = this.mc.theWorld;
         BlockPos blockPos = new BlockPos(renderViewEntity);
         int n = 10;
         double d = 0.0;
         double d2 = 0.0;
         double d3 = 0.0;
         int n2 = 0;
         int n3 = (int)(100.0F * f * f);
         if (this.mc.gameSettings.particleSetting == 1) {
            n3 >>= 1;
         } else if (this.mc.gameSettings.particleSetting == 2) {
            n3 = 0;
         }

         for (int i = 0; i < n3; i++) {
            BlockPos blockPos2 = worldClient.getPrecipitationHeight(
               blockPos.add(this.random.nextInt(n) - this.random.nextInt(n), 0, this.random.nextInt(n) - this.random.nextInt(n))
            );
            BiomeGenBase biomeGenBase = worldClient.getBiomeGenForCoords(blockPos2);
            BlockPos blockPos3 = blockPos2.down();
            Block block = worldClient.getBlockState(blockPos3).getBlock();
            if (blockPos2.getY() <= blockPos.getY() + n && blockPos2.getY() >= blockPos.getY() - n && biomeGenBase.canRain() && biomeGenBase.getFloatTemperature(blockPos2) >= 0.15F) {
               double d4 = this.random.nextDouble();
               double d5 = this.random.nextDouble();
               if (block.getMaterial() == Material.lava) {
                  SpawnParticleCall.spawnParticle(
                     this.mc.theWorld,
                     EnumParticleTypes.SMOKE_NORMAL,
                     blockPos2.getX() + d4,
                     blockPos2.getY() + 0.1F - block.getBlockBoundsMinY(),
                     blockPos2.getZ() + d5,
                     0.0,
                     0.0,
                     0.0,
                     new int[0]
                  );
               } else if (block.getMaterial() != Material.air) {
                  block.setBlockBoundsBasedOnState(worldClient, blockPos3);
                  if (this.random.nextInt(++n2) == 0) {
                     d = blockPos3.getX() + d4;
                     d2 = blockPos3.getY() + 0.1F + block.getBlockBoundsMaxY() - 1.0;
                     d3 = blockPos3.getZ() + d5;
                  }

                  SpawnParticleCall.spawnParticle(
                     this.mc.theWorld,
                     EnumParticleTypes.WATER_DROP,
                     blockPos3.getX() + d4,
                     blockPos3.getY() + 0.1F + block.getBlockBoundsMaxY(),
                     blockPos3.getZ() + d5,
                     0.0,
                     0.0,
                     0.0,
                     new int[0]
                  );
               }
            }
         }

         if (n2 > 0 && this.random.nextInt(3) < this.rainSoundCounter++) {
            this.rainSoundCounter = 0;
            if (d2 > blockPos.getY() + 1 && worldClient.getPrecipitationHeight(blockPos).getY() > MathHelper.floor_float(blockPos.getY())) {
               this.mc.theWorld.playSound(d, d2, d3, "ambient.weather.rain", 0.1F, 0.5F, false);
            } else {
               this.mc.theWorld.playSound(d, d2, d3, "ambient.weather.rain", 0.2F, 1.0F, false);
            }
         }
      }
   }

   public boolean setFxaaShader(int n) {
      if (!OpenGlHelper.isFramebufferEnabled()) {
         return false;
      } else if (this.theShaderGroup != null && this.theShaderGroup != this.fxaaShaders[2] && this.theShaderGroup != this.fxaaShaders[4]) {
         return true;
      } else if (n != 2 && n != 4) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
            this.theShaderGroup = null;
         }

         return true;
      } else if (this.theShaderGroup != null && this.theShaderGroup == this.fxaaShaders[n]) {
         return true;
      } else if (this.mc.theWorld == null) {
         return true;
      } else {
         this.loadShader(new ResourceLocation("shaders/post/fxaa_of_" + n + "x.json"));
         this.fxaaShaders[n] = this.theShaderGroup;
         return this.useShader;
      }
   }

   public void loadMotionBlurShader() throws IOException {
      if (OpenGlHelper.isFramebufferEnabled()) {
         this.theShaderGroup = new CustomShaderGroup(
            this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), new ResourceLocation("zambo", "sucks")
         );
         this.theShaderGroup.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
         this.useShader = true;
      }
   }

   public void run() {
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      GlStateManager.clear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, scaledResolution.getAmount2(), scaledResolution.getAmount(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   public void getMouseOver(float f) {
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      if (renderViewEntity != null && this.mc.theWorld != null) {
         this.mc.mcProfiler.startSection("pick");
         this.mc.pointedEntity = null;
         double blockReachDistance = this.mc.playerController.getBlockReachDistance();
         this.mc.objectMouseOver = renderViewEntity.rayTrace(blockReachDistance, f);
         double d2 = blockReachDistance;
         Vec3d vec3d = renderViewEntity.getPositionEyes(f);
         boolean flag2 = false;
         Reach module = Modules.REACH.getModule();
         if (module.isEnabled()) {
            d2 = blockReachDistance;
         } else if (this.mc.playerController.extendedReach()) {
            blockReachDistance = 6.0;
            d2 = 6.0;
         } else if (blockReachDistance > 3.0) {
            flag2 = true;
         }

         if (this.mc.objectMouseOver != null) {
            d2 = this.mc.objectMouseOver.hitVec.calculateAmount(vec3d);
         }

         Vec3d vec3d2 = renderViewEntity.getLook(f);
         Vec3d vec3d3 = vec3d.computeVec3d2(vec3d2.doubleValue * blockReachDistance, vec3d2.doubleValue3 * blockReachDistance, vec3d2.doubleValue2 * blockReachDistance);
         this.pointedEntity = null;
         Vec3d vec3d4 = null;
         float f2 = 1.0F;
         List list = this.mc
            .theWorld
            .getEntitiesInAABBexcluding(
               renderViewEntity,
               renderViewEntity.getEntityBoundingBox().addCoord(vec3d2.doubleValue * blockReachDistance, vec3d2.doubleValue3 * blockReachDistance, vec3d2.doubleValue2 * blockReachDistance).expand(f2, f2, f2),
               Predicates.and(EntitySelectors.NOT_SPECTATING, new Predicate<Entity>() {
                  public boolean apply(Entity entity2) {
                     return entity2.canBeCollidedWith();
                  }
               })
            );
         double d = d2;

         for (Object object : list) {
            Entity entity = (Entity)object;
            float collisionBorderSize = entity.getCollisionBorderSize();
            AxisAlignedBB axisAlignedBB = entity.getEntityBoundingBox().expand(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            MovingObjectPosition movingObjectPosition = axisAlignedBB.calculateIntercept(vec3d, vec3d3);
            if (axisAlignedBB.isVecInside(vec3d)) {
               if (d >= 0.0) {
                  this.pointedEntity = entity;
                  vec3d4 = movingObjectPosition == null ? vec3d : movingObjectPosition.hitVec;
                  d = 0.0;
               }
            } else if (movingObjectPosition != null) {
               double d4 = vec3d.calculateAmount(movingObjectPosition.hitVec);
               if (d4 < d || d == 0.0) {
                  boolean flag = false;
                  if (Reflector.reflectorMethod34.isActive()) {
                     flag = Reflector.checkObject(entity, Reflector.reflectorMethod34);
                  }

                  if (entity != renderViewEntity.ridingEntity || flag) {
                     this.pointedEntity = entity;
                     vec3d4 = movingObjectPosition.hitVec;
                     d = d4;
                  } else if (d == 0.0) {
                     this.pointedEntity = entity;
                     vec3d4 = movingObjectPosition.hitVec;
                  }
               }
            }
         }

         if (this.pointedEntity != null && flag2 && vec3d.calculateAmount(vec3d4) > 3.0) {
            this.pointedEntity = null;
            this.mc.objectMouseOver = new MovingObjectPosition(MovingObjectPosition.MovingObjectType.MISS, vec3d4, null, new BlockPos(vec3d4));
         }

         if (this.pointedEntity != null && (d < d2 || this.mc.objectMouseOver == null)) {
            this.mc.objectMouseOver = new MovingObjectPosition(this.pointedEntity, vec3d4);
            if (this.pointedEntity instanceof EntityLivingBase || this.pointedEntity instanceof EntityItemFrame) {
               this.mc.pointedEntity = this.pointedEntity;
            }
         }

         this.mc.mcProfiler.endSection();
      }
   }

   public void switchUseShader() {
      this.useShader = !this.useShader;
   }

   public void call3DRenderEvent(float f) {
      this.setupOverlayRendering();
      this.mc.ingameGUI.setScaledResolution2(new ScaledResolution(this.mc));
   }

   private void frameFinish() {
      if (this.mc.theWorld != null) {
         long l = System.currentTimeMillis();
         if (l > this.longValue + 10000L) {
            this.longValue = l;
            int n = GL11.glGetError();
         }
      }
   }

   public float getNightVisionBrightness(EntityLivingBase entityLivingBase, float f) {
      if (entityLivingBase instanceof EntityPlayerSP && Modules.BRIGHTNESS.<Brightness>getModule().checkText("Effect")) {
         return 1.0F;
      } else {
         int duration = entityLivingBase.getActivePotionEffect(Potion.nightVision).getDuration();
         return duration > 200 ? 1.0F : 0.7F + MathHelper.sin((duration - f) * (float) Math.PI * 0.2F) * 0.3F;
      }
   }

   public void renderHand(float f, int n, boolean flag2, boolean flag3, boolean flag) {
      if (!this.debugView) {
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         float f2 = 0.07F;
         if (this.mc.gameSettings.anaglyph) {
            GL11.glTranslatef(-(n * 2 - 1) * f2, 0.0F, 0.0F);
         }

         if (Shaders.shaderPackLoaded) {
            Shaders.applyHandDepth();
         }

         Project.gluPerspective(this.getFOVModifier(f, false), (float)this.mc.displayWidth / this.mc.displayHeight, 0.05F, this.farPlaneDistance * 2.0F);
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         if (this.mc.gameSettings.anaglyph) {
            GL11.glTranslatef((n * 2 - 1) * 0.1F, 0.0F, 0.0F);
         }

         boolean flag5 = false;
         if (flag2) {
            GL11.glPushMatrix();
            this.hurtCameraEffect(f);
            if (this.mc.gameSettings.viewBobbing) {
               this.setupViewBobbing(f);
            }

            flag5 = this.mc.getRenderViewEntity() instanceof EntityLivingBase && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
            boolean flag6 = !ReflectorForge.checkRenderGlobal(this.mc.renderGlobal, f, n);
            if (flag6 && this.mc.gameSettings.getNumber() == 0 && !flag5 && !this.mc.gameSettings.hideGUI && !this.mc.playerController.isSpectator()) {
               this.enableLightmap();
               if (Shaders.shaderPackLoaded) {
                  ShadersRender.renderItemFP(this.itemRenderer, f, flag);
               } else {
                  this.itemRenderer.renderItemInFirstPerson(f);
               }

               this.disableLightmap();
            }

            GL11.glPopMatrix();
         }

         if (!flag3) {
            return;
         }

         this.disableLightmap();
         if (this.mc.gameSettings.getNumber() == 0 && !flag5) {
            this.itemRenderer.renderOverlays(f);
            this.hurtCameraEffect(f);
         }

         if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(f);
         }
      }
   }

   public void loadEntityShader(Entity entity) {
      if (OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         this.theShaderGroup = null;
         if (entity instanceof EntityCreeper) {
            this.loadShader(new ResourceLocation("shaders/post/creeper.json"));
         } else if (entity instanceof EntitySpider) {
            this.loadShader(new ResourceLocation("shaders/post/spider.json"));
         } else if (entity instanceof EntityEnderman) {
            this.loadShader(new ResourceLocation("shaders/post/invert.json"));
         } else if (Reflector.reflectorMethod63.isActive()) {
            Reflector.createObject2(Reflector.reflectorMethod63, entity, this);
         }
      }
   }

   private void setupViewBobbing(float f) {
      if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
         float f2 = entityPlayer.distanceWalkedModified - entityPlayer.prevDistanceWalkedModified;
         float f3 = -(entityPlayer.distanceWalkedModified + f2 * f);
         float f4 = entityPlayer.prevCameraYaw + (entityPlayer.cameraYaw - entityPlayer.prevCameraYaw) * f;
         float f5 = entityPlayer.prevCameraPitch + (entityPlayer.cameraPitch - entityPlayer.prevCameraPitch) * f;
         GL11.glTranslatef(MathHelper.sin(f3 * (float) Math.PI) * f4 * 0.5F, -Math.abs(MathHelper.cos(f3 * (float) Math.PI) * f4), 0.0F);
         GL11.glRotatef(MathHelper.sin(f3 * (float) Math.PI) * f4 * 3.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(Math.abs(MathHelper.cos(f3 * (float) Math.PI - 0.2F) * f4) * 5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(f5, 1.0F, 0.0F, 0.0F);
      }
   }

   public void setupOverlayRendering() {
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      GlStateManager.clear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   public void loadShader(ResourceLocation resourceLocation) {
      Exception exception;
      try {
         if (!OpenGlHelper.isFramebufferEnabled()) {
            return;
         }

         try {
            this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), resourceLocation);
            this.theShaderGroup.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
            this.useShader = true;
            return;
         } catch (JsonSyntaxException | IOException object) {
            exception = object;
         }
      } catch (ReportedException reportedException) {
         throw createThrowable(reportedException);
      }

      logger.warn("Failed to load shader: " + resourceLocation, exception);
      this.shaderIndex = shaderCount;
      this.useShader = false;
   }

   public void renderRainSnow(float f) {
      if (Reflector.reflectorMethod91.isActive()) {
         WorldProvider worldProvider = this.mc.theWorld.provider;
         Object object = Reflector.createObject4(worldProvider, Reflector.reflectorMethod91);
         if (object != null) {
            Reflector.handleObject(object, Reflector.reflectorMethod95, f, this.mc.theWorld, this.mc);
            return;
         }
      }

      float f2 = this.mc.theWorld.getRainStrength(f);
      if (f2 > 0.0F) {
         if (Config.isRainOff()) {
            return;
         }

         this.enableLightmap();
         Entity renderViewEntity = this.mc.getRenderViewEntity();
         WorldClient worldClient = this.mc.theWorld;
         int n = MathHelper.floor_double(renderViewEntity.posX);
         int n2 = MathHelper.floor_double(renderViewEntity.posY);
         int n3 = MathHelper.floor_double(renderViewEntity.posZ);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         GlStateManager.disableCull();
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.alphaFunc(516, 0.1F);
         double d = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
         double d2 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
         double d3 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
         int n4 = MathHelper.floor_double(d2);
         int n5 = 5;
         if (Config.isRainFancy()) {
            n5 = 10;
         }

         int n6 = -1;
         float f3 = this.rendererUpdateCount + f;
         worldRenderer.setTranslation(-d, -d2, -d3);
         if (Config.isRainFancy()) {
            n5 = 10;
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = n3 - n5; i <= n3 + n5; i++) {
            for (int j = n - n5; j <= n + n5; j++) {
               int n7 = (i - n3 + 16) * 32 + j - n + 16;
               double d4 = this.rainXCoords[n7] * 0.5;
               double d5 = this.rainYCoords[n7] * 0.5;
               mutableBlockPos.set(j, 0, i);
               BiomeGenBase biomeGenBase = worldClient.getBiomeGenForCoords(mutableBlockPos);
               if (biomeGenBase.canRain() || biomeGenBase.getEnableSnow()) {
                  int n8 = worldClient.getPrecipitationHeight(mutableBlockPos).getY();
                  int n9 = n2 - n5;
                  int n10 = n2 + n5;
                  if (n9 < n8) {
                     n9 = n8;
                  }

                  if (n10 < n8) {
                     n10 = n8;
                  }

                  int n11 = Math.max(n8, n4);
                  if (n9 != n10) {
                     this.random.setSeed((long)j * j * 3121L + j * 45238971L ^ (long)i * i * 418711L + i * 13761L);
                     mutableBlockPos.set(j, n9, i);
                     float f4 = biomeGenBase.getFloatTemperature(mutableBlockPos);
                     Atmosphere module = Modules.ATMOSPHERE.getModule();
                     boolean flag = module.isEnabled() && (module.getWeatherMode().checkText2("Snowstorm") || module.getWeatherMode().checkText2("Snowfall"));
                     if (worldClient.getWorldChunkManager().calculateAmount(f4) >= 0.15F && !flag) {
                        if (n6 != 0) {
                           if (n6 >= 0) {
                              tessellator.draw();
                           }

                           n6 = 0;
                           this.mc.getTextureManager().bindTexture(RESOURCE_LOCATION);
                           worldRenderer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                        }

                        double d6 = (
                              (double)(this.rendererUpdateCount + j * j * 3121 + j * 45238971 + i * i * 418711 + i * 13761 & 31) + f
                           )
                           / 32.0
                           * (3.0 + this.random.nextDouble());
                        double d7 = j + 0.5F - renderViewEntity.posX;
                        double d8 = i + 0.5F - renderViewEntity.posZ;
                        float f5 = (float)Math.sqrt(d7 * d7 + d8 * d8) / n5;
                        float f6 = ((1.0F - f5 * f5) * 0.5F + 0.5F) * f2;
                        mutableBlockPos.set(j, n11, i);
                        int n12 = worldClient.getCombinedLight(mutableBlockPos, 0);
                        int n13 = n12 >> 16 & 65535;
                        int n14 = n12 & 65535;
                        worldRenderer.pos(j - d4 + 0.5, n9, i - d5 + 0.5)
                           .tex(0.0, n9 * 0.25 + d6)
                           .color(1.0F, 1.0F, 1.0F, f6)
                           .lightmap(n13, n14)
                           .endVertex();
                        worldRenderer.pos(j + d4 + 0.5, n9, i + d5 + 0.5)
                           .tex(1.0, n9 * 0.25 + d6)
                           .color(1.0F, 1.0F, 1.0F, f6)
                           .lightmap(n13, n14)
                           .endVertex();
                        worldRenderer.pos(j + d4 + 0.5, n10, i + d5 + 0.5)
                           .tex(1.0, n10 * 0.25 + d6)
                           .color(1.0F, 1.0F, 1.0F, f6)
                           .lightmap(n13, n14)
                           .endVertex();
                        worldRenderer.pos(j - d4 + 0.5, n10, i - d5 + 0.5)
                           .tex(0.0, n10 * 0.25 + d6)
                           .color(1.0F, 1.0F, 1.0F, f6)
                           .lightmap(n13, n14)
                           .endVertex();
                     } else {
                        if (n6 != 1) {
                           if (n6 >= 0) {
                              tessellator.draw();
                           }

                           n6 = 1;
                           this.mc.getTextureManager().bindTexture(RESOURCE_LOCATION2);
                           worldRenderer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                        }

                        double d9 = ((this.rendererUpdateCount & 511) + f) / 512.0F;
                        double d10 = this.random.nextDouble() + f3 * 0.01 * (float)this.random.nextGaussian();
                        double d11 = this.random.nextDouble() + f3 * (float)this.random.nextGaussian() * 0.001;
                        double d12 = j + 0.5F - renderViewEntity.posX;
                        double d13 = i + 0.5F - renderViewEntity.posZ;
                        float f7 = (float)Math.sqrt(d12 * d12 + d13 * d13) / n5;
                        float f8 = ((1.0F - f7 * f7) * 0.3F + 0.5F) * f2;
                        mutableBlockPos.set(j, n11, i);
                        int n15 = (worldClient.getCombinedLight(mutableBlockPos, 0) * 3 + 15728880) / 4;
                        int n16 = n15 >> 16 & 65535;
                        int n17 = n15 & 65535;
                        worldRenderer.pos(j - d4 + 0.5, n9, i - d5 + 0.5)
                           .tex(0.0 + d10, n9 * 0.25 + d9 + d11)
                           .color(1.0F, 1.0F, 1.0F, f8)
                           .lightmap(n16, n17)
                           .endVertex();
                        worldRenderer.pos(j + d4 + 0.5, n9, i + d5 + 0.5)
                           .tex(1.0 + d10, n9 * 0.25 + d9 + d11)
                           .color(1.0F, 1.0F, 1.0F, f8)
                           .lightmap(n16, n17)
                           .endVertex();
                        worldRenderer.pos(j + d4 + 0.5, n10, i + d5 + 0.5)
                           .tex(1.0 + d10, n10 * 0.25 + d9 + d11)
                           .color(1.0F, 1.0F, 1.0F, f8)
                           .lightmap(n16, n17)
                           .endVertex();
                        worldRenderer.pos(j - d4 + 0.5, n10, i - d5 + 0.5)
                           .tex(0.0 + d10, n10 * 0.25 + d9 + d11)
                           .color(1.0F, 1.0F, 1.0F, f8)
                           .lightmap(n16, n17)
                           .endVertex();
                     }
                  }
               }
            }
         }

         if (n6 >= 0) {
            tessellator.draw();
         }

         worldRenderer.setTranslation(0.0, 0.0, 0.0);
         GlStateManager.enableCull();
         GlStateManager.disableBlend();
         GlStateManager.alphaFunc(516, 0.1F);
         this.disableLightmap();
      }
   }

   public boolean isShaderActive() {
      return OpenGlHelper.shadersSupported && this.theShaderGroup != null;
   }

   public void updateShaderGroupSize(int n, int n2) {
      if (OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.createBindFramebuffers(n, n2);
         }

         this.mc.renderGlobal.createBindEntityOutlineFbs(n, n2);
      }
   }

   public void orientCamera(float f) {
      Entity renderViewEntity = this.mc.getRenderViewEntity();
      Camera module = Modules.CAMERA.getModule();
      float eyeHeight = renderViewEntity.getEyeHeight();
      double d = renderViewEntity.prevPosX + (renderViewEntity.posX - renderViewEntity.prevPosX) * f;
      double d2 = renderViewEntity.prevPosY + (renderViewEntity.posY - renderViewEntity.prevPosY) * f + eyeHeight;
      double d3 = renderViewEntity.prevPosZ + (renderViewEntity.posZ - renderViewEntity.prevPosZ) * f;
      if (renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPlayerSleeping()) {
         eyeHeight = (float)(eyeHeight + 1.0);
         GL11.glTranslatef(0.0F, 0.3F, 0.0F);
         if (!this.mc.gameSettings.debugCamEnable) {
            BlockPos blockPos = new BlockPos(renderViewEntity);
            IBlockState iBlockState = this.mc.theWorld.getBlockState(blockPos);
            Block block = iBlockState.getBlock();
            if (Reflector.reflectorMethod68.isActive()) {
               Reflector.handleReflectorMethod(Reflector.reflectorMethod68, this.mc.theWorld, blockPos, iBlockState, renderViewEntity);
            } else if (block == Blocks.bed) {
               int horizontalIndex = ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
               GL11.glRotatef(horizontalIndex * 90, 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(renderViewEntity.prevRotationYaw + (renderViewEntity.rotationYaw - renderViewEntity.prevRotationYaw) * f + 180.0F, 0.0F, -1.0F, 0.0F);
            GL11.glRotatef(renderViewEntity.prevRotationPitch + (renderViewEntity.rotationPitch - renderViewEntity.prevRotationPitch) * f, -1.0F, 0.0F, 0.0F);
         }
      } else if (this.mc.gameSettings.getNumber() > 0) {
         double d4 = this.floatValue2 + (this.thirdPersonDistanceTemp - this.floatValue2) * f;
         if (this.mc.gameSettings.debugCamEnable) {
            GL11.glTranslatef(0.0F, 0.0F, (float)(-d4));
         } else {
            float f3 = renderViewEntity.rotationYaw;
            float f4 = renderViewEntity.rotationPitch;
            if (this.mc.gameSettings.getNumber() == 2) {
               f4 += 180.0F;
            }

            double d5 = -MathHelper.sin(f3 / 180.0F * (float) Math.PI) * MathHelper.cos(f4 / 180.0F * (float) Math.PI) * d4;
            double d6 = MathHelper.cos(f3 / 180.0F * (float) Math.PI) * MathHelper.cos(f4 / 180.0F * (float) Math.PI) * d4;
            double d7 = -MathHelper.sin(f4 / 180.0F * (float) Math.PI) * d4;

            for (int i = 0; i < 8; i++) {
               float f5 = (i & 1) * 2 - 1;
               float f6 = (i >> 1 & 1) * 2 - 1;
               float f7 = (i >> 2 & 1) * 2 - 1;
               f5 *= 0.1F;
               f6 *= 0.1F;
               f7 *= 0.1F;
               MovingObjectPosition movingObjectPosition = this.mc
                  .theWorld
                  .rayTraceBlocks(
                     new Vec3d(d + f5, d2 + f6, d3 + f7),
                     new Vec3d(d - d5 + f5 + f7, d2 - d7 + f6, d3 - d6 + f7)
                  );
               if (movingObjectPosition != null) {
                  double d8 = movingObjectPosition.hitVec.calculateAmount(new Vec3d(d, d2, d3));
                  if (d8 < d4 && (module == null || !module.isEnabled() || !module.getViewClip().getValue())) {
                     d4 = d8;
                  }
               }
            }

            if (this.mc.gameSettings.getNumber() == 2) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(renderViewEntity.rotationPitch - f4, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(renderViewEntity.rotationYaw - f3, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, (float)(-d4));
            GL11.glRotatef(f3 - renderViewEntity.rotationYaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(f4 - renderViewEntity.rotationPitch, 1.0F, 0.0F, 0.0F);
         }
      } else {
         GL11.glTranslatef(0.0F, 0.0F, -0.1F);
      }

      if (Reflector.reflectorConstructor4.isActive()) {
         if (!this.mc.gameSettings.debugCamEnable) {
            float f8 = renderViewEntity.prevRotationYaw + (renderViewEntity.rotationYaw - renderViewEntity.prevRotationYaw) * f + 180.0F;
            float f9 = renderViewEntity.prevRotationPitch + (renderViewEntity.rotationPitch - renderViewEntity.prevRotationPitch) * f;
            float f10 = 0.0F;
            if (renderViewEntity instanceof EntityAnimal) {
               EntityAnimal entityAnimal = (EntityAnimal)renderViewEntity;
               f8 = entityAnimal.prevRotationYawHead + (entityAnimal.rotationYawHead - entityAnimal.prevRotationYawHead) * f + 180.0F;
            }

            Block block2 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, renderViewEntity, f);
            Object object = Reflector.createObject5(Reflector.reflectorConstructor4, this, renderViewEntity, block2, f, f8, f9, f10);
            Reflector.checkObject2(object);
            f10 = Reflector.createFloat(object, Reflector.reflectorField3, f10);
            f9 = Reflector.createFloat(object, Reflector.reflectorField23, f9);
            f8 = Reflector.createFloat(object, Reflector.reflectorField6, f8);
            GL11.glRotatef(f10, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(f9, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(f8, 0.0F, 1.0F, 0.0F);
         }
      } else if (!this.mc.gameSettings.debugCamEnable) {
         if (module != null && module.isEnabled() && module.isEnabled3()) {
            GL11.glRotatef(renderViewEntity.freeLookPitch, 1.0F, 0.0F, 0.0F);
         } else {
            GL11.glRotatef(renderViewEntity.prevRotationPitch + (renderViewEntity.rotationPitch - renderViewEntity.prevRotationPitch) * f, 1.0F, 0.0F, 0.0F);
         }

         if (renderViewEntity instanceof EntityAnimal) {
            EntityAnimal entityAnimal2 = (EntityAnimal)renderViewEntity;
            GL11.glRotatef(entityAnimal2.prevRotationYawHead + (entityAnimal2.rotationYawHead - entityAnimal2.prevRotationYawHead) * f + 180.0F, 0.0F, 1.0F, 0.0F);
         } else if (module != null && module.isEnabled() && module.isEnabled3()) {
            GL11.glRotatef(renderViewEntity.freeLookYaw + 180.0F, 0.0F, 1.0F, 0.0F);
         } else {
            GL11.glRotatef(renderViewEntity.prevRotationYaw + (renderViewEntity.rotationYaw - renderViewEntity.prevRotationYaw) * f + 180.0F, 0.0F, 1.0F, 0.0F);
         }
      }

      GL11.glTranslatef(0.0F, -eyeHeight, 0.0F);
      d = renderViewEntity.prevPosX + (renderViewEntity.posX - renderViewEntity.prevPosX) * f;
      d2 = renderViewEntity.prevPosY + (renderViewEntity.posY - renderViewEntity.prevPosY) * f + eyeHeight;
      d3 = renderViewEntity.prevPosZ + (renderViewEntity.posZ - renderViewEntity.prevPosZ) * f;
      this.cloudFog = this.mc.renderGlobal.hasCloudFog(d, d2, d3, f);
   }

   public void disableLightmap() {
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      if (Shaders.shaderPackLoaded) {
         Shaders.disableLightmap();
      }
   }

   public void enableLightmap() {
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      float f = 0.00390625F;
      GL11.glScalef(f, f, f);
      GL11.glTranslatef(8.0F, 8.0F, 8.0F);
      GL11.glMatrixMode(5888);
      this.mc.getTextureManager().bindTexture(this.locationLightMap);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 10496);
      GL11.glTexParameteri(3553, 10243, 10496);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      if (Shaders.shaderPackLoaded) {
         Shaders.enableLightmap();
      }
   }
}
