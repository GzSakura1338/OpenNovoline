package net.optifine.shaders;

import net.optifine.shaders.uniform.ShaderUniform4f;
import wtf.novoline.utils.Vec3d;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.optifine.CustomColors;
import net.optifine.Lang;
import net.optifine.reflect.Reflector;
import net.optifine.shaders.config.EnumShaderOption;
import net.optifine.shaders.config.PropertyDefaultFastFancyOff;
import net.optifine.shaders.config.PropertyDefaultTrueFalse;
import net.optifine.shaders.config.ShaderOption;
import net.optifine.shaders.config.ShaderOptionProfile;
import net.optifine.shaders.config.ShaderOptionRest;
import net.optifine.shaders.config.ShaderPackParser;
import net.optifine.shaders.config.ShaderProfile;
import net.optifine.shaders.uniform.ShaderUniform1i;
import net.optifine.util.PropertiesOrdered;
import net.optifine.util.StrUtils;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.GLU;

public class Shaders {
   public static boolean isInitializedOnce = false;
   public static boolean isShaderPackInitialized = false;
   public static boolean hasGlGenMipmap = false;
   public static int countResetDisplayLists = 0;
   public static boolean flag4 = false;
   private static int renderDisplayWidth = 0;
   private static int renderDisplayHeight = 0;
   public static int renderWidth = 0;
   public static int renderHeight = 0;
   public static boolean isRenderingWorld = false;
   public static boolean isRenderingSky = false;
   public static boolean isCompositeRendered = false;
   public static boolean isRenderingDfb = false;
   public static boolean isShadowPass = false;
   public static boolean isEntitiesGlowing = false;
   public static boolean renderItemKeepDepthMask = false;
   public static float[] sunPosition = new float[4];
   public static float[] moonPosition = new float[4];
   public static float[] shadowLightPosition = new float[4];
   public static float[] upPosition = new float[4];
   public static float[] shadowLightPositionVector = new float[4];
   public static float[] upPosModelView = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
   public static float[] sunPosModelView = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
   public static float[] moonPosModelView = new float[]{0.0F, -100.0F, 0.0F, 0.0F};
   private static float[] tempMat = new float[16];
   public static long worldTime = 0L;
   public static long lastWorldTime = 0L;
   public static long diffWorldTime = 0L;
   public static float celestialAngle = 0.0F;
   public static float sunAngle = 0.0F;
   public static float shadowAngle = 0.0F;
   public static int moonPhase = 0;
   public static long systemTime = 0L;
   public static long lastSystemTime = 0L;
   public static long diffSystemTime = 0L;
   public static int frameCounter = 0;
   public static float frameTime = 0.0F;
   public static float frameTimeCounter = 0.0F;
   public static float rainStrength = 0.0F;
   public static float wetness = 0.0F;
   public static float wetnessHalfLife = 600.0F;
   public static float drynessHalfLife = 200.0F;
   public static float eyeBrightnessHalflife = 10.0F;
   public static int isEyeInWater = 0;
   public static int eyeBrightness = 0;
   public static float eyeBrightnessFadeX = 0.0F;
   public static float eyeBrightnessFadeY = 0.0F;
   public static float eyePosY = 0.0F;
   public static float centerDepth = 0.0F;
   public static float centerDepthSmooth = 0.0F;
   public static float centerDepthSmoothHalflife = 1.0F;
   public static boolean centerDepthSmoothEnabled = false;
   public static int superSamplingLevel = 1;
   public static float nightVision = 0.0F;
   public static float blindness = 0.0F;
   public static boolean hasGeometryShaders = false;
   public static boolean lightmapEnabled = false;
   public static boolean fogEnabled = true;
   public static int entityAttrib = 10;
   public static int midTexCoordAttrib = 11;
   public static int tangentAttrib = 12;
   public static boolean useEntityAttrib = false;
   public static boolean useMidTexCoordAttrib = false;
   public static boolean useTangentAttrib = false;
   public static boolean progUseEntityAttrib = false;
   public static boolean progUseMidTexCoordAttrib = false;
   public static boolean progUseTangentAttrib = false;
   public static boolean progArbGeometryShader4 = false;
   public static int atlasSizeX = 0;
   public static int atlasSizeY = 0;
   public static ShaderUniform4f uniform_entityColor = new ShaderUniform4f("entityColor");
   public static ShaderUniform1i uniform_entityId = new ShaderUniform1i("entityId");
   public static ShaderUniform1i uniform_blockEntityId = new ShaderUniform1i("blockEntityId");
   public static int shadowPassInterval = 0;
   public static boolean needResizeShadow = false;
   public static int shadowMapWidth = 1024;
   public static int shadowMapHeight = 1024;
   public static int spShadowMapWidth = 1024;
   public static int spShadowMapHeight = 1024;
   public static float shadowMapFOV = 90.0F;
   public static float shadowMapHalfPlane = 160.0F;
   public static boolean shadowMapIsOrtho = true;
   public static float shadowDistanceRenderMul = -1.0F;
   public static int shadowPassCounter = 0;
   public static boolean shouldSkipDefaultShadow = false;
   public static boolean waterShadowEnabled = false;
   public static int usedColorBuffers = 0;
   public static int usedDepthBuffers = 0;
   public static int usedShadowColorBuffers = 0;
   public static int usedShadowDepthBuffers = 0;
   public static int usedColorAttachs = 0;
   public static int usedDrawBuffers = 0;
   public static int dfb = 0;
   public static int sfb = 0;
   private static int[] gbuffersFormat = new int[8];
   private static boolean[] gbuffersClear = new boolean[8];
   public static int ProgramCount = 0;
   private static final String[] TEXT_ARRAY = new String[]{
      "",
      "gbuffers_basic",
      "gbuffers_textured",
      "gbuffers_textured_lit",
      "gbuffers_skybasic",
      "gbuffers_skytextured",
      "gbuffers_clouds",
      "gbuffers_terrain",
      "gbuffers_terrain_solid",
      "gbuffers_terrain_cutout_mip",
      "gbuffers_terrain_cutout",
      "gbuffers_damagedblock",
      "gbuffers_water",
      "gbuffers_block",
      "gbuffers_beaconbeam",
      "gbuffers_item",
      "gbuffers_entities",
      "gbuffers_armor_glint",
      "gbuffers_spidereyes",
      "gbuffers_hand",
      "gbuffers_weather",
      "composite",
      "composite1",
      "composite2",
      "composite3",
      "composite4",
      "composite5",
      "composite6",
      "composite7",
      "final",
      "shadow",
      "shadow_solid",
      "shadow_cutout"
   };
   private static final int[] INT_VALUE_ARRAY2 = new int[]{0, 0, 1, 2, 1, 2, 2, 3, 7, 7, 7, 7, 7, 7, 2, 3, 3, 2, 2, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 30, 30};
   public static int[] intValueArray2 = new int[33];
   private static int[] intValueArray = new int[33];
   private static String[] textArray2 = new String[33];
   private static String text2 = null;
   public static IntBuffer[] intBufferArray = new IntBuffer[33];
   public static IntBuffer activeDrawBuffers = null;
   private static String[] textArray = new String[33];
   private static String text3 = null;
   private static int[] intValueArray3 = new int[33];
   private static int intValue = 0;
   private static int activeCompositeMipmapSetting = 0;
   public static Properties shadersConfig = null;
   public static ITextureObject defaultTexture = null;
   public static boolean flag3 = false;
   public static boolean[] shadowHardwareFilteringEnabled = new boolean[2];
   public static boolean[] shadowMipmapEnabled = new boolean[2];
   public static boolean[] shadowFilterNearest = new boolean[2];
   public static boolean[] shadowColorMipmapEnabled = new boolean[8];
   public static boolean[] shadowColorFilterNearest = new boolean[8];
   public static boolean configTweakBlockDamage = true;
   public static boolean configCloudShadow = true;
   public static float configHandDepthMul = 0.125F;
   public static float configRenderResMul = 1.0F;
   public static float configShadowResMul = 1.0F;
   public static int configTexMinFilB = 0;
   public static int configTexMinFilN = 0;
   public static int configTexMinFilS = 0;
   public static int configTexMagFilB = 0;
   public static int configTexMagFilN = 0;
   public static int configTexMagFilS = 0;
   public static boolean configShadowClipFrustrum = true;
   public static boolean configNormalMap = false;
   public static boolean configSpecularMap = false;
   public static PropertyDefaultTrueFalse configOldLighting = new PropertyDefaultTrueFalse("oldLighting", "Classic Lighting", 0);
   public static PropertyDefaultTrueFalse configOldHandLight = new PropertyDefaultTrueFalse("oldHandLight", "Old Hand Light", 0);
   public static int configAntialiasingLevel = 0;
   public static final String[] texMinFilDesc = new String[]{"Nearest", "Nearest-Nearest", "Nearest-Linear"};
   public static final String[] texMagFilDesc = new String[]{"Nearest", "Linear"};
   public static final int[] texMinFilValue = new int[]{9728, 9984, 9986};
   public static final int[] texMagFilValue = new int[]{9728, 9729};
   public static IShaderPack shaderPack = null;
   public static boolean shaderPackLoaded = false;
   public static String text = "OFF";
   public static String text4 = "(internal)";
   public static String text6 = "shaderpacks";
   public static String text7 = "optionsshaders.txt";
   public static ShaderOption[] shaderPackOptions = null;
   public static ShaderProfile[] shaderPackProfiles = null;
   public static Map<String, ShaderOption[]> shaderPackGuiScreens = null;
   public static PropertyDefaultFastFancyOff shaderPackClouds = new PropertyDefaultFastFancyOff("clouds", "Clouds", 0);
   public static PropertyDefaultTrueFalse shaderPackOldLighting = new PropertyDefaultTrueFalse("oldLighting", "Classic Lighting", 0);
   public static PropertyDefaultTrueFalse shaderPackOldHandLight = new PropertyDefaultTrueFalse("oldHandLight", "Old Hand Light", 0);
   public static PropertyDefaultTrueFalse shaderPackDynamicHandLight = new PropertyDefaultTrueFalse("dynamicHandLight", "Dynamic Hand Light", 0);
   public static PropertyDefaultTrueFalse shaderPackShadowTranslucent = new PropertyDefaultTrueFalse("shadowTranslucent", "Shadow Translucent", 0);
   public static PropertyDefaultTrueFalse shaderPackUnderwaterOverlay = new PropertyDefaultTrueFalse("underwaterOverlay", "Underwater Overlay", 0);
   public static PropertyDefaultTrueFalse shaderPackSun = new PropertyDefaultTrueFalse("sun", "Sun", 0);
   public static PropertyDefaultTrueFalse shaderPackMoon = new PropertyDefaultTrueFalse("moon", "Moon", 0);
   public static PropertyDefaultTrueFalse shaderPackVignette = new PropertyDefaultTrueFalse("vignette", "Vignette", 0);
   public static PropertyDefaultTrueFalse shaderPackBackFaceSolid = new PropertyDefaultTrueFalse("backFace.solid", "Back-face Solid", 0);
   public static PropertyDefaultTrueFalse shaderPackBackFaceCutout = new PropertyDefaultTrueFalse("backFace.cutout", "Back-face Cutout", 0);
   public static PropertyDefaultTrueFalse shaderPackBackFaceCutoutMipped = new PropertyDefaultTrueFalse("backFace.cutoutMipped", "Back-face Cutout Mipped", 0);
   public static PropertyDefaultTrueFalse shaderPackBackFaceTranslucent = new PropertyDefaultTrueFalse("backFace.translucent", "Back-face Translucent", 0);
   private static Map<String, String> shaderPackResources = new HashMap();
   private static World currentWorld = null;
   private static List<Integer> shaderPackDimensions = new ArrayList();
   private static CustomTexture[] customTextureArray = null;
   private static CustomTexture[] customTextureArray2 = null;
   private static final String[] STAGE_NAMES = new String[]{"gbuffers", "composite"};
   private static final boolean FLAG = System.getProperty("shaders.debug.save", "false").equals("true");
   public static float blockLightLevel05 = 0.5F;
   public static float blockLightLevel06 = 0.6F;
   public static float blockLightLevel08 = 0.8F;
   public static float aoLevel = -1.0F;
   public static float sunPathRotation = 0.0F;
   public static float shadowAngleInterval = 0.0F;
   public static int fogMode = 0;
   public static float shadowIntervalSize = 2.0F;
   public static int terrainIconSize = 16;
   public static int[] terrainTextureSize = new int[2];
   private static boolean noiseTextureEnabled = false;
   private static int noiseTextureResolution = 256;
   public static final int[] INT_VALUE_ARRAY = new int[16];
   public static final int[] INT_VALUE_ARRAY3 = new int[8];
   public static final int[] colorTextureImageUnit = new int[]{0, 1, 2, 3, 7, 8, 9, 10};
   public static final boolean[][] FLAG_ARRAY = new boolean[33][8];
   private static final ByteBuffer bigBuffer = (ByteBuffer)BufferUtils.createByteBuffer(2196).limit(0);
   public static final float[] faProjection = new float[16];
   public static final float[] faProjectionInverse = new float[16];
   public static final float[] faModelView = new float[16];
   public static final float[] faModelViewInverse = new float[16];
   public static final float[] faShadowProjection = new float[16];
   public static final float[] faShadowProjectionInverse = new float[16];
   public static final float[] faShadowModelView = new float[16];
   public static final float[] faShadowModelViewInverse = new float[16];
   public static final FloatBuffer projection = nextFloatBuffer(16);
   public static final FloatBuffer projectionInverse = nextFloatBuffer(16);
   public static final FloatBuffer modelView = nextFloatBuffer(16);
   public static final FloatBuffer modelViewInverse = nextFloatBuffer(16);
   public static final FloatBuffer shadowProjection = nextFloatBuffer(16);
   public static final FloatBuffer shadowProjectionInverse = nextFloatBuffer(16);
   public static final FloatBuffer shadowModelView = nextFloatBuffer(16);
   public static final FloatBuffer shadowModelViewInverse = nextFloatBuffer(16);
   public static final FloatBuffer previousProjection = nextFloatBuffer(16);
   public static final FloatBuffer previousModelView = nextFloatBuffer(16);
   public static final FloatBuffer tempMatrixDirectBuffer = nextFloatBuffer(16);
   public static final FloatBuffer tempDirectFloatBuffer = nextFloatBuffer(16);
   public static final IntBuffer dfbColorTextures = nextIntBuffer(16);
   public static final IntBuffer dfbDepthTextures = nextIntBuffer(3);
   public static final IntBuffer sfbColorTextures = nextIntBuffer(8);
   public static final IntBuffer sfbDepthTextures = nextIntBuffer(2);
   public static final IntBuffer dfbDrawBuffers = nextIntBuffer(8);
   public static final IntBuffer sfbDrawBuffers = nextIntBuffer(8);
   public static final IntBuffer drawBuffersNone = nextIntBuffer(8);
   public static final IntBuffer INT_BUFFER3 = nextIntBuffer(8);
   public static final IntBuffer INT_BUFFER4 = nextIntBuffer(8);
   public static final IntBuffer INT_BUFFER2 = nextIntBuffer(8);
   public static final IntBuffer INT_BUFFER = nextIntBuffer(8);
   public static final IntBuffer drawBuffersColorAtt0 = nextIntBuffer(8);
   public static final IntBuffer[] INT_BUFFER_ARRAY = nextIntBufferArray(33, 8);
   private static final Pattern PATTERN = Pattern.compile("[ \t]*const[ \t]*int[ \t]*(\\w+)Format[ \t]*=[ \t]*([RGBA0123456789FUI_SNORM]*)[ \t]*;.*");
   private static final Pattern PATTERN2 = Pattern.compile("[ \t]*const[ \t]*bool[ \t]*(\\w+)Clear[ \t]*=[ \t]*false[ \t]*;.*");
   private static final Pattern PATTERN3 = Pattern.compile("[ \t]*const[ \t]*bool[ \t]*(\\w+)MipmapEnabled[ \t]*=[ \t]*true[ \t]*;.*");
   private static final String[] formatNames = new String[]{
      "R8",
      "RG8",
      "RGB8",
      "RGBA8",
      "R8_SNORM",
      "RG8_SNORM",
      "RGB8_SNORM",
      "RGBA8_SNORM",
      "R16",
      "RG16",
      "RGB16",
      "RGBA16",
      "R16_SNORM",
      "RG16_SNORM",
      "RGB16_SNORM",
      "RGBA16_SNORM",
      "R32F",
      "RG32F",
      "RGB32F",
      "RGBA32F",
      "R32I",
      "RG32I",
      "RGB32I",
      "RGBA32I",
      "R32UI",
      "RG32UI",
      "RGB32UI",
      "RGBA32UI",
      "R3_G3_B2",
      "RGB5_A1",
      "RGB10_A2",
      "R11F_G11F_B10F"
   };
   private static final int[] formatIds = new int[]{
      33321,
      33323,
      32849,
      32856,
      36756,
      36757,
      36758,
      36759,
      33322,
      33324,
      32852,
      32859,
      36760,
      36761,
      36762,
      36763,
      33326,
      33328,
      34837,
      34836,
      33333,
      33339,
      36227,
      36226,
      33334,
      33340,
      36209,
      36208,
      10768,
      32855,
      32857,
      35898
   };
   private static final Pattern patternLoadEntityDataMap = Pattern.compile("\\s*([\\w:]+)\\s*=\\s*([-]?\\d+)\\s*");
   public static int[] entityData = new int[32];
   public static int entityDataIndex = 0;
   public static File shaderPacksDir = new File(Minecraft.getMinecraft().mcDataDir, "shaders");
   public static File file = new File(Minecraft.getMinecraft().mcDataDir, text6);
   public static File configFile = new File(Minecraft.getMinecraft().mcDataDir, text7);
   public static final int CONSTANT_2 = 2;
   public static Minecraft mc;
   public static float clearColorR;
   public static final int CONSTANT_22 = 2;
   public static double cameraPositionZ;
   public static final int CONSTANT_8 = 8;
   public static float fogColorB;
   public static float skyColorG;
   public static final int CONSTANT_82 = 8;
   public static double doubleValue;
   public static final int CONSTANT_83 = 8;
   public static float skyColorB;
   private static final boolean CONSTANT_1 = true;
   public static final int CONSTANT_3 = 3;
   private static final int CONSTANT_13 = 1;
   public static final int CONSTANT_84 = 8;
   public static final int CONSTANT_85 = 8;
   public static double cameraPositionY;
   public static final int CONSTANT_15 = 1;
   public static File file2;
   public static double doubleValue2;
   public static float clearColorG;
   private static final int CONSTANT_0 = 0;
   public static final boolean CONSTANT_18 = true;
   public static String glVersionString;
   public static boolean flag2;
   public static float fogColorG;
   public static float skyColorR;
   public static int intValue2;
   public static double doubleValue3;
   public static float clearColorB;
   public static double cameraPositionX;
   public static Map<Block, Integer> mapBlockToEntityData;
   public static String currentShaderName;
   public static final int CONSTANT_32 = 3;
   public static final int CONSTANT_02 = 0;
   public static ContextCapabilities capabilities;
   public static final int CONSTANT_33 = 3;
   private static HFNoiseTexture noiseTexture;
   public static final int CONSTANT_210 = 2;
   public static EntityRenderer entityRenderer;
   public static float fogColorR;
   public static String glVendorString;
   public static String glRendererString;

