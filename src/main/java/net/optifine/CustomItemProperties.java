package net.optifine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.optifine.config.NbtTagValue;
import net.optifine.config.RangeInt;
import net.optifine.config.RangeListInt;
import net.optifine.render.Blender;
import net.optifine.util.StrUtils;
import net.optifine.util.TextureUtils;
import org.lwjgl.opengl.GL11;

public class CustomItemProperties {
   public float speed;
   public int type;
   public ResourceLocation textureLocation;
   private int textureHeight;
   public static final int CONSTANT_1 = 1;
   public static final int CONSTANT_2 = 2;
   public String basePath;
   public boolean damagePercent;
   public RangeListInt damage;
   public int weight;
   public int damageMask;
   public Map mapTextureLocations;
   public static final int CONSTANT_0 = 0;
   public static final int TYPE_ARMOR = 3;
   public RangeListInt stackSize;
   public RangeListInt enchantmentIds;
   public float duration;
   public float rotation;
   public Map<String, String> mapTextures;
   public Map mapSprites;
   public String name = null;
   public NbtTagValue[] nbtTagValues;
   public RangeListInt enchantmentLevels;
   public Map<String, IBakedModel> mapBakedModelsTexture;
   public IBakedModel bakedModelTexture;
   public int[] items;
   public TextureAtlasSprite sprite;
   public int layer;
   public String texture;
   public int intValue;
   private int textureWidth;

   private static IBakedModel bakeModel(TextureMap textureMap, ModelBlock modelBlock, boolean flag) {
      ModelRotation modelRotation = ModelRotation.X0_Y0;
      boolean flag2 = false;
      TextureAtlasSprite textureAtlasSprite = textureMap.getSpriteSafe(modelBlock.resolveTextureName("particle"));
      SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(modelBlock).setTexture(textureAtlasSprite);

      for (BlockPart blockPart : modelBlock.getElements()) {
         for (EnumFacing enumFacing : blockPart.mapFaces.keySet()) {
            BlockPartFace blockPartFace = (BlockPartFace)blockPart.mapFaces.get(enumFacing);
            if (!flag) {
               blockPartFace = new BlockPartFace(blockPartFace.cullFace, -1, blockPartFace.texture, blockPartFace.blockFaceUV);
            }

            TextureAtlasSprite textureAtlasSprite2 = textureMap.getSpriteSafe(modelBlock.resolveTextureName(blockPartFace.texture));
            BakedQuad bakedQuad = makeBakedQuad(blockPart, blockPartFace, textureAtlasSprite2, enumFacing, modelRotation, flag2);
            if (blockPartFace.cullFace == null) {
               builder.addGeneralQuad(bakedQuad);
            } else {
               builder.addFaceQuad(modelRotation.rotateFace(blockPartFace.cullFace), bakedQuad);
            }
         }
      }

      return builder.makeBakedModel();
   }

