package net.optifine;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;
import net.minecraft.block.properties.IProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.config.ConnectedParser;
import net.optifine.config.MatchBlock;
import net.optifine.config.Matches;
import net.optifine.util.MathUtils;
import net.optifine.util.TextureUtils;

public class ConnectedProperties {
   public int renderPass;
   public int method;
   public int[] weights;
   public int connect;
   public BiomeGenBase[] biomes;
   public static final int CONSTANT_8 = 8;
   public String basePath;
   public static final int CONSTANT_1 = 1;
   public static final int CONSTANT_2 = 2;
   public int height;
   public static final int CONSTANT_128 = 128;
   public static final int CONSTANT_12 = 1;
   public int sumAllWeights;
   public static final int FACE_SIDES = 60;
   public TextureAtlasSprite[] matchTileIcons;
   public static final int FACE_WEST = 16;
   public static final int CONSTANT_0 = 0;
   public int tintIndex;
   public int symmetry;
   public static final int METHOD_VERTICAL_HORIZONTAL = 9;
   public static final int CONSTANT_02 = 0;
   public static final int CONSTANT_3 = 3;
   public static final int CONSTANT_13 = 1;
   public static final int CONSTANT_6 = 6;
   public MatchBlock[] matchBlocks;
   public int[] sumWeights;
   public static final int CONSTANT_1282 = 128;
   public static final int FACE_ALL = 63;
   public static final int CONSTANT_1283 = 128;
   public int randomLoops;
   public String[] tiles;
   public String[] matchTiles;
   public int faces;
   public int[] metadatas;
   public static final int CONSTANT_22 = 2;
   public static final int FACE_EAST = 32;
   public static final int CONSTANT_23 = 2;
   public static final int CONSTANT_24 = 2;
   public static final int CONSTANT_32 = 3;
   public static final int CONSTANT_62 = 6;
   public int width;
   public static final int CONSTANT_14 = 1;
   public static final int CONSTANT_4 = 4;
   public static final int CONSTANT_42 = 4;
   public boolean innerSeams;
   public static final int CONSTANT_82 = 8;
   public static final int METHOD_REPEAT = 5;
   public String name = null;
   public static final int METHOD_FIXED = 7;
   public TextureAtlasSprite[] tileIcons;

