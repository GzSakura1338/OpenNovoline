package net.minecraft.src;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.optifine.DynamicLights;
import net.optifine.VersionCheckThread;
import net.optifine.config.GlVersion;
import net.optifine.gui.GuiMessage;
import net.optifine.reflect.Reflector;
import net.optifine.reflect.ReflectorForge;
import net.optifine.shaders.Shaders;
import net.optifine.util.DisplayModeComparator;
import net.optifine.util.TextureUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

public class Config {
   public static final String build;
   public static final String TEXT3;
   public static final String TEXT2;
   public static final String TEXT4;
   public static final String TEXT;
   private static String newRelease;
   public static String openGlVersion;
   public static String openGlRenderer;
   public static String openGlVendor;
   public static String[] openGlExtensions;
   public static GlVersion glVersion;
   public static GlVersion glslVersion;
   public static int minecraftVersionInt;
   public static boolean fancyFogAvailable;
   public static boolean occlusionAvailable;
   private static GameSettings gameSettings;
   private static Minecraft minecraft;
   private static boolean initialized;
   private static Thread minecraftThread;
   private static DisplayMode desktopDisplayMode;
   private static DisplayMode[] displayModes;
   private static int antialiasingLevel;
   private static int availableProcessors;
   public static boolean zoomMode;
   private static int texturePackClouds;
   public static boolean waterOpacityChanged;
   private static boolean fullscreenModeChecked;
   private static boolean desktopModeChecked;
   private static DefaultResourcePack defaultResourcePackLazy;
   public static final Float DEF_ALPHA_FUNC_LEVEL;
   private static final Logger LOGGER;

   public static boolean isAnimatedSmoke() {
      return gameSettings.ofAnimatedSmoke;
   }

   public static void handleInputStream(InputStream inputStream) throws IOException {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      byte[] bArray = new byte[1024];

      while (true) {
         int n = inputStream.read(bArray);
         if (n < 0) {
            inputStream.close();
            byteArrayOutputStream.toByteArray();
            return;
         }

         byteArrayOutputStream.write(bArray, 0, n);
      }
   }

   public static boolean isMinecraftThread() {
      return Thread.currentThread() == minecraftThread;
   }

   public static int getRandom(BlockPos blockPos, int n) {
      int n2 = intHash(n + 37);
      n2 = intHash(n2 + blockPos.getX());
      n2 = intHash(n2 + blockPos.getZ());
      return intHash(n2 + blockPos.getY());
   }

   public static boolean hasResource(ResourceLocation resourceLocation) {
      IResourcePack iResourcePack = getDefiningResourcePack(resourceLocation);
      return iResourcePack != null;
   }

   public static int[] addIntsToArray(int[] nArray, int[] nArray2) {
      if (nArray != null && nArray2 != null) {
         int n = nArray.length;
         int n2 = n + nArray2.length;
         int[] nArray3 = new int[n2];
         System.arraycopy(nArray, 0, nArray3, 0, n);
         System.arraycopy(nArray2, 0, nArray3, n, nArray2.length);
         return nArray3;
      } else {
         throw new NullPointerException("The given array is NULL");
      }
   }

   public static String[] getOpenGlExtensions() {
      if (openGlExtensions == null) {
         openGlExtensions = detectOpenGlExtensions();
      }

      return openGlExtensions;
   }

   public static boolean isWeatherEnabled() {
      return gameSettings.ofWeather;
   }

   public static boolean isShaders() {
      return gameSettings.ofTrees == 4;
   }

   public static boolean isAntialiasing() {
      return getAntialiasingLevel() > 0;
   }

   public static void writeFile(File file, String string) throws IOException {
      FileOutputStream fileOutputStream = new FileOutputStream(file);
      byte[] bArray = string.getBytes(StandardCharsets.US_ASCII);
      fileOutputStream.write(bArray);
      fileOutputStream.close();
   }

   public static boolean equalsOne(Object object, Object[] objectArray) {
      if (objectArray != null) {
         for (Object object2 : objectArray) {
            if (Objects.equals(object, object2)) {
               return true;
            }
         }
      }

      return false;
   }

   public static String[] readLines(InputStream inputStream) throws IOException {
      ArrayList arrayList = new ArrayList();
      InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.US_ASCII);
      BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