   private static ModelBlock makeModelBlock(String[] stringArray) {
      StringBuffer stringBuffer = new StringBuffer();
      stringBuffer.append("{\"parent\": \"builtin/generated\",\"textures\": {");

      for (int i = 0; i < stringArray.length; i++) {
         String string = stringArray[i];
         if (i > 0) {
            stringBuffer.append(", ");
         }

         stringBuffer.append("\"layer" + i + "\": \"" + string + "\"");
      }

      stringBuffer.append("}}");
      String string2 = stringBuffer.toString();
      return ModelBlock.deserialize(string2);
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

   private static IBakedModel makeBakedModel(TextureMap textureMap, ItemModelGenerator itemModelGenerator, String[] stringArray, boolean flag) {
      ModelBlock modelBlock = makeModelBlock(stringArray);
      ModelBlock modelBlock2 = itemModelGenerator.makeItemModel(textureMap, modelBlock);
      return bakeModel(textureMap, modelBlock2, flag);
   }

   private ResourceLocation getTextureLocation(String string) {
      if (string == null) {
         return null;
      } else {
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

         return resourceLocation2;
      }
   }

   private RangeInt parseRangeInt(String string) {
      if (string == null) {
         return null;
      } else {
         string = string.trim();
         int n = string.length() - string.replace("-", "").length();
         if (n > 1) {
            Config.warn("Invalid range: " + string);
            return null;
         } else {
            String[] stringArray = Config.tokenize(string, "- ");
            int[] nArray = new int[stringArray.length];

            for (int i = 0; i < stringArray.length; i++) {
               String string2 = stringArray[i];
               int n2 = Config.parseInt(string2, -1);
               if (n2 < 0) {
                  Config.warn("Invalid range: " + string);
                  return null;
               }

               nArray[i] = n2;
            }

            if (nArray.length == 1) {
               int n3 = nArray[0];
               if (string.startsWith("-")) {
                  return new RangeInt(0, n3);
               } else {
                  return string.endsWith("-") ? new RangeInt(n3, 255) : new RangeInt(n3, n3);
               }
            } else if (nArray.length == 2) {
               int n4 = Math.min(nArray[0], nArray[1]);
               int n5 = Math.max(nArray[0], nArray[1]);
               return new RangeInt(n4, n5);
            } else {
               Config.warn("Invalid range: " + string);
               return null;
            }
         }
      }
   }

   public void updateIcons(TextureMap textureMap) {
      if (this.texture != null) {
         this.textureLocation = this.getTextureLocation(this.texture);
         if (this.type == 1) {
            ResourceLocation resourceLocation = this.getSpriteLocation(this.textureLocation);
            this.sprite = textureMap.registerSprite(resourceLocation);
         }
      }

      if (this.mapTextures != null) {
         this.mapTextureLocations = new HashMap();
         this.mapSprites = new HashMap();

         for (String string : this.mapTextures.keySet()) {
            String string2 = (String)this.mapTextures.get(string);
            ResourceLocation resourceLocation2 = this.getTextureLocation(string2);
            this.mapTextureLocations.put(string, resourceLocation2);
            if (this.type == 1) {
               ResourceLocation resourceLocation3 = this.getSpriteLocation(resourceLocation2);
               TextureAtlasSprite textureAtlasSprite = textureMap.registerSprite(resourceLocation3);
               this.mapSprites.put(string, textureAtlasSprite);
            }
         }
      }
   }

   private int[] parseItems(String string, String string2) {
      if (string == null) {
         string = string2;
      }

      if (string == null) {
         return null;
      } else {
         string = string.trim();
         TreeSet treeSet = new TreeSet();
         String[] stringArray = Config.tokenize(string, " ");

         for (int i = 0; i < stringArray.length; i++) {
            String string3 = stringArray[i];
            int n = Config.parseInt(string3, -1);
            if (n >= 0) {
               treeSet.add(new Integer(n));
            } else {
               if (string3.contains("-")) {
                  String[] stringArray2 = Config.tokenize(string3, "-");
                  if (stringArray2.length == 2) {
                     int n2 = Config.parseInt(stringArray2[0], -1);
                     int n3 = Config.parseInt(stringArray2[1], -1);
                     if (n2 >= 0 && n3 >= 0) {
                        int n4 = Math.min(n2, n3);
                        int n5 = Math.max(n2, n3);

                        for (int j = n4; j <= n5; j++) {
                           treeSet.add(new Integer(j));
                        }
                        continue;
                     }
                  }
               }

               Item item = Item.getByNameOrId(string3);
               if (item == null) {
                  Config.warn("Item not found: " + string3);
               } else {
                  int n6 = Item.getIdFromItem(item);
                  if (n6 < 0) {
                     Config.warn("Item not found: " + string3);
                  } else {
                     treeSet.add(new Integer(n6));
                  }
               }
            }
         }

         Integer[] integerArray = (Integer[])treeSet.toArray(new Integer[treeSet.size()]);
         int[] nArray = new int[integerArray.length];

         for (int k = 0; k < nArray.length; k++) {
            nArray[k] = integerArray[k];
         }

         return nArray;
      }
   }

   private float parseFloat(String string, float f) {
      if (string == null) {
         return f;
      } else {
         string = string.trim();
         float f2 = Config.parseFloat(string, Float.MIN_VALUE);
         if (f2 == Float.MIN_VALUE) {
            Config.warn("Invalid float: " + string);
            return f;
         } else {
            return f2;
         }
      }
   }

   private ResourceLocation getSpriteLocation(ResourceLocation resourceLocation) {
      String resourcePath = resourceLocation.getResourcePath();
      resourcePath = StrUtils.removePrefix(resourcePath, "textures/");
      resourcePath = StrUtils.removeSuffix(resourcePath, ".png");
      return new ResourceLocation(resourceLocation.getResourceDomain(), resourcePath);
   }

   private static Map parseTextures(Properties properties, String string) {
      String string2 = "texture.";
      Map map = getMatchingProperties(properties, string2);
      if (map.size() <= 0) {
         return null;
      } else {
         Set set = map.keySet();
         LinkedHashMap linkedHashMap = new LinkedHashMap();

         for (Object object : set) {
            String string3 = (String)map.get(object);
            string3 = fixTextureName(string3, string);
            linkedHashMap.put(object, string3);
         }

         return linkedHashMap;
      }
   }

   private boolean isUseTint() {
      return true;
   }

   private static BakedQuad makeBakedQuad(BlockPart blockPart, BlockPartFace blockPartFace, TextureAtlasSprite textureAtlasSprite, EnumFacing enumFacing, ModelRotation modelRotation, boolean flag) {
      FaceBakery faceBakery = new FaceBakery();
      return faceBakery.makeBakedQuad(blockPart.positionFrom, blockPart.positionTo, blockPartFace, textureAtlasSprite, enumFacing, modelRotation, blockPart.partRotation, flag, blockPart.shade);
   }

   private String[] getModelTextures() {
      if (this.type == 1 && this.items.length == 1) {
         Item item = Item.getItemById(this.items[0]);
         if (item == Items.potionitem && this.damage != null && this.damage.getCountRanges() > 0) {
            RangeInt rangeInt = this.damage.getRange(0);
            int min = rangeInt.getMin();
            boolean flag = (min & 16384) != 0;
            String string = this.getMapTexture(this.mapTextures, "texture.potion_overlay", "items/potion_overlay");
            String string2;
            if (flag) {
               string2 = this.getMapTexture(this.mapTextures, "texture.potion_bottle_splash", "items/potion_bottle_splash");
            } else {
               string2 = this.getMapTexture(this.mapTextures, "texture.potion_bottle_drinkable", "items/potion_bottle_drinkable");
            }

            return new String[]{string, string2};
         }

         if (item instanceof ItemArmor) {
            ItemArmor itemArmor = (ItemArmor)item;
            if (itemArmor.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) {
               String string3 = "leather";
               String string4 = "helmet";
               if (itemArmor.armorType == 0) {
                  string4 = "helmet";
               }

               if (itemArmor.armorType == 1) {
                  string4 = "chestplate";
               }

               if (itemArmor.armorType == 2) {
                  string4 = "leggings";
               }

               if (itemArmor.armorType == 3) {
                  string4 = "boots";
               }

               String string5 = string3 + "_" + string4;
               String string6 = this.getMapTexture(this.mapTextures, "texture." + string5, "items/" + string5);
               String string7 = this.getMapTexture(this.mapTextures, "texture." + string5 + "_overlay", "items/" + string5 + "_overlay");
               return new String[]{string6, string7};
            }
         }
      }

      return new String[]{this.texture};
   }

   public float getTextureHeight(TextureManager textureManager) {
      if (this.textureHeight <= 0) {
         if (this.textureLocation != null) {
            ITextureObject iTextureObject = textureManager.getTexture(this.textureLocation);
            int glTextureId = iTextureObject.getGlTextureId();
            int boundTexture = GlStateManager.getBoundTexture();
            GlStateManager.bindTexture(glTextureId);
            this.textureHeight = GL11.glGetTexLevelParameteri(3553, 0, 4097);
            GlStateManager.bindTexture(boundTexture);
         }

         if (this.textureHeight <= 0) {
            this.textureHeight = 16;
         }
      }

      return this.textureHeight;
   }

   private int parseInt(String string, int n) {
      if (string == null) {
         return n;
      } else {
         string = string.trim();
         int n2 = Config.parseInt(string, Integer.MIN_VALUE);
         if (n2 == Integer.MIN_VALUE) {
            Config.warn("Invalid integer: " + string);
            return n;
         } else {
            return n2;
         }
      }
   }

   public CustomItemProperties(Properties properties, String string) {
      this.basePath = null;
      this.type = 1;
      this.items = null;
      this.texture = null;
      this.mapTextures = null;
      this.damage = null;
      this.damagePercent = false;
      this.damageMask = 0;
      this.stackSize = null;
      this.enchantmentIds = null;
      this.enchantmentLevels = null;
      this.nbtTagValues = null;
      this.intValue = 1;
      this.speed = 0.0F;
      this.rotation = 0.0F;
      this.layer = 0;
      this.duration = 1.0F;
      this.weight = 0;
      this.textureLocation = null;
      this.mapTextureLocations = null;
      this.sprite = null;
      this.mapSprites = null;
      this.bakedModelTexture = null;
      this.mapBakedModelsTexture = null;
      this.textureWidth = 0;
      this.textureHeight = 0;
      this.name = parseName(string);
      this.basePath = parseBasePath(string);
      this.type = this.parseType(properties.getProperty("type"));
      this.items = this.parseItems(properties.getProperty("items"), properties.getProperty("matchItems"));
      this.mapTextures = parseTextures(properties, this.basePath);
      this.texture = createText(
         properties.getProperty("texture"), properties.getProperty("tile"), properties.getProperty("source"), string, this.basePath, this.type, this.mapTextures
      );
      String string2 = properties.getProperty("damage");
      if (string2 != null) {
         this.damagePercent = string2.contains("%");
         string2.replace("%", "");
         this.damage = this.parseRangeListInt(string2);
         this.damageMask = this.parseInt(properties.getProperty("damageMask"), 0);
      }

      this.stackSize = this.parseRangeListInt(properties.getProperty("stackSize"));
      this.enchantmentIds = this.parseRangeListInt(properties.getProperty("enchantmentIDs"));
      this.enchantmentLevels = this.parseRangeListInt(properties.getProperty("enchantmentLevels"));
      this.nbtTagValues = this.parseNbtTagValues(properties);
      this.intValue = Blender.parseBlend(properties.getProperty("blend"));
      this.speed = this.parseFloat(properties.getProperty("speed"), 0.0F);
      this.rotation = this.parseFloat(properties.getProperty("rotation"), 0.0F);
      this.layer = this.parseInt(properties.getProperty("layer"), 0);
      this.weight = this.parseInt(properties.getProperty("weight"), 0);
      this.duration = this.parseFloat(properties.getProperty("duration"), 1.0F);
   }

   private static String parseBasePath(String string) {
      int n = string.lastIndexOf(47);
      return n < 0 ? "" : string.substring(0, n);
   }

   private static String createText(String string, String string2, String string3, String string4, String string5, int n, Map<String, String> map) {
      if (string == null) {
         string = string2;
      }

      if (string == null) {
         string = string3;
      }

      if (string != null) {
         String string6 = ".png";
         if (string.endsWith(string6)) {
            string = string.substring(0, string.length() - string6.length());
         }

         return fixTextureName(string, string5);
      } else if (n == 3) {
         return null;
      } else {
         if (map != null) {
            String string7 = (String)map.get("texture.bow_standby");
            if (string7 != null) {
               return string7;
            }
         }

         String string8 = string4;
         int n2 = string4.lastIndexOf(47);
         if (n2 >= 0) {
            string8 = string4.substring(n2 + 1);
         }

         int n3 = string8.lastIndexOf(46);
         if (n3 >= 0) {
            string8 = string8.substring(0, n3);
         }

         return fixTextureName(string8, string5);
      }
   }

   private int parseType(String string) {
      if (string == null) {
         return 1;
      } else if (string.equals("item")) {
         return 1;
      } else if (string.equals("enchantment")) {
         return 2;
      } else if (string.equals("armor")) {
         return 3;
      } else {
         Config.warn("Unknown method: " + string);
         return 0;
      }
   }

   public float getTextureWidth(TextureManager textureManager) {
      if (this.textureWidth <= 0) {
         if (this.textureLocation != null) {
            ITextureObject iTextureObject = textureManager.getTexture(this.textureLocation);
            int glTextureId = iTextureObject.getGlTextureId();
            int boundTexture = GlStateManager.getBoundTexture();
            GlStateManager.bindTexture(glTextureId);
            this.textureWidth = GL11.glGetTexLevelParameteri(3553, 0, 4096);
            GlStateManager.bindTexture(boundTexture);
         }

         if (this.textureWidth <= 0) {
            this.textureWidth = 16;
         }
      }

      return this.textureWidth;
   }

   public String toString() {
      return "" + this.basePath + "/" + this.name + ", type: " + this.type + ", items: [" + Config.arrayToString(this.items) + "], textture: " + this.texture;
   }

   public void updateModelTexture(TextureMap textureMap, ItemModelGenerator itemModelGenerator) {
      String[] modelTextures = this.getModelTextures();
      boolean useTint = this.isUseTint();
      this.bakedModelTexture = makeBakedModel(textureMap, itemModelGenerator, modelTextures, useTint);
      if (this.type == 1 && this.mapTextures != null) {
         for (String string : this.mapTextures.keySet()) {
            String string2 = (String)this.mapTextures.get(string);
            String string3 = StrUtils.removePrefix(string, "texture.");
            if (string3.startsWith("bow") || string3.startsWith("fishing_rod")) {
               String[] stringArray = new String[]{string2};
               IBakedModel iBakedModel = makeBakedModel(textureMap, itemModelGenerator, stringArray, useTint);
               if (this.mapBakedModelsTexture == null) {
                  this.mapBakedModelsTexture = new HashMap();
               }

               this.mapBakedModelsTexture.put(string3, iBakedModel);
            }
         }
      }
   }

   private static Map getMatchingProperties(Properties properties, String string) {
      LinkedHashMap linkedHashMap = new LinkedHashMap();

      for (Object object : properties.keySet()) {
         String string2 = properties.getProperty((String)object);
         if (((String)object).startsWith(string)) {
            linkedHashMap.put(object, string2);
         }
      }

      return linkedHashMap;
   }

   public boolean isValid(String string) {
      if (this.name == null || this.name.length() <= 0) {
         Config.warn("No name found: " + string);
         return false;
      } else if (this.basePath == null) {
         Config.warn("No base path found: " + string);
         return false;
      } else if (this.type == 0) {
         Config.warn("No type defined: " + string);
         return false;
      } else if ((this.type == 1 || this.type == 3) && this.items == null) {
         Config.warn("No items defined: " + string);
         return false;
      } else if (this.texture == null && this.mapTextures == null) {
         Config.warn("No texture specified: " + string);
         return false;
      } else if (this.type == 2 && this.enchantmentIds == null) {
         Config.warn("No enchantmentIDs specified: " + string);
         return false;
      } else {
         return true;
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

   public IBakedModel computeIBakedModel(ModelResourceLocation modelResourceLocation) {
      if (modelResourceLocation != null && this.mapTextures != null) {
         String resourcePath = modelResourceLocation.getResourcePath();
         if (this.mapBakedModelsTexture != null) {
            IBakedModel iBakedModel = (IBakedModel)this.mapBakedModelsTexture.get(resourcePath);
            if (iBakedModel != null) {
               return iBakedModel;
            }
         }
      }

      return this.bakedModelTexture;
   }

   private String getMapTexture(Map<String, String> map, String string, String string2) {
      if (map == null) {
         return string2;
      } else {
         String string3 = (String)map.get(string);
         return string3 == null ? string2 : string3;
      }
   }

   private RangeListInt parseRangeListInt(String string) {
      if (string == null) {
         return null;
      } else {
         String[] stringArray = Config.tokenize(string, " ");
         RangeListInt rangeListInt = new RangeListInt();

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            RangeInt rangeInt = this.parseRangeInt(string2);
            if (rangeInt == null) {
               Config.warn("Invalid range list: " + string);
               return null;
            }

            rangeListInt.addRange(rangeInt);
         }

         return rangeListInt;
      }
   }

   private NbtTagValue[] parseNbtTagValues(Properties properties) {
      String string = "nbt.";
      Map map = getMatchingProperties(properties, string);
      if (map.size() <= 0) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();

         for (Object object : map.keySet()) {
            String string2 = (String)map.get(object);
            String string3 = ((String)object).substring(string.length());
            NbtTagValue nbtTagValue = new NbtTagValue(string3, string2);
            arrayList.add(nbtTagValue);
         }

         return (NbtTagValue[])arrayList.toArray(new NbtTagValue[arrayList.size()]);
      }
   }
}
