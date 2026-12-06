package net.optifine.shaders.config;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;
import net.optifine.shaders.IShaderPack;
import net.optifine.shaders.ShaderUtils;
import net.optifine.shaders.Shaders;
import net.optifine.util.StrUtils;

public class ShaderPackParser {
   private static final Pattern PATTERN_VERSION = Pattern.compile("^\\s*#version\\s+.*$");
   private static final Pattern PATTERN_INCLUDE = Pattern.compile("^\\s*#include\\s+\"([A-Za-z0-9_/\\.]+)\".*$");
   private static final Set<String> setConstNames = makeSetConstNames();

   private static String[] createTextArray(String string, String[] stringArray) {
      ArrayList arrayList = new ArrayList();
      String[] stringArray2 = stringArray;
      int n = stringArray.length;
      int n2 = 0;

      for (boolean flag = true; n2 < n; n2++) {
         String string2 = stringArray2[n2];
         if (string.contains(string2)) {
            arrayList.add(string2);
         }
      }

      return (String[])arrayList.toArray(new String[arrayList.size()]);
   }

   private static boolean parseGuiScreen(String string, Properties properties, Map<String, ShaderOption[]> map, ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray) {
      String string2 = properties.getProperty(string);
      boolean flag = false;
      if (string2 == null) {
         return false;
      } else {
         ArrayList arrayList = new ArrayList();
         HashSet hashSet = new HashSet();
         String[] stringArray = Config.tokenize(string2, " ");

         for (String string3 : stringArray) {
            if (string3.equals("<empty>")) {
               arrayList.add((ShaderOption)null);
            } else if (hashSet.contains(string3)) {
               Config.warn("[Shaders] Duplicate option: " + string3 + ", key: " + string);
            } else {
               hashSet.add(string3);
               if (string3.equals("<profile>")) {
                  if (shaderProfileArray == null) {
                     Config.warn("[Shaders] Option profile can not be used, no profiles defined: " + string3 + ", key: " + string);
                  } else {
                     ShaderOptionProfile shaderOptionProfile = new ShaderOptionProfile(shaderProfileArray, shaderOptionArray);
                     arrayList.add(shaderOptionProfile);
                  }
               } else if (string3.equals("*")) {
                  ShaderOptionRest shaderOptionRest = new ShaderOptionRest("<rest>");
                  arrayList.add(shaderOptionRest);
               } else if (string3.startsWith("[") && string3.endsWith("]")) {
                  String string4 = StrUtils.removePrefixSuffix(string3, "[", "]");
                  if (!string4.matches("^[a-zA-Z0-9_]+$")) {
                     Config.warn("[Shaders] Invalid screen: " + string3 + ", key: " + string);
                  } else if (!parseGuiScreen("screen." + string4, properties, map, shaderProfileArray, shaderOptionArray)) {
                     Config.warn("[Shaders] Invalid screen: " + string3 + ", key: " + string);
                  } else {
                     ShaderOptionScreen shaderOptionScreen = new ShaderOptionScreen(string4);
                     arrayList.add(shaderOptionScreen);
                  }
               } else {
                  ShaderOption shaderOption = ShaderUtils.getShaderOption(string3, shaderOptionArray);
                  if (shaderOption == null) {
                     Config.warn("[Shaders] Invalid option: " + string3 + ", key: " + string);
                     arrayList.add((ShaderOption)null);
                  } else {
                     shaderOption.setVisible(true);
                     arrayList.add(shaderOption);
                  }
               }
            }
         }

         ShaderOption[] shaderOptionArray2 = (ShaderOption[])arrayList.toArray(new ShaderOption[arrayList.size()]);
         map.put(string, shaderOptionArray2);
         return true;
      }
   }

   private static void collectShaderOptions(IShaderPack iShaderPack, String string, String[] stringArray, Map<String, ShaderOption> map) {
      boolean flag = true;

      for (String string2 : stringArray) {
         if (!string2.equals("")) {
            String string3 = string + "/" + string2 + ".vsh";
            String string4 = string + "/" + string2 + ".fsh";
            collectShaderOptions(iShaderPack, string3, map);
            collectShaderOptions(iShaderPack, string4, map);
         }
      }
   }

