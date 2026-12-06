package net.optifine;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Lang {
   private static final Splitter splitter = Splitter.on('=').limit(2);
   private static final Pattern pattern = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");

   private static void loadResources(IResourcePack iResourcePack, String[] stringArray, Map map) {
      try {
         for (int i = 0; i < stringArray.length; i++) {
            String string = stringArray[i];
            ResourceLocation resourceLocation = new ResourceLocation(string);
            if (iResourcePack.resourceExists(resourceLocation)) {
               InputStream inputStream = iResourcePack.getInputStream(resourceLocation);
               if (inputStream != null) {
                  loadLocaleData(inputStream, map);
               }
            }
         }
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public static void resourcesReloaded() {
      Map localeProperties = I18n.getLocaleProperties();
      ArrayList arrayList = new ArrayList();
      String string = "optifine/lang/";
      String string2 = "en_US";
      String string3 = ".lang";
      arrayList.add(string + string2 + string3);
      if (!Config.getGameSettings().language.equals(string2)) {
         arrayList.add(string + Config.getGameSettings().language + string3);
      }

      String[] stringArray = (String[])arrayList.toArray(new String[arrayList.size()]);
      loadResources(Config.getDefaultResourcePack(), stringArray, localeProperties);
      IResourcePack[] resourcePacks = Config.getResourcePacks();

      for (int i = 0; i < resourcePacks.length; i++) {
         IResourcePack iResourcePack = resourcePacks[i];
         loadResources(iResourcePack, stringArray, localeProperties);
      }
   }

   public static void loadLocaleData(InputStream inputStream, Map map) throws IOException {
      for (String string : IOUtils.readLines(inputStream, Charsets.UTF_8)) {
         if (!string.isEmpty() && string.charAt(0) != '#') {
            String[] stringArray = Iterables.toArray(splitter.split(string), String.class);
            if (stringArray != null && stringArray.length == 2) {
               String string2 = stringArray[0];
               String string3 = pattern.matcher(stringArray[1]).replaceAll("%$1s");
               map.put(string2, string3);
            }
         }
      }
   }

   public static String get(String string, String string2) {
      String string3 = I18n.format(string);
      return string3 != null && !string3.equals(string) ? string3 : string2;
   }
}