   private static TextureAtlasSprite[] createTextureAtlasSpriteArray(String[] stringArray, TextureMap textureMap) {
      if (stringArray == null) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();

         for (int i = 0; i < stringArray.length; i++) {
            String string = stringArray[i];
            ResourceLocation resourceLocation = new ResourceLocation(string);
            String resourceDomain = resourceLocation.getResourceDomain();
            String resourcePath = resourceLocation.getResourcePath();
            if (!resourcePath.contains("/")) {
               resourcePath = "textures/blocks/" + resourcePath;
            }

            String string4 = resourcePath + ".png";
            ResourceLocation resourceLocation2 = new ResourceLocation(resourceDomain, string4);
            boolean flag = Config.hasResource(resourceLocation2);
            if (!flag) {
               Config.warn("File not found: " + string4);
            }

            String string5 = "textures/";
            String string6 = resourcePath;
            if (resourcePath.startsWith(string5)) {
               string6 = resourcePath.substring(string5.length());
            }

            ResourceLocation resourceLocation3 = new ResourceLocation(resourceDomain, string6);
            TextureAtlasSprite textureAtlasSprite = textureMap.registerSprite(resourceLocation3);
            arrayList.add(textureAtlasSprite);
         }

         return (TextureAtlasSprite[])arrayList.toArray(new TextureAtlasSprite[arrayList.size()]);
      }
   }

   private static String parseBasePath(String string) {
      int n = string.lastIndexOf(47);
      return n < 0 ? "" : string.substring(0, n);
   }

   private int[] detectMatchBlockIds() {
      if (!this.name.startsWith("block")) {
         return null;
      } else {
         int n = "block".length();

         int n2;
         for (n2 = n; n2 < this.name.length(); n2++) {
            char c = this.name.charAt(n2);
            if (c < '0' || c > '9') {
               break;
            }
         }

         if (n2 == n) {
            return null;
         } else {
            String string = this.name.substring(n, n2);
            int n3 = Config.parseInt(string, -1);
            return n3 < 0 ? null : new int[]{n3};
         }
      }
   }

   private boolean isValidRandom(String string) {
      if (this.tiles != null && this.tiles.length > 0) {
         if (this.weights != null) {
            if (this.weights.length > this.tiles.length) {
               Config.warn("More weights defined than tiles, trimming weights: " + string);
               int[] nArray = new int[this.tiles.length];
               System.arraycopy(this.weights, 0, nArray, 0, nArray.length);
               this.weights = nArray;
            }

            if (this.weights.length < this.tiles.length) {
               Config.warn("Less weights defined than tiles, expanding weights: " + string);
               int[] nArray2 = new int[this.tiles.length];
               System.arraycopy(this.weights, 0, nArray2, 0, this.weights.length);
               int n = MathUtils.getSum(this.weights);

               for (int i = this.weights.length; i < nArray2.length; i++) {
                  nArray2[i] = n;
               }

               this.weights = nArray2;
            }

            this.sumWeights = new int[this.weights.length];
            int n2 = 0;

            for (int j = 0; j < this.weights.length; j++) {
               n2 += this.weights[j];
               this.sumWeights[j] = n2;
            }

            this.sumAllWeights = n2;
            if (this.sumAllWeights <= 0) {
               Config.warn("Invalid sum of all weights: " + n2);
               this.sumAllWeights = 1;
            }
         }

         return true;
      } else {
         Config.warn("Tiles not defined: " + string);
         return false;
      }
   }

   private boolean isValidHorizontalVertical(String string) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for horizontal+vertical: " + string);
         return false;
      } else if (this.tiles.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + string);
         return false;
      } else {
         return true;
      }
   }

   public String toString() {
      return "CTM name: "
         + this.name
         + ", basePath: "
         + this.basePath
         + ", matchBlocks: "
         + Config.arrayToString(this.matchBlocks)
         + ", matchTiles: "
         + Config.arrayToString(this.matchTiles);
   }

   private int detectConnect() {
      return this.matchBlocks != null ? 1 : (this.matchTiles != null ? 2 : 128);
   }

   public boolean matchesIcon(TextureAtlasSprite textureAtlasSprite) {
      return Matches.sprite(textureAtlasSprite, this.matchTileIcons);
   }

   public boolean matchesBlock(int n, int n2) {
      return !Matches.block(n, n2, this.matchBlocks) ? false : Matches.metadata(n2, this.metadatas);
   }

   private boolean isValidRepeat(String string) {
      if (this.tiles == null) {
         Config.warn("Tiles not defined: " + string);
         return false;
      } else if (this.width <= 0 || this.width > 16) {
         Config.warn("Invalid width: " + string);
         return false;
      } else if (this.height > 0 && this.height <= 16) {
         if (this.tiles.length != this.width * this.height) {
            Config.warn("Number of tiles does not equal width x height: " + string);
            return false;
         } else {
            return true;
         }
      } else {
         Config.warn("Invalid height: " + string);
         return false;
      }
   }

   public boolean isValid(String string) {
      if (this.name == null || this.name.length() <= 0) {
         Config.warn("No name found: " + string);
         return false;
      } else if (this.basePath == null) {
         Config.warn("No base path found: " + string);
         return false;
      } else {
         if (this.matchBlocks == null) {
            this.matchBlocks = this.detectMatchBlocks();
         }

         if (this.matchTiles == null && this.matchBlocks == null) {
            this.matchTiles = this.detectMatchTiles();
         }

         if (this.matchBlocks == null && this.matchTiles == null) {
            Config.warn("No matchBlocks or matchTiles specified: " + string);
            return false;
         } else if (this.method == 0) {
            Config.warn("No method: " + string);
            return false;
         } else if (this.tiles != null && this.tiles.length > 0) {
            if (this.connect == 0) {
               this.connect = this.detectConnect();
            }

            if (this.connect == 128) {
               Config.warn("Invalid connect in: " + string);
               return false;
            } else if (this.renderPass > 0) {
               Config.warn("Render pass not supported: " + this.renderPass);
               return false;
            } else if ((this.faces & 128) != 0) {
               Config.warn("Invalid faces in: " + string);
               return false;
            } else if ((this.randomLoops & 128) != 0) {
               Config.warn("Invalid symmetry in: " + string);
               return false;
            } else {
               switch (this.method) {
                  case 1:
                     return this.isValidCtm(string);
                  case 2:
                     return this.isValidHorizontal(string);
                  case 3:
                     return this.isValidTop(string);
                  case 4:
                     return this.isValidRandom(string);
                  case 5:
                     return this.isValidRepeat(string);
                  case 6:
                     return this.isValidVertical(string);
                  case 7:
                     return this.isValidFixed(string);
                  case 8:
                     return this.isValidHorizontalVertical(string);
                  case 9:
                     return this.isValidVerticalHorizontal(string);
                  default:
                     Config.warn("Unknown method: " + string);
                     return false;
               }
            }
         } else {
            Config.warn("No tiles specified: " + string);
            return false;
         }
      }
   }

   private boolean isValidVertical(String string) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for vertical: " + string);
         return false;
      } else if (this.tiles.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + string);
         return false;
      } else {
         return true;
      }
   }

   private MatchBlock[] detectMatchBlocks() {
      int[] nArray = this.detectMatchBlockIds();
      if (nArray == null) {
         return null;
      } else {
         MatchBlock[] matchBlockArray = new MatchBlock[nArray.length];

         for (int i = 0; i < matchBlockArray.length; i++) {
            matchBlockArray[i] = new MatchBlock(nArray[i]);
         }

         return matchBlockArray;
      }
   }

   public boolean matchesBlockId(int n) {
      return Matches.blockId(n, this.matchBlocks);
   }

   private boolean isValidHorizontal(String string) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("12-15");
      }

      if (this.tiles.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + string);
         return false;
      } else {
         return true;
      }
   }

   private static int parseMethod(String string) {
      if (string == null) {
         return 1;
      } else if (string.equals("ctm") || string.equals("glass")) {
         return 1;
      } else if (string.equals("horizontal") || string.equals("bookshelf")) {
         return 2;
      } else if (string.equals("vertical")) {
         return 6;
      } else if (string.equals("top")) {
         return 3;
      } else if (string.equals("random")) {
         return 4;
      } else if (string.equals("repeat")) {
         return 5;
      } else if (string.equals("fixed")) {
         return 7;
      } else if (string.equals("horizontal+vertical") || string.equals("h+v")) {
         return 8;
      } else if (!string.equals("vertical+horizontal") && !string.equals("v+h")) {
         Config.warn("Unknown method: " + string);
         return 0;
      } else {
         return 9;
      }
   }

   private boolean isValidFixed(String string) {
      if (this.tiles == null) {
         Config.warn("Tiles not defined: " + string);
         return false;
      } else if (this.tiles.length != 1) {
         Config.warn("Number of tiles should be 1 for method: fixed.");
         return false;
      } else {
         return true;
      }
   }

   private static int parseSymmetry(String string) {
      if (string == null) {
         return 1;
      } else if (string.equals("opposite")) {
         return 2;
      } else if (string.equals("all")) {
         return 6;
      } else {
         Config.warn("Unknown symmetry: " + string);
         return 1;
      }
   }

   public int getMetadataMax() {
      int n = -1;
      n = this.getMax(this.metadatas, n);
      if (this.matchBlocks != null) {
         for (int i = 0; i < this.matchBlocks.length; i++) {
            MatchBlock matchBlock = this.matchBlocks[i];
            n = this.getMax(matchBlock.getMetadatas(), n);
         }
      }

      return n;
   }

   private boolean isValidVerticalHorizontal(String string) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for vertical+horizontal: " + string);
         return false;
      } else if (this.tiles.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + string);
         return false;
      } else {
         return true;
      }
   }

   private static int parseConnect(String string) {
      if (string == null) {
         return 0;
      } else if (string.equals("block")) {
         return 1;
      } else if (string.equals("tile")) {
         return 2;
      } else if (string.equals("material")) {
         return 3;
      } else {
         Config.warn("Unknown connect: " + string);
         return 128;
      }
   }

   private static int parseFaces(String string) {
      if (string == null) {
         return 63;
      } else {
         String[] stringArray = Config.tokenize(string, " ,");
         int n = 0;

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            int n2 = parseFace(string2);
            n |= n2;
         }

         return n;
      }
   }

   public ConnectedProperties(Properties properties, String string) {
      this.basePath = null;
      this.matchBlocks = null;
      this.metadatas = null;
      this.matchTiles = null;
      this.method = 0;
      this.tiles = null;
      this.connect = 0;
      this.faces = 63;
      this.biomes = null;
      this.symmetry = 0;
      this.tintIndex = 1024;
      this.renderPass = 0;
      this.innerSeams = false;
      this.width = 0;
      this.height = 0;
      this.weights = null;
      this.randomLoops = 1;
      this.sumWeights = null;
      this.sumAllWeights = 1;
      this.matchTileIcons = null;
      this.tileIcons = null;
      ConnectedParser connectedParser = new ConnectedParser("ConnectedTextures");
      this.name = connectedParser.parseName(string);
      this.basePath = connectedParser.parseBasePath(string);
      this.matchBlocks = connectedParser.parseMatchBlocks(properties.getProperty("matchBlocks"));
      this.metadatas = connectedParser.parseIntList(properties.getProperty("metadata"));
      this.matchTiles = this.parseMatchTiles(properties.getProperty("matchTiles"));
      this.method = parseMethod(properties.getProperty("method"));
      this.tiles = this.parseTileNames(properties.getProperty("tiles"));
      this.connect = parseConnect(properties.getProperty("connect"));
      this.faces = parseFaces(properties.getProperty("faces"));
      this.biomes = connectedParser.parseBiomes(properties.getProperty("biomes"));
      this.symmetry = connectedParser.parseInt(properties.getProperty("minHeight"), -1);
      this.tintIndex = connectedParser.parseInt(properties.getProperty("maxHeight"), 1024);
      this.renderPass = connectedParser.calculateNumber(properties.getProperty("renderPass"));
      this.innerSeams = ConnectedParser.checkText(properties.getProperty("innerSeams"));
      this.width = connectedParser.calculateNumber(properties.getProperty("width"));
      this.height = connectedParser.calculateNumber(properties.getProperty("height"));
      this.weights = connectedParser.parseIntList(properties.getProperty("weights"));
      this.randomLoops = parseSymmetry(properties.getProperty("symmetry"));
   }

   private static int parseFace(String string) {
      string = string.toLowerCase();
      if (string.equals("bottom") || string.equals("down")) {
         return 1;
      } else if (string.equals("top") || string.equals("up")) {
         return 2;
      } else if (string.equals("north")) {
         return 4;
      } else if (string.equals("south")) {
         return 8;
      } else if (string.equals("east")) {
         return 32;
      } else if (string.equals("west")) {
         return 16;
      } else if (string.equals("sides")) {
         return 60;
      } else if (string.equals("all")) {
         return 63;
      } else {
         Config.warn("Unknown face: " + string);
         return 128;
      }
   }

   public void updateIcons(TextureMap textureMap) {
      if (this.matchTiles != null) {
         this.matchTileIcons = createTextureAtlasSpriteArray(this.matchTiles, textureMap);
      }

      if (this.tiles != null) {
         this.tileIcons = createTextureAtlasSpriteArray(this.tiles, textureMap);
      }
   }

   public boolean matchesBiome(BiomeGenBase biomeGenBase) {
      return Matches.biome(biomeGenBase, this.biomes);
   }

   private boolean isValidCtm(String string) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("0-11 16-27 32-43 48-58");
      }

      if (this.tiles.length < 47) {
         Config.warn("Invalid tiles, must be at least 47: " + string);
         return false;
      } else {
         return true;
      }
   }

   private int getMax(int[] nArray, int n) {
      if (nArray == null) {
         return n;
      } else {
         for (int i = 0; i < nArray.length; i++) {
            int n2 = nArray[i];
            if (n2 > n) {
               n = n2;
            }
         }

         return n;
      }
   }

   private String[] parseTileNames(String string) {
      if (string == null) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();
         String[] stringArray = Config.tokenize(string, " ,");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.contains("-")) {
               String[] stringArray2 = Config.tokenize(string2, "-");
               if (stringArray2.length == 2) {
                  int n = Config.parseInt(stringArray2[0], -1);
                  int n2 = Config.parseInt(stringArray2[1], -1);
                  if (n >= 0 && n2 >= 0) {
                     if (n > n2) {
                        Config.warn("Invalid interval: " + string2 + ", when parsing: " + string);
                        continue;
                     }

                     for (int j = n; j <= n2; j++) {
                        arrayList.add(String.valueOf(j));
                     }
                     continue;
                  }
               }
            }

            arrayList.add(string2);
         }

         String[] stringArray3 = (String[])arrayList.toArray(new String[arrayList.size()]);

         for (int k = 0; k < stringArray3.length; k++) {
            String string3 = stringArray3[k];
            string3 = TextureUtils.fixResourcePath(string3, this.basePath);
            if (!string3.startsWith(this.basePath) && !string3.startsWith("textures/") && !string3.startsWith("mcpatcher/")) {
               string3 = this.basePath + "/" + string3;
            }

            if (string3.endsWith(".png")) {
               string3 = string3.substring(0, string3.length() - 4);
            }

            String string4 = "textures/blocks/";
            if (string3.startsWith(string4)) {
               string3 = string3.substring(string4.length());
            }

            if (string3.startsWith("/")) {
               string3 = string3.substring(1);
            }

            stringArray3[k] = string3;
         }

         return stringArray3;
      }
   }

   private static String parseName(String string) {
      String string2 = string;
      int n = string.lastIndexOf(47);
      if (n >= 0) {
         string2 = string.substring(n + 1);
      }

      int n2 = string2.lastIndexOf(46);
      if (n2 >= 0) {
         string2 = string2.substring(0, n2);
      }

      return string2;
   }

   private String[] parseMatchTiles(String string) {
      if (string == null) {
         return null;
      } else {
         String[] stringArray = Config.tokenize(string, " ");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.endsWith(".png")) {
               string2 = string2.substring(0, string2.length() - 4);
            }

            string2 = TextureUtils.fixResourcePath(string2, this.basePath);
            stringArray[i] = string2;
         }

         return stringArray;
      }
   }

   private static TextureAtlasSprite getIcon(String string) {
      TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();
      TextureAtlasSprite textureAtlasSprite = textureMapBlocks.getSpriteSafe(string);
      return textureAtlasSprite != null ? textureAtlasSprite : textureMapBlocks.getSpriteSafe("blocks/" + string);
   }

   private boolean isValidTop(String string) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("66");
      }

      if (this.tiles.length != 1) {
         Config.warn("Invalid tiles, must be exactly 1: " + string);
         return false;
      } else {
         return true;
      }
   }

   private String[] detectMatchTiles() {
      TextureAtlasSprite textureAtlasSprite = getIcon(this.name);
      return textureAtlasSprite == null ? null : new String[]{this.name};
   }

   public static IProperty getProperty(String string, Collection collection) {
      for (Object object : collection) {
         if (string.equals(((IProperty)object).getName())) {
            return (IProperty)object;
         }
      }

      return null;
   }
}