   public static BufferedReader resolveIncludes(BufferedReader bufferedReader, String string, IShaderPack iShaderPack, int n, List<String> list, int n2) throws IOException {
      String string2 = "/";
      int n3 = string.lastIndexOf("/");
      if (n3 >= 0) {
         string2 = string.substring(0, n3);
      }

      CharArrayWriter charArrayWriter = new CharArrayWriter();
      int n4 = -1;
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      int n5 = 1;

      while (true) {
         String string3 = bufferedReader.readLine();
         if (string3 == null) {
            char[] cArray = charArrayWriter.toCharArray();
            if (n4 >= 0 && !linkedHashSet.isEmpty()) {
               StringBuilder stringBuilder = new StringBuilder();

               for (String string4 : (Iterable<String>) (linkedHashSet)) {
                  stringBuilder.append("#define ");
                  stringBuilder.append(string4);
                  stringBuilder.append("\n");
               }

               String string5 = stringBuilder.toString();
               StringBuilder stringBuilder2 = new StringBuilder(new String(cArray));
               stringBuilder2.insert(n4, string5);
               String string6 = stringBuilder2.toString();
               cArray = string6.toCharArray();
            }

            CharArrayReader charArrayReader = new CharArrayReader(cArray);
            return new BufferedReader(charArrayReader);
         }

         if (n4 < 0) {
            Matcher matcher = PATTERN_VERSION.matcher(string3);
            if (matcher.matches()) {
               String string7 = "#define MC_VERSION "
                  + Config.getMinecraftVersionInt()
                  + "\n#define MC_GL_VERSION "
                  + Config.getGlVersion().toInt()
                  + "\n#define MC_GLSL_VERSION "
                  + Config.getGlslVersion().toInt()
                  + "\n#define "
                  + ShaderMacros.getOs()
                  + "\n#define "
                  + ShaderMacros.getVendor()
                  + "\n#define "
                  + ShaderMacros.getRenderer()
                  + "\n";
               String string8 = string3 + "\n" + string7;
               String string9 = "#line " + (n5 + 1) + " " + n;
               string3 = string8 + string9;
               n4 = charArrayWriter.size() + string8.length();
            }
         }

         Matcher matcher2 = PATTERN_INCLUDE.matcher(string3);
         if (matcher2.matches()) {
            String string10 = matcher2.group(1);
            boolean flag = string10.startsWith("/");
            String string11 = flag ? "/shaders" + string10 : string2 + "/" + string10;
            if (!list.contains(string11)) {
               list.add(string11);
            }

            int n6 = list.indexOf(string11) + 1;
            string3 = loadFile(string11, iShaderPack, n6, list, n2);
            if (string3 == null) {
               throw new IOException("Included file not found: " + string);
            }

            if (string3.endsWith("\n")) {
               string3 = string3.substring(0, string3.length() - 1);
            }

            string3 = "#line 1 " + n6 + "\n" + string3 + "\n#line " + (n5 + 1) + " " + n;
         }

         if (n4 >= 0 && string3.contains("MC_")) {
            String[] stringArray = createTextArray(string3, ShaderMacros.createTextArray());

            for (String string12 : stringArray) {
               linkedHashSet.add(string12);
            }
         }

         charArrayWriter.write(string3);
         charArrayWriter.write("\n");
         n5++;
      }
   }

   private static ShaderProfile parseProfile(String string, Properties properties, Set<String> set, ShaderOption[] shaderOptionArray) {
      String string2 = "profile.";
      String string3 = string2 + string;
      boolean flag = false;
      if (set.contains(string3)) {
         Config.warn("[Shaders] Profile already parsed: " + string);
         return null;
      } else {
         set.add(string);
         ShaderProfile shaderProfile = new ShaderProfile(string);
         String string4 = properties.getProperty(string3);
         String[] stringArray = Config.tokenize(string4, " ");

         for (String string5 : stringArray) {
            if (string5.startsWith(string2)) {
               String string6 = string5.substring(string2.length());
               ShaderProfile shaderProfile2 = parseProfile(string6, properties, set, shaderOptionArray);
               shaderProfile.addOptionValues(shaderProfile2);
               shaderProfile.addDisabledPrograms(shaderProfile2.getDisabledPrograms());
            } else {
               String[] stringArray2 = Config.tokenize(string5, ":=");
               if (stringArray2.length == 1) {
                  String string7 = stringArray2[0];
                  boolean flag2 = true;
                  if (string7.startsWith("!")) {
                     flag2 = false;
                     string7 = string7.substring(1);
                  }

                  String string8 = "program.";
                  if (!flag2 && string7.startsWith("program.")) {
                     String string9 = string7.substring(string8.length());
                     if (!Shaders.isProgramPath(string9)) {
                        Config.warn("Invalid program: " + string9 + " in profile: " + shaderProfile.getName());
                     } else {
                        shaderProfile.removeDisabledProgram(string9);
                     }
                  } else {
                     ShaderOption shaderOption = ShaderUtils.getShaderOption(string7, shaderOptionArray);
                     if (!(shaderOption instanceof ShaderOptionSwitch)) {
                        Config.warn("[Shaders] Invalid option: " + string7);
                     } else {
                        shaderProfile.addOptionValue(string7, String.valueOf(flag2));
                        shaderOption.setVisible(true);
                     }
                  }
               } else if (stringArray2.length != 2) {
                  Config.warn("[Shaders] Invalid option value: " + string5);
               } else {
                  String string10 = stringArray2[0];
                  String string11 = stringArray2[1];
                  ShaderOption shaderOption2 = ShaderUtils.getShaderOption(string10, shaderOptionArray);
                  if (shaderOption2 == null) {
                     Config.warn("[Shaders] Invalid option: " + string5);
                  } else if (!shaderOption2.isValidValue(string11)) {
                     Config.warn("[Shaders] Invalid value: " + string5);
                  } else {
                     shaderOption2.setVisible(true);
                     shaderProfile.addOptionValue(string10, string11);
                  }
               }
            }
         }

         return shaderProfile;
      }
   }