   private static void loadEntityDataMap() {
      mapBlockToEntityData = new IdentityHashMap(300);
      boolean flag = false;
      if (mapBlockToEntityData.isEmpty()) {
         for (ResourceLocation resourceLocation : Block.blockRegistry.getKeys()) {
            Block block = Block.blockRegistry.getObject(resourceLocation);
            int n = Block.blockRegistry.getIDForObject(block);
            mapBlockToEntityData.put(block, n);
         }
      }

      BufferedReader bufferedReader = null;

      try {
         bufferedReader = new BufferedReader(new InputStreamReader(shaderPack.getResourceAsStream("/mc_Entity_x.txt")));
      } catch (Exception exception) {
      }

      if (bufferedReader != null) {
         String string;
         try {
            while ((string = bufferedReader.readLine()) != null) {
               Matcher matcher = patternLoadEntityDataMap.matcher(string);
               if (matcher.matches()) {
                  String string2 = matcher.group(1);
                  String string3 = matcher.group(2);
                  int n2 = Integer.parseInt(string3);
                  Block block2 = Block.getBlockFromName(string2);
                  if (block2 != null) {
                     mapBlockToEntityData.put(block2, n2);
                  } else {
                     SMCLog.warning("Unknown block name %s", string2);
                  }
               } else {
                  SMCLog.warning("unmatched %s\n", string);
               }
            }
         } catch (Exception exception2) {
            SMCLog.warning("Error parsing mc_Entity_x.txt");
         }
      }

      if (bufferedReader != null) {
         try {
            bufferedReader.close();
         } catch (Exception exception3) {
         }
      }
   }

   private static CustomTexture[] loadCustomTextures(Properties properties, int n) {
      String string = "texture." + STAGE_NAMES[n] + ".";
      Set set = properties.keySet();
      ArrayList arrayList = new ArrayList();

      for (Object object : set) {
         String string2 = (String)object;
         if (string2.startsWith(string)) {
            String string3 = string2.substring(string.length());
            String string4 = properties.getProperty(string2).trim();
            int n2 = getTextureIndex(n, string3);
            if (n2 < 0) {
               SMCLog.warning("Invalid texture name: " + string2);
            } else {
               try {
                  String string5 = "shaders/" + StrUtils.removePrefix(string4, "/");
                  InputStream inputStream = shaderPack.getResourceAsStream(string5);
                  if (inputStream == null) {
                     SMCLog.warning("Texture not found: " + string4);
                  } else {
                     IOUtils.closeQuietly(inputStream);
                     SimpleShaderTexture simpleShaderTexture = new SimpleShaderTexture(string5);
                     simpleShaderTexture.loadTexture(mc.getResourceManager());
                     CustomTexture customTexture = new CustomTexture(n2, string5, simpleShaderTexture);
                     arrayList.add(customTexture);
                  }
               } catch (IOException ioException) {
                  SMCLog.warning("Error loading texture: " + string4);
                  SMCLog.warning("" + ioException.getClass().getName() + ": " + ioException.getMessage());
               }
            }
         }
      }

      return arrayList.size() <= 0 ? null : (CustomTexture[])arrayList.toArray(new CustomTexture[arrayList.size()]);
   }

   public static void pushEntity(int n) {
      entityDataIndex++;
      entityData[entityDataIndex * 2] = n & 65535;
      entityData[entityDataIndex * 2 + 1] = 0;
   }

   public static String getShaderPackName() {
      return shaderPack == null ? null : (shaderPack instanceof ShaderPackNone ? null : shaderPack.getName());
   }

   private static void checkWorldChanged(World world) {
      if (currentWorld != world) {
         World world2 = currentWorld;
         currentWorld = world;
         if (world2 != null && world != null) {
            int n = world2.provider.getDimensionId();
            int dimensionId = world.provider.getDimensionId();
            boolean flag = shaderPackDimensions.contains(n);
            boolean flag5 = shaderPackDimensions.contains(dimensionId);
            if (flag || flag5) {
               uninit();
            }
         }
      }
   }

   private static int calculateNumber(String string) {
      int n = ARBShaderObjects.glCreateShaderObjectARB(35633);
      boolean flag = false;
      if (n == 0) {
         return 0;
      } else {
         StringBuilder stringBuilder = new StringBuilder(131072);

         BufferedReader bufferedReader;
         try {
            bufferedReader = new BufferedReader(new InputStreamReader(shaderPack.getResourceAsStream(string)));
         } catch (Exception exception) {
            try {
               bufferedReader = new BufferedReader(new FileReader(new File(string)));
            } catch (Exception exception2) {
               ARBShaderObjects.glDeleteObjectARB(n);
               return 0;
            }
         }

         ShaderOption[] shaderOptionArray = getChangedOptions(shaderPackOptions);
         ArrayList arrayList = new ArrayList();

         try {
            bufferedReader = ShaderPackParser.resolveIncludes(bufferedReader, string, shaderPack, 0, arrayList, 0);

            while (true) {
               String string2 = bufferedReader.readLine();
               if (string2 == null) {
                  bufferedReader.close();
                  break;
               }

               string2 = applyOptions(string2, shaderOptionArray);
               stringBuilder.append(string2).append('\n');
               if (string2.matches("attribute [_a-zA-Z0-9]+ mc_Entity.*")) {
                  useEntityAttrib = true;
                  progUseMidTexCoordAttrib = true;
               } else if (string2.matches("attribute [_a-zA-Z0-9]+ mc_midTexCoord.*")) {
                  useMidTexCoordAttrib = true;
                  progUseTangentAttrib = true;
               } else if (string2.matches(".*gl_MultiTexCoord3.*")) {
                  useTangentAttrib = true;
               } else if (string2.matches("attribute [_a-zA-Z0-9]+ at_tangent.*")) {
                  progUseEntityAttrib = true;
                  progArbGeometryShader4 = true;
               }
            }
         } catch (Exception exception3) {
            SMCLog.severe("Couldn't read " + string + "!");
            exception3.printStackTrace();
            ARBShaderObjects.glDeleteObjectARB(n);
            return 0;
         }

         if (FLAG) {
            saveShader(string, stringBuilder.toString());
         }

         ARBShaderObjects.glShaderSourceARB(n, stringBuilder);
         ARBShaderObjects.glCompileShaderARB(n);
         if (GL20.glGetShaderi(n, 35713) != 1) {
            SMCLog.severe("Error compiling vertex shader: " + string);
         }

         printShaderLogInfo(n, string, arrayList);
         return n;
      }
   }

   public static void startup(Minecraft minecraft) {
      checkShadersModInstalled();
      mc = minecraft;
      minecraft = Minecraft.getMinecraft();
      capabilities = GLContext.getCapabilities();
      boolean flag = true;
      glVersionString = GL11.glGetString(7938);
      glVendorString = GL11.glGetString(7936);
      glRendererString = GL11.glGetString(7937);
      SMCLog.info("ShadersMod version: 2.4.12");
      SMCLog.info("OpenGL Version: " + glVersionString);
      SMCLog.info("Vendor:  " + glVendorString);
      SMCLog.info("Renderer: " + glRendererString);
      SMCLog.info(
         "Capabilities: "
            + (capabilities.OpenGL20 ? " 2.0 " : " - ")
            + (capabilities.OpenGL21 ? " 2.1 " : " - ")
            + (capabilities.OpenGL30 ? " 3.0 " : " - ")
            + (capabilities.OpenGL32 ? " 3.2 " : " - ")
            + (capabilities.OpenGL40 ? " 4.0 " : " - ")
      );
      SMCLog.info("GL_MAX_DRAW_BUFFERS: " + GL11.glGetInteger(34852));
      SMCLog.info("GL_MAX_COLOR_ATTACHMENTS_EXT: " + GL11.glGetInteger(36063));
      SMCLog.info("GL_MAX_TEXTURE_IMAGE_UNITS: " + GL11.glGetInteger(34930));
      hasGlGenMipmap = capabilities.OpenGL30;
      loadConfig();
   }

   public static void handleText(String string, boolean flag, FloatBuffer floatBuffer) {
      int n = intValueArray2[ProgramCount];
      if (n != 0 && floatBuffer != null) {
         int n2 = ARBShaderObjects.glGetUniformLocationARB(n, string);
         ARBShaderObjects.glUniformMatrix4ARB(n2, flag, floatBuffer);
         calculateNumber(TEXT_ARRAY[ProgramCount], string);
      }
   }

   public static void resourcesReloaded() {
      if (isRenderingWorld) {
         handleNumber(16);
         resetDisplayLists();
      }
   }

   private static ShaderOption[] getVisibleOptions(ShaderOption[] shaderOptionArray) {
      ArrayList arrayList = new ArrayList();
      ShaderOption[] shaderOptionArray2 = shaderOptionArray;
      int n = shaderOptionArray.length;
      boolean flag = false;

      for (int i = 0; i < n; i++) {
         ShaderOption shaderOption = shaderOptionArray2[i];
         if (shaderOption.isVisible()) {
            arrayList.add(shaderOption);
         }
      }

      return (ShaderOption[])arrayList.toArray(new ShaderOption[arrayList.size()]);
   }

   private static ByteBuffer nextByteBuffer(int n) {
      ByteBuffer byteBuffer = bigBuffer;
      int n2 = byteBuffer.limit();
      byteBuffer.position(n2).limit(n2 + n);
      return byteBuffer.slice();
   }

   public static void setCamera(float f) {
      Entity renderViewEntity = mc.getRenderViewEntity();
      double d = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
      double d2 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
      double d3 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
      cameraPositionX = d;
      cameraPositionY = d2;
      cameraPositionZ = d3;
      GL11.glGetFloat(2983, (FloatBuffer)projection.position(0));
      SMath.invertMat4FBFA((FloatBuffer)projectionInverse.position(0), (FloatBuffer)projection.position(0), faProjectionInverse, faProjection);
      projection.position(0);
      projectionInverse.position(0);
      GL11.glGetFloat(2982, (FloatBuffer)modelView.position(0));
      SMath.invertMat4FBFA((FloatBuffer)modelViewInverse.position(0), (FloatBuffer)modelView.position(0), faModelViewInverse, faModelView);
      modelView.position(0);
      modelViewInverse.position(0);
      checkGLError("setCamera");
   }

   public static String translate(String string, String string2) {
      String string3 = (String)shaderPackResources.get(string);
      boolean flag = true;
      return string3 == null ? string2 : string3;
   }

   public static void nextBlockEntity(TileEntity tileEntity) {
      if (isRenderingWorld) {
         checkGLError("nextBlockEntity");
         handleNumber(13);
         setBlockEntityId(tileEntity);
      }
   }

   public static void preWater() {
      if (usedDepthBuffers >= 2) {
         GlStateManager.setActiveTexture(33995);
         checkGLError("pre copy depth");
         GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
         checkGLError("copy depth");
         GlStateManager.setActiveTexture(33984);
      }

      ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
   }

   public static void init() {
      boolean flag;
      if (!isInitializedOnce) {
         isInitializedOnce = true;
         flag = true;
      } else {
         flag = false;
      }

      if (!isShaderPackInitialized) {
         checkGLError("Shaders.init pre");
         if (getShaderPackName() != null) {
         }

         if (!capabilities.OpenGL20) {
            printChatAndLogError("No OpenGL 2.0");
         }

         if (!capabilities.GL_EXT_framebuffer_object) {
            printChatAndLogError("No EXT_framebuffer_object");
         }

         dfbDrawBuffers.position(0).limit(8);
         dfbColorTextures.position(0).limit(16);
         dfbDepthTextures.position(0).limit(3);
         sfbDrawBuffers.position(0).limit(8);
         sfbDepthTextures.position(0).limit(2);
         sfbColorTextures.position(0).limit(8);
         usedColorBuffers = 4;
         usedDepthBuffers = 1;
         usedShadowColorBuffers = 0;
         usedShadowDepthBuffers = 0;
         usedColorAttachs = 1;
         usedDrawBuffers = 1;
         Arrays.fill(gbuffersFormat, 6408);
         Arrays.fill(gbuffersClear, true);
         Arrays.fill(shadowHardwareFilteringEnabled, false);
         Arrays.fill(shadowMipmapEnabled, false);
         Arrays.fill(shadowFilterNearest, false);
         Arrays.fill(shadowColorMipmapEnabled, false);
         Arrays.fill(shadowColorFilterNearest, false);
         centerDepthSmoothEnabled = false;
         noiseTextureEnabled = false;
         sunPathRotation = 0.0F;
         shadowIntervalSize = 2.0F;
         shadowDistanceRenderMul = -1.0F;
         aoLevel = -1.0F;
         useEntityAttrib = false;
         useMidTexCoordAttrib = false;
         useTangentAttrib = false;
         progUseEntityAttrib = false;
         waterShadowEnabled = false;
         hasGeometryShaders = false;
         updateBlockLightLevel();
         ShaderProfile shaderProfile = ShaderUtils.detectProfile(shaderPackProfiles, shaderPackOptions, false);
         String string = "";
         if (currentWorld != null) {
            int dimensionId = currentWorld.provider.getDimensionId();
            if (shaderPackDimensions.contains(dimensionId)) {
               string = "world" + dimensionId + "/";
            }
         }

         if (FLAG) {
            clearDirectory(new File(file, "debug"));
         }

         for (int i = 0; i < 33; i++) {
            String string2 = TEXT_ARRAY[i];
            if (string2.equals("")) {
               intValueArray2[i] = intValueArray[i] = 0;
               textArray2[i] = null;
               textArray[i] = null;
               intValueArray3[i] = 0;
            } else {
               text2 = null;
               text3 = null;
               intValue = 0;
               String string3 = string + string2;
               if (shaderProfile != null && shaderProfile.isProgramDisabled(string3)) {
                  SMCLog.info("Program disabled: " + string3);
                  string2 = "<disabled>";
                  string3 = string + string2;
               }

               String string4 = "/shaders/" + string3;
               int n2 = calculateNumber(i, string4 + ".vsh", string4 + ".fsh");
               if (n2 > 0) {
                  SMCLog.info("Program loaded: " + string3);
               }

               intValueArray2[i] = intValueArray[i] = n2;
               textArray2[i] = n2 != 0 ? text2 : null;
               textArray[i] = n2 != 0 ? text3 : null;
               intValueArray3[i] = n2 != 0 ? intValue : 0;
            }
         }

         int n3 = GL11.glGetInteger(34852);
         new HashMap();

         for (int j = 0; j < 33; j++) {
            Arrays.fill(FLAG_ARRAY[j], false);
            if (j == 29) {
               intBufferArray[j] = null;
            } else if (intValueArray2[j] == 0) {
               if (j == 30) {
                  intBufferArray[j] = drawBuffersNone;
               } else {
                  intBufferArray[j] = drawBuffersColorAtt0;
               }
            } else {
               String string5 = textArray2[j];
               if (string5 != null) {
                  IntBuffer intBuffer = INT_BUFFER_ARRAY[j];
                  int n4 = string5.length();
                  if (n4 > usedDrawBuffers) {
                     usedDrawBuffers = n4;
                  }

                  if (n4 > n3) {
                     n4 = n3;
                  }

                  intBufferArray[j] = intBuffer;
                  intBuffer.limit(n4);

                  for (int k = 0; k < n4; k++) {
                     int n5 = 0;
                     if (string5.length() > k) {
                        int n6 = string5.charAt(k) - '0';
                        if (j != 30) {
                           if (n6 >= 0 && n6 <= 7) {
                              FLAG_ARRAY[j][n6] = true;
                              n5 = n6 + 36064;
                              if (n6 > usedColorAttachs) {
                                 usedColorAttachs = n6;
                              }

                              if (n6 > usedColorBuffers) {
                                 usedColorBuffers = n6;
                              }
                           }
                        } else if (n6 >= 0 && n6 <= 1) {
                           n5 = n6 + 36064;
                           if (n6 > usedShadowColorBuffers) {
                              usedShadowColorBuffers = n6;
                           }
                        }
                     }

                     intBuffer.put(k, n5);
                  }
               } else if (j != 30 && j != 31 && j != 32) {
                  intBufferArray[j] = dfbDrawBuffers;
                  usedDrawBuffers = usedColorBuffers;
                  Arrays.fill(FLAG_ARRAY[j], 0, usedColorBuffers, true);
               } else {
                  intBufferArray[j] = sfbDrawBuffers;
               }
            }
         }

         usedColorAttachs = usedColorBuffers;
         shadowPassInterval = usedShadowDepthBuffers > 0 ? 1 : 0;
         shouldSkipDefaultShadow = usedShadowDepthBuffers > 0;
         SMCLog.info("usedColorBuffers: " + usedColorBuffers);
         SMCLog.info("usedDepthBuffers: " + usedDepthBuffers);
         SMCLog.info("usedShadowColorBuffers: " + usedShadowColorBuffers);
         SMCLog.info("usedShadowDepthBuffers: " + usedShadowDepthBuffers);
         SMCLog.info("usedColorAttachs: " + usedColorAttachs);
         SMCLog.info("usedDrawBuffers: " + usedDrawBuffers);
         dfbDrawBuffers.position(0).limit(usedDrawBuffers);
         dfbColorTextures.position(0).limit(usedColorBuffers * 2);

         for (int l = 0; l < usedDrawBuffers; l++) {
            dfbDrawBuffers.put(l, 36064 + l);
         }

         if (usedDrawBuffers > n3) {
            printChatAndLogError("[Shaders] Error: Not enough draw buffers, needed: " + usedDrawBuffers + ", available: " + n3);
         }

         sfbDrawBuffers.position(0).limit(usedShadowColorBuffers);

         for (int m = 0; m < usedShadowColorBuffers; m++) {
            sfbDrawBuffers.put(m, 36064 + m);
         }

         for (int index = 0; index < 33; index++) {
            int n = index;

            while (intValueArray2[n] == 0 && INT_VALUE_ARRAY2[n] != n) {
               n = INT_VALUE_ARRAY2[n];
            }

            if (n != index && index != 30) {
               intValueArray2[index] = intValueArray2[n];
               textArray2[index] = textArray2[n];
               intBufferArray[index] = intBufferArray[n];
            }
         }

         resize();
         resizeShadow();
         if (noiseTextureEnabled) {
            setupNoiseTexture();
         }

         if (defaultTexture == null) {
            defaultTexture = ShadersTex.createDefaultTexture();
         }

         GL11.glPushMatrix();
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(sunPathRotation * 1.0F, 0.0F, 0.0F, 1.0F);
         checkGLError("preCelestialRotate");
         postCelestialRotate();
         GL11.glPopMatrix();
         isShaderPackInitialized = true;
         loadEntityDataMap();
         countResetDisplayLists++;
         flag4 = true;
         SMCLog.info("Reset world renderers");
         mc.renderGlobal.loadRenderers();
         if (!flag) {
         }

         checkGLError("Shaders.init");
      }
   }

