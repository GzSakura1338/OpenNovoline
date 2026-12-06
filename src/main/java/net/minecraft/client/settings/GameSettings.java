package net.minecraft.client.settings;

import wtf.novoline.Novoline;
import cc.novoline.misc.ParameterizedTypeImpl;
import wtf.novoline.module.Modules;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.optifine.ClearWater;
import net.optifine.CustomColors;
import net.optifine.CustomSky;
import net.optifine.DynamicLights;
import net.optifine.NaturalTextures;
import net.optifine.RandomEntities;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.Shaders;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import wtf.novoline.module.combat.TargetStrafe;
import wtf.novoline.module.visuals.Camera;

public class GameSettings {
   private static final String[] TEXT_ARRAY3 = new String[]{
      "options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"
   };
   private static final String[] TEXT_ARRAY4 = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
   private static final String[] PARTICLES = new String[]{
      "options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"
   };
   private static final String[] TEXT_ARRAY2 = new String[]{
      "options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"
   };
   private static final String[] KEYS_DYNAMIC_LIGHTS = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
   private static final String[] GUISCALES = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
   private static final String[] TEXT_ARRAY = new String[]{
      "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
   };
   private static final String[] TEXT_ARRAY6 = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
   private static final String[] TEXT_ARRAY5 = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
   private static final Logger logger = LogManager.getLogger();
   private static final Gson gson = new Gson();
   private static final ParameterizedType typeListString = new ParameterizedTypeImpl();
   private static final int[] OF_TREES_VALUES = new int[]{0, 1, 4, 2};
   private static final int[] OF_DYNAMIC_LIGHTS = new int[]{3, 1, 2};
   public int ofVignette;
   public boolean ofPotionParticles;
   public KeyBinding keyBindPlayerList;
   public boolean heldItemTooltips;
   public boolean reducedDebugInfo;
   public boolean ofAnimatedTextures;
   public KeyBinding keyBindSneak;
   public boolean debugCamEnable;
   public static final int OFF = 3;
   public float chatWidth;
   public boolean ofAnimatedTerrain;
   public boolean ofAnimatedFire;
   public boolean ofSmoothBiomes;
   public float streamFps;
   public static final int CONSTANT_1 = 1;
   public boolean ofCustomFonts;
   public KeyBinding keyBindFullscreen;
   public float saturation;
   public int mipmapLevels;
   public float ofAoLevel;
   public boolean ofVoidParticles;
   public static final int CONSTANT_2 = 2;
   public boolean showDebugInfo;
   public KeyBinding keyBindRight;
   public float ofCloudsHeight;
   public int streamChatUserFilter;
   public int ofTrees;
   public boolean fboEnable;
   public KeyBinding keyBindChat;
   public boolean ofAnimatedRedstone;
   public float fovSetting;
   public int ofTime;
   private File optionsFile;
   public int streamCompression;
   public int ambientOcclusion;
   public KeyBinding keyBindPickBlock;
   public KeyBinding keyBinding;
   public boolean ofDrippingWaterLava;
   public boolean ofSmoothWorld;
   public boolean anaglyph;
   public KeyBinding keyBindBack;
   public boolean ofStars;
   public boolean ofLagometer;
   public List<String> incompatibleResourcePacks;
   public int particleSetting;
   public float streamBytesPerPixel;
   public boolean fullScreen;
   public boolean ofAnimatedExplosion;
   public boolean ofOcclusionFancy;
   public int ofAutoSaveTicks;
   public int clouds;
   public boolean chatLinks;
   public float streamKbps;
   public boolean chatColours;
   public boolean showInventoryAchievementHint;
   public boolean viewBobbing;
   public KeyBinding keyBindForward;
   public static final int SMART = 4;
   public boolean ofWeather;
   public KeyBinding keyBinding2;
   public KeyBinding ofKeyBindZoom;
   public boolean ofCustomColors;
   public boolean useNativeTransport;
   private File optionsFileOF;
   public KeyBinding keyBindJump;
   public float chatScale;
   public boolean invertMouse;
   public int ofFogType;
   public int streamChatEnabled;
   public KeyBinding[] keyBindsHotbar;
   public boolean showLagometer;
   public float chatHeightUnfocused;
   public int ofClouds;
   public int ofTranslucentBlocks;
   public boolean ofSwampColors;
   public KeyBinding keyBindCommand;
   public boolean hideGUI;
   public int ofAfLevel;
   public KeyBinding keyBindAttack;
   public boolean ofPortalParticles;
   public float gammaSetting;
   public KeyBinding keyBindScreenshot;
   public boolean ofDynamicFov;
   public boolean showDebugProfilerChart;
   public String lastServer;
   public boolean enableVsync;
   public boolean pauseOnLostFocus;
   public boolean ofAnimatedPortal;
   public boolean ofBetterSnow;
   public boolean allowBlockAlternatives;
   public boolean hideServerAddress;
   public float chatHeightFocused;
   public List<String> resourcePacks;
   public int streamMicToggleBehavior;
   private final Map mapSoundLevels;
   public boolean ofCustomSky;
   public int ofAnimatedLava;
   public boolean ofSunMoon;
   public boolean ofProfiler;
   public EnumDifficulty difficulty;
   public KeyBinding keyBindInventory;
   public KeyBinding keyBindSprint;
   public boolean ofSky;
   public boolean ofChunkUpdatesDynamic;
   public static final int CONSTANT_0 = 0;
   public String streamPreferredServer;
   public int ofChunkUpdates;
   public int ofConnectedTextures;
   public boolean ofClearWater;
   public KeyBinding keyBinding3;
   public float mouseSensitivity;
   public float streamGameVolume;
   public int ofAaLevel;
   public boolean ofAnimatedSmoke;
   public boolean ofAnimatedFlame;
   public int ofBetterGrass;
   public float ofFogStart;
   public static final int CONSTANT_22 = 2;
   public int ofDroppedItems;
   public boolean ofSmoothFps;
   public KeyBinding keyBindTogglePerspective;
   public boolean ofRandomEntities;
   public boolean ofNaturalTextures;
   public boolean chatLinksPrompt;
   public float streamMicVolume;
   public boolean advancedItemTooltips;
   public int ofMipmapType;
   public boolean ofFireworkParticles;
   public boolean ofShowFps;
   public boolean streamSendMetadata;
   public boolean ofShowCapes;
   public static final int CONSTANT_02 = 0;
   private int intValue4;
   public boolean entityShadows;
   public int overrideHeight;
   private final Set setModelParts = Sets.<EnumPlayerModelParts>newHashSet(EnumPlayerModelParts.values());
   public String language;
   public static final int CONSTANT_12 = 1;
   public int overrideWidth;
   public boolean ofLazyChunkLoading;
   public boolean smoothCamera;
   public boolean ofCustomItems;
   public KeyBinding keyBindSpectatorOutlines;
   public KeyBinding keyBinding4;
   public KeyBinding keyBindSwapItem;
   public boolean ofWaterParticles;
   public boolean fancyGraphics;
   public boolean useVbo;
   public int ofAnimatedWater;
   public boolean ofRainSplash;
   public KeyBinding keyBindLeft;
   public int limitFramerate;
   public boolean touchscreen;
   public KeyBinding[] keyBindings;
   public int guiScale;
   public boolean snooperEnabled;
   public KeyBinding keyBindUseItem;
   public boolean ofFastMath;
   public EntityPlayer.EnumChatVisibility chatVisibility;
   public int ofDynamicLights;
   public int renderDistanceChunks;
   public float chatOpacity;
   public Minecraft mc;
   public KeyBinding keyBindSmoothCamera;
   public String ofFullscreenMode;
   public boolean forceUnicodeFont;
   public int ofRain;

   public GameSettings(Minecraft mc, File file) {
      this.mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
      this.mouseSensitivity = 0.5F;
      this.renderDistanceChunks = -1;
      this.viewBobbing = true;
      this.fboEnable = true;
      this.limitFramerate = 120;
      this.clouds = 2;
      this.fancyGraphics = true;
      this.ambientOcclusion = 2;
      this.resourcePacks = Lists.<String>newArrayList();
      this.incompatibleResourcePacks = Lists.<String>newArrayList();
      this.chatVisibility = EntityPlayer.EnumChatVisibility.FULL;
      this.chatColours = true;
      this.chatLinks = true;
      this.chatLinksPrompt = true;
      this.chatOpacity = 1.0F;
      this.snooperEnabled = true;
      this.enableVsync = true;
      this.useVbo = false;
      this.allowBlockAlternatives = true;
      this.reducedDebugInfo = false;
      this.pauseOnLostFocus = true;
      this.heldItemTooltips = true;
      this.chatScale = 1.0F;
      this.chatWidth = 1.0F;
      this.chatHeightUnfocused = 0.44366196F;
      this.chatHeightFocused = 1.0F;
      this.showInventoryAchievementHint = true;
      this.mipmapLevels = 4;
      this.streamBytesPerPixel = 0.5F;
      this.streamMicVolume = 1.0F;
      this.streamGameVolume = 1.0F;
      this.streamKbps = 0.5412844F;
      this.streamFps = 0.31690142F;
      this.streamCompression = 1;
      this.streamSendMetadata = true;
      this.streamPreferredServer = "";
      this.streamChatEnabled = 0;
      this.streamChatUserFilter = 0;
      this.streamMicToggleBehavior = 0;
      this.useNativeTransport = true;
      this.entityShadows = true;
      this.keyBindForward = new KeyBinding("key.forward", 17, "key.categories.movement");
      this.keyBindLeft = new KeyBinding("key.left", 30, "key.categories.movement");
      this.keyBindBack = new KeyBinding("key.back", 31, "key.categories.movement");
      this.keyBindRight = new KeyBinding("key.right", 32, "key.categories.movement");
      this.keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
      this.keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
      this.keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.movement");
      this.keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
      this.keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
      this.keyBindSwapItem = new KeyBinding("key.drop", 16, "key.categories.gameplay");
      this.keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
      this.keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
      this.keyBinding = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
      this.keyBindChat = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
      this.keyBindPlayerList = new KeyBinding("key.command", 53, "key.categories.multiplayer");
      this.keyBindCommand = new KeyBinding("key.screenshot", 60, "key.categories.misc");
      this.keyBindScreenshot = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
      this.keyBindTogglePerspective = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
      this.keyBindSmoothCamera = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
      this.keyBindFullscreen = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
      this.keyBinding3 = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
      this.keyBinding4 = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
      this.keyBindSpectatorOutlines = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
      this.keyBinding2 = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
      this.keyBindsHotbar = new KeyBinding[]{
         new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"),
         new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"),
         new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"),
         new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"),
         new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"),
         new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"),
         new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"),
         new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"),
         new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")
      };
      this.ofFogType = 1;
      this.ofFogStart = 0.8F;
      this.ofMipmapType = 0;
      this.ofOcclusionFancy = false;
      this.ofSmoothFps = false;
      this.ofSmoothWorld = Config.isSingleProcessor();
      this.ofLazyChunkLoading = Config.isSingleProcessor();
      this.ofAoLevel = 1.0F;
      this.ofAaLevel = 0;
      this.ofAfLevel = 1;
      this.ofClouds = 0;
      this.ofCloudsHeight = 0.0F;
      this.ofTrees = 0;
      this.ofRain = 0;
      this.ofDroppedItems = 0;
      this.ofBetterGrass = 3;
      this.ofAutoSaveTicks = 4000;
      this.ofLagometer = false;
      this.ofProfiler = false;
      this.ofShowFps = false;
      this.ofWeather = true;
      this.ofSky = true;
      this.ofStars = true;
      this.ofSunMoon = true;
      this.ofVignette = 0;
      this.ofChunkUpdates = 1;
      this.ofChunkUpdatesDynamic = false;
      this.ofTime = 0;
      this.ofClearWater = false;
      this.ofBetterSnow = false;
      this.ofFullscreenMode = "Default";
      this.ofSwampColors = true;
      this.ofRandomEntities = true;
      this.ofSmoothBiomes = true;
      this.ofCustomFonts = true;
      this.ofCustomColors = true;
      this.ofCustomSky = true;
      this.ofShowCapes = true;
      this.ofConnectedTextures = 2;
      this.ofCustomItems = true;
      this.ofNaturalTextures = false;
      this.ofFastMath = false;
      this.ofTranslucentBlocks = 0;
      this.ofDynamicFov = true;
      this.ofDynamicLights = 3;
      this.ofAnimatedWater = 0;
      this.ofAnimatedLava = 0;
      this.ofAnimatedFire = true;
      this.ofAnimatedPortal = true;
      this.ofAnimatedRedstone = true;
      this.ofAnimatedExplosion = true;
      this.ofAnimatedFlame = true;
      this.ofAnimatedSmoke = true;
      this.ofVoidParticles = true;
      this.ofWaterParticles = true;
      this.ofRainSplash = true;
      this.ofPortalParticles = true;
      this.ofPotionParticles = true;
      this.ofFireworkParticles = true;
      this.ofDrippingWaterLava = true;
      this.ofAnimatedTerrain = true;
      this.ofAnimatedTextures = true;
      this.keyBindings = ArrayUtils.addAll(
         new KeyBinding[]{
            this.keyBindAttack,
            this.keyBindUseItem,
            this.keyBindForward,
            this.keyBindLeft,
            this.keyBindBack,
            this.keyBindRight,
            this.keyBindJump,
            this.keyBindSneak,
            this.keyBindSprint,
            this.keyBindSwapItem,
            this.keyBindInventory,
            this.keyBinding,
            this.keyBindChat,
            this.keyBindPickBlock,
            this.keyBindPlayerList,
            this.keyBindCommand,
            this.keyBindScreenshot,
            this.keyBindTogglePerspective,
            this.keyBinding3,
            this.keyBinding4,
            this.keyBindSpectatorOutlines,
            this.keyBinding2,
            this.keyBindSmoothCamera,
            this.keyBindFullscreen
         },
         this.keyBindsHotbar
      );
      this.difficulty = EnumDifficulty.NORMAL;
      this.lastServer = "";
      this.fovSetting = 70.0F;
      this.language = "en_US";
      this.forceUnicodeFont = false;
      this.mc = mc;
      this.optionsFile = new File(file, "options.txt");
      this.optionsFileOF = new File(file, "optionsof.txt");
      this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      this.ofKeyBindZoom = new KeyBinding("of.key.zoom", 46, "key.categories.misc");
      this.keyBindings = ArrayUtils.add(this.keyBindings, this.ofKeyBindZoom);
      GameSettings.Options.RENDER_DISTANCE.setValueMax(32.0F);
      this.renderDistanceChunks = 8;
      this.loadOptions();
      Config.initGameSettings(this);
   }

