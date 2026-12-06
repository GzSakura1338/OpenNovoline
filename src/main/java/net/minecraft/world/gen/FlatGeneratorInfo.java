package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

public class FlatGeneratorInfo {
   private int biomeToUse;
   private final Map<String, Map<String, String>> worldFeatures;
   private final List<FlatLayerInfo> flatLayers = Lists.<FlatLayerInfo>newArrayList();

   public Map<String, Map<String, String>> getWorldFeatures() {
      return this.worldFeatures;
   }

   public FlatGeneratorInfo() {
      this.worldFeatures = Maps.<String, Map<String, String>>newHashMap();
   }

   public static FlatGeneratorInfo getDefaultFlatGenerator() {
      FlatGeneratorInfo flatGeneratorInfo = new FlatGeneratorInfo();
      flatGeneratorInfo.setBiome(BiomeGenBase.plains.biomeID);
      flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(1, Blocks.bedrock));
      flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(2, Blocks.dirt));
      flatGeneratorInfo.getFlatLayers().add(new FlatLayerInfo(1, Blocks.grass));
      flatGeneratorInfo.updateLayerYValues();
      flatGeneratorInfo.getWorldFeatures().put("village", Maps.newHashMap());
      return flatGeneratorInfo;
   }

   private static FlatLayerInfo parseLayer(int n, String string, int n2) {
      String[] stringArray = n >= 3 ? string.split("\\*", 2) : string.split("x", 2);
      int n3 = 1;
      int n4 = 0;
      if (stringArray.length == 2) {
         try {
            n3 = Integer.parseInt(stringArray[0]);
            if (n2 + n3 >= 256) {
               n3 = 256 - n2;
            }

            if (n3 < 0) {
               n3 = 0;
            }
         } catch (Throwable throwable) {
            return null;
         }
      }

      Block block;
      try {
         String string2 = stringArray[stringArray.length - 1];
         if (n < 3) {
            stringArray = string2.split(":", 2);
            if (stringArray.length > 1) {
               n4 = Integer.parseInt(stringArray[1]);
            }

            block = Block.getBlockById(Integer.parseInt(stringArray[0]));
         } else {
            stringArray = string2.split(":", 3);
            block = stringArray.length > 1 ? Block.getBlockFromName(stringArray[0] + ":" + stringArray[1]) : null;
            if (block != null) {
               n4 = stringArray.length > 2 ? Integer.parseInt(stringArray[2]) : 0;
            } else {
               block = Block.getBlockFromName(stringArray[0]);
               if (block != null) {
                  n4 = stringArray.length > 1 ? Integer.parseInt(stringArray[1]) : 0;
               }
            }

            if (block == null) {
               return null;
            }
         }

         if (block == Blocks.air) {
            n4 = 0;
         }

         if (n4 < 0 || n4 > 15) {
            n4 = 0;
         }
      } catch (Throwable throwable2) {
         return null;
      }

      FlatLayerInfo flatLayerInfo = new FlatLayerInfo(n, n3, block, n4);
      flatLayerInfo.setMinY(n2);
      return flatLayerInfo;
   }

   public static FlatGeneratorInfo createFlatGeneratorFromString(String string) {
      if (string == null) {
         return getDefaultFlatGenerator();
      } else {
         String[] stringArray = string.split(";", -1);
         int n = stringArray.length == 1 ? 0 : MathHelper.parseIntWithDefault(stringArray[0], 0);
         if (n >= 0 && n <= 3) {
            FlatGeneratorInfo flatGeneratorInfo = new FlatGeneratorInfo();
            int n2 = stringArray.length == 1 ? 0 : 1;
            List list = parseLayers(n, stringArray[n2++]);
            if (list != null && !list.isEmpty()) {
               flatGeneratorInfo.getFlatLayers().addAll(list);
               flatGeneratorInfo.updateLayerYValues();
               int n3 = BiomeGenBase.plains.biomeID;
               if (n > 0 && stringArray.length > n2) {
                  n3 = MathHelper.parseIntWithDefault(stringArray[n2++], n3);
               }

               flatGeneratorInfo.setBiome(n3);
               if (n > 0 && stringArray.length > n2) {
                  String[] stringArray2 = stringArray[n2].toLowerCase().split(",");

                  for (String string2 : stringArray2) {
                     String[] stringArray3 = string2.split("\\(", 2);
                     HashMap hashMap = Maps.newHashMap();
                     if (!stringArray3[0].isEmpty()) {
                        flatGeneratorInfo.getWorldFeatures().put(stringArray3[0], hashMap);
                        if (stringArray3.length > 1 && stringArray3[1].endsWith(")") && stringArray3[1].length() > 1) {
                           String[] stringArray4 = stringArray3[1].substring(0, stringArray3[1].length() - 1).split(" ");

                           for (String string3 : stringArray4) {
                              String[] stringArray5 = string3.split("=", 2);
                              if (stringArray5.length == 2) {
                                 hashMap.put(stringArray5[0], stringArray5[1]);
                              }
                           }
                        }
                     }
                  }
               } else {
                  flatGeneratorInfo.getWorldFeatures().put("village", Maps.newHashMap());
               }

               return flatGeneratorInfo;
            } else {
               return getDefaultFlatGenerator();
            }
         } else {
            return getDefaultFlatGenerator();
         }
      }
   }

   public int getBiome() {
      return this.biomeToUse;
   }

   public String toString() {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(3);
      stringBuilder.append(";");

      for (int i = 0; i < this.flatLayers.size(); i++) {
         if (i > 0) {
            stringBuilder.append(",");
         }

         stringBuilder.append(((FlatLayerInfo)this.flatLayers.get(i)).toString());
      }

      stringBuilder.append(";");
      stringBuilder.append(this.biomeToUse);
      if (!this.worldFeatures.isEmpty()) {
         stringBuilder.append(";");
         int n = 0;

         for (Entry entry : this.worldFeatures.entrySet()) {
            if (n++ > 0) {
               stringBuilder.append(",");
            }

            stringBuilder.append(((String)entry.getKey()).toLowerCase());
            Map map = (Map)entry.getValue();
            if (!map.isEmpty()) {
               stringBuilder.append("(");
               int n2 = 0;

               for (Entry entry2 : (Iterable<Entry>) (map.entrySet())) {
                  if (n2++ > 0) {
                     stringBuilder.append(" ");
                  }

                  stringBuilder.append((String)entry2.getKey());
                  stringBuilder.append("=");
                  stringBuilder.append((String)entry2.getValue());
               }

               stringBuilder.append(")");
            }
         }
      } else {
         stringBuilder.append(";");
      }

      return stringBuilder.toString();
   }

   public void setBiome(int n) {
      this.biomeToUse = n;
   }

   public void updateLayerYValues() {
      int n = 0;

      for (FlatLayerInfo flatLayerInfo : this.flatLayers) {
         flatLayerInfo.setMinY(n);
         n += flatLayerInfo.getLayerCount();
      }
   }

   public List<FlatLayerInfo> getFlatLayers() {
      return this.flatLayers;
   }

   private static List<FlatLayerInfo> parseLayers(int n, String string) {
      if (string != null && string.length() >= 1) {
         ArrayList arrayList = Lists.newArrayList();
         String[] stringArray = string.split(",");
         int n2 = 0;

         for (String string2 : stringArray) {
            FlatLayerInfo flatLayerInfo = parseLayer(n, string2, n2);
            if (flatLayerInfo == null) {
               return null;
            }

            arrayList.add(flatLayerInfo);
            n2 += flatLayerInfo.getLayerCount();
         }

         return arrayList;
      } else {
         return null;
      }
   }
}