      while (true) {
         String string = bufferedReader.readLine();
         if (string == null) {
            return (String[])arrayList.toArray(new String[0]);
         }

         arrayList.add(string);
      }
   }

   private static String[] splitRelease(String string) {
      if (string != null && string.length() > 0) {
         Pattern pattern = Pattern.compile("([A-Z])([0-9]+)(.*)");
         Matcher matcher = pattern.matcher(string);
         if (!matcher.matches()) {
            return new String[]{"", "", ""};
         } else {
            String string2 = normalize(matcher.group(1));
            String string3 = normalize(matcher.group(2));
            String string4 = normalize(matcher.group(3));
            return new String[]{string2, string3, string4};
         }
      } else {
         return new String[]{"", "", ""};
      }
   }

   public static boolean isGeneratedWater() {
      return gameSettings.ofAnimatedWater == 1;
   }

   public static boolean isCustomColors() {
      return gameSettings.ofCustomColors;
   }

   public static ModelManager getModelManager() {
      return minecraft.getRenderItem().modelManager;
   }

   public static RenderGlobal getRenderGlobal() {
      return minecraft.renderGlobal;
   }

   public static Object[] addObjectToArray(Object[] objectArray, Object object, int n) {
      ArrayList arrayList = new ArrayList(Arrays.asList(objectArray));
      arrayList.add(n, object);
      Object[] objectArray2 = (Object[])Array.newInstance(objectArray.getClass().getComponentType(), arrayList.size());
      return arrayList.toArray(objectArray2);
   }

   public static void handleText(String string) {
      LOGGER.info("[OptiFine] " + string);
   }

   public static int getMinecraftVersionInt() {
      if (minecraftVersionInt < 0) {
         String[] stringArray = tokenize("1.8.8", ".");
         int n = 0;
         if (stringArray.length > 0) {
            n += 10000 * parseInt(stringArray[0], 0);
         }

         if (stringArray.length > 1) {
            n += 100 * parseInt(stringArray[1], 0);
         }

         if (stringArray.length > 2) {
            n += parseInt(stringArray[2], 0);
         }

         minecraftVersionInt = n;
      }

      return minecraftVersionInt;
   }

   public static boolean isAnimatedFire() {
      return gameSettings.ofAnimatedFire;
   }

   public static float getFogStart() {
      return gameSettings.ofFogStart;
   }

   public static int getUpdatesPerFrame() {
      return gameSettings.ofChunkUpdates;
   }

   public static boolean isRainFancy() {
      return gameSettings.ofRain == 0 ? gameSettings.fancyGraphics : gameSettings.ofRain == 2;
   }

   public static boolean isTranslucentBlocksFancy() {
      return gameSettings.ofTranslucentBlocks == 0 ? gameSettings.fancyGraphics : gameSettings.ofTranslucentBlocks == 2;
   }

   public static int getBitsOs() {
      String string = System.getenv("ProgramFiles(X86)");
      return string != null ? 64 : 32;
   }

   public static int getAnisotropicFilterLevel() {
      return gameSettings.ofAfLevel;
   }

   public static IResource getResource(ResourceLocation resourceLocation) throws IOException {
      return minecraft.getResourceManager().getResource(resourceLocation);
   }

   private static void run() {
      VersionCheckThread versionCheckThread = new VersionCheckThread();
      versionCheckThread.start();
   }

   public static boolean isSkyEnabled() {
      return gameSettings.ofSky;
   }

   public static boolean isCullFacesLeaves() {
      return gameSettings.ofTrees == 0 ? !gameSettings.fancyGraphics : gameSettings.ofTrees == 4;
   }

   public static boolean isMipmaps() {
      return gameSettings.mipmapLevels > 0;
   }

   public static boolean isVignetteEnabled() {
      return (!Shaders.shaderPackLoaded || Shaders.isVignette()) && (gameSettings.ofVignette == 0 ? gameSettings.fancyGraphics : gameSettings.ofVignette == 2);
   }

   public static DefaultResourcePack getDefaultResourcePack() {
      if (defaultResourcePackLazy == null) {
         Minecraft minecraft = Minecraft.getMinecraft();
         defaultResourcePackLazy = (DefaultResourcePack)Reflector.createObject6(minecraft, Reflector.reflectorField25);
         if (defaultResourcePackLazy == null) {
            ResourcePackRepository resourcePackRepository = minecraft.getResourcePackRepository();
            if (resourcePackRepository != null) {
               defaultResourcePackLazy = (DefaultResourcePack)resourcePackRepository.rprDefaultResourcePack;
            }
         }
      }

      return defaultResourcePackLazy;
   }

   public static boolean isFogOff() {
      return gameSettings.ofFogType == 3;
   }

   public static boolean hasResource(IResourceManager iResourceManager, ResourceLocation resourceLocation) {
      try {
         IResource iResource = iResourceManager.getResource(resourceLocation);
         return iResource != null;
      } catch (IOException ioException) {
         return false;
      }
   }

   public static boolean isMoonTexture() {
      return isSunMoonEnabled() && (!Shaders.shaderPackLoaded || Shaders.isMoon());
   }

   public static int getMipmapLevels() {
      return gameSettings.mipmapLevels;
   }

   static {
      build = "OptiFine_1.8.8_HD_U_H8";
      TEXT3 = "1.8.8";
      TEXT2 = "OptiFine";
      TEXT4 = "H8";
      TEXT = "HD_U";
      newRelease = null;
      openGlVersion = null;
      openGlRenderer = null;
      openGlVendor = null;
      openGlExtensions = null;
      glVersion = null;
      glslVersion = null;
      minecraftVersionInt = -1;
      fancyFogAvailable = false;
      occlusionAvailable = false;
      gameSettings = null;
      minecraft = Minecraft.getMinecraft();
      initialized = false;
      minecraftThread = null;
      desktopDisplayMode = null;
      displayModes = null;
      antialiasingLevel = 0;
      availableProcessors = 0;
      zoomMode = false;
      texturePackClouds = 0;
      waterOpacityChanged = false;
      fullscreenModeChecked = false;
      desktopModeChecked = false;
      defaultResourcePackLazy = null;
      DEF_ALPHA_FUNC_LEVEL = 0.1F;
      LOGGER = LogManager.getLogger();
   }

   public static IResourceManager getResourceManager() {
      return minecraft.getResourceManager();
   }

   private static String[] detectOpenGlExtensions() {
      try {
         GlVersion glVersion = getGlVersion();
         if (glVersion.getMajor() >= 3) {
            int n = GL11.glGetInteger(33309);
            if (n > 0) {
               String[] stringArray = new String[n];

               for (int i = 0; i < n; i++) {
                  stringArray[i] = GL30.glGetStringi(7939, i);
               }

               return stringArray;
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      try {
         String string = GL11.glGetString(7939);
         return string.split(" ");
      } catch (Exception exception2) {
         exception2.printStackTrace();
         return new String[0];
      }
   }

   public static boolean isTreesFancy() {
      return gameSettings.ofTrees == 0 ? gameSettings.fancyGraphics : gameSettings.ofTrees != 1;
   }

   public static InputStream getResourceStream(ResourceLocation resourceLocation) throws IOException {
      return getResourceStream(minecraft.getResourceManager(), resourceLocation);
   }

   private static DisplayMode[] getDisplayModes(DisplayMode[] displayModeArray, Dimension dimension) {
      ArrayList arrayList = new ArrayList();

      for (DisplayMode displayMode : displayModeArray) {
         if (displayMode.getWidth() == dimension.getWidth() && displayMode.getHeight() == dimension.getHeight()) {
            arrayList.add(displayMode);
         }
      }

      return (DisplayMode[])arrayList.toArray(new DisplayMode[0]);
   }

   public static DynamicTexture getMojangLogoTexture(DynamicTexture dynamicTexture) {
      try {
         ResourceLocation resourceLocation = new ResourceLocation("textures/gui/title/mojang.png");
         InputStream inputStream = getResourceStream(resourceLocation);
         if (inputStream == null) {
            return dynamicTexture;
         } else {
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            return bufferedImage == null ? dynamicTexture : new DynamicTexture(bufferedImage);
         }
      } catch (Exception exception) {
         warn(exception.getClass().getName() + ": " + exception.getMessage());
         return dynamicTexture;
      }
   }

   public static double limit(double d, double d2, double d3) {
      return d < d2 ? d2 : Math.min(d, d3);
   }

   public static boolean isFogFancy() {
      return isSingleProcessor() && gameSettings.ofLazyChunkLoading;
   }

   public static void handleText2(String string) {
      LOGGER.error("[OptiFine] " + string);
   }

   public static GameSettings getGameSettings() {
      return gameSettings;
   }

   public static WorldServer createWorldServer() {
      WorldClient worldClient = minecraft.theWorld;
      if (worldClient == null) {
         return null;
      } else if (!minecraft.isIntegratedServerRunning()) {
         return null;
      } else {
         IntegratedServer integratedServer = minecraft.getIntegratedServer();
         if (integratedServer == null) {
            return null;
         } else {
            WorldProvider worldProvider = worldClient.provider;
            if (worldProvider == null) {
               return null;
            } else {
               int dimensionId = worldProvider.getDimensionId();

               try {
                  return integratedServer.worldServerForDimension(dimensionId);
               } catch (NullPointerException nullPointerException) {
                  return null;
               }
            }
         }
      }
   }

   public static boolean isCloudsOff() {
      return gameSettings.ofClouds != 0
         ? gameSettings.ofClouds == 3
         : (Shaders.shaderPackLoaded && !Shaders.shaderPackClouds.isDefault() ? Shaders.shaderPackClouds.isOff() : texturePackClouds == 3);
   }

   public static float limitTo1(float f) {
      return f < 0.0F ? 0.0F : Math.min(f, 1.0F);
   }

   public static boolean between(int n, int n2, int n3) {
      return n >= n2 && n <= n3;
   }

   public static boolean parseBoolean(String string, boolean flag) {
      try {
         if (string == null) {
            return flag;
         } else {
            string = string.trim();
            return Boolean.parseBoolean(string);
         }
      } catch (NumberFormatException numberFormatException) {
         return flag;
      }
   }

   public static boolean isClearWater() {
      return gameSettings.ofClearWater;
   }

   public static boolean isCustomItems() {
      return gameSettings.ofCustomItems;
   }

   public static boolean isAntialiasingConfigured() {
      return getGameSettings().ofAaLevel > 0;
   }

   public static void initGameSettings(GameSettings gameSettings2) {
      if (gameSettings == null) {
         gameSettings = gameSettings2;
         desktopDisplayMode = Display.getDesktopDisplayMode();
         updateAvailableProcessors();
         ReflectorForge.handleString("net.optifine.ForgeSplashCompatible", Boolean.TRUE);
      }
   }

   private static String getUpdates(String string) {
      int n = string.indexOf(40);
      if (n < 0) {
         return "";
      } else {
         int n2 = string.indexOf(32, n);
         return n2 < 0 ? "" : string.substring(n + 1, n2);
      }
   }

   public static boolean isConnectedTextures() {
      return gameSettings.ofConnectedTextures != 3;
   }

   public static boolean isFogFast() {
      return gameSettings.ofFogType == 1;
   }

   public static String[] tokenize(String string, String string2) {
      StringTokenizer stringTokenizer = new StringTokenizer(string, string2);
      ArrayList arrayList = new ArrayList();

      while (stringTokenizer.hasMoreTokens()) {
         String string3 = stringTokenizer.nextToken();
         arrayList.add(string3);
      }

      return (String[])arrayList.toArray(new String[0]);
   }

   public static boolean isRainOff() {
      return gameSettings.ofRain == 3;
   }

   private static DisplayMode getDisplayMode(DisplayMode[] displayModeArray, DisplayMode displayMode) {
      if (displayMode != null) {
         for (DisplayMode displayMode2 : displayModeArray) {
            if (displayMode2.getBitsPerPixel() == displayMode.getBitsPerPixel() && displayMode2.getFrequency() == displayMode.getFrequency()) {
               return displayMode2;
            }
         }
      }

      if (displayModeArray.length <= 0) {
         return null;
      } else {
         Arrays.sort(displayModeArray, new DisplayModeComparator());
         return displayModeArray[displayModeArray.length - 1];
      }
   }

   public static boolean isEnabled13() {
      return gameSettings.ofTime == 0;
   }

   public static int compareRelease(String string, String string2) {
      String[] stringArray = splitRelease(string);
      String[] stringArray2 = splitRelease(string2);
      String string3 = stringArray[0];
      String string4 = stringArray2[0];
      if (!string3.equals(string4)) {
         return string3.compareTo(string4);
      } else {
         int n = parseInt(stringArray[1], -1);
         int n2 = parseInt(stringArray2[1], -1);
         if (n != n2) {
            return n - n2;
         } else {
            String string5 = stringArray[2];
            String string6 = stringArray2[2];
            if (!string5.equals(string6)) {
               if (string5.isEmpty()) {
                  return 1;
               }

               if (string6.isEmpty()) {
                  return -1;
               }
            }

            return string5.compareTo(string6);
         }
      }
   }

   public static TextureManager getTextureManager() {
      return minecraft.getTextureManager();
   }

   public static boolean isDynamicLights() {
      return gameSettings.ofDynamicLights != 3;
   }

   public static boolean isRandomEntities() {
      return gameSettings.ofRandomEntities;
   }

   public static boolean isCustomSky() {
      return gameSettings.ofCustomSky;
   }

   public static boolean isDynamicFov() {
      return gameSettings.ofDynamicFov;
   }

   public static DisplayMode getDisplayMode(Dimension dimension) {
      DisplayMode[] displayModes = getDisplayModes();

      for (DisplayMode displayMode : displayModes) {
         if (displayMode.getWidth() == dimension.width && displayMode.getHeight() == dimension.height) {
            return displayMode;
         }
      }

      return desktopDisplayMode;
   }

   public static float parseFloat(String string, float f) {
      try {
         if (string == null) {
            return f;
         } else {
            string = string.trim();
            return Float.parseFloat(string);
         }
      } catch (NumberFormatException numberFormatException) {
         return f;
      }
   }

   public static int getBitsJre() {
      String[] stringArray = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (String string : stringArray) {
         String string2 = System.getProperty(string);
         if (string2 != null && string2.contains("64")) {
            return 64;
         }
      }

      return 32;
   }

   public static String getOpenGlVersionString() {
      GlVersion glVersion = getGlVersion();
      return "" + glVersion.getMajor() + "." + glVersion.getMinor() + "." + glVersion.getRelease();
   }

   public static int getAvailableProcessors() {
      return availableProcessors;
   }

   public static GlVersion getGlslVersion() {
      if (glslVersion == null) {
         String string = GL11.glGetString(35724);
         glslVersion = parseGlVersion(string, null);
         if (glslVersion == null) {
            glslVersion = new GlVersion(1, 10);
         }
      }

      return glslVersion;
   }

   public static Object[] addObjectsToArray(Object[] objectArray, Object[] objectArray2) {
      if (objectArray == null) {
         throw new NullPointerException("The given array is NULL");
      } else if (objectArray2.length == 0) {
         return objectArray;
      } else {
         int n = objectArray.length;
         int n2 = n + objectArray2.length;
         Object[] objectArray3 = (Object[])Array.newInstance(objectArray.getClass().getComponentType(), n2);
         System.arraycopy(objectArray, 0, objectArray3, 0, n);
         System.arraycopy(objectArray2, 0, objectArray3, n, objectArray2.length);
         return objectArray3;
      }
   }

   public static boolean isWaterParticles() {
      return gameSettings.ofWaterParticles;
   }

   public static float getAmbientOcclusionLevel() {
      return Shaders.shaderPackLoaded && Shaders.aoLevel >= 0.0F ? Shaders.aoLevel : gameSettings.ofAoLevel;
   }

   public static void showGuiMessage(String string, String string2) {
      GuiMessage guiMessage = new GuiMessage(minecraft.currentScreen, string, string2);
      minecraft.displayGuiScreen(guiMessage);
   }

   private static void handleText(String string, int n) {
      try {
         ThreadGroup threadGroup = Thread.currentThread().getThreadGroup();
         if (threadGroup == null) {
            return;
         }

         int n2 = (threadGroup.activeCount() + 10) * 2;
         Thread[] threadArray = new Thread[n2];
         threadGroup.enumerate(threadArray, false);

         for (Thread thread : threadArray) {
            if (thread != null && thread.getName().startsWith(string)) {
               thread.setPriority(n);
            }
         }
      } catch (Throwable throwable) {
         warn(throwable.getClass().getName() + ": " + throwable.getMessage());
      }
   }

   public static DisplayMode[] getDisplayModes() {
      if (displayModes == null) {
         try {
            DisplayMode[] availableDisplayModes = Display.getAvailableDisplayModes();
            Set set = getDisplayModeDimensions(availableDisplayModes);
            ArrayList arrayList = new ArrayList();

            for (Dimension dimension : (Iterable<Dimension>) (set)) {
               DisplayMode[] displayModeArray = getDisplayModes(availableDisplayModes, dimension);
               DisplayMode displayMode = getDisplayMode(displayModeArray, desktopDisplayMode);
               if (displayMode != null) {
                  arrayList.add(displayMode);
               }
            }

            DisplayMode[] displayModeArray3 = (DisplayMode[])arrayList.toArray(new DisplayMode[0]);
            Arrays.sort(displayModeArray3, new DisplayModeComparator());
            return displayModeArray3;
         } catch (Exception exception) {
            exception.printStackTrace();
            displayModes = new DisplayMode[]{desktopDisplayMode};
         }
      }

      return displayModes;
   }

   public static void drawFps() {
      int rightClickDelayTimer = Minecraft.getMinecraft().getRightClickDelayTimer();
      String string = getUpdates(minecraft.debug);
      int countActiveRenderers = minecraft.renderGlobal.getCountActiveRenderers();
      int countEntitiesRendered = minecraft.renderGlobal.getCountEntitiesRendered();
      int countTileEntitiesRendered = minecraft.renderGlobal.getCountTileEntitiesRendered();
      String string2 = "" + rightClickDelayTimer + " fps, C: " + countActiveRenderers + ", E: " + countEntitiesRendered + "+" + countTileEntitiesRendered + ", U: " + string;
      minecraft.fontRendererObj.drawString(string2, 2.0F, 2.0F, -2039584);
   }

   public static boolean isDroppedItemsFancy() {
      return gameSettings.ofDroppedItems == 0 ? gameSettings.fancyGraphics : gameSettings.ofDroppedItems == 2;
   }

   public static boolean isVoidParticles() {
      return gameSettings.ofVoidParticles;
   }

   public static boolean isEnabled12() {
      return gameSettings.ofTime == 2;
   }

   public static boolean isBetterSnow() {
      return gameSettings.ofBetterSnow;
   }

   public static boolean isEnabled3() {
      return gameSettings.ofBetterGrass == 2;
   }

   public static void updateFramebufferSize() {
      minecraft.getFramebuffer().createBindFramebuffer(minecraft.displayWidth, minecraft.displayHeight);
      if (minecraft.entityRenderer != null) {
         minecraft.entityRenderer.updateShaderGroupSize(minecraft.displayWidth, minecraft.displayHeight);
      }
   }

   public static String[] getDisplayModeNames() {
      DisplayMode[] displayModes = getDisplayModes();
      String[] stringArray = new String[displayModes.length];

      for (int i = 0; i < displayModes.length; i++) {
         DisplayMode displayMode = displayModes[i];
         String string = "" + displayMode.getWidth() + "x" + displayMode.getHeight();
         stringArray[i] = string;
      }

      return stringArray;
   }

   public static Object[] addObjectToArray(Object[] objectArray, Object object) {
      if (objectArray == null) {
         throw new NullPointerException("The given array is NULL");
      } else {
         int n = objectArray.length;
         int n2 = n + 1;
         Object[] objectArray2 = (Object[])Array.newInstance(objectArray.getClass().getComponentType(), n2);
         System.arraycopy(objectArray, 0, objectArray2, 0, n);
         objectArray2[n] = object;
         return objectArray2;
      }
   }

   private static Set<Dimension> getDisplayModeDimensions(DisplayMode[] displayModeArray) {
      HashSet hashSet = new HashSet();

      for (DisplayMode displayMode : displayModeArray) {
         Dimension dimension = new Dimension(displayMode.getWidth(), displayMode.getHeight());
         hashSet.add(dimension);
      }

      return hashSet;
   }

   public static String arrayToString(Object[] objectArray) {
      if (objectArray == null) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder(objectArray.length * 5);

         for (int i = 0; i < objectArray.length; i++) {
            Object object = objectArray[i];
            if (i > 0) {
               stringBuilder.append(", ");
            }

            stringBuilder.append(object);
         }

         return stringBuilder.toString();
      }
   }

   public static int intHash(int n) {
      n = n ^ 61 ^ n >> 16;
      n += n << 3;
      n ^= n >> 4;
      n *= 668265261;
      return n ^ n >> 15;
   }

   public static boolean isGeneratedLava() {
      return gameSettings.ofAnimatedLava == 1;
   }

   public static int getAntialiasingLevel() {
      return antialiasingLevel;
   }

   public static Minecraft getMinecraft() {
      return minecraft;
   }

   private static ByteBuffer readIconImage(InputStream inputStream) throws IOException {
      BufferedImage bufferedImage = ImageIO.read(inputStream);
      int[] nArray = bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), null, 0, bufferedImage.getWidth());
      ByteBuffer byteBuffer = ByteBuffer.allocate(4 * nArray.length);

      for (int n : nArray) {
         byteBuffer.putInt(n << 8 | n >> 24 & 0xFF);
      }

      byteBuffer.flip();
      return byteBuffer;
   }

   public static boolean isRainSplash() {
      return gameSettings.ofRainSplash;
   }

   public static boolean isFireworkParticles() {
      return gameSettings.ofFireworkParticles;
   }

   public static void checkDisplayMode() {
      try {
         if (minecraft.isFullScreen()) {
            if (fullscreenModeChecked) {
               return;
            }

            fullscreenModeChecked = true;
            desktopModeChecked = false;
            DisplayMode displayMode = Display.getDisplayMode();
            Dimension fullscreenDimension = getFullscreenDimension();
            if (fullscreenDimension == null) {
               return;
            }

            if (displayMode.getWidth() == fullscreenDimension.width && displayMode.getHeight() == fullscreenDimension.height) {
               return;
            }

            DisplayMode displayMode2 = getDisplayMode(fullscreenDimension);
            if (displayMode2 == null) {
               return;
            }

            Display.setDisplayMode(displayMode2);
            minecraft.displayWidth = Display.getDisplayMode().getWidth();
            minecraft.displayHeight = Display.getDisplayMode().getHeight();
            if (minecraft.displayWidth <= 0) {
               minecraft.displayWidth = 1;
            }

            if (minecraft.displayHeight <= 0) {
               minecraft.displayHeight = 1;
            }

            if (minecraft.currentScreen != null) {
               ScaledResolution scaledResolution = new ScaledResolution(minecraft);
               int scaledWidth = scaledResolution.getScaledWidth();
               int scaledHeight = scaledResolution.getScaledHeight();
               minecraft.currentScreen.setWorldAndResolution(minecraft, scaledWidth, scaledHeight);
            }

            minecraft.loadingScreen = new LoadingScreenRenderer(minecraft);
            updateFramebufferSize();
            Display.setFullscreen(true);
            minecraft.gameSettings.updateVSync();
            GlStateManager.enableTexture2D();
         } else {
            if (desktopModeChecked) {
               return;
            }

            desktopModeChecked = true;
            fullscreenModeChecked = false;
            minecraft.gameSettings.updateVSync();
            Display.update();
            GlStateManager.enableTexture2D();
            Display.setResizable(false);
            Display.setResizable(true);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         gameSettings.ofFullscreenMode = "Default";
         gameSettings.saveOfOptions();
      }
   }

   public static boolean isAnimatedExplosion() {
      return gameSettings.ofAnimatedExplosion;
   }

   public static boolean isShowCapes() {
      return gameSettings.ofShowCapes;
   }

   public static boolean isFromDefaultResourcePack(ResourceLocation resourceLocation) {
      IResourcePack iResourcePack = getDefiningResourcePack(resourceLocation);
      return iResourcePack == getDefaultResourcePack();
   }

   public static void handleText3(String string) {
      int n = GL11.glGetError();
      if (n != 0) {
         String string2 = GLU.gluErrorString(n);
         handleText2("OpenGlError: " + n + " (" + string2 + "), at: " + string);
      }
   }

   public static DisplayMode getLargestDisplayMode() {
      DisplayMode[] displayModes = getDisplayModes();
      if (displayModes != null && displayModes.length >= 1) {
         DisplayMode displayMode = displayModes[displayModes.length - 1];
         return desktopDisplayMode.getWidth() > displayMode.getWidth()
            ? desktopDisplayMode
            : (desktopDisplayMode.getWidth() == displayMode.getWidth() && desktopDisplayMode.getHeight() > displayMode.getHeight() ? desktopDisplayMode : displayMode);
      } else {
         return desktopDisplayMode;
      }
   }

   public static boolean isDynamicHandLight() {
      return isDynamicLights() && (!Shaders.shaderPackLoaded || Shaders.isDynamicHandLight());
   }

   public static boolean isSwampColors() {
      return gameSettings.ofSwampColors;
   }

   public static String arrayToString(int[] nArray) {
      if (nArray == null) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder(nArray.length * 5);

         for (int i = 0; i < nArray.length; i++) {
            int n = nArray[i];
            if (i > 0) {
               stringBuilder.append(", ");
            }

            stringBuilder.append(n);
         }

         return stringBuilder.toString();
      }
   }

   public static boolean isCustomFonts() {
      return gameSettings.ofCustomFonts;
   }

   public static IResourcePack[] getResourcePacks() {
      ResourcePackRepository resourcePackRepository = minecraft.getResourcePackRepository();
      List repositoryEntries = resourcePackRepository.getRepositoryEntries();
      ArrayList arrayList = new ArrayList();

      for (Object object : repositoryEntries) {
         arrayList.add(((ResourcePackRepository.Entry)object).getResourcePack());
      }

      if (resourcePackRepository.getResourcePackInstance() != null) {
         arrayList.add(resourcePackRepository.getResourcePackInstance());
      }

      return (IResourcePack[])arrayList.toArray(new IResourcePack[0]);
   }

   public static boolean isStarsEnabled() {
      return gameSettings.ofStars;
   }

   public static boolean isPotionParticles() {
      return gameSettings.ofPotionParticles;
   }

   public static boolean isMultiTexture() {
      return getAnisotropicFilterLevel() > 1 || getAntialiasingLevel() > 0;
   }

   public static boolean isDynamicLightsFast() {
      return gameSettings.ofDynamicLights == 1;
   }

   public static void checkDisplaySettings() {
      int antialiasingLevel = getAntialiasingLevel();
      if (antialiasingLevel > 0) {
         DisplayMode displayMode = Display.getDisplayMode();
         handleText("FSAA Samples: " + antialiasingLevel);

         try {
            Display.destroy();
            Display.setDisplayMode(displayMode);
            Display.create(new PixelFormat().withDepthBits(24).withSamples(antialiasingLevel));
            Display.setResizable(false);
            Display.setResizable(true);
         } catch (LWJGLException lwjglException) {
            warn("Error setting FSAA: " + antialiasingLevel + "x");
            lwjglException.printStackTrace();

            try {
               Display.setDisplayMode(displayMode);
               Display.create(new PixelFormat().withDepthBits(24));
               Display.setResizable(false);
               Display.setResizable(true);
            } catch (LWJGLException lwjglException2) {
               lwjglException2.printStackTrace();

               try {
                  Display.setDisplayMode(displayMode);
                  Display.create();
                  Display.setResizable(false);
                  Display.setResizable(true);
               } catch (LWJGLException lwjglException3) {
                  lwjglException3.printStackTrace();
               }
            }
         }

         if (!Minecraft.isRunningOnMac && getDefaultResourcePack() != null) {
            InputStream inputStream = null;
            InputStream inputStream2 = null;

            try {
               inputStream = getDefaultResourcePack().getInputStreamAssets(new ResourceLocation("icons/icon_16x16.png"));
               inputStream2 = getDefaultResourcePack().getInputStreamAssets(new ResourceLocation("icons/icon_32x32.png"));
               if (inputStream != null && inputStream2 != null) {
                  Display.setIcon(new ByteBuffer[]{readIconImage(inputStream), readIconImage(inputStream2)});
               }
            } catch (IOException ioException) {
               warn("Error setting window icon: " + ioException.getClass().getName() + ": " + ioException.getMessage());
            } finally {
               IOUtils.closeQuietly(inputStream);
               IOUtils.closeQuietly(inputStream2);
            }
         }
      }
   }

   public static String[] readLines(File file) throws IOException {
      FileInputStream fileInputStream = new FileInputStream(file);
      return readLines(fileInputStream);
   }

   public static boolean isDrippingWaterLava() {
      return gameSettings.ofDrippingWaterLava;
   }

   public static boolean isAnimatedPortal() {
      return gameSettings.ofAnimatedPortal;
   }

   public static boolean isSmoothBiomes() {
      return gameSettings.ofSmoothBiomes;
   }

   public static int parseInt(String string, int n) {
      try {
         if (string == null) {
            return n;
         } else {
            string = string.trim();
            return Integer.parseInt(string);
         }
      } catch (NumberFormatException numberFormatException) {
         return n;
      }
   }

   public static void setNewRelease(String string) {
      newRelease = string;
   }

   public static String readInputStream(InputStream inputStream, String string) throws IOException {
      InputStreamReader inputStreamReader = new InputStreamReader(inputStream, string);
      BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
      StringBuilder stringBuilder = new StringBuilder();

      while (true) {
         String string2 = bufferedReader.readLine();
         if (string2 == null) {
            return stringBuilder.toString();
         }

         stringBuilder.append(string2);
         stringBuilder.append("\n");
      }
   }

   public static boolean isCloudsFancy() {
      return gameSettings.ofClouds != 0
         ? gameSettings.ofClouds == 2
         : (
            Shaders.shaderPackLoaded && !Shaders.shaderPackClouds.isDefault()
               ? Shaders.shaderPackClouds.isFancy()
               : (texturePackClouds != 0 ? texturePackClouds == 2 : gameSettings.fancyGraphics)
         );
   }

   public static boolean isAnimatedTextures() {
      return gameSettings.ofAnimatedTextures;
   }

   public static void updateAvailableProcessors() {
      availableProcessors = Runtime.getRuntime().availableProcessors();
   }

   public static void updateTexturePackClouds() {
      texturePackClouds = 0;
      IResourceManager resourceManager = getResourceManager();
      if (resourceManager != null) {
         try {
            InputStream inputStream = resourceManager.getResource(new ResourceLocation("mcpatcher/color.properties")).getInputStream();
            if (inputStream == null) {
               return;
            }

            Properties properties = new Properties();
            properties.load(inputStream);
            inputStream.close();
            String string = properties.getProperty("clouds");
            if (string == null) {
               return;
            }

            handleText("Texture pack clouds: " + string);
            string = string.toLowerCase();
            if (string.equals("fast")) {
               texturePackClouds = 1;
            }

            if (string.equals("fancy")) {
               texturePackClouds = 2;
            }

            if (string.equals("off")) {
               texturePackClouds = 3;
            }
         } catch (Exception exception) {
         }
      }
   }

   public static boolean isAnimatedWater() {
      return gameSettings.ofAnimatedWater != 2;
   }

   public static boolean isSameOne(Object object, Object[] objectArray) {
      if (objectArray != null) {
         for (Object object2 : objectArray) {
            if (object == object2) {
               return true;
            }
         }
      }

      return false;
   }

   public static void warn(String string) {
      LOGGER.warn("[OptiFine] " + string);
   }

   public static InputStream getResourceStream(IResourceManager iResourceManager, ResourceLocation resourceLocation) throws IOException {
      IResource iResource = iResourceManager.getResource(resourceLocation);
      return iResource == null ? null : iResource.getInputStream();
   }

   public static GlVersion getGlVersion() {
      if (glVersion == null) {
         String string = GL11.glGetString(7938);
         glVersion = parseGlVersion(string, null);
         if (glVersion == null) {
            glVersion = getGlVersionLwjgl();
         }

         if (glVersion == null) {
            glVersion = new GlVersion(1, 0);
         }
      }

      return glVersion;
   }

   public static String getResourcePackNames() {
      if (minecraft.getResourcePackRepository() == null) {
         return "";
      } else {
         IResourcePack[] resourcePacks = getResourcePacks();
         if (resourcePacks.length <= 0) {
            return getDefaultResourcePack().getPackName();
         } else {
            String[] stringArray = new String[resourcePacks.length];

            for (int i = 0; i < resourcePacks.length; i++) {
               stringArray[i] = resourcePacks[i].getPackName();
            }

            return arrayToString((Object[])stringArray);
         }
      }
   }

   private static String getBuild() {
      try {
         InputStream inputStream = Config.class.getResourceAsStream("/buildof.txt");
         return inputStream == null ? null : readLines(inputStream)[0];
      } catch (Exception exception) {
         warn("" + exception.getClass().getName() + ": " + exception.getMessage());
         return null;
      }
   }

   public static boolean isSmoothWorld() {
      return gameSettings.ofSmoothWorld;
   }

   private static void checkOpenGlCaps() {
      handleText("");
      handleText("OptiFine_1.8.8_HD_U_H8");
      handleText("Build: " + getBuild());
      handleText("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"));
      handleText("Java: " + System.getProperty("java.version") + ", " + System.getProperty("java.vendor"));
      handleText("VM: " + System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor"));
      handleText("LWJGL: " + Sys.getVersion());
      openGlVersion = GL11.glGetString(7938);
      openGlRenderer = GL11.glGetString(7937);
      openGlVendor = GL11.glGetString(7936);
      handleText("OpenGL: " + openGlRenderer + ", version " + openGlVersion + ", " + openGlVendor);
      handleText("OpenGL Version: " + getOpenGlVersionString());
      if (!GLContext.getCapabilities().OpenGL12) {
         handleText("OpenGL Mipmap levels: Not available (GL12.GL_TEXTURE_MAX_LEVEL)");
      }

      fancyFogAvailable = GLContext.getCapabilities().GL_NV_fog_distance;
      if (!fancyFogAvailable) {
         handleText("OpenGL Fancy fog: Not available (GL_NV_fog_distance)");
      }

      occlusionAvailable = GLContext.getCapabilities().GL_ARB_occlusion_query;
      if (!occlusionAvailable) {
         handleText("OpenGL Occlussion culling: Not available (GL_ARB_occlusion_query)");
      }

      int glMaximumTextureSize = TextureUtils.getGLMaximumTextureSize();
      handleText("Maximum texture size: " + glMaximumTextureSize + "x" + glMaximumTextureSize);
   }

   public static boolean isEnabled9() {
      return gameSettings.ofBetterGrass != 3;
   }

   public static boolean isAnimatedLava() {
      return gameSettings.ofAnimatedLava != 2;
   }

   public static boolean isAnisotropicFiltering() {
      return getAnisotropicFilterLevel() > 1;
   }

   public static boolean isUseAlphaFunc() {
      float f = DEF_ALPHA_FUNC_LEVEL;
      return f > DEF_ALPHA_FUNC_LEVEL + 1.0E-5F;
   }

   public static float limit(float f, float f2, float f3) {
      return f < f2 ? f2 : Math.min(f, f3);
   }

   public static int getChunkViewDistance() {
      return gameSettings == null ? 10 : gameSettings.renderDistanceChunks;
   }

   public static Dimension getFullscreenDimension() {
      if (desktopDisplayMode == null) {
         return null;
      } else if (gameSettings == null) {
         return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
      } else {
         String string = gameSettings.ofFullscreenMode;
         if (string.equals("Default")) {
            return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
         } else {
            String[] stringArray = tokenize(string, " x");
            return stringArray.length < 2
               ? new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight())
               : new Dimension(parseInt(stringArray[0], -1), parseInt(stringArray[1], -1));
         }
      }
   }

   private static GlVersion getGlVersionLwjgl() {
      return GLContext.getCapabilities().OpenGL44
         ? new GlVersion(4, 4)
         : (
            GLContext.getCapabilities().OpenGL43
               ? new GlVersion(4, 3)
               : (
                  GLContext.getCapabilities().OpenGL42
                     ? new GlVersion(4, 2)
                     : (
                        GLContext.getCapabilities().OpenGL41
                           ? new GlVersion(4, 1)
                           : (
                              GLContext.getCapabilities().OpenGL40
                                 ? new GlVersion(4, 0)
                                 : (
                                    GLContext.getCapabilities().OpenGL33
                                       ? new GlVersion(3, 3)
                                       : (
                                          GLContext.getCapabilities().OpenGL32
                                             ? new GlVersion(3, 2)
                                             : (
                                                GLContext.getCapabilities().OpenGL31
                                                   ? new GlVersion(3, 1)
                                                   : (
                                                      GLContext.getCapabilities().OpenGL30
                                                         ? new GlVersion(3, 0)
                                                         : (
                                                            GLContext.getCapabilities().OpenGL21
                                                               ? new GlVersion(2, 1)
                                                               : (
                                                                  GLContext.getCapabilities().OpenGL20
                                                                     ? new GlVersion(2, 0)
                                                                     : (
                                                                        GLContext.getCapabilities().OpenGL15
                                                                           ? new GlVersion(1, 5)
                                                                           : (
                                                                              GLContext.getCapabilities().OpenGL14
                                                                                 ? new GlVersion(1, 4)
                                                                                 : (
                                                                                    GLContext.getCapabilities().OpenGL13
                                                                                       ? new GlVersion(1, 3)
                                                                                       : (
                                                                                          GLContext.getCapabilities().OpenGL12
                                                                                             ? new GlVersion(1, 2)
                                                                                             : (
                                                                                                GLContext.getCapabilities().OpenGL11
                                                                                                   ? new GlVersion(1, 1)
                                                                                                   : new GlVersion(1, 0)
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

   public static boolean isAnimatedTerrain() {
      return gameSettings.ofAnimatedTerrain;
   }

   public static String getVersionDebug() {
      StringBuilder stringBuilder = new StringBuilder(32);
      if (isDynamicLights()) {
         stringBuilder.append("DL: ");
         stringBuilder.append(DynamicLights.getCount());
         stringBuilder.append(", ");
      }

      stringBuilder.append("OptiFine_1.8.8_HD_U_H8");
      String shaderPackName = Shaders.getShaderPackName();
      if (shaderPackName != null) {
         stringBuilder.append(", ");
         stringBuilder.append(shaderPackName);
      }

      return stringBuilder.toString();
   }

   public static GlVersion parseGlVersion(String string, GlVersion glVersion) {
      try {
         if (string == null) {
            return glVersion;
         } else {
            Pattern pattern = Pattern.compile("([0-9]+)\\.([0-9]+)(\\.([0-9]+))?(.+)?");
            Matcher matcher = pattern.matcher(string);
            if (!matcher.matches()) {
               return glVersion;
            } else {
               int n = Integer.parseInt(matcher.group(1));
               int n2 = Integer.parseInt(matcher.group(2));
               int n3 = matcher.group(4) != null ? Integer.parseInt(matcher.group(4)) : 0;
               String string2 = matcher.group(5);
               return new GlVersion(n, n2, n3, string2);
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         return glVersion;
      }
   }

   public static int limit(int n, int n2, int n3) {
      return n < n2 ? n2 : Math.min(n, n3);
   }

   public static boolean isEnabled7() {
      return gameSettings.ofTime == 1;
   }

   public static boolean isSunMoonEnabled() {
      return gameSettings.ofSunMoon;
   }

   public static boolean isSingleProcessor() {
      return getAvailableProcessors() <= 1;
   }

   public static int[] addIntToArray(int[] nArray, int n) {
      return addIntsToArray(nArray, new int[]{n});
   }

   public static String readFile(File file) throws IOException {
      FileInputStream fileInputStream = new FileInputStream(file);
      return readInputStream(fileInputStream, "ASCII");
   }

   public static boolean isAnimatedRedstone() {
      return gameSettings.ofAnimatedRedstone;
   }

   public static void sleep(long l) {
      try {
         Thread.sleep(l);
      } catch (InterruptedException interruptedException) {
         interruptedException.printStackTrace();
      }
   }

   public static void checkInitialized() {
      if (!initialized && Display.isCreated()) {
         initialized = true;
         checkOpenGlCaps();
         run();
      }
   }

   public static void updateThreadPriorities() {
      updateAvailableProcessors();
      if (isSingleProcessor()) {
         if (isSmoothWorld()) {
            minecraftThread.setPriority(10);
            handleText("Server thread", 1);
         } else {
            minecraftThread.setPriority(5);
            handleText("Server thread", 5);
         }
      } else {
         minecraftThread.setPriority(10);
         handleText("Server thread", 5);
      }
   }

   public static boolean isConnectedTexturesFancy() {
      return gameSettings.ofConnectedTextures == 2;
   }

   public static IResourcePack getDefiningResourcePack(ResourceLocation resourceLocation) {
      ResourcePackRepository resourcePackRepository = minecraft.getResourcePackRepository();
      IResourcePack resourcePackInstance = resourcePackRepository.getResourcePackInstance();
      if (resourcePackInstance != null && resourcePackInstance.resourceExists(resourceLocation)) {
         return resourcePackInstance;
      } else {
         List list = (List)Reflector.createObject6(resourcePackRepository, Reflector.reflectorField63);
         if (list != null) {
            for (int i = list.size() - 1; i >= 0; i--) {
               ResourcePackRepository.Entry entry = (ResourcePackRepository.Entry)list.get(i);
               IResourcePack resourcePack = entry.getResourcePack();
               if (resourcePack.resourceExists(resourceLocation)) {
                  return resourcePack;
               }
            }
         }

         return getDefaultResourcePack().resourceExists(resourceLocation) ? getDefaultResourcePack() : null;
      }
   }

   public static void initDisplay() {
      checkInitialized();
      antialiasingLevel = gameSettings.ofAaLevel;
      checkDisplaySettings();
      checkDisplayMode();
      minecraftThread = Thread.currentThread();
      updateThreadPriorities();
      Shaders.startup(Minecraft.getMinecraft());
   }

   public static boolean isAnimatedFlame() {
      return gameSettings.ofAnimatedFlame;
   }

   public static boolean isEnabled8() {
      return fancyFogAvailable && gameSettings.ofFogType == 2;
   }

   public static boolean isSunTexture() {
      return isSunMoonEnabled() && (!Shaders.shaderPackLoaded || Shaders.isSun());
   }

   public static int getMipmapType() {
      switch (gameSettings.ofMipmapType) {
         case 2:
            if (isMultiTexture()) {
               return 9985;
            }

            return 9986;
         case 3:
            if (isMultiTexture()) {
               return 9987;
            }

            return 9986;
         default:
            return 9986;
      }
   }

   public static boolean isNaturalTextures() {
      return gameSettings.ofNaturalTextures;
   }

   public static String normalize(String string) {
      return string == null ? "" : string;
   }
}
