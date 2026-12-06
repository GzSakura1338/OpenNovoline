package net.optifine;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockQuartz;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.render.RenderEnv;
import net.optifine.util.ResUtils;

public class ConnectedTextures {
   private static Map[] spriteQuadMaps = null;
   private static ConnectedProperties[][] blockProperties = (ConnectedProperties[][])null;
   private static ConnectedProperties[][] tileProperties = (ConnectedProperties[][])null;
   private static boolean multipass = false;
   private static final String[] TEXT_ARRAY = new String[]{
      "", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"
   };
   private static final int[] INT_VALUE_ARRAY = new int[]{
      0,
      1,
      2,
      3,
      4,
      5,
      6,
      7,
      8,
      9,
      10,
      11,
      0,
      0,
      0,
      0,
      12,
      13,
      14,
      15,
      16,
      17,
      18,
      19,
      20,
      21,
      22,
      23,
      0,
      0,
      0,
      0,
      24,
      25,
      26,
      27,
      28,
      29,
      30,
      31,
      32,
      33,
      34,
      35,
      0,
      0,
      0,
      0,
      36,
      37,
      38,
      39,
      40,
      41,
      42,
      43,
      44,
      45,
      46,
      0,
      0,
      0,
      0,
      0
   };
   public static final IBlockState AIR_DEFAULT_STATE = Blocks.air.getDefaultState();
   private static TextureAtlasSprite emptySprite = null;
   private static final int CONSTANT_1 = 1;
   private static final int CONSTANT_0 = 0;
   private static final int CONSTANT_12 = 1;
   private static final int Z_POS_SOUTH = 3;
   private static final int CONSTANT_2 = 2;
   private static final int X_NEG_WEST = 4;
   private static final int CONSTANT_02 = 0;
   private static final int X_POS_EAST = 5;
   private static final int CONSTANT_22 = 2;

   public static TextureAtlasSprite createTextureAtlasSprite(ConnectedProperties connectedProperties, int n, TextureAtlasSprite textureAtlasSprite) {
      if (connectedProperties.method != 1) {
         return textureAtlasSprite;
      } else if (n >= 0 && n < INT_VALUE_ARRAY.length) {
         int n2 = INT_VALUE_ARRAY[n];
         TextureAtlasSprite[] textureAtlasSpriteArray = connectedProperties.tileIcons;
         return n2 >= 0 && n2 < textureAtlasSpriteArray.length ? textureAtlasSpriteArray[n2] : textureAtlasSprite;
      } else {
         return textureAtlasSprite;
      }
   }

   private static BakedQuad makeSpriteQuad(BakedQuad bakedQuad, TextureAtlasSprite textureAtlasSprite) {
      int[] nArray = (int[])bakedQuad.getVertexData().clone();
      TextureAtlasSprite sprite = bakedQuad.getSprite();

      for (int i = 0; i < 4; i++) {
         fixVertex(nArray, i, sprite, textureAtlasSprite);
      }

      return new BakedQuad(nArray, bakedQuad.getTintIndex(), bakedQuad.getFace(), textureAtlasSprite);
   }

   public static int calculateNumber(int n) {
      int n2 = n % 16;
      return n2 == 1 ? n + 2 : (n2 == 3 ? n - 2 : n);
   }

