package net.optifine;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;

public class NaturalTextures {
   private static NaturalProperties[] propertiesByIndex = new NaturalProperties[0];

   public static BakedQuad getNaturalTexture(BlockPos blockPos, BakedQuad bakedQuad) {
      TextureAtlasSprite sprite = bakedQuad.getSprite();
      if (sprite == null) {
         return bakedQuad;
      } else {
         NaturalProperties naturalProperties = getNaturalProperties(sprite);
         if (naturalProperties == null) {
            return bakedQuad;
         } else {
            int n = ConnectedTextures.getSide(bakedQuad.getFace());
            int n2 = Config.getRandom(blockPos, n);
            int n3 = 0;
            boolean flag = false;
            if (naturalProperties.rotation > 1) {
               n3 = n2 & 3;
            }

            if (naturalProperties.rotation == 2) {
               n3 = n3 / 2 * 2;
            }

            if (naturalProperties.flip) {
               flag = (n2 & 4) != 0;
            }

            return naturalProperties.getQuad(bakedQuad, n3, flag);
         }
      }
   }

   public static NaturalProperties getNaturalProperties(TextureAtlasSprite textureAtlasSprite) {
      if (!(textureAtlasSprite instanceof TextureAtlasSprite)) {
         return null;
      } else {
         int indexInMap = textureAtlasSprite.getIndexInMap();
         return indexInMap >= 0 && indexInMap < propertiesByIndex.length ? propertiesByIndex[indexInMap] : null;
      }
   }

   public static void update() {
      propertiesByIndex = new NaturalProperties[0];
      if (Config.isNaturalTextures()) {
         String string = "optifine/natural.properties";

         try {
            ResourceLocation resourceLocation = new ResourceLocation(string);
            if (!Config.hasResource(resourceLocation)) {
               Config.handleText("NaturalTextures: configuration \"" + string + "\" not found");
               return;
            }

            boolean flag = Config.isFromDefaultResourcePack(resourceLocation);
            InputStream inputStream = Config.getResourceStream(resourceLocation);
            ArrayList arrayList = new ArrayList(256);
            String string2 = Config.readInputStream(inputStream, "ASCII");
            inputStream.close();
            String[] stringArray = Config.tokenize(string2, "\n\r");
            if (flag) {
               Config.handleText("Natural Textures: Parsing default configuration \"" + string + "\"");
               Config.handleText("Natural Textures: Valid only for textures from default resource pack");
            } else {
               Config.handleText("Natural Textures: Parsing configuration \"" + string + "\"");
            }

            TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();

            for (int i = 0; i < stringArray.length; i++) {
               String string3 = stringArray[i].trim();
               if (!string3.startsWith("#")) {
                  String[] stringArray2 = Config.tokenize(string3, "=");
                  if (stringArray2.length != 2) {
                     Config.warn("Natural Textures: Invalid \"" + string + "\" line: " + string3);
                  } else {
                     String string4 = stringArray2[0].trim();
                     String string5 = stringArray2[1].trim();
                     TextureAtlasSprite textureAtlasSprite = textureMapBlocks.getSpriteSafe("minecraft:blocks/" + string4);
                     if (textureAtlasSprite == null) {
                        Config.warn("Natural Textures: Texture not found: \"" + string + "\" line: " + string3);
                     } else {
                        int indexInMap = textureAtlasSprite.getIndexInMap();
                        if (indexInMap < 0) {
                           Config.warn("Natural Textures: Invalid \"" + string + "\" line: " + string3);
                        } else {
                           if (flag && !Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/" + string4 + ".png"))) {
                              return;
                           }

                           NaturalProperties naturalProperties = new NaturalProperties(string5);
                           if (naturalProperties.isValid()) {
                              while (arrayList.size() <= indexInMap) {
                                 arrayList.add(null);
                              }

                              arrayList.set(indexInMap, naturalProperties);
                              Config.handleText("NaturalTextures: " + string4 + " = " + string5);
                           }
                        }
                     }
                  }
               }
            }

            propertiesByIndex = (NaturalProperties[])arrayList.toArray(new NaturalProperties[arrayList.size()]);
         } catch (FileNotFoundException fileNotFoundException) {
            Config.warn("NaturalTextures: configuration \"" + string + "\" not found");
            return;
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }
}