   public static ShaderOption[] parseShaderPackOptions(IShaderPack iShaderPack, String[] stringArray, List<Integer> list) {
      if (iShaderPack == null) {
         return new ShaderOption[0];
      } else {
         HashMap hashMap = new HashMap();
         collectShaderOptions(iShaderPack, "/shaders", stringArray, hashMap);

         for (int n : list) {
            String string = "/shaders/world" + n;
            collectShaderOptions(iShaderPack, string, stringArray, hashMap);
         }

         Collection collection = hashMap.values();
         ShaderOption[] shaderOptionArray = (ShaderOption[])collection.toArray(new ShaderOption[collection.size()]);
         Comparator comparator = new Comparator<ShaderOption>() {
            public int compare(ShaderOption shaderOption, ShaderOption shaderOption2) {
               return shaderOption.getName().compareToIgnoreCase(shaderOption2.getName());
            }
         };
         Arrays.sort(shaderOptionArray, comparator);
         return shaderOptionArray;
      }
   }

   private static Set<String> makeSetConstNames() {
      HashSet hashSet = new HashSet();
      hashSet.add("shadowMapResolution");
      hashSet.add("shadowDistance");
      hashSet.add("shadowIntervalSize");
      hashSet.add("generateShadowMipmap");
      hashSet.add("generateShadowColorMipmap");
      hashSet.add("shadowHardwareFiltering");
      hashSet.add("shadowHardwareFiltering0");
      hashSet.add("shadowHardwareFiltering1");
      hashSet.add("shadowtex0Mipmap");
      hashSet.add("shadowtexMipmap");
      hashSet.add("shadowtex1Mipmap");
      hashSet.add("shadowcolor0Mipmap");
      hashSet.add("shadowColor0Mipmap");
      hashSet.add("shadowcolor1Mipmap");
      hashSet.add("shadowColor1Mipmap");
      hashSet.add("shadowtex0Nearest");
      hashSet.add("shadowtexNearest");
      hashSet.add("shadow0MinMagNearest");
      hashSet.add("shadowtex1Nearest");
      hashSet.add("shadow1MinMagNearest");
      hashSet.add("shadowcolor0Nearest");
      hashSet.add("shadowColor0Nearest");
      hashSet.add("shadowColor0MinMagNearest");
      hashSet.add("shadowcolor1Nearest");
      hashSet.add("shadowColor1Nearest");
      hashSet.add("shadowColor1MinMagNearest");
      hashSet.add("wetnessHalflife");
      hashSet.add("drynessHalflife");
      hashSet.add("eyeBrightnessHalflife");
      hashSet.add("centerDepthHalflife");
      hashSet.add("sunPathRotation");
      hashSet.add("ambientOcclusionLevel");
      hashSet.add("superSamplingLevel");
      hashSet.add("noiseTextureResolution");
      return hashSet;
   }

   private static boolean isOptionUsed(ShaderOption shaderOption, String[] stringArray) {
      boolean flag = false;

      for (String string : stringArray) {
         if (shaderOption.isUsedInLine(string)) {
            return true;
         }
      }

      return false;
   }

