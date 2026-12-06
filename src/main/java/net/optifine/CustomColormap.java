package net.optifine;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.config.ConnectedParser;
import net.optifine.config.MatchBlock;
import net.optifine.config.Matches;
import net.optifine.util.TextureUtils;

public class CustomColormap implements CustomColors.IColorizer {
   public static final String[] FORMAT_STRINGS = new String[]{"vanilla", "grid", "fixed"};
   private static final int FORMAT_VANILLA = 0;
   private int height;
   public String basePath;
   private int color;
   private static final int FORMAT_GRID = 1;
   private int[] colors;
   private int width;
   private String source;
   public String name = null;
   private int yOffset;
   private int format;
   private float[][] colorsRgb;
   private int yVariance;
   private static final int FORMAT_UNKNOWN = -1;
   private MatchBlock[] matchBlocks;
   private static final int FORMAT_FIXED = 2;

   public int getHeight() {
      return this.height;
   }

   public int getColorRandom() {
      if (this.format == 2) {
         return this.color;
      } else {
         int n = CustomColors.random.nextInt(this.colors.length);
         return this.colors[n];
      }
   }

   public int getLength() {
      return this.format == 2 ? 1 : this.colors.length;
   }

   private static void warn(String string) {
      Config.warn("CustomColors: " + string);
   }

   @Override
   public boolean isColorConstant() {
      return this.format == 2;
   }

   public void addMatchBlock(int n, int n2) {
      MatchBlock matchBlock = this.getMatchBlock(n);
      if (matchBlock != null) {
         if (n2 >= 0) {
            matchBlock.addMetadata(n2);
         }
      } else {
         this.addMatchBlock(new MatchBlock(n, n2));
      }
   }

   private static String fixTextureName(String string, String string2) {
      string = TextureUtils.fixResourcePath(string, string2);
      if (!string.startsWith(string2) && !string.startsWith("textures/") && !string.startsWith("mcpatcher/")) {
         string = string2 + "/" + string;
      }

      if (string.endsWith(".png")) {
         string = string.substring(0, string.length() - 4);
      }

      String string3 = "textures/blocks/";
      if (string.startsWith(string3)) {
         string = string.substring(string3.length());
      }

      if (string.startsWith("/")) {
         string = string.substring(1);
      }

      return string;
   }

   public int getColorSmooth(IBlockAccess iBlockAccess, double d, double d2, double d3, int n) {
      if (this.format == 2) {
         return this.color;
      } else {
         int n2 = MathHelper.floor_double(d);
         int n3 = MathHelper.floor_double(d2);
         int n4 = MathHelper.floor_double(d3);
         int n5 = 0;
         int n6 = 0;
         int n7 = 0;
         int n8 = 0;
         BlockPosM blockPosM = new BlockPosM(0, 0, 0);

         for (int i = n2 - n; i <= n2 + n; i++) {
            for (int j = n4 - n; j <= n4 + n; j++) {
               blockPosM.setXyz(i, n3, j);
               int n9 = this.getColor(iBlockAccess, blockPosM);
               n5 += n9 >> 16 & 0xFF;
               n6 += n9 >> 8 & 0xFF;
               n7 += n9 & 0xFF;
               n8++;
            }
         }

         int n10 = n5 / n8;
         int n11 = n6 / n8;
         int n12 = n7 / n8;
         return n10 << 16 | n11 << 8 | n12;
      }
   }

   private MatchBlock getMatchBlock(int n) {
      if (this.matchBlocks == null) {
         return null;
      } else {
         for (int i = 0; i < this.matchBlocks.length; i++) {
            MatchBlock matchBlock = this.matchBlocks[i];
            if (matchBlock.getBlockId() == n) {
               return matchBlock;
            }
         }

         return null;
      }
   }

   public int getColor(int n, int n2) {
      n = Config.limit(n, 0, this.width - 1);
      n2 = Config.limit(n2, 0, this.height - 1);
      return this.colors[n2 * this.width + n] & 16777215;
   }

   public int getColor(int n) {
      n = Config.limit(n, 0, this.colors.length - 1);
      return this.colors[n] & 16777215;
   }

