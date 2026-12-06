package net.optifine.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class ResUtils {
   public static String[] collectFiles(String[] stringArray, String[] stringArray2) {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      IResourcePack[] resourcePacks = Config.getResourcePacks();

      for (int i = 0; i < resourcePacks.length; i++) {
         IResourcePack iResourcePack = resourcePacks[i];
         String[] stringArray3 = collectFiles(iResourcePack, stringArray, stringArray2, (String[])null);
         linkedHashSet.addAll(Arrays.asList(stringArray3));
      }

      return (String[])linkedHashSet.toArray(new String[linkedHashSet.size()]);
   }

   public static String[] collectFiles(IResourcePack iResourcePack, String[] stringArray, String[] stringArray2) {
      return collectFiles(iResourcePack, stringArray, stringArray2, (String[])null);
   }

   public static String[] collectFiles(IResourcePack iResourcePack, String[] stringArray, String[] stringArray2, String[] stringArray3) {
      if (iResourcePack instanceof DefaultResourcePack) {
         return collectFilesFixed(iResourcePack, stringArray3);
      } else if (!(iResourcePack instanceof AbstractResourcePack)) {
         return new String[0];
      } else {
         AbstractResourcePack abstractResourcePack = (AbstractResourcePack)iResourcePack;
         File file = abstractResourcePack.resourcePackFile;
         return file == null
            ? new String[0]
            : (file.isDirectory() ? collectFilesFolder(file, "", stringArray, stringArray2) : (file.isFile() ? collectFilesZIP(file, stringArray, stringArray2) : new String[0]));
      }
   }

   private static String[] collectFilesFolder(File file, String string, String[] stringArray, String[] stringArray2) {
      ArrayList arrayList = new ArrayList();
      String string2 = "assets/minecraft/";
      File[] fileArray = file.listFiles();
      if (fileArray == null) {
         return new String[0];
      } else {
         for (int i = 0; i < fileArray.length; i++) {
            File file2 = fileArray[i];
            if (file2.isFile()) {
               String string3 = string + file2.getName();
               if (string3.startsWith(string2)) {
                  string3 = string3.substring(string2.length());
                  if (StrUtils.startsWith(string3, stringArray) && StrUtils.endsWith(string3, stringArray2)) {
                     arrayList.add(string3);
                  }
               }
            } else if (file2.isDirectory()) {
               String string4 = string + file2.getName() + "/";
               String[] stringArray3 = collectFilesFolder(file2, string4, stringArray, stringArray2);

               for (int j = 0; j < stringArray3.length; j++) {
                  String string5 = stringArray3[j];
                  arrayList.add(string5);
               }
            }
         }

         return (String[])arrayList.toArray(new String[arrayList.size()]);
      }
   }

   public static String[] collectFiles(String string, String string2) {
      return collectFiles(new String[]{string}, new String[]{string2});
   }

   private static String[] collectFilesZIP(File file, String[] stringArray, String[] stringArray2) {
      ArrayList arrayList = new ArrayList();
      String string = "assets/minecraft/";

      try {
         ZipFile zipFile = new ZipFile(file);
         Enumeration enumeration = zipFile.entries();

         while (enumeration.hasMoreElements()) {
            ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
            String name = zipEntry.getName();
            if (name.startsWith(string)) {
               name = name.substring(string.length());
               if (StrUtils.startsWith(name, stringArray) && StrUtils.endsWith(name, stringArray2)) {
                  arrayList.add(name);
               }
            }
         }

         zipFile.close();
         return (String[])arrayList.toArray(new String[arrayList.size()]);
      } catch (IOException ioException) {
         ioException.printStackTrace();
         return new String[0];
      }
   }

   private static String[] collectFilesFixed(IResourcePack iResourcePack, String[] stringArray) {
      if (stringArray == null) {
         return new String[0];
      } else {
         ArrayList arrayList = new ArrayList();

         for (int i = 0; i < stringArray.length; i++) {
            String string = stringArray[i];
            ResourceLocation resourceLocation = new ResourceLocation(string);
            if (iResourcePack.resourceExists(resourceLocation)) {
               arrayList.add(string);
            }
         }

         return (String[])arrayList.toArray(new String[arrayList.size()]);
      }
   }

   public static String[] collectFiles(IResourcePack iResourcePack, String string, String string2, String[] stringArray) {
      return collectFiles(iResourcePack, new String[]{string}, new String[]{string2}, stringArray);
   }
}
