package net.optifine;

import wtf.novoline.utils.Vec3d;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockStem;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionHelper;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.config.ConnectedParser;
import net.optifine.config.MatchBlock;
import net.optifine.reflect.Reflector;
import net.optifine.render.RenderEnv;
import net.optifine.util.ResUtils;
import net.optifine.util.StrUtils;
import net.optifine.util.TextureUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

public class CustomColors {
   private static String paletteFormatDefault = "vanilla";
   private static CustomColormap waterColors = null;
   private static CustomColormap foliagePineColors = null;
   private static CustomColormap foliageBirchColors = null;
   private static CustomColormap swampFoliageColors = null;
   private static CustomColormap swampGrassColors = null;
   private static CustomColormap[] colorsBlockColormaps = null;
   private static CustomColormap[][] blockColormaps = (CustomColormap[][])null;
   private static CustomColormap skyColors = null;
   private static CustomColorFader skyColorFader = new CustomColorFader();
   private static CustomColormap fogColors = null;
   private static CustomColorFader fogColorFader = new CustomColorFader();
   private static CustomColormap underwaterColors = null;
   private static CustomColorFader underwaterColorFader = new CustomColorFader();
   private static CustomColormap[] customColormapArray = null;
   private static int lightmapMinDimensionId = 0;
   private static float[][] floatValueArray = new float[16][3];
   private static float[][] floatValueArray2 = new float[16][3];
   private static CustomColormap redstoneColors = null;
   private static CustomColormap xpOrbColors = null;
   private static int xpOrbTime = -1;
   private static CustomColormap durabilityColors = null;
   private static CustomColormap stemColors = null;
   private static CustomColormap stemMelonColors = null;
   private static CustomColormap stemPumpkinColors = null;
   private static CustomColormap myceliumParticleColors = null;
   private static boolean useDefaultGrassFoliageColors = true;
   private static int particleWaterColor = -1;
   private static int particlePortalColor = -1;
   private static int lilyPadColor = -1;
   private static int expBarTextColor = -1;
   private static int bossTextColor = -1;
   private static int signTextColor = -1;
   private static Vec3d vec3d2 = null;
   private static Vec3d vec3d3 = null;
   private static Vec3d vec3d = null;
   private static int[] spawnEggPrimaryColors = null;
   private static int[] spawnEggSecondaryColors = null;
   private static float[][] wolfCollarColors = (float[][])null;
   private static float[][] sheepColors = (float[][])null;
   private static int[] textColors = null;
   private static int[] mapColorsOriginal = null;
   private static int[] potionColors = null;
   private static final IBlockState BLOCK_STATE_DIRT = Blocks.dirt.getDefaultState();
   private static final IBlockState BLOCK_STATE_WATER = Blocks.water.getDefaultState();
   public static Random random = new Random();
   private static final CustomColors.IColorizer COLORIZER_GRASS = new CustomColors.IColorizer() {
      @Override
      public boolean isColorConstant() {
         return false;
      }

      @Override
      public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
         BiomeGenBase biomeGenBase = CustomColors.getColorBiome(iBlockAccess, blockPos);
         return CustomColors.getSwampGrassColors() != null && biomeGenBase == BiomeGenBase.swampland
            ? CustomColors.getSwampGrassColors().getColor(biomeGenBase, blockPos)
            : biomeGenBase.getGrassColorAtPos(blockPos);
      }
   };
   private static final CustomColors.IColorizer COLORIZER_FOLIAGE = new CustomColors.IColorizer() {
      @Override
      public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
         BiomeGenBase biomeGenBase = CustomColors.getColorBiome(iBlockAccess, blockPos);
         return CustomColors.getSwampFoliageColors() != null && biomeGenBase == BiomeGenBase.swampland
            ? CustomColors.getSwampFoliageColors().getColor(biomeGenBase, blockPos)
            : biomeGenBase.getFoliageColorAtPos(blockPos);
      }

      @Override
      public boolean isColorConstant() {
         return false;
      }
   };
   private static final CustomColors.IColorizer COLORIZER_FOLIAGE_PINE = new CustomColors.IColorizer() {
      @Override
      public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
         return CustomColors.getFoliagePineColors() != null ? CustomColors.getFoliagePineColors().getColor(iBlockAccess, blockPos) : 6396257;
      }

      @Override
      public boolean isColorConstant() {
         return CustomColors.getFoliagePineColors() == null;
      }
   };
   private static final CustomColors.IColorizer COLORIZER_FOLIAGE_BIRCH = new CustomColors.IColorizer() {
      @Override
      public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
         return CustomColors.getFoliageBirchColors() != null ? CustomColors.getFoliageBirchColors().getColor(iBlockAccess, blockPos) : 8431445;
      }

      @Override
      public boolean isColorConstant() {
         return CustomColors.getFoliageBirchColors() == null;
      }
   };
   private static final CustomColors.IColorizer COLORIZER_WATER = new CustomColors.IColorizer() {
      @Override
      public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
         BiomeGenBase biomeGenBase = CustomColors.getColorBiome(iBlockAccess, blockPos);
         return CustomColors.getWaterColors() != null
            ? CustomColors.getWaterColors().getColor(biomeGenBase, blockPos)
            : (Reflector.reflectorClass16.isActive() ? Reflector.createInt3(biomeGenBase, Reflector.reflectorClass16) : biomeGenBase.waterColorMultiplier);
      }

      @Override
      public boolean isColorConstant() {
         return false;
      }
   };

   public static void handleEntityFX(EntityFX entityFX, IBlockAccess iBlockAccess, double d, double d2, double d3) {
      if (waterColors != null || blockColormaps != null) {
         BlockPos blockPos = new BlockPos(d, d2, d3);
         RenderEnv renderEnv = RenderEnv.createRenderEnv(iBlockAccess, BLOCK_STATE_WATER, blockPos);
         int n = getFluidColor(iBlockAccess, BLOCK_STATE_WATER, blockPos, renderEnv);
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         if (particleWaterColor >= 0) {
            int n5 = particleWaterColor >> 16 & 0xFF;
            int n6 = particleWaterColor >> 8 & 0xFF;
            int n7 = particleWaterColor & 0xFF;
            f *= n5 / 255.0F;
            f2 *= n6 / 255.0F;
            f3 *= n7 / 255.0F;
         }

         entityFX.setRBGColorF(f, f2, f3);
      }
   }

   public static Vec3d createVec3d2(Vec3d vec3d, IBlockAccess iBlockAccess, double d, double d2, double d3) {
      if (skyColors == null) {
         return vec3d;
      } else {
         int n = skyColors.getColorSmooth(iBlockAccess, d, d2, d3, 3);
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         float f4 = (float)vec3d.doubleValue / 0.5F;
         float f5 = (float)vec3d.doubleValue3 / 0.66275F;
         float f6 = (float)vec3d.doubleValue2;
         f *= f4;
         f2 *= f5;
         f3 *= f6;
         return skyColorFader.getColor(f, f2, f3);
      }
   }

   public static void updateReddustFX(EntityFX entityFX, IBlockAccess iBlockAccess, double d, double d2, double d3) {
      if (redstoneColors != null) {
         IBlockState iBlockState = iBlockAccess.getBlockState(new BlockPos(d, d2, d3));
         int n = getRedstoneLevel(iBlockState, 15);
         int n2 = redstoneColors.getColor(n);
         int n3 = n2 >> 16 & 0xFF;
         int n4 = n2 >> 8 & 0xFF;
         int n5 = n2 & 0xFF;
         float f = n3 / 255.0F;
         float f2 = n4 / 255.0F;
         float f3 = n5 / 255.0F;
         entityFX.setRBGColorF(f, f2, f3);
      }
   }

   private static Vec3d createVec3d2(Vec3d vec3d) {
      return vec3d2 == null ? vec3d : vec3d2;
   }

   public static Vec3d createVec3d(Vec3d vec3d, WorldClient worldClient, Entity entity, float f) {
      int dimensionId = worldClient.provider.getDimensionId();
      switch (dimensionId) {
         case -1:
            vec3d = createVec3d2(vec3d);
            break;
         case 0:
            Minecraft minecraft = Minecraft.getMinecraft();
            vec3d = createVec3d(vec3d, minecraft.theWorld, entity.posX, entity.posY + 1.0, entity.posZ);
            break;
         case 1:
            vec3d = createVec3d(vec3d);
      }

      return vec3d;
   }

   private static int[] getMapColors() {
      MapColor[] mapColorArray = MapColor.mapColorArray;
      int[] nArray = new int[mapColorArray.length];
      Arrays.fill(nArray, -1);

      for (int i = 0; i < mapColorArray.length && i < nArray.length; i++) {
         MapColor mapColor = mapColorArray[i];
         if (mapColor != null) {
            nArray[i] = mapColor.colorValue;
         }
      }

      return nArray;
   }

   public static boolean checkWorld(World world, float f, int[] nArray, boolean flag) {
      if (world == null) {
         return false;
      } else if (customColormapArray == null) {
         return false;
      } else {
         int dimensionId = world.provider.getDimensionId();
         int n2 = dimensionId - lightmapMinDimensionId;
         if (n2 >= 0 && n2 < customColormapArray.length) {
            CustomColormap customColormap = customColormapArray[n2];
            if (customColormap == null) {
               return false;
            } else {
               int height = customColormap.getHeight();
               if (flag && height < 64) {
                  return false;
               } else {
                  int width = customColormap.getWidth();
                  if (width < 16) {
                     warn("Invalid lightmap width: " + width + " for dimension: " + dimensionId);
                     customColormapArray[n2] = null;
                     return false;
                  } else {
                     int n = 0;
                     if (flag) {
                        n = width * 16 * 2;
                     }

                     float f2 = 1.1666666F * (world.getSunBrightness(1.0F) - 0.2F);
                     if (world.getLastLightningBolt() > 0) {
                        f2 = 1.0F;
                     }

                     f2 = Config.limitTo1(f2);
                     float f3 = f2 * (width - 1);
                     float f4 = Config.limitTo1(f + 0.5F) * (width - 1);
                     float f5 = Config.limitTo1(Config.getGameSettings().gammaSetting);
                     boolean flag2 = f5 > 1.0E-4F;
                     float[][] colorsRgb = customColormap.getColorsRgb();
                     handleAmountArray(colorsRgb, f3, n, width, floatValueArray);
                     handleAmountArray(colorsRgb, f4, n + 16 * width, width, floatValueArray2);
                     float[] fArray = new float[3];

                     for (int i = 0; i < 16; i++) {
                        for (int j = 0; j < 16; j++) {
                           for (int k = 0; k < 3; k++) {
                              float f6 = Config.limitTo1(floatValueArray[i][k] + floatValueArray2[j][k]);
                              if (flag2) {
                                 float f7 = 1.0F - f6;
                                 f7 = 1.0F - f7 * f7 * f7 * f7;
                                 f6 = f5 * f7 + (1.0F - f5) * f6;
                              }

                              fArray[k] = f6;
                           }

                           int n6 = (int)(fArray[0] * 255.0F);
                           int n7 = (int)(fArray[1] * 255.0F);
                           int n8 = (int)(fArray[2] * 255.0F);
                           nArray[i * 16 + j] = 0xFF000000 | n6 << 16 | n7 << 8 | n8;
                        }
                     }

                     return true;
                  }
               }
            }
         } else {
            return false;
         }
      }
   }

   private static CustomColormap[][] readBlockColormaps(String[] stringArray, CustomColormap[] customColormapArray, int n, int n2) {
      String[] stringArray2 = ResUtils.collectFiles(stringArray, new String[]{".properties"});
      Arrays.sort(stringArray2);
      ArrayList arrayList = new ArrayList();

      for (int i = 0; i < stringArray2.length; i++) {
         String string = stringArray2[i];
         dbg("Block colormap: " + string);

         try {
            ResourceLocation resourceLocation = new ResourceLocation("minecraft", string);
            InputStream inputStream = Config.getResourceStream(resourceLocation);
            if (inputStream == null) {
               warn("File not found: " + string);
            } else {
               Properties properties = new Properties();
               properties.load(inputStream);
               CustomColormap customColormap = new CustomColormap(properties, string, n, n2, paletteFormatDefault);
               if (customColormap.isValid(string) && customColormap.isValidMatchBlocks(string)) {
                  addToBlockList(customColormap, arrayList);
               }
            }
         } catch (FileNotFoundException fileNotFoundException) {
            warn("File not found: " + string);
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      if (customColormapArray != null) {
         for (int j = 0; j < customColormapArray.length; j++) {
            CustomColormap customColormap2 = customColormapArray[j];
            addToBlockList(customColormap2, arrayList);
         }
      }

      return arrayList.size() <= 0 ? (CustomColormap[][])null : blockListToArray(arrayList);
   }

   public static Vec3d getWorldSkyColor(Vec3d vec3d, World world, Entity entity, float f) {
      int dimensionId = world.provider.getDimensionId();
      switch (dimensionId) {
         case 0:
            Minecraft minecraft = Minecraft.getMinecraft();
            vec3d = createVec3d2(vec3d, minecraft.theWorld, entity.posX, entity.posY + 1.0, entity.posZ);
            break;
         case 1:
            vec3d = createVec3d3(vec3d);
      }

      return vec3d;
   }

   private static int getLilypadColorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return lilyPadColor < 0 ? Blocks.waterlily.colorMultiplier(iBlockAccess, blockPos) : lilyPadColor;
   }

   public static float[] getSheepColors(EnumDyeColor enumDyeColor, float[] fArray) {
      return getDyeColors(enumDyeColor, sheepColors, fArray);
   }

   private static Vec3d readColorVec3(Properties properties, String string) {
      int n = readColor(properties, string);
      if (n < 0) {
         return null;
      } else {
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         return new Vec3d(f, f2, f3);
      }
   }

   public static CustomColormap getSwampGrassColors() {
      return swampGrassColors;
   }

   private static int[] readSpawnEggColors(Properties properties, String string, String string2, String string3) {
      ArrayList arrayList = new ArrayList();
      Set set = properties.keySet();
      int n = 0;

      for (Object object : set) {
         String string4 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            String string5 = StrUtils.removePrefix((String)object, string2);
            int n2 = calculateNumber(string5);
            int n3 = parseColor(string4);
            if (n2 >= 0 && n3 >= 0) {
               while (arrayList.size() <= n2) {
                  arrayList.add(-1);
               }

               arrayList.set(n2, n3);
               n++;
            } else {
               warn("Invalid spawn egg color: " + object + " = " + string4);
            }
         }
      }

      if (n <= 0) {
         return null;
      } else {
         dbg(string3 + " colors: " + n);
         int[] nArray = new int[arrayList.size()];

         for (int i = 0; i < nArray.length; i++) {
            nArray[i] = (Integer)arrayList.get(i);
         }

         return nArray;
      }
   }

   public static int getBossTextColor(int n) {
      return bossTextColor < 0 ? n : bossTextColor;
   }

   private static int calculateNumber(String string) {
      if (string == null) {
         return -1;
      } else {
         int n = EntityList.getIDFromString(string);
         if (n < 0) {
            return -1;
         } else {
            String string2 = EntityList.getStringFromID(n);
            return !Objects.equals(string, string2) ? -1 : n;
         }
      }
   }

   private static int readColor(Properties properties, String string) {
      String string2 = properties.getProperty(string);
      if (string2 == null) {
         return -1;
      } else {
         string2 = string2.trim();
         int n = parseColor(string2);
         if (n < 0) {
            warn("Invalid color: " + string + " = " + string2);
            return n;
         } else {
            dbg(string + " = " + string2);
            return n;
         }
      }
   }

   public static Vec3d createVec3d(IBlockAccess iBlockAccess, double d, double d2, double d3) {
      if (underwaterColors == null) {
         return null;
      } else {
         int n = underwaterColors.getColorSmooth(iBlockAccess, d, d2, d3, 3);
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         return underwaterColorFader.getColor(f, f2, f3);
      }
   }

   public static CustomColormap getCustomColors(String string, int n, int n2) {
      try {
         ResourceLocation resourceLocation = new ResourceLocation(string);
         if (!Config.hasResource(resourceLocation)) {
            return null;
         } else {
            dbg("Colormap " + string);
            Properties properties = new Properties();
            String string2 = StrUtils.replaceSuffix(string, ".png", ".properties");
            ResourceLocation resourceLocation2 = new ResourceLocation(string2);
            if (Config.hasResource(resourceLocation2)) {
               InputStream inputStream = Config.getResourceStream(resourceLocation2);
               properties.load(inputStream);
               inputStream.close();
               dbg("Colormap properties: " + string2);
            } else {
               properties.put("format", paletteFormatDefault);
               properties.put("source", string);
               string2 = string;
            }

            CustomColormap customColormap = new CustomColormap(properties, string2, n, n2, paletteFormatDefault);
            return !customColormap.isValid(string2) ? null : customColormap;
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }

   private static int getSpawnEggColor(ItemMonsterPlacer itemMonsterPlacer, ItemStack itemStack, int n, int n2) {
      int metadata = itemStack.getMetadata();
      int[] nArray = n == 0 ? spawnEggPrimaryColors : spawnEggSecondaryColors;
      if (nArray == null) {
         return n2;
      } else if (metadata >= 0 && metadata < nArray.length) {
         int n4 = nArray[metadata];
         return n4 < 0 ? n2 : n4;
      } else {
         return n2;
      }
   }

   private static int readColor(Properties properties, String[] stringArray) {
      for (int i = 0; i < stringArray.length; i++) {
         String string = stringArray[i];
         int n = readColor(properties, string);
         if (n >= 0) {
            return n;
         }
      }

      return -1;
   }

   public static void update() {
      paletteFormatDefault = "vanilla";
      waterColors = null;
      foliageBirchColors = null;
      foliagePineColors = null;
      swampGrassColors = null;
      swampFoliageColors = null;
      skyColors = null;
      fogColors = null;
      underwaterColors = null;
      redstoneColors = null;
      xpOrbColors = null;
      xpOrbTime = -1;
      durabilityColors = null;
      stemColors = null;
      myceliumParticleColors = null;
      customColormapArray = null;
      particleWaterColor = -1;
      particlePortalColor = -1;
      lilyPadColor = -1;
      expBarTextColor = -1;
      bossTextColor = -1;
      signTextColor = -1;
      vec3d2 = null;
      vec3d3 = null;
      vec3d = null;
      colorsBlockColormaps = null;
      blockColormaps = (CustomColormap[][])null;
      useDefaultGrassFoliageColors = true;
      spawnEggPrimaryColors = null;
      spawnEggSecondaryColors = null;
      wolfCollarColors = (float[][])null;
      sheepColors = (float[][])null;
      textColors = null;
      setMapColors(mapColorsOriginal);
      potionColors = null;
      PotionHelper.run();
      paletteFormatDefault = getValidProperty("mcpatcher/color.properties", "palette.format", CustomColormap.FORMAT_STRINGS, "vanilla");
      String string = "mcpatcher/colormap/";
      String[] stringArray = new String[]{"water.png", "watercolorX.png"};
      waterColors = getCustomColors(string, stringArray, 256, 256);
      updateUseDefaultGrassFoliageColors();
      if (Config.isCustomColors()) {
         String[] stringArray2 = new String[]{"pine.png", "pinecolor.png"};
         foliagePineColors = getCustomColors(string, stringArray2, 256, 256);
         String[] stringArray3 = new String[]{"birch.png", "birchcolor.png"};
         foliageBirchColors = getCustomColors(string, stringArray3, 256, 256);
         String[] stringArray4 = new String[]{"swampgrass.png", "swampgrasscolor.png"};
         swampGrassColors = getCustomColors(string, stringArray4, 256, 256);
         String[] stringArray5 = new String[]{"swampfoliage.png", "swampfoliagecolor.png"};
         swampFoliageColors = getCustomColors(string, stringArray5, 256, 256);
         String[] stringArray6 = new String[]{"sky0.png", "skycolor0.png"};
         skyColors = getCustomColors(string, stringArray6, 256, 256);
         String[] stringArray7 = new String[]{"fog0.png", "fogcolor0.png"};
         fogColors = getCustomColors(string, stringArray7, 256, 256);
         String[] stringArray8 = new String[]{"underwater.png", "underwatercolor.png"};
         underwaterColors = getCustomColors(string, stringArray8, 256, 256);
         String[] stringArray9 = new String[]{"redstone.png", "redstonecolor.png"};
         redstoneColors = getCustomColors(string, stringArray9, 16, 1);
         xpOrbColors = getCustomColors(string + "xporb.png", -1, -1);
         durabilityColors = getCustomColors(string + "durability.png", -1, -1);
         String[] stringArray10 = new String[]{"stem.png", "stemcolor.png"};
         stemColors = getCustomColors(string, stringArray10, 8, 1);
         stemPumpkinColors = getCustomColors(string + "pumpkinstem.png", 8, 1);
         stemMelonColors = getCustomColors(string + "melonstem.png", 8, 1);
         String[] stringArray11 = new String[]{"myceliumparticle.png", "myceliumparticlecolor.png"};
         myceliumParticleColors = getCustomColors(string, stringArray11, -1, -1);
         Pair pair = parseLightMapPacks();
         customColormapArray = (CustomColormap[])pair.getLeft();
         lightmapMinDimensionId = (Integer)pair.getRight();
         readColorProperties("mcpatcher/color.properties");
         blockColormaps = readBlockColormaps(new String[]{string + "custom/", string + "blocks/"}, colorsBlockColormaps, 256, 256);
         updateUseDefaultGrassFoliageColors();
      }
   }

   public static int getDurabilityColor(int n) {
      if (durabilityColors == null) {
         return -1;
      } else {
         int n2 = n * durabilityColors.getLength() / 255;
         return durabilityColors.getColor(n2);
      }
   }

   private static CustomColormap[] readCustomColormaps(Properties properties, String string) {
      ArrayList arrayList = new ArrayList();
      String string2 = "palette.block.";
      HashMap hashMap = new HashMap();

      for (Object object : properties.keySet()) {
         String string3 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            hashMap.put(object, string3);
         }
      }

      String[] stringArray = (String[])hashMap.keySet().toArray(new String[hashMap.size()]);

      for (int i = 0; i < stringArray.length; i++) {
         String string4 = stringArray[i];
         String string5 = properties.getProperty(string4);
         dbg("Block palette: " + string4 + " = " + string5);
         String string6 = string4.substring(string2.length());
         String string7 = TextureUtils.getBasePath(string);
         string6 = TextureUtils.fixResourcePath(string6, string7);
         CustomColormap customColormap = getCustomColors(string6, 256, 256);
         if (customColormap == null) {
            warn("Colormap not found: " + string6);
         } else {
            ConnectedParser connectedParser = new ConnectedParser("CustomColors");
            MatchBlock[] matchBlockArray = connectedParser.parseMatchBlocks(string5);
            if (matchBlockArray != null && matchBlockArray.length > 0) {
               for (int j = 0; j < matchBlockArray.length; j++) {
                  MatchBlock matchBlock = matchBlockArray[j];
                  customColormap.addMatchBlock(matchBlock);
               }

               arrayList.add(customColormap);
            } else {
               warn("Invalid match blocks: " + string5);
            }
         }
      }

      return arrayList.size() <= 0 ? null : (CustomColormap[])arrayList.toArray(new CustomColormap[arrayList.size()]);
   }

   public static int getFluidColor(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, RenderEnv renderEnv) {
      Block block = iBlockState.getBlock();
      Object object = getBlockColormap(iBlockState);
      if (object == null && block.getMaterial() == Material.water) {
         object = COLORIZER_WATER;
      }

      return object == null
         ? block.colorMultiplier(iBlockAccess, blockPos)
         : (
            Config.isSmoothBiomes() && !((CustomColors.IColorizer)object).isColorConstant()
               ? calculateNumber(iBlockAccess, blockPos, (CustomColors.IColorizer)object, renderEnv.getColorizerBlockPosM())
               : ((CustomColors.IColorizer)object).getColor(iBlockAccess, blockPos)
         );
   }

   private static CustomColormap getBlockColormap(IBlockState iBlockState) {
      if (blockColormaps == null) {
         return null;
      } else if (!(iBlockState instanceof BlockStateBase)) {
         return null;
      } else {
         BlockStateBase blockStateBase = (BlockStateBase)iBlockState;
         int blockId = blockStateBase.getBlockId();
         if (blockId >= 0 && blockId < blockColormaps.length) {
            CustomColormap[] customColormapArray = blockColormaps[blockId];
            if (customColormapArray == null) {
               return null;
            } else {
               for (int i = 0; i < customColormapArray.length; i++) {
                  CustomColormap customColormap = customColormapArray[i];
                  if (customColormap.matchesBlock(blockStateBase)) {
                     return customColormap;
                  }
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }

   private static int calculateNumber(IBlockAccess iBlockAccess, BlockPos blockPos, CustomColors.IColorizer iColorizer, BlockPosM blockPosM) {
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      int n4 = blockPos.getX();
      int n5 = blockPos.getY();
      int n6 = blockPos.getZ();
      BlockPosM blockPosM2 = blockPosM;

      for (int i = n4 - 1; i <= n4 + 1; i++) {
         for (int j = n6 - 1; j <= n6 + 1; j++) {
            blockPosM2.setXyz(i, n5, j);
            int n7 = iColorizer.getColor(iBlockAccess, blockPosM2);
            n += n7 >> 16 & 0xFF;
            n2 += n7 >> 8 & 0xFF;
            n3 += n7 & 0xFF;
         }
      }

      int n8 = n / 9;
      int n9 = n2 / 9;
      int n10 = n3 / 9;
      return n8 << 16 | n9 << 8 | n10;
   }

   private static Vec3d createVec3d(Vec3d vec3d) {
      return vec3d3 == null ? vec3d : vec3d3;
   }

   private static void setMapColors(int[] nArray) {
      if (nArray != null) {
         MapColor[] mapColorArray = MapColor.mapColorArray;
         boolean flag = false;

         for (int i = 0; i < mapColorArray.length && i < nArray.length; i++) {
            MapColor mapColor = mapColorArray[i];
            if (mapColor != null) {
               int n = nArray[i];
               if (n >= 0 && mapColor.colorValue != n) {
                  mapColor.colorValue = n;
                  flag = true;
               }
            }
         }

         if (flag) {
            Minecraft.getMinecraft().getTextureManager().reloadBannerTextures();
         }
      }
   }

   private static int[] readMapColors(Properties properties, String string, String string2, String string3) {
      int[] nArray = new int[MapColor.mapColorArray.length];
      Arrays.fill(nArray, -1);
      int n = 0;

      for (Object object : properties.keySet()) {
         String string4 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            String string5 = StrUtils.removePrefix((String)object, string2);
            int n2 = getMapColorIndex(string5);
            int n3 = parseColor(string4);
            if (n2 >= 0 && n2 < nArray.length && n3 >= 0) {
               nArray[n2] = n3;
               n++;
            } else {
               warn("Invalid color: " + object + " = " + string4);
            }
         }
      }

      if (n <= 0) {
         return null;
      } else {
         dbg(string3 + " colors: " + n);
         return nArray;
      }
   }

   public static CustomColormap getFoliagePineColors() {
      return foliagePineColors;
   }

   public static BiomeGenBase getColorBiome(IBlockAccess iBlockAccess, BlockPos blockPos) {
      BiomeGenBase biomeGenBase = iBlockAccess.getBiomeGenForCoords(blockPos);
      if (biomeGenBase == BiomeGenBase.swampland && !Config.isSwampColors()) {
         biomeGenBase = BiomeGenBase.plains;
      }

      return biomeGenBase;
   }

   private static int getPotionId(String string) {
      if (string.equals("potion.water")) {
         return 0;
      } else {
         Potion[] potionArray = Potion.potionTypes;

         for (int i = 0; i < potionArray.length; i++) {
            Potion potion = potionArray[i];
            if (potion != null && potion.getName().equals(string)) {
               return potion.getId();
            }
         }

         return -1;
      }
   }

   private static int getRedstoneLevel(IBlockState iBlockState, int n) {
      Block block = iBlockState.getBlock();
      if (!(block instanceof BlockRedstoneWire)) {
         return n;
      } else {
         Comparable comparable = iBlockState.getValue(BlockRedstoneWire.POWER);
         if (!(comparable instanceof Integer)) {
            return n;
         } else {
            Integer integer = (Integer)comparable;
            return integer;
         }
      }
   }

   public static CustomColormap getWaterColors() {
      return waterColors;
   }

   private static Pair<CustomColormap[], Integer> parseLightMapPacks() {
      String string = "mcpatcher/lightmap/world";
      String string2 = ".png";
      String[] stringArray = ResUtils.collectFiles(string, string2);
      HashMap hashMap = new HashMap();

      for (int i = 0; i < stringArray.length; i++) {
         String string3 = stringArray[i];
         String string4 = StrUtils.removePrefixSuffix(string3, string, string2);
         int n = Config.parseInt(string4, Integer.MIN_VALUE);
         if (n == Integer.MIN_VALUE) {
            warn("Invalid dimension ID: " + string4 + ", path: " + string3);
         } else {
            hashMap.put(n, string3);
         }
      }

      Set set = hashMap.keySet();
      Integer[] integerArray = (Integer[])set.toArray(new Integer[set.size()]);
      Arrays.sort(integerArray);
      if (integerArray.length <= 0) {
         return new ImmutablePair<>(null, 0);
      } else {
         int n2 = integerArray[0];
         int n3 = integerArray[integerArray.length - 1];
         int n4 = n3 - n2 + 1;
         CustomColormap[] customColormapArray = new CustomColormap[n4];

         for (int j = 0; j < integerArray.length; j++) {
            Integer integer = integerArray[j];
            String string5 = (String)hashMap.get(integer);
            CustomColormap customColormap = getCustomColors(string5, -1, -1);
            if (customColormap != null) {
               if (customColormap.getWidth() < 16) {
                  warn("Invalid lightmap width: " + customColormap.getWidth() + ", path: " + string5);
               } else {
                  int n5 = integer - n2;
                  customColormapArray[n5] = customColormap;
               }
            }
         }

         return new ImmutablePair<>(customColormapArray, n2);
      }
   }

   private static float[][] readDyeColors(Properties properties, String string, String string2, String string3) {
      EnumDyeColor[] enumDyeColorArray = EnumDyeColor.values();
      HashMap hashMap = new HashMap();

      for (int i = 0; i < enumDyeColorArray.length; i++) {
         EnumDyeColor enumDyeColor = enumDyeColorArray[i];
         hashMap.put(enumDyeColor.getName(), enumDyeColor);
      }

      float[][] fArrayArray = new float[enumDyeColorArray.length][];
      int n = 0;

      for (Object object : properties.keySet()) {
         String string4 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            String string5 = StrUtils.removePrefix((String)object, string2);
            if (string5.equals("lightBlue")) {
               string5 = "light_blue";
            }

            EnumDyeColor enumDyeColor2 = (EnumDyeColor)hashMap.get(string5);
            int n2 = parseColor(string4);
            if (enumDyeColor2 != null && n2 >= 0) {
               float[] fArray = new float[]{(n2 >> 16 & 0xFF) / 255.0F, (n2 >> 8 & 0xFF) / 255.0F, (n2 & 0xFF) / 255.0F};
               fArrayArray[enumDyeColor2.ordinal()] = fArray;
               n++;
            } else {
               warn("Invalid color: " + object + " = " + string4);
            }
         }
      }

      if (n <= 0) {
         return (float[][])null;
      } else {
         dbg(string3 + " colors: " + n);
         return fArrayArray;
      }
   }

   private static String getValidProperty(String string, String string2, String[] stringArray, String string3) {
      try {
         ResourceLocation resourceLocation = new ResourceLocation(string);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            return string3;
         } else {
            Properties properties = new Properties();
            properties.load(inputStream);
            inputStream.close();
            String string4 = properties.getProperty(string2);
            if (string4 == null) {
               return string3;
            } else {
               List list = Arrays.asList(stringArray);
               if (!list.contains(string4)) {
                  warn("Invalid value: " + string2 + "=" + string4);
                  warn("Expected values: " + Config.arrayToString(stringArray));
                  return string3;
               } else {
                  dbg("" + string2 + "=" + string4);
                  return string4;
               }
            }
         }
      } catch (FileNotFoundException fileNotFoundException) {
         return string3;
      } catch (IOException ioException) {
         ioException.printStackTrace();
         return string3;
      }
   }

   public static int getColorFromItemStack(ItemStack itemStack, int n, int n2) {
      if (itemStack == null) {
         return n2;
      } else {
         Item item = itemStack.getItem();
         return item == null ? n2 : (item instanceof ItemMonsterPlacer ? getSpawnEggColor((ItemMonsterPlacer)item, itemStack, n, n2) : n2);
      }
   }

   private static int[] readPotionColors(Properties properties, String string, String string2, String string3) {
      int[] nArray = new int[Potion.potionTypes.length];
      Arrays.fill(nArray, -1);
      int n = 0;

      for (Object object : properties.keySet()) {
         String string4 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            int n2 = getPotionId((String)object);
            int n3 = parseColor(string4);
            if (n2 >= 0 && n2 < nArray.length && n3 >= 0) {
               nArray[n2] = n3;
               n++;
            } else {
               warn("Invalid color: " + object + " = " + string4);
            }
         }
      }

      if (n <= 0) {
         return null;
      } else {
         dbg(string3 + " colors: " + n);
         return nArray;
      }
   }

   private static int[] readTextColors(Properties properties, String string, String string2, String string3) {
      int[] nArray = new int[32];
      Arrays.fill(nArray, -1);
      int n = 0;

      for (Object object : properties.keySet()) {
         String string4 = properties.getProperty((String)object);
         if (((String)object).startsWith(string2)) {
            String string5 = StrUtils.removePrefix((String)object, string2);
            int n2 = Config.parseInt(string5, -1);
            int n3 = parseColor(string4);
            if (n2 >= 0 && n2 < nArray.length && n3 >= 0) {
               nArray[n2] = n3;
               n++;
            } else {
               warn("Invalid color: " + object + " = " + string4);
            }
         }
      }

      if (n <= 0) {
         return null;
      } else {
         dbg(string3 + " colors: " + n);
         return nArray;
      }
   }

   public static int getXpOrbColor(float f) {
      if (xpOrbColors == null) {
         return -1;
      } else {
         int n = (int)Math.round((MathHelper.sin(f) + 1.0F) * (xpOrbColors.getLength() - 1) / 2.0);
         return xpOrbColors.getColor(n);
      }
   }

   public static void updateMyceliumFX(EntityFX entityFX) {
      if (myceliumParticleColors != null) {
         int colorRandom = myceliumParticleColors.getColorRandom();
         int n = colorRandom >> 16 & 0xFF;
         int n3 = colorRandom >> 8 & 0xFF;
         int n4 = colorRandom & 0xFF;
         float f = n / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         entityFX.setRBGColorF(f, f2, f3);
      }
   }

   private static void dbg(String string) {
      Config.handleText("CustomColors: " + string);
   }

   public static float[] getWolfCollarColors(EnumDyeColor enumDyeColor, float[] fArray) {
      return getDyeColors(enumDyeColor, wolfCollarColors, fArray);
   }

   private static void addToList(CustomColormap customColormap, List list, int n) {
      while (n >= list.size()) {
         list.add(null);
      }

      List list2 = (List)list.get(n);
      if (list2 == null) {
         list2 = new ArrayList();
         list.set(n, list2);
      }

      list2.add(customColormap);
   }

   public static CustomColormap getFoliageBirchColors() {
      return foliageBirchColors;
   }

   private static Vec3d createVec3d(Vec3d vec3d, IBlockAccess iBlockAccess, double d, double d2, double d3) {
      if (fogColors == null) {
         return vec3d;
      } else {
         int n = fogColors.getColorSmooth(iBlockAccess, d, d2, d3, 3);
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         float f4 = (float)vec3d.doubleValue / 0.753F;
         float f5 = (float)vec3d.doubleValue3 / 0.8471F;
         float f6 = (float)vec3d.doubleValue2;
         f *= f4;
         f2 *= f5;
         f3 *= f6;
         return fogColorFader.getColor(f, f2, f3);
      }
   }

   private static int getTextureHeight(String string, int n) {
      try {
         InputStream inputStream = Config.getResourceStream(new ResourceLocation(string));
         if (inputStream == null) {
            return n;
         } else {
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            inputStream.close();
            return bufferedImage == null ? n : bufferedImage.getHeight();
         }
      } catch (IOException ioException) {
         return n;
      }
   }

   public static void updateUseDefaultGrassFoliageColors() {
      useDefaultGrassFoliageColors = foliageBirchColors == null
         && foliagePineColors == null
         && swampGrassColors == null
         && swampFoliageColors == null
         && Config.isSwampColors()
         && Config.isSmoothBiomes();
   }

   public static CustomColormap getSwampFoliageColors() {
      return swampFoliageColors;
   }

   private static void addToBlockList(CustomColormap customColormap, List list) {
      int[] matchBlockIds = customColormap.getMatchBlockIds();
      if (matchBlockIds != null && matchBlockIds.length > 0) {
         for (int i = 0; i < matchBlockIds.length; i++) {
            int n = matchBlockIds[i];
            if (n < 0) {
               warn("Invalid block ID: " + n);
            } else {
               addToList(customColormap, list, n);
            }
         }
      } else {
         warn("No match blocks: " + Config.arrayToString(matchBlockIds));
      }
   }

   private static CustomColormap[][] blockListToArray(List list) {
      CustomColormap[][] customColormapArrayArray = new CustomColormap[list.size()][];

      for (int i = 0; i < list.size(); i++) {
         List list2 = (List)list.get(i);
         if (list2 != null) {
            CustomColormap[] customColormapArray = (CustomColormap[])list2.toArray(new CustomColormap[list2.size()]);
            customColormapArrayArray[i] = customColormapArray;
         }
      }

      return customColormapArrayArray;
   }

   private static int getStemColorMultiplier(Block block, IBlockAccess iBlockAccess, BlockPos blockPos, RenderEnv renderEnv) {
      CustomColormap customColormap = stemColors;
      if (block == Blocks.pumpkin_stem && stemPumpkinColors != null) {
         customColormap = stemPumpkinColors;
      }

      if (block == Blocks.melon_stem && stemMelonColors != null) {
         customColormap = stemMelonColors;
      }

      if (customColormap == null) {
         return -1;
      } else {
         int metadata = renderEnv.getMetadata();
         return customColormap.getColor(metadata);
      }
   }

   public static int getExpBarTextColor(int n) {
      return expBarTextColor < 0 ? n : expBarTextColor;
   }

   private static Vec3d createVec3d3(Vec3d vec3d4) {
      return vec3d == null ? vec3d4 : vec3d;
   }

   public static float getXpOrbTimer(float f) {
      if (xpOrbTime <= 0) {
         return f;
      } else {
         float f2 = 628.0F / xpOrbTime;
         return f * f2;
      }
   }

   private static int getRedstoneColor(IBlockState iBlockState) {
      if (redstoneColors == null) {
         return -1;
      } else {
         int n = getRedstoneLevel(iBlockState, 15);
         return redstoneColors.getColor(n);
      }
   }

   private static int parseColor(String string) {
      if (string == null) {
         return -1;
      } else {
         string = string.trim();

         try {
            return Integer.parseInt(string, 16) & 16777215;
         } catch (NumberFormatException numberFormatException) {
            return -1;
         }
      }
   }

   private static float[] getDyeColors(EnumDyeColor enumDyeColor, float[][] fArrayArray, float[] fArray) {
      if (fArrayArray == null) {
         return fArray;
      } else if (enumDyeColor == null) {
         return fArray;
      } else {
         float[] fArray2 = fArrayArray[enumDyeColor.ordinal()];
         return fArray2 == null ? fArray : fArray2;
      }
   }

   private static CustomColormap getCustomColors(String string, String[] stringArray, int n, int n2) {
      for (int i = 0; i < stringArray.length; i++) {
         String string2 = stringArray[i];
         string2 = string + string2;
         CustomColormap customColormap = getCustomColors(string2, n, n2);
         if (customColormap != null) {
            return customColormap;
         }
      }

      return null;
   }

   private static void warn(String string) {
      Config.warn("CustomColors: " + string);
   }

   private static void handleAmountArray(float[][] fArrayArray, float f, int n, int n2, float[][] fArrayArray2) {
      int n3 = (int)Math.floor(f);
      int n4 = (int)Math.ceil(f);
      if (n3 == n4) {
         for (int i = 0; i < 16; i++) {
            float[] fArray = fArrayArray[n + i * n2 + n3];
            float[] fArray2 = fArrayArray2[i];

            for (int j = 0; j < 3; j++) {
               fArray2[j] = fArray[j];
            }
         }
      } else {
         float f2 = 1.0F - (f - n3);
         float f3 = 1.0F - (n4 - f);

         for (int k = 0; k < 16; k++) {
            float[] fArray3 = fArrayArray[n + k * n2 + n3];
            float[] fArray4 = fArrayArray[n + k * n2 + n4];
            float[] fArray5 = fArrayArray2[k];

            for (int l = 0; l < 3; l++) {
               fArray5[l] = fArray3[l] * f2 + fArray4[l] * f3;
            }
         }
      }
   }

   private static void readColorProperties(String string) {
      try {
         ResourceLocation resourceLocation = new ResourceLocation(string);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            return;
         }

         dbg("Loading " + string);
         Properties properties = new Properties();
         properties.load(inputStream);
         inputStream.close();
         particleWaterColor = readColor(properties, new String[]{"particle.water", "drop.water"});
         particlePortalColor = readColor(properties, "particle.portal");
         lilyPadColor = readColor(properties, "lilypad");
         expBarTextColor = readColor(properties, "text.xpbar");
         bossTextColor = readColor(properties, "text.boss");
         signTextColor = readColor(properties, "text.sign");
         vec3d2 = readColorVec3(properties, "fog.nether");
         vec3d3 = readColorVec3(properties, "fog.end");
         vec3d = readColorVec3(properties, "sky.end");
         colorsBlockColormaps = readCustomColormaps(properties, string);
         spawnEggPrimaryColors = readSpawnEggColors(properties, string, "egg.shell.", "Spawn egg shell");
         spawnEggSecondaryColors = readSpawnEggColors(properties, string, "egg.spots.", "Spawn egg spot");
         wolfCollarColors = readDyeColors(properties, string, "collar.", "Wolf collar");
         sheepColors = readDyeColors(properties, string, "sheep.", "Sheep");
         textColors = readTextColors(properties, string, "text.code.", "Text");
         int[] nArray = readMapColors(properties, string, "map.", "Map");
         if (nArray != null) {
            if (mapColorsOriginal == null) {
               mapColorsOriginal = getMapColors();
            }

            setMapColors(nArray);
         }

         potionColors = readPotionColors(properties, string, "potion.", "Potion");
         xpOrbTime = Config.parseInt(properties.getProperty("xporb.time"), -1);
      } catch (FileNotFoundException fileNotFoundException) {
         return;
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public static int getSignTextColor(int n) {
      return signTextColor < 0 ? n : signTextColor;
   }

   public static int calculateNumber(BakedQuad bakedQuad, Block block, IBlockAccess iBlockAccess, BlockPos blockPos, RenderEnv renderEnv) {
      if (blockColormaps != null) {
         IBlockState blockState = renderEnv.getBlockState();
         if (!bakedQuad.hasTintIndex()) {
            if (block == Blocks.grass) {
               blockState = BLOCK_STATE_DIRT;
            }

            if (block == Blocks.redstone_wire) {
               return -1;
            }
         }

         if (block == Blocks.double_plant && renderEnv.getMetadata() >= 8) {
            blockPos = blockPos.down();
            blockState = iBlockAccess.getBlockState(blockPos);
         }

         CustomColormap customColormap = getBlockColormap(blockState);
         if (customColormap != null) {
            if (Config.isSmoothBiomes() && !customColormap.isColorConstant()) {
               return calculateNumber(iBlockAccess, blockPos, customColormap, renderEnv.getColorizerBlockPosM());
            }

            return customColormap.getColor(iBlockAccess, blockPos);
         }
      }

      if (!bakedQuad.hasTintIndex()) {
         return -1;
      } else if (block == Blocks.waterlily) {
         return getLilypadColorMultiplier(iBlockAccess, blockPos);
      } else if (block == Blocks.redstone_wire) {
         return getRedstoneColor(renderEnv.getBlockState());
      } else if (block instanceof BlockStem) {
         return getStemColorMultiplier(block, iBlockAccess, blockPos, renderEnv);
      } else if (useDefaultGrassFoliageColors) {
         return -1;
      } else {
         int metadata = renderEnv.getMetadata();
         CustomColors.IColorizer iColorizer;
         if (block == Blocks.grass || block == Blocks.tallgrass || block == Blocks.double_plant) {
            iColorizer = COLORIZER_GRASS;
         } else if (block == Blocks.double_plant) {
            iColorizer = COLORIZER_GRASS;
            if (metadata >= 8) {
               blockPos = blockPos.down();
            }
         } else if (block == Blocks.leaves) {
            switch (metadata & 3) {
               case 0:
                  iColorizer = COLORIZER_FOLIAGE;
                  break;
               case 1:
                  iColorizer = COLORIZER_FOLIAGE_PINE;
                  break;
               case 2:
                  iColorizer = COLORIZER_FOLIAGE_BIRCH;
                  break;
               default:
                  iColorizer = COLORIZER_FOLIAGE;
            }
         } else if (block == Blocks.leaves2) {
            iColorizer = COLORIZER_FOLIAGE;
         } else {
            if (block != Blocks.vine) {
               return -1;
            }

            iColorizer = COLORIZER_FOLIAGE;
         }

         return Config.isSmoothBiomes() && !iColorizer.isColorConstant()
            ? calculateNumber(iBlockAccess, blockPos, iColorizer, renderEnv.getColorizerBlockPosM())
            : iColorizer.getColor(iBlockAccess, blockPos);
      }
   }

   private static int getMapColorIndex(String string) {
      return string == null
         ? -1
         : (
            string.equals("air")
               ? MapColor.airColor.colorIndex
               : (
                  string.equals("grass")
                     ? MapColor.grassColor.colorIndex
                     : (
                        string.equals("sand")
                           ? MapColor.sandColor.colorIndex
                           : (
                              string.equals("cloth")
                                 ? MapColor.clothColor.colorIndex
                                 : (
                                    string.equals("tnt")
                                       ? MapColor.tntColor.colorIndex
                                       : (
                                          string.equals("ice")
                                             ? MapColor.iceColor.colorIndex
                                             : (
                                                string.equals("iron")
                                                   ? MapColor.ironColor.colorIndex
                                                   : (
                                                      string.equals("foliage")
                                                         ? MapColor.foliageColor.colorIndex
                                                         : (
                                                            string.equals("clay")
                                                               ? MapColor.clayColor.colorIndex
                                                               : (
                                                                  string.equals("dirt")
                                                                     ? MapColor.dirtColor.colorIndex
                                                                     : (
                                                                        string.equals("stone")
                                                                           ? MapColor.stoneColor.colorIndex
                                                                           : (
                                                                              string.equals("water")
                                                                                 ? MapColor.waterColor.colorIndex
                                                                                 : (
                                                                                    string.equals("wood")
                                                                                       ? MapColor.woodColor.colorIndex
                                                                                       : (
                                                                                          string.equals("quartz")
                                                                                             ? MapColor.quartzColor.colorIndex
                                                                                             : (
                                                                                                string.equals("gold")
                                                                                                   ? MapColor.goldColor.colorIndex
                                                                                                   : (
                                                                                                      string.equals("diamond")
                                                                                                         ? MapColor.diamondColor.colorIndex
                                                                                                         : (
                                                                                                            string.equals("lapis")
                                                                                                               ? MapColor.lapisColor.colorIndex
                                                                                                               : (
                                                                                                                  string.equals("emerald")
                                                                                                                     ? MapColor.emeraldColor.colorIndex
                                                                                                                     : (
                                                                                                                        string.equals("podzol")
                                                                                                                           ? MapColor.obsidianColor.colorIndex
                                                                                                                           : (
                                                                                                                              string.equals("netherrack")
                                                                                                                                 ? MapColor.netherrackColor.colorIndex
                                                                                                                                 : (
                                                                                                                                    string.equals("snow")
                                                                                                                                          || string.equals(
                                                                                                                                             "white"
                                                                                                                                          )
                                                                                                                                       ? MapColor.snowColor.colorIndex
                                                                                                                                       : (
                                                                                                                                          string.equals("adobe")
                                                                                                                                                || string.equals(
                                                                                                                                                   "orange"
                                                                                                                                                )
                                                                                                                                             ? MapColor.adobeColor
                                                                                                                                                .colorIndex
                                                                                                                                             : (
                                                                                                                                                string.equals(
                                                                                                                                                      "magenta"
                                                                                                                                                   )
                                                                                                                                                   ? MapColor.magentaColor
                                                                                                                                                      .colorIndex
                                                                                                                                                   : (
                                                                                                                                                      !string.equals(
                                                                                                                                                               "light_blue"
                                                                                                                                                            )
                                                                                                                                                            && !string.equals(
                                                                                                                                                               "lightBlue"
                                                                                                                                                            )
                                                                                                                                                         ? (
                                                                                                                                                            string.equals(
                                                                                                                                                                  "yellow"
                                                                                                                                                               )
                                                                                                                                                               ? MapColor.yellowColor
                                                                                                                                                                  .colorIndex
                                                                                                                                                               : (
                                                                                                                                                                  string.equals(
                                                                                                                                                                        "lime"
                                                                                                                                                                     )
                                                                                                                                                                     ? MapColor.limeColor
                                                                                                                                                                        .colorIndex
                                                                                                                                                                     : (
                                                                                                                                                                        string.equals(
                                                                                                                                                                              "pink"
                                                                                                                                                                           )
                                                                                                                                                                           ? MapColor.pinkColor
                                                                                                                                                                              .colorIndex
                                                                                                                                                                           : (
                                                                                                                                                                              string.equals(
                                                                                                                                                                                    "gray"
                                                                                                                                                                                 )
                                                                                                                                                                                 ? MapColor.grayColor
                                                                                                                                                                                    .colorIndex
                                                                                                                                                                                 : (
                                                                                                                                                                                    string.equals(
                                                                                                                                                                                          "silver"
                                                                                                                                                                                       )
                                                                                                                                                                                       ? MapColor.silverColor
                                                                                                                                                                                          .colorIndex
                                                                                                                                                                                       : (
                                                                                                                                                                                          string.equals(
                                                                                                                                                                                                "cyan"
                                                                                                                                                                                             )
                                                                                                                                                                                             ? MapColor.cyanColor
                                                                                                                                                                                                .colorIndex
                                                                                                                                                                                             : (
                                                                                                                                                                                                string.equals(
                                                                                                                                                                                                      "purple"
                                                                                                                                                                                                   )
                                                                                                                                                                                                   ? MapColor.purpleColor
                                                                                                                                                                                                      .colorIndex
                                                                                                                                                                                                   : (
                                                                                                                                                                                                      string.equals(
                                                                                                                                                                                                            "blue"
                                                                                                                                                                                                         )
                                                                                                                                                                                                         ? MapColor.blueColor
                                                                                                                                                                                                            .colorIndex
                                                                                                                                                                                                         : (
                                                                                                                                                                                                            string.equals(
                                                                                                                                                                                                                  "brown"
                                                                                                                                                                                                               )
                                                                                                                                                                                                               ? MapColor.brownColor
                                                                                                                                                                                                                  .colorIndex
                                                                                                                                                                                                               : (
                                                                                                                                                                                                                  string.equals(
                                                                                                                                                                                                                        "green"
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     ? MapColor.greenColor
                                                                                                                                                                                                                        .colorIndex
                                                                                                                                                                                                                     : (
                                                                                                                                                                                                                        string.equals(
                                                                                                                                                                                                                              "red"
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                           ? MapColor.redColor
                                                                                                                                                                                                                              .colorIndex
                                                                                                                                                                                                                           : (
                                                                                                                                                                                                                              string.equals(
                                                                                                                                                                                                                                    "black"
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                 ? MapColor.blackColor
                                                                                                                                                                                                                                    .colorIndex
                                                                                                                                                                                                                                 : -1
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
                                                                                                                                                         : MapColor.lightBlueColor
                                                                                                                                                            .colorIndex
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
                     )
               )
         );
   }

   public static int getPotionColor(int n, int n2) {
      if (potionColors == null) {
         return n2;
      } else if (n >= 0 && n < potionColors.length) {
         int n3 = potionColors[n];
         return n3 < 0 ? n2 : n3;
      } else {
         return n2;
      }
   }

   public static int getTextColor(int n, int n2) {
      if (textColors == null) {
         return n2;
      } else if (n >= 0 && n < textColors.length) {
         int n3 = textColors[n];
         return n3 < 0 ? n2 : n3;
      } else {
         return n2;
      }
   }

   public static void updatePortalFX(EntityFX entityFX) {
      if (particlePortalColor >= 0) {
         int n = particlePortalColor;
         int n2 = n >> 16 & 0xFF;
         int n3 = n >> 8 & 0xFF;
         int n4 = n & 0xFF;
         float f = n2 / 255.0F;
         float f2 = n3 / 255.0F;
         float f3 = n4 / 255.0F;
         entityFX.setRBGColorF(f, f2, f3);
      }
   }

   public interface IColorizer {
      int getColor(IBlockAccess iBlockAccess, BlockPos blockPos);

      boolean isColorConstant();
   }
}