   private void setOptifineOptionFloatValue(GameSettings.Options options, float f) {
      if (options == GameSettings.Options.CLOUD_HEIGHT) {
         this.ofCloudsHeight = f;
         this.mc.renderGlobal.resetClouds();
      }

      if (options == GameSettings.Options.AO_LEVEL) {
         this.ofAoLevel = f;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.AA_LEVEL) {
         int n = (int)f;
         if (n > 0 && Shaders.shaderPackLoaded) {
            Config.showGuiMessage(I18n.format("of.message.aa.shaders1"), I18n.format("of.message.aa.shaders2"));
            return;
         }

         int[] nArray = new int[]{0, 2, 4, 6, 8, 12, 16};
         this.ofAaLevel = 0;

         for (int n2 : nArray) {
            if (n >= n2) {
               this.ofAaLevel = n2;
            }
         }

         this.ofAaLevel = Config.limit(this.ofAaLevel, 0, 16);
      }

      if (options == GameSettings.Options.AF_LEVEL) {
         int n3 = (int)f;
         if (n3 > 1 && Shaders.shaderPackLoaded) {
            Config.showGuiMessage(I18n.format("of.message.af.shaders1"), I18n.format("of.message.af.shaders2"));
            return;
         }

         this.ofAfLevel = 1;

         while (this.ofAfLevel * 2 <= n3) {
            this.ofAfLevel *= 2;
         }

         this.ofAfLevel = Config.limit(this.ofAfLevel, 1, 16);
         this.mc.refreshResources();
      }

      if (options == GameSettings.Options.MIPMAP_TYPE) {
         int n4 = (int)f;
         this.ofMipmapType = Config.limit(n4, 0, 3);
         this.mc.refreshResources();
      }
   }

   public void setSoundLevel(SoundCategory soundCategory, float f) {
      this.mc.getSoundHandler().setSoundLevel(soundCategory, f);
      this.mapSoundLevels.put(soundCategory, f);
   }

   private static int cycleValue(int n, int[] nArray) {
      int n2 = indexOfValue(n, nArray);
      if (n2 < 0) {
         return nArray[0];
      } else {
         if (++n2 >= nArray.length) {
            n2 = 0;
         }

         return nArray[n2];
      }
   }

   public boolean isUsingNativeTransport() {
      return this.useNativeTransport;
   }

   private static int clampToAllowedValues(int n, int[] nArray) {
      int n2 = indexOfValue(n, nArray);
      return n2 < 0 ? nArray[0] : n;
   }

   private static String getTranslation(String[] stringArray, int n) {
      if (n < 0 || n >= stringArray.length) {
         n = 0;
      }

      return I18n.format(stringArray[n]);
   }

   public GameSettings() {
      this.mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
      this.mouseSensitivity = 0.5F;
      this.renderDistanceChunks = -1;
      this.viewBobbing = true;
      this.fboEnable = true;
      this.limitFramerate = 120;
      this.clouds = 2;
      this.fancyGraphics = true;
      this.ambientOcclusion = 2;
      this.resourcePacks = Lists.<String>newArrayList();
      this.incompatibleResourcePacks = Lists.<String>newArrayList();
      this.chatVisibility = EntityPlayer.EnumChatVisibility.FULL;
      this.chatColours = true;
      this.chatLinks = true;
      this.chatLinksPrompt = true;
      this.chatOpacity = 1.0F;
      this.snooperEnabled = true;
      this.enableVsync = true;
      this.useVbo = false;
      this.allowBlockAlternatives = true;
      this.reducedDebugInfo = false;
      this.pauseOnLostFocus = true;
      this.heldItemTooltips = true;
      this.chatScale = 1.0F;
      this.chatWidth = 1.0F;
      this.chatHeightUnfocused = 0.44366196F;
      this.chatHeightFocused = 1.0F;
      this.showInventoryAchievementHint = true;
      this.mipmapLevels = 4;
      this.streamBytesPerPixel = 0.5F;
      this.streamMicVolume = 1.0F;
      this.streamGameVolume = 1.0F;
      this.streamKbps = 0.5412844F;
      this.streamFps = 0.31690142F;
      this.streamCompression = 1;
      this.streamSendMetadata = true;
      this.streamPreferredServer = "";
      this.streamChatEnabled = 0;
      this.streamChatUserFilter = 0;
      this.streamMicToggleBehavior = 0;
      this.useNativeTransport = true;
      this.entityShadows = true;
      this.keyBindForward = new KeyBinding("key.forward", 17, "key.categories.movement");
      this.keyBindLeft = new KeyBinding("key.left", 30, "key.categories.movement");
      this.keyBindBack = new KeyBinding("key.back", 31, "key.categories.movement");
      this.keyBindRight = new KeyBinding("key.right", 32, "key.categories.movement");
      this.keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
      this.keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
      this.keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.movement");
      this.keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
      this.keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
      this.keyBindSwapItem = new KeyBinding("key.drop", 16, "key.categories.gameplay");
      this.keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
      this.keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
      this.keyBinding = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
      this.keyBindChat = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
      this.keyBindPlayerList = new KeyBinding("key.command", 53, "key.categories.multiplayer");
      this.keyBindCommand = new KeyBinding("key.screenshot", 60, "key.categories.misc");
      this.keyBindScreenshot = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
      this.keyBindTogglePerspective = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
      this.keyBindSmoothCamera = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
      this.keyBindFullscreen = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
      this.keyBinding3 = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
      this.keyBinding4 = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
      this.keyBindSpectatorOutlines = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
      this.keyBinding2 = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
      this.keyBindsHotbar = new KeyBinding[]{
         new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"),
         new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"),
         new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"),
         new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"),
         new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"),
         new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"),
         new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"),
         new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"),
         new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")
      };
      this.ofFogType = 1;
      this.ofFogStart = 0.8F;
      this.ofMipmapType = 0;
      this.ofOcclusionFancy = false;
      this.ofSmoothFps = false;
      this.ofSmoothWorld = Config.isSingleProcessor();
      this.ofLazyChunkLoading = Config.isSingleProcessor();
      this.ofAoLevel = 1.0F;
      this.ofAaLevel = 0;
      this.ofAfLevel = 1;
      this.ofClouds = 0;
      this.ofCloudsHeight = 0.0F;
      this.ofTrees = 0;
      this.ofRain = 0;
      this.ofDroppedItems = 0;
      this.ofBetterGrass = 3;
      this.ofAutoSaveTicks = 4000;
      this.ofLagometer = false;
      this.ofProfiler = false;
      this.ofShowFps = false;
      this.ofWeather = true;
      this.ofSky = true;
      this.ofStars = true;
      this.ofSunMoon = true;
      this.ofVignette = 0;
      this.ofChunkUpdates = 1;
      this.ofChunkUpdatesDynamic = false;
      this.ofTime = 0;
      this.ofClearWater = false;
      this.ofBetterSnow = false;
      this.ofFullscreenMode = "Default";
      this.ofSwampColors = true;
      this.ofRandomEntities = true;
      this.ofSmoothBiomes = true;
      this.ofCustomFonts = true;
      this.ofCustomColors = true;
      this.ofCustomSky = true;
      this.ofShowCapes = true;
      this.ofConnectedTextures = 2;
      this.ofCustomItems = true;
      this.ofNaturalTextures = false;
      this.ofFastMath = false;
      this.ofTranslucentBlocks = 0;
      this.ofDynamicFov = true;
      this.ofDynamicLights = 3;
      this.ofAnimatedWater = 0;
      this.ofAnimatedLava = 0;
      this.ofAnimatedFire = true;
      this.ofAnimatedPortal = true;
      this.ofAnimatedRedstone = true;
      this.ofAnimatedExplosion = true;
      this.ofAnimatedFlame = true;
      this.ofAnimatedSmoke = true;
      this.ofVoidParticles = true;
      this.ofWaterParticles = true;
      this.ofRainSplash = true;
      this.ofPortalParticles = true;
      this.ofPotionParticles = true;
      this.ofFireworkParticles = true;
      this.ofDrippingWaterLava = true;
      this.ofAnimatedTerrain = true;
      this.ofAnimatedTextures = true;
      this.keyBindings = ArrayUtils.addAll(
         new KeyBinding[]{
            this.keyBindAttack,
            this.keyBindUseItem,
            this.keyBindForward,
            this.keyBindLeft,
            this.keyBindBack,
            this.keyBindRight,
            this.keyBindJump,
            this.keyBindSneak,
            this.keyBindSprint,
            this.keyBindSwapItem,
            this.keyBindInventory,
            this.keyBinding,
            this.keyBindChat,
            this.keyBindPickBlock,
            this.keyBindPlayerList,
            this.keyBindCommand,
            this.keyBindScreenshot,
            this.keyBindTogglePerspective,
            this.keyBinding3,
            this.keyBinding4,
            this.keyBindSpectatorOutlines,
            this.keyBinding2,
            this.keyBindSmoothCamera,
            this.keyBindFullscreen
         },
         this.keyBindsHotbar
      );
      this.difficulty = EnumDifficulty.NORMAL;
      this.lastServer = "";
      this.fovSetting = 70.0F;
      this.language = "en_US";
      this.forceUnicodeFont = false;
   }

   public void saveOptions() {
      if (Reflector.reflectorClass14.isActive()) {
         Object object = Reflector.createObject2(Reflector.reflectorMethod7);
         if (object != null && Reflector.checkObject(object, Reflector.reflectorMethod)) {
            return;
         }
      }

      try {
         PrintWriter printWriter = new PrintWriter(new FileWriter(this.optionsFile));
         printWriter.println("invertYMouse:" + this.invertMouse);
         printWriter.println("mouseSensitivity:" + this.mouseSensitivity);
         printWriter.println("fov:" + (this.fovSetting - 70.0F) / 40.0F);
         printWriter.println("gamma:" + this.gammaSetting);
         printWriter.println("saturation:" + this.saturation);
         printWriter.println("renderDistance:" + this.renderDistanceChunks);
         printWriter.println("guiScale:" + this.guiScale);
         printWriter.println("particles:" + this.particleSetting);
         printWriter.println("bobView:" + this.viewBobbing);
         printWriter.println("anaglyph3d:" + this.anaglyph);
         printWriter.println("maxFps:" + this.limitFramerate);
         printWriter.println("fboEnable:" + this.fboEnable);
         printWriter.println("difficulty:" + this.difficulty.getDifficultyId());
         printWriter.println("fancyGraphics:" + this.fancyGraphics);
         printWriter.println("ao:" + this.ambientOcclusion);
         switch (this.clouds) {
            case 0:
               printWriter.println("renderClouds:false");
               break;
            case 1:
               printWriter.println("renderClouds:fast");
               break;
            case 2:
               printWriter.println("renderClouds:true");
         }

         printWriter.println("resourcePacks:" + gson.toJson(this.resourcePacks));
         printWriter.println("incompatibleResourcePacks:" + gson.toJson(this.incompatibleResourcePacks));
         printWriter.println("lastServer:" + this.lastServer);
         printWriter.println("lang:" + this.language);
         printWriter.println("chatVisibility:" + this.chatVisibility.getChatVisibility());
         printWriter.println("chatColors:" + this.chatColours);
         printWriter.println("chatLinks:" + this.chatLinks);
         printWriter.println("chatLinksPrompt:" + this.chatLinksPrompt);
         printWriter.println("chatOpacity:" + this.chatOpacity);
         printWriter.println("snooperEnabled:" + this.snooperEnabled);
         printWriter.println("fullscreen:" + this.fullScreen);
         printWriter.println("enableVsync:" + this.enableVsync);
         printWriter.println("useVbo:" + this.useVbo);
         printWriter.println("hideServerAddress:" + this.hideServerAddress);
         printWriter.println("advancedItemTooltips:" + this.advancedItemTooltips);
         printWriter.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
         printWriter.println("touchscreen:" + this.touchscreen);
         printWriter.println("overrideWidth:" + this.overrideWidth);
         printWriter.println("overrideHeight:" + this.overrideHeight);
         printWriter.println("heldItemTooltips:" + this.heldItemTooltips);
         printWriter.println("chatHeightFocused:" + this.chatHeightFocused);
         printWriter.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
         printWriter.println("chatScale:" + this.chatScale);
         printWriter.println("chatWidth:" + this.chatWidth);
         printWriter.println("showInventoryAchievementHint:" + this.showInventoryAchievementHint);
         printWriter.println("mipmapLevels:" + this.mipmapLevels);
         printWriter.println("streamBytesPerPixel:" + this.streamBytesPerPixel);
         printWriter.println("streamMicVolume:" + this.streamMicVolume);
         printWriter.println("streamSystemVolume:" + this.streamGameVolume);
         printWriter.println("streamKbps:" + this.streamKbps);
         printWriter.println("streamFps:" + this.streamFps);
         printWriter.println("streamCompression:" + this.streamCompression);
         printWriter.println("streamSendMetadata:" + this.streamSendMetadata);
         printWriter.println("streamPreferredServer:" + this.streamPreferredServer);
         printWriter.println("streamChatEnabled:" + this.streamChatEnabled);
         printWriter.println("streamChatUserFilter:" + this.streamChatUserFilter);
         printWriter.println("streamMicToggleBehavior:" + this.streamMicToggleBehavior);
         printWriter.println("forceUnicodeFont:" + this.forceUnicodeFont);
         printWriter.println("allowBlockAlternatives:" + this.allowBlockAlternatives);
         printWriter.println("reducedDebugInfo:" + this.reducedDebugInfo);
         printWriter.println("useNativeTransport:" + this.useNativeTransport);
         printWriter.println("entityShadows:" + this.entityShadows);

         for (KeyBinding keyBinding : this.keyBindings) {
            printWriter.println("key_" + keyBinding.getKeyDescription() + ":" + keyBinding.getKeyCode());
         }

         for (SoundCategory soundCategory : SoundCategory.values()) {
            printWriter.println("soundCategory_" + soundCategory.getCategoryName() + ":" + this.getSoundLevel(soundCategory));
         }

         for (EnumPlayerModelParts enumPlayerModelParts : EnumPlayerModelParts.values()) {
            printWriter.println("modelPart_" + enumPlayerModelParts.getPartName() + ":" + this.setModelParts.contains(enumPlayerModelParts));
         }

         printWriter.close();
      } catch (Exception exception) {
         logger.error("Failed to save options", exception);
      }

      this.saveOfOptions();
      this.sendSettingsToServer();
   }