   public static void run2() {
      if (isRenderingWorld) {
         handleNumber(3);
      }
   }

   private static IntBuffer nextIntBuffer(int n) {
      ByteBuffer byteBuffer = bigBuffer;
      int n2 = byteBuffer.limit();
      byteBuffer.position(n2).limit(n2 + n * 4);
      return byteBuffer.asIntBuffer();
   }

   private static void setupFrameBuffer() {
      if (dfb != 0) {
         EXTFramebufferObject.glDeleteFramebuffersEXT(dfb);
         GlStateManager.deleteTextures(dfbDepthTextures);
         GlStateManager.deleteTextures(dfbColorTextures);
      }

      dfb = EXTFramebufferObject.glGenFramebuffersEXT();
      GL11.glGenTextures((IntBuffer)dfbDepthTextures.clear().limit(usedDepthBuffers));
      GL11.glGenTextures((IntBuffer)dfbColorTextures.clear().limit(16));
      dfbDepthTextures.position(0);
      dfbColorTextures.position(0);
      dfbColorTextures.get(INT_VALUE_ARRAY).position(0);
      EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
      GL20.glDrawBuffers(0);
      GL11.glReadBuffer(0);

      for (int i = 0; i < usedDepthBuffers; i++) {
         GlStateManager.bindTexture(dfbDepthTextures.get(i));
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
         GL11.glTexParameteri(3553, 10241, 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
         GL11.glTexParameteri(3553, 34891, 6409);
         GL11.glTexImage2D(3553, 0, 6402, renderWidth, renderHeight, 0, 6402, 5126, (FloatBuffer)null);
      }

      EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, dfbDepthTextures.get(0), 0);
      GL20.glDrawBuffers(dfbDrawBuffers);
      GL11.glReadBuffer(0);
      checkGLError("FT d");

      for (int j = 0; j < usedColorBuffers; j++) {
         GlStateManager.bindTexture(INT_VALUE_ARRAY[j]);
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexImage2D(3553, 0, gbuffersFormat[j], renderWidth, renderHeight, 0, 32993, 33639, (ByteBuffer)null);
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + j, 3553, INT_VALUE_ARRAY[j], 0);
         checkGLError("FT c");
      }

      for (int k = 0; k < usedColorBuffers; k++) {
         GlStateManager.bindTexture(INT_VALUE_ARRAY[8 + k]);
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexImage2D(3553, 0, gbuffersFormat[k], renderWidth, renderHeight, 0, 32993, 33639, (ByteBuffer)null);
         checkGLError("FT ca");
      }

      int n = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
      if (n == 36058) {
         printChatAndLogError("[Shaders] Error: Failed framebuffer incomplete formats");

         for (int l = 0; l < usedColorBuffers; l++) {
            GlStateManager.bindTexture(dfbColorTextures.get(l));
            GL11.glTexImage2D(3553, 0, 6408, renderWidth, renderHeight, 0, 32993, 33639, (ByteBuffer)null);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + l, 3553, dfbColorTextures.get(l), 0);
            checkGLError("FT c");
         }

