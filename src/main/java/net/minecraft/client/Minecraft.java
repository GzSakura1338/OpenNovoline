package net.minecraft.client;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.event.KeyPressEvent;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.gui.LoginScreen;
import wtf.novoline.gui.NovolineMainMenu;
import wtf.novoline.module.value.Keybind;
import wtf.novoline.module.value.KeyboardKeybind;
import wtf.novoline.module.value.MouseKeybind;
import net.minecraft.client.stream.NullStream;
import wtf.novoline.utils.notification.NotificationManager;
import wtf.novoline.Novoline;
import wtf.novoline.event.InputTickEvent;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.MouseClickEvent;
import wtf.novoline.utils.notification.Notification;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.utils.AttackUtils;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledExecutorService;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiStreamUnavailable;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.main.GameConfiguration;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.resources.ResourceIndex;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.stream.IStream;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseHelper;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Session;
import net.minecraft.util.Timer;
import net.minecraft.util.Util;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;
import wtf.novoline.event.RunTickEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.misc.FastPlace;
import wtf.novoline.module.player.Scaffold;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.notification.NotificationType;

public class Minecraft implements IThreadListener, IPlayerUsage {
   public static final boolean isRunningOnMac = Util.getOSType() == Util.EnumOS.OSX;
   private static final ResourceLocation locationMojangPng = new ResourceLocation("textures/gui/title/mojang.png");
   private static final List<DisplayMode> macDisplayModes = Lists.<DisplayMode>newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
   public static byte[] memoryReserve = new byte[10485760];
   public boolean inGameHasFocus;
   private final Queue<FutureTask<?>> scheduledTasks;
   public ScheduledExecutorService scheduledExecutorService;
   public WorldClient theWorld;
   private final DefaultResourcePack mcDefaultResourcePack;
   public int leftClickCounter;
   private long debugCrashKeyPressTime;
   public EntityPlayerSP thePlayer;
   public GuiScreen guiScreen;
   public PlayerControllerMP playerController;
   private final int tempDisplayHeight;
   private IntegratedServer theIntegratedServer;
   private ServerData currentServerData;
   public ScheduledExecutorService scheduledExecutorService2;
   private final PlayerUsageSnooper usageSnooper;
   private ResourceLocation mojangLogo;
   private RenderItem renderItem;
   private IReloadableResourceManager mcResourceManager;
   private String serverName;
   private int joinPlayerCounter;
   public boolean flag;
   private final MinecraftSessionService sessionService;
   private ResourcePackRepository mcResourcePackRepository;
   private TextureMap textureMapBlocks;
   public LoadingScreenRenderer loadingScreen;
   private LanguageManager mcLanguageManager;
   public Timer timer;
   public FontRenderer standardGalacticFontRenderer;
   public FontRenderer fontRenderer;
   private boolean isGamePaused;
   private static Minecraft theMinecraft;
   public RenderGlobal renderGlobal;
   public int fpsCounter;
   public String debug;
   public GuiAchievement guiAchievement;
   public long prevFrameTime;
   public GameSettings gameSettings;
   private boolean flag2;
   private IStream iStream;
   private SoundHandler mcSoundHandler;
   private boolean fullscreen;
   public BlockHelper blockHelper;
   public long startNanoTime;
   public int displayWidth;
   public EffectRenderer effectRenderer;
   public boolean skipRenderWorld;
   public long debugUpdateTime;
   private final String[] textArray;
   private SkinManager skinManager;
   private final List<IResourcePack> defaultResourcePacks;
   private ISaveFormat saveLoader;
   private static int debugFPS;
   public long systemTime;
   private final boolean isDemo;
   private BlockRendererDispatcher blockRenderDispatcher;
   public Minecraft minecraft;
   public MouseHelper mouseHelper;
   private final String launchedVersion;
   public boolean flag4;
   public final File mcDataDir;
   public boolean running;
   private final File fileResourcepacks;
   public volatile boolean gameRunning;
   private final long initialDebugCrashKeyPressTime;
   public int displayHeight;
   private String debugProfilerName;
   public FontRenderer fontRendererObj;
   public boolean renderChunksMany;
   private final boolean enableGLErrorChecking;
   public String loadingStage = "";
   private final Thread mcThread;
   private NetworkManager myNetworkManager;
   public MovingObjectPosition objectMouseOver;
   private final File fileAssets;
   public GuiIngame ingameGUI;
   private final PropertyMap profileProperties;
   public final Profiler mcProfiler;
   public final FrameTimer frameTimer;
   private int serverPort;
   private Entity renderViewEntity;
   private Logger logger = LogManager.getLogger();
   private RenderManager renderManager;
   private boolean integratedServerIsRunning;
   private MusicTicker mcMusicTicker;
   private boolean flag7;
   public EntityRenderer entityRenderer;
   private final PropertyMap propertyMap;
   private final Proxy proxy;
   private TextureManager renderEngine;
   private int rightClickDelayTimer;
   private CrashReport crashReporter;
   public Session session;
   public GuiScreen currentScreen;
   private final boolean jvm64bit;
   public Entity pointedEntity;
   private ModelManager modelManager;
   private final int tempDisplayWidth;
   private Framebuffer framebufferMc;
   private boolean hasCrashed;
   private ItemRenderer itemRenderer;
   private Novoline novoline;
   private final IMetadataSerializer metadataSerializer_;

   public PlayerUsageSnooper getPlayerUsageSnooper() {
      return this.usageSnooper;
   }