   public int[] getMatchBlockIds() {
      if (this.matchBlocks == null) {
         return null;
      } else {
         HashSet hashSet = new HashSet();

         for (int i = 0; i < this.matchBlocks.length; i++) {
            MatchBlock matchBlock = this.matchBlocks[i];
            if (matchBlock.getBlockId() >= 0) {
               hashSet.add(matchBlock.getBlockId());
            }
         }

         Integer[] integerArray = (Integer[])hashSet.toArray(new Integer[hashSet.size()]);
         int[] nArray = new int[integerArray.length];

         for (int j = 0; j < integerArray.length; j++) {
            nArray[j] = integerArray[j];
         }

         return nArray;
      }
   }

   private static void dbg(String string) {
      Config.handleText("CustomColors: " + string);
   }

   private int getColorGrid(BiomeGenBase biomeGenBase, BlockPos blockPos) {
      int n = biomeGenBase.biomeID;
      int n2 = blockPos.getY() - this.yOffset;
      if (this.yVariance > 0) {
         int n3 = blockPos.getX() << 16 + blockPos.getZ();
         int n4 = Config.intHash(n3);
         int n5 = this.yVariance * 2 + 1;
         int n6 = (n4 & 0xFF) % n5 - this.yVariance;
         n2 += n6;
      }

      return this.getColor(n, n2);
   }

   public boolean matchesBlock(BlockStateBase blockStateBase) {
      return Matches.block(blockStateBase, this.matchBlocks);
   }

   public String toString() {
      return "" + this.basePath + "/" + this.name + ", blocks: " + Config.arrayToString(this.matchBlocks) + ", source: " + this.source;
   }

   private int getColorVanilla(BiomeGenBase biomeGenBase, BlockPos blockPos) {
      double d = MathHelper.clamp_float(biomeGenBase.getFloatTemperature(blockPos), 0.0F, 1.0F);
      double d2 = MathHelper.clamp_float(biomeGenBase.getFloatRainfall(), 0.0F, 1.0F);
      d2 *= d;
      int n = (int)((1.0 - d) * (this.width - 1));
      int n2 = (int)((1.0 - d2) * (this.height - 1));
      return this.getColor(n, n2);
   }

   public boolean isValidMatchBlocks(String string) {
      if (this.matchBlocks == null) {
         this.matchBlocks = this.detectMatchBlocks();
         if (this.matchBlocks == null) {
            warn("Match blocks not defined: " + string);
            return false;
         }
      }

      return true;
   }

   public float[][] getColorsRgb() {
      if (this.colorsRgb == null) {
         this.colorsRgb = toRgb(this.colors);
      }

      return this.colorsRgb;
   }

   public void addMatchBlock(MatchBlock matchBlock) {
      if (this.matchBlocks == null) {
         this.matchBlocks = new MatchBlock[0];
      }

      this.matchBlocks = (MatchBlock[])Config.addObjectToArray(this.matchBlocks, matchBlock);
   }

   public int getWidth() {
      return this.width;
   }

   private int parseFormat(String string) {
      if (string == null) {
         return 0;
      } else if (string.equals("vanilla")) {
         return 0;
      } else if (string.equals("grid")) {
         return 1;
      } else if (string.equals("fixed")) {
         return 2;
      } else {
         warn("Unknown format: " + string);
         return -1;
      }
   }

   private static float[][] toRgb(int[] nArray) {
      float[][] fArrayArray = new float[nArray.length][3];

      for (int i = 0; i < nArray.length; i++) {
         int n = nArray[i];
         float f = (n >> 16 & 0xFF) / 255.0F;
         float f2 = (n >> 8 & 0xFF) / 255.0F;
         float f3 = (n & 0xFF) / 255.0F;
         float[] fArray = fArrayArray[i];
         fArray[0] = f;
         fArray[1] = f2;
         fArray[2] = f3;
      }

      return fArrayArray;
   }

   public boolean isValid(String string) {
      if (this.format != 0 && this.format != 1) {
         if (this.format != 2) {
            return false;
         }

         if (this.color < 0) {
            this.color = 16777215;
         }
      } else {
         if (this.source == null) {
            warn("Source not defined: " + string);
            return false;
         }

         this.readColors();
         if (this.colors == null) {
            return false;
         }

         if (this.color < 0) {
            if (this.format == 0) {
               this.color = this.getColor(127, 127);
            }

            if (this.format == 1) {
               this.color = this.getColorGrid(BiomeGenBase.plains, new BlockPos(0, 64, 0));
            }
         }
      }

      return true;
   }