         n = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
         if (n == 36053) {
            SMCLog.info("complete");
         }
      }

      GlStateManager.bindTexture(0);
      if (n != 36053) {
         printChatAndLogError("[Shaders] Error: Failed creating framebuffer! (Status " + n + ")");
      } else {
         SMCLog.info("Framebuffer created.");
      }
   }

   public static void genCompositeMipmap() {
      if (hasGlGenMipmap) {
         for (int i = 0; i < usedColorBuffers; i++) {
            if ((activeCompositeMipmapSetting & 1 << i) != 0) {
               GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[i]);
               GL11.glTexParameteri(3553, 10241, 9987);
               GL30.glGenerateMipmap(3553);
            }
         }

         GlStateManager.setActiveTexture(33984);
      }
   }

   public static void setItemToRenderMain(ItemStack itemStack) {
      renderItemKeepDepthMask = isTranslucentBlock(itemStack);
   }

   public static void handleText(String string, float f) {
      int n = intValueArray2[ProgramCount];
      boolean flag = true;
      if (n != 0) {
         int n2 = ARBShaderObjects.glGetUniformLocationARB(n, string);
         ARBShaderObjects.glUniform1fARB(n2, f);
         calculateNumber(TEXT_ARRAY[ProgramCount], string);
      }
   }

   public static void scheduleResize() {
      renderDisplayHeight = 0;
   }

   public static void saveShaderPackOptions() {
      saveShaderPackOptions(shaderPackOptions, shaderPack);
   }

   public static void updateToggleBuffers(ModelRenderer modelRenderer) {
      modelRenderer.checkResetDisplayList();
      boolean flag = true;
      if (modelRenderer.childModels != null) {
         int n = 0;

         for (int i = modelRenderer.childModels.size(); n < i; n++) {
            updateToggleBuffers((ModelRenderer)modelRenderer.childModels.get(n));
         }
      }
   }

   private static void loadShaderPackResources() {
      shaderPackResources = new HashMap();
      boolean flag = true;
      if (shaderPackLoaded) {
         ArrayList arrayList = new ArrayList();
         String string = "/shaders/lang/";
         String string2 = "en_US";
         String string3 = ".lang";
         arrayList.add(string + string2 + string3);
         if (!Config.getGameSettings().language.equals(string2)) {
            arrayList.add(string + Config.getGameSettings().language + string3);
         }

         try {
            for (String string4 : (Iterable<String>) (arrayList)) {
               InputStream inputStream = shaderPack.getResourceAsStream(string4);
               if (inputStream != null) {
                  Properties properties = new Properties();
                  Lang.loadLocaleData(inputStream, properties);
                  inputStream.close();

                  for (Object object : properties.keySet()) {
                     String string5 = properties.getProperty((String)object);
                     shaderPackResources.put((String)object, string5);
                  }
               }
            }
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      }
   }

   public static void handleNumber(int n) {
      checkGLError("pre-useProgram");
      if (isShadowPass) {
         n = 30;
         if (intValueArray2[30] == 0) {
            flag3 = false;
            return;
         }
      }

      if (ProgramCount != n) {
         ProgramCount = n;
         ARBShaderObjects.glUseProgramObjectARB(intValueArray2[n]);
         if (intValueArray2[n] == 0) {
            flag3 = false;
         } else {
            if (calculateNumber("useProgram ", TEXT_ARRAY[n]) != 0) {
               intValueArray2[n] = 0;
            }

            IntBuffer intBuffer = intBufferArray[n];
            if (isRenderingDfb) {
               setDrawBuffers(intBuffer);
               calculateNumber(TEXT_ARRAY[n], " draw buffers = ", textArray2[n]);
            }

            activeCompositeMipmapSetting = intValueArray3[n];
            uniform_entityColor.setNumber(intValueArray2[ProgramCount]);
            uniform_entityId.setNumber(intValueArray2[ProgramCount]);
            uniform_blockEntityId.setNumber(intValueArray2[ProgramCount]);
            switch (n) {
               case 1:
               case 2:
               case 3:
               case 4:
               case 5:
               case 6:
               case 7:
               case 8:
               case 9:
               case 10:
               case 11:
               case 12:
               case 13:
               case 16:
               case 18:
               case 19:
               case 20:
                  flag3 = true;
                  handleText("texture", 0);
                  handleText("lightmap", 1);
                  handleText("normals", 2);
                  handleText("specular", 3);
                  handleText("shadow", waterShadowEnabled ? 5 : 4);
                  handleText("watershadow", 4);
                  handleText("shadowtex0", 4);
                  handleText("shadowtex1", 5);
                  handleText("depthtex0", 6);
                  if (customTextureArray != null) {
                     handleText("gaux1", 7);
                     handleText("gaux2", 8);
                     handleText("gaux3", 9);
                     handleText("gaux4", 10);
                  }

                  handleText("depthtex1", 12);
                  handleText("shadowcolor", 13);
                  handleText("shadowcolor0", 13);
                  handleText("shadowcolor1", 14);
                  handleText("noisetex", 15);
                  break;
               case 14:
               case 15:
               case 17:
               default:
                  flag3 = false;
                  break;
               case 21:
               case 22:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
                  flag3 = false;
                  handleText("gcolor", 0);
                  handleText("gdepth", 1);
                  handleText("gnormal", 2);
                  handleText("composite", 3);
                  handleText("gaux1", 7);
                  handleText("gaux2", 8);
                  handleText("gaux3", 9);
                  handleText("gaux4", 10);
                  handleText("colortex0", 0);
                  handleText("colortex1", 1);
                  handleText("colortex2", 2);
                  handleText("colortex3", 3);
                  handleText("colortex4", 7);
                  handleText("colortex5", 8);
                  handleText("colortex6", 9);
                  handleText("colortex7", 10);
                  handleText("shadow", waterShadowEnabled ? 5 : 4);
                  handleText("watershadow", 4);
                  handleText("shadowtex0", 4);
                  handleText("shadowtex1", 5);
                  handleText("gdepthtex", 6);
                  handleText("depthtex0", 6);
                  handleText("depthtex1", 11);
                  handleText("depthtex2", 12);
                  handleText("shadowcolor", 13);
                  handleText("shadowcolor0", 13);
                  handleText("shadowcolor1", 14);
                  handleText("noisetex", 15);
                  break;
               case 30:
               case 31:
               case 32:
                  handleText("tex", 0);
                  handleText("texture", 0);
                  handleText("lightmap", 1);
                  handleText("normals", 2);
                  handleText("specular", 3);
                  handleText("shadow", waterShadowEnabled ? 5 : 4);
                  handleText("watershadow", 4);
                  handleText("shadowtex0", 4);
                  handleText("shadowtex1", 5);
                  if (customTextureArray != null) {
                     handleText("gaux1", 7);
                     handleText("gaux2", 8);
                     handleText("gaux3", 9);
                     handleText("gaux4", 10);
                  }

                  handleText("shadowcolor", 13);
                  handleText("shadowcolor0", 13);
                  handleText("shadowcolor1", 14);
                  handleText("noisetex", 15);
            }

            ItemStack itemStack = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
            Item item = itemStack != null ? itemStack.getItem() : null;
            int n2 = -1;
            Block block = null;
            if (item != null) {
               n2 = Item.itemRegistry.getIDForObject(item);
               block = Block.blockRegistry.getObjectById(n2);
            }

            int n3 = block != null ? block.getLightValue() : 0;
            handleText("heldItemId", n2);
            handleText("heldBlockLightValue", n3);
            handleText("fogMode", fogEnabled ? fogMode : 0);
            handleText("fogColor", fogColorR, fogColorG, fogColorB);
            handleText("skyColor", skyColorR, skyColorG, skyColorB);
            handleText("worldTime", (int)(worldTime % 24000L));
            handleText("worldDay", (int)(worldTime / 24000L));
            handleText("moonPhase", moonPhase);
            handleText("frameCounter", frameCounter);
            handleText("frameTime", frameTime);
            handleText("frameTimeCounter", frameTimeCounter);
            handleText("sunAngle", sunAngle);
            handleText("shadowAngle", shadowAngle);
            handleText("rainStrength", rainStrength);
            handleText("aspectRatio", (float)renderWidth / renderHeight);
            handleText("viewWidth", (float)renderWidth);
            handleText("viewHeight", (float)renderHeight);
            handleText("near", 0.05F);
            handleText("far", (float)(mc.gameSettings.renderDistanceChunks * 16));
            handleText("sunPosition", sunPosition[0], sunPosition[1], sunPosition[2]);
            handleText("moonPosition", moonPosition[0], moonPosition[1], moonPosition[2]);
            handleText("shadowLightPosition", shadowLightPosition[0], shadowLightPosition[1], shadowLightPosition[2]);
            handleText("upPosition", upPosition[0], upPosition[1], upPosition[2]);
            handleText("previousCameraPosition", (float)doubleValue3, (float)doubleValue2, (float)doubleValue);
            handleText("cameraPosition", (float)cameraPositionX, (float)cameraPositionY, (float)cameraPositionZ);
            handleText("gbufferModelView", false, modelView);
            handleText("gbufferModelViewInverse", false, modelViewInverse);
            handleText("gbufferPreviousProjection", false, previousProjection);
            handleText("gbufferProjection", false, projection);
            handleText("gbufferProjectionInverse", false, projectionInverse);
            handleText("gbufferPreviousModelView", false, previousModelView);
            if (usedShadowDepthBuffers > 0) {
               handleText("shadowProjection", false, shadowProjection);
               handleText("shadowProjectionInverse", false, shadowProjectionInverse);
               handleText("shadowModelView", false, shadowModelView);
               handleText("shadowModelViewInverse", false, shadowModelViewInverse);
            }

            handleText("wetness", wetness);
            handleText("eyeAltitude", eyePosY);
            handleText("eyeBrightness", eyeBrightness & 65535, eyeBrightness >> 16);
            handleText("eyeBrightnessSmooth", Math.round(eyeBrightnessFadeX), Math.round(eyeBrightnessFadeY));
            handleText("terrainTextureSize", terrainTextureSize[0], terrainTextureSize[1]);
            handleText("terrainIconSize", terrainIconSize);
            handleText("isEyeInWater", isEyeInWater);
            handleText("nightVision", nightVision);
            handleText("blindness", blindness);
            handleText("screenBrightness", mc.gameSettings.gammaSetting);
            handleText("hideGUI", mc.gameSettings.hideGUI ? 1 : 0);
            handleText("centerDepthSmooth", centerDepthSmooth);
            handleText("atlasSize", atlasSizeX, atlasSizeY);
            calculateNumber("useProgram ", TEXT_ARRAY[n]);
         }
      }
   }

   public static void postCelestialRotate() {
      FloatBuffer floatBuffer = tempMatrixDirectBuffer;
      boolean flag = false;
      floatBuffer.clear();
      GL11.glGetFloat(2982, floatBuffer);
      floatBuffer.get(tempMat, 0, 16);
      SMath.multiplyMat4xVec4(sunPosition, tempMat, sunPosModelView);
      SMath.multiplyMat4xVec4(moonPosition, tempMat, moonPosModelView);
      System.arraycopy(shadowAngle == sunAngle ? sunPosition : moonPosition, 0, shadowLightPosition, 0, 3);
      handleText("sunPosition", sunPosition[0], sunPosition[1], sunPosition[2]);
      handleText("moonPosition", moonPosition[0], moonPosition[1], moonPosition[2]);
      handleText("shadowLightPosition", shadowLightPosition[0], shadowLightPosition[1], shadowLightPosition[2]);
      checkGLError("postCelestialRotate");
   }

   private static void printChat(String string) {
      mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string));
   }

   public static void resetDisplayLists() {
      if (flag4) {
         flag4 = false;
         SMCLog.info("Reset model renderers");

         for (Object object : mc.getRenderManager().getEntityRenderMap().values()) {
            if (object instanceof RendererLivingEntity) {
               RendererLivingEntity rendererLivingEntity = (RendererLivingEntity)object;
               handleModelBase(rendererLivingEntity.getMainModel());
            }
         }
      }
   }

   public static float getShadowRenderDistance() {
      return shadowDistanceRenderMul < 0.0F ? -1.0F : shadowMapHalfPlane * shadowDistanceRenderMul;
   }

   private static void setEnumShaderOption(EnumShaderOption enumShaderOption, String string) {
      if (string == null) {
         string = enumShaderOption.getValueDefault();
      }

      switch (Shaders.SwitchMap1.$SwitchMap$net$optifine$shaders$config$EnumShaderOption[enumShaderOption.ordinal()]) {
         case 1:
            configAntialiasingLevel = Config.parseInt(string, 0);
            break;
         case 2:
            configNormalMap = Config.parseBoolean(string, true);
            break;
         case 3:
            configSpecularMap = Config.parseBoolean(string, true);
            break;
         case 4:
            configRenderResMul = Config.parseFloat(string, 1.0F);
            break;
         case 5:
            configShadowResMul = Config.parseFloat(string, 1.0F);
            break;
         case 6:
            configHandDepthMul = Config.parseFloat(string, 0.125F);
            break;
         case 7:
            configCloudShadow = Config.parseBoolean(string, true);
            break;
         case 8:
            configOldHandLight.setPropertyValue(string);
            break;
         case 9:
            configOldLighting.setPropertyValue(string);
            break;
         case 10:
            currentShaderName = string;
            break;
         case 11:
            configTweakBlockDamage = Config.parseBoolean(string, true);
            break;
         case 12:
            configShadowClipFrustrum = Config.parseBoolean(string, true);
            break;
         case 13:
            configTexMinFilB = Config.parseInt(string, 0);
            break;
         case 14:
            configTexMinFilN = Config.parseInt(string, 0);
            break;
         case 15:
            configTexMinFilS = Config.parseInt(string, 0);
            break;
         case 16:
            configTexMagFilB = Config.parseInt(string, 0);
            break;
         case 17:
            configTexMagFilB = Config.parseInt(string, 0);
            break;
         case 18:
            configTexMagFilB = Config.parseInt(string, 0);
            break;
         default:
            throw new IllegalArgumentException("Unknown option: " + enumShaderOption);
      }
   }

   public static void handleText(String string, int n, int n2) {
      int n3 = intValueArray2[ProgramCount];
      if (n3 != 0) {
         int n4 = ARBShaderObjects.glGetUniformLocationARB(n3, string);
         ARBShaderObjects.glUniform2iARB(n4, n, n2);
         calculateNumber(TEXT_ARRAY[ProgramCount], string);
      }
   }

   public static void pushEntity(Block block) {
      entityDataIndex++;
      entityData[entityDataIndex * 2] = Block.blockRegistry.getIDForObject(block) & 65535 | block.getRenderType() << 16;
      entityData[entityDataIndex * 2 + 1] = 0;
   }

   public static void setCameraShadow(float f) {
      Entity renderViewEntity = mc.getRenderViewEntity();
      double d = renderViewEntity.lastTickPosX + (renderViewEntity.posX - renderViewEntity.lastTickPosX) * f;
      double d2 = renderViewEntity.lastTickPosY + (renderViewEntity.posY - renderViewEntity.lastTickPosY) * f;
      double d3 = renderViewEntity.lastTickPosZ + (renderViewEntity.posZ - renderViewEntity.lastTickPosZ) * f;
      cameraPositionX = d;
      cameraPositionY = d2;
      cameraPositionZ = d3;
      GL11.glGetFloat(2983, (FloatBuffer)projection.position(0));
      SMath.invertMat4FBFA((FloatBuffer)projectionInverse.position(0), (FloatBuffer)projection.position(0), faProjectionInverse, faProjection);
      projection.position(0);
      projectionInverse.position(0);
      GL11.glGetFloat(2982, (FloatBuffer)modelView.position(0));
      SMath.invertMat4FBFA((FloatBuffer)modelViewInverse.position(0), (FloatBuffer)modelView.position(0), faModelViewInverse, faModelView);
      modelView.position(0);
      modelViewInverse.position(0);
      GL11.glViewport(0, 0, shadowMapWidth, shadowMapHeight);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      if (shadowMapIsOrtho) {
         GL11.glOrtho(-shadowMapHalfPlane, shadowMapHalfPlane, -shadowMapHalfPlane, shadowMapHalfPlane, 0.05F, 256.0);
      } else {
         GLU.gluPerspective(shadowMapFOV, (float)shadowMapWidth / shadowMapHeight, 0.05F, 256.0F);
      }

      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -100.0F);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      celestialAngle = mc.theWorld.getCelestialAngle(f);
      sunAngle = celestialAngle < 0.75F ? celestialAngle + 0.25F : celestialAngle - 0.75F;
      float f2 = celestialAngle * -360.0F;
      float f3 = shadowAngleInterval > 0.0F ? f2 % shadowAngleInterval - shadowAngleInterval * 0.5F : 0.0F;
      if (sunAngle <= 0.5) {
         GL11.glRotatef(f2 - f3, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
         shadowAngle = sunAngle;
      } else {
         GL11.glRotatef(f2 + 180.0F - f3, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
         shadowAngle = sunAngle - 0.5F;
      }

      if (shadowMapIsOrtho) {
         float f4 = shadowIntervalSize;
         float f5 = f4 / 2.0F;
         GL11.glTranslatef((float)d % f4 - f5, (float)d2 % f4 - f5, (float)d3 % f4 - f5);
      }

      float f6 = sunAngle * (float) (Math.PI * 2);
      float f7 = MathHelper.calculateAmount2(f6);
      float f8 = MathHelper.calculateAmount(f6);
      float f9 = sunPathRotation * (float) (Math.PI * 2);
      float f10 = f7;
      float f11 = f8 * MathHelper.calculateAmount2(f9);
      float f12 = f8 * MathHelper.calculateAmount(f9);
      if (sunAngle > 0.5) {
         f10 = -f7;
         f11 = -f11;
         f12 = -f12;
      }

      shadowLightPositionVector[0] = f10;
      shadowLightPositionVector[1] = f11;
      shadowLightPositionVector[2] = f12;
      shadowLightPositionVector[3] = 0.0F;
      GL11.glGetFloat(2983, (FloatBuffer)shadowProjection.position(0));
      SMath.invertMat4FBFA(
         (FloatBuffer)shadowProjectionInverse.position(0), (FloatBuffer)shadowProjection.position(0), faShadowProjectionInverse, faShadowProjection
      );
      shadowProjection.position(0);
      shadowProjectionInverse.position(0);
      GL11.glGetFloat(2982, (FloatBuffer)shadowModelView.position(0));
      SMath.invertMat4FBFA(
         (FloatBuffer)shadowModelViewInverse.position(0), (FloatBuffer)shadowModelView.position(0), faShadowModelViewInverse, faShadowModelView
      );
      shadowModelView.position(0);
      shadowModelViewInverse.position(0);
      handleText("gbufferProjection", false, projection);
      handleText("gbufferProjectionInverse", false, projectionInverse);
      handleText("gbufferPreviousProjection", false, previousProjection);
      handleText("gbufferModelView", false, modelView);
      handleText("gbufferModelViewInverse", false, modelViewInverse);
      handleText("gbufferPreviousModelView", false, previousModelView);
      handleText("shadowProjection", false, shadowProjection);
      handleText("shadowProjectionInverse", false, shadowProjectionInverse);
      handleText("shadowModelView", false, shadowModelView);
      handleText("shadowModelViewInverse", false, shadowModelViewInverse);
      mc.gameSettings.setNumber(1);
      checkGLError("setCamera");
   }

   public static void endBlockEntities() {
      if (isRenderingWorld) {
         checkGLError("endBlockEntities");
         handleNumber(lightmapEnabled ? 3 : 2);
         ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
      }
   }

   private static IntBuffer[] nextIntBufferArray(int n, int n2) {
      IntBuffer[] intBufferArray = new IntBuffer[n];

      for (int i = 0; i < n; i++) {
         intBufferArray[i] = nextIntBuffer(n2);
      }

      return intBufferArray;
   }

   private static FloatBuffer nextFloatBuffer(int n) {
      ByteBuffer byteBuffer = bigBuffer;
      int n2 = byteBuffer.limit();
      byteBuffer.position(n2).limit(n2 + n * 4);
      return byteBuffer.asFloatBuffer();
   }

   public static boolean isMoon() {
      return !shaderPackMoon.isFalse();
   }

   private static void deleteCustomTextures(CustomTexture[] customTextureArray) {
      if (customTextureArray != null) {
         for (CustomTexture customTexture : customTextureArray) {
            ITextureObject texture = customTexture.getTexture();
            GlStateManager.deleteTexture(texture.getGlTextureId());
         }
      }
   }

   public static boolean isRenderBackFace(EnumWorldBlockLayer enumWorldBlockLayer) {
      switch (Shaders.SwitchMap1.$SwitchMap$net$minecraft$util$EnumWorldBlockLayer[enumWorldBlockLayer.ordinal()]) {
         case 1:
            return shaderPackBackFaceSolid.isTrue();
         case 2:
            return shaderPackBackFaceCutout.isTrue();
         case 3:
            return shaderPackBackFaceCutoutMipped.isTrue();
         case 4:
            return shaderPackBackFaceTranslucent.isTrue();
         default:
            return false;
      }
   }

   public static void beginLivingDamage() {
      if (isRenderingWorld) {
         ShadersTex.bindTexture(defaultTexture);
         if (!isShadowPass) {
            setDrawBuffers(drawBuffersColorAtt0);
         }
      }
   }

   public static int checkGLError(String string) {
      int n = GL11.glGetError();
      boolean flag = true;
      if (n != 0) {
         if (n == 1286) {
            int n2 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
            System.err.format("GL error 0x%04X: %s (Fb status 0x%04X) at %s\n", n, GLU.gluErrorString(n), n2, string);
         } else {
            System.err.format("GL error 0x%04X: %s at %s\n", n, GLU.gluErrorString(n), string);
         }
      }

      return n;
   }

   public static void beginWater() {
      if (isRenderingWorld) {
         if (!isShadowPass) {
            handleNumber(12);
            GlStateManager.enableBlend();
         }

         GlStateManager.depthMask(true);
      }
   }

   public static void setBlockEntityId(TileEntity tileEntity) {
      if (isRenderingWorld && !isShadowPass && uniform_blockEntityId.isDefined()) {
         Block blockType = tileEntity.getBlockType();
         int n = Block.getIdFromBlock(blockType);
         uniform_blockEntityId.setValue(n);
      }
   }

   public static int getPixelFormat(int n) {
      fogMode = n;
      return n;
   }

   private static int calculateNumber(int n, String string, String string2) {
      checkGLError("pre setupProgram");
      int n2 = ARBShaderObjects.glCreateProgramObjectARB();
      checkGLError("create");
      if (n2 != 0) {
         progUseMidTexCoordAttrib = false;
         progUseTangentAttrib = false;
         progArbGeometryShader4 = false;
         int n3 = calculateNumber(string);
         int n4 = calculateNumber2(string2);
         checkGLError("create");
         if (n3 == 0 && n4 == 0) {
            ARBShaderObjects.glDeleteObjectARB(n2);
            n2 = 0;
         } else {
            if (n3 != 0) {
               ARBShaderObjects.glAttachObjectARB(n2, n3);
               checkGLError("attach");
            }

            if (n4 != 0) {
               ARBShaderObjects.glAttachObjectARB(n2, n4);
               checkGLError("attach");
            }

            if (progUseMidTexCoordAttrib) {
               ARBVertexShader.glBindAttribLocationARB(n2, entityAttrib, "mc_Entity");
               checkGLError("mc_Entity");
            }

            if (progUseTangentAttrib) {
               ARBVertexShader.glBindAttribLocationARB(n2, midTexCoordAttrib, "mc_midTexCoord");
               checkGLError("mc_midTexCoord");
            }

            if (progArbGeometryShader4) {
               ARBVertexShader.glBindAttribLocationARB(n2, tangentAttrib, "at_tangent");
               checkGLError("at_tangent");
            }

            ARBShaderObjects.glLinkProgramARB(n2);
            if (GL20.glGetProgrami(n2, 35714) != 1) {
               SMCLog.severe("Error linking program: " + n2);
            }

            printLogInfo(n2, string + ", " + string2);
            if (n3 != 0) {
               ARBShaderObjects.glDetachObjectARB(n2, n3);
               ARBShaderObjects.glDeleteObjectARB(n3);
            }

            if (n4 != 0) {
               ARBShaderObjects.glDetachObjectARB(n2, n4);
               ARBShaderObjects.glDeleteObjectARB(n4);
            }

            intValueArray2[n] = n2;
            handleNumber(n);
            ARBShaderObjects.glValidateProgramARB(n2);
            handleNumber(0);
            printLogInfo(n2, string + ", " + string2);
            int n5 = GL20.glGetProgrami(n2, 35715);
            if (n5 != 1) {
               String string3 = "\"";
               printChatAndLogError("[Shaders] Error: Invalid program " + string3 + TEXT_ARRAY[n] + string3);
               ARBShaderObjects.glDeleteObjectARB(n2);
               n2 = 0;
            }
         }
      }

      return n2;
   }

   public static boolean isDynamicHandLight() {
      return shaderPackDynamicHandLight.isDefault() || shaderPackDynamicHandLight.isTrue();
   }

   public static void pushEntity(int n, int n2) {
      entityDataIndex++;
      entityData[entityDataIndex * 2] = n & 65535 | n2 << 16;
      entityData[entityDataIndex * 2 + 1] = 0;
   }

   public static void endLivingDamage() {
      if (isRenderingWorld && !isShadowPass) {
         setDrawBuffers(intBufferArray[16]);
      }
   }

   public static boolean shouldRenderClouds(GameSettings gameSettings) {
      if (!shaderPackLoaded) {
         return true;
      } else {
         checkGLError("shouldRenderClouds");
         return isShadowPass ? configCloudShadow : gameSettings.clouds > 0;
      }
   }

   public static void run() {
   }

   public static void loadConfig() {
      SMCLog.info("Load ShadersMod configuration.");
      boolean flag = false;

      try {
         if (!file.exists()) {
            file.mkdir();
         }
      } catch (Exception exception) {
         SMCLog.severe("Failed to open the shaderpacks directory: " + file);
      }

      shadersConfig = new PropertiesOrdered();
      shadersConfig.setProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), "");
      if (configFile.exists()) {
         try {
            FileReader fileReader = new FileReader(configFile);
            shadersConfig.load(fileReader);
            fileReader.close();
         } catch (Exception exception2) {
         }
      }

      if (!configFile.exists()) {
         try {
            storeConfig();
         } catch (Exception exception3) {
         }
      }

      EnumShaderOption[] enumShaderOptionArray = EnumShaderOption.values();

      for (EnumShaderOption enumShaderOption : enumShaderOptionArray) {
         String propertyKey = enumShaderOption.getPropertyKey();
         String valueDefault = enumShaderOption.getValueDefault();
         String string = shadersConfig.getProperty(propertyKey, valueDefault);
         setEnumShaderOption(enumShaderOption, string);
      }

      loadShaderPack();
   }

   public static boolean isRenderShadowTranslucent() {
      return !shaderPackShadowTranslucent.isFalse();
   }

   public static void endUpdateChunks() {
      checkGLError("endUpdateChunks1");
      checkFramebufferStatus("endUpdateChunks1");
      if (!isShadowPass) {
         handleNumber(7);
      }

      checkGLError("endUpdateChunks2");
      checkFramebufferStatus("endUpdateChunks2");
   }

   public static void setClearColor(float f, float f2, float f3, float f4) {
      GlStateManager.clearColor(f, f2, f3, f4);
      clearColorR = f;
      clearColorG = f2;
      clearColorB = f3;
   }

   private static int calculateNumber2(String string) {
      int n = ARBShaderObjects.glCreateShaderObjectARB(35632);
      boolean flag = true;
      if (n == 0) {
         return 0;
      } else {
         StringBuilder stringBuilder = new StringBuilder(131072);

         BufferedReader bufferedReader;
         try {
            bufferedReader = new BufferedReader(new InputStreamReader(shaderPack.getResourceAsStream(string)));
         } catch (Exception exception) {
            try {
               bufferedReader = new BufferedReader(new FileReader(new File(string)));
            } catch (Exception exception2) {
               ARBShaderObjects.glDeleteObjectARB(n);
               return 0;
            }
         }

         ShaderOption[] shaderOptionArray = getChangedOptions(shaderPackOptions);
         ArrayList arrayList = new ArrayList();

         try {
            bufferedReader = ShaderPackParser.resolveIncludes(bufferedReader, string, shaderPack, 0, arrayList, 0);

            while (true) {
               String string2 = bufferedReader.readLine();
               if (string2 == null) {
                  bufferedReader.close();
                  break;
               }

               string2 = applyOptions(string2, shaderOptionArray);
               stringBuilder.append(string2).append('\n');
               if (!string2.matches("#version .*")) {
                  if (string2.matches("uniform [ _a-zA-Z0-9]+ shadow;.*")) {
                     if (usedShadowDepthBuffers < 1) {
                        usedShadowDepthBuffers = 1;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ watershadow;.*")) {
                     waterShadowEnabled = true;
                     if (usedShadowDepthBuffers < 2) {
                        usedShadowDepthBuffers = 2;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ shadowtex0;.*")) {
                     if (usedShadowDepthBuffers < 1) {
                        usedShadowDepthBuffers = 1;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ shadowtex1;.*")) {
                     if (usedShadowDepthBuffers < 2) {
                        usedShadowDepthBuffers = 2;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ shadowcolor;.*")) {
                     if (usedShadowColorBuffers < 1) {
                        usedShadowColorBuffers = 1;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ shadowcolor0;.*")) {
                     if (usedShadowColorBuffers < 1) {
                        usedShadowColorBuffers = 1;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ shadowcolor1;.*")) {
                     if (usedShadowColorBuffers < 2) {
                        usedShadowColorBuffers = 2;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ depthtex0;.*")) {
                     if (usedDepthBuffers < 1) {
                        usedDepthBuffers = 1;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ depthtex1;.*")) {
                     if (usedDepthBuffers < 2) {
                        usedDepthBuffers = 2;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ depthtex2;.*")) {
                     if (usedDepthBuffers < 3) {
                        usedDepthBuffers = 3;
                     }
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ gdepth;.*")) {
                     if (gbuffersFormat[1] == 6408) {
                        gbuffersFormat[1] = 34836;
                     }
                  } else if (usedColorBuffers < 5 && string2.matches("uniform [ _a-zA-Z0-9]+ gaux1;.*")) {
                     usedColorBuffers = 5;
                  } else if (usedColorBuffers < 6 && string2.matches("uniform [ _a-zA-Z0-9]+ gaux2;.*")) {
                     usedColorBuffers = 6;
                  } else if (usedColorBuffers < 7 && string2.matches("uniform [ _a-zA-Z0-9]+ gaux3;.*")) {
                     usedColorBuffers = 7;
                  } else if (usedColorBuffers < 8 && string2.matches("uniform [ _a-zA-Z0-9]+ gaux4;.*")) {
                     usedColorBuffers = 8;
                  } else if (usedColorBuffers < 5 && string2.matches("uniform [ _a-zA-Z0-9]+ colortex4;.*")) {
                     usedColorBuffers = 5;
                  } else if (usedColorBuffers < 6 && string2.matches("uniform [ _a-zA-Z0-9]+ colortex5;.*")) {
                     usedColorBuffers = 6;
                  } else if (usedColorBuffers < 7 && string2.matches("uniform [ _a-zA-Z0-9]+ colortex6;.*")) {
                     usedColorBuffers = 7;
                  } else if (usedColorBuffers < 8 && string2.matches("uniform [ _a-zA-Z0-9]+ colortex7;.*")) {
                     usedColorBuffers = 8;
                  } else if (string2.matches("uniform [ _a-zA-Z0-9]+ centerDepthSmooth;.*")) {
                     centerDepthSmoothEnabled = true;
                  } else if (string2.matches("/\\* SHADOWRES:[0-9]+ \\*/.*")) {
                     String[] stringArray = string2.split("(:| )", 4);
                     SMCLog.info("Shadow map resolution: " + stringArray[2]);
                     spShadowMapWidth = spShadowMapHeight = Integer.parseInt(stringArray[2]);
                     shadowMapWidth = shadowMapHeight = Math.round(spShadowMapWidth * configShadowResMul);
                  } else if (string2.matches("[ \t]*const[ \t]*int[ \t]*shadowMapResolution[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray2 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Shadow map resolution: " + stringArray2[1]);
                     spShadowMapWidth = spShadowMapHeight = Integer.parseInt(stringArray2[1]);
                     shadowMapWidth = shadowMapHeight = Math.round(spShadowMapWidth * configShadowResMul);
                  } else if (string2.matches("/\\* SHADOWFOV:[0-9\\.]+ \\*/.*")) {
                     String[] stringArray3 = string2.split("(:| )", 4);
                     SMCLog.info("Shadow map field of view: " + stringArray3[2]);
                     shadowMapFOV = Float.parseFloat(stringArray3[2]);
                     shadowMapIsOrtho = false;
                  } else if (string2.matches("/\\* SHADOWHPL:[0-9\\.]+ \\*/.*")) {
                     String[] stringArray4 = string2.split("(:| )", 4);
                     SMCLog.info("Shadow map half-plane: " + stringArray4[2]);
                     shadowMapHalfPlane = Float.parseFloat(stringArray4[2]);
                     shadowMapIsOrtho = true;
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*shadowDistance[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray5 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Shadow map distance: " + stringArray5[1]);
                     shadowMapHalfPlane = Float.parseFloat(stringArray5[1]);
                     shadowMapIsOrtho = true;
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*shadowDistanceRenderMul[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray6 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Shadow distance render mul: " + stringArray6[1]);
                     shadowDistanceRenderMul = Float.parseFloat(stringArray6[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*shadowIntervalSize[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray7 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Shadow map interval size: " + stringArray7[1]);
                     shadowIntervalSize = Float.parseFloat(stringArray7[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*generateShadowMipmap[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("Generate shadow mipmap");
                     Arrays.fill(shadowMipmapEnabled, true);
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*generateShadowColorMipmap[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("Generate shadow color mipmap");
                     Arrays.fill(shadowColorMipmapEnabled, true);
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*shadowHardwareFiltering[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("Hardware shadow filtering enabled.");
                     Arrays.fill(shadowHardwareFilteringEnabled, true);
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*shadowHardwareFiltering0[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowHardwareFiltering0");
                     shadowHardwareFilteringEnabled[0] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*shadowHardwareFiltering1[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowHardwareFiltering1");
                     shadowHardwareFilteringEnabled[1] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowtex0Mipmap|shadowtexMipmap)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowtex0Mipmap");
                     shadowMipmapEnabled[0] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowtex1Mipmap)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowtex1Mipmap");
                     shadowMipmapEnabled[1] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowcolor0Mipmap|shadowColor0Mipmap)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowcolor0Mipmap");
                     shadowColorMipmapEnabled[0] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowcolor1Mipmap|shadowColor1Mipmap)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowcolor1Mipmap");
                     shadowColorMipmapEnabled[1] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowtex0Nearest|shadowtexNearest|shadow0MinMagNearest)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowtex0Nearest");
                     shadowFilterNearest[0] = true;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*(shadowtex1Nearest|shadow1MinMagNearest)[ \t]*=[ \t]*true[ \t]*;.*")) {
                     SMCLog.info("shadowtex1Nearest");
                     shadowFilterNearest[1] = true;
                  } else if (string2.matches(
                     "[ \t]*const[ \t]*bool[ \t]*(shadowcolor0Nearest|shadowColor0Nearest|shadowColor0MinMagNearest)[ \t]*=[ \t]*true[ \t]*;.*"
                  )) {
                     SMCLog.info("shadowcolor0Nearest");
                     shadowColorFilterNearest[0] = true;
                  } else if (string2.matches(
                     "[ \t]*const[ \t]*bool[ \t]*(shadowcolor1Nearest|shadowColor1Nearest|shadowColor1MinMagNearest)[ \t]*=[ \t]*true[ \t]*;.*"
                  )) {
                     SMCLog.info("shadowcolor1Nearest");
                     shadowColorFilterNearest[1] = true;
                  } else if (string2.matches("/\\* WETNESSHL:[0-9\\.]+ \\*/.*")) {
                     String[] stringArray8 = string2.split("(:| )", 4);
                     SMCLog.info("Wetness halflife: " + stringArray8[2]);
                     wetnessHalfLife = Float.parseFloat(stringArray8[2]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*wetnessHalflife[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray9 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Wetness halflife: " + stringArray9[1]);
                     wetnessHalfLife = Float.parseFloat(stringArray9[1]);
                  } else if (string2.matches("/\\* DRYNESSHL:[0-9\\.]+ \\*/.*")) {
                     String[] stringArray10 = string2.split("(:| )", 4);
                     SMCLog.info("Dryness halflife: " + stringArray10[2]);
                     drynessHalfLife = Float.parseFloat(stringArray10[2]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*drynessHalflife[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray11 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Dryness halflife: " + stringArray11[1]);
                     drynessHalfLife = Float.parseFloat(stringArray11[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*eyeBrightnessHalflife[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray12 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Eye brightness halflife: " + stringArray12[1]);
                     eyeBrightnessHalflife = Float.parseFloat(stringArray12[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*centerDepthHalflife[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray13 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Center depth halflife: " + stringArray13[1]);
                     centerDepthSmoothHalflife = Float.parseFloat(stringArray13[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*sunPathRotation[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray14 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Sun path rotation: " + stringArray14[1]);
                     sunPathRotation = Float.parseFloat(stringArray14[1]);
                  } else if (string2.matches("[ \t]*const[ \t]*float[ \t]*ambientOcclusionLevel[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray15 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("AO Level: " + stringArray15[1]);
                     aoLevel = Config.limit(Float.parseFloat(stringArray15[1]), 0.0F, 1.0F);
                  } else if (string2.matches("[ \t]*const[ \t]*int[ \t]*superSamplingLevel[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray16 = string2.split("(=[ \t]*|;)");
                     int n2 = Integer.parseInt(stringArray16[1]);
                     if (n2 > 1) {
                        SMCLog.info("Super sampling level: " + n2 + "x");
                        superSamplingLevel = n2;
                     } else {
                        superSamplingLevel = 1;
                     }
                  } else if (string2.matches("[ \t]*const[ \t]*int[ \t]*noiseTextureResolution[ \t]*=[ \t]*-?[0-9.]+f?;.*")) {
                     String[] stringArray17 = string2.split("(=[ \t]*|;)");
                     SMCLog.info("Noise texture enabled");
                     SMCLog.info("Noise texture resolution: " + stringArray17[1]);
                     noiseTextureResolution = Integer.parseInt(stringArray17[1]);
                     noiseTextureEnabled = true;
                  } else if (string2.matches("[ \t]*const[ \t]*int[ \t]*\\w+Format[ \t]*=[ \t]*[RGBA0123456789FUI_SNORM]*[ \t]*;.*")) {
                     Matcher matcher = PATTERN.matcher(string2);
                     matcher.matches();
                     String string3 = matcher.group(1);
                     String string4 = matcher.group(2);
                     int n3 = getBufferIndexFromString(string3);
                     int n4 = getTextureFormatFromString(string4);
                     if (n3 >= 0 && n4 != 0) {
                        gbuffersFormat[n3] = n4;
                        SMCLog.handleText2("%s format: %s", string3, string4);
                     }
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*\\w+Clear[ \t]*=[ \t]*false[ \t]*;.*")) {
                     if (string.matches(".*composite[0-9]?.fsh")) {
                        Matcher matcher2 = PATTERN2.matcher(string2);
                        matcher2.matches();
                        String string5 = matcher2.group(1);
                        int n5 = getBufferIndexFromString(string5);
                        if (n5 >= 0) {
                           gbuffersClear[n5] = false;
                           SMCLog.handleText2("%s clear disabled", string5);
                        }
                     }
                  } else if (string2.matches("/\\* GAUX4FORMAT:RGBA32F \\*/.*")) {
                     SMCLog.info("gaux4 format : RGB32AF");
                     gbuffersFormat[7] = 34836;
                  } else if (string2.matches("/\\* GAUX4FORMAT:RGB32F \\*/.*")) {
                     SMCLog.info("gaux4 format : RGB32F");
                     gbuffersFormat[7] = 34837;
                  } else if (string2.matches("/\\* GAUX4FORMAT:RGB16 \\*/.*")) {
                     SMCLog.info("gaux4 format : RGB16");
                     gbuffersFormat[7] = 32852;
                  } else if (string2.matches("[ \t]*const[ \t]*bool[ \t]*\\w+MipmapEnabled[ \t]*=[ \t]*true[ \t]*;.*")) {
                     if (string.matches(".*composite[0-9]?.fsh") || string.matches(".*final.fsh")) {
                        Matcher matcher3 = PATTERN3.matcher(string2);
                        matcher3.matches();
                        String string6 = matcher3.group(1);
                        int n6 = getBufferIndexFromString(string6);
                        if (n6 >= 0) {
                           intValue |= 1 << n6;
                           SMCLog.handleText2("%s mipmap enabled", string6);
                        }
                     }
                  } else if (string2.matches("/\\* DRAWBUFFERS:[0-7N]* \\*/.*")) {
                     String[] stringArray18 = string2.split("(:| )", 4);
                     text2 = stringArray18[2];
                  }
               }
            }
         } catch (Exception exception3) {
            SMCLog.severe("Couldn't read " + string + "!");
            exception3.printStackTrace();
            ARBShaderObjects.glDeleteObjectARB(n);
            return 0;
         }

         if (FLAG) {
            saveShader(string, stringBuilder.toString());
         }

         ARBShaderObjects.glShaderSourceARB(n, stringBuilder);
         ARBShaderObjects.glCompileShaderARB(n);
         if (GL20.glGetShaderi(n, 35713) != 1) {
            SMCLog.severe("Error compiling fragment shader: " + string);
         }

         printShaderLogInfo(n, string, arrayList);
         return n;
      }
   }

   public static int setEntityData1(int n) {
      entityData[entityDataIndex * 2] = entityData[entityDataIndex * 2] & 65535 | n << 16;
      return n;
   }

   public static void beginBlockEntities() {
      if (isRenderingWorld) {
         checkGLError("beginBlockEntities");
         handleNumber(13);
      }
   }

   public static void beginUpdateChunks() {
      checkGLError("beginUpdateChunks1");
      checkFramebufferStatus("beginUpdateChunks1");
      if (!isShadowPass) {
         handleNumber(7);
      }

      checkGLError("beginUpdateChunks2");
      checkFramebufferStatus("beginUpdateChunks2");
   }

   public static void beginRenderPass(int n, float f, long l) {
      if (!isShadowPass) {
         EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
         GL11.glViewport(0, 0, renderWidth, renderHeight);
         activeDrawBuffers = null;
         ShadersTex.bindNSTextures(defaultTexture.getMultiTexID());
         handleNumber(2);
         checkGLError("end beginRenderPass");
      }
   }

   private static void saveOptionProperties(IShaderPack iShaderPack, Properties properties) throws IOException {
      String string = text6 + "/" + iShaderPack.getName() + ".txt";
      File file = new File(Minecraft.getMinecraft().mcDataDir, string);
      boolean flag = true;
      if (properties.isEmpty()) {
         file.delete();
      } else {
         FileOutputStream fileOutputStream = new FileOutputStream(file);
         properties.store(fileOutputStream, (String)null);
         fileOutputStream.flush();
         fileOutputStream.close();
      }
   }

   public static void nextEntity(Entity entity) {
      if (isRenderingWorld) {
         handleNumber(16);
         setEntityId(entity);
      }
   }

   private static void saveShader(String string, String string2) {
      try {
         File file3 = new File(file, "debug/" + string);
         file3.getParentFile().mkdirs();
         Config.writeFile(file3, string2);
      } catch (IOException ioException) {
         Config.warn("Error saving: " + string);
         ioException.printStackTrace();
      }
   }

   public static void storeConfig() {
      SMCLog.info("Save ShadersMod configuration.");
      boolean flag = true;
      if (shadersConfig == null) {
         shadersConfig = new PropertiesOrdered();
      }

      EnumShaderOption[] enumShaderOptionArray = EnumShaderOption.values();

      for (EnumShaderOption enumShaderOption : enumShaderOptionArray) {
         String propertyKey = enumShaderOption.getPropertyKey();
         String string = getEnumShaderOption(enumShaderOption);
         shadersConfig.setProperty(propertyKey, string);
      }

      try {
         FileWriter fileWriter = new FileWriter(configFile);
         shadersConfig.store(fileWriter, (String)null);
         fileWriter.close();
      } catch (Exception exception) {
         SMCLog.severe("Error saving configuration: " + exception.getClass().getName() + ": " + exception.getMessage());
      }
   }

   public static boolean isOldLighting() {
      return !configOldLighting.isDefault() ? configOldLighting.isTrue() : shaderPackOldLighting.isDefault() || shaderPackOldLighting.isTrue();
   }

   private static void resizeShadow() {
      needResizeShadow = false;
      shadowMapWidth = Math.round(spShadowMapWidth * configShadowResMul);
      shadowMapHeight = Math.round(spShadowMapHeight * configShadowResMul);
      setupShadowFrameBuffer();
   }

   public static void setShaderPack(String string) {
      currentShaderName = string;
      shadersConfig.setProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), string);
      loadShaderPack();
   }

   public static boolean isSun() {
      return !shaderPackSun.isFalse();
   }

   public static void handleText(String string, float f, float f2, float f3) {
      int n = intValueArray2[ProgramCount];
      boolean flag = false;
      if (n != 0) {
         int n2 = ARBShaderObjects.glGetUniformLocationARB(n, string);
         ARBShaderObjects.glUniform3fARB(n2, f, f2, f3);
         calculateNumber(TEXT_ARRAY[ProgramCount], string);
      }
   }

   public static ShaderOption[] getShaderPackOptions(String string) {
      ShaderOption[] shaderOptionArray = (ShaderOption[])shaderPackOptions.clone();
      if (shaderPackGuiScreens == null) {
         if (shaderPackProfiles != null) {
            ShaderOptionProfile shaderOptionProfile = new ShaderOptionProfile(shaderPackProfiles, shaderOptionArray);
            shaderOptionArray = (ShaderOption[])Config.addObjectToArray(shaderOptionArray, shaderOptionProfile, 0);
         }

         return getVisibleOptions(shaderOptionArray);
      } else {
         String string2 = string != null ? "screen." + string : "screen";
         ShaderOption[] shaderOptionArray2 = (ShaderOption[])shaderPackGuiScreens.get(string2);
         if (shaderOptionArray2 == null) {
            return new ShaderOption[0];
         } else {
            ArrayList arrayList = new ArrayList();

            for (ShaderOption shaderOption : shaderOptionArray2) {
               if (shaderOption == null) {
                  arrayList.add((ShaderOption)null);
               } else if (shaderOption instanceof ShaderOptionRest) {
                  ShaderOption[] shaderOptionArray3 = getShaderOptionsRest(shaderPackGuiScreens, shaderOptionArray);
                  arrayList.addAll(Arrays.asList(shaderOptionArray3));
               } else {
                  arrayList.add(shaderOption);
               }
            }

            return (ShaderOption[])arrayList.toArray(new ShaderOption[arrayList.size()]);
         }
      }
   }

   public static void endClouds() {
      fogEnabled = false;
      handleText("fogMode", 0);
      entityData[entityDataIndex * 2] = 0;
      entityData[entityDataIndex * 2 + 1] = 0;
      entityDataIndex--;
      handleNumber(lightmapEnabled ? 3 : 2);
   }

   public static void handleText(String string, int n) {
      int n2 = intValueArray2[ProgramCount];
      if (n2 != 0) {
         int n3 = ARBShaderObjects.glGetUniformLocationARB(n2, string);
         ARBShaderObjects.glUniform1iARB(n3, n);
         calculateNumber(TEXT_ARRAY[ProgramCount], string);
      }
   }

   public static void endRender() {
      if (isShadowPass) {
         checkGLError("shadow endRender");
      } else {
         if (!isCompositeRendered) {
            renderCompositeFinal();
         }

         isRenderingWorld = false;
         GlStateManager.colorMask(true, true, true, true);
         handleNumber(0);
         GlStateManager.disableLighting();
         GlStateManager.matrixMode(0);
         GlStateManager.matrixMode(1);
         GlStateManager.disableColorMaterial();
         checkGLError("endRender end");
      }
   }

   private static void setupNoiseTexture() {
      if (noiseTexture == null) {
         noiseTexture = new HFNoiseTexture(noiseTextureResolution, noiseTextureResolution);
      }
   }

   public static void handleMinecraft(Minecraft minecraft, float f) {
      checkGLError("pre beginRender");
      checkWorldChanged(mc.theWorld);
      mc = minecraft;
      mc.mcProfiler.startSection("init");
      entityRenderer = mc.entityRenderer;
      boolean flag = isShaderPackInitialized;

      label141: {
         IllegalStateException illegalStateException;
         try {
            if (flag) {
               break label141;
            }

            try {
               init();
               break label141;
            } catch (IllegalStateException illegalStateException2) {
               illegalStateException = illegalStateException2;
            }
         } catch (IllegalArgumentException illegalArgumentException) {
            throw createException(illegalArgumentException);
         }

         if (Config.normalize(illegalStateException.getMessage()).equals("Function is not supported")) {
            printChatAndLogError("[Shaders] Error: " + illegalStateException.getMessage());
            illegalStateException.printStackTrace();
            setShaderPack(text);
            return;
         }
      }

      if (mc.displayWidth != renderDisplayWidth || mc.displayHeight != renderDisplayHeight) {
         resize();
      }

      if (needResizeShadow) {
         resizeShadow();
      }

      worldTime = mc.theWorld.getWorldTime();
      diffWorldTime = (worldTime - lastWorldTime) % 24000L;
      if (diffWorldTime < 0L) {
         diffWorldTime += 24000L;
      }

      lastWorldTime = worldTime;
      moonPhase = mc.theWorld.getMoonPhase();
      frameCounter++;
      if (frameCounter >= 720720) {
         frameCounter = 0;
      }

      systemTime = System.currentTimeMillis();
      if (lastSystemTime == 0L) {
         lastSystemTime = systemTime;
      }

      diffSystemTime = systemTime - lastSystemTime;
      lastSystemTime = systemTime;
      frameTime = (float)diffSystemTime / 1000.0F;
      frameTimeCounter = frameTimeCounter + frameTime;
      frameTimeCounter %= 3600.0F;
      rainStrength = minecraft.theWorld.getRainStrength(f);
      float f2 = (float)diffSystemTime * 0.01F;
      float f3 = (float)Math.exp(Math.log(0.5) * f2 / (wetness < rainStrength ? drynessHalfLife : wetnessHalfLife));
      wetness = wetness * f3 + rainStrength * (1.0F - f3);
      Entity renderViewEntity = mc.getRenderViewEntity();
      if (renderViewEntity != null) {
         flag2 = renderViewEntity instanceof EntityLivingBase && ((EntityLivingBase)renderViewEntity).isPlayerSleeping();
         eyePosY = (float)renderViewEntity.posY * f + (float)renderViewEntity.lastTickPosY * (1.0F - f);
         eyeBrightness = renderViewEntity.getBrightnessForRender(f);
         f3 = (float)diffSystemTime * 0.01F;
         float f4 = (float)Math.exp(Math.log(0.5) * f3 / eyeBrightnessHalflife);
         eyeBrightnessFadeX = eyeBrightnessFadeX * f4 + (eyeBrightness & 65535) * (1.0F - f4);
         eyeBrightnessFadeY = eyeBrightnessFadeY * f4 + (eyeBrightness >> 16) * (1.0F - f4);
         isEyeInWater = mc.gameSettings.getNumber() == 0 && !flag2 && mc.thePlayer.isInsideOfMaterial(Material.water) ? 1 : 0;
         if (mc.thePlayer != null) {
            nightVision = 0.0F;
            if (mc.thePlayer.isPotionActive(Potion.nightVision)) {
               nightVision = Config.getMinecraft().entityRenderer.getNightVisionBrightness(mc.thePlayer, f);
            }

            blindness = 0.0F;
            if (mc.thePlayer.isPotionActive(Potion.blindness)) {
               int duration = mc.thePlayer.getActivePotionEffect(Potion.blindness).getDuration();
               blindness = Config.limit(duration / 20.0F, 0.0F, 1.0F);
            }
         }

         Vec3d vec3d = mc.theWorld.getSkyColor(renderViewEntity, f);
         vec3d = CustomColors.getWorldSkyColor(vec3d, currentWorld, renderViewEntity, f);
         skyColorR = (float)vec3d.doubleValue;
         skyColorG = (float)vec3d.doubleValue3;
         skyColorB = (float)vec3d.doubleValue2;
      }

      isRenderingWorld = true;
      isCompositeRendered = false;
      if (usedShadowDepthBuffers >= 1) {
         GlStateManager.setActiveTexture(33988);
         GlStateManager.bindTexture(sfbDepthTextures.get(0));
         if (usedShadowDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33989);
            GlStateManager.bindTexture(sfbDepthTextures.get(1));
         }
      }

      GlStateManager.setActiveTexture(33984);

      for (int i = 0; i < usedColorBuffers; i++) {
         GlStateManager.bindTexture(INT_VALUE_ARRAY[i]);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
         GlStateManager.bindTexture(INT_VALUE_ARRAY[8 + i]);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
      }

      GlStateManager.bindTexture(0);

      for (int j = 0; j < 4 && 4 + j < usedColorBuffers; j++) {
         GlStateManager.setActiveTexture(33991 + j);
         GlStateManager.bindTexture(dfbColorTextures.get(4 + j));
      }

      GlStateManager.setActiveTexture(33990);
      GlStateManager.bindTexture(dfbDepthTextures.get(0));
      if (usedDepthBuffers >= 2) {
         GlStateManager.setActiveTexture(33995);
         GlStateManager.bindTexture(dfbDepthTextures.get(1));
         if (usedDepthBuffers >= 3) {
            GlStateManager.setActiveTexture(33996);
            GlStateManager.bindTexture(dfbDepthTextures.get(2));
         }
      }

      for (int k = 0; k < usedShadowColorBuffers; k++) {
         GlStateManager.setActiveTexture(33997 + k);
         GlStateManager.bindTexture(sfbColorTextures.get(k));
      }

      if (noiseTextureEnabled) {
         GlStateManager.setActiveTexture(33984 + noiseTexture.textureUnit);
         GlStateManager.bindTexture(noiseTexture.getID());
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
      }

      bindCustomTextures(customTextureArray);
      GlStateManager.setActiveTexture(33984);
      doubleValue3 = cameraPositionX;
      doubleValue2 = cameraPositionY;
      doubleValue = cameraPositionZ;
      previousProjection.position(0);
      projection.position(0);
      previousProjection.put(projection);
      previousProjection.position(0);
      projection.position(0);
      previousModelView.position(0);
      modelView.position(0);
      previousModelView.put(modelView);
      previousModelView.position(0);
      modelView.position(0);
      checkGLError("beginRender");
      ShadersRender.handleEntityRenderer(entityRenderer, f);
      mc.mcProfiler.endSection();
      EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);

      for (int l = 0; l < usedColorBuffers; l++) {
         INT_VALUE_ARRAY3[l] = 0;
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + l, 3553, INT_VALUE_ARRAY[l], 0);
      }

      checkGLError("end beginRender");
   }

   public static void setSkyColor(Vec3d vec3d) {
      skyColorR = (float)vec3d.doubleValue;
      skyColorG = (float)vec3d.doubleValue3;
      skyColorB = (float)vec3d.doubleValue2;
      handleText("skyColor", skyColorR, skyColorG, skyColorB);
   }

   public static void run3() {
      if (isRenderingWorld) {
         handleNumber(1);
      }
   }

   public static void uninit() {
      if (isShaderPackInitialized) {
         checkGLError("Shaders.uninit pre");

         for (int i = 0; i < 33; i++) {
            if (intValueArray[i] != 0) {
               ARBShaderObjects.glDeleteObjectARB(intValueArray[i]);
               checkGLError("del programRef");
            }

            intValueArray[i] = 0;
            intValueArray2[i] = 0;
            textArray2[i] = null;
            intBufferArray[i] = null;
            intValueArray3[i] = 0;
         }

         if (dfb != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(dfb);
            dfb = 0;
            checkGLError("del dfb");
         }

         if (sfb != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(sfb);
            sfb = 0;
            checkGLError("del sfb");
         }

         if (dfbDepthTextures != null) {
            GlStateManager.deleteTextures(dfbDepthTextures);
            fillIntBufferZero(dfbDepthTextures);
            checkGLError("del dfbDepthTextures");
         }

         if (dfbColorTextures != null) {
            GlStateManager.deleteTextures(dfbColorTextures);
            fillIntBufferZero(dfbColorTextures);
            checkGLError("del dfbTextures");
         }

         if (sfbDepthTextures != null) {
            GlStateManager.deleteTextures(sfbDepthTextures);
            fillIntBufferZero(sfbDepthTextures);
            checkGLError("del shadow depth");
         }

         if (sfbColorTextures != null) {
            GlStateManager.deleteTextures(sfbColorTextures);
            fillIntBufferZero(sfbColorTextures);
            checkGLError("del shadow color");
         }

         if (dfbDrawBuffers != null) {
            fillIntBufferZero(dfbDrawBuffers);
         }

         if (noiseTexture != null) {
            noiseTexture.deleteTexture();
            noiseTexture = null;
         }

         SMCLog.info("Uninit");
         shadowPassInterval = 0;
         shouldSkipDefaultShadow = false;
         isShaderPackInitialized = false;
         checkGLError("Shaders.uninit");
      }
   }

   public static int setEntityData2(int n) {
      entityData[entityDataIndex * 2 + 1] = entityData[entityDataIndex * 2 + 1] & -65536 | n & 65535;
      return n;
   }

   private static void clearDirectory(File file) {
      if (file.exists() && file.isDirectory()) {
         File[] fileArray = file.listFiles();
         if (fileArray != null) {
            for (File file4 : fileArray) {
               if (file4.isDirectory()) {
                  clearDirectory(file4);
               }

               file4.delete();
            }
         }
      }
   }

   public static void readCenterDepth() {
      if (!isShadowPass && centerDepthSmoothEnabled) {
         tempDirectFloatBuffer.clear();
         GL11.glReadPixels(renderWidth / 2, renderHeight / 2, 1, 1, 6402, 5126, tempDirectFloatBuffer);
         centerDepth = tempDirectFloatBuffer.get(0);
         float f = (float)diffSystemTime * 0.01F;
         float f2 = (float)Math.exp(Math.log(0.5) * f / centerDepthSmoothHalflife);
         centerDepthSmooth = centerDepthSmooth * f2 + centerDepth * (1.0F - f2);
      }
   }

   private static boolean printLogInfo(int n, String string) {
      IntBuffer intBuffer = BufferUtils.createIntBuffer(1);
      ARBShaderObjects.glGetObjectParameterARB(n, 35716, intBuffer);
      int n2 = intBuffer.get();
      if (n2 > 1) {
         ByteBuffer byteBuffer = BufferUtils.createByteBuffer(n2);
         intBuffer.flip();
         ARBShaderObjects.glGetInfoLogARB(n, intBuffer, byteBuffer);
         byte[] bArray = new byte[n2];
         byteBuffer.get(bArray);
         if (bArray[n2 - 1] == 0) {
            bArray[n2 - 1] = 10;
         }

         String string2 = new String(bArray);
         SMCLog.info("Info log: " + string + "\n" + string2);
         return false;
      } else {
         return true;
      }
   }

   public static void popEntity() {
      configAntialiasingLevel += 2;
      configAntialiasingLevel = configAntialiasingLevel / 2 * 2;
      if (configAntialiasingLevel > 4) {
         configAntialiasingLevel = 0;
      }

      configAntialiasingLevel = Config.limit(configAntialiasingLevel, 0, 4);
   }

   private static String applyOptions(String string, ShaderOption[] shaderOptionArray) {
      if (shaderOptionArray != null && shaderOptionArray.length > 0) {
         for (ShaderOption shaderOption : shaderOptionArray) {
            String name = shaderOption.getName();
            if (shaderOption.matchesLine(string)) {
               string = shaderOption.getSourceLine();
               break;
            }
         }
      }

      return string;
   }

   public static void endWater() {
      if (isRenderingWorld) {
         if (isShadowPass) {
         }

         handleNumber(lightmapEnabled ? 3 : 2);
      }
   }

   public static void printIntBuffer(String string, IntBuffer intBuffer) {
      StringBuilder stringBuilder = new StringBuilder(128);
      stringBuilder.append(string).append(" [pos ").append(intBuffer.position()).append(" lim ").append(intBuffer.limit()).append(" cap ").append(intBuffer.capacity()).append(" :");
      int n = intBuffer.limit();
      boolean flag = false;

      for (int i = 0; i < n; i++) {
         stringBuilder.append(" ").append(intBuffer.get(i));
      }

      stringBuilder.append("]");
      SMCLog.info(stringBuilder.toString());
   }

   public static void setFogMode(int n) {
      GlStateManager.setFog(n);
      if (fogEnabled) {
         handleText("fogMode", n);
      }
   }

   private static void resize() {
      renderDisplayWidth = mc.displayWidth;
      renderDisplayHeight = mc.displayHeight;
      renderWidth = Math.round(renderDisplayWidth * configRenderResMul);
      renderHeight = Math.round(renderDisplayHeight * configRenderResMul);
      setupFrameBuffer();
   }

   private static ShaderOption[] getShaderOptionsRest(Map<String, ShaderOption[]> map, ShaderOption[] shaderOptionArray) {
      HashSet hashSet = new HashSet();
      boolean flag = true;

      for (String string : map.keySet()) {
         ShaderOption[] shaderOptionArray2 = (ShaderOption[])map.get(string);

         for (ShaderOption shaderOption : shaderOptionArray2) {
            if (shaderOption != null) {
               hashSet.add(shaderOption.getName());
            }
         }
      }

      ArrayList arrayList = new ArrayList();

      for (ShaderOption shaderOption2 : shaderOptionArray) {
         if (shaderOption2.isVisible()) {
            String name = shaderOption2.getName();
            if (!hashSet.contains(name)) {
               arrayList.add(shaderOption2);
            }
         }
      }

      return (ShaderOption[])arrayList.toArray(new ShaderOption[arrayList.size()]);
   }

   public static void beginWeather() {
      if (!isShadowPass) {
         if (usedDepthBuffers >= 3) {
            GlStateManager.setActiveTexture(33996);
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
            GlStateManager.setActiveTexture(33984);
         }

         GlStateManager.enableDepth();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.enableAlpha();
         handleNumber(20);
      }
   }

   public static void setUpPosition() {
      FloatBuffer floatBuffer = tempMatrixDirectBuffer;
      floatBuffer.clear();
      GL11.glGetFloat(2982, floatBuffer);
      floatBuffer.get(tempMat, 0, 16);
      SMath.multiplyMat4xVec4(upPosition, tempMat, upPosModelView);
      handleText("upPosition", upPosition[0], upPosition[1], upPosition[2]);
   }

   private static <T extends Exception> T createException(T t) {
      return t;
   }

   public static void disableTexture2D() {
      if (isRenderingSky) {
         handleNumber(4);
      } else if (ProgramCount == 2 || ProgramCount == 3) {
         handleNumber(1);
      }
   }

   private static int getTextureFormatFromString(String string) {
      string = string.trim();
      boolean flag = false;

      for (int i = 0; i < formatNames.length; i++) {
         String string2 = formatNames[i];
         if (string.equals(string2)) {
            return formatIds[i];
         }
      }

      return 0;
   }

   public static void setFogColor(float f, float f2, float f3) {
      fogColorR = f;
      fogColorG = f2;
      fogColorB = f3;
   }

   public static void renderCompositeFinal() {
      if (!isShadowPass) {
         checkGLError("pre-renderCompositeFinal");
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, 1.0, 0.0, 1.0, 0.0, 1.0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         GlStateManager.disableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableDepth();
         GlStateManager.depthFunc(519);
         GlStateManager.depthMask(false);
         GlStateManager.disableLighting();
         if (usedShadowDepthBuffers >= 1) {
            GlStateManager.setActiveTexture(33988);
            GlStateManager.bindTexture(sfbDepthTextures.get(0));
            if (usedShadowDepthBuffers >= 2) {
               GlStateManager.setActiveTexture(33989);
               GlStateManager.bindTexture(sfbDepthTextures.get(1));
            }
         }

         for (int i = 0; i < usedColorBuffers; i++) {
            GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[i]);
            GlStateManager.bindTexture(INT_VALUE_ARRAY[i]);
         }

         GlStateManager.setActiveTexture(33990);
         GlStateManager.bindTexture(dfbDepthTextures.get(0));
         if (usedDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33995);
            GlStateManager.bindTexture(dfbDepthTextures.get(1));
            if (usedDepthBuffers >= 3) {
               GlStateManager.setActiveTexture(33996);
               GlStateManager.bindTexture(dfbDepthTextures.get(2));
            }
         }

         for (int j = 0; j < usedShadowColorBuffers; j++) {
            GlStateManager.setActiveTexture(33997 + j);
            GlStateManager.bindTexture(sfbColorTextures.get(j));
         }

         if (noiseTextureEnabled) {
            GlStateManager.setActiveTexture(33984 + noiseTexture.textureUnit);
            GlStateManager.bindTexture(noiseTexture.getID());
            GL11.glTexParameteri(3553, 10242, 10497);
            GL11.glTexParameteri(3553, 10243, 10497);
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexParameteri(3553, 10241, 9729);
         }

         bindCustomTextures(customTextureArray2);
         GlStateManager.setActiveTexture(33984);

         for (int k = 0; k < usedColorBuffers; k++) {
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + k, 3553, INT_VALUE_ARRAY[8 + k], 0);
         }

         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, dfbDepthTextures.get(0), 0);
         GL20.glDrawBuffers(dfbDrawBuffers);
         checkGLError("pre-composite");

         for (int l = 0; l < 8; l++) {
            if (intValueArray2[21 + l] != 0) {
               handleNumber(21 + l);
               checkGLError(TEXT_ARRAY[21 + l]);
               if (activeCompositeMipmapSetting != 0) {
                  genCompositeMipmap();
               }

               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glBegin(7);
               GL11.glTexCoord2f(0.0F, 0.0F);
               GL11.glVertex3f(0.0F, 0.0F, 0.0F);
               GL11.glTexCoord2f(1.0F, 0.0F);
               GL11.glVertex3f(1.0F, 0.0F, 0.0F);
               GL11.glTexCoord2f(1.0F, 1.0F);
               GL11.glVertex3f(1.0F, 1.0F, 0.0F);
               GL11.glTexCoord2f(0.0F, 1.0F);
               GL11.glVertex3f(0.0F, 1.0F, 0.0F);
               GL11.glEnd();

               for (int m = 0; m < usedColorBuffers; m++) {
                  if (FLAG_ARRAY[21 + l][m]) {
                     int n = INT_VALUE_ARRAY3[m];
                     int n2 = INT_VALUE_ARRAY3[m] = 8 - n;
                     GlStateManager.setActiveTexture(33984 + colorTextureImageUnit[m]);
                     GlStateManager.bindTexture(INT_VALUE_ARRAY[n2 + m]);
                     EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + m, 3553, INT_VALUE_ARRAY[n + m], 0);
                  }
               }

               GlStateManager.setActiveTexture(33984);
            }
         }

         checkGLError("composite");
         isRenderingDfb = false;
         mc.getFramebuffer().bindFramebuffer(true);
         OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, OpenGlHelper.GL_COLOR_ATTACHMENT0, 3553, mc.getFramebuffer().framebufferTexture, 0);
         GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight);
         if (EntityRenderer.anaglyphEnable) {
            boolean flag = EntityRenderer.anaglyphField != 0;
            GlStateManager.colorMask(flag, !flag, !flag, true);
         }

         GlStateManager.depthMask(true);
         GL11.glClearColor(clearColorR, clearColorG, clearColorB, 1.0F);
         GL11.glClear(16640);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         GlStateManager.disableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableDepth();
         GlStateManager.depthFunc(519);
         GlStateManager.depthMask(false);
         checkGLError("pre-final");
         handleNumber(29);
         checkGLError("final");
         if (activeCompositeMipmapSetting != 0) {
            genCompositeMipmap();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glBegin(7);
         GL11.glTexCoord2f(0.0F, 0.0F);
         GL11.glVertex3f(0.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 0.0F);
         GL11.glVertex3f(1.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 1.0F);
         GL11.glVertex3f(1.0F, 1.0F, 0.0F);
         GL11.glTexCoord2f(0.0F, 1.0F);
         GL11.glVertex3f(0.0F, 1.0F, 0.0F);
         GL11.glEnd();
         checkGLError("renderCompositeFinal");
         isCompositeRendered = true;
         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.depthFunc(515);
         GlStateManager.depthMask(true);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         handleNumber(0);
      }
   }

   private static IntBuffer fillIntBufferZero(IntBuffer intBuffer) {
      int n = intBuffer.limit();
      boolean flag = true;

      for (int i = intBuffer.position(); i < n; i++) {
         intBuffer.put(i, 0);
      }

      return intBuffer;
   }

   private static boolean printShaderLogInfo(int n, String string, List<String> list) {
      BufferUtils.createIntBuffer(1);
      int n2 = GL20.glGetShaderi(n, 35716);
      if (n2 <= 1) {
         return true;
      } else {
         for (int i = 0; i < list.size(); i++) {
            String string2 = (String)list.get(i);
            SMCLog.info("File: " + (i + 1) + " = " + string2);
         }

         String string3 = GL20.glGetShaderInfoLog(n, n2);
         SMCLog.info("Shader info log: " + string + "\n" + string3);
         return false;
      }
   }

   public static void updateBlockLightLevel() {
      if (isOldLighting()) {
         blockLightLevel05 = 0.5F;
         blockLightLevel06 = 0.6F;
         blockLightLevel08 = 0.8F;
      } else {
         blockLightLevel05 = 1.0F;
         blockLightLevel06 = 1.0F;
         blockLightLevel08 = 1.0F;
      }
   }

   public static void setEntityId(Entity entity) {
      if (isRenderingWorld && !isShadowPass && uniform_entityId.isDefined()) {
         int n = EntityList.getEntityID(entity);
         uniform_entityId.setValue(n);
      }
   }

   public static boolean isProgramPath(String string) {
      if (string == null) {
         return false;
      } else if (string.length() <= 0) {
         return false;
      } else {
         int n = string.lastIndexOf("/");
         if (n >= 0) {
            string = string.substring(n + 1);
         }

         return Arrays.asList(TEXT_ARRAY).contains(string);
      }
   }

   public static int calculateNumber(String string, String string2, String string3) {
      int n = GL11.glGetError();
      boolean flag = true;
      if (n != 0) {
         System.err.format("GL error 0x%04x: %s at %s %s %s\n", n, GLU.gluErrorString(n), string, string2, string3);
      }

      return n;
   }

   public static int checkFramebufferStatus(String string) {
      int n = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
      boolean flag = false;
      if (n != 36053) {
         System.err.format("FramebufferStatus 0x%04X at %s\n", n, string);
      }

      return n;
   }

   public static InputStream getShaderPackResourceStream(String string) {
      return shaderPack == null ? null : shaderPack.getResourceAsStream(string);
   }

   private static void saveShaderPackOptions(ShaderOption[] shaderOptionArray, IShaderPack iShaderPack) {
      Properties properties = new Properties();
      boolean flag = true;
      if (shaderPackOptions != null) {
         for (ShaderOption shaderOption : shaderOptionArray) {
            if (shaderOption.isChanged() && shaderOption.isEnabled()) {
               properties.setProperty(shaderOption.getName(), shaderOption.getValue());
            }
         }
      }

      try {
         saveOptionProperties(iShaderPack, properties);
      } catch (IOException ioException) {
         Config.warn("[Shaders] Error saving configuration for " + shaderPack.getName());
         ioException.printStackTrace();
      }
   }

   private static boolean isTranslucentBlock(ItemStack itemStack) {
      if (itemStack == null) {
         return false;
      } else {
         Item item = itemStack.getItem();
         if (item == null) {
            return false;
         } else if (!(item instanceof ItemBlock)) {
            return false;
         } else {
            ItemBlock itemBlock = (ItemBlock)item;
            Block block = itemBlock.getBlock();
            if (block == null) {
               return false;
            } else {
               EnumWorldBlockLayer blockLayer = block.getBlockLayer();
               return blockLayer == EnumWorldBlockLayer.TRANSLUCENT;
            }
         }
      }
   }

   public static void endFPOverlay() {
   }

   private static void loadShaderPackDimensions() {
      shaderPackDimensions.clear();
      boolean flag = true;

      for (int i = -128; i <= 128; i++) {
         String string = "/shaders/world" + i;
         if (shaderPack.hasDirectory(string)) {
            shaderPackDimensions.add(i);
         }
      }

      if (!shaderPackDimensions.isEmpty()) {
         Integer[] integerArray = (Integer[])shaderPackDimensions.toArray(new Integer[shaderPackDimensions.size()]);
         Config.handleText("[Shaders] Worlds: " + Config.arrayToString(integerArray));
      }
   }

   public static void enableLightmap() {
      lightmapEnabled = true;
      if (ProgramCount == 2) {
         handleNumber(3);
      }
   }

   public static void checkShadersModInstalled() {
      try {
         Class clazz = Class.forName("net.shadersmod.transform.SMCClassTransformer");
      } catch (Throwable throwable) {
         return;
      }

      throw new RuntimeException("Shaders Mod detected. Please remove it, OptiFine has built-in support for shaders.");
   }

   public static String getEnumShaderOption(EnumShaderOption enumShaderOption) {
      switch (Shaders.SwitchMap1.$SwitchMap$net$optifine$shaders$config$EnumShaderOption[enumShaderOption.ordinal()]) {
         case 1:
            return Integer.toString(configAntialiasingLevel);
         case 2:
            return Boolean.toString(configNormalMap);
         case 3:
            return Boolean.toString(configSpecularMap);
         case 4:
            return Float.toString(configRenderResMul);
         case 5:
            return Float.toString(configShadowResMul);
         case 6:
            return Float.toString(configHandDepthMul);
         case 7:
            return Boolean.toString(configCloudShadow);
         case 8:
            return configOldHandLight.getPropertyValue();
         case 9:
            return configOldLighting.getPropertyValue();
         case 10:
            return currentShaderName;
         case 11:
            return Boolean.toString(configTweakBlockDamage);
         case 12:
            return Boolean.toString(configShadowClipFrustrum);
         case 13:
            return Integer.toString(configTexMinFilB);
         case 14:
            return Integer.toString(configTexMinFilN);
         case 15:
            return Integer.toString(configTexMinFilS);
         case 16:
            return Integer.toString(configTexMagFilB);
         case 17:
            return Integer.toString(configTexMagFilB);
         case 18:
            return Integer.toString(configTexMagFilB);
         default:
            throw new IllegalArgumentException("Unknown option: " + enumShaderOption);
      }
   }

   public static void handleNumber2(int n) {
      GL11.glEnable(n);
      if (n == 3553) {
         enableTexture2D();
      } else if (n == 2912) {
         fogEnabled = true;
         handleText("fogMode", fogMode);
      }
   }

   private static String createText(boolean flag) {
      return flag ? "Y" : "N";
   }

   public static void disableLightmap() {
      lightmapEnabled = false;
      if (ProgramCount == 3) {
         handleNumber(2);
      }
   }

   public static void loadShaderPack() {
      boolean flag = shaderPackLoaded;
      boolean flag5 = true;
      boolean oldLighting = isOldLighting();
      shaderPackLoaded = false;
      if (shaderPack != null) {
         shaderPack.close();
         shaderPack = null;
         shaderPackResources.clear();
         shaderPackDimensions.clear();
         shaderPackOptions = null;
         shaderPackProfiles = null;
         shaderPackGuiScreens = null;
         shaderPackClouds.resetValue();
         shaderPackOldHandLight.resetValue();
         shaderPackDynamicHandLight.resetValue();
         shaderPackOldLighting.resetValue();
         resetCustomTextures();
      }

      boolean flag7 = false;
      if (Config.isAntialiasing()) {
         SMCLog.info("Shaders can not be loaded, Antialiasing is enabled: " + Config.getAntialiasingLevel() + "x");
         flag7 = true;
      }

      if (Config.isAnisotropicFiltering()) {
         SMCLog.info("Shaders can not be loaded, Anisotropic Filtering is enabled: " + Config.getAnisotropicFilterLevel() + "x");
         flag7 = true;
      }

      String string = shadersConfig.getProperty(EnumShaderOption.SHADER_PACK.getPropertyKey(), text4);
      if (!string.isEmpty() && !string.equals(text) && !flag7) {
         if (string.equals(text4)) {
            shaderPack = new ShaderPackDefault();
            shaderPackLoaded = true;
         } else {
            try {
               File file3 = new File(file, string);
               if (file3.isDirectory()) {
                  shaderPack = new ShaderPackFolder(string, file3);
                  shaderPackLoaded = true;
               } else if (file3.isFile() && string.toLowerCase().endsWith(".zip")) {
                  shaderPack = new ShaderPackZip(string, file3);
                  shaderPackLoaded = true;
               }
            } catch (Exception exception) {
            }
         }
      }

      if (shaderPack != null) {
         SMCLog.info("Loaded shaderpack: " + getShaderPackName());
      } else {
         SMCLog.info("No shaderpack loaded.");
         shaderPack = new ShaderPackNone();
      }

      loadShaderPackResources();
      loadShaderPackDimensions();
      shaderPackOptions = loadShaderPackOptions();
      loadShaderPackProperties();
      boolean flag8 = shaderPackLoaded != flag;
      boolean flag9 = isOldLighting() != oldLighting;
      if (flag8 || flag9) {
         DefaultVertexFormats.updateVertexFormats();
         if (Reflector.reflectorClass37.isActive()) {
            Reflector.reflectorField2.handleObject(null);
            Reflector.reflectorMethod97.handleObject(null);
         }

         updateBlockLightLevel();
         mc.scheduleResourcesRefresh();
      }
   }

   private static int getBufferIndexFromString(String string) {
      return string.equals("colortex0") || string.equals("gcolor")
         ? 0
         : (
            string.equals("colortex1") || string.equals("gdepth")
               ? 1
               : (
                  string.equals("colortex2") || string.equals("gnormal")
                     ? 2
                     : (
                        string.equals("colortex3") || string.equals("composite")
                           ? 3
                           : (
                              string.equals("colortex4") || string.equals("gaux1")
                                 ? 4
                                 : (
                                    string.equals("colortex5") || string.equals("gaux2")
                                       ? 5
                                       : (
                                          !string.equals("colortex6") && !string.equals("gaux3")
                                             ? (!string.equals("colortex7") && !string.equals("gaux4") ? -1 : 7)
                                             : 6
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public static String getFramebufferStatusText(int n) {
      String string = Integer.toString(n);
      return Integer.parseInt(string.substring(1, 3)) + "." + Integer.parseInt(string.substring(3, 5)) + "." + Integer.parseInt(string.substring(5));
   }

   public static ShaderOption[] getChangedOptions(ShaderOption[] shaderOptionArray) {
      ArrayList arrayList = new ArrayList();
      boolean flag = false;

      for (ShaderOption shaderOption : shaderOptionArray) {
         if (shaderOption.isEnabled() && shaderOption.isChanged()) {
            arrayList.add(shaderOption);
         }
      }

      return (ShaderOption[])arrayList.toArray(new ShaderOption[arrayList.size()]);
   }

   public static void sglFogi(int n, int n2) {
      GL11.glFogi(n, n2);
      if (n == 2917) {
         fogMode = n2;
         if (fogEnabled) {
            handleText("fogMode", fogMode);
         }
      }
   }

   private static void setupShadowFrameBuffer() {
      if (usedShadowDepthBuffers != 0) {
         if (sfb != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(sfb);
            GlStateManager.deleteTextures(sfbDepthTextures);
            GlStateManager.deleteTextures(sfbColorTextures);
         }

         sfb = EXTFramebufferObject.glGenFramebuffersEXT();
         EXTFramebufferObject.glBindFramebufferEXT(36160, sfb);
         GL11.glDrawBuffer(0);
         GL11.glReadBuffer(0);
         GL11.glGenTextures((IntBuffer)sfbDepthTextures.clear().limit(usedShadowDepthBuffers));
         GL11.glGenTextures((IntBuffer)sfbColorTextures.clear().limit(usedShadowColorBuffers));
         sfbDepthTextures.position(0);
         sfbColorTextures.position(0);

         for (int i = 0; i < usedShadowDepthBuffers; i++) {
            GlStateManager.bindTexture(sfbDepthTextures.get(i));
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            int n = shadowFilterNearest[i] ? 9728 : 9729;
            GL11.glTexParameteri(3553, 10241, n);
            GL11.glTexParameteri(3553, 10240, n);
            if (shadowHardwareFilteringEnabled[i]) {
               GL11.glTexParameteri(3553, 34892, 34894);
            }

            GL11.glTexImage2D(3553, 0, 6402, shadowMapWidth, shadowMapHeight, 0, 6402, 5126, (FloatBuffer)null);
         }

         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, sfbDepthTextures.get(0), 0);
         checkGLError("FT sd");

         for (int j = 0; j < usedShadowColorBuffers; j++) {
            GlStateManager.bindTexture(sfbColorTextures.get(j));
            GL11.glTexParameterf(3553, 10242, 10496.0F);
            GL11.glTexParameterf(3553, 10243, 10496.0F);
            int n2 = shadowColorFilterNearest[j] ? 9728 : 9729;
            GL11.glTexParameteri(3553, 10241, n2);
            GL11.glTexParameteri(3553, 10240, n2);
            GL11.glTexImage2D(3553, 0, 6408, shadowMapWidth, shadowMapHeight, 0, 32993, 33639, (ByteBuffer)null);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + j, 3553, sfbColorTextures.get(j), 0);
            checkGLError("FT sc");
         }

         GlStateManager.bindTexture(0);
         if (usedShadowColorBuffers > 0) {
            GL20.glDrawBuffers(sfbDrawBuffers);
         }

         int n3 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
         if (n3 != 36053) {
            printChatAndLogError("[Shaders] Error: Failed creating shadow framebuffer! (Status " + n3 + ")");
         } else {
            SMCLog.info("Shadow framebuffer created.");
         }
      }
   }

   private static void printChatAndLogError(String string) {
      SMCLog.severe(string);
      mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(string));
   }

   private static Properties loadOptionProperties(IShaderPack iShaderPack) throws IOException {
      Properties properties = new Properties();
      String string = text6 + "/" + iShaderPack.getName() + ".txt";
      File file = new File(Minecraft.getMinecraft().mcDataDir, string);
      boolean flag = false;
      if (file.exists() && file.isFile() && file.canRead()) {
         FileInputStream fileInputStream = new FileInputStream(file);
         properties.load(fileInputStream);
         fileInputStream.close();
         return properties;
      } else {
         return properties;
      }
   }

   public static int calculateNumber(String string, String string2) {
      int n = GL11.glGetError();
      boolean flag = true;
      if (n != 0) {
         System.err.format("GL error 0x%04x: %s at %s %s\n", n, GLU.gluErrorString(n), string, string2);
      }

      return n;
   }

   private static void resetCustomTextures() {
      deleteCustomTextures(customTextureArray);
      deleteCustomTextures(customTextureArray2);
      customTextureArray = null;
      customTextureArray2 = null;
   }

   static {
      drawBuffersNone.limit(0);
      drawBuffersColorAtt0.put(36064).position(0).limit(1);
   }

   private static void bindCustomTextures(CustomTexture[] customTextureArray) {
      if (customTextureArray != null) {
         for (CustomTexture customTexture : customTextureArray) {
            GlStateManager.setActiveTexture(33984 + customTexture.getTextureUnit());
            ITextureObject texture = customTexture.getTexture();
            GlStateManager.bindTexture(texture.getGlTextureId());
         }
      }
   }

   public static void setEntityColor(float f, float f2, float f3, float f4) {
      if (isRenderingWorld && !isShadowPass) {
         uniform_entityColor.setValue(f, f2, f3, f4);
      }
   }

   private static ShaderOption[] loadShaderPackOptions() {
      try {
         ShaderOption[] shaderOptionArray = ShaderPackParser.parseShaderPackOptions(shaderPack, TEXT_ARRAY, shaderPackDimensions);
         Properties properties = loadOptionProperties(shaderPack);

         for (ShaderOption shaderOption : shaderOptionArray) {
            String string = properties.getProperty(shaderOption.getName());
            if (string != null) {
               shaderOption.resetValue();
               if (!shaderOption.setValue(string)) {
                  Config.warn("[Shaders] Invalid value, option: " + shaderOption.getName() + ", value: " + string);
               }
            }
         }

         return shaderOptionArray;
      } catch (IOException ioException) {
         Config.warn("[Shaders] Error reading configuration for " + shaderPack.getName());
         ioException.printStackTrace();
         return null;
      }
   }

   public static boolean isVignette() {
      return !shaderPackVignette.isFalse();
   }

   public static ArrayList listOfShaders() {
      ArrayList arrayList = new ArrayList();
      arrayList.add(text);
      boolean flag = true;
      arrayList.add(text4);

      try {
         if (!file.exists()) {
            file.mkdir();
         }

         File[] fileArray = file.listFiles();

         for (File file3 : fileArray) {
            String name = file3.getName();
            if (file3.isDirectory()) {
               File file4 = new File(file3, "shaders");
               if (file4.exists() && file4.isDirectory()) {
                  arrayList.add(name);
               }
            } else if (file3.isFile() && name.toLowerCase().endsWith(".zip")) {
               arrayList.add(name);
            }
         }
      } catch (Exception exception) {
      }

      return arrayList;
   }

   public static boolean isUnderwaterOverlay() {
      return !shaderPackUnderwaterOverlay.isFalse();
   }

   public static void setDrawBuffers(IntBuffer intBuffer) {
      if (intBuffer == null) {
         intBuffer = drawBuffersNone;
      }

      if (activeDrawBuffers != intBuffer) {
         activeDrawBuffers = intBuffer;
         GL20.glDrawBuffers(intBuffer);
      }
   }

   public static void endLeash() {
      loadShaderPackResources();
   }

   public static void drawHorizon() {
      WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();
      float f = mc.gameSettings.renderDistanceChunks * 16;
      double d = f * 0.9238;
      double d2 = f * 0.3826;
      double d3 = -d2;
      double d4 = -d;
      double d5 = 16.0;
      double d6 = -cameraPositionY;
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);
      worldRenderer.pos(d3, d6, d4).endVertex();
      worldRenderer.pos(d3, d5, d4).endVertex();
      worldRenderer.pos(d4, d5, d3).endVertex();
      worldRenderer.pos(d4, d6, d3).endVertex();
      worldRenderer.pos(d4, d6, d3).endVertex();
      worldRenderer.pos(d4, d5, d3).endVertex();
      worldRenderer.pos(d4, d5, d2).endVertex();
      worldRenderer.pos(d4, d6, d2).endVertex();
      worldRenderer.pos(d4, d6, d2).endVertex();
      worldRenderer.pos(d4, d5, d2).endVertex();
      worldRenderer.pos(d3, d5, d2).endVertex();
      worldRenderer.pos(d3, d6, d2).endVertex();
      worldRenderer.pos(d3, d6, d2).endVertex();
      worldRenderer.pos(d3, d5, d2).endVertex();
      worldRenderer.pos(d2, d5, d).endVertex();
      worldRenderer.pos(d2, d6, d).endVertex();
      worldRenderer.pos(d2, d6, d).endVertex();
      worldRenderer.pos(d2, d5, d).endVertex();
      worldRenderer.pos(d, d5, d2).endVertex();
      worldRenderer.pos(d, d6, d2).endVertex();
      worldRenderer.pos(d, d6, d2).endVertex();
      worldRenderer.pos(d, d5, d2).endVertex();
      worldRenderer.pos(d, d5, d3).endVertex();
      worldRenderer.pos(d, d6, d3).endVertex();
      worldRenderer.pos(d, d6, d3).endVertex();
      worldRenderer.pos(d, d5, d3).endVertex();
      worldRenderer.pos(d2, d5, d4).endVertex();
      worldRenderer.pos(d2, d6, d4).endVertex();
      worldRenderer.pos(d2, d6, d4).endVertex();
      worldRenderer.pos(d2, d5, d4).endVertex();
      worldRenderer.pos(d3, d5, d4).endVertex();
      worldRenderer.pos(d3, d6, d4).endVertex();
      Tessellator.getInstance().draw();
   }

   public static void endSky() {
      isRenderingSky = false;
      setDrawBuffers(dfbDrawBuffers);
      handleNumber(lightmapEnabled ? 3 : 2);
      entityData[entityDataIndex * 2] = 0;
      entityData[entityDataIndex * 2 + 1] = 0;
      entityDataIndex--;
   }

   public static void applyHandDepth() {
      if (configHandDepthMul != 1.0) {
         GL11.glScaled(1.0, 1.0, configHandDepthMul);
      }
   }

   public static void endEntities() {
      if (isRenderingWorld) {
         handleNumber(lightmapEnabled ? 3 : 2);
      }
   }

   private static void loadShaderPackProperties() {
      shaderPackClouds.resetValue();
      shaderPackOldHandLight.resetValue();
      shaderPackDynamicHandLight.resetValue();
      shaderPackOldLighting.resetValue();
      shaderPackShadowTranslucent.resetValue();
      shaderPackUnderwaterOverlay.resetValue();
      shaderPackSun.resetValue();
      shaderPackMoon.resetValue();
      shaderPackVignette.resetValue();
      shaderPackBackFaceSolid.resetValue();
      shaderPackBackFaceCutout.resetValue();
      boolean flag = false;
      shaderPackBackFaceCutoutMipped.resetValue();
      shaderPackBackFaceTranslucent.resetValue();
      BlockAliases.reset();
      if (shaderPack != null) {
         BlockAliases.update(shaderPack);
         String string = "/shaders/shaders.properties";

         try {
            InputStream inputStream = shaderPack.getResourceAsStream(string);
            if (inputStream == null) {
               return;
            }

            PropertiesOrdered propertiesOrdered = new PropertiesOrdered();
            propertiesOrdered.load(inputStream);
            inputStream.close();
            shaderPackClouds.loadFrom(propertiesOrdered);
            shaderPackOldHandLight.loadFrom(propertiesOrdered);
            shaderPackDynamicHandLight.loadFrom(propertiesOrdered);
            shaderPackOldLighting.loadFrom(propertiesOrdered);
            shaderPackShadowTranslucent.loadFrom(propertiesOrdered);
            shaderPackUnderwaterOverlay.loadFrom(propertiesOrdered);
            shaderPackSun.loadFrom(propertiesOrdered);
            shaderPackVignette.loadFrom(propertiesOrdered);
            shaderPackMoon.loadFrom(propertiesOrdered);
            shaderPackBackFaceSolid.loadFrom(propertiesOrdered);
            shaderPackBackFaceCutout.loadFrom(propertiesOrdered);
            shaderPackBackFaceCutoutMipped.loadFrom(propertiesOrdered);
            shaderPackBackFaceTranslucent.loadFrom(propertiesOrdered);
            shaderPackProfiles = ShaderPackParser.parseProfiles(propertiesOrdered, shaderPackOptions);
            shaderPackGuiScreens = ShaderPackParser.parseGuiScreens(propertiesOrdered, shaderPackProfiles, shaderPackOptions);
            customTextureArray = loadCustomTextures(propertiesOrdered, 0);
            customTextureArray2 = loadCustomTextures(propertiesOrdered, 1);
         } catch (IOException ioException) {
            Config.warn("[Shaders] Error reading: " + string);
         }
      }
   }

   public static void clearRenderBuffer() {
      if (isShadowPass) {
         checkGLError("shadow clear pre");
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, sfbDepthTextures.get(0), 0);
         GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
         GL20.glDrawBuffers(intBufferArray[30]);
         checkFramebufferStatus("shadow clear");
         GL11.glClear(16640);
         checkGLError("shadow clear");
      } else {
         checkGLError("clear pre");
         if (gbuffersClear[0]) {
            GL20.glDrawBuffers(36064);
            GL11.glClear(16384);
         }

         if (gbuffersClear[1]) {
            GL20.glDrawBuffers(36065);
            GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glClear(16384);
         }

         for (int i = 2; i < usedColorBuffers; i++) {
            if (gbuffersClear[i]) {
               GL20.glDrawBuffers(36064 + i);
               GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL11.glClear(16384);
            }
         }

         setDrawBuffers(dfbDrawBuffers);
         checkFramebufferStatus("clear");
         checkGLError("clear");
      }
   }

   public static void beginSpiderEyes() {
      if (isRenderingWorld && intValueArray2[18] != intValueArray2[0]) {
         handleNumber(18);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, 0.0F);
         GlStateManager.blendFunc(770, 771);
      }
   }

   public static void handleModelBase(ModelBase modelBase) {
      if (modelBase != null) {
         for (Object object : modelBase.boxList) {
            if (object instanceof ModelRenderer) {
               updateToggleBuffers((ModelRenderer)object);
            }
         }
      }
   }

   private static int getTextureIndex(int n, String string) {
      if (n == 0) {
         if (string.equals("texture")) {
            return 0;
         }

         if (string.equals("lightmap")) {
            return 1;
         }

         if (string.equals("normals")) {
            return 2;
         }

         if (string.equals("specular")) {
            return 3;
         }

         if (string.equals("shadowtex0") || string.equals("watershadow")) {
            return 4;
         }

         if (string.equals("shadow")) {
            return waterShadowEnabled ? 5 : 4;
         }

         if (string.equals("shadowtex1")) {
            return 5;
         }

         if (string.equals("depthtex0")) {
            return 6;
         }

         if (string.equals("gaux1")) {
            return 7;
         }

         if (string.equals("gaux2")) {
            return 8;
         }

         if (string.equals("gaux3")) {
            return 9;
         }

         if (string.equals("gaux4")) {
            return 10;
         }

         if (string.equals("depthtex1")) {
            return 12;
         }

         if (string.equals("shadowcolor0") || string.equals("shadowcolor")) {
            return 13;
         }

         if (string.equals("shadowcolor1")) {
            return 14;
         }

         if (string.equals("noisetex")) {
            return 15;
         }
      }

      if (n == 1) {
         if (string.equals("colortex0") || string.equals("colortex0")) {
            return 0;
         }

         if (string.equals("colortex1") || string.equals("gdepth")) {
            return 1;
         }

         if (string.equals("colortex2") || string.equals("gnormal")) {
            return 2;
         }

         if (string.equals("colortex3") || string.equals("composite")) {
            return 3;
         }

         if (string.equals("shadowtex0") || string.equals("watershadow")) {
            return 4;
         }

         if (string.equals("shadow")) {
            return waterShadowEnabled ? 5 : 4;
         }

         if (string.equals("shadowtex1")) {
            return 5;
         }

         if (string.equals("depthtex0") || string.equals("gdepthtex")) {
            return 6;
         }

         if (string.equals("colortex4") || string.equals("gaux1")) {
            return 7;
         }

         if (string.equals("colortex5") || string.equals("gaux2")) {
            return 8;
         }

         if (string.equals("colortex6") || string.equals("gaux3")) {
            return 9;
         }

         if (string.equals("colortex7") || string.equals("gaux4")) {
            return 10;
         }

         if (string.equals("depthtex1")) {
            return 11;
         }

         if (string.equals("depthtex2")) {
            return 12;
         }

         if (string.equals("shadowcolor0") || string.equals("shadowcolor")) {
            return 13;
         }

         if (string.equals("shadowcolor1")) {
            return 14;
         }

         if (string.equals("noisetex")) {
            return 15;
         }
      }

      return -1;
   }

   public static void enableTexture2D() {
      if (isRenderingSky) {
         handleNumber(5);
      } else if (ProgramCount == 1) {
         handleNumber(lightmapEnabled ? 3 : 2);
      }
   }

   public static void handleNumber3(int n) {
      GL11.glDisable(n);
      if (n == 3553) {
         disableTexture2D();
      } else if (n == 2912) {
         fogEnabled = false;
         handleText("fogMode", 0);
      }
   }

   public static boolean isOldHandLight() {
      return !configOldHandLight.isDefault() ? configOldHandLight.isTrue() : shaderPackOldHandLight.isDefault() || shaderPackOldHandLight.isTrue();
   }

   public static void setViewport(int n, int n2, int n3, int n4) {
      GlStateManager.colorMask(true, true, true, true);
      if (isShadowPass) {
         GL11.glViewport(0, 0, shadowMapWidth, shadowMapHeight);
      } else {
         GL11.glViewport(0, 0, renderWidth, renderHeight);
         EXTFramebufferObject.glBindFramebufferEXT(36160, dfb);
         isRenderingDfb = true;
         GlStateManager.enableCull();
         GlStateManager.enableDepth();
         setDrawBuffers(drawBuffersNone);
         handleNumber(2);
         checkGLError("beginRenderPass");
      }
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$net$minecraft$util$EnumWorldBlockLayer = new int[EnumWorldBlockLayer.values().length];
      public static final int[] $SwitchMap$net$optifine$shaders$config$EnumShaderOption;

      static {
         try {
            $SwitchMap$net$minecraft$util$EnumWorldBlockLayer[EnumWorldBlockLayer.SOLID.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumWorldBlockLayer[EnumWorldBlockLayer.CUTOUT.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumWorldBlockLayer[EnumWorldBlockLayer.CUTOUT_MIPPED.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumWorldBlockLayer[EnumWorldBlockLayer.TRANSLUCENT.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError4) {
         }

         $SwitchMap$net$optifine$shaders$config$EnumShaderOption = new int[EnumShaderOption.values().length];

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.ANTIALIASING.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError5) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.NORMAL_MAP.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError6) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SPECULAR_MAP.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError7) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.RENDER_RES_MUL.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError8) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADOW_RES_MUL.ordinal()] = 5;
         } catch (NoSuchFieldError noSuchFieldError9) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.HAND_DEPTH_MUL.ordinal()] = 6;
         } catch (NoSuchFieldError noSuchFieldError10) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.CLOUD_SHADOW.ordinal()] = 7;
         } catch (NoSuchFieldError noSuchFieldError11) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_HAND_LIGHT.ordinal()] = 8;
         } catch (NoSuchFieldError noSuchFieldError12) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.OLD_LIGHTING.ordinal()] = 9;
         } catch (NoSuchFieldError noSuchFieldError13) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADER_PACK.ordinal()] = 10;
         } catch (NoSuchFieldError noSuchFieldError14) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TWEAK_BLOCK_DAMAGE.ordinal()] = 11;
         } catch (NoSuchFieldError noSuchFieldError15) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.SHADOW_CLIP_FRUSTRUM.ordinal()] = 12;
         } catch (NoSuchFieldError noSuchFieldError16) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MIN_FIL_B.ordinal()] = 13;
         } catch (NoSuchFieldError noSuchFieldError17) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MIN_FIL_N.ordinal()] = 14;
         } catch (NoSuchFieldError noSuchFieldError18) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MIN_FIL_S.ordinal()] = 15;
         } catch (NoSuchFieldError noSuchFieldError19) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MAG_FIL_B.ordinal()] = 16;
         } catch (NoSuchFieldError noSuchFieldError20) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MAG_FIL_N.ordinal()] = 17;
         } catch (NoSuchFieldError noSuchFieldError21) {
         }

         try {
            $SwitchMap$net$optifine$shaders$config$EnumShaderOption[EnumShaderOption.TEX_MAG_FIL_S.ordinal()] = 18;
         } catch (NoSuchFieldError noSuchFieldError22) {
         }
      }
   }
}