   private ByteBuffer readImageToBuffer(InputStream inputStream) throws IOException {
      BufferedImage bufferedImage = ImageIO.read(inputStream);
      int[] nArray = bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), null, 0, bufferedImage.getWidth());
      ByteBuffer byteBuffer = ByteBuffer.allocate(4 * nArray.length);

      for (int n : nArray) {
         byteBuffer.putInt(n << 8 | n >> 24 & 0xFF);
      }

      byteBuffer.flip();
      return byteBuffer;
   }

   private void displayDebugInfo(long l) {
      if (this.mcProfiler.profilingEnabled) {
         List list = this.mcProfiler.getProfilingData(this.debugProfilerName);
         Profiler.Result result = (Profiler.Result)list.remove(0);
         GlStateManager.clear(256);
         GL11.glMatrixMode(5889);
         GlStateManager.enableColorMaterial();
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, this.displayWidth, this.displayHeight, 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         int n = this.displayWidth - 160 - 10;
         int n2 = this.displayHeight - 320;
         GlStateManager.enableBlend();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
         worldRenderer.pos(n - 176.0F, n2 - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).endVertex();
         worldRenderer.pos(n - 176.0F, n2 + 320, 0.0).color(200, 0, 0, 0).endVertex();
         worldRenderer.pos(n + 176.0F, n2 + 320, 0.0).color(200, 0, 0, 0).endVertex();
         worldRenderer.pos(n + 176.0F, n2 - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).endVertex();
         tessellator.draw();
         GlStateManager.disableBlend();
         double d = 0.0;

         for (Profiler.Result result2 : (Iterable<Profiler.Result>) (list)) {
            int n3 = MathHelper.floor_double(result2.usePercentage / 4.0) + 1;
            worldRenderer.begin(6, DefaultVertexFormats.POSITION_COLOR);
            int color = result2.getColor();
            int n5 = color >> 16 & 0xFF;
            int n6 = color >> 8 & 0xFF;
            int n7 = color & 0xFF;
            worldRenderer.pos(n, n2, 0.0).color(n5, n6, n7, 255).endVertex();

            for (int i = n3; i >= 0; i--) {
               float f = (float)((d + result2.usePercentage * i / n3) * Math.PI * 2.0 / 100.0);
               float f2 = MathHelper.sin(f) * 160.0F;
               float f3 = MathHelper.cos(f) * 160.0F * 0.5F;
               worldRenderer.pos(n + f2, n2 - f3, 0.0).color(n5, n6, n7, 255).endVertex();
            }

            tessellator.draw();
            worldRenderer.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for (int j = n3; j >= 0; j--) {
               float f4 = (float)((d + result2.usePercentage * j / n3) * Math.PI * 2.0 / 100.0);
               float f5 = MathHelper.sin(f4) * 160.0F;
               float f6 = MathHelper.cos(f4) * 160.0F * 0.5F;
               worldRenderer.pos(n + f5, n2 - f6, 0.0).color(n5 >> 1, n6 >> 1, n7 >> 1, 255).endVertex();
               worldRenderer.pos(n + f5, n2 - f6 + 10.0F, 0.0).color(n5 >> 1, n6 >> 1, n7 >> 1, 255).endVertex();
            }

            tessellator.draw();
            d += result2.usePercentage;
         }

         DecimalFormat decimalFormat = new DecimalFormat("##0.00");
         GlStateManager.enableTexture2D();
         String string = "";
         if (!result.sectionName.equals("unspecified")) {
            string = string + "[0] ";
         }

         if (result.sectionName.isEmpty()) {
            string = string + "ROOT ";
         } else {
            string = string + result.sectionName + " ";
         }

         this.fontRendererObj.drawStringWithShadow(string, n - 160, n2 - 80 - 16, 16777215);
         this.fontRendererObj
            .drawStringWithShadow(
               string = decimalFormat.format(result.totalUsePercentage) + "%", n + 160 - this.fontRendererObj.calculateNumber(string), n2 - 80 - 16, 16777215
            );

         for (int k = 0; k < list.size(); k++) {
            Profiler.Result result3 = (Profiler.Result)list.get(k);
            String string2 = "";
            if (result3.sectionName.equals("unspecified")) {
               string2 = string2 + "[?] ";
            } else {
               string2 = string2 + "[" + (k + 1) + "] ";
            }

            string2 = string2 + result3.sectionName;
            this.fontRendererObj.drawStringWithShadow(string2, n - 160, n2 + 80 + k * 8 + 20, result3.getColor());
            this.fontRendererObj
               .drawStringWithShadow(
                  string2 = decimalFormat.format(result3.usePercentage) + "%",
                  n + 160 - 50 - this.fontRendererObj.calculateNumber(string2),
                  n2 + 80 + k * 8 + 20,
                  result3.getColor()
               );
            this.fontRendererObj
               .drawStringWithShadow(
                  string2 = decimalFormat.format(result3.totalUsePercentage) + "%",
                  n + 160 - this.fontRendererObj.calculateNumber(string2),
                  n2 + 80 + k * 8 + 20,
                  result3.getColor()
               );
         }
      }
   }

   public void setState(boolean flag) {
      this.flag2 = flag;
   }

   public void crashed(CrashReport crashReport) {
      this.hasCrashed = true;
      this.crashReporter = crashReport;
   }

   private void updateFramebufferSize() {
      this.framebufferMc.createBindFramebuffer(this.displayWidth, this.displayHeight);
      if (this.entityRenderer != null) {
         this.entityRenderer.updateShaderGroupSize(this.displayWidth, this.displayHeight);
      }
   }

   public TextureManager getTextureManager() {
      return this.renderEngine;
   }

   private void updateDebugProfilerName(int n) {
      List list = this.mcProfiler.getProfilingData(this.debugProfilerName);
      if (list != null && !list.isEmpty()) {
         Profiler.Result result = (Profiler.Result)list.remove(0);
         if (n == 0) {
            if (!result.sectionName.isEmpty()) {
               int n2 = this.debugProfilerName.lastIndexOf(".");
               if (n2 >= 0) {
                  this.debugProfilerName = this.debugProfilerName.substring(0, n2);
               }
            }
         } else {
            n--;
            if (n < list.size() && !((Profiler.Result)list.get(n)).sectionName.equals("unspecified")) {
               if (!this.debugProfilerName.isEmpty()) {
                  this.debugProfilerName = this.debugProfilerName + ".";
               }

               this.debugProfilerName = this.debugProfilerName + ((Profiler.Result)list.get(n)).sectionName;
            }
         }
      }
   }

   @Override
   public ListenableFuture<Object> addScheduledTask(Runnable runnable) {
      Validate.notNull(runnable);
      return this.addScheduledTask(Executors.callable(runnable));
   }

   public GuiScreen getGuiScreen() {
      return this.guiScreen;
   }

   private void createDisplay() throws LWJGLException {
      Display.setResizable(true);
      Display.setTitle("Minecraft 1.8.8");

      try {
         Display.create(new PixelFormat().withDepthBits(24));
      } catch (LWJGLException lwjglException) {
         this.getLogger().error("Couldn't set pixel format", lwjglException);

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException interruptedException) {
         }

         if (this.fullscreen) {
            this.updateDisplayMode();
         }

         Display.create();
      }
   }

   public MinecraftSessionService getSessionService() {
      return this.sessionService;
   }

   public Minecraft computeMinecraft(Logger logger) {
      this.logger = logger;
      return this;
   }

   private void checkGLError(String string) {
      int n = GL11.glGetError();
      if (n != 0) {
         String string2 = GLU.gluErrorString(n);
         this.getLogger().error("########## GL ERROR ##########");
         this.getLogger().error("@ " + string);
         this.getLogger().error(n + ": " + string2);
      }
   }

   public PropertyMap getPropertyMap2() {
      return this.propertyMap;
   }

   public Logger getLogger() {
      return this.logger;
   }

   public SoundHandler getSoundHandler() {
      return this.mcSoundHandler;
   }

   public void runTick() throws IOException {
      EventBus.post(new RunTickEvent());
      if (!this.novoline.isNotInitialized()) {
         this.novoline.getTaskScheduler().getTasks().stream().filter(scheduledTask -> scheduledTask.getTiming() == TaskTiming.TICK).forEach(scheduledTask2 -> {
            if (scheduledTask2.isDue()) {
               scheduledTask2.execute();
               this.novoline.getTaskScheduler().getTasks().remove(scheduledTask2);
               EventBus.unregister(scheduledTask2);
            } else {
               scheduledTask2.tick();
            }
         });
      }

      if (this.rightClickDelayTimer > 0) {
         this.rightClickDelayTimer--;
      }

      this.mcProfiler.startSection("gui");
      if (!this.isGamePaused) {
         this.ingameGUI.updateTick();
      }

      this.mcProfiler.endSection();
      this.entityRenderer.getMouseOver(1.0F);
      this.mcProfiler.startSection("gameMode");
      if (!this.isGamePaused && this.theWorld != null) {
         this.playerController.updateController();
      }

      this.mcProfiler.endStartSection("textures");
      if (!this.isGamePaused) {
         this.renderEngine.tick();
      }

      if (this.currentScreen == null && this.thePlayer != null) {
         if (this.thePlayer.getHealth() <= 0.0F) {
            this.displayGuiScreen(null);
         } else if (this.thePlayer.isPlayerSleeping() && this.theWorld != null) {
            this.displayGuiScreen(new GuiSleepMP());
         }
      } else if (this.currentScreen != null && this.currentScreen instanceof GuiSleepMP && !this.thePlayer.isPlayerSleeping()) {
         this.displayGuiScreen(null);
      }

      if (this.currentScreen != null) {
         this.leftClickCounter = 10000;
      }

      if (this.currentScreen != null) {
         try {
            this.currentScreen.handleInput();
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Updating screen events");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Affected screen");
            crashReportCategory.addCrashSectionCallable("Screen name", () -> this.currentScreen.getClass().getCanonicalName());
            throw new ReportedException(crashReport);
         }

         if (this.currentScreen != null) {
            try {
               this.currentScreen.updateScreen();
            } catch (Throwable throwable2) {
               CrashReport crashReport2 = CrashReport.makeCrashReport(throwable2, "Ticking screen");
               CrashReportCategory crashReportCategory2 = crashReport2.makeCategory("Affected screen");
               crashReportCategory2.addCrashSectionCallable("Screen name", () -> this.currentScreen.getClass().getCanonicalName());
               throw new ReportedException(crashReport2);
            }
         }
      }

      if (this.currentScreen == null || this.currentScreen.allowUserInput) {
         this.mcProfiler.endStartSection("mouse");

         while (Mouse.next()) {
            int eventButton = Mouse.getEventButton();
            KeyBinding.setKeyBindState(eventButton - 100, Mouse.getEventButtonState());
            if (eventButton != -1) {
               for (ModuleHolder moduleHolder : this.novoline.getModuleManager().getModules().values()) {
                  Module module = moduleHolder.getModule();
                  Keybind keybind = module.getBind().getValue();
                  if (keybind instanceof MouseKeybind) {
                     MouseKeybind mouseKeybind = (MouseKeybind)keybind;
                     if (mouseKeybind.getKey() == eventButton && mouseKeybind.isEnabled()) {
                        module.toggle();
                     }
                  }
               }
            }

            if (Mouse.getEventButtonState()) {
               if (this.thePlayer.isSpectator() && eventButton == 2) {
                  this.ingameGUI.getSpectatorGui().onMiddleClick();
               } else {
                  KeyBinding.onTick(eventButton - 100);
                  EventBus.post(new MouseClickEvent(eventButton));
               }
            }

            long l = Sys.getTime() * 1000L / Sys.getTimerResolution() - this.systemTime;
            if (l <= 200L) {
               int eventDWheel = Mouse.getEventDWheel();
               if (eventDWheel != 0) {
                  if (this.thePlayer.isSpectator()) {
                     eventDWheel = eventDWheel < 0 ? -1 : 1;
                     if (this.ingameGUI.getSpectatorGui().isMenuActive()) {
                        this.ingameGUI.getSpectatorGui().scroll(-eventDWheel);
                     } else {
                        float f = MathHelper.clamp_float(this.thePlayer.capabilities.getFlySpeed() + eventDWheel * 0.005F, 0.0F, 0.2F);
                        this.thePlayer.capabilities.setFlySpeed(f);
                     }
                  } else {
                     this.thePlayer.inventory.changeCurrentItem(eventDWheel);
                  }
               }

               if (this.currentScreen != null) {
                  try {
                     this.currentScreen.handleMouseInput();
                  } catch (Throwable throwable3) {
                     throw new ReportedException(CrashReport.makeCrashReport(throwable3, "Exception in input tick"));
                  }
               } else if (!this.inGameHasFocus && Mouse.getEventButtonState()) {
                  this.setIngameFocus();
               }
            }
         }

         if (this.leftClickCounter > 0) {
            this.leftClickCounter--;
         }

         this.mcProfiler.endStartSection("keyboard");

         label560:
         while (true) {
            if (Keyboard.next()) {
               int n = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
               KeyBinding.setKeyBindState(n, Keyboard.getEventKeyState());
               if (Keyboard.getEventKeyState()) {
                  KeyBinding.onTick(n);
               }

               if (this.debugCrashKeyPressTime > 0L) {
                  if (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.debugCrashKeyPressTime >= 6000L) {
                     throw new ReportedException(new CrashReport("Manually triggered debug crash", new Throwable()));
                  }

                  if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                     this.debugCrashKeyPressTime = -1L;
                  }
               } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
                  this.debugCrashKeyPressTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
               }

               this.dispatchKeypresses();
               if (!Keyboard.getEventKeyState()) {
                  continue;
               }

               if (n == 62 && this.entityRenderer != null) {
                  this.entityRenderer.switchUseShader();
               }

               if (this.currentScreen != null) {
                  this.currentScreen.handleKeyboardInput();
               } else {
                  EventBus.post(new KeyPressEvent(n));
                  if (n == 1) {
                     this.displayInGameMenu();
                  }

                  for (ModuleHolder moduleHolder2 : this.novoline.getModuleManager().getModules().values()) {
                     Module module2 = moduleHolder2.getModule();
                     int key = module2.getBind().getValue().getKey();
                     if (module2.getBind().getValue() instanceof KeyboardKeybind && key == n) {
                        module2.toggle();
                     }
                  }

                  if (n == 32 && Keyboard.isKeyDown(61) && this.ingameGUI != null) {
                     this.ingameGUI.getChatGUI().clearChatMessages();
                  }

                  if (n == 31 && Keyboard.isKeyDown(61)) {
                     this.refreshResources();
                  }

                  if (n == 17) {
                     Keyboard.isKeyDown(61);
                  }

                  if (n == 18) {
                     Keyboard.isKeyDown(61);
                  }

                  if (n == 47) {
                     Keyboard.isKeyDown(61);
                  }

                  if (n == 38) {
                     Keyboard.isKeyDown(61);
                  }

                  if (n == 22) {
                     Keyboard.isKeyDown(61);
                  }

                  label527:
                  if (n == 49 && Keyboard.isKeyDown(61)) {
                     Path path = this.novoline.getDataDirectory().toAbsolutePath();
                     String string = path.toString();
                     String string2 = null;
                     if (Util.getOSType() == Util.EnumOS.OSX) {
                        string2 = "/usr/bin/open";
                     } else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
                        string2 = "cmd.exe /C start \"Open file\" \"%s\"";
                     } else {
                        this.logger.info("No idea what command to run");
                     }

                     IOException ioException;
                     try {
                        if (string2 == null) {
                           break label527;
                        }

                        try {
                           Runtime.getRuntime().exec(String.format(string2, string));
                           return;
                        } catch (IOException ioException2) {
                           ioException = ioException2;
                        }
                     } catch (ReportedException reportedException) {
                        throw createThrowable(reportedException);
                     }

                     this.logger.error("Couldn't open file", ioException);
                  }

                  if (n == 20 && Keyboard.isKeyDown(61)) {
                     this.refreshResources();
                  }

                  if (n == 33 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.setOptionValue(GameSettings.Options.RENDER_DISTANCE, GuiScreen.isShiftKeyDown() ? -1 : 1);
                  }

                  if (n == 30 && Keyboard.isKeyDown(61)) {
                     this.renderGlobal.loadRenderers();
                  }

                  if (n == 35 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.advancedItemTooltips = !this.gameSettings.advancedItemTooltips;
                     this.gameSettings.saveOptions();
                  }

                  if (n == 48 && Keyboard.isKeyDown(61)) {
                     this.renderManager.setDebugBoundingBox(!this.renderManager.isDebugBoundingBox());
                  }

                  if (n == 25 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.pauseOnLostFocus = !this.gameSettings.pauseOnLostFocus;
                     this.gameSettings.saveOptions();
                  }

                  if (n == 59) {
                     this.gameSettings.hideGUI = !this.gameSettings.hideGUI;
                  }

                  if (n == 61) {
                     this.gameSettings.showDebugInfo = !this.gameSettings.showDebugInfo;
                     this.gameSettings.showDebugProfilerChart = GuiScreen.isShiftKeyDown();
                     this.gameSettings.showLagometer = GuiScreen.isAltKeyDown();
                  }

                  if (this.gameSettings.keyBindScreenshot.isPressed()) {
                     this.gameSettings.setNumber(this.gameSettings.getNumber() + 1);
                     if (this.gameSettings.getNumber() > 2) {
                        this.gameSettings.setNumber(0);
                     }

                     if (this.gameSettings.getNumber() == 0) {
                        this.entityRenderer.loadEntityShader(this.getRenderViewEntity());
                     } else if (this.gameSettings.getNumber() == 1) {
                        this.entityRenderer.loadEntityShader(null);
                     }

                     this.renderGlobal.setDisplayListEntitiesDirty();
                  }

                  if (this.gameSettings.keyBindTogglePerspective.isPressed()) {
                     this.gameSettings.smoothCamera = !this.gameSettings.smoothCamera;
                  }
               }

               if (!this.gameSettings.showDebugInfo || !this.gameSettings.showDebugProfilerChart) {
                  continue;
               }

               if (n == 11) {
                  this.updateDebugProfilerName(0);
               }

               int n5 = 0;

               while (true) {
                  if (n5 >= 9) {
                     continue label560;
                  }

                  if (n == 2 + n5) {
                     this.updateDebugProfilerName(n5 + 1);
                  }

                  n5++;
               }
            }

            for (int i = 0; i < 9; i++) {
               if (this.gameSettings.keyBindsHotbar[i].isPressed()) {
                  if (this.thePlayer.isSpectator()) {
                     this.ingameGUI.getSpectatorGui().onHotbarSelected(i);
                  } else {
                     this.thePlayer.inventory.currentItem = i;
                  }
               }
            }

            boolean flag = this.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN;

            while (this.gameSettings.keyBindInventory.isPressed()) {
               if (this.playerController.isRidingHorse()) {
                  this.thePlayer.sendHorseInventory();
               } else {
                  this.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                  this.displayGuiScreen(new GuiInventory(this.thePlayer));
               }
            }

            while (this.gameSettings.keyBindSwapItem.isPressed()) {
               if (!this.thePlayer.isSpectator()) {
                  this.thePlayer.setFakePlayer(GuiScreen.isCtrlKeyDown());
               }
            }

            while (this.gameSettings.keyBinding.isPressed() && flag) {
               this.displayGuiScreen(new GuiChat());
            }

            if (this.currentScreen == null && flag) {
               if (this.gameSettings.keyBindPlayerList.isPressed()) {
                  this.displayGuiScreen(new GuiChat("/"));
               } else if (Keyboard.isKeyDown(52)) {
                  this.displayGuiScreen(new GuiChat("."));
               }
            }

            if (this.thePlayer != null && this.thePlayer.isUsingItem()) {
               if (!this.gameSettings.keyBindUseItem.isKeyDown()) {
                  this.playerController.onStoppedUsingItem(this.thePlayer);
               }

               while (this.gameSettings.keyBindAttack.isPressed()) {
               }

               while (this.gameSettings.keyBindUseItem.isPressed()) {
               }

               while (this.gameSettings.keyBindPickBlock.isPressed()) {
               }
            } else {
               while (this.gameSettings.keyBindAttack.isPressed()) {
                  this.clickMouse();
               }

               while (this.gameSettings.keyBindUseItem.isPressed()) {
                  this.rightClickMouseLegacy();
               }

               while (this.gameSettings.keyBindPickBlock.isPressed()) {
                  this.middleClickMouse();
               }
            }

            EventBus.post(new InputTickEvent());
            if (this.gameSettings.keyBindUseItem.isKeyDown() && this.rightClickDelayTimer == 0 && !this.thePlayer.isUsingItem()) {
               this.rightClickMouseLegacy();
            }

            this.sendClickBlockToController(this.currentScreen == null && this.gameSettings.keyBindAttack.isKeyDown() && this.inGameHasFocus);
            break;
         }
      }

      if (this.theWorld != null) {
         if (this.thePlayer != null) {
            this.joinPlayerCounter++;
            if (this.joinPlayerCounter == 30) {
               this.joinPlayerCounter = 0;
               this.theWorld.joinEntityInSurroundings(this.thePlayer);
            }
         }

         this.mcProfiler.endStartSection("gameRenderer");
         if (!this.isGamePaused) {
            this.entityRenderer.updateRenderer();
         }

         this.mcProfiler.endStartSection("levelRenderer");
         if (!this.isGamePaused) {
            this.renderGlobal.updateClouds();
         }

         this.mcProfiler.endStartSection("level");
         if (!this.isGamePaused) {
            if (this.theWorld.getLastLightningBolt() > 0) {
               this.theWorld.setLastLightningBolt(this.theWorld.getLastLightningBolt() - 1);
            }

            this.theWorld.updateEntities();
         }
      } else if (this.entityRenderer.isShaderActive()) {
         this.entityRenderer.stopUseShader();
      }

      if (!this.isGamePaused) {
         this.mcMusicTicker.update();
         this.mcSoundHandler.update();
      }

      if (this.theWorld != null) {
         if (!this.isGamePaused) {
            this.theWorld.setAllowedSpawnTypes(this.theWorld.getDifficulty() != EnumDifficulty.PEACEFUL, true);

            try {
               this.theWorld.tick();
            } catch (Throwable throwable4) {
               CrashReport crashReport3 = CrashReport.makeCrashReport(throwable4, "Exception in world tick");
               if (this.theWorld == null) {
                  CrashReportCategory crashReportCategory3 = crashReport3.makeCategory("Affected level");
                  crashReportCategory3.addCrashSection("Problem", "Level is null!");
               } else {
                  this.theWorld.addWorldInfoToCrashReport(crashReport3);
               }

               throw new ReportedException(crashReport3);
            }
         }

         this.mcProfiler.endStartSection("animateTick");
         if (!this.isGamePaused && this.theWorld != null) {
            this.theWorld
               .doVoidFogParticles(
                  MathHelper.floor_double(this.thePlayer.posX), MathHelper.floor_double(this.thePlayer.posY), MathHelper.floor_double(this.thePlayer.posZ)
               );
         }

         this.mcProfiler.endStartSection("particles");
         if (!this.isGamePaused) {
            this.effectRenderer.updateEffects();
         }
      } else if (this.myNetworkManager != null) {
         this.mcProfiler.endStartSection("pendingConnection");
         this.myNetworkManager.processReceivedPackets();
      }

      this.mcProfiler.endSection();
      this.systemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
   }

   public boolean isFullScreen() {
      return this.fullscreen;
   }

   public void refreshResources() {
      ArrayList arrayList = Lists.newArrayList(this.defaultResourcePacks);

      for (ResourcePackRepository.Entry entry : this.mcResourcePackRepository.getRepositoryEntries()) {
         arrayList.add(entry.getResourcePack());
      }

      if (this.mcResourcePackRepository.getResourcePackInstance() != null) {
         arrayList.add(this.mcResourcePackRepository.getResourcePackInstance());
      }

      try {
         this.mcResourceManager.reloadResources(arrayList);
      } catch (RuntimeException runtimeException) {
         this.getLogger().info("Caught error stitching, removing all assigned resourcepacks", runtimeException);
         arrayList.clear();
         arrayList.addAll(this.defaultResourcePacks);
         this.mcResourcePackRepository.setRepositories(Collections.emptyList());
         this.mcResourceManager.reloadResources(arrayList);
         this.gameSettings.resourcePacks.clear();
         this.gameSettings.incompatibleResourcePacks.clear();
         this.gameSettings.saveOptions();
      }

      this.mcLanguageManager.parseLanguageMetadata(arrayList);
      if (this.renderGlobal != null) {
         this.renderGlobal.loadRenderers();
      }
   }

   private static <T extends Throwable> T createThrowable(T t) {
      return t;
   }

   public void setState2(boolean flag) {
      this.flag7 = flag;
   }

   public boolean isSingleplayer() {
      return this.integratedServerIsRunning && this.theIntegratedServer != null;
   }

   public int getRightClickDelayTimer() {
      return Math.max(1, debugFPS);
   }

   public boolean isIntegratedServerRunning() {
      return this.integratedServerIsRunning;
   }

   private static boolean isJvm64bit() {
      String[] stringArray = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (String string : stringArray) {
         String string2 = System.getProperty(string);
         if (string2 != null && string2.contains("64")) {
            return true;
         }
      }

      return false;
   }

   public void setServerData(ServerData serverData) {
      this.currentServerData = serverData;
   }

   public ISaveFormat getSaveLoader() {
      return this.saveLoader;
   }

   public CrashReport addGraphicsAndWorldToCrashReport(CrashReport crashReport) {
      crashReport.getCategory().addCrashSectionCallable("Launched Version", () -> this.launchedVersion);
      crashReport.getCategory().addCrashSectionCallable("LWJGL", Sys::getVersion);
      crashReport.getCategory()
         .addCrashSectionCallable("OpenGL", () -> GL11.glGetString(7937) + " GL version " + GL11.glGetString(7938) + ", " + GL11.glGetString(7936));
      crashReport.getCategory().addCrashSectionCallable("GL Caps", OpenGlHelper::getLogText);
      crashReport.getCategory().addCrashSectionCallable("Using VBOs", () -> this.gameSettings.useVbo ? "Yes" : "No");
      crashReport.getCategory()
         .addCrashSectionCallable(
            "Is Modded",
            () -> {
               String string = "vanilla";
               return !string.equals("vanilla")
                  ? "Definitely; Client brand changed to '" + string + "'"
                  : (
                     Minecraft.class.getSigners() == null
                        ? "Very likely; Jar signature invalidated"
                        : "Probably not. Jar signature remains and client brand is untouched."
                  );
            }
         );
      crashReport.getCategory().addCrashSectionCallable("Type", () -> "Client (map_client.txt)");
      crashReport.getCategory().addCrashSectionCallable("Resource Packs", () -> {
         StringBuilder stringBuilder = new StringBuilder();

         for (Object object : this.gameSettings.resourcePacks) {
            if (stringBuilder.length() > 0) {
               stringBuilder.append(", ");
            }

            stringBuilder.append(object);
            if (this.gameSettings.incompatibleResourcePacks.contains(object)) {
               stringBuilder.append(" (incompatible)");
            }
         }

         return stringBuilder.toString();
      });
      crashReport.getCategory().addCrashSectionCallable("Current Language", () -> this.mcLanguageManager.getCurrentLanguage().toString());
      crashReport.getCategory()
         .addCrashSectionCallable("Profiler Position", () -> this.mcProfiler.profilingEnabled ? this.mcProfiler.getNameOfLastSection() : "N/A (disabled)");
      crashReport.getCategory().addCrashSectionCallable("CPU", OpenGlHelper::getCpu);
      if (this.theWorld != null) {
         this.theWorld.addWorldInfoToCrashReport(crashReport);
      }

      return crashReport;
   }

   public IStream getIStream() {
      return this.iStream;
   }

   public PropertyMap getPropertyMap() {
      this.profileProperties.clear();
      GameProfile gameProfile = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
      this.profileProperties.putAll(gameProfile.getProperties());
      return this.profileProperties;
   }

   public boolean isGamePaused() {
      return this.isGamePaused;
   }

   public static void stopIntegratedServer() {
      if (theMinecraft != null) {
         IntegratedServer integratedServer = theMinecraft.getIntegratedServer();
         if (integratedServer != null) {
            integratedServer.stopServer();
         }
      }
   }

   public PropertyMap getItemStack(GameProfile gameProfile) {
      this.profileProperties.clear();
      GameProfile gameProfile2 = this.getSessionService().fillProfileProperties(gameProfile, false);
      this.profileProperties.putAll(gameProfile2.getProperties());
      return this.profileProperties;
   }

   private String getCurrentAction() {
      return this.theIntegratedServer != null
         ? (this.theIntegratedServer.getPublic() ? "hosting_lan" : "singleplayer")
         : (this.currentServerData != null ? (this.currentServerData.isOnLAN() ? "playing_lan" : "multiplayer") : "out_of_game");
   }

   public void refreshLanguage() {
      if (this.fullscreen) {
         this.toggleFullscreen();
      }
   }

   public void loadWorld(WorldClient worldClient, String string) {
      EventBus.post(new LoadWorldEvent());
      if (worldClient == null) {
         NetHandlerPlayClient netHandler = this.getNetHandler();
         if (netHandler != null) {
            netHandler.cleanup();
         }

         if (this.theIntegratedServer != null && this.theIntegratedServer.isAnvilFileSet()) {
            this.theIntegratedServer.initiateShutdown();
            this.theIntegratedServer.setStaticInstance();
         }

         this.theIntegratedServer = null;
         this.guiAchievement.clearAchievements();
         this.entityRenderer.getMapItemRenderer().clearLoadedMaps();
      }

      this.renderViewEntity = null;
      this.myNetworkManager = null;
      if (Thread.currentThread() == this.mcThread && this.loadingScreen != null) {
         this.loadingScreen.resetProgressAndMessage(string);
         this.loadingScreen.displayLoadingString("");
      }

      if (worldClient == null && this.theWorld != null) {
         this.mcResourcePackRepository.clearResourcePack();
         this.ingameGUI.resetPlayersOverlayFooterHeader();
         this.setServerData(null);
         this.integratedServerIsRunning = false;
      }

      this.mcSoundHandler.stopSounds();
      this.theWorld = worldClient;
      if (worldClient != null) {
         if (this.renderGlobal != null) {
            this.renderGlobal.setWorldAndLoadRenderers(worldClient);
         }

         if (this.effectRenderer != null) {
            this.effectRenderer.clearEffects(worldClient);
         }

         if (this.thePlayer == null) {
            this.thePlayer = this.playerController.createPlayer(worldClient, new StatFileWriter());
            this.playerController.flipPlayer(this.thePlayer);
         }

         this.thePlayer.preparePlayerToSpawn();
         worldClient.spawnEntityInWorld(this.thePlayer);
         this.thePlayer.setMovementInput(new MovementInputFromOptions(this.gameSettings));
         this.playerController.setPlayerCapabilities(this.thePlayer);
         this.renderViewEntity = this.thePlayer;
      } else {
         this.saveLoader.flushCache();
         this.thePlayer = null;
      }

      this.systemTime = 0L;
   }

   @Override
   public void addServerTypeToSnooper(PlayerUsageSnooper playerUsageSnooper) {
      playerUsageSnooper.addStatToSnooper("opengl_version", GL11.glGetString(7938));
      playerUsageSnooper.addStatToSnooper("opengl_vendor", GL11.glGetString(7936));
      playerUsageSnooper.addStatToSnooper("client_brand", "vanilla");
      playerUsageSnooper.addStatToSnooper("launched_version", this.launchedVersion);
      ContextCapabilities capabilities = GLContext.getCapabilities();
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_arrays_of_arrays]", capabilities.GL_ARB_arrays_of_arrays);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_base_instance]", capabilities.GL_ARB_base_instance);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_blend_func_extended]", capabilities.GL_ARB_blend_func_extended);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_clear_buffer_object]", capabilities.GL_ARB_clear_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_color_buffer_float]", capabilities.GL_ARB_color_buffer_float);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_compatibility]", capabilities.GL_ARB_compatibility);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_compressed_texture_pixel_storage]", capabilities.GL_ARB_compressed_texture_pixel_storage);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_compute_shader]", capabilities.GL_ARB_compute_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_copy_buffer]", capabilities.GL_ARB_copy_buffer);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_copy_image]", capabilities.GL_ARB_copy_image);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", capabilities.GL_ARB_depth_buffer_float);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_compute_shader]", capabilities.GL_ARB_compute_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_copy_buffer]", capabilities.GL_ARB_copy_buffer);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_copy_image]", capabilities.GL_ARB_copy_image);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", capabilities.GL_ARB_depth_buffer_float);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_depth_clamp]", capabilities.GL_ARB_depth_clamp);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_depth_texture]", capabilities.GL_ARB_depth_texture);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_draw_buffers]", capabilities.GL_ARB_draw_buffers);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_draw_buffers_blend]", capabilities.GL_ARB_draw_buffers_blend);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_draw_elements_base_vertex]", capabilities.GL_ARB_draw_elements_base_vertex);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_draw_indirect]", capabilities.GL_ARB_draw_indirect);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_draw_instanced]", capabilities.GL_ARB_draw_instanced);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_explicit_attrib_location]", capabilities.GL_ARB_explicit_attrib_location);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_explicit_uniform_location]", capabilities.GL_ARB_explicit_uniform_location);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_fragment_layer_viewport]", capabilities.GL_ARB_fragment_layer_viewport);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_fragment_program]", capabilities.GL_ARB_fragment_program);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_fragment_shader]", capabilities.GL_ARB_fragment_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_fragment_program_shadow]", capabilities.GL_ARB_fragment_program_shadow);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_framebuffer_object]", capabilities.GL_ARB_framebuffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_framebuffer_sRGB]", capabilities.GL_ARB_framebuffer_sRGB);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_geometry_shader4]", capabilities.GL_ARB_geometry_shader4);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_gpu_shader5]", capabilities.GL_ARB_gpu_shader5);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_half_float_pixel]", capabilities.GL_ARB_half_float_pixel);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_half_float_vertex]", capabilities.GL_ARB_half_float_vertex);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_instanced_arrays]", capabilities.GL_ARB_instanced_arrays);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_map_buffer_alignment]", capabilities.GL_ARB_map_buffer_alignment);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_map_buffer_range]", capabilities.GL_ARB_map_buffer_range);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_multisample]", capabilities.GL_ARB_multisample);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_multitexture]", capabilities.GL_ARB_multitexture);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_occlusion_query2]", capabilities.GL_ARB_occlusion_query2);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_pixel_buffer_object]", capabilities.GL_ARB_pixel_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_seamless_cube_map]", capabilities.GL_ARB_seamless_cube_map);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_shader_objects]", capabilities.GL_ARB_shader_objects);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_shader_stencil_export]", capabilities.GL_ARB_shader_stencil_export);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_shader_texture_lod]", capabilities.GL_ARB_shader_texture_lod);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_shadow]", capabilities.GL_ARB_shadow);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_shadow_ambient]", capabilities.GL_ARB_shadow_ambient);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_stencil_texturing]", capabilities.GL_ARB_stencil_texturing);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_sync]", capabilities.GL_ARB_sync);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_tessellation_shader]", capabilities.GL_ARB_tessellation_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_texture_border_clamp]", capabilities.GL_ARB_texture_border_clamp);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_texture_buffer_object]", capabilities.GL_ARB_texture_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_texture_cube_map]", capabilities.GL_ARB_texture_cube_map);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_texture_cube_map_array]", capabilities.GL_ARB_texture_cube_map_array);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_texture_non_power_of_two]", capabilities.GL_ARB_texture_non_power_of_two);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_uniform_buffer_object]", capabilities.GL_ARB_uniform_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_vertex_blend]", capabilities.GL_ARB_vertex_blend);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_vertex_buffer_object]", capabilities.GL_ARB_vertex_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_vertex_program]", capabilities.GL_ARB_vertex_program);
      playerUsageSnooper.addStatToSnooper("gl_caps[ARB_vertex_shader]", capabilities.GL_ARB_vertex_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_bindable_uniform]", capabilities.GL_EXT_bindable_uniform);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_blend_equation_separate]", capabilities.GL_EXT_blend_equation_separate);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_blend_func_separate]", capabilities.GL_EXT_blend_func_separate);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_blend_minmax]", capabilities.GL_EXT_blend_minmax);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_blend_subtract]", capabilities.GL_EXT_blend_subtract);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_draw_instanced]", capabilities.GL_EXT_draw_instanced);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_multisample]", capabilities.GL_EXT_framebuffer_multisample);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_object]", capabilities.GL_EXT_framebuffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_sRGB]", capabilities.GL_EXT_framebuffer_sRGB);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_geometry_shader4]", capabilities.GL_EXT_geometry_shader4);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_gpu_program_parameters]", capabilities.GL_EXT_gpu_program_parameters);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_gpu_shader4]", capabilities.GL_EXT_gpu_shader4);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_multi_draw_arrays]", capabilities.GL_EXT_multi_draw_arrays);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_packed_depth_stencil]", capabilities.GL_EXT_packed_depth_stencil);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_paletted_texture]", capabilities.GL_EXT_paletted_texture);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_rescale_normal]", capabilities.GL_EXT_rescale_normal);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_separate_shader_objects]", capabilities.GL_EXT_separate_shader_objects);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_shader_image_load_store]", capabilities.GL_EXT_shader_image_load_store);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_shadow_funcs]", capabilities.GL_EXT_shadow_funcs);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_shared_texture_palette]", capabilities.GL_EXT_shared_texture_palette);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_stencil_clear_tag]", capabilities.GL_EXT_stencil_clear_tag);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_stencil_two_side]", capabilities.GL_EXT_stencil_two_side);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_stencil_wrap]", capabilities.GL_EXT_stencil_wrap);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_3d]", capabilities.GL_EXT_texture_3d);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_array]", capabilities.GL_EXT_texture_array);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_buffer_object]", capabilities.GL_EXT_texture_buffer_object);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_integer]", capabilities.GL_EXT_texture_integer);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_lod_bias]", capabilities.GL_EXT_texture_lod_bias);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_texture_sRGB]", capabilities.GL_EXT_texture_sRGB);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_vertex_shader]", capabilities.GL_EXT_vertex_shader);
      playerUsageSnooper.addStatToSnooper("gl_caps[EXT_vertex_weighting]", capabilities.GL_EXT_vertex_weighting);
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
      GL11.glGetError();
      playerUsageSnooper.addStatToSnooper("gl_max_texture_size", getGLMaximumTextureSize());
   }

   public static Minecraft getMinecraft() {
      return theMinecraft;
   }

   public void setDimensionAndSpawnPlayer(int n) {
      this.theWorld.setInitialSpawnLocation();
      this.theWorld.removeAllEntities();
      int n2 = 0;
      String string = null;
      if (this.thePlayer != null) {
         n2 = this.thePlayer.getEntityId();
         this.theWorld.removeEntity(this.thePlayer);
         string = this.thePlayer.getClientBrand();
      }

      this.renderViewEntity = null;
      EntityPlayerSP entityPlayerSP = this.thePlayer;
      this.thePlayer = this.playerController.createPlayer(this.theWorld, this.thePlayer == null ? new StatFileWriter() : this.thePlayer.getStatWriter());
      this.thePlayer.getDataWatcher().updateWatchedObjectsFromList(entityPlayerSP.getDataWatcher().getAllWatched());
      this.thePlayer.dimension = n;
      this.renderViewEntity = this.thePlayer;
      this.thePlayer.preparePlayerToSpawn();
      this.thePlayer.setClientBrand(string);
      this.theWorld.spawnEntityInWorld(this.thePlayer);
      this.playerController.flipPlayer(this.thePlayer);
      this.thePlayer.setMovementInput(new MovementInputFromOptions(this.gameSettings));
      this.thePlayer.setEntityId(n2);
      this.playerController.setPlayerCapabilities(this.thePlayer);
      this.thePlayer.setReducedDebug(entityPlayerSP.hasReducedDebug());
      if (this.currentScreen instanceof GuiGameOver) {
         this.displayGuiScreen(null);
      }
   }

   private void setInitialDisplayMode() throws LWJGLException {
      if (this.fullscreen) {
         Display.setFullscreen(true);
         DisplayMode displayMode = Display.getDisplayMode();
         this.displayWidth = Math.max(1, displayMode.getWidth());
         this.displayHeight = Math.max(1, displayMode.getHeight());
      } else {
         Display.setDisplayMode(new DisplayMode(this.displayWidth, this.displayHeight));
      }
   }

   public FrameTimer getFrameTimer() {
      return this.frameTimer;
   }

   public LanguageManager getLanguageManager() {
      return this.mcLanguageManager;
   }

   private void startTimerHackThread() {
      Thread thread = new Thread("Timer hack thread") {
         public void run() {
            while (Minecraft.this.gameRunning) {
               try {
                  Thread.sleep(2147483647L);
               } catch (InterruptedException interruptedException) {
               }
            }
         }
      };
      thread.setDaemon(true);
      thread.start();
   }

   public Novoline getNovoline() {
      return this.novoline;
   }

   public boolean isJava64bit() {
      return this.jvm64bit;
   }

   public void displayGuiScreen(GuiScreen guiScreen) {
      if (this.currentScreen != null) {
         this.currentScreen.startClosing();
      }

      if (guiScreen == null && this.theWorld == null) {
         guiScreen = new NovolineMainMenu();
      } else if (guiScreen == null && this.thePlayer.getHealth() <= 0.0F) {
         guiScreen = new GuiGameOver();
      }

      this.guiScreen = this.currentScreen;
      this.currentScreen = (GuiScreen)guiScreen;
      if (guiScreen != null) {
         this.setIngameNotInFocus();
         ScaledResolution scaledResolution = new ScaledResolution(this);
         int scaledWidth = scaledResolution.getScaledWidth();
         int scaledHeight = scaledResolution.getScaledHeight();
         ((GuiScreen)guiScreen).setWorldAndResolution(this, scaledWidth, scaledHeight);
         this.skipRenderWorld = false;
      } else {
         this.mcSoundHandler.resumeSounds();
         this.setIngameFocus();
      }
   }

   public void loadWorld(WorldClient worldClient) {
      this.loadWorld(worldClient, "");
   }

   public final boolean isDemo() {
      return this.isDemo;
   }

   public void updateDisplay() {
      this.mcProfiler.startSection("display_update");
      Display.update();
      this.mcProfiler.endSection();
      this.checkWindowResize();
   }

   public void dispatchKeypresses() {
      int n = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() : Keyboard.getEventKey();
      if (n != 0 && !Keyboard.isRepeatEvent()) {
         if (this.currentScreen instanceof GuiControls && ((GuiControls)this.currentScreen).time > Sys.getTime() * 1000L / Sys.getTimerResolution() - 20L) {
            if (n == this.gameSettings.keyBinding2.getKeyCode()) {
               this.iStream.handleBoolean(false);
            }
         } else if (Keyboard.getEventKeyState()) {
            if (n == this.gameSettings.keyBinding3.getKeyCode()) {
               if (this.getIStream().isActive()) {
                  this.getIStream().update8();
               } else if (this.getIStream().isActive7()) {
                  this.displayGuiScreen(new GuiYesNo((flag, n2) -> {
                     if (flag) {
                        this.getIStream().update15();
                     }

                     this.displayGuiScreen(null);
                  }, I18n.format("stream.confirm_start"), "", 0));
               } else if (!this.getIStream().isActive6() || !this.getIStream().isActive9()) {
                  GuiStreamUnavailable.handleGuiScreen(this.currentScreen);
               } else if (this.theWorld != null) {
                  this.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("Not ready to start streaming yet!"));
               }
            } else if (n == this.gameSettings.keyBinding4.getKeyCode() && this.getIStream().isActive()) {
               if (this.getIStream().isActive5()) {
                  this.getIStream().update5();
               } else {
                  this.getIStream().update16();
               }
            }
         } else if (n == this.gameSettings.keyBindSpectatorOutlines.getKeyCode()) {
            if (this.getIStream().isActive()) {
               this.getIStream().update6();
            }
         } else if (n == this.gameSettings.keyBinding2.getKeyCode()) {
            this.iStream.handleBoolean(true);
         } else if (n == this.gameSettings.keyBindSmoothCamera.getKeyCode() && Keyboard.getEventKey() == n) {
            this.toggleFullscreen();
         } else if (n == this.gameSettings.keyBindCommand.getKeyCode() && Keyboard.getEventKey() == n) {
            ScreenShotHelper.handleFile(this.mcDataDir, this.displayWidth, this.displayHeight, this.framebufferMc);
            this.novoline.getNotificationManager().show("Screenshot Taken!", 500, NotificationType.SUCCESS);
         }
      }
   }

   public String getVersion() {
      return this.launchedVersion;
   }

   public static boolean isGuiEnabled() {
      return theMinecraft == null || !theMinecraft.gameSettings.hideGUI;
   }

   private void drawSplashScreen(TextureManager textureManager) {
      ScaledResolution scaledResolution = new ScaledResolution(this);
      int scaleFactor = scaledResolution.getScaleFactor();
      Framebuffer framebuffer = new Framebuffer(scaledResolution.getScaledWidth() * scaleFactor, scaledResolution.getScaledHeight() * scaleFactor, true);
      framebuffer.bindFramebuffer(false);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      InputStream inputStream = null;

      try {
         inputStream = this.mcDefaultResourcePack.getInputStream(locationMojangPng);
         this.mojangLogo = textureManager.getDynamicTextureLocation("logo", new DynamicTexture(ImageIO.read(inputStream)));
         textureManager.bindTexture(this.mojangLogo);
      } catch (IOException ioException) {
         this.getLogger().error("Unable to load logo: " + locationMojangPng, ioException);
      } finally {
         IOUtils.closeQuietly(inputStream);
      }

      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      worldRenderer.pos(0.0, this.displayHeight, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).endVertex();
      worldRenderer.pos(this.displayWidth, this.displayHeight, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).endVertex();
      worldRenderer.pos(this.displayWidth, 0.0, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).endVertex();
      worldRenderer.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).endVertex();
      tessellator.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.draw((scaledResolution.getScaledWidth() - 256) / 2, (scaledResolution.getScaledHeight() - 256) / 2, 0, 0, 256, 256, 255, 255, 255, 255);
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      framebuffer.unbindFramebuffer();
      framebuffer.framebufferRender(scaledResolution.getScaledWidth() * scaleFactor, scaledResolution.getScaledHeight() * scaleFactor);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      this.updateDisplay();
   }

   public void toggleFullscreen() {
      try {
         this.fullscreen = !this.fullscreen;
         StackTraceElement caller = new Throwable().getStackTrace()[1];
         this.getLogger().info("Fullscreen -> {} (from {}.{}, key {} char {})", this.fullscreen, caller.getClassName(), caller.getMethodName(), Keyboard.getEventKey(), (int)Keyboard.getEventCharacter());
         this.gameSettings.fullScreen = this.fullscreen;
         if (this.fullscreen) {
            this.updateDisplayMode();
            this.displayWidth = Display.getDisplayMode().getWidth();
            this.displayHeight = Display.getDisplayMode().getHeight();
         } else {
            Display.setDisplayMode(new DisplayMode(this.tempDisplayWidth, this.tempDisplayHeight));
            this.displayWidth = this.tempDisplayWidth;
            this.displayHeight = this.tempDisplayHeight;
         }

         if (this.displayWidth <= 0) {
            this.displayWidth = 1;
         }

         if (this.displayHeight <= 0) {
            this.displayHeight = 1;
         }

         if (this.currentScreen != null) {
            this.resize(this.displayWidth, this.displayHeight);
         } else {
            this.updateFramebufferSize();
         }

         Display.setFullscreen(this.fullscreen);
         if (!this.fullscreen) {
            Display.setResizable(false);
            Display.setResizable(true);
         }

         Display.setVSyncEnabled(this.gameSettings.enableVsync);
         this.updateDisplay();
      } catch (LWJGLException lwjglException) {
         lwjglException.printStackTrace();
      }
   }

   public void displayInGameMenu() {
      if (this.currentScreen == null) {
         this.displayGuiScreen(new GuiIngameMenu());
         if (this.isSingleplayer() && !this.theIntegratedServer.getPublic()) {
            this.mcSoundHandler.pauseSounds();
         }
      }
   }

   @Override
   public boolean isSnooperEnabled() {
      return this.gameSettings.snooperEnabled;
   }

   public ServerData getCurrentServerData() {
      return this.currentServerData;
   }

   public PropertyMap getProfileProperties() {
      if (this.profileProperties.isEmpty()) {
         GameProfile gameProfile = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
         this.profileProperties.putAll(gameProfile.getProperties());
      }

      return this.profileProperties;
   }

   public static boolean isFancyGraphicsEnabled() {
      return theMinecraft != null && theMinecraft.gameSettings.fancyGraphics;
   }

   private void middleClickMouse() {
      if (this.objectMouseOver != null) {
         boolean creativeMode = this.thePlayer.capabilities.isCreativeMode();
         int n = 0;
         boolean flag = false;
         TileEntity tileEntity = null;
         Object object;
         if (this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = this.objectMouseOver.getBlockPos();
            Block block = this.theWorld.getBlockState(blockPos).getBlock();
            if (block.getMaterial() == Material.air) {
               return;
            }

            object = block.getItem(this.theWorld, blockPos);
            if (object == null) {
               return;
            }

            if (creativeMode && GuiScreen.isCtrlKeyDown()) {
               tileEntity = this.theWorld.getTileEntity(blockPos);
            }

            Block block2 = object instanceof ItemBlock && !block.isFlowerPot() ? Block.getBlockFromItem((Item)object) : block;
            n = block2.getDamageValue(this.theWorld, blockPos);
            flag = ((Item)object).getHasSubtypes();
         } else {
            if (this.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || this.objectMouseOver.entityHit == null || !creativeMode) {
               return;
            }

            if (this.objectMouseOver.entityHit instanceof EntityPainting) {
               object = Items.painting;
            } else if (this.objectMouseOver.entityHit instanceof EntityLeashKnot) {
               object = Items.lead;
            } else if (this.objectMouseOver.entityHit instanceof EntityItemFrame) {
               EntityItemFrame entityItemFrame = (EntityItemFrame)this.objectMouseOver.entityHit;
               ItemStack displayedItem = entityItemFrame.getDisplayedItem();
               if (displayedItem == null) {
                  object = Items.item_frame;
               } else {
                  object = displayedItem.getItem();
                  n = displayedItem.getMetadata();
                  flag = true;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityMinecart) {
               EntityMinecart entityMinecart = (EntityMinecart)this.objectMouseOver.entityHit;
               switch (entityMinecart.getMinecartType()) {
                  case FURNACE:
                     object = Items.furnace_minecart;
                     break;
                  case CHEST:
                     object = Items.chest_minecart;
                     break;
                  case TNT:
                     object = Items.tnt_minecart;
                     break;
                  case HOPPER:
                     object = Items.hopper_minecart;
                     break;
                  case COMMAND_BLOCK:
                     object = Items.command_block_minecart;
                     break;
                  default:
                     object = Items.minecart;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityBoat) {
               object = Items.boat;
            } else if (this.objectMouseOver.entityHit instanceof EntityArmorStand) {
               object = Items.armor_stand;
            } else {
               object = Items.spawn_egg;
               n = EntityList.getEntityID(this.objectMouseOver.entityHit);
               flag = true;
               if (!EntityList.entityEggs.containsKey(n)) {
                  return;
               }
            }
         }

         InventoryPlayer inventoryPlayer = this.thePlayer.inventory;
         if (tileEntity == null) {
            inventoryPlayer.setCurrentItem((Item)object, n, flag, creativeMode);
         } else {
            ItemStack itemStack = this.pickBlockWithNBT((Item)object, n, tileEntity);
            inventoryPlayer.setInventorySlotContents(inventoryPlayer.currentItem, itemStack);
         }

         if (creativeMode) {
            int n2 = this.thePlayer.inventoryContainer.inventorySlots.size() - 9 + inventoryPlayer.currentItem;
            this.playerController.sendSlotPacket(inventoryPlayer.getStackInSlot(inventoryPlayer.currentItem), n2);
         }
      }
   }

   public MusicTicker.MusicType getAmbientMusicType() {
      return this.thePlayer != null
         ? (
            this.thePlayer.worldObj.provider instanceof WorldProviderHell
               ? MusicTicker.MusicType.NETHER
               : (
                  this.thePlayer.worldObj.provider instanceof WorldProviderEnd
                     ? (BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? MusicTicker.MusicType.END_BOSS : MusicTicker.MusicType.END)
                     : (
                        this.thePlayer.capabilities.isCreativeMode() && this.thePlayer.capabilities.isAllowFlying()
                           ? MusicTicker.MusicType.CREATIVE
                           : MusicTicker.MusicType.GAME
                     )
               )
         )
         : MusicTicker.MusicType.MENU;
   }

   public ResourcePackRepository getResourcePackRepository() {
      return this.mcResourcePackRepository;
   }

   public String getText() {
      return String.valueOf(Math.max(1, debugFPS));
   }

   public RenderItem getRenderItem() {
      return this.renderItem;
   }

   public TextureMap getTextureMapBlocks() {
      return this.textureMapBlocks;
   }

   public <V> ListenableFuture<V> addScheduledTask(Callable<V> callable) {
      Validate.notNull(callable);
      if (!this.isCallingFromMinecraftThread()) {
         ListenableFutureTask listenableFutureTask = ListenableFutureTask.create(callable);
         synchronized (this.scheduledTasks) {
            this.scheduledTasks.add(listenableFutureTask);
            return listenableFutureTask;
         }
      } else {
         try {
            return Futures.immediateFuture((V)callable.call());
         } catch (Exception exception) {
            return Futures.immediateFailedCheckedFuture(exception);
         }
      }
   }

   public void freeMemory() {
      try {
         memoryReserve = new byte[0];
         this.renderGlobal.deleteAllDisplayLists();
      } catch (Throwable throwable) {
      }

      try {
         this.loadWorld(null);
      } catch (Throwable throwable2) {
      }
   }

   public void setRenderViewEntity(Entity entity) {
      this.renderViewEntity = entity;
      this.entityRenderer.loadEntityShader(entity);
   }

   public Entity getRenderViewEntity() {
      return this.renderViewEntity;
   }

   public boolean isFramerateLimitBelowMax() {
      return this.getLimitFramerate() < GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
   }

   public static boolean isAmbientOcclusionEnabled() {
      return theMinecraft != null && theMinecraft.gameSettings.ambientOcclusion != 0;
   }

   private void resize(int n, int n2) {
      this.displayWidth = Math.max(1, n);
      this.displayHeight = Math.max(1, n2);
      if (this.currentScreen != null) {
         ScaledResolution scaledResolution = new ScaledResolution(this);
         this.currentScreen.onResize(this, scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
      }

      this.loadingScreen = new LoadingScreenRenderer(this);
      this.updateFramebufferSize();
   }

   public NetHandlerPlayClient getNetHandler() {
      return this.thePlayer != null ? this.thePlayer.sendQueue : null;
   }

   public void setIngameFocus() {
      if (Display.isActive() && !this.inGameHasFocus) {
         this.inGameHasFocus = true;
         this.mouseHelper.grabMouseCursor();
         this.displayGuiScreen(null);
         this.leftClickCounter = 10000;
      }
   }

   public ListenableFuture<Object> scheduleResourcesRefresh() {
      return this.addScheduledTask(this::refreshResources);
   }

   public IResourceManager getResourceManager() {
      return this.mcResourceManager;
   }

   public void setIngameNotInFocus() {
      if (this.inGameHasFocus) {
         KeyBinding.unPressAllKeys();
         this.inGameHasFocus = false;
         this.mouseHelper.ungrabMouseCursor();
      }
   }

   private void registerMetadataSerializers() {
      this.metadataSerializer_.registerMetadataSectionType(new TextureMetadataSectionSerializer(), TextureMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new FontMetadataSectionSerializer(), FontMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new AnimationMetadataSectionSerializer(), AnimationMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new LanguageMetadataSectionSerializer(), LanguageMetadataSection.class);
   }

   public void clickMouse() {
      Scaffold module = Modules.SCAFFOLD.getModule();
      if (!module.isEnabled()) {
         if (this.leftClickCounter <= 0) {
            AttackUtils.swingIfNotEntity(this.objectMouseOver);
            if (this.objectMouseOver == null) {
               this.getLogger().error("Null returned as 'hitResult', this shouldn't happen!");
               if (this.playerController.isNotCreative()) {
                  this.leftClickCounter = 10;
               }
            } else {
               switch (this.objectMouseOver.typeOfHit) {
                  case ENTITY:
                     AttackUtils.attack(this.thePlayer, this.objectMouseOver.entityHit);
                     break;
                  case BLOCK:
                     BlockPos blockPos = this.objectMouseOver.getBlockPos();
                     if (this.theWorld.getBlockState(blockPos).getBlock().getMaterial() != Material.air) {
                        this.playerController.clickBlock(blockPos, this.objectMouseOver.sideHit);
                        break;
                     }
                  case MISS:
                  default:
                     if (this.playerController.isNotCreative()) {
                        this.leftClickCounter = 10;
                     }
               }
            }
         }
      }
   }

   private ItemStack pickBlockWithNBT(Item item, int n, TileEntity tileEntity) {
      ItemStack itemStack = new ItemStack(item, 1, n);
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      tileEntity.writeToNBT(nbtTagCompound);
      if (item == Items.skull && nbtTagCompound.hasKey("Owner")) {
         NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Owner");
         NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
         nbtTagCompound3.setTag("SkullOwner", nbtTagCompound2);
         itemStack.setTagCompound(nbtTagCompound3);
      } else {
         itemStack.setTagInfo("BlockEntityTag", nbtTagCompound);
         NBTTagCompound nbtTagCompound4 = new NBTTagCompound();
         NBTTagList nbtTagList = new NBTTagList();
         nbtTagList.appendTag(new NBTTagString("(+NBT)"));
         nbtTagCompound4.setTag("Lore", nbtTagList);
         itemStack.setTagInfo("display", nbtTagCompound4);
      }

      return itemStack;
   }

   public void checkWindowResize() {
      if (!this.fullscreen && Display.wasResized()) {
         int n = this.displayWidth;
         int n2 = this.displayHeight;
         this.displayWidth = Display.getWidth();
         this.displayHeight = Display.getHeight();
         if (this.displayWidth != n || this.displayHeight != n2) {
            if (this.displayWidth <= 0) {
               this.displayWidth = 1;
            }

            if (this.displayHeight <= 0) {
               this.displayHeight = 1;
            }

            this.resize(this.displayWidth, this.displayHeight);
         }
      }
   }

   public boolean isUnicode() {
      return this.mcLanguageManager.isCurrentLocaleUnicode() || this.gameSettings.forceUnicodeFont;
   }

   public Framebuffer getFramebuffer() {
      return this.framebufferMc;
   }

   public void launchIntegratedServer(String string, String string2, WorldSettings worldSettings) {
      this.loadWorld(null);
      ISaveHandler iSaveHandler = this.saveLoader.getSaveLoader(string, false);
      WorldInfo worldInfo = iSaveHandler.loadWorldInfo();
      if (worldInfo == null && worldSettings != null) {
         worldInfo = new WorldInfo(worldSettings, string);
         iSaveHandler.saveWorldInfo(worldInfo);
      }

      if (worldSettings == null) {
         worldSettings = new WorldSettings(worldInfo);
      }

      try {
         this.theIntegratedServer = new IntegratedServer(this, string, string2, worldSettings);
         this.theIntegratedServer.startServerThread();
         this.integratedServerIsRunning = true;
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Starting integrated server");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Starting integrated server");
         crashReportCategory.addCrashSection("Level ID", string);
         crashReportCategory.addCrashSection("Level Name", string2);
         throw new ReportedException(crashReport);
      }

      this.loadingScreen.displaySavingString(I18n.format("menu.loadingLevel"));

      while (!this.theIntegratedServer.serverIsInRunLoop()) {
         String userMessage = this.theIntegratedServer.getUserMessage();
         if (userMessage != null) {
            this.loadingScreen.displayLoadingString(I18n.format(userMessage));
         } else {
            this.loadingScreen.displayLoadingString("");
         }

         try {
            Thread.sleep(200L);
         } catch (InterruptedException interruptedException) {
         }
      }

      this.displayGuiScreen(null);
      SocketAddress socketAddress = this.theIntegratedServer.getNetworkSystem().addLocalEndpoint();
      NetworkManager networkManager = NetworkManager.provideLocalClient(socketAddress);
      networkManager.setNetHandler(new NetHandlerLoginClient(networkManager, this, null));
      networkManager.sendPacket(new C00Handshake(47, socketAddress.toString(), 0, EnumConnectionState.LOGIN));
      networkManager.sendPacket(new C00PacketLoginStart(this.getSession().getProfile()));
      this.myNetworkManager = networkManager;
   }

   private void updateDisplayMode() throws LWJGLException {
      DisplayMode desktopDisplayMode = Display.getDesktopDisplayMode();
      Display.setDisplayMode(desktopDisplayMode);
      this.displayWidth = desktopDisplayMode.getWidth();
      this.displayHeight = desktopDisplayMode.getHeight();
   }

   public boolean isEnabled() {
      return this.flag2;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public void rightClickMouseLegacy() {
      Scaffold module = Modules.SCAFFOLD.getModule();
      if (!module.isEnabled()) {
         if (!this.playerController.isHittingBlock) {
            FastPlace fastPlace = Modules.FASTPLACE.getModule();
            if (fastPlace.isEnabled()) {
               if (this.theWorld != null) {
                  if (fastPlace.blocksOnly.getValue()) {
                     try {
                        if (this.thePlayer.getHeldItem().getItem() != null) {
                           if (this.thePlayer.getHeldItem().getItem() instanceof ItemBlock) {
                              this.rightClickDelayTimer = fastPlace.placeDelay.getValue();
                           } else {
                              this.rightClickDelayTimer = 4;
                           }
                        } else {
                           this.rightClickDelayTimer = 4;
                        }
                     } catch (NullPointerException nullPointerException) {
                        this.rightClickDelayTimer = 4;
                     }
                  } else {
                     this.rightClickDelayTimer = fastPlace.placeDelay.getValue();
                  }
               } else {
                  this.rightClickDelayTimer = 4;
               }
            } else {
               this.rightClickDelayTimer = 4;
            }

            boolean flag = true;
            ItemStack itemStack = this.thePlayer.inventory.getCurrentItem();
            if (this.objectMouseOver == null) {
               this.getLogger().warn("Null returned as 'hitResult', this shouldn't happen!");
            } else {
               switch (this.objectMouseOver.typeOfHit) {
                  case ENTITY:
                     if (this.playerController.isPlayerRightClickingOnEntity(this.thePlayer, this.objectMouseOver.entityHit, this.objectMouseOver)) {
                        flag = false;
                     } else if (this.playerController.interactWithEntitySendPacket(this.thePlayer, this.objectMouseOver.entityHit)) {
                        flag = false;
                     }
                     break;
                  case BLOCK:
                     BlockPos blockPos = this.objectMouseOver.getBlockPos();
                     if (this.theWorld.getBlockState(blockPos).getBlock().getMaterial() != Material.air) {
                        int n = itemStack != null ? itemStack.stackSize : 0;
                        if (this.playerController
                           .onPlayerRightClick(this.thePlayer, this.theWorld, itemStack, blockPos, this.objectMouseOver.sideHit, this.objectMouseOver.hitVec)) {
                           flag = false;
                           this.thePlayer.swingItem();
                        }

                        if (itemStack == null) {
                           return;
                        }

                        if (itemStack.stackSize == 0) {
                           this.thePlayer.inventory.mainInventory[this.thePlayer.inventory.currentItem] = null;
                        } else if (itemStack.stackSize != n || this.playerController.isInCreativeMode()) {
                           this.entityRenderer.itemRenderer.resetEquippedProgress();
                        }
                     }
               }
            }

            if (flag) {
               ItemStack currentItem = this.thePlayer.inventory.getCurrentItem();
               if (currentItem != null && this.playerController.sendUseItem(this.thePlayer, this.theWorld, currentItem)) {
                  this.entityRenderer.itemRenderer.resetEquippedProgress2();
               }
            }
         }
      }
   }

   public RenderManager getRenderManager() {
      return this.renderManager;
   }

   public MusicTicker getMusicTicker() {
      return this.mcMusicTicker;
   }

   private void showAuth() {
      try {
         this.iStream = new TwitchStream(this, Iterables.getFirst(this.propertyMap.get("twitch_access_token"), null));
      } catch (Throwable throwable) {
         this.iStream = new NullStream(throwable);
         this.getLogger().error("Couldn't initialize twitch stream");
      }
   }

   private void startGame() throws LWJGLException {
      this.gameSettings = new GameSettings(this, this.mcDataDir);
      this.defaultResourcePacks.add(this.mcDefaultResourcePack);
      this.startTimerHackThread();
      if (this.gameSettings.overrideHeight > 0 && this.gameSettings.overrideWidth > 0) {
         this.displayWidth = this.gameSettings.overrideWidth;
         this.displayHeight = this.gameSettings.overrideHeight;
      }

      this.getLogger().info("LWJGL Version: " + Sys.getVersion());
      this.setWindowIcon();
      this.setInitialDisplayMode();
      this.createDisplay();
      OpenGlHelper.initializeTextures();
      this.framebufferMc = new Framebuffer(this.displayWidth, this.displayHeight, true);
      this.framebufferMc.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.registerMetadataSerializers();
      this.mcResourcePackRepository = new ResourcePackRepository(
         this.fileResourcepacks, new File(this.mcDataDir, "server-resource-packs"), this.mcDefaultResourcePack, this.metadataSerializer_, this.gameSettings
      );
      this.mcResourceManager = new SimpleReloadableResourceManager(this.metadataSerializer_);
      this.mcLanguageManager = new LanguageManager(this.metadataSerializer_, this.gameSettings.language);
      this.mcResourceManager.registerReloadListener(this.mcLanguageManager);
      this.refreshResources();
      this.renderEngine = new TextureManager(this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.renderEngine);
      this.drawSplashScreen(this.renderEngine);
      this.showAuth();
      this.skinManager = new SkinManager(this.renderEngine, new File(this.fileAssets, "skins"), this.sessionService);
      this.saveLoader = new AnvilSaveConverter(new File(this.mcDataDir, "saves"));
      this.mcSoundHandler = new SoundHandler(this.mcResourceManager, this.gameSettings);
      this.mcResourceManager.registerReloadListener(this.mcSoundHandler);
      this.mcMusicTicker = new MusicTicker(this);
      this.fontRendererObj = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii.png"), this.renderEngine, false);
      this.standardGalacticFontRenderer = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/crack.png"), this.renderEngine, false);
      if (this.gameSettings.language != null) {
         this.fontRendererObj.setUnicodeFlag(this.isUnicode());
         this.fontRendererObj.setBidiFlag(this.mcLanguageManager.isCurrentLanguageBidirectional());
         this.standardGalacticFontRenderer.setUnicodeFlag(this.isUnicode());
         this.standardGalacticFontRenderer.setBidiFlag(this.mcLanguageManager.isCurrentLanguageBidirectional());
      }

      this.fontRenderer = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii_sga.png"), this.renderEngine, false);
      this.mcResourceManager.registerReloadListener(this.fontRendererObj);
      this.mcResourceManager.registerReloadListener(this.standardGalacticFontRenderer);
      this.mcResourceManager.registerReloadListener(this.fontRenderer);
      this.mcResourceManager.registerReloadListener(new GrassColorReloadListener());
      this.mcResourceManager.registerReloadListener(new FoliageColorReloadListener());
      AchievementList.openInventory.setStatStringFormatter(string -> {
         try {
            return String.format(string, GameSettings.getKeyDisplayString(this.gameSettings.keyBindInventory.getKeyCode()));
         } catch (Exception exception) {
            return "Error: " + exception.getLocalizedMessage();
         }
      });
      this.mouseHelper = new MouseHelper();
      this.checkGLError("Pre startup");
      GlStateManager.enableTexture2D();
      GlStateManager.shadeModel(7425);
      GlStateManager.clearDepth(1.0);
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.cullFace(1029);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      this.checkGLError("Startup");
      this.textureMapBlocks = new TextureMap("textures");
      this.textureMapBlocks.setMipmapLevels(this.gameSettings.mipmapLevels);
      this.renderEngine.loadTickableTexture(TextureMap.locationBlocksTexture, this.textureMapBlocks);
      this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      this.textureMapBlocks.setBlurMipmapDirect(false, this.gameSettings.mipmapLevels > 0);
      this.modelManager = new ModelManager(this.textureMapBlocks);
      this.mcResourceManager.registerReloadListener(this.modelManager);
      this.renderItem = new RenderItem(this.renderEngine, this.modelManager);
      this.renderManager = new RenderManager(this.renderEngine, this.renderItem);
      this.itemRenderer = new ItemRenderer(this);
      this.mcResourceManager.registerReloadListener(this.renderItem);
      this.entityRenderer = new EntityRenderer(this, this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.entityRenderer);
      this.blockRenderDispatcher = new BlockRendererDispatcher(this.modelManager.getBlockModelShapes(), this.gameSettings);
      this.mcResourceManager.registerReloadListener(this.blockRenderDispatcher);
      this.renderGlobal = new RenderGlobal(this);
      this.mcResourceManager.registerReloadListener(this.renderGlobal);
      this.guiAchievement = new GuiAchievement(this);
      GL11.glViewport(0, 0, this.displayWidth, this.displayHeight);
      this.effectRenderer = new EffectRenderer(this.theWorld, this.renderEngine);
      this.checkGLError("Post startup");
      this.ingameGUI = new GuiIngame(this);
      (this.novoline = Novoline.getInstance()).noop2();
      if (this.serverName != null) {
         this.displayGuiScreen(new GuiConnecting(new NovolineMainMenu(), this, this.serverName, this.serverPort));
      } else {
         this.novoline.setLoginScreen(new LoginScreen(this));
         net.skidunion.UserInfo.username = this.session.getUsername();
         wtf.novoline.module.ModuleRegistryHolder.get(wtf.novoline.module.ModuleRegistryHolder.INSTANCE).initializeAfterLogin("");
      }

      this.renderEngine.deleteTexture(this.mojangLogo);
      this.mojangLogo = null;
      this.loadingScreen = new LoadingScreenRenderer(this);
      this.gameSettings.fullScreen = this.fullscreen;

      try {
         Display.setVSyncEnabled(this.gameSettings.enableVsync);
      } catch (OpenGLException openGLException) {
         this.gameSettings.enableVsync = false;
         this.gameSettings.saveOptions();
      }

      this.renderGlobal.makeEntityOutlineShader();
      this.novoline.noop();
   }

   public static int getGLMaximumTextureSize() {
      for (int i = 16384; i > 0; i >>= 1) {
         GL11.glTexImage2D(32868, 0, 6408, i, i, 0, 6408, 5121, (ByteBuffer)null);
         int n = GL11.glGetTexLevelParameteri(32868, 0, 4096);
         if (n != 0) {
            return i;
         }
      }

      return -1;
   }

   public void run() {
      this.gameRunning = true;

      try {
         this.startGame();
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Initializing game");
         crashReport.makeCategory("Initialization");
         this.displayCrashReport(this.addGraphicsAndWorldToCrashReport(crashReport));
         return;
      }

      try {
         while (this.gameRunning) {
            if (this.hasCrashed && this.crashReporter != null) {
               this.displayCrashReport(this.crashReporter);
            } else {
               try {
                  this.runGameLoop();
               } catch (OutOfMemoryError outOfMemoryError) {
                  this.freeMemory();
                  this.displayGuiScreen(new net.minecraft.client.gui.GuiMemoryErrorScreen());
               }
            }
         }
      } catch (net.minecraft.util.MinecraftError minecraftError) {
      } catch (ReportedException reportedException) {
         this.addGraphicsAndWorldToCrashReport(reportedException.getCrashReport());
         this.freeMemory();
         this.getLogger().fatal("Reported exception thrown!", reportedException);
         this.displayCrashReport(reportedException.getCrashReport());
      } catch (Throwable throwable2) {
         CrashReport crashReport2 = this.addGraphicsAndWorldToCrashReport(new CrashReport("Unexpected error", throwable2));
         this.freeMemory();
         this.getLogger().fatal("Unreported exception thrown!", throwable2);
         this.displayCrashReport(crashReport2);
      } finally {
         this.shutdownMinecraftApplet();
      }
   }

   public SkinManager getSkinManager() {
      return this.skinManager;
   }

   public void draw(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10) {
      WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      worldRenderer.pos(n, n2 + n6, 0.0).tex(n3 * 0.00390625F, (n4 + n6) * 0.00390625F).color(n7, n8, n9, n10).endVertex();
      worldRenderer.pos(n + n5, n2 + n6, 0.0).tex((n3 + n5) * 0.00390625F, (n4 + n6) * 0.00390625F).color(n7, n8, n9, n10).endVertex();
      worldRenderer.pos(n + n5, n2, 0.0).tex((n3 + n5) * 0.00390625F, n4 * 0.00390625F).color(n7, n8, n9, n10).endVertex();
      worldRenderer.pos(n, n2, 0.0).tex(n3 * 0.00390625F, n4 * 0.00390625F).color(n7, n8, n9, n10).endVertex();
      Tessellator.getInstance().draw();
   }

   public void displayCrashReport(CrashReport crashReport) {
      File file = new File(getMinecraft().mcDataDir, "crash-reports");
      File file2 = new File(file, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
      Bootstrap.printToSYSOUT(crashReport.getCompleteReport());
      if (!Novoline.getInstance().isNotInitialized() && Modules.XRAY.<Module>getModule().isEnabled()) {
         Modules.XRAY.<Module>getModule().toggle();
      }

      this.novoline.saveDefaultConfig();
      if (crashReport.getFile() != null) {
         Bootstrap.printToSYSOUT("#@!@# Game crashed! Crash report saved to: #@!@# " + crashReport.getFile());
         System.exit(-1);
      } else if (crashReport.saveToFile(file2)) {
         Bootstrap.printToSYSOUT("#@!@# Game crashed! Crash report saved to: #@!@# " + file2.getAbsolutePath());
         System.exit(-1);
      } else {
         Bootstrap.printToSYSOUT("#@?@# Game crashed! Crash report could not be saved. #@?@#");
         System.exit(-2);
      }
   }

   @Override
   public void addServerStatsToSnooper(PlayerUsageSnooper playerUsageSnooper) {
      playerUsageSnooper.addClientStat("fps", debugFPS);
      playerUsageSnooper.addClientStat("vsync_enabled", this.gameSettings.enableVsync);
      playerUsageSnooper.addClientStat("display_frequency", Display.getDisplayMode().getFrequency());
      playerUsageSnooper.addClientStat("display_type", this.fullscreen ? "fullscreen" : "windowed");
      playerUsageSnooper.addClientStat("run_time", (System.currentTimeMillis() - playerUsageSnooper.getMinecraftStartTimeMillis()) / 60L * 1000L);
      playerUsageSnooper.addClientStat("current_action", this.getCurrentAction());
      String string = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
      playerUsageSnooper.addClientStat("endianness", string);
      playerUsageSnooper.addClientStat("resource_packs", this.mcResourcePackRepository.getRepositoryEntries().size());
      int n = 0;

      for (ResourcePackRepository.Entry entry : this.mcResourcePackRepository.getRepositoryEntries()) {
         playerUsageSnooper.addClientStat("resource_pack[" + n++ + "]", entry.getResourcePackName());
      }

      if (this.theIntegratedServer != null && this.theIntegratedServer.getPlayerUsageSnooper() != null) {
         playerUsageSnooper.addClientStat("snooper_partner", this.theIntegratedServer.getPlayerUsageSnooper().getUniqueID());
      }
   }

   private void setWindowIcon() {
      Util.EnumOS osType = Util.getOSType();
      if (osType != Util.EnumOS.OSX) {
         InputStream inputStream = null;
         InputStream inputStream2 = null;

         try {
            inputStream = this.mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_16x16.png"));
            inputStream2 = this.mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_32x32.png"));
            if (inputStream != null && inputStream2 != null) {
               Display.setIcon(new ByteBuffer[]{this.readImageToBuffer(inputStream), this.readImageToBuffer(inputStream2)});
            }
         } catch (IOException ioException) {
            this.getLogger().error("Couldn't set icon", ioException);
         } finally {
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(inputStream2);
         }
      }
   }

   public BlockRendererDispatcher getBlockRendererDispatcher() {
      return this.blockRenderDispatcher;
   }

   public ItemRenderer getItemRenderer() {
      return this.itemRenderer;
   }

   public void shutdown() {
      this.gameSettings.saveOptions();
      this.gameRunning = false;
   }

   public Minecraft(GameConfiguration gameConfiguration) {
      this.textArray = new String[]{
         "Internal Exception: io.netty.handler.codec.DecoderException: Badly compressed packet - size of 61 is below server threshold of 256",
         "Internal Exception: io.netty.handler.codec.DecoderException: java.lang.IndexOutOfBoundsException: readerIndex(906) + length(1) exceeds writerIndex(906): UnpooledHeapByteBuf(ridx: 986, widx: 986, cap: 906/906)",
         "Internal Exception: io.netty.handler.codec.DecoderException: java.io.IOException: Bad packet id 68",
         "Internal Exception: java.io.IOException: An existing connection was forcibly closed by the remote host",
         "java.net.ConnectException: Connection refused: no further information:",
         "Failed to verify username!"
      };
      this.frameTimer = new FrameTimer();
      this.mcProfiler = new Profiler();
      this.enableGLErrorChecking = true;
      this.usageSnooper = new PlayerUsageSnooper("client", this, System.currentTimeMillis());
      this.metadataSerializer_ = new IMetadataSerializer();
      this.defaultResourcePacks = Lists.<IResourcePack>newArrayList();
      this.scheduledTasks = Queues.<FutureTask<?>>newArrayDeque();
      this.initialDebugCrashKeyPressTime = 0L;
      this.mcThread = Thread.currentThread();
      this.timer = new Timer(20.0F);
      this.debug = "";
      this.running = false;
      this.flag = false;
      this.flag4 = false;
      this.renderChunksMany = true;
      this.systemTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.startNanoTime = System.nanoTime();
      this.gameRunning = true;
      this.debugUpdateTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      this.prevFrameTime = -1L;
      this.flag2 = false;
      this.debugCrashKeyPressTime = -1L;
      this.debugProfilerName = "root";
      theMinecraft = this;
      this.mcDataDir = gameConfiguration.folderInfo.mcDataDir;
      this.fileAssets = gameConfiguration.folderInfo.assetsDir;
      this.fileResourcepacks = gameConfiguration.folderInfo.resourcePacksDir;
      this.launchedVersion = gameConfiguration.gameInfo.version;
      this.propertyMap = gameConfiguration.userInfo.userProperties;
      this.profileProperties = gameConfiguration.userInfo.profileProperties;
      this.mcDefaultResourcePack = new DefaultResourcePack(new ResourceIndex(gameConfiguration.folderInfo.assetsDir, gameConfiguration.folderInfo.assetIndex).getResourceMap());
      this.proxy = gameConfiguration.userInfo.proxy == null ? Proxy.NO_PROXY : gameConfiguration.userInfo.proxy;
      this.sessionService = new YggdrasilAuthenticationService(gameConfiguration.userInfo.proxy, UUID.randomUUID().toString()).createMinecraftSessionService();
      this.session = gameConfiguration.userInfo.session;
      this.getLogger().info("Setting user: " + this.session.getUsername());
      this.getLogger().info("(Session ID is " + this.session.getSessionID() + ")");
      this.isDemo = gameConfiguration.gameInfo.isDemo;
      this.displayWidth = gameConfiguration.displayInfo.width > 0 ? gameConfiguration.displayInfo.width : 1;
      this.displayHeight = gameConfiguration.displayInfo.height > 0 ? gameConfiguration.displayInfo.height : 1;
      this.tempDisplayWidth = gameConfiguration.displayInfo.width;
      this.tempDisplayHeight = gameConfiguration.displayInfo.height;
      this.fullscreen = gameConfiguration.displayInfo.fullscreen;
      this.jvm64bit = isJvm64bit();
      this.theIntegratedServer = new IntegratedServer(this);
      if (gameConfiguration.serverInfo.serverName != null) {
         this.serverName = gameConfiguration.serverInfo.serverName;
         this.serverPort = gameConfiguration.serverInfo.serverPort;
      }

      ImageIO.setUseCache(false);
      Bootstrap.register();
   }

   public IntegratedServer getIntegratedServer() {
      return this.theIntegratedServer;
   }

   public static Map<String, String> getSessionInfo() {
      HashMap hashMap = Maps.newHashMap();
      hashMap.put("X-Minecraft-Username", getMinecraft().getSession().getUsername());
      hashMap.put("X-Minecraft-UUID", getMinecraft().getSession().getPlayerID());
      hashMap.put("X-Minecraft-Version", "1.8.8");
      return hashMap;
   }

   public Session getSession() {
      return this.session;
   }

   private void runGameLoop() throws IOException {
      long l = System.nanoTime();
      this.mcProfiler.startSection("root");
      if (Display.isCreated() && Display.isCloseRequested()) {
         this.shutdown();
      }

      if (this.isGamePaused && this.theWorld != null) {
         float f = this.timer.renderPartialTicks;
         if (!Display.getTitle().endsWith("\u0000\n") && !(this.currentScreen instanceof LoginScreen)) {
            this.timer.setAmount(0.1F);
         } else {
            this.timer.updateTimer();
         }

         this.timer.renderPartialTicks = f;
      } else if (!Display.getTitle().endsWith("\u0000\n") && !(this.currentScreen instanceof LoginScreen)) {
         this.timer.setAmount(0.1F);
      } else {
         this.timer.updateTimer();
      }

      this.mcProfiler.startSection("scheduledExecutables");
      synchronized (this.scheduledTasks) {
         while (!this.scheduledTasks.isEmpty()) {
            Util.handleFutureTask((FutureTask)this.scheduledTasks.poll(), this.getLogger());
         }
      }

      this.mcProfiler.endSection();
      long l2 = System.nanoTime();
      this.mcProfiler.startSection("tick");

      for (int i = 0; i < this.timer.elapsedTicks; i++) {
         this.runTick();
      }

      this.mcProfiler.endStartSection("preRenderErrors");
      long l3 = System.nanoTime() - l2;
      this.checkGLError("Pre render");
      this.mcProfiler.endStartSection("sound");
      this.mcSoundHandler.setListener(this.thePlayer, this.timer.renderPartialTicks);
      this.mcProfiler.endSection();
      this.mcProfiler.startSection("render");
      GL11.glPushMatrix();
      GlStateManager.clear(16640);
      this.framebufferMc.bindFramebuffer(true);
      this.mcProfiler.startSection("display");
      GlStateManager.enableTexture2D();
      if (this.thePlayer != null && this.thePlayer.isEntityInsideOpaqueBlock()) {
         this.gameSettings.setNumber(0);
      }

      this.mcProfiler.endSection();
      if (!this.skipRenderWorld) {
         this.mcProfiler.endStartSection("gameRenderer");
         this.entityRenderer.updateCameraAndRender(this.timer.renderPartialTicks, l);
         if (!this.novoline.isNotInitialized()) {
            NotificationManager notificationManager = this.novoline.getNotificationManager();
            HUD module = Modules.HUD.getModule();
            double d = GuiScaleUtil.getInverseScale(true);
            StringValue notificationStyle = module.getNotificationStyle();
            if (notificationStyle.checkText2("Basic")) {
               notificationManager.getNotifications().forEach(Notification::renderWithTimer);
            } else if (notificationStyle.checkText2("OnePlus")) {
               notificationManager.getNotifications().forEach(Notification::updatePosition);
            } else if (notificationStyle.checkText2("Old")) {
               notificationManager.getNotifications().forEach(Notification::render);
            }

            GuiScaleUtil.undoScale(d);
         }

         this.mcProfiler.endSection();
      }

      this.mcProfiler.endSection();
      if (this.gameSettings.showDebugInfo && this.gameSettings.showDebugProfilerChart && !this.gameSettings.hideGUI) {
         if (!this.mcProfiler.profilingEnabled) {
            this.mcProfiler.clearProfiling();
         }

         this.mcProfiler.profilingEnabled = true;
         this.displayDebugInfo(l3);
      } else {
         this.mcProfiler.profilingEnabled = false;
         this.prevFrameTime = System.nanoTime();
      }

      this.guiAchievement.updateAchievementWindow();
      this.framebufferMc.unbindFramebuffer();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.framebufferMc.framebufferRender(this.displayWidth, this.displayHeight);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.entityRenderer.call3DRenderEvent(this.timer.renderPartialTicks);
      GL11.glPopMatrix();
      this.mcProfiler.startSection("root");
      this.updateDisplay();
      Thread.yield();
      this.mcProfiler.startSection("stream");
      this.mcProfiler.startSection("update");
      this.iStream.update();
      this.mcProfiler.endStartSection("submit");
      this.iStream.update11();
      this.mcProfiler.endSection();
      this.mcProfiler.endSection();
      this.checkGLError("Post render");
      this.fpsCounter++;
      this.isGamePaused = false;
      long l4 = System.nanoTime();
      this.frameTimer.addFrame(l4 - this.startNanoTime);
      this.startNanoTime = l4;
      if (Sys.getTime() * 1000L / Sys.getTimerResolution() >= this.debugUpdateTime + 1000L) {
         debugFPS = this.fpsCounter;
         this.debug = String.format(
            "%d fps (%d chunk update%s) T: %s%s%s%s%s",
            debugFPS,
            RenderChunk.renderChunksUpdated,
            RenderChunk.renderChunksUpdated != 1 ? "s" : "",
            this.gameSettings.limitFramerate == GameSettings.Options.FRAMERATE_LIMIT.getValueMax() ? "inf" : this.gameSettings.limitFramerate,
            this.gameSettings.enableVsync ? " vsync" : "",
            this.gameSettings.fancyGraphics ? "" : " fast",
            this.gameSettings.clouds == 0 ? "" : (this.gameSettings.clouds == 1 ? " fast-clouds" : " fancy-clouds"),
            OpenGlHelper.useVbo() ? " vbo" : ""
         );
         RenderChunk.renderChunksUpdated = 0;
         this.debugUpdateTime += 1000L;
         this.fpsCounter = 0;
         this.usageSnooper.addMemoryStatsToSnooper();
         if (!this.usageSnooper.isSnooperRunning()) {
            this.usageSnooper.startSnooper();
         }
      }

      if (this.isFramerateLimitBelowMax()) {
         this.mcProfiler.startSection("fpslimit_wait");
         Display.sync(this.getLimitFramerate());
         this.mcProfiler.endSection();
      }

      this.mcProfiler.endSection();
   }

   public void shutdownMinecraftApplet() {
      try {
         if (Modules.XRAY.<Module>getModule().isEnabled()) {
            Modules.XRAY.<Module>getModule().toggle();
         }

         this.novoline.saveDefaultConfig();
         this.iStream.update12();
         this.getLogger().info("Stopping!");

         try {
            this.loadWorld(null);
         } catch (Throwable throwable) {
         }

         this.mcSoundHandler.unloadSounds();
      } finally {
         Display.destroy();
         if (!this.hasCrashed) {
            System.exit(0);
         }
      }
   }

   public int getLimitFramerate() {
      return this.theWorld == null && this.currentScreen != null ? 240 : this.gameSettings.limitFramerate;
   }

   public void sendClickBlockToController(boolean flag) {
      if (!flag) {
         this.leftClickCounter = 0;
      }

      if (this.thePlayer != null && this.leftClickCounter <= 0 && !this.thePlayer.isUsingItem()) {
         if (flag && this.objectMouseOver != null && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            BlockPos blockPos = this.objectMouseOver.getBlockPos();
            if (this.theWorld.getBlockState(blockPos).getBlock().getMaterial() != Material.air
               && this.playerController.onPlayerDamageBlock(blockPos, this.objectMouseOver.sideHit)) {
               this.effectRenderer.addBlockHitEffects(blockPos, this.objectMouseOver.sideHit);
               this.thePlayer.swingItem();
            }
         } else {
            this.playerController.resetBlockRemoving();
         }
      }
   }

   @Override
   public boolean isCallingFromMinecraftThread() {
      return Thread.currentThread() == this.mcThread;
   }
}
