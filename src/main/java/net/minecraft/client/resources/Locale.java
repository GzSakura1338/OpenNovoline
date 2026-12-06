package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Locale {
   private static final Splitter splitter = Splitter.on('=').limit(2);
   private static final Pattern pattern = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
   private boolean unicode;
   public Map<String, String> properties = Maps.<String, String>newHashMap();

   public String formatMessage(String string, Object[] objectArray) {
      String string2 = this.translateKeyPrivate(string);

      try {
         return String.format(string2, objectArray);
      } catch (IllegalFormatException illegalFormatException) {
         return "Format error: " + string2;
      }
   }

   private void checkUnicode() {
      this.unicode = false;
      int n = 0;
      int n2 = 0;

      for (String string : this.properties.values()) {
         int n3 = string.length();
         n2 += n3;

         for (int i = 0; i < n3; i++) {
            if (string.charAt(i) >= 256) {
               n++;
            }
         }
      }

      float f = (float)n / n2;
      this.unicode = f > 0.1;
   }

   public boolean isUnicode() {
      return this.unicode;
   }

   public synchronized void loadLocaleDataFiles(IResourceManager iResourceManager, List<String> list) {
      this.properties.clear();

      for (String string : list) {
         String string2 = String.format("lang/%s.lang", string);

         for (String string3 : iResourceManager.getResourceDomains()) {
            try {
               this.loadLocaleData(iResourceManager.getAllResources(new ResourceLocation(string3, string2)));
            } catch (IOException ioException) {
            }
         }
      }

      this.checkUnicode();
   }

   private String translateKeyPrivate(String string) {
      String string2 = (String)this.properties.get(string);
      return string2 == null ? string : string2;
   }

   private void loadLocaleData(InputStream inputStream) throws IOException {
      for (String string : IOUtils.readLines(inputStream, Charsets.UTF_8)) {
         if (!string.isEmpty() && string.charAt(0) != '#') {
            String[] stringArray = Iterables.toArray(splitter.split(string), String.class);
            if (stringArray != null && stringArray.length == 2) {
               String string2 = stringArray[0];
               String string3 = pattern.matcher(stringArray[1]).replaceAll("%$1s");
               this.properties.put(string2, string3);
            }
         }
      }
   }

   private void loadLocaleData(List<IResource> list) throws IOException {
      for (IResource iResource : list) {
         InputStream inputStream = iResource.getInputStream();

         try {
            this.loadLocaleData(inputStream);
         } finally {
            IOUtils.closeQuietly(inputStream);
         }
      }
   }
}