   private static TextureAtlasSprite createTextureAtlasSprite4(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, int n2, TextureAtlasSprite textureAtlasSprite
   ) {
      boolean flag = false;
      boolean flag2 = false;
      switch (n) {
         case 0:
            if (n2 == 1 || n2 == 0) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n2, textureAtlasSprite);
            flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
            break;
         case 1:
            if (n2 == 3 || n2 == 2) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
            flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n2, textureAtlasSprite);
            break;
         case 2:
            if (n2 == 5 || n2 == 4) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n2, textureAtlasSprite);
            flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
      }

      byte b;
      if (flag) {
         if (flag2) {
            b = 1;
         } else {
            b = 2;
         }
      } else if (flag2) {
         b = 0;
      } else {
         b = 3;
      }

      return connectedProperties.tileIcons[b];
   }

   private static int fixSideByAxis(int n, int n2) {
      switch (n2) {
         case 0:
            return n;
         case 1:
            switch (n) {
               case 0:
                  return 2;
               case 1:
                  return 3;
               case 2:
                  return 1;
               case 3:
                  return 0;
               default:
                  return n;
            }
         case 2:
            switch (n) {
               case 0:
                  return 4;
               case 1:
                  return 5;
               case 2:
               case 3:
               default:
                  return n;
               case 4:
                  return 1;
               case 5:
                  return 0;
            }
         default:
            return n;
      }
   }

   private static String[] getDefaultCtmPaths() {
      ArrayList arrayList = new ArrayList();
      String string = "mcpatcher/ctm/default/";
      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/glass.png"))) {
         arrayList.add(string + "glass.properties");
         arrayList.add(string + "glasspane.properties");
      }

      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/bookshelf.png"))) {
         arrayList.add(string + "bookshelf.properties");
      }

      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/sandstone_normal.png"))) {
         arrayList.add(string + "sandstone.properties");
      }

      String[] stringArray = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "silver", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };

      for (int i = 0; i < stringArray.length; i++) {
         String string2 = stringArray[i];
         if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/glass_" + string2 + ".png"))) {
            arrayList.add(string + i + "_glass_" + string2 + "/glass_" + string2 + ".properties");
            arrayList.add(string + i + "_glass_" + string2 + "/glass_pane_" + string2 + ".properties");
         }
      }

      return (String[])arrayList.toArray(new String[arrayList.size()]);
   }

   private static void updateIconEmpty(TextureMap textureMap) {
   }

   private static TextureAtlasSprite createTextureAtlasSprite(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, int n) {
      iBlockState = iBlockState.getBlock().getActualState(iBlockState, iBlockAccess, blockPos);
      IBakedModel iBakedModel = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getModelForState(iBlockState);
      if (iBakedModel == null) {
         return null;
      } else {
         EnumFacing enumFacing = getFacing(n);
         List list = iBakedModel.getFaceQuads(enumFacing);
         if (list.size() > 0) {
            BakedQuad bakedQuad = (BakedQuad)list.get(0);
            return bakedQuad.getSprite();
         } else {
            List generalQuads = iBakedModel.getGeneralQuads();

            for (int i = 0; i < generalQuads.size(); i++) {
               BakedQuad bakedQuad2 = (BakedQuad)generalQuads.get(i);
               if (bakedQuad2.getFace() == enumFacing) {
                  return bakedQuad2.getSprite();
               }
            }

            return null;
         }
      }
   }

   private static List makePropertyList(ConnectedProperties[][] connectedPropertiesArrayArray) {
      ArrayList arrayList = new ArrayList();
      if (connectedPropertiesArrayArray != null) {
         for (int i = 0; i < connectedPropertiesArrayArray.length; i++) {
            ConnectedProperties[] connectedPropertiesArray = connectedPropertiesArrayArray[i];
            ArrayList arrayList2 = null;
            if (connectedPropertiesArray != null) {
               arrayList2 = new ArrayList(Arrays.asList(connectedPropertiesArray));
            }

            arrayList.add(arrayList2);
         }
      }

      return arrayList;
   }

   private static EnumFacing getFacing(int n) {
      switch (n) {
         case 0:
            return EnumFacing.DOWN;
         case 1:
            return EnumFacing.UP;
         case 2:
            return EnumFacing.NORTH;
         case 3:
            return EnumFacing.SOUTH;
         case 4:
            return EnumFacing.WEST;
         case 5:
            return EnumFacing.EAST;
         default:
            return EnumFacing.UP;
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, int n2, TextureAtlasSprite textureAtlasSprite
   ) {
      boolean flag;
      boolean flag2;
      flag = false;
      flag2 = false;
      label43:
      switch (n) {
         case 0:
            switch (n2) {
               case 0:
               case 1:
                  return null;
               case 2:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n2, textureAtlasSprite);
                  break label43;
               case 3:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
                  break label43;
               case 4:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
                  break label43;
               case 5:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n2, textureAtlasSprite);
               default:
                  break label43;
            }
         case 1:
            switch (n2) {
               case 0:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
                  break label43;
               case 1:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
                  break label43;
               case 2:
               case 3:
                  return null;
               case 4:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
                  break label43;
               case 5:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n2, textureAtlasSprite);
               default:
                  break label43;
            }
         case 2:
            switch (n2) {
               case 0:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
                  break;
               case 1:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
                  break;
               case 2:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
                  break;
               case 3:
                  flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
                  flag2 = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n2, textureAtlasSprite);
                  break;
               case 4:
               case 5:
                  return null;
            }
      }

      byte b;
      if (flag) {
         if (flag2) {
            b = 1;
         } else {
            b = 2;
         }
      } else if (flag2) {
         b = 0;
      } else {
         b = 3;
      }

      return connectedProperties.tileIcons[b];
   }

   private static BakedQuad createBakedQuad(TextureAtlasSprite textureAtlasSprite, Block block, IBlockState iBlockState, BakedQuad bakedQuad) {
      if (spriteQuadMaps == null) {
         return bakedQuad;
      } else {
         int indexInMap = textureAtlasSprite.getIndexInMap();
         if (indexInMap >= 0 && indexInMap < spriteQuadMaps.length) {
            Map map = spriteQuadMaps[indexInMap];
            if (map == null) {
               map = new IdentityHashMap(1);
               spriteQuadMaps[indexInMap] = map;
            }

            BakedQuad bakedQuad2 = (BakedQuad)map.get(bakedQuad);
            if (bakedQuad2 == null) {
               bakedQuad2 = makeSpriteQuad(bakedQuad, textureAtlasSprite);
               map.put(bakedQuad, bakedQuad2);
            }

            return bakedQuad2;
         } else {
            return bakedQuad;
         }
      }
   }

   public static int calculateNumber(boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      return flag2 && flag
         ? (flag3 ? (flag4 ? 34 : 50) : (flag4 ? 18 : 2))
         : (
            flag2 && !flag
               ? (flag3 ? (flag4 ? 35 : 51) : (flag4 ? 19 : 3))
               : (!flag2 && flag ? (flag3 ? (flag4 ? 33 : 49) : (flag4 ? 17 : 1)) : (flag3 ? (flag4 ? 32 : 48) : (flag4 ? 16 : 0)))
         );
   }

   private static boolean detectMultipass() {
      ArrayList arrayList = new ArrayList();

      for (int i = 0; i < tileProperties.length; i++) {
         ConnectedProperties[] connectedPropertiesArray = tileProperties[i];
         if (connectedPropertiesArray != null) {
            arrayList.addAll(Arrays.asList(connectedPropertiesArray));
         }
      }

      for (int j = 0; j < blockProperties.length; j++) {
         ConnectedProperties[] connectedPropertiesArray2 = blockProperties[j];
         if (connectedPropertiesArray2 != null) {
            arrayList.addAll(Arrays.asList(connectedPropertiesArray2));
         }
      }

      ConnectedProperties[] connectedPropertiesArray3 = (ConnectedProperties[])arrayList.toArray(new ConnectedProperties[arrayList.size()]);
      HashSet hashSet = new HashSet();
      HashSet hashSet2 = new HashSet();

      for (int k = 0; k < connectedPropertiesArray3.length; k++) {
         ConnectedProperties connectedProperties = connectedPropertiesArray3[k];
         if (connectedProperties.matchTileIcons != null) {
            hashSet.addAll(Arrays.asList(connectedProperties.matchTileIcons));
         }

         if (connectedProperties.tileIcons != null) {
            hashSet2.addAll(Arrays.asList(connectedProperties.tileIcons));
         }
      }

      hashSet.retainAll(hashSet2);
      return !hashSet.isEmpty();
   }

   public static synchronized BakedQuad createBakedQuad(IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, BakedQuad bakedQuad, RenderEnv renderEnv) {
      TextureAtlasSprite sprite = bakedQuad.getSprite();
      if (sprite == null) {
         return bakedQuad;
      } else {
         Block block = iBlockState.getBlock();
         EnumFacing face = bakedQuad.getFace();
         if (block instanceof BlockPane && sprite.getIconName().startsWith("minecraft:blocks/glass_pane_top")) {
            IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.offset(bakedQuad.getFace()));
            if (iBlockState2 == iBlockState) {
               return createBakedQuad(emptySprite, block, iBlockState, bakedQuad);
            }
         }

         TextureAtlasSprite textureAtlasSprite = createTextureAtlasSprite(iBlockAccess, iBlockState, blockPos, face, sprite, renderEnv);
         return textureAtlasSprite == sprite ? bakedQuad : createBakedQuad(textureAtlasSprite, block, iBlockState, bakedQuad);
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite3(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, int n2, TextureAtlasSprite textureAtlasSprite
   ) {
      TextureAtlasSprite[] textureAtlasSpriteArray = connectedProperties.tileIcons;
      TextureAtlasSprite textureAtlasSprite2 = createTextureAtlasSprite(connectedProperties, iBlockAccess, iBlockState, blockPos, n, n2, textureAtlasSprite);
      if (textureAtlasSprite2 != null && textureAtlasSprite2 != textureAtlasSprite && textureAtlasSprite2 != textureAtlasSpriteArray[3]) {
         return textureAtlasSprite2;
      } else {
         TextureAtlasSprite textureAtlasSprite3 = createTextureAtlasSprite4(connectedProperties, iBlockAccess, iBlockState, blockPos, n, n2, textureAtlasSprite);
         return textureAtlasSprite3 == textureAtlasSpriteArray[0] ? textureAtlasSpriteArray[4] : (textureAtlasSprite3 == textureAtlasSpriteArray[1] ? textureAtlasSpriteArray[5] : (textureAtlasSprite3 == textureAtlasSpriteArray[2] ? textureAtlasSpriteArray[6] : textureAtlasSprite3));
      }
   }

   private static void addToTileList(ConnectedProperties connectedProperties, List list) {
      if (connectedProperties.matchTileIcons != null) {
         for (int i = 0; i < connectedProperties.matchTileIcons.length; i++) {
            TextureAtlasSprite textureAtlasSprite = connectedProperties.matchTileIcons[i];
            if (!(textureAtlasSprite instanceof TextureAtlasSprite)) {
               Config.warn("TextureAtlasSprite is not TextureAtlasSprite: " + textureAtlasSprite + ", name: " + textureAtlasSprite.getIconName());
            } else {
               int indexInMap = textureAtlasSprite.getIndexInMap();
               if (indexInMap < 0) {
                  Config.warn("Invalid tile ID: " + indexInMap + ", icon: " + textureAtlasSprite.getIconName());
               } else {
                  addToList(connectedProperties, list, indexInMap);
               }
            }
         }
      }
   }

   private static void addToBlockList(ConnectedProperties connectedProperties, List list) {
      if (connectedProperties.matchBlocks != null) {
         for (int i = 0; i < connectedProperties.matchBlocks.length; i++) {
            int blockId = connectedProperties.matchBlocks[i].getBlockId();
            if (blockId < 0) {
               Config.warn("Invalid block ID: " + blockId);
            } else {
               addToList(connectedProperties, list, blockId);
            }
         }
      }
   }

   private static TextureAtlasSprite getConnectedTextureRepeat(ConnectedProperties connectedProperties, BlockPos blockPos, int n) {
      if (connectedProperties.tileIcons.length == 1) {
         return connectedProperties.tileIcons[0];
      } else {
         int n2 = blockPos.getX();
         int n3 = blockPos.getY();
         int n4 = blockPos.getZ();
         int n5 = 0;
         int n6 = 0;
         switch (n) {
            case 0:
               n5 = n2;
               n6 = n4;
               break;
            case 1:
               n5 = n2;
               n6 = n4;
               break;
            case 2:
               n5 = -n2 - 1;
               n6 = -n3;
               break;
            case 3:
               n5 = n2;
               n6 = -n3;
               break;
            case 4:
               n5 = n4;
               n6 = -n3;
               break;
            case 5:
               n5 = -n4 - 1;
               n6 = -n3;
         }

         n5 %= connectedProperties.width;
         n6 %= connectedProperties.height;
         if (n5 < 0) {
            n5 += connectedProperties.width;
         }

         if (n6 < 0) {
            n6 += connectedProperties.height;
         }

         int n7 = n6 * connectedProperties.width + n5;
         return connectedProperties.tileIcons[n7];
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite2(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, int n2, TextureAtlasSprite textureAtlasSprite
   ) {
      boolean flag = false;
      switch (n) {
         case 0:
            if (n2 == 1 || n2 == 0) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n2, textureAtlasSprite);
            break;
         case 1:
            if (n2 == 3 || n2 == 2) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n2, textureAtlasSprite);
            break;
         case 2:
            if (n2 == 5 || n2 == 4) {
               return null;
            }

            flag = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n2, textureAtlasSprite);
      }

      return flag ? connectedProperties.tileIcons[0] : null;
   }

   private static TextureAtlasSprite createTextureAtlasSprite5(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, int n2, TextureAtlasSprite textureAtlasSprite
   ) {
      TextureAtlasSprite[] textureAtlasSpriteArray = connectedProperties.tileIcons;
      TextureAtlasSprite textureAtlasSprite2 = createTextureAtlasSprite4(connectedProperties, iBlockAccess, iBlockState, blockPos, n, n2, textureAtlasSprite);
      if (textureAtlasSprite2 != null && textureAtlasSprite2 != textureAtlasSprite && textureAtlasSprite2 != textureAtlasSpriteArray[3]) {
         return textureAtlasSprite2;
      } else {
         TextureAtlasSprite textureAtlasSprite3 = createTextureAtlasSprite(connectedProperties, iBlockAccess, iBlockState, blockPos, n, n2, textureAtlasSprite);
         return textureAtlasSprite3 == textureAtlasSpriteArray[0] ? textureAtlasSpriteArray[4] : (textureAtlasSprite3 == textureAtlasSpriteArray[1] ? textureAtlasSpriteArray[5] : (textureAtlasSprite3 == textureAtlasSpriteArray[2] ? textureAtlasSpriteArray[6] : textureAtlasSprite3));
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite(ConnectedProperties connectedProperties, BlockPos blockPos, int n) {
      if (connectedProperties.tileIcons.length == 1) {
         return connectedProperties.tileIcons[0];
      } else {
         int n2 = n / connectedProperties.randomLoops * connectedProperties.randomLoops;
         int n3 = Config.getRandom(blockPos, n2) & 2147483647;
         int n4 = 0;
         if (connectedProperties.weights == null) {
            n4 = n3 % connectedProperties.tileIcons.length;
         } else {
            int n5 = n3 % connectedProperties.sumAllWeights;
            int[] nArray = connectedProperties.sumWeights;

            for (int i = 0; i < nArray.length; i++) {
               if (n5 < nArray[i]) {
                  n4 = i;
                  break;
               }
            }
         }

         return connectedProperties.tileIcons[n4];
      }
   }

   private static int getQuartzAxis(int n, int n2) {
      switch (n2) {
         case 3:
            return 2;
         case 4:
            return 1;
         default:
            return 0;
      }
   }

   public static void updateIcons(TextureMap textureMap, IResourcePack iResourcePack) {
      String[] stringArray = ResUtils.collectFiles(iResourcePack, "mcpatcher/ctm/", ".properties", getDefaultCtmPaths());
      Arrays.sort(stringArray);
      List list = makePropertyList(tileProperties);
      List list2 = makePropertyList(blockProperties);

      for (int i = 0; i < stringArray.length; i++) {
         String string = stringArray[i];
         Config.handleText("ConnectedTextures: " + string);

         try {
            ResourceLocation resourceLocation = new ResourceLocation(string);
            InputStream inputStream = iResourcePack.getInputStream(resourceLocation);
            if (inputStream == null) {
               Config.warn("ConnectedTextures file not found: " + string);
            } else {
               Properties properties = new Properties();
               properties.load(inputStream);
               ConnectedProperties connectedProperties = new ConnectedProperties(properties, string);
               if (connectedProperties.isValid(string)) {
                  connectedProperties.updateIcons(textureMap);
                  addToTileList(connectedProperties, list);
                  addToBlockList(connectedProperties, list2);
               }
            }
         } catch (FileNotFoundException fileNotFoundException) {
            Config.warn("ConnectedTextures file not found: " + string);
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      blockProperties = propertyListToArray(list2);
      tileProperties = propertyListToArray(list);
      multipass = detectMultipass();
      Config.handleText("Multipass connected textures: " + multipass);
   }

   private static int calculateNumber2(int n) {
      int n2 = (n & 12) >> 2;
      switch (n2) {
         case 1:
            return 2;
         case 2:
            return 1;
         default:
            return 0;
      }
   }

   public static void updateIcons(TextureMap textureMap) {
      blockProperties = (ConnectedProperties[][])null;
      tileProperties = (ConnectedProperties[][])null;
      spriteQuadMaps = null;
      if (Config.isConnectedTextures()) {
         IResourcePack[] resourcePacks = Config.getResourcePacks();

         for (int i = resourcePacks.length - 1; i >= 0; i--) {
            IResourcePack iResourcePack = resourcePacks[i];
            updateIcons(textureMap, iResourcePack);
         }

         updateIcons(textureMap, Config.getDefaultResourcePack());
         ResourceLocation resourceLocation = new ResourceLocation("mcpatcher/ctm/default/empty");
         emptySprite = textureMap.registerSprite(resourceLocation);
         spriteQuadMaps = new Map[textureMap.getCountRegisteredSprites() + 1];
         if (blockProperties.length <= 0) {
            blockProperties = (ConnectedProperties[][])null;
         }

         if (tileProperties.length <= 0) {
            tileProperties = (ConnectedProperties[][])null;
         }
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, TextureAtlasSprite textureAtlasSprite, RenderEnv renderEnv
   ) {
      boolean[] borderFlags = renderEnv.getBorderFlags();
      switch (n) {
         case 0:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n, textureAtlasSprite);
            break;
         case 1:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n, textureAtlasSprite);
            break;
         case 2:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n, textureAtlasSprite);
            break;
         case 3:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n, textureAtlasSprite);
            break;
         case 4:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n, textureAtlasSprite);
            break;
         case 5:
            borderFlags[0] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.south(), n, textureAtlasSprite);
            borderFlags[1] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.north(), n, textureAtlasSprite);
            borderFlags[2] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down(), n, textureAtlasSprite);
            borderFlags[3] = checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up(), n, textureAtlasSprite);
      }

      int n2 = 0;
      if (borderFlags[0] & !borderFlags[1] & !borderFlags[2] & !borderFlags[3]) {
         n2 = 3;
      } else if (!borderFlags[0] & borderFlags[1] & !borderFlags[2] & !borderFlags[3]) {
         n2 = 1;
      } else if (!borderFlags[0] & !borderFlags[1] & borderFlags[2] & !borderFlags[3]) {
         n2 = 12;
      } else if (!borderFlags[0] & !borderFlags[1] & !borderFlags[2] & borderFlags[3]) {
         n2 = 36;
      } else if (borderFlags[0] & borderFlags[1] & !borderFlags[2] & !borderFlags[3]) {
         n2 = 2;
      } else if (!borderFlags[0] & !borderFlags[1] & borderFlags[2] & borderFlags[3]) {
         n2 = 24;
      } else if (borderFlags[0] & !borderFlags[1] & borderFlags[2] & !borderFlags[3]) {
         n2 = 15;
      } else if (borderFlags[0] & !borderFlags[1] & !borderFlags[2] & borderFlags[3]) {
         n2 = 39;
      } else if (!borderFlags[0] & borderFlags[1] & borderFlags[2] & !borderFlags[3]) {
         n2 = 13;
      } else if (!borderFlags[0] & borderFlags[1] & !borderFlags[2] & borderFlags[3]) {
         n2 = 37;
      } else if (!borderFlags[0] & borderFlags[1] & borderFlags[2] & borderFlags[3]) {
         n2 = 25;
      } else if (borderFlags[0] & !borderFlags[1] & borderFlags[2] & borderFlags[3]) {
         n2 = 27;
      } else if (borderFlags[0] & borderFlags[1] & !borderFlags[2] & borderFlags[3]) {
         n2 = 38;
      } else if (borderFlags[0] & borderFlags[1] & borderFlags[2] & !borderFlags[3]) {
         n2 = 14;
      } else if (borderFlags[0] & borderFlags[1] & borderFlags[2] & borderFlags[3]) {
         n2 = 26;
      }

      if (n2 == 0) {
         return connectedProperties.tileIcons[n2];
      } else if (!Config.isConnectedTexturesFancy()) {
         return connectedProperties.tileIcons[n2];
      } else {
         switch (n) {
            case 0:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().north(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().north(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().south(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().south(), n, textureAtlasSprite);
               break;
            case 1:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().south(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().south(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().north(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().north(), n, textureAtlasSprite);
               break;
            case 2:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().down(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().down(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().up(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().up(), n, textureAtlasSprite);
               break;
            case 3:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().down(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().down(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.east().up(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.west().up(), n, textureAtlasSprite);
               break;
            case 4:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down().south(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down().north(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up().south(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up().north(), n, textureAtlasSprite);
               break;
            case 5:
               borderFlags[0] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down().north(), n, textureAtlasSprite);
               borderFlags[1] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.down().south(), n, textureAtlasSprite);
               borderFlags[2] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up().north(), n, textureAtlasSprite);
               borderFlags[3] = !checkConnectedProperties(connectedProperties, iBlockAccess, iBlockState, blockPos.up().south(), n, textureAtlasSprite);
         }

         if (n2 == 13 && borderFlags[0]) {
            n2 = 4;
         } else if (n2 == 15 && borderFlags[1]) {
            n2 = 5;
         } else if (n2 == 37 && borderFlags[2]) {
            n2 = 16;
         } else if (n2 == 39 && borderFlags[3]) {
            n2 = 17;
         } else if (n2 == 14 && borderFlags[0] && borderFlags[1]) {
            n2 = 7;
         } else if (n2 == 25 && borderFlags[0] && borderFlags[2]) {
            n2 = 6;
         } else if (n2 == 27 && borderFlags[3] && borderFlags[1]) {
            n2 = 19;
         } else if (n2 == 38 && borderFlags[3] && borderFlags[2]) {
            n2 = 18;
         } else if (n2 == 14 && !borderFlags[0] && borderFlags[1]) {
            n2 = 31;
         } else if (n2 == 25 && borderFlags[0] && !borderFlags[2]) {
            n2 = 30;
         } else if (n2 == 27 && !borderFlags[3] && borderFlags[1]) {
            n2 = 41;
         } else if (n2 == 38 && borderFlags[3] && !borderFlags[2]) {
            n2 = 40;
         } else if (n2 == 14 && borderFlags[0] && !borderFlags[1]) {
            n2 = 29;
         } else if (n2 == 25 && !borderFlags[0] && borderFlags[2]) {
            n2 = 28;
         } else if (n2 == 27 && borderFlags[3] && !borderFlags[1]) {
            n2 = 43;
         } else if (n2 == 38 && !borderFlags[3] && borderFlags[2]) {
            n2 = 42;
         } else if (n2 == 26 && borderFlags[0] && borderFlags[1] && borderFlags[2] && borderFlags[3]) {
            n2 = 46;
         } else if (n2 == 26 && !borderFlags[0] && borderFlags[1] && borderFlags[2] && borderFlags[3]) {
            n2 = 9;
         } else if (n2 == 26 && borderFlags[0] && !borderFlags[1] && borderFlags[2] && borderFlags[3]) {
            n2 = 21;
         } else if (n2 == 26 && borderFlags[0] && borderFlags[1] && !borderFlags[2] && borderFlags[3]) {
            n2 = 8;
         } else if (n2 == 26 && borderFlags[0] && borderFlags[1] && borderFlags[2] && !borderFlags[3]) {
            n2 = 20;
         } else if (n2 == 26 && borderFlags[0] && borderFlags[1] && !borderFlags[2] && !borderFlags[3]) {
            n2 = 11;
         } else if (n2 == 26 && !borderFlags[0] && !borderFlags[1] && borderFlags[2] && borderFlags[3]) {
            n2 = 22;
         } else if (n2 == 26 && !borderFlags[0] && borderFlags[1] && !borderFlags[2] && borderFlags[3]) {
            n2 = 23;
         } else if (n2 == 26 && borderFlags[0] && !borderFlags[1] && borderFlags[2] && !borderFlags[3]) {
            n2 = 10;
         } else if (n2 == 26 && borderFlags[0] && !borderFlags[1] && !borderFlags[2] && borderFlags[3]) {
            n2 = 34;
         } else if (n2 == 26 && !borderFlags[0] && borderFlags[1] && borderFlags[2] && !borderFlags[3]) {
            n2 = 35;
         } else if (n2 == 26 && borderFlags[0] && !borderFlags[1] && !borderFlags[2] && !borderFlags[3]) {
            n2 = 32;
         } else if (n2 == 26 && !borderFlags[0] && borderFlags[1] && !borderFlags[2] && !borderFlags[3]) {
            n2 = 33;
         } else if (n2 == 26 && !borderFlags[0] && !borderFlags[1] && borderFlags[2] && !borderFlags[3]) {
            n2 = 44;
         } else if (n2 == 26 && !borderFlags[0] && !borderFlags[1] && !borderFlags[2] && borderFlags[3]) {
            n2 = 45;
         }

         return connectedProperties.tileIcons[n2];
      }
   }

   private static TextureAtlasSprite createTextureAtlasSprite(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, BlockStateBase blockStateBase, BlockPos blockPos, int n, TextureAtlasSprite textureAtlasSprite, RenderEnv renderEnv
   ) {
      int n2 = 0;
      int metadata = blockStateBase.getMetadata();
      int n4 = metadata;
      Block block = blockStateBase.getBlock();
      if (block instanceof BlockRotatedPillar) {
         n2 = calculateNumber2(metadata);
         if (connectedProperties.getMetadataMax() <= 3) {
            n4 = metadata & 3;
         }
      }

      if (block instanceof BlockQuartz) {
         n2 = getQuartzAxis(n, metadata);
         if (connectedProperties.getMetadataMax() <= 2 && n4 > 2) {
            n4 = 2;
         }
      }

      if (!connectedProperties.matchesBlock(blockStateBase.getBlockId(), n4)) {
         return null;
      } else {
         if (n >= 0 && connectedProperties.faces != 63) {
            int n5 = n;
            if (n2 != 0) {
               n5 = fixSideByAxis(n, n2);
            }

            if ((1 << n5 & connectedProperties.faces) == 0) {
               return null;
            }
         }

         int n6 = blockPos.getY();
         if (n6 >= connectedProperties.symmetry && n6 <= connectedProperties.tintIndex) {
            if (connectedProperties.biomes != null) {
               BiomeGenBase biomeGenBase = iBlockAccess.getBiomeGenForCoords(blockPos);
               if (!connectedProperties.matchesBiome(biomeGenBase)) {
                  return null;
               }
            }

            switch (connectedProperties.method) {
               case 1:
                  return createTextureAtlasSprite(connectedProperties, iBlockAccess, (IBlockState)blockStateBase, blockPos, n, textureAtlasSprite, renderEnv);
               case 2:
                  return createTextureAtlasSprite(connectedProperties, iBlockAccess, blockStateBase, blockPos, n2, n, textureAtlasSprite);
               case 3:
                  return createTextureAtlasSprite2(connectedProperties, iBlockAccess, blockStateBase, blockPos, n2, n, textureAtlasSprite);
               case 4:
                  return createTextureAtlasSprite(connectedProperties, blockPos, n);
               case 5:
                  return getConnectedTextureRepeat(connectedProperties, blockPos, n);
               case 6:
                  return createTextureAtlasSprite4(connectedProperties, iBlockAccess, blockStateBase, blockPos, n2, n, textureAtlasSprite);
               case 7:
                  return connectedProperties.tileIcons[0];
               case 8:
                  return createTextureAtlasSprite3(connectedProperties, iBlockAccess, blockStateBase, blockPos, n2, n, textureAtlasSprite);
               case 9:
                  return createTextureAtlasSprite5(connectedProperties, iBlockAccess, blockStateBase, blockPos, n2, n, textureAtlasSprite);
               default:
                  return null;
            }
         } else {
            return null;
         }
      }
   }

   public static TextureAtlasSprite createTextureAtlasSprite(
      IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, EnumFacing enumFacing, TextureAtlasSprite textureAtlasSprite, boolean flag, RenderEnv renderEnv
   ) {
      iBlockState.getBlock();
      if (!(iBlockState instanceof BlockStateBase)) {
         return textureAtlasSprite;
      } else {
         BlockStateBase blockStateBase = (BlockStateBase)iBlockState;
         if (tileProperties != null) {
            int indexInMap = textureAtlasSprite.getIndexInMap();
            if (indexInMap >= 0 && indexInMap < tileProperties.length) {
               ConnectedProperties[] connectedPropertiesArray = tileProperties[indexInMap];
               if (connectedPropertiesArray != null) {
                  int n = getSide(enumFacing);

                  for (int i = 0; i < connectedPropertiesArray.length; i++) {
                     ConnectedProperties connectedProperties = connectedPropertiesArray[i];
                     if (connectedProperties != null && connectedProperties.matchesBlockId(blockStateBase.getBlockId())) {
                        TextureAtlasSprite textureAtlasSprite2 = createTextureAtlasSprite(connectedProperties, iBlockAccess, blockStateBase, blockPos, n, textureAtlasSprite, renderEnv);
                        if (textureAtlasSprite2 != null) {
                           return textureAtlasSprite2;
                        }
                     }
                  }
               }
            }
         }

         if (blockProperties != null && flag) {
            int blockId = renderEnv.getBlockId();
            if (blockId >= 0 && blockId < blockProperties.length) {
               ConnectedProperties[] connectedPropertiesArray2 = blockProperties[blockId];
               if (connectedPropertiesArray2 != null) {
                  int n4 = getSide(enumFacing);

                  for (int j = 0; j < connectedPropertiesArray2.length; j++) {
                     ConnectedProperties connectedProperties2 = connectedPropertiesArray2[j];
                     if (connectedProperties2 != null && connectedProperties2.matchesIcon(textureAtlasSprite)) {
                        TextureAtlasSprite textureAtlasSprite3 = createTextureAtlasSprite(connectedProperties2, iBlockAccess, blockStateBase, blockPos, n4, textureAtlasSprite, renderEnv);
                        if (textureAtlasSprite3 != null) {
                           return textureAtlasSprite3;
                        }
                     }
                  }
               }
            }
         }

         return textureAtlasSprite;
      }
   }

   private static ConnectedProperties[][] propertyListToArray(List list) {
      ConnectedProperties[][] connectedPropertiesArrayArray = new ConnectedProperties[list.size()][];

      for (int i = 0; i < list.size(); i++) {
         List list2 = (List)list.get(i);
         if (list2 != null) {
            ConnectedProperties[] connectedPropertiesArray = (ConnectedProperties[])list2.toArray(new ConnectedProperties[list2.size()]);
            connectedPropertiesArrayArray[i] = connectedPropertiesArray;
         }
      }

      return connectedPropertiesArrayArray;
   }

   private static void fixVertex(int[] nArray, int n, TextureAtlasSprite textureAtlasSprite, TextureAtlasSprite textureAtlasSprite2) {
      int n2 = nArray.length / 4;
      int n3 = n2 * n;
      float f = Float.intBitsToFloat(nArray[n3 + 4]);
      float f2 = Float.intBitsToFloat(nArray[n3 + 4 + 1]);
      double d = textureAtlasSprite.getSpriteU16(f);
      double d2 = textureAtlasSprite.getSpriteV16(f2);
      nArray[n3 + 4] = Float.floatToRawIntBits(textureAtlasSprite2.getInterpolatedU(d));
      nArray[n3 + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite2.getInterpolatedV(d2));
   }

   private static boolean checkConnectedProperties(
      ConnectedProperties connectedProperties, IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, int n, TextureAtlasSprite textureAtlasSprite
   ) {
      IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos);
      if (iBlockState == iBlockState2) {
         return true;
      } else if (connectedProperties.connect == 2) {
         if (iBlockState2 == null) {
            return false;
         } else if (iBlockState2 == AIR_DEFAULT_STATE) {
            return false;
         } else {
            TextureAtlasSprite textureAtlasSprite2 = createTextureAtlasSprite(iBlockAccess, blockPos, iBlockState2, n);
            return textureAtlasSprite2 == textureAtlasSprite;
         }
      } else {
         return connectedProperties.connect == 3
            ? (iBlockState2 == null ? false : (iBlockState2 == AIR_DEFAULT_STATE ? false : iBlockState2.getBlock().getMaterial() == iBlockState.getBlock().getMaterial()))
            : false;
      }
   }

   public static int getSide(EnumFacing enumFacing) {
      if (enumFacing == null) {
         return -1;
      } else {
         switch (ConnectedTextures.SwitchMap1.$SwitchMap$net$minecraft$util$EnumFacing[enumFacing.ordinal()]) {
            case 1:
               return 0;
            case 2:
               return 1;
            case 3:
               return 5;
            case 4:
               return 4;
            case 5:
               return 2;
            case 6:
               return 3;
            default:
               return -1;
         }
      }
   }

   private static void addToList(ConnectedProperties connectedProperties, List list, int n) {
      while (n >= list.size()) {
         list.add(null);
      }

      List list2 = (List)list.get(n);
      if (list2 == null) {
         list2 = new ArrayList();
         list.set(n, list2);
      }

      list2.add(connectedProperties);
   }

   private static TextureAtlasSprite createTextureAtlasSprite(
      IBlockAccess iBlockAccess, IBlockState iBlockState, BlockPos blockPos, EnumFacing enumFacing, TextureAtlasSprite textureAtlasSprite, RenderEnv renderEnv
   ) {
      TextureAtlasSprite textureAtlasSprite2 = createTextureAtlasSprite(iBlockAccess, iBlockState, blockPos, enumFacing, textureAtlasSprite, true, renderEnv);
      if (!multipass) {
         return textureAtlasSprite2;
      } else if (textureAtlasSprite2 == textureAtlasSprite) {
         return textureAtlasSprite2;
      } else {
         TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprite2;

         for (int i = 0; i < 3; i++) {
            TextureAtlasSprite textureAtlasSprite4 = createTextureAtlasSprite(iBlockAccess, iBlockState, blockPos, enumFacing, textureAtlasSprite3, false, renderEnv);
            if (textureAtlasSprite4 == textureAtlasSprite3) {
               break;
            }

            textureAtlasSprite3 = textureAtlasSprite4;
         }

         return textureAtlasSprite3;
      }
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$net$minecraft$util$EnumFacing = new int[EnumFacing.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.DOWN.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.UP.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.EAST.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.WEST.ordinal()] = 4;
         } catch (NoSuchFieldError noSuchFieldError4) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.NORTH.ordinal()] = 5;
         } catch (NoSuchFieldError noSuchFieldError5) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.SOUTH.ordinal()] = 6;
         } catch (NoSuchFieldError noSuchFieldError6) {
         }
      }
   }
}