   public CustomColormap(Properties properties, String string, int width, int height, String string2) {
      this.basePath = null;
      this.format = -1;
      this.matchBlocks = null;
      this.source = null;
      this.color = -1;
      this.yVariance = 0;
      this.yOffset = 0;
      this.width = 0;
      this.height = 0;
      this.colors = null;
      this.colorsRgb = (float[][])null;
      ConnectedParser connectedParser = new ConnectedParser("Colormap");
      this.name = connectedParser.parseName(string);
      this.basePath = connectedParser.parseBasePath(string);
      this.format = this.parseFormat(properties.getProperty("format", string2));
      this.matchBlocks = connectedParser.parseMatchBlocks(properties.getProperty("blocks"));
      this.source = parseTexture(properties.getProperty("source"), string, this.basePath);
      this.color = ConnectedParser.parseColor(properties.getProperty("color"), -1);
      this.yVariance = connectedParser.parseInt(properties.getProperty("yVariance"), 0);
      this.yOffset = connectedParser.parseInt(properties.getProperty("yOffset"), 0);
      this.width = width;
      this.height = height;
   }

   public int getColor(BiomeGenBase biomeGenBase, BlockPos blockPos) {
      return this.format == 0 ? this.getColorVanilla(biomeGenBase, blockPos) : (this.format == 1 ? this.getColorGrid(biomeGenBase, blockPos) : this.color);
   }

   private MatchBlock[] detectMatchBlocks() {
      Block block = Block.getBlockFromName(this.name);
      if (block != null) {
         return new MatchBlock[]{new MatchBlock(Block.getIdFromBlock(block))};
      } else {
         Pattern pattern = Pattern.compile("^block([0-9]+).*$");
         Matcher matcher = pattern.matcher(this.name);
         if (matcher.matches()) {
            String string = matcher.group(1);
            int n = Config.parseInt(string, -1);
            if (n >= 0) {
               return new MatchBlock[]{new MatchBlock(n)};
            }
         }

         ConnectedParser connectedParser = new ConnectedParser("Colormap");
         MatchBlock[] matchBlockArray = connectedParser.parseMatchBlock(this.name);
         return matchBlockArray != null ? matchBlockArray : null;
      }
   }

   private static String parseTexture(String string, String string2, String string3) {
      if (string != null) {
         String string4 = ".png";
         if (string.endsWith(string4)) {
            string = string.substring(0, string.length() - string4.length());
         }

         return fixTextureName(string, string3);
      } else {
         String string5 = string2;
         int n = string2.lastIndexOf(47);
         if (n >= 0) {
            string5 = string2.substring(n + 1);
         }

         int n2 = string5.lastIndexOf(46);
         if (n2 >= 0) {
            string5 = string5.substring(0, n2);
         }

         return fixTextureName(string5, string3);
      }
   }

   private void readColors() {
      try {
         this.colors = null;
         if (this.source == null) {
            return;
         }

         String string = this.source + ".png";
         ResourceLocation resourceLocation = new ResourceLocation(string);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            return;
         }

         BufferedImage bufferedImage = TextureUtil.readBufferedImage(inputStream);
         if (bufferedImage == null) {
            return;
         }

         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         boolean flag = this.width < 0 || this.width == width;
         boolean flag2 = this.height < 0 || this.height == height;
         if (!flag || !flag2) {
            dbg("Non-standard palette size: " + width + "x" + height + ", should be: " + this.width + "x" + this.height + ", path: " + string);
         }

         this.width = width;
         this.height = height;
         if (this.width <= 0 || this.height <= 0) {
            warn("Invalid palette size: " + width + "x" + height + ", path: " + string);
            return;
         }

         this.colors = new int[width * height];
         bufferedImage.getRGB(0, 0, width, height, this.colors, 0, width);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @Override
   public int getColor(IBlockAccess iBlockAccess, BlockPos blockPos) {
      BiomeGenBase biomeGenBase = CustomColors.getColorBiome(iBlockAccess, blockPos);
      return this.getColor(biomeGenBase, blockPos);
   }
}