   private void updateWaterOpacity() {
      if (this.mc.isIntegratedServerRunning() && this.mc.getIntegratedServer() != null) {
         Config.waterOpacityChanged = true;
      }

      ClearWater.updateWaterOpacity(this, this.mc.theWorld);
   }

   public void setOptionFloatValue(GameSettings.Options options, float f) {
      this.setOptifineOptionFloatValue(options, f);
      if (options == GameSettings.Options.SENSITIVITY) {
         this.mouseSensitivity = f;
      }

      if (options == GameSettings.Options.FOV) {
         this.fovSetting = f;
      }

      if (options == GameSettings.Options.GAMMA) {
         this.gammaSetting = f;
      }

      if (options == GameSettings.Options.FRAMERATE_LIMIT) {
         this.limitFramerate = (int)f;
         this.enableVsync = false;
         if (this.limitFramerate <= 0) {
            this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
            this.enableVsync = true;
         }

         this.updateVSync();
      }

      if (options == GameSettings.Options.CHAT_OPACITY) {
         this.chatOpacity = f;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (options == GameSettings.Options.CHAT_HEIGHT_FOCUSED) {
         this.chatHeightFocused = f;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (options == GameSettings.Options.CHAT_HEIGHT_UNFOCUSED) {
         this.chatHeightUnfocused = f;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (options == GameSettings.Options.CHAT_WIDTH) {
         this.chatWidth = f;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (options == GameSettings.Options.CHAT_SCALE) {
         this.chatScale = f;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (options == GameSettings.Options.MIPMAP_LEVELS) {
         int n = this.mipmapLevels;
         this.mipmapLevels = (int)f;
         if (n != f) {
            this.mc.getTextureMapBlocks().setMipmapLevels(this.mipmapLevels);
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.mc.getTextureMapBlocks().setBlurMipmapDirect(false, this.mipmapLevels > 0);
            this.mc.scheduleResourcesRefresh();
         }
      }

      if (options == GameSettings.Options.BLOCK_ALTERNATIVES) {
         this.allowBlockAlternatives = !this.allowBlockAlternatives;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.RENDER_DISTANCE) {
         this.renderDistanceChunks = (int)f;
         this.mc.renderGlobal.setDisplayListEntitiesDirty();
      }

      if (options == GameSettings.Options.STREAM_BYTES_PER_PIXEL) {
         this.streamBytesPerPixel = f;
      }

      if (options == GameSettings.Options.STREAM_VOLUME_MIC) {
         this.streamMicVolume = f;
         this.mc.getIStream().update3();
      }

      if (options == GameSettings.Options.STREAM_VOLUME_SYSTEM) {
         this.streamGameVolume = f;
         this.mc.getIStream().update3();
      }

      if (options == GameSettings.Options.STREAM_KBPS) {
         this.streamKbps = f;
      }

      if (options == GameSettings.Options.STREAM_FPS) {
         this.streamFps = f;
      }
   }

   private static int indexOfValue(int n, int[] nArray) {
      for (int i = 0; i < nArray.length; i++) {
         if (nArray[i] == n) {
            return i;
         }
      }

      return -1;
   }

   public void saveOfOptions() {
      try {
         PrintWriter printWriter = new PrintWriter(new FileWriter(this.optionsFileOF));
         printWriter.println("ofRenderDistanceChunks:" + this.renderDistanceChunks);
         printWriter.println("ofFogType:" + this.ofFogType);
         printWriter.println("ofFogStart:" + this.ofFogStart);
         printWriter.println("ofMipmapType:" + this.ofMipmapType);
         printWriter.println("ofOcclusionFancy:" + this.ofOcclusionFancy);
         printWriter.println("ofSmoothFps:" + this.ofSmoothFps);
         printWriter.println("ofSmoothWorld:" + this.ofSmoothWorld);
         printWriter.println("ofAoLevel:" + this.ofAoLevel);
         printWriter.println("ofClouds:" + this.ofClouds);
         printWriter.println("ofCloudsHeight:" + this.ofCloudsHeight);
         printWriter.println("ofTrees:" + this.ofTrees);
         printWriter.println("ofDroppedItems:" + this.ofDroppedItems);
         printWriter.println("ofRain:" + this.ofRain);
         printWriter.println("ofAnimatedWater:" + this.ofAnimatedWater);
         printWriter.println("ofAnimatedLava:" + this.ofAnimatedLava);
         printWriter.println("ofAnimatedFire:" + this.ofAnimatedFire);
         printWriter.println("ofAnimatedPortal:" + this.ofAnimatedPortal);
         printWriter.println("ofAnimatedRedstone:" + this.ofAnimatedRedstone);
         printWriter.println("ofAnimatedExplosion:" + this.ofAnimatedExplosion);
         printWriter.println("ofAnimatedFlame:" + this.ofAnimatedFlame);
         printWriter.println("ofAnimatedSmoke:" + this.ofAnimatedSmoke);
         printWriter.println("ofVoidParticles:" + this.ofVoidParticles);
         printWriter.println("ofWaterParticles:" + this.ofWaterParticles);
         printWriter.println("ofPortalParticles:" + this.ofPortalParticles);
         printWriter.println("ofPotionParticles:" + this.ofPotionParticles);
         printWriter.println("ofFireworkParticles:" + this.ofFireworkParticles);
         printWriter.println("ofDrippingWaterLava:" + this.ofDrippingWaterLava);
         printWriter.println("ofAnimatedTerrain:" + this.ofAnimatedTerrain);
         printWriter.println("ofAnimatedTextures:" + this.ofAnimatedTextures);
         printWriter.println("ofRainSplash:" + this.ofRainSplash);
         printWriter.println("ofLagometer:" + this.ofLagometer);
         printWriter.println("ofShowFps:" + this.ofShowFps);
         printWriter.println("ofAutoSaveTicks:" + this.ofAutoSaveTicks);
         printWriter.println("ofBetterGrass:" + this.ofBetterGrass);
         printWriter.println("ofConnectedTextures:" + this.ofConnectedTextures);
         printWriter.println("ofWeather:" + this.ofWeather);
         printWriter.println("ofSky:" + this.ofSky);
         printWriter.println("ofStars:" + this.ofStars);
         printWriter.println("ofSunMoon:" + this.ofSunMoon);
         printWriter.println("ofVignette:" + this.ofVignette);
         printWriter.println("ofChunkUpdates:" + this.ofChunkUpdates);
         printWriter.println("ofChunkUpdatesDynamic:" + this.ofChunkUpdatesDynamic);
         printWriter.println("ofTime:" + this.ofTime);
         printWriter.println("ofClearWater:" + this.ofClearWater);
         printWriter.println("ofAaLevel:" + this.ofAaLevel);
         printWriter.println("ofAfLevel:" + this.ofAfLevel);
         printWriter.println("ofProfiler:" + this.ofProfiler);
         printWriter.println("ofBetterSnow:" + this.ofBetterSnow);
         printWriter.println("ofSwampColors:" + this.ofSwampColors);
         printWriter.println("ofRandomMobs:" + this.ofRandomEntities);
         printWriter.println("ofSmoothBiomes:" + this.ofSmoothBiomes);
         printWriter.println("ofCustomFonts:" + this.ofCustomFonts);
         printWriter.println("ofCustomColors:" + this.ofCustomColors);
         printWriter.println("ofCustomItems:" + this.ofCustomItems);
         printWriter.println("ofCustomSky:" + this.ofCustomSky);
         printWriter.println("ofShowCapes:" + this.ofShowCapes);
         printWriter.println("ofNaturalTextures:" + this.ofNaturalTextures);
         printWriter.println("ofLazyChunkLoading:" + this.ofLazyChunkLoading);
         printWriter.println("ofDynamicFov:" + this.ofDynamicFov);
         printWriter.println("ofDynamicLights:" + this.ofDynamicLights);
         printWriter.println("ofFullscreenMode:" + this.ofFullscreenMode);
         printWriter.println("ofFastMath:" + this.ofFastMath);
         printWriter.println("ofTranslucentBlocks:" + this.ofTranslucentBlocks);
         printWriter.println("key_" + this.ofKeyBindZoom.getKeyDescription() + ":" + this.ofKeyBindZoom.getKeyCode());
         printWriter.close();
      } catch (Throwable throwable) {
         Config.warn("Failed to save options");
         this.mc.getLogger().error(throwable);
      }
   }

   private float parseFloat(String string) {
      return string.equals("true") ? 1.0F : (string.equals("false") ? 0.0F : Float.parseFloat(string));
   }

   private String getOptifineOptionText(GameSettings.Options options) {
      String string = I18n.format(options.getEnumString()) + ": ";
      if (string == null) {
         string = options.getEnumString();
      }

      if (options == GameSettings.Options.RENDER_DISTANCE) {
         int n = (int)this.getOptionFloatValue(options);
         String string2 = I18n.format("options.renderDistance.tiny");
         int n2 = 2;
         if (n >= 4) {
            string2 = I18n.format("options.renderDistance.short");
            n2 = 4;
         }

         if (n >= 8) {
            string2 = I18n.format("options.renderDistance.normal");
            n2 = 8;
         }

         if (n >= 16) {
            string2 = I18n.format("options.renderDistance.far");
            n2 = 16;
         }

         if (n >= 32) {
            string2 = I18n.format("of.options.renderDistance.extreme");
            n2 = 32;
         }

         int n3 = this.renderDistanceChunks - n2;
         String string3 = string2;
         if (n3 > 0) {
            string3 = string2 + "+";
         }

         return string + n + " " + string3 + "";
      } else if (options == GameSettings.Options.FOG_FANCY) {
         switch (this.ofFogType) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            default:
               return string + I18n.format("options.off");
         }
      } else if (options == GameSettings.Options.FOG_START) {
         return string + this.ofFogStart;
      } else if (options == GameSettings.Options.MIPMAP_TYPE) {
         switch (this.ofMipmapType) {
            case 0:
               return string + I18n.format("of.options.mipmap.nearest");
            case 1:
               return string + I18n.format("of.options.mipmap.linear");
            case 2:
               return string + I18n.format("of.options.mipmap.bilinear");
            case 3:
               return string + I18n.format("of.options.mipmap.trilinear");
            default:
               return string + "of.options.mipmap.nearest";
         }
      } else if (options == GameSettings.Options.SMOOTH_FPS) {
         return this.ofSmoothFps ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SMOOTH_WORLD) {
         return this.ofSmoothWorld ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.CLOUDS) {
         switch (this.ofClouds) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            case 3:
               return string + I18n.format("options.off");
            default:
               return string + I18n.format("generator.default");
         }
      } else if (options == GameSettings.Options.TREES) {
         switch (this.ofTrees) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            case 3:
            default:
               return string + I18n.format("generator.default");
            case 4:
               return string + I18n.format("of.general.smart");
         }
      } else if (options == GameSettings.Options.DROPPED_ITEMS) {
         switch (this.ofDroppedItems) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            default:
               return string + I18n.format("generator.default");
         }
      } else if (options == GameSettings.Options.RAIN) {
         switch (this.ofRain) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            case 3:
               return string + I18n.format("options.off");
            default:
               return string + I18n.format("generator.default");
         }
      } else if (options == GameSettings.Options.ANIMATED_WATER) {
         switch (this.ofAnimatedWater) {
            case 1:
               return string + I18n.format("of.options.animation.dynamic");
            case 2:
               return string + I18n.format("options.off");
            default:
               return string + I18n.format("options.on");
         }
      } else if (options == GameSettings.Options.ANIMATED_LAVA) {
         switch (this.ofAnimatedLava) {
            case 1:
               return string + I18n.format("of.options.animation.dynamic");
            case 2:
               return string + I18n.format("options.off");
            default:
               return string + I18n.format("options.on");
         }
      } else if (options == GameSettings.Options.ANIMATED_FIRE) {
         return this.ofAnimatedFire ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_PORTAL) {
         return this.ofAnimatedPortal ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_REDSTONE) {
         return this.ofAnimatedRedstone ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_EXPLOSION) {
         return this.ofAnimatedExplosion ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_FLAME) {
         return this.ofAnimatedFlame ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_SMOKE) {
         return this.ofAnimatedSmoke ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.VOID_PARTICLES) {
         return this.ofVoidParticles ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.WATER_PARTICLES) {
         return this.ofWaterParticles ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.PORTAL_PARTICLES) {
         return this.ofPortalParticles ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.POTION_PARTICLES) {
         return this.ofPotionParticles ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.FIREWORK_PARTICLES) {
         return this.ofFireworkParticles ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.DRIPPING_WATER_LAVA) {
         return this.ofDrippingWaterLava ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_TERRAIN) {
         return this.ofAnimatedTerrain ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.ANIMATED_TEXTURES) {
         return this.ofAnimatedTextures ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.RAIN_SPLASH) {
         return this.ofRainSplash ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.LAGOMETER) {
         return this.ofLagometer ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SHOW_FPS) {
         return this.ofShowFps ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.AUTOSAVE_TICKS) {
         return this.ofAutoSaveTicks <= 40
            ? string + I18n.format("of.options.save.default")
            : (
               this.ofAutoSaveTicks <= 400
                  ? string + I18n.format("of.options.save.20s")
                  : (this.ofAutoSaveTicks <= 4000 ? string + I18n.format("of.options.save.3min") : string + I18n.format("of.options.save.30min"))
            );
      } else if (options == GameSettings.Options.BETTER_GRASS) {
         switch (this.ofBetterGrass) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            default:
               return string + I18n.format("options.off");
         }
      } else if (options == GameSettings.Options.CONNECTED_TEXTURES) {
         switch (this.ofConnectedTextures) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            default:
               return string + I18n.format("options.off");
         }
      } else if (options == GameSettings.Options.WEATHER) {
         return this.ofWeather ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SKY) {
         return this.ofSky ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.STARS) {
         return this.ofStars ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SUN_MOON) {
         return this.ofSunMoon ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.VIGNETTE) {
         switch (this.ofVignette) {
            case 1:
               return string + I18n.format("options.graphics.fast");
            case 2:
               return string + I18n.format("options.graphics.fancy");
            default:
               return string + I18n.format("generator.default");
         }
      } else if (options == GameSettings.Options.CHUNK_UPDATES) {
         return string + this.ofChunkUpdates;
      } else if (options == GameSettings.Options.CHUNK_UPDATES_DYNAMIC) {
         return this.ofChunkUpdatesDynamic ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.TIME) {
         return this.ofTime == 1
            ? string + I18n.format("of.options.time.dayOnly")
            : (this.ofTime == 2 ? string + I18n.format("of.options.time.nightOnly") : string + I18n.format("generator.default"));
      } else if (options == GameSettings.Options.CLEAR_WATER) {
         return this.ofClearWater ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.AA_LEVEL) {
         String string4 = "";
         if (this.ofAaLevel != Config.getAntialiasingLevel()) {
            string4 = " (" + I18n.format("of.general.restart") + ")";
         }

         return this.ofAaLevel == 0 ? string + I18n.format("options.off") + string4 : string + this.ofAaLevel + string4;
      } else if (options == GameSettings.Options.AF_LEVEL) {
         return this.ofAfLevel == 1 ? string + I18n.format("options.off") : string + this.ofAfLevel;
      } else if (options == GameSettings.Options.PROFILER) {
         return this.ofProfiler ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.BETTER_SNOW) {
         return this.ofBetterSnow ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SWAMP_COLORS) {
         return this.ofSwampColors ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.RANDOM_MOBS) {
         return this.ofRandomEntities ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SMOOTH_BIOMES) {
         return this.ofSmoothBiomes ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.CUSTOM_FONTS) {
         return this.ofCustomFonts ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.CUSTOM_COLORS) {
         return this.ofCustomColors ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.CUSTOM_SKY) {
         return this.ofCustomSky ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.SHOW_CAPES) {
         return this.ofShowCapes ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.CUSTOM_ITEMS) {
         return this.ofCustomItems ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.NATURAL_TEXTURES) {
         return this.ofNaturalTextures ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.FAST_MATH) {
         return this.ofFastMath ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.TRANSLUCENT_BLOCKS) {
         return this.ofTranslucentBlocks == 1
            ? string + I18n.format("options.graphics.fast")
            : (this.ofTranslucentBlocks == 2 ? string + I18n.format("options.graphics.fancy") : string + I18n.format("generator.default"));
      } else if (options == GameSettings.Options.LAZY_CHUNK_LOADING) {
         return this.ofLazyChunkLoading ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.DYNAMIC_FOV) {
         return this.ofDynamicFov ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.DYNAMIC_LIGHTS) {
         int n4 = indexOfValue(this.ofDynamicLights, OF_DYNAMIC_LIGHTS);
         return string + getTranslation(KEYS_DYNAMIC_LIGHTS, n4);
      } else if (options == GameSettings.Options.FULLSCREEN_MODE) {
         return this.ofFullscreenMode.equals("Default") ? string + I18n.format("generator.default") : string + this.ofFullscreenMode;
      } else if (options == GameSettings.Options.HELD_ITEM_TOOLTIPS) {
         return this.heldItemTooltips ? string + I18n.format("options.on") : string + I18n.format("options.off");
      } else if (options == GameSettings.Options.FRAMERATE_LIMIT) {
         float f = this.getOptionFloatValue(options);
         return f == 0.0F
            ? string + I18n.format("of.options.framerateLimit.vsync")
            : (f == GameSettings.Options.valueMaxOf(options) ? string + I18n.format("options.framerateLimit.max") : string + (int)f + " fps");
      } else {
         return null;
      }
   }

   public void setOptionValue(GameSettings.Options options, int n) {
      this.setOptifineOptionValue(options, n);
      if (options == GameSettings.Options.INVERT_MOUSE) {
         this.invertMouse = !this.invertMouse;
      }

      if (options == GameSettings.Options.GUI_SCALE) {
         this.guiScale = this.guiScale + n & 3;
         this.guiScale = this.guiScale == 0 ? 1 : this.guiScale;
      }

      if (options == GameSettings.Options.PARTICLES) {
         this.particleSetting = (this.particleSetting + n) % 3;
      }

      if (options == GameSettings.Options.VIEW_BOBBING) {
         this.viewBobbing = !this.viewBobbing;
      }

      if (options == GameSettings.Options.RENDER_CLOUDS) {
         this.clouds = (this.clouds + n) % 3;
      }

      if (options == GameSettings.Options.FORCE_UNICODE_FONT) {
         this.forceUnicodeFont = !this.forceUnicodeFont;
         this.mc.fontRendererObj.setUnicodeFlag(this.mc.getLanguageManager().isCurrentLocaleUnicode() || this.forceUnicodeFont);
      }

      if (options == GameSettings.Options.FBO_ENABLE) {
         this.fboEnable = !this.fboEnable;
      }

      if (options == GameSettings.Options.ANAGLYPH) {
         if (!this.anaglyph && Shaders.shaderPackLoaded) {
            Config.showGuiMessage(I18n.format("of.message.an.shaders1"), I18n.format("of.message.an.shaders2"));
            return;
         }

         this.anaglyph = !this.anaglyph;
         this.mc.refreshResources();
      }

      if (options == GameSettings.Options.GRAPHICS) {
         this.fancyGraphics = !this.fancyGraphics;
         this.updateRenderClouds();
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.AMBIENT_OCCLUSION) {
         this.ambientOcclusion = (this.ambientOcclusion + n) % 3;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.CHAT_VISIBILITY) {
         this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility((this.chatVisibility.getChatVisibility() + n) % 3);
      }

      if (options == GameSettings.Options.STREAM_COMPRESSION) {
         this.streamCompression = (this.streamCompression + n) % 3;
      }

      if (options == GameSettings.Options.STREAM_SEND_METADATA) {
         this.streamSendMetadata = !this.streamSendMetadata;
      }

      if (options == GameSettings.Options.STREAM_CHAT_ENABLED) {
         this.streamChatEnabled = (this.streamChatEnabled + n) % 3;
      }

      if (options == GameSettings.Options.STREAM_CHAT_USER_FILTER) {
         this.streamChatUserFilter = (this.streamChatUserFilter + n) % 3;
      }

      if (options == GameSettings.Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
         this.streamMicToggleBehavior = (this.streamMicToggleBehavior + n) % 2;
      }

      if (options == GameSettings.Options.CHAT_COLOR) {
         this.chatColours = !this.chatColours;
      }

      if (options == GameSettings.Options.CHAT_LINKS) {
         this.chatLinks = !this.chatLinks;
      }

      if (options == GameSettings.Options.CHAT_LINKS_PROMPT) {
         this.chatLinksPrompt = !this.chatLinksPrompt;
      }

      if (options == GameSettings.Options.SNOOPER_ENABLED) {
         this.snooperEnabled = !this.snooperEnabled;
      }

      if (options == GameSettings.Options.TOUCHSCREEN) {
         this.touchscreen = !this.touchscreen;
      }

      if (options == GameSettings.Options.USE_FULLSCREEN) {
         this.fullScreen = !this.fullScreen;
         if (this.mc.isFullScreen() != this.fullScreen) {
            this.mc.toggleFullscreen();
         }
      }

      if (options == GameSettings.Options.ENABLE_VSYNC) {
         this.enableVsync = !this.enableVsync;
         Display.setVSyncEnabled(this.enableVsync);
      }

      if (options == GameSettings.Options.USE_VBO) {
         this.useVbo = !this.useVbo;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.BLOCK_ALTERNATIVES) {
         this.allowBlockAlternatives = !this.allowBlockAlternatives;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.REDUCED_DEBUG_INFO) {
         this.reducedDebugInfo = !this.reducedDebugInfo;
      }

      if (options == GameSettings.Options.ENTITY_SHADOWS) {
         this.entityShadows = !this.entityShadows;
      }

      this.saveOptions();
   }

   public Set getModelParts() {
      return ImmutableSet.copyOf(this.setModelParts);
   }

   public void setOptionKeyBinding(KeyBinding keyBinding, int n) {
      keyBinding.setKeyCode(n);
      this.saveOptions();
   }

   public void switchModelPartEnabled(EnumPlayerModelParts enumPlayerModelParts) {
      if (!this.getModelParts().contains(enumPlayerModelParts)) {
         this.setModelParts.add(enumPlayerModelParts);
      } else {
         this.setModelParts.remove(enumPlayerModelParts);
      }

      this.sendSettingsToServer();
   }

   public void resetSettings() {
      this.renderDistanceChunks = 8;
      this.viewBobbing = true;
      this.anaglyph = false;
      this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      this.enableVsync = false;
      this.updateVSync();
      this.mipmapLevels = 4;
      this.fancyGraphics = true;
      this.ambientOcclusion = 2;
      this.clouds = 2;
      this.fovSetting = 70.0F;
      this.gammaSetting = 0.0F;
      this.guiScale = 0;
      this.particleSetting = 0;
      this.heldItemTooltips = true;
      this.useVbo = false;
      this.allowBlockAlternatives = true;
      this.forceUnicodeFont = false;
      this.ofFogType = 1;
      this.ofFogStart = 0.8F;
      this.ofMipmapType = 0;
      this.ofOcclusionFancy = false;
      this.ofSmoothFps = false;
      Config.updateAvailableProcessors();
      this.ofSmoothWorld = Config.isSingleProcessor();
      this.ofLazyChunkLoading = Config.isSingleProcessor();
      this.ofFastMath = false;
      this.ofTranslucentBlocks = 0;
      this.ofDynamicFov = true;
      this.ofDynamicLights = 3;
      this.ofAoLevel = 1.0F;
      this.ofAaLevel = 0;
      this.ofAfLevel = 1;
      this.ofClouds = 0;
      this.ofCloudsHeight = 0.0F;
      this.ofTrees = 0;
      this.ofRain = 0;
      this.ofBetterGrass = 3;
      this.ofAutoSaveTicks = 4000;
      this.ofLagometer = false;
      this.ofShowFps = false;
      this.ofProfiler = false;
      this.ofWeather = true;
      this.ofSky = true;
      this.ofStars = true;
      this.ofSunMoon = true;
      this.ofVignette = 0;
      this.ofChunkUpdates = 1;
      this.ofChunkUpdatesDynamic = false;
      this.ofTime = 0;
      this.ofClearWater = false;
      this.ofBetterSnow = false;
      this.ofFullscreenMode = "Default";
      this.ofSwampColors = true;
      this.ofRandomEntities = true;
      this.ofSmoothBiomes = true;
      this.ofCustomFonts = true;
      this.ofCustomColors = true;
      this.ofCustomItems = true;
      this.ofCustomSky = true;
      this.ofShowCapes = true;
      this.ofConnectedTextures = 2;
      this.ofNaturalTextures = false;
      this.ofAnimatedWater = 0;
      this.ofAnimatedLava = 0;
      this.ofAnimatedFire = true;
      this.ofAnimatedPortal = true;
      this.ofAnimatedRedstone = true;
      this.ofAnimatedExplosion = true;
      this.ofAnimatedFlame = true;
      this.ofAnimatedSmoke = true;
      this.ofVoidParticles = true;
      this.ofWaterParticles = true;
      this.ofRainSplash = true;
      this.ofPortalParticles = true;
      this.ofPotionParticles = true;
      this.ofFireworkParticles = true;
      this.ofDrippingWaterLava = true;
      this.ofAnimatedTerrain = true;
      this.ofAnimatedTextures = true;
      Shaders.setShaderPack(Shaders.text);
      Shaders.configAntialiasingLevel = 0;
      Shaders.uninit();
      Shaders.storeConfig();
      this.updateWaterOpacity();
      this.mc.refreshResources();
      this.saveOptions();
   }

   public String getKeyBinding(GameSettings.Options options) {
      String string = this.getOptifineOptionText(options);
      if (string != null) {
         return string;
      } else {
         String string2 = I18n.format(options.getEnumString()) + ": ";
         if (options.getEnumFloat()) {
            float f = this.getOptionFloatValue(options);
            float f2 = options.normalizeValue(f);
            return options == GameSettings.Options.SENSITIVITY
               ? (
                  f2 == 0.0F
                     ? string2 + I18n.format("options.sensitivity.min")
                     : (f2 == 1.0F ? string2 + I18n.format("options.sensitivity.max") : string2 + (int)(f2 * 200.0F) + "%")
               )
               : (
                  options == GameSettings.Options.FOV
                     ? (f == 70.0F ? string2 + I18n.format("options.fov.min") : (f == 110.0F ? string2 + I18n.format("options.fov.max") : string2 + (int)f))
                     : (
                        options == GameSettings.Options.FRAMERATE_LIMIT
                           ? (f == GameSettings.Options.valueMaxOf(options) ? string2 + I18n.format("options.framerateLimit.max") : string2 + (int)f + " fps")
                           : (
                              options == GameSettings.Options.RENDER_CLOUDS
                                 ? (
                                    f == GameSettings.Options.valueMinOf(options)
                                       ? string2 + I18n.format("options.cloudHeight.min")
                                       : string2 + ((int)f + 128)
                                 )
                                 : (
                                    options == GameSettings.Options.GAMMA
                                       ? (
                                          f2 == 0.0F
                                             ? string2 + I18n.format("options.gamma.min")
                                             : (f2 == 1.0F ? string2 + I18n.format("options.gamma.max") : string2 + "+" + (int)(f2 * 100.0F) + "%")
                                       )
                                       : (
                                          options == GameSettings.Options.SATURATION
                                             ? string2 + (int)(f2 * 400.0F) + "%"
                                             : (
                                                options == GameSettings.Options.CHAT_OPACITY
                                                   ? string2 + (int)(f2 * 90.0F + 10.0F) + "%"
                                                   : (
                                                      options == GameSettings.Options.CHAT_HEIGHT_UNFOCUSED
                                                         ? string2 + GuiNewChat.calculateChatboxHeight(f2) + "px"
                                                         : (
                                                            options == GameSettings.Options.CHAT_HEIGHT_FOCUSED
                                                               ? string2 + GuiNewChat.calculateChatboxHeight(f2) + "px"
                                                               : (
                                                                  options == GameSettings.Options.CHAT_WIDTH
                                                                     ? string2 + GuiNewChat.calculateChatboxWidth(f2) + "px"
                                                                     : (
                                                                        options == GameSettings.Options.RENDER_DISTANCE
                                                                           ? string2 + (int)f + " chunks"
                                                                           : (
                                                                              options == GameSettings.Options.MIPMAP_LEVELS
                                                                                 ? (f == 0.0F ? string2 + I18n.format("options.off") : string2 + (int)f)
                                                                                 : (
                                                                                    options == GameSettings.Options.STREAM_FPS
                                                                                       ? string2 + TwitchStream.createInt(f2) + " fps"
                                                                                       : (
                                                                                          options == GameSettings.Options.STREAM_KBPS
                                                                                             ? string2 + TwitchStream.createInt2(f2) + " Kbps"
                                                                                             : (
                                                                                                options == GameSettings.Options.STREAM_BYTES_PER_PIXEL
                                                                                                   ? string2
                                                                                                      + String.format(
                                                                                                         "%.3f bpp", TwitchStream.createFloat(f2)
                                                                                                      )
                                                                                                   : (
                                                                                                      f2 == 0.0F
                                                                                                         ? string2 + I18n.format("options.off")
                                                                                                         : string2 + (int)(f2 * 100.0F) + "%"
                                                                                                   )
                                                                                             )
                                                                                       )
                                                                                 )
                                                                           )
                                                                     )
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               );
         } else if (options.getEnumBoolean()) {
            boolean flag = this.getOptionOrdinalValue(options);
            return flag ? string2 + I18n.format("options.on") : string2 + I18n.format("options.off");
         } else if (options == GameSettings.Options.GUI_SCALE) {
            return string2 + getTranslation(TEXT_ARRAY, this.guiScale);
         } else if (options == GameSettings.Options.CHAT_VISIBILITY) {
            return string2 + I18n.format(this.chatVisibility.getResourceKey());
         } else if (options == GameSettings.Options.PARTICLES) {
            return string2 + getTranslation(TEXT_ARRAY4, this.particleSetting);
         } else if (options == GameSettings.Options.AMBIENT_OCCLUSION) {
            return string2 + getTranslation(GUISCALES, this.ambientOcclusion);
         } else if (options == GameSettings.Options.STREAM_COMPRESSION) {
            return string2 + getTranslation(TEXT_ARRAY3, this.streamCompression);
         } else if (options == GameSettings.Options.STREAM_CHAT_ENABLED) {
            return string2 + getTranslation(TEXT_ARRAY2, this.streamChatEnabled);
         } else if (options == GameSettings.Options.STREAM_CHAT_USER_FILTER) {
            return string2 + getTranslation(PARTICLES, this.streamChatUserFilter);
         } else if (options == GameSettings.Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
            return string2 + getTranslation(TEXT_ARRAY5, this.streamMicToggleBehavior);
         } else if (options == GameSettings.Options.RENDER_CLOUDS) {
            return string2 + getTranslation(TEXT_ARRAY6, this.clouds);
         } else if (options == GameSettings.Options.GRAPHICS) {
            return this.fancyGraphics ? string2 + I18n.format("options.graphics.fancy") : string2 + I18n.format("options.graphics.fast");
         } else {
            return string2;
         }
      }
   }

   public void loadOptions() {
      try {
         if (!this.optionsFile.exists()) {
            return;
         }

         BufferedReader bufferedReader = new BufferedReader(new FileReader(this.optionsFile));
         this.mapSoundLevels.clear();

         String string;
         while ((string = bufferedReader.readLine()) != null) {
            try {
               String[] stringArray = string.split(":");
               if (stringArray[0].equals("mouseSensitivity")) {
                  this.mouseSensitivity = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("fov")) {
                  this.fovSetting = this.parseFloat(stringArray[1]) * 40.0F + 70.0F;
               }

               if (stringArray[0].equals("gamma")) {
                  this.gammaSetting = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("saturation")) {
                  this.saturation = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("invertYMouse")) {
                  this.invertMouse = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("renderDistance")) {
                  this.renderDistanceChunks = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("guiScale")) {
                  this.guiScale = Integer.parseInt(stringArray[1]);
                  this.guiScale = this.guiScale == 0 ? 1 : this.guiScale;
               }

               if (stringArray[0].equals("particles")) {
                  this.particleSetting = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("bobView")) {
                  this.viewBobbing = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("anaglyph3d")) {
                  this.anaglyph = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("maxFps")) {
                  this.limitFramerate = Integer.parseInt(stringArray[1]);
                  this.enableVsync = false;
                  if (this.limitFramerate <= 0) {
                     this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
                     this.enableVsync = true;
                  }

                  this.updateVSync();
               }

               if (stringArray[0].equals("fboEnable")) {
                  this.fboEnable = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("difficulty")) {
                  this.difficulty = EnumDifficulty.getDifficultyEnum(Integer.parseInt(stringArray[1]));
               }

               if (stringArray[0].equals("fancyGraphics")) {
                  this.fancyGraphics = stringArray[1].equals("true");
                  this.updateRenderClouds();
               }

               if (stringArray[0].equals("ao")) {
                  if (stringArray[1].equals("true")) {
                     this.ambientOcclusion = 2;
                  } else if (stringArray[1].equals("false")) {
                     this.ambientOcclusion = 0;
                  } else {
                     this.ambientOcclusion = Integer.parseInt(stringArray[1]);
                  }
               }

               if (stringArray[0].equals("renderClouds")) {
                  String string2 = stringArray[1];
                  switch (string2) {
                     case "true":
                        this.clouds = 2;
                        break;
                     case "false":
                        this.clouds = 0;
                        break;
                     case "fast":
                        this.clouds = 1;
                  }
               }

               if (stringArray[0].equals("resourcePacks")) {
                  this.resourcePacks = gson.fromJson(string.substring(string.indexOf(58) + 1), typeListString);
                  if (this.resourcePacks == null) {
                     this.resourcePacks = Lists.<String>newArrayList();
                  }
               }

               if (stringArray[0].equals("incompatibleResourcePacks")) {
                  this.incompatibleResourcePacks = gson.fromJson(string.substring(string.indexOf(58) + 1), typeListString);
                  if (this.incompatibleResourcePacks == null) {
                     this.incompatibleResourcePacks = Lists.<String>newArrayList();
                  }
               }

               if (stringArray[0].equals("lastServer") && stringArray.length >= 2) {
                  this.lastServer = string.substring(string.indexOf(58) + 1);
               }

               if (stringArray[0].equals("lang") && stringArray.length >= 2) {
                  this.language = stringArray[1];
               }

               if (stringArray[0].equals("chatVisibility")) {
                  this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility(Integer.parseInt(stringArray[1]));
               }

               if (stringArray[0].equals("chatColors")) {
                  this.chatColours = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("chatLinks")) {
                  this.chatLinks = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("chatLinksPrompt")) {
                  this.chatLinksPrompt = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("chatOpacity")) {
                  this.chatOpacity = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("snooperEnabled")) {
                  this.snooperEnabled = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("fullscreen")) {
                  this.fullScreen = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("enableVsync")) {
                  this.enableVsync = stringArray[1].equals("true");
                  this.updateVSync();
               }

               if (stringArray[0].equals("useVbo")) {
                  this.useVbo = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("hideServerAddress")) {
                  this.hideServerAddress = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("advancedItemTooltips")) {
                  this.advancedItemTooltips = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("pauseOnLostFocus")) {
                  this.pauseOnLostFocus = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("touchscreen")) {
                  this.touchscreen = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("overrideHeight")) {
                  this.overrideHeight = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("overrideWidth")) {
                  this.overrideWidth = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("heldItemTooltips")) {
                  this.heldItemTooltips = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("chatHeightFocused")) {
                  this.chatHeightFocused = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("chatHeightUnfocused")) {
                  this.chatHeightUnfocused = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("chatScale")) {
                  this.chatScale = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("chatWidth")) {
                  this.chatWidth = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("showInventoryAchievementHint")) {
                  this.showInventoryAchievementHint = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("mipmapLevels")) {
                  this.mipmapLevels = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("streamBytesPerPixel")) {
                  this.streamBytesPerPixel = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("streamMicVolume")) {
                  this.streamMicVolume = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("streamSystemVolume")) {
                  this.streamGameVolume = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("streamKbps")) {
                  this.streamKbps = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("streamFps")) {
                  this.streamFps = this.parseFloat(stringArray[1]);
               }

               if (stringArray[0].equals("streamCompression")) {
                  this.streamCompression = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("streamSendMetadata")) {
                  this.streamSendMetadata = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("streamPreferredServer") && stringArray.length >= 2) {
                  this.streamPreferredServer = string.substring(string.indexOf(58) + 1);
               }

               if (stringArray[0].equals("streamChatEnabled")) {
                  this.streamChatEnabled = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("streamChatUserFilter")) {
                  this.streamChatUserFilter = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("streamMicToggleBehavior")) {
                  this.streamMicToggleBehavior = Integer.parseInt(stringArray[1]);
               }

               if (stringArray[0].equals("forceUnicodeFont")) {
                  this.forceUnicodeFont = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("allowBlockAlternatives")) {
                  this.allowBlockAlternatives = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("reducedDebugInfo")) {
                  this.reducedDebugInfo = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("useNativeTransport")) {
                  this.useNativeTransport = stringArray[1].equals("true");
               }

               if (stringArray[0].equals("entityShadows")) {
                  this.entityShadows = stringArray[1].equals("true");
               }

               for (KeyBinding keyBinding : this.keyBindings) {
                  if (stringArray[0].equals("key_" + keyBinding.getKeyDescription())) {
                     keyBinding.setKeyCode(Integer.parseInt(stringArray[1]));
                  }
               }

               for (SoundCategory soundCategory : SoundCategory.values()) {
                  if (stringArray[0].equals("soundCategory_" + soundCategory.getCategoryName())) {
                     this.mapSoundLevels.put(soundCategory, this.parseFloat(stringArray[1]));
                  }
               }

               for (EnumPlayerModelParts enumPlayerModelParts : EnumPlayerModelParts.values()) {
                  if (stringArray[0].equals("modelPart_" + enumPlayerModelParts.getPartName())) {
                     this.setModelPartEnabled(enumPlayerModelParts, stringArray[1].equals("true"));
                  }
               }
            } catch (Exception exception) {
               logger.warn("Skipping bad option: " + string);
               exception.printStackTrace();
            }
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         bufferedReader.close();
      } catch (Exception exception2) {
         logger.error("Failed to load options", exception2);
      }

      this.loadOfOptions();
   }

   public boolean getOptionOrdinalValue(GameSettings.Options options) {
      switch (GameSettings.SwitchMap1.$SwitchMap$net$minecraft$client$settings$GameSettings$Options[options.ordinal()]) {
         case 1:
            return this.invertMouse;
         case 2:
            return this.viewBobbing;
         case 3:
            return this.anaglyph;
         case 4:
            return this.fboEnable;
         case 5:
            return this.chatColours;
         case 6:
            return this.chatLinks;
         case 7:
            return this.chatLinksPrompt;
         case 8:
            return this.snooperEnabled;
         case 9:
            return this.fullScreen;
         case 10:
            return this.enableVsync;
         case 11:
            return this.useVbo;
         case 12:
            return this.touchscreen;
         case 13:
            return this.streamSendMetadata;
         case 14:
            return this.forceUnicodeFont;
         case 15:
            return this.allowBlockAlternatives;
         case 16:
            return this.reducedDebugInfo;
         case 17:
            return this.entityShadows;
         default:
            return false;
      }
   }

   private void updateRenderClouds() {
      switch (this.ofClouds) {
         case 1:
            this.clouds = 1;
            break;
         case 2:
            this.clouds = 2;
            break;
         case 3:
            this.clouds = 0;
            break;
         default:
            if (this.fancyGraphics) {
               this.clouds = 2;
            } else {
               this.clouds = 1;
            }
      }
   }

   public int shouldRenderClouds() {
      return this.renderDistanceChunks >= 4 ? this.clouds : 0;
   }

   public static String getKeyDisplayString(int n) {
      return n < 0
         ? I18n.format("key.mouseButton", n + 101)
         : (n < 256 ? Keyboard.getKeyName(n) : String.format("%c", (char)(n - 256)).toUpperCase());
   }

   public void setNumber(int n) {
      this.intValue4 = n;
   }

   private void setOptifineOptionValue(GameSettings.Options options, int n) {
      if (options == GameSettings.Options.FOG_FANCY) {
         switch (this.ofFogType) {
            case 1:
               this.ofFogType = 2;
               if (!Config.fancyFogAvailable) {
                  this.ofFogType = 3;
               }
               break;
            case 2:
               this.ofFogType = 3;
               break;
            default:
               this.ofFogType = 1;
         }
      }

      if (options == GameSettings.Options.FOG_START) {
         this.ofFogStart += 0.2F;
         if (this.ofFogStart > 0.81F) {
            this.ofFogStart = 0.2F;
         }
      }

      if (options == GameSettings.Options.SMOOTH_FPS) {
         this.ofSmoothFps = !this.ofSmoothFps;
      }

      if (options == GameSettings.Options.SMOOTH_WORLD) {
         this.ofSmoothWorld = !this.ofSmoothWorld;
         Config.updateThreadPriorities();
      }

      if (options == GameSettings.Options.CLOUDS) {
         this.ofClouds++;
         if (this.ofClouds > 3) {
            this.ofClouds = 0;
         }

         this.updateRenderClouds();
         this.mc.renderGlobal.resetClouds();
      }

      if (options == GameSettings.Options.TREES) {
         this.ofTrees = cycleValue(this.ofTrees, OF_TREES_VALUES);
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.DROPPED_ITEMS) {
         this.ofDroppedItems++;
         if (this.ofDroppedItems > 2) {
            this.ofDroppedItems = 0;
         }
      }

      if (options == GameSettings.Options.RAIN) {
         this.ofRain++;
         if (this.ofRain > 3) {
            this.ofRain = 0;
         }
      }

      if (options == GameSettings.Options.ANIMATED_WATER) {
         this.ofAnimatedWater++;
         if (this.ofAnimatedWater == 1) {
            this.ofAnimatedWater++;
         }

         if (this.ofAnimatedWater > 2) {
            this.ofAnimatedWater = 0;
         }
      }

      if (options == GameSettings.Options.ANIMATED_LAVA) {
         this.ofAnimatedLava++;
         if (this.ofAnimatedLava == 1) {
            this.ofAnimatedLava++;
         }

         if (this.ofAnimatedLava > 2) {
            this.ofAnimatedLava = 0;
         }
      }

      if (options == GameSettings.Options.ANIMATED_FIRE) {
         this.ofAnimatedFire = !this.ofAnimatedFire;
      }

      if (options == GameSettings.Options.ANIMATED_PORTAL) {
         this.ofAnimatedPortal = !this.ofAnimatedPortal;
      }

      if (options == GameSettings.Options.ANIMATED_REDSTONE) {
         this.ofAnimatedRedstone = !this.ofAnimatedRedstone;
      }

      if (options == GameSettings.Options.ANIMATED_EXPLOSION) {
         this.ofAnimatedExplosion = !this.ofAnimatedExplosion;
      }

      if (options == GameSettings.Options.ANIMATED_FLAME) {
         this.ofAnimatedFlame = !this.ofAnimatedFlame;
      }

      if (options == GameSettings.Options.ANIMATED_SMOKE) {
         this.ofAnimatedSmoke = !this.ofAnimatedSmoke;
      }

      if (options == GameSettings.Options.VOID_PARTICLES) {
         this.ofVoidParticles = !this.ofVoidParticles;
      }

      if (options == GameSettings.Options.WATER_PARTICLES) {
         this.ofWaterParticles = !this.ofWaterParticles;
      }

      if (options == GameSettings.Options.PORTAL_PARTICLES) {
         this.ofPortalParticles = !this.ofPortalParticles;
      }

      if (options == GameSettings.Options.POTION_PARTICLES) {
         this.ofPotionParticles = !this.ofPotionParticles;
      }

      if (options == GameSettings.Options.FIREWORK_PARTICLES) {
         this.ofFireworkParticles = !this.ofFireworkParticles;
      }

      if (options == GameSettings.Options.DRIPPING_WATER_LAVA) {
         this.ofDrippingWaterLava = !this.ofDrippingWaterLava;
      }

      if (options == GameSettings.Options.ANIMATED_TERRAIN) {
         this.ofAnimatedTerrain = !this.ofAnimatedTerrain;
      }

      if (options == GameSettings.Options.ANIMATED_TEXTURES) {
         this.ofAnimatedTextures = !this.ofAnimatedTextures;
      }

      if (options == GameSettings.Options.RAIN_SPLASH) {
         this.ofRainSplash = !this.ofRainSplash;
      }

      if (options == GameSettings.Options.LAGOMETER) {
         this.ofLagometer = !this.ofLagometer;
      }

      if (options == GameSettings.Options.SHOW_FPS) {
         this.ofShowFps = !this.ofShowFps;
      }

      if (options == GameSettings.Options.AUTOSAVE_TICKS) {
         this.ofAutoSaveTicks *= 10;
         if (this.ofAutoSaveTicks > 40000) {
            this.ofAutoSaveTicks = 40;
         }
      }

      if (options == GameSettings.Options.BETTER_GRASS) {
         this.ofBetterGrass++;
         if (this.ofBetterGrass > 3) {
            this.ofBetterGrass = 1;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.CONNECTED_TEXTURES) {
         this.ofConnectedTextures++;
         if (this.ofConnectedTextures > 3) {
            this.ofConnectedTextures = 1;
         }

         if (this.ofConnectedTextures != 2) {
            this.mc.refreshResources();
         }
      }

      if (options == GameSettings.Options.WEATHER) {
         this.ofWeather = !this.ofWeather;
      }

      if (options == GameSettings.Options.SKY) {
         this.ofSky = !this.ofSky;
      }

      if (options == GameSettings.Options.STARS) {
         this.ofStars = !this.ofStars;
      }

      if (options == GameSettings.Options.SUN_MOON) {
         this.ofSunMoon = !this.ofSunMoon;
      }

      if (options == GameSettings.Options.VIGNETTE) {
         this.ofVignette++;
         if (this.ofVignette > 2) {
            this.ofVignette = 0;
         }
      }

      if (options == GameSettings.Options.CHUNK_UPDATES) {
         this.ofChunkUpdates++;
         if (this.ofChunkUpdates > 5) {
            this.ofChunkUpdates = 1;
         }
      }

      if (options == GameSettings.Options.CHUNK_UPDATES_DYNAMIC) {
         this.ofChunkUpdatesDynamic = !this.ofChunkUpdatesDynamic;
      }

      if (options == GameSettings.Options.TIME) {
         this.ofTime++;
         if (this.ofTime > 2) {
            this.ofTime = 0;
         }
      }

      if (options == GameSettings.Options.CLEAR_WATER) {
         this.ofClearWater = !this.ofClearWater;
         this.updateWaterOpacity();
      }

      if (options == GameSettings.Options.PROFILER) {
         this.ofProfiler = !this.ofProfiler;
      }

      if (options == GameSettings.Options.BETTER_SNOW) {
         this.ofBetterSnow = !this.ofBetterSnow;
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.SWAMP_COLORS) {
         this.ofSwampColors = !this.ofSwampColors;
         CustomColors.updateUseDefaultGrassFoliageColors();
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.RANDOM_MOBS) {
         this.ofRandomEntities = !this.ofRandomEntities;
         RandomEntities.update();
      }

      if (options == GameSettings.Options.SMOOTH_BIOMES) {
         this.ofSmoothBiomes = !this.ofSmoothBiomes;
         CustomColors.updateUseDefaultGrassFoliageColors();
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.CUSTOM_FONTS) {
         this.ofCustomFonts = !this.ofCustomFonts;
         this.mc.fontRendererObj.onResourceManagerReload(Config.getResourceManager());
         this.mc.fontRenderer.onResourceManagerReload(Config.getResourceManager());
      }

      if (options == GameSettings.Options.CUSTOM_COLORS) {
         this.ofCustomColors = !this.ofCustomColors;
         CustomColors.update();
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.CUSTOM_ITEMS) {
         this.ofCustomItems = !this.ofCustomItems;
         this.mc.refreshResources();
      }

      if (options == GameSettings.Options.CUSTOM_SKY) {
         this.ofCustomSky = !this.ofCustomSky;
         CustomSky.update();
      }

      if (options == GameSettings.Options.SHOW_CAPES) {
         this.ofShowCapes = !this.ofShowCapes;
      }

      if (options == GameSettings.Options.NATURAL_TEXTURES) {
         this.ofNaturalTextures = !this.ofNaturalTextures;
         NaturalTextures.update();
         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.FAST_MATH) {
         this.ofFastMath = !this.ofFastMath;
         MathHelper.fastMath = this.ofFastMath;
      }

      if (options == GameSettings.Options.TRANSLUCENT_BLOCKS) {
         if (this.ofTranslucentBlocks == 0) {
            this.ofTranslucentBlocks = 1;
         } else if (this.ofTranslucentBlocks == 1) {
            this.ofTranslucentBlocks = 2;
         } else if (this.ofTranslucentBlocks == 2) {
            this.ofTranslucentBlocks = 0;
         } else {
            this.ofTranslucentBlocks = 0;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.LAZY_CHUNK_LOADING) {
         this.ofLazyChunkLoading = !this.ofLazyChunkLoading;
         Config.updateAvailableProcessors();
         if (!Config.isSingleProcessor()) {
            this.ofLazyChunkLoading = false;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (options == GameSettings.Options.FULLSCREEN_MODE) {
         List list = Arrays.asList(Config.getDisplayModeNames());
         if (this.ofFullscreenMode.equals("Default")) {
            this.ofFullscreenMode = (String)list.get(0);
         } else {
            int n2 = list.indexOf(this.ofFullscreenMode);
            if (n2 < 0) {
               this.ofFullscreenMode = "Default";
            } else if (++n2 >= list.size()) {
               this.ofFullscreenMode = "Default";
            } else {
               this.ofFullscreenMode = (String)list.get(n2);
            }
         }
      }

      if (options == GameSettings.Options.DYNAMIC_FOV) {
         this.ofDynamicFov = !this.ofDynamicFov;
      }

      if (options == GameSettings.Options.DYNAMIC_LIGHTS) {
         this.ofDynamicLights = cycleValue(this.ofDynamicLights, OF_DYNAMIC_LIGHTS);
         DynamicLights.removeLights(this.mc.renderGlobal);
      }

      if (options == GameSettings.Options.HELD_ITEM_TOOLTIPS) {
         this.heldItemTooltips = !this.heldItemTooltips;
      }
   }

   public void updateVSync() {
      Display.setVSyncEnabled(this.enableVsync);
   }

   public int getNumber() {
      if (!Novoline.getInstance().isNotInitialized()) {
         Camera camera = Modules.CAMERA.getModule();
         TargetStrafe module = Modules.TARGETSTRAFE.getModule();
         if (camera.isEnabled3() || module.shouldUseThirdPerson()) {
            return 1;
         }
      }

      return this.intValue4;
   }

   public float getOptionFloatValue(GameSettings.Options options) {
      return options == GameSettings.Options.CLOUD_HEIGHT
         ? this.ofCloudsHeight
         : (
            options == GameSettings.Options.AO_LEVEL
               ? this.ofAoLevel
               : (
                  options == GameSettings.Options.AA_LEVEL
                     ? this.ofAaLevel
                     : (
                        options == GameSettings.Options.AF_LEVEL
                           ? this.ofAfLevel
                           : (
                              options == GameSettings.Options.MIPMAP_TYPE
                                 ? this.ofMipmapType
                                 : (
                                    options == GameSettings.Options.FRAMERATE_LIMIT
                                       ? (
                                          this.limitFramerate == GameSettings.Options.FRAMERATE_LIMIT.getValueMax() && this.enableVsync
                                             ? 0.0F
                                             : this.limitFramerate
                                       )
                                       : (
                                          options == GameSettings.Options.FOV
                                             ? this.fovSetting
                                             : (
                                                options == GameSettings.Options.GAMMA
                                                   ? this.gammaSetting
                                                   : (
                                                      options == GameSettings.Options.SATURATION
                                                         ? this.saturation
                                                         : (
                                                            options == GameSettings.Options.SENSITIVITY
                                                               ? this.mouseSensitivity
                                                               : (
                                                                  options == GameSettings.Options.CHAT_OPACITY
                                                                     ? this.chatOpacity
                                                                     : (
                                                                        options == GameSettings.Options.CHAT_HEIGHT_FOCUSED
                                                                           ? this.chatHeightFocused
                                                                           : (
                                                                              options == GameSettings.Options.CHAT_HEIGHT_UNFOCUSED
                                                                                 ? this.chatHeightUnfocused
                                                                                 : (
                                                                                    options == GameSettings.Options.CHAT_SCALE
                                                                                       ? this.chatScale
                                                                                       : (
                                                                                          options == GameSettings.Options.CHAT_WIDTH
                                                                                             ? this.chatWidth
                                                                                             : (
                                                                                                options == GameSettings.Options.FRAMERATE_LIMIT
                                                                                                   ? this.limitFramerate
                                                                                                   : (
                                                                                                      options == GameSettings.Options.MIPMAP_LEVELS
                                                                                                         ? this.mipmapLevels
                                                                                                         : (
                                                                                                            options == GameSettings.Options.RENDER_DISTANCE
                                                                                                               ? this.renderDistanceChunks
                                                                                                               : (
                                                                                                                  options
                                                                                                                        == GameSettings.Options.STREAM_BYTES_PER_PIXEL
                                                                                                                     ? this.streamBytesPerPixel
                                                                                                                     : (
                                                                                                                        options
                                                                                                                              == GameSettings.Options.STREAM_VOLUME_MIC
                                                                                                                           ? this.streamMicVolume
                                                                                                                           : (
                                                                                                                              options
                                                                                                                                    == GameSettings.Options.STREAM_VOLUME_SYSTEM
                                                                                                                                 ? this.streamGameVolume
                                                                                                                                 : (
                                                                                                                                    options
                                                                                                                                          == GameSettings.Options.STREAM_KBPS
                                                                                                                                       ? this.streamKbps
                                                                                                                                       : (
                                                                                                                                          options
                                                                                                                                                == GameSettings.Options.STREAM_FPS
                                                                                                                                             ? this.streamFps
                                                                                                                                             : 0.0F
                                                                                                                                       )
                                                                                                                                 )
                                                                                                                           )
                                                                                                                     )
                                                                                                               )
                                                                                                         )
                                                                                                   )
                                                                                             )
                                                                                       )
                                                                                 )
                                                                           )
                                                                     )
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public void sendSettingsToServer() {
      if (this.mc.thePlayer != null) {
         int n = 0;

         for (Object object : this.setModelParts) {
            n |= ((EnumPlayerModelParts)object).getPartMask();
         }

         this.mc
            .thePlayer
            .sendQueue
            .addToSendQueue(new C15PacketClientSettings(this.language, this.renderDistanceChunks, this.chatVisibility, this.chatColours, n));
      }
   }

   public float getSoundLevel(SoundCategory soundCategory) {
      return this.mapSoundLevels.containsKey(soundCategory) ? (Float)this.mapSoundLevels.get(soundCategory) : 1.0F;
   }

   public void setModelPartEnabled(EnumPlayerModelParts enumPlayerModelParts, boolean flag) {
      if (flag) {
         this.setModelParts.add(enumPlayerModelParts);
      } else {
         this.setModelParts.remove(enumPlayerModelParts);
      }

      this.sendSettingsToServer();
   }

   public void loadOfOptions() {
      try {
         File file = this.optionsFileOF;
         if (!file.exists()) {
            file = this.optionsFile;
         }

         if (!file.exists()) {
            return;
         }

         BufferedReader bufferedReader = new BufferedReader(new FileReader(file));

         String string;
         while ((string = bufferedReader.readLine()) != null) {
            try {
               String[] stringArray = string.split(":");
               if (stringArray[0].equals("ofRenderDistanceChunks") && stringArray.length >= 2) {
                  this.renderDistanceChunks = Integer.parseInt(stringArray[1]);
                  this.renderDistanceChunks = Config.limit(this.renderDistanceChunks, 2, 32);
               }

               if (stringArray[0].equals("ofFogType") && stringArray.length >= 2) {
                  this.ofFogType = Integer.parseInt(stringArray[1]);
                  this.ofFogType = Config.limit(this.ofFogType, 1, 3);
               }

               if (stringArray[0].equals("ofFogStart") && stringArray.length >= 2) {
                  this.ofFogStart = Float.parseFloat(stringArray[1]);
                  if (this.ofFogStart < 0.2F) {
                     this.ofFogStart = 0.2F;
                  }

                  if (this.ofFogStart > 0.81F) {
                     this.ofFogStart = 0.8F;
                  }
               }

               if (stringArray[0].equals("ofMipmapType") && stringArray.length >= 2) {
                  this.ofMipmapType = Integer.parseInt(stringArray[1]);
                  this.ofMipmapType = Config.limit(this.ofMipmapType, 0, 3);
               }

               if (stringArray[0].equals("ofOcclusionFancy") && stringArray.length >= 2) {
                  this.ofOcclusionFancy = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSmoothFps") && stringArray.length >= 2) {
                  this.ofSmoothFps = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSmoothWorld") && stringArray.length >= 2) {
                  this.ofSmoothWorld = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAoLevel") && stringArray.length >= 2) {
                  this.ofAoLevel = Float.parseFloat(stringArray[1]);
                  this.ofAoLevel = Config.limit(this.ofAoLevel, 0.0F, 1.0F);
               }

               if (stringArray[0].equals("ofClouds") && stringArray.length >= 2) {
                  this.ofClouds = Integer.parseInt(stringArray[1]);
                  this.ofClouds = Config.limit(this.ofClouds, 0, 3);
                  this.updateRenderClouds();
               }

               if (stringArray[0].equals("ofCloudsHeight") && stringArray.length >= 2) {
                  this.ofCloudsHeight = Float.parseFloat(stringArray[1]);
                  this.ofCloudsHeight = Config.limit(this.ofCloudsHeight, 0.0F, 1.0F);
               }

               if (stringArray[0].equals("ofTrees") && stringArray.length >= 2) {
                  this.ofTrees = Integer.parseInt(stringArray[1]);
                  this.ofTrees = clampToAllowedValues(this.ofTrees, OF_TREES_VALUES);
               }

               if (stringArray[0].equals("ofDroppedItems") && stringArray.length >= 2) {
                  this.ofDroppedItems = Integer.parseInt(stringArray[1]);
                  this.ofDroppedItems = Config.limit(this.ofDroppedItems, 0, 2);
               }

               if (stringArray[0].equals("ofRain") && stringArray.length >= 2) {
                  this.ofRain = Integer.parseInt(stringArray[1]);
                  this.ofRain = Config.limit(this.ofRain, 0, 3);
               }

               if (stringArray[0].equals("ofAnimatedWater") && stringArray.length >= 2) {
                  this.ofAnimatedWater = Integer.parseInt(stringArray[1]);
                  this.ofAnimatedWater = Config.limit(this.ofAnimatedWater, 0, 2);
               }

               if (stringArray[0].equals("ofAnimatedLava") && stringArray.length >= 2) {
                  this.ofAnimatedLava = Integer.parseInt(stringArray[1]);
                  this.ofAnimatedLava = Config.limit(this.ofAnimatedLava, 0, 2);
               }

               if (stringArray[0].equals("ofAnimatedFire") && stringArray.length >= 2) {
                  this.ofAnimatedFire = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedPortal") && stringArray.length >= 2) {
                  this.ofAnimatedPortal = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedRedstone") && stringArray.length >= 2) {
                  this.ofAnimatedRedstone = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedExplosion") && stringArray.length >= 2) {
                  this.ofAnimatedExplosion = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedFlame") && stringArray.length >= 2) {
                  this.ofAnimatedFlame = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedSmoke") && stringArray.length >= 2) {
                  this.ofAnimatedSmoke = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofVoidParticles") && stringArray.length >= 2) {
                  this.ofVoidParticles = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofWaterParticles") && stringArray.length >= 2) {
                  this.ofWaterParticles = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofPortalParticles") && stringArray.length >= 2) {
                  this.ofPortalParticles = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofPotionParticles") && stringArray.length >= 2) {
                  this.ofPotionParticles = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofFireworkParticles") && stringArray.length >= 2) {
                  this.ofFireworkParticles = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofDrippingWaterLava") && stringArray.length >= 2) {
                  this.ofDrippingWaterLava = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedTerrain") && stringArray.length >= 2) {
                  this.ofAnimatedTerrain = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAnimatedTextures") && stringArray.length >= 2) {
                  this.ofAnimatedTextures = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofRainSplash") && stringArray.length >= 2) {
                  this.ofRainSplash = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofLagometer") && stringArray.length >= 2) {
                  this.ofLagometer = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofShowFps") && stringArray.length >= 2) {
                  this.ofShowFps = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofAutoSaveTicks") && stringArray.length >= 2) {
                  this.ofAutoSaveTicks = Integer.parseInt(stringArray[1]);
                  this.ofAutoSaveTicks = Config.limit(this.ofAutoSaveTicks, 40, 40000);
               }

               if (stringArray[0].equals("ofBetterGrass") && stringArray.length >= 2) {
                  this.ofBetterGrass = Integer.parseInt(stringArray[1]);
                  this.ofBetterGrass = Config.limit(this.ofBetterGrass, 1, 3);
               }

               if (stringArray[0].equals("ofConnectedTextures") && stringArray.length >= 2) {
                  this.ofConnectedTextures = Integer.parseInt(stringArray[1]);
                  this.ofConnectedTextures = Config.limit(this.ofConnectedTextures, 1, 3);
               }

               if (stringArray[0].equals("ofWeather") && stringArray.length >= 2) {
                  this.ofWeather = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSky") && stringArray.length >= 2) {
                  this.ofSky = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofStars") && stringArray.length >= 2) {
                  this.ofStars = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSunMoon") && stringArray.length >= 2) {
                  this.ofSunMoon = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofVignette") && stringArray.length >= 2) {
                  this.ofVignette = Integer.parseInt(stringArray[1]);
                  this.ofVignette = Config.limit(this.ofVignette, 0, 2);
               }

               if (stringArray[0].equals("ofChunkUpdates") && stringArray.length >= 2) {
                  this.ofChunkUpdates = Integer.parseInt(stringArray[1]);
                  this.ofChunkUpdates = Config.limit(this.ofChunkUpdates, 1, 5);
               }

               if (stringArray[0].equals("ofChunkUpdatesDynamic") && stringArray.length >= 2) {
                  this.ofChunkUpdatesDynamic = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofTime") && stringArray.length >= 2) {
                  this.ofTime = Integer.parseInt(stringArray[1]);
                  this.ofTime = Config.limit(this.ofTime, 0, 2);
               }

               if (stringArray[0].equals("ofClearWater") && stringArray.length >= 2) {
                  this.ofClearWater = Boolean.parseBoolean(stringArray[1]);
                  this.updateWaterOpacity();
               }

               if (stringArray[0].equals("ofAaLevel") && stringArray.length >= 2) {
                  this.ofAaLevel = Integer.parseInt(stringArray[1]);
                  this.ofAaLevel = Config.limit(this.ofAaLevel, 0, 16);
               }

               if (stringArray[0].equals("ofAfLevel") && stringArray.length >= 2) {
                  this.ofAfLevel = Integer.parseInt(stringArray[1]);
                  this.ofAfLevel = Config.limit(this.ofAfLevel, 1, 16);
               }

               if (stringArray[0].equals("ofProfiler") && stringArray.length >= 2) {
                  this.ofProfiler = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofBetterSnow") && stringArray.length >= 2) {
                  this.ofBetterSnow = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSwampColors") && stringArray.length >= 2) {
                  this.ofSwampColors = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofRandomMobs") && stringArray.length >= 2) {
                  this.ofRandomEntities = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofSmoothBiomes") && stringArray.length >= 2) {
                  this.ofSmoothBiomes = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofCustomFonts") && stringArray.length >= 2) {
                  this.ofCustomFonts = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofCustomColors") && stringArray.length >= 2) {
                  this.ofCustomColors = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofCustomItems") && stringArray.length >= 2) {
                  this.ofCustomItems = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofCustomSky") && stringArray.length >= 2) {
                  this.ofCustomSky = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofShowCapes") && stringArray.length >= 2) {
                  this.ofShowCapes = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofNaturalTextures") && stringArray.length >= 2) {
                  this.ofNaturalTextures = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofLazyChunkLoading") && stringArray.length >= 2) {
                  this.ofLazyChunkLoading = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofDynamicFov") && stringArray.length >= 2) {
                  this.ofDynamicFov = Boolean.parseBoolean(stringArray[1]);
               }

               if (stringArray[0].equals("ofDynamicLights") && stringArray.length >= 2) {
                  this.ofDynamicLights = Integer.parseInt(stringArray[1]);
                  this.ofDynamicLights = clampToAllowedValues(this.ofDynamicLights, OF_DYNAMIC_LIGHTS);
               }

               if (stringArray[0].equals("ofFullscreenMode") && stringArray.length >= 2) {
                  this.ofFullscreenMode = stringArray[1];
               }

               if (stringArray[0].equals("ofFastMath") && stringArray.length >= 2) {
                  this.ofFastMath = Boolean.parseBoolean(stringArray[1]);
                  MathHelper.fastMath = this.ofFastMath;
               }

               if (stringArray[0].equals("ofTranslucentBlocks") && stringArray.length >= 2) {
                  this.ofTranslucentBlocks = Integer.parseInt(stringArray[1]);
                  this.ofTranslucentBlocks = Config.limit(this.ofTranslucentBlocks, 0, 2);
               }

               if (stringArray[0].equals("key_" + this.ofKeyBindZoom.getKeyDescription())) {
                  this.ofKeyBindZoom.setKeyCode(Integer.parseInt(stringArray[1]));
               }
            } catch (Exception exception) {
               Config.handleText("Skipping bad option: " + string);
               this.mc.getLogger().error(exception);
            }
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         bufferedReader.close();
      } catch (Exception exception2) {
         Config.warn("Failed to load options");
         exception2.printStackTrace();
      }
   }

   public static boolean isKeyDown(KeyBinding keyBinding) {
      int keyCode = keyBinding.getKeyCode();
      return keyCode >= -100
         && keyCode <= 255
         && keyBinding.getKeyCode() != 0
         && (keyBinding.getKeyCode() < 0 ? Mouse.isButtonDown(keyBinding.getKeyCode() + 100) : Keyboard.isKeyDown(keyBinding.getKeyCode()));
   }

   public void setAllAnimations(boolean flag) {
      int n = flag ? 0 : 2;
      this.ofAnimatedWater = n;
      this.ofAnimatedLava = n;
      this.ofAnimatedFire = flag;
      this.ofAnimatedPortal = flag;
      this.ofAnimatedRedstone = flag;
      this.ofAnimatedExplosion = flag;
      this.ofAnimatedFlame = flag;
      this.ofAnimatedSmoke = flag;
      this.ofVoidParticles = flag;
      this.ofWaterParticles = flag;
      this.ofRainSplash = flag;
      this.ofPortalParticles = flag;
      this.ofPotionParticles = flag;
      this.ofFireworkParticles = flag;
      this.particleSetting = flag ? 0 : 2;
      this.ofDrippingWaterLava = flag;
      this.ofAnimatedTerrain = flag;
      this.ofAnimatedTextures = flag;
   }

   public static enum Options {
      INVERT_MOUSE("INVERT_MOUSE", "options.invertMouse", false, true),
      SENSITIVITY("SENSITIVITY", "options.sensitivity", true, false),
      FOV("FOV", "options.fov", true, false, 30.0F, 110.0F, 1.0F),
      GAMMA("GAMMA", "options.gamma", true, false),
      SATURATION("SATURATION", "options.saturation", true, false),
      RENDER_DISTANCE("RENDER_DISTANCE", "options.renderDistance", true, false, 2.0F, 16.0F, 1.0F),
      VIEW_BOBBING("VIEW_BOBBING", "options.viewBobbing", false, true),
      ANAGLYPH("ANAGLYPH", "options.anaglyph", false, true),
      FRAMERATE_LIMIT("FRAMERATE_LIMIT", "options.framerateLimit", true, false, 0.0F, 260.0F, 5.0F),
      FBO_ENABLE("FBO_ENABLE", "options.fboEnable", false, true),
      RENDER_CLOUDS("RENDER_CLOUDS", "options.renderClouds", false, false),
      GRAPHICS("GRAPHICS", "options.graphics", false, false),
      AMBIENT_OCCLUSION("AMBIENT_OCCLUSION", "options.ao", false, false),
      GUI_SCALE("GUI_SCALE", "options.guiScale", false, false),
      PARTICLES("PARTICLES", "options.particles", false, false),
      CHAT_VISIBILITY("CHAT_VISIBILITY", "options.chat.visibility", false, false),
      CHAT_COLOR("CHAT_COLOR", "options.chat.color", false, true),
      CHAT_LINKS("CHAT_LINKS", "options.chat.links", false, true),
      CHAT_OPACITY("CHAT_OPACITY", "options.chat.opacity", true, false),
      CHAT_LINKS_PROMPT("CHAT_LINKS_PROMPT", "options.chat.links.prompt", false, true),
      SNOOPER_ENABLED("SNOOPER_ENABLED", "options.snooper", false, true),
      USE_FULLSCREEN("USE_FULLSCREEN", "options.fullscreen", false, true),
      ENABLE_VSYNC("ENABLE_VSYNC", "options.vsync", false, true),
      USE_VBO("USE_VBO", "options.vbo", false, true),
      TOUCHSCREEN("TOUCHSCREEN", "options.touchscreen", false, true),
      CHAT_SCALE("CHAT_SCALE", "options.chat.scale", true, false),
      CHAT_WIDTH("CHAT_WIDTH", "options.chat.width", true, false),
      CHAT_HEIGHT_FOCUSED("CHAT_HEIGHT_FOCUSED", "options.chat.height.focused", true, false),
      CHAT_HEIGHT_UNFOCUSED("CHAT_HEIGHT_UNFOCUSED", "options.chat.height.unfocused", true, false),
      MIPMAP_LEVELS("MIPMAP_LEVELS", "options.mipmapLevels", true, false, 0.0F, 4.0F, 1.0F),
      FORCE_UNICODE_FONT("FORCE_UNICODE_FONT", "options.forceUnicodeFont", false, true),
      STREAM_BYTES_PER_PIXEL("STREAM_BYTES_PER_PIXEL", "options.stream.bytesPerPixel", true, false),
      STREAM_VOLUME_MIC("STREAM_VOLUME_MIC", "options.stream.micVolumne", true, false),
      STREAM_VOLUME_SYSTEM("STREAM_VOLUME_SYSTEM", "options.stream.systemVolume", true, false),
      STREAM_KBPS("STREAM_KBPS", "options.stream.kbps", true, false),
      STREAM_FPS("STREAM_FPS", "options.stream.fps", true, false),
      STREAM_COMPRESSION("STREAM_COMPRESSION", "options.stream.compression", false, false),
      STREAM_SEND_METADATA("STREAM_SEND_METADATA", "options.stream.sendMetadata", false, true),
      STREAM_CHAT_ENABLED("STREAM_CHAT_ENABLED", "options.stream.chat.enabled", false, false),
      STREAM_CHAT_USER_FILTER("STREAM_CHAT_USER_FILTER", "options.stream.chat.userFilter", false, false),
      STREAM_MIC_TOGGLE_BEHAVIOR("STREAM_MIC_TOGGLE_BEHAVIOR", "options.stream.micToggleBehavior", false, false),
      BLOCK_ALTERNATIVES("BLOCK_ALTERNATIVES", "options.blockAlternatives", false, true),
      REDUCED_DEBUG_INFO("REDUCED_DEBUG_INFO", "options.reducedDebugInfo", false, true),
      ENTITY_SHADOWS("ENTITY_SHADOWS", "options.entityShadows", false, true),
      FOG_FANCY("", "of.options.FOG_FANCY", false, false),
      FOG_START("", "of.options.FOG_START", false, false),
      MIPMAP_TYPE("", "of.options.MIPMAP_TYPE", true, false, 0.0F, 3.0F, 1.0F),
      SMOOTH_FPS("", "of.options.SMOOTH_FPS", false, false),
      CLOUDS("", "of.options.CLOUDS", false, false),
      CLOUD_HEIGHT("", "of.options.CLOUD_HEIGHT", true, false),
      TREES("", "of.options.TREES", false, false),
      RAIN("", "of.options.RAIN", false, false),
      ANIMATED_WATER("", "of.options.ANIMATED_WATER", false, false),
      ANIMATED_LAVA("", "of.options.ANIMATED_LAVA", false, false),
      ANIMATED_FIRE("", "of.options.ANIMATED_FIRE", false, false),
      ANIMATED_PORTAL("", "of.options.ANIMATED_PORTAL", false, false),
      AO_LEVEL("", "of.options.AO_LEVEL", true, false),
      LAGOMETER("", "of.options.LAGOMETER", false, false),
      SHOW_FPS("", "of.options.SHOW_FPS", false, false),
      AUTOSAVE_TICKS("", "of.options.AUTOSAVE_TICKS", false, false),
      BETTER_GRASS("", "of.options.BETTER_GRASS", false, false),
      ANIMATED_REDSTONE("", "of.options.ANIMATED_REDSTONE", false, false),
      ANIMATED_EXPLOSION("", "of.options.ANIMATED_EXPLOSION", false, false),
      ANIMATED_FLAME("", "of.options.ANIMATED_FLAME", false, false),
      ANIMATED_SMOKE("", "of.options.ANIMATED_SMOKE", false, false),
      WEATHER("", "of.options.WEATHER", false, false),
      SKY("", "of.options.SKY", false, false),
      STARS("", "of.options.STARS", false, false),
      SUN_MOON("", "of.options.SUN_MOON", false, false),
      VIGNETTE("", "of.options.VIGNETTE", false, false),
      CHUNK_UPDATES("", "of.options.CHUNK_UPDATES", false, false),
      CHUNK_UPDATES_DYNAMIC("", "of.options.CHUNK_UPDATES_DYNAMIC", false, false),
      TIME("", "of.options.TIME", false, false),
      CLEAR_WATER("", "of.options.CLEAR_WATER", false, false),
      SMOOTH_WORLD("", "of.options.SMOOTH_WORLD", false, false),
      VOID_PARTICLES("", "of.options.VOID_PARTICLES", false, false),
      WATER_PARTICLES("", "of.options.WATER_PARTICLES", false, false),
      RAIN_SPLASH("", "of.options.RAIN_SPLASH", false, false),
      PORTAL_PARTICLES("", "of.options.PORTAL_PARTICLES", false, false),
      POTION_PARTICLES("", "of.options.POTION_PARTICLES", false, false),
      FIREWORK_PARTICLES("", "of.options.FIREWORK_PARTICLES", false, false),
      PROFILER("", "of.options.PROFILER", false, false),
      DRIPPING_WATER_LAVA("", "of.options.DRIPPING_WATER_LAVA", false, false),
      BETTER_SNOW("", "of.options.BETTER_SNOW", false, false),
      FULLSCREEN_MODE("", "of.options.FULLSCREEN_MODE", false, false),
      ANIMATED_TERRAIN("", "of.options.ANIMATED_TERRAIN", false, false),
      SWAMP_COLORS("", "of.options.SWAMP_COLORS", false, false),
      RANDOM_MOBS("", "of.options.RANDOM_MOBS", false, false),
      SMOOTH_BIOMES("", "of.options.SMOOTH_BIOMES", false, false),
      CUSTOM_FONTS("", "of.options.CUSTOM_FONTS", false, false),
      CUSTOM_COLORS("", "of.options.CUSTOM_COLORS", false, false),
      SHOW_CAPES("", "of.options.SHOW_CAPES", false, false),
      CONNECTED_TEXTURES("", "of.options.CONNECTED_TEXTURES", false, false),
      CUSTOM_ITEMS("", "of.options.CUSTOM_ITEMS", false, false),
      AA_LEVEL("", "of.options.AA_LEVEL", true, false, 0.0F, 16.0F, 1.0F),
      AF_LEVEL("", "of.options.AF_LEVEL", true, false, 1.0F, 16.0F, 1.0F),
      ANIMATED_TEXTURES("", "of.options.ANIMATED_TEXTURES", false, false),
      NATURAL_TEXTURES("", "of.options.NATURAL_TEXTURES", false, false),
      HELD_ITEM_TOOLTIPS("", "of.options.HELD_ITEM_TOOLTIPS", false, false),
      DROPPED_ITEMS("", "of.options.DROPPED_ITEMS", false, false),
      LAZY_CHUNK_LOADING("", "of.options.LAZY_CHUNK_LOADING", false, false),
      CUSTOM_SKY("", "of.options.CUSTOM_SKY", false, false),
      FAST_MATH("", "of.options.FAST_MATH", false, false),
      TRANSLUCENT_BLOCKS("", "of.options.TRANSLUCENT_BLOCKS", false, false),
      DYNAMIC_FOV("", "of.options.DYNAMIC_FOV", false, false),
      DYNAMIC_LIGHTS("", "of.options.DYNAMIC_LIGHTS", false, false);

      private static final GameSettings.Options[] $VALUES2 = new GameSettings.Options[]{
         INVERT_MOUSE,
         SENSITIVITY,
         FOV,
         GAMMA,
         SATURATION,
         RENDER_DISTANCE,
         VIEW_BOBBING,
         ANAGLYPH,
         FRAMERATE_LIMIT,
         FBO_ENABLE,
         RENDER_CLOUDS,
         GRAPHICS,
         AMBIENT_OCCLUSION,
         GUI_SCALE,
         PARTICLES,
         CHAT_VISIBILITY,
         CHAT_COLOR,
         CHAT_LINKS,
         CHAT_OPACITY,
         CHAT_LINKS_PROMPT,
         SNOOPER_ENABLED,
         USE_FULLSCREEN,
         ENABLE_VSYNC,
         USE_VBO,
         TOUCHSCREEN,
         CHAT_SCALE,
         CHAT_WIDTH,
         CHAT_HEIGHT_FOCUSED,
         CHAT_HEIGHT_UNFOCUSED,
         MIPMAP_LEVELS,
         FORCE_UNICODE_FONT,
         STREAM_BYTES_PER_PIXEL,
         STREAM_VOLUME_MIC,
         STREAM_VOLUME_SYSTEM,
         STREAM_KBPS,
         STREAM_FPS,
         STREAM_COMPRESSION,
         STREAM_SEND_METADATA,
         STREAM_CHAT_ENABLED,
         STREAM_CHAT_USER_FILTER,
         STREAM_MIC_TOGGLE_BEHAVIOR,
         BLOCK_ALTERNATIVES,
         REDUCED_DEBUG_INFO,
         ENTITY_SHADOWS,
         FOG_FANCY,
         FOG_START,
         MIPMAP_TYPE,
         SMOOTH_FPS,
         CLOUDS,
         CLOUD_HEIGHT,
         TREES,
         RAIN,
         ANIMATED_WATER,
         ANIMATED_LAVA,
         ANIMATED_FIRE,
         ANIMATED_PORTAL,
         AO_LEVEL,
         LAGOMETER,
         SHOW_FPS,
         AUTOSAVE_TICKS,
         BETTER_GRASS,
         ANIMATED_REDSTONE,
         ANIMATED_EXPLOSION,
         ANIMATED_FLAME,
         ANIMATED_SMOKE,
         WEATHER,
         SKY,
         STARS,
         SUN_MOON,
         VIGNETTE,
         CHUNK_UPDATES,
         CHUNK_UPDATES_DYNAMIC,
         TIME,
         CLEAR_WATER,
         SMOOTH_WORLD,
         VOID_PARTICLES,
         WATER_PARTICLES,
         RAIN_SPLASH,
         PORTAL_PARTICLES,
         POTION_PARTICLES,
         FIREWORK_PARTICLES,
         PROFILER,
         DRIPPING_WATER_LAVA,
         BETTER_SNOW,
         FULLSCREEN_MODE,
         ANIMATED_TERRAIN,
         SWAMP_COLORS,
         RANDOM_MOBS,
         SMOOTH_BIOMES,
         CUSTOM_FONTS,
         CUSTOM_COLORS,
         SHOW_CAPES,
         CONNECTED_TEXTURES,
         CUSTOM_ITEMS,
         AA_LEVEL,
         AF_LEVEL,
         ANIMATED_TEXTURES,
         NATURAL_TEXTURES,
         HELD_ITEM_TOOLTIPS,
         DROPPED_ITEMS,
         LAZY_CHUNK_LOADING,
         CUSTOM_SKY,
         FAST_MATH,
         TRANSLUCENT_BLOCKS,
         DYNAMIC_FOV,
         DYNAMIC_LIGHTS
      };
      private final float valueStep;
      private final boolean enumBoolean;
      private final boolean enumFloat;
      private float valueMax;
      private final float valueMin;
      private final String enumString;

      public float snapToStep(float f) {
         if (this.valueStep > 0.0F) {
            f = this.valueStep * Math.round(f / this.valueStep);
         }

         return f;
      }

      public int returnEnumOrdinal() {
         return this.ordinal();
      }

      public static float valueMaxOf(GameSettings.Options options) {
         return options.valueMax;
      }

      public String getEnumString() {
         return this.enumString;
      }

      public float denormalizeValue(float f) {
         return this.snapToStepClamp(this.valueMin + (this.valueMax - this.valueMin) * MathHelper.clamp_float(f, 0.0F, 1.0F));
      }

      public float normalizeValue(float f) {
         return MathHelper.clamp_float((this.snapToStepClamp(f) - this.valueMin) / (this.valueMax - this.valueMin), 0.0F, 1.0F);
      }

      public static float valueMinOf(GameSettings.Options options) {
         return options.valueMin;
      }

      public float getValueMax() {
         return this.valueMax;
      }

      private Options(String string, String enumString, boolean enumFloat, boolean enumBoolean) {
         this(string, enumString, enumFloat, enumBoolean, 0.0F, 1.0F, 0.0F);
      }

      private Options(String string, String enumString, boolean enumFloat, boolean enumBoolean, float valueMin, float valueMax, float valueStep) {
         this.enumString = enumString;
         this.enumFloat = enumFloat;
         this.enumBoolean = enumBoolean;
         this.valueMin = valueMin;
         this.valueMax = valueMax;
         this.valueStep = valueStep;
      }

      public static GameSettings.Options getEnumOptions(int n) {
         for (GameSettings.Options options : values()) {
            if (options.returnEnumOrdinal() == n) {
               return options;
            }
         }

         return null;
      }

      public boolean getEnumBoolean() {
         return this.enumBoolean;
      }

      public void setValueMax(float f) {
         this.valueMax = f;
      }

      public float snapToStepClamp(float f) {
         f = this.snapToStep(f);
         return MathHelper.clamp_float(f, this.valueMin, this.valueMax);
      }

      public boolean getEnumFloat() {
         return this.enumFloat;
      }
   }

   public static final class SwitchMap1 {
      public static final int[] $SwitchMap$net$minecraft$client$settings$GameSettings$Options = new int[GameSettings.Options.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.INVERT_MOUSE.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.VIEW_BOBBING.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.ANAGLYPH.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.FBO_ENABLE.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError4) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.CHAT_COLOR.ordinal()] = 5;
         } catch (NoSuchFieldError noSuchFieldError5) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.CHAT_LINKS.ordinal()] = 6;
         } catch (NoSuchFieldError noSuchFieldError6) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.CHAT_LINKS_PROMPT.ordinal()] = 7;
         } catch (NoSuchFieldError noSuchFieldError7) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.SNOOPER_ENABLED.ordinal()] = 8;
         } catch (NoSuchFieldError noSuchFieldError8) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.USE_FULLSCREEN.ordinal()] = 9;
         } catch (NoSuchFieldError noSuchFieldError9) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.ENABLE_VSYNC.ordinal()] = 10;
         } catch (NoSuchFieldError noSuchFieldError10) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.USE_VBO.ordinal()] = 11;
         } catch (NoSuchFieldError noSuchFieldError11) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.TOUCHSCREEN.ordinal()] = 12;
         } catch (NoSuchFieldError noSuchFieldError12) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.STREAM_SEND_METADATA.ordinal()] = 13;
         } catch (NoSuchFieldError noSuchFieldError13) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.FORCE_UNICODE_FONT.ordinal()] = 14;
         } catch (NoSuchFieldError noSuchFieldError14) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.BLOCK_ALTERNATIVES.ordinal()] = 15;
         } catch (NoSuchFieldError noSuchFieldError15) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.REDUCED_DEBUG_INFO.ordinal()] = 16;
         } catch (NoSuchFieldError noSuchFieldError16) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.ENTITY_SHADOWS.ordinal()] = 17;
         } catch (NoSuchFieldError noSuchFieldError17) {
         }
      }
   }
}