   private static ShaderOption getShaderOption(String string, String string2) {
      ShaderOption shaderOption = ShaderOptionSwitch.parseOption(string, string2);
      if (shaderOption == null) {
         shaderOption = ShaderOptionVariable.parseOption(string, string2);
      }

      if (shaderOption != null) {
         return shaderOption;
      } else {
         if (shaderOption == null) {
            shaderOption = ShaderOptionSwitchConst.parseOption2(string, string2);
         }

         if (shaderOption == null) {
            shaderOption = ShaderOptionVariableConst.parseOption2(string, string2);
         }

         return shaderOption != null && setConstNames.contains(shaderOption.getName()) ? shaderOption : null;
      }
   }

   private static void collectShaderOptions(IShaderPack iShaderPack, String string, Map<String, ShaderOption> map) {
      String[] stringArray = getLines(iShaderPack, string);
      String[] stringArray2 = stringArray;
      int n = stringArray.length;
      boolean flag = true;

      for (int i = 0; i < n; i++) {
         String string2 = stringArray2[i];
         ShaderOption shaderOption = getShaderOption(string2, string);
         if (shaderOption != null && !shaderOption.getName().startsWith("MC_") && (!shaderOption.checkUsed() || isOptionUsed(shaderOption, stringArray))) {
            String name = shaderOption.getName();
            ShaderOption shaderOption2 = (ShaderOption)map.get(name);
            if (shaderOption2 != null) {
               if (!Objects.equals(shaderOption2.getValueDefault(), shaderOption.getValueDefault())) {
                  Config.warn("Ambiguous shader option: " + shaderOption.getName());
                  Config.warn(" - in " + Config.arrayToString(shaderOption2.getPaths()) + ": " + shaderOption2.getValueDefault());
                  Config.warn(" - in " + Config.arrayToString(shaderOption.getPaths()) + ": " + shaderOption.getValueDefault());
                  shaderOption2.setEnabled(false);
               }

               if (shaderOption2.getDescription() == null || shaderOption2.getDescription().length() <= 0) {
                  shaderOption2.setDescription(shaderOption.getDescription());
               }

               shaderOption2.addPaths(shaderOption.getPaths());
            } else {
               map.put(name, shaderOption);
            }
         }
      }
   }

   private static String[] getLines(IShaderPack iShaderPack, String string) {
      try {
         ArrayList arrayList = new ArrayList();
         String string2 = loadFile(string, iShaderPack, 0, arrayList, 0);
         if (string2 == null) {
            return new String[0];
         } else {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(string2.getBytes());
            return Config.readLines(byteArrayInputStream);
         }
      } catch (IOException ioException) {
         Config.handleText(ioException.getClass().getName() + ": " + ioException.getMessage());
         return new String[0];
      }
   }

   private static String loadFile(String string, IShaderPack iShaderPack, int n, List<String> list, int n2) throws IOException {
      if (n2 >= 10) {
         throw new IOException("#include depth exceeded: " + n2 + ", file: " + string);
      } else {
         n2++;
         InputStream inputStream = iShaderPack.getResourceAsStream(string);
         if (inputStream == null) {
            return null;
         } else {
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.US_ASCII);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            bufferedReader = resolveIncludes(bufferedReader, string, iShaderPack, n, list, n2);
            CharArrayWriter charArrayWriter = new CharArrayWriter();

            while (true) {
               String string2 = bufferedReader.readLine();
               if (string2 == null) {
                  return charArrayWriter.toString();
               }

               charArrayWriter.write(string2);
               charArrayWriter.write("\n");
            }
         }
      }
   }

   public static ShaderProfile[] parseProfiles(Properties properties, ShaderOption[] shaderOptionArray) {
      String string = "profile.";
      boolean flag = true;
      ArrayList arrayList = new ArrayList();

      for (Object object : properties.keySet()) {
         String string2 = (String)object;
         if (string2.startsWith(string)) {
            String string3 = string2.substring(string.length());
            properties.getProperty(string2);
            HashSet hashSet = new HashSet();
            ShaderProfile shaderProfile = parseProfile(string3, properties, hashSet, shaderOptionArray);
            if (shaderProfile != null) {
               arrayList.add(shaderProfile);
            }
         }
      }

      return arrayList.size() <= 0 ? null : (ShaderProfile[])arrayList.toArray(new ShaderProfile[arrayList.size()]);
   }

   public static Map<String, ShaderOption[]> parseGuiScreens(Properties properties, ShaderProfile[] shaderProfileArray, ShaderOption[] shaderOptionArray) {
      HashMap hashMap = new HashMap();
      parseGuiScreen("screen", properties, hashMap, shaderProfileArray, shaderOptionArray);
      return hashMap.isEmpty() ? null : hashMap;
   }
}
