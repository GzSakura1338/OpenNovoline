package net.optifine.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.biome.BiomeGenBase;
import net.optifine.ConnectedProperties;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ConnectedParser {
   private static final MatchBlock[] MATCH_BLOCK_ARRAY = new MatchBlock[0];
   private String context = null;

   public static Comparable getPropertyValue(String string, Collection collection) {
      for (Object object : collection) {
         if (String.valueOf(object).equals(string)) {
            return (Comparable)object;
         }
      }

      return null;
   }

   public void warn(String string) {
      Config.warn("" + this.context + ": " + string);
   }

   public int[] parseIntList(String string) {
      if (string == null) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();
         String[] stringArray = Config.tokenize(string, " ,");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.contains("-")) {
               String[] stringArray2 = Config.tokenize(string2, "-");
               if (stringArray2.length != 2) {
                  this.warn("Invalid interval: " + string2 + ", when parsing: " + string);
               } else {
                  int n = Config.parseInt(stringArray2[0], -1);
                  int n2 = Config.parseInt(stringArray2[1], -1);
                  if (n >= 0 && n2 >= 0 && n <= n2) {
                     for (int j = n; j <= n2; j++) {
                        arrayList.add(j);
                     }
                  } else {
                     this.warn("Invalid interval: " + string2 + ", when parsing: " + string);
                  }
               }
            } else {
               int n3 = Config.parseInt(string2, -1);
               if (n3 < 0) {
                  this.warn("Invalid number: " + string2 + ", when parsing: " + string);
               } else {
                  arrayList.add(n3);
               }
            }
         }

         int[] nArray = new int[arrayList.size()];

         for (int k = 0; k < nArray.length; k++) {
            nArray[k] = (Integer)arrayList.get(k);
         }

         return nArray;
      }
   }

   public EnumFacing parseFace(String string) {
      string = string.toLowerCase();
      if (string.equals("bottom") || string.equals("down")) {
         return EnumFacing.DOWN;
      } else if (string.equals("top") || string.equals("up")) {
         return EnumFacing.UP;
      } else if (string.equals("north")) {
         return EnumFacing.NORTH;
      } else if (string.equals("south")) {
         return EnumFacing.SOUTH;
      } else if (string.equals("east")) {
         return EnumFacing.EAST;
      } else if (string.equals("west")) {
         return EnumFacing.WEST;
      } else {
         Config.warn("Unknown face: " + string);
         return null;
      }
   }

   public static Comparable parsePropertyValue(IProperty iProperty, String string) {
      Class valueClass = iProperty.getValueClass();
      Comparable comparable = parseValue(string, valueClass);
      if (comparable == null) {
         Collection allowedValues = iProperty.getAllowedValues();
         comparable = getPropertyValue(string, allowedValues);
      }

      return comparable;
   }

   public int[] parseBlockMetadatas(Block block, String[] stringArray) {
      if (stringArray.length <= 0) {
         return null;
      } else {
         String string = stringArray[0];
         if (this.startsWithDigit(string)) {
            return this.parseIntList(string);
         } else {
            IBlockState defaultState = block.getDefaultState();
            Collection propertyNames = defaultState.getPropertyNames();
            HashMap hashMap = new HashMap();

            for (int i = 0; i < stringArray.length; i++) {
               String string2 = stringArray[i];
               if (string2.length() > 0) {
                  String[] stringArray2 = Config.tokenize(string2, "=");
                  if (stringArray2.length != 2) {
                     this.warn("Invalid block property: " + string2);
                     return null;
                  }

                  String string3 = stringArray2[0];
                  String string4 = stringArray2[1];
                  IProperty iProperty = ConnectedProperties.getProperty(string3, propertyNames);
                  if (iProperty == null) {
                     this.warn("Property not found: " + string3 + ", block: " + block);
                     return null;
                  }

                  List list = (List)hashMap.get(string3);
                  if (list == null) {
                     list = new ArrayList();
                     hashMap.put(iProperty, list);
                  }

                  String[] stringArray3 = Config.tokenize(string4, ",");

                  for (String string5 : stringArray3) {
                     Comparable comparable = parsePropertyValue(iProperty, string5);
                     if (comparable == null) {
                        this.warn("Property value not found: " + string5 + ", property: " + string3 + ", block: " + block);
                        return null;
                     }

                     list.add(comparable);
                  }
               }
            }

            if (hashMap.isEmpty()) {
               return null;
            } else {
               ArrayList arrayList = new ArrayList();

               for (int j = 0; j < 16; j++) {
                  int n = j;

                  try {
                     IBlockState iBlockState = this.getStateFromMeta(block, n);
                     if (this.matchState(iBlockState, hashMap)) {
                        arrayList.add(n);
                     }
                  } catch (IllegalArgumentException illegalArgumentException) {
                  }
               }

               if (arrayList.size() == 16) {
                  return null;
               } else {
                  int[] nArray = new int[arrayList.size()];

                  for (int k = 0; k < nArray.length; k++) {
                     nArray[k] = (Integer)arrayList.get(k);
                  }

                  return nArray;
               }
            }
         }
      }
   }

   public void dbg(String string) {
      Config.handleText("" + this.context + ": " + string);
   }

   public BiomeGenBase findBiome(String string) {
      string = string.toLowerCase();
      if (string.equals("nether")) {
         return BiomeGenBase.hell;
      } else {
         BiomeGenBase[] biomeGenArray = BiomeGenBase.getBiomeGenArray();

         for (int i = 0; i < biomeGenArray.length; i++) {
            BiomeGenBase biomeGenBase = biomeGenArray[i];
            if (biomeGenBase != null) {
               String string2 = biomeGenBase.biomeName.replace(" ", "").toLowerCase();
               if (string2.equals(string)) {
                  return biomeGenBase;
               }
            }
         }

         return null;
      }
   }

   public int calculateNumber(String string) {
      if (string == null) {
         return -1;
      } else {
         int n = Config.parseInt(string, -1);
         if (n < 0) {
            this.warn("Invalid number: " + string);
         }

         return n;
      }
   }

   private RangeInt parseRangeInt(String string) {
      if (string == null) {
         return null;
      } else if (string.indexOf(45) >= 0) {
         String[] stringArray = Config.tokenize(string, "-");
         if (stringArray.length != 2) {
            this.warn("Invalid range: " + string);
            return null;
         } else {
            int n = Config.parseInt(stringArray[0], -1);
            int n2 = Config.parseInt(stringArray[1], -1);
            if (n >= 0 && n2 >= 0) {
               return new RangeInt(n, n2);
            } else {
               this.warn("Invalid range: " + string);
               return null;
            }
         }
      } else {
         int n3 = Config.parseInt(string, -1);
         if (n3 < 0) {
            this.warn("Invalid integer: " + string);
            return null;
         } else {
            return new RangeInt(n3, n3);
         }
      }
   }

   public boolean startsWithDigit(String string) {
      if (string == null) {
         return false;
      } else if (string.length() < 1) {
         return false;
      } else {
         char c = string.charAt(0);
         return Character.isDigit(c);
      }
   }

   public MatchBlock[] parseMatchBlocks(String string) {
      if (string == null) {
         return null;
      } else {
         ArrayList arrayList = new ArrayList();
         String[] stringArray = Config.tokenize(string, " ");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            MatchBlock[] matchBlockArray = this.parseMatchBlock(string2);
            if (matchBlockArray == null) {
               return MATCH_BLOCK_ARRAY;
            }

            arrayList.addAll(Arrays.asList(matchBlockArray));
         }

         return (MatchBlock[])arrayList.toArray(new MatchBlock[arrayList.size()]);
      }
   }

   public String parseName(String string) {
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

   public ConnectedParser(String context) {
      this.context = context;
   }

   public RangeListInt parseRangeListInt(String string) {
      if (string == null) {
         return null;
      } else {
         RangeListInt rangeListInt = new RangeListInt();
         String[] stringArray = Config.tokenize(string, " ,");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            RangeInt rangeInt = this.parseRangeInt(string2);
            if (rangeInt == null) {
               return null;
            }

            rangeListInt.addRange(rangeInt);
         }

         return rangeListInt;
      }
   }

   public int parseInt(String string, int n) {
      if (string == null) {
         return n;
      } else {
         int n2 = Config.parseInt(string, -1);
         if (n2 < 0) {
            this.warn("Invalid number: " + string);
            return n;
         } else {
            return n2;
         }
      }
   }

   public Block[] parseBlockPart(String string, String string2) {
      if (this.startsWithDigit(string2)) {
         int[] nArray = this.parseIntList(string2);
         if (nArray == null) {
            return null;
         } else {
            Block[] blockArray = new Block[nArray.length];

            for (int i = 0; i < nArray.length; i++) {
               int n = nArray[i];
               Block block = Block.getBlockById(n);
               if (block == null) {
                  this.warn("Block not found for id: " + n);
                  return null;
               }

               blockArray[i] = block;
            }

            return blockArray;
         }
      } else {
         String string3 = string + ":" + string2;
         Block block2 = Block.getBlockFromName(string3);
         if (block2 == null) {
            this.warn("Block not found for name: " + string3);
            return null;
         } else {
            return new Block[]{block2};
         }
      }
   }

   @Nullable
   public static Comparable parseValue(String string, Class clazz) {
      try {
         return (Comparable)(clazz == String.class
            ? string
            : (Comparable)(
               clazz == Boolean.class
                  ? Boolean.valueOf(string)
                  : clazz == Float.class
                     ? Float.parseFloat(string)
                     : (
                        clazz == Double.class
                           ? Double.parseDouble(string)
                           : (clazz == Integer.class ? Integer.parseInt(string) : (clazz == Long.class ? Long.valueOf(string) : null).longValue())
                     )
            ));
      } catch (NullPointerException nullPointerException) {
         return null;
      }
   }

   public boolean[] parseFaces(String string, boolean[] flagArray) {
      if (string == null) {
         return flagArray;
      } else {
         EnumSet enumSet = EnumSet.allOf(EnumFacing.class);
         String[] stringArray = Config.tokenize(string, " ,");

         for (int i = 0; i < stringArray.length; i++) {
            String string2 = stringArray[i];
            if (string2.equals("sides")) {
               enumSet.add(EnumFacing.NORTH);
               enumSet.add(EnumFacing.SOUTH);
               enumSet.add(EnumFacing.WEST);
               enumSet.add(EnumFacing.EAST);
            } else if (string2.equals("all")) {
               enumSet.addAll(Arrays.asList(EnumFacing.VALUES));
            } else {
               EnumFacing enumFacing = this.parseFace(string2);
               if (enumFacing != null) {
                  enumSet.add(enumFacing);
               }
            }
         }

         boolean[] flagArray2 = new boolean[EnumFacing.VALUES.length];

         for (int j = 0; j < flagArray2.length; j++) {
            flagArray2[j] = enumSet.contains(EnumFacing.VALUES[j]);
         }

         return flagArray2;
      }
   }

   public BiomeGenBase[] parseBiomes(String string) {
      if (string == null) {
         return null;
      } else {
         String[] stringArray = Config.tokenize(string, " ");
         ArrayList arrayList = new ArrayList();

         for (String string2 : stringArray) {
            BiomeGenBase biomeGenBase = this.findBiome(string2);
            if (biomeGenBase == null) {
               this.warn("Biome not found: " + string2);
            } else {
               arrayList.add(biomeGenBase);
            }
         }

         return (BiomeGenBase[])arrayList.toArray(new BiomeGenBase[arrayList.size()]);
      }
   }

   public static boolean checkText(String string) {
      return string != null && string.toLowerCase().equals("true");
   }

   private IBlockState getStateFromMeta(Block block, int n) {
      try {
         IBlockState iBlockState = block.getStateFromMeta(n);
         if (block == Blocks.double_plant && n > 7) {
            IBlockState iBlockState2 = block.getStateFromMeta(n & 7);
            iBlockState = iBlockState.withProperty(BlockDoublePlant.VARIANT, iBlockState2.getValue(BlockDoublePlant.VARIANT));
         }

         return iBlockState;
      } catch (IllegalArgumentException illegalArgumentException) {
         return block.getDefaultState();
      }
   }

   public boolean matchState(IBlockState iBlockState, @NotNull Map<IProperty, List<Comparable>> map) {
      for (IProperty iProperty : map.keySet()) {
         List list = (List)map.get(iProperty);
         Comparable comparable = iBlockState.getValue(iProperty);
         if (comparable == null) {
            return false;
         }

         if (!list.contains(comparable)) {
            return false;
         }
      }

      return true;
   }

   public boolean isFullBlockName(String[] stringArray) {
      if (stringArray.length < 2) {
         return false;
      } else {
         String string = stringArray[1];
         return string.length() >= 1 && !this.startsWithDigit(string) && !string.contains("=");
      }
   }

   public MatchBlock[] parseMatchBlock(String string) {
      if (string == null) {
         return null;
      } else {
         string = string.trim();
         if (string.length() <= 0) {
            return null;
         } else {
            String[] stringArray = Config.tokenize(string, ":");
            String string2;
            byte b;
            if (stringArray.length > 1 && this.isFullBlockName(stringArray)) {
               string2 = stringArray[0];
               b = 1;
            } else {
               string2 = "minecraft";
               b = 0;
            }

            String string3 = stringArray[b];
            String[] stringArray2 = (String[])Arrays.copyOfRange(stringArray, b + 1, stringArray.length);
            Block[] blockArray = this.parseBlockPart(string2, string3);
            if (blockArray == null) {
               return null;
            } else {
               MatchBlock[] matchBlockArray = new MatchBlock[blockArray.length];

               for (int i = 0; i < blockArray.length; i++) {
                  Block block = blockArray[i];
                  int n = Block.getIdFromBlock(block);
                  int[] nArray = null;
                  if (stringArray2.length > 0) {
                     nArray = this.parseBlockMetadatas(block, stringArray2);
                     if (nArray == null) {
                        return null;
                     }
                  }

                  MatchBlock matchBlock = new MatchBlock(n, nArray);
                  matchBlockArray[i] = matchBlock;
               }

               return matchBlockArray;
            }
         }
      }
   }

   public String parseBasePath(String string) {
      int n = string.lastIndexOf(47);
      return n < 0 ? "" : string.substring(0, n);
   }

   public static int parseColor(String string, int n) {
      if (string == null) {
         return n;
      } else {
         string = string.trim();

         try {
            return Integer.parseInt(string, 16) & 16777215;
         } catch (NumberFormatException numberFormatException) {
            return n;
         }
      }
   }
}
