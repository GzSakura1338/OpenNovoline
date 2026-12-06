package net.optifine;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.config.NbtTagValue;
import net.optifine.render.Blender;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersRender;
import net.optifine.util.ResUtils;
import net.optifine.util.StrUtils;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class CustomItems {
   private static CustomItemProperties[][] itemProperties = (CustomItemProperties[][])null;
   private static CustomItemProperties[][] enchantmentProperties = (CustomItemProperties[][])null;
   private static Map mapPotionIds = null;
   private static ItemModelGenerator itemModelGenerator = new ItemModelGenerator();
   private static boolean useGlint = true;
   private static final int[][] EMPTY_INT2_ARRAY = new int[0][];
   public static final int MASK_POTION_SPLASH = 16384;
   public static final int MASK_POTION_NAME = 63;

   private static int[][] getEnchantmentIdLevels(ItemStack itemStack) {
      Item item = itemStack.getItem();
      NBTTagList nbtTagList = item == Items.enchanted_book ? Items.enchanted_book.getEnchantments(itemStack) : itemStack.getEnchantmentTagList();
      if (nbtTagList != null && nbtTagList.tagCount() > 0) {
         int[][] nArrayArray = new int[nbtTagList.tagCount()][2];

         for (int i = 0; i < nbtTagList.tagCount(); i++) {
            NBTTagCompound nbtTagCompound = nbtTagList.getCompoundTagAt(i);
            short s = nbtTagCompound.getShort("id");
            short s2 = nbtTagCompound.getShort("lvl");
            nArrayArray[i][0] = s;
            nArrayArray[i][1] = s2;
         }

         return nArrayArray;
      } else {
         return EMPTY_INT2_ARRAY;
      }
   }

   private static int[] getPotionIds(int n) {
      return new int[]{n, n + 16, n + 32, n + 48};
   }

   private static void handleTextureMap(TextureMap textureMap, IResourcePack iResourcePack) {
      String[] stringArray = ResUtils.collectFiles(iResourcePack, "mcpatcher/cit/", ".properties", (String[])null);
      Map map = makeAutoImageProperties(iResourcePack);
      if (map.size() > 0) {
         Set set = map.keySet();
         String[] stringArray2 = (String[])set.toArray(new String[set.size()]);
         stringArray = (String[])Config.addObjectsToArray(stringArray, stringArray2);
      }

      Arrays.sort(stringArray);
      List list = makePropertyList(itemProperties);
      List list2 = makePropertyList(enchantmentProperties);

      for (int i = 0; i < stringArray.length; i++) {
         String string = stringArray[i];
         Config.handleText("CustomItems: " + string);

         try {
            CustomItemProperties customItemProperties = null;
            if (map.containsKey(string)) {
               customItemProperties = (CustomItemProperties)map.get(string);
            }

            if (customItemProperties == null) {
               ResourceLocation resourceLocation = new ResourceLocation(string);
               InputStream inputStream = iResourcePack.getInputStream(resourceLocation);
               if (inputStream == null) {
                  Config.warn("CustomItems file not found: " + string);
                  continue;
               }

               Properties properties = new Properties();
               properties.load(inputStream);
               customItemProperties = new CustomItemProperties(properties, string);
            }

            if (customItemProperties.isValid(string)) {
               customItemProperties.updateIcons(textureMap);
               addToItemList(customItemProperties, list);
               addToEnchantmentList(customItemProperties, list2);
            }
         } catch (FileNotFoundException fileNotFoundException) {
            Config.warn("CustomItems file not found: " + string);
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      itemProperties = propertyListToArray(list);
      enchantmentProperties = propertyListToArray(list2);
      Comparator propertiesComparator = getPropertiesComparator();

      for (int j = 0; j < itemProperties.length; j++) {
         CustomItemProperties[] customItemPropertiesArray = itemProperties[j];
         if (customItemPropertiesArray != null) {
            Arrays.sort(customItemPropertiesArray, propertiesComparator);
         }
      }

      for (int k = 0; k < enchantmentProperties.length; k++) {
         CustomItemProperties[] customItemPropertiesArray2 = enchantmentProperties[k];
         if (customItemPropertiesArray2 != null) {
            Arrays.sort(customItemPropertiesArray2, propertiesComparator);
         }
      }
   }

   public static boolean renderCustomEffect(RenderItem renderItem, ItemStack itemStack, IBakedModel iBakedModel) {
      if (enchantmentProperties == null) {
         return false;
      } else if (itemStack == null) {
         return false;
      } else {
         int[][] nArrayArray = getEnchantmentIdLevels(itemStack);
         if (nArrayArray.length <= 0) {
            return false;
         } else {
            HashSet hashSet = null;
            boolean flag = false;
            TextureManager textureManager = Config.getTextureManager();

            for (int i = 0; i < nArrayArray.length; i++) {
               int n = nArrayArray[i][0];
               if (n >= 0 && n < enchantmentProperties.length) {
                  CustomItemProperties[] customItemPropertiesArray = enchantmentProperties[n];
                  if (customItemPropertiesArray != null) {
                     for (int j = 0; j < customItemPropertiesArray.length; j++) {
                        CustomItemProperties customItemProperties = customItemPropertiesArray[j];
                        if (hashSet == null) {
                           hashSet = new HashSet();
                        }

                        if (hashSet.add(n) && matchesProperties(customItemProperties, itemStack, nArrayArray) && customItemProperties.textureLocation != null) {
                           textureManager.bindTexture(customItemProperties.textureLocation);
                           float f = customItemProperties.getTextureWidth(textureManager);
                           if (!flag) {
                              flag = true;
                              GlStateManager.depthMask(false);
                              GlStateManager.depthFunc(514);
                              GlStateManager.disableLighting();
                              GL11.glMatrixMode(5890);
                           }

                           Blender.setupBlend(customItemProperties.intValue, 1.0F);
                           GL11.glPushMatrix();
                           GL11.glScalef(f / 2.0F, f / 2.0F, f / 2.0F);
                           float f2 = customItemProperties.speed * (float)(Sys.getTime() * 1000L / Sys.getTimerResolution() % 3000L) / 3000.0F / 8.0F;
                           GL11.glTranslatef(f2, 0.0F, 0.0F);
                           GL11.glRotatef(customItemProperties.rotation, 0.0F, 0.0F, 1.0F);
                           renderItem.renderModel(iBakedModel, -1);
                           GL11.glPopMatrix();
                        }
                     }
                  }
               }
            }

            if (flag) {
               GlStateManager.enableAlpha();
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glMatrixMode(5888);
               GlStateManager.enableLighting();
               GlStateManager.depthFunc(515);
               GlStateManager.depthMask(true);
               textureManager.bindTexture(TextureMap.locationBlocksTexture);
            }

            return flag;
         }
      }
   }

   private static void addToItemList(CustomItemProperties customItemProperties, List list) {
      if (customItemProperties.items != null) {
         for (int i = 0; i < customItemProperties.items.length; i++) {
            int n = customItemProperties.items[i];
            if (n <= 0) {
               Config.warn("Invalid item ID: " + n);
            } else {
               addToList(customItemProperties, list, n);
            }
         }
      }
   }

   public static boolean bindCustomArmorTexture(ItemStack itemStack, int n, String string) {
      if (itemProperties == null) {
         return false;
      } else {
         ResourceLocation resourceLocation = getCustomArmorLocation(itemStack, n, string);
         if (resourceLocation == null) {
            return false;
         } else {
            Config.getTextureManager().bindTexture(resourceLocation);
            return true;
         }
      }
   }

   private static void addToList(CustomItemProperties customItemProperties, List list, int n) {
      while (n >= list.size()) {
         list.add(null);
      }

      List list2 = (List)list.get(n);
      if (list2 == null) {
         list2 = new ArrayList();
         list.set(n, list2);
      }

      list2.add(customItemProperties);
   }

   private static CustomItemProperties getCustomItemProperties(ItemStack itemStack, int n) {
      if (itemProperties == null) {
         return null;
      } else if (itemStack == null) {
         return null;
      } else {
         Item item = itemStack.getItem();
         int n2 = Item.getIdFromItem(item);
         if (n2 >= 0 && n2 < itemProperties.length) {
            CustomItemProperties[] customItemPropertiesArray = itemProperties[n2];
            if (customItemPropertiesArray != null) {
               for (int i = 0; i < customItemPropertiesArray.length; i++) {
                  CustomItemProperties customItemProperties = customItemPropertiesArray[i];
                  if (customItemProperties.type == n && matchesProperties(customItemProperties, itemStack, (int[][])null)) {
                     return customItemProperties;
                  }
               }
            }
         }

         return null;
      }
   }

   private static Map createMap(IResourcePack iResourcePack, boolean flag) {
      HashMap hashMap = new HashMap();
      String string = flag ? "splash/" : "normal/";
      String[] stringArray = new String[]{"mcpatcher/cit/potion/" + string, "mcpatcher/cit/Potion/" + string};
      String[] stringArray2 = new String[]{".png"};
      String[] stringArray3 = ResUtils.collectFiles(iResourcePack, stringArray, stringArray2);

      for (int i = 0; i < stringArray3.length; i++) {
         String string2 = stringArray3[i];
         String string3 = StrUtils.removePrefixSuffix(string2, stringArray, stringArray2);
         Properties properties = createProperties(string3, flag, string2);
         if (properties != null) {
            String string4 = StrUtils.removeSuffix(string2, stringArray2) + ".properties";
            CustomItemProperties customItemProperties = new CustomItemProperties(properties, string4);
            hashMap.put(string4, customItemProperties);
         }
      }

      return hashMap;
   }

   private static ResourceLocation getCustomArmorLocation(ItemStack itemStack, int n, String string) {
      CustomItemProperties customItemProperties = getCustomItemProperties(itemStack, 3);
      if (customItemProperties == null) {
         return null;
      } else if (customItemProperties.mapTextureLocations == null) {
         return null;
      } else {
         Item item = itemStack.getItem();
         if (!(item instanceof ItemArmor)) {
            return null;
         } else {
            ItemArmor itemArmor = (ItemArmor)item;
            String name = itemArmor.getArmorMaterial().getName();
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("texture.");
            stringBuffer.append(name);
            stringBuffer.append("_layer_");
            stringBuffer.append(n);
            if (string != null) {
               stringBuffer.append("_");
               stringBuffer.append(string);
            }

            String string3 = stringBuffer.toString();
            return (ResourceLocation)customItemProperties.mapTextureLocations.get(string3);
         }
      }
   }

   private static void addToEnchantmentList(CustomItemProperties customItemProperties, List list) {
      if (customItemProperties.type == 2 && customItemProperties.enchantmentIds != null) {
         for (int i = 0; i < 256; i++) {
            if (customItemProperties.enchantmentIds.isInRange(i)) {
               addToList(customItemProperties, list, i);
            }
         }
      }
   }

   private static boolean matchesProperties(CustomItemProperties customItemProperties, ItemStack itemStack, int[][] nArrayArray) {
      Item item = itemStack.getItem();
      if (customItemProperties.damage != null) {
         int itemDamage = itemStack.getItemDamage();
         if (customItemProperties.damageMask != 0) {
            itemDamage &= customItemProperties.damageMask;
         }

         if (customItemProperties.damagePercent) {
            int maxDamage = item.getMaxDamage();
            itemDamage = (int)((double)(itemDamage * 100) / maxDamage);
         }

         if (!customItemProperties.damage.isInRange(itemDamage)) {
            return false;
         }
      }

      if (customItemProperties.stackSize != null && !customItemProperties.stackSize.isInRange(itemStack.stackSize)) {
         return false;
      } else {
         int[][] nArrayArray2 = nArrayArray;
         if (customItemProperties.enchantmentIds != null) {
            if (nArrayArray == null) {
               nArrayArray2 = getEnchantmentIdLevels(itemStack);
            }

            boolean flag = false;

            for (int i = 0; i < nArrayArray2.length; i++) {
               int n3 = nArrayArray2[i][0];
               if (customItemProperties.enchantmentIds.isInRange(n3)) {
                  flag = true;
                  break;
               }
            }

            if (!flag) {
               return false;
            }
         }

         if (customItemProperties.enchantmentLevels != null) {
            if (nArrayArray2 == null) {
               nArrayArray2 = getEnchantmentIdLevels(itemStack);
            }

            boolean flag2 = false;

            for (int j = 0; j < nArrayArray2.length; j++) {
               int n = nArrayArray2[j][1];
               if (customItemProperties.enchantmentLevels.isInRange(n)) {
                  flag2 = true;
                  break;
               }
            }

            if (!flag2) {
               return false;
            }
         }

         if (customItemProperties.nbtTagValues != null) {
            NBTTagCompound tagCompound = itemStack.getTagCompound();

            for (int k = 0; k < customItemProperties.nbtTagValues.length; k++) {
               NbtTagValue nbtTagValue = customItemProperties.nbtTagValues[k];
               if (!nbtTagValue.matchesCompound(tagCompound)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static List makePropertyList(CustomItemProperties[][] customItemPropertiesArrayArray) {
      ArrayList arrayList = new ArrayList();
      if (customItemPropertiesArrayArray != null) {
         for (int i = 0; i < customItemPropertiesArrayArray.length; i++) {
            CustomItemProperties[] customItemPropertiesArray = customItemPropertiesArrayArray[i];
            ArrayList arrayList2 = null;
            if (customItemPropertiesArray != null) {
               arrayList2 = new ArrayList(Arrays.asList(customItemPropertiesArray));
            }

            arrayList.add(arrayList2);
         }
      }

      return arrayList;
   }

   private static Comparator getPropertiesComparator() {
      return new Comparator() {
         public int compare(Object object, Object object2) {
            CustomItemProperties customItemProperties = (CustomItemProperties)object;
            CustomItemProperties customItemProperties2 = (CustomItemProperties)object2;
            return customItemProperties.layer != customItemProperties2.layer
               ? customItemProperties.layer - customItemProperties2.layer
               : (
                  customItemProperties.weight != customItemProperties2.weight
                     ? customItemProperties2.weight - customItemProperties.weight
                     : (!customItemProperties.basePath.equals(customItemProperties2.basePath) ? customItemProperties.basePath.compareTo(customItemProperties2.basePath) : customItemProperties.name.compareTo(customItemProperties2.name))
               );
         }
      };
   }

   public static boolean isUseGlint() {
      return useGlint;
   }

   private static Properties createProperties(String string, boolean flag, String string2) {
      if (StrUtils.endsWith(string, new String[]{"_n", "_s"})) {
         return null;
      } else if (string.equals("empty") && !flag) {
         int n = Item.getIdFromItem(Items.glass_bottle);
         Properties properties = new Properties();
         properties.put("type", "item");
         properties.put("items", "" + n);
         return properties;
      } else {
         int n2 = Item.getIdFromItem(Items.potionitem);
         int[] nArray = (int[])getMapPotionIds().get(string);
         if (nArray == null) {
            Config.warn("Potion not found for image: " + string2);
            return null;
         } else {
            StringBuffer stringBuffer = new StringBuffer();

            for (int i = 0; i < nArray.length; i++) {
               int n3 = nArray[i];
               if (flag) {
                  n3 |= 16384;
               }

               if (i > 0) {
                  stringBuffer.append(" ");
               }

               stringBuffer.append(n3);
            }

            int n4 = 16447;
            Properties properties2 = new Properties();
            properties2.put("type", "item");
            properties2.put("items", "" + n2);
            properties2.put("damage", "" + stringBuffer.toString());
            properties2.put("damageMask", "" + n4);
            if (flag) {
               properties2.put("texture.potion_bottle_splash", string);
            } else {
               properties2.put("texture.potion_bottle_drinkable", string);
            }

            return properties2;
         }
      }
   }

   public static boolean renderCustomArmorEffect(
      EntityLivingBase entityLivingBase, ItemStack itemStack, ModelBase modelBase, float f, float f2, float f3, float f4, float f5, float f6, float f7
   ) {
      if (enchantmentProperties == null) {
         return false;
      } else if (Shaders.shaderPackLoaded && Shaders.isShadowPass) {
         return false;
      } else if (itemStack == null) {
         return false;
      } else {
         int[][] nArrayArray = getEnchantmentIdLevels(itemStack);
         if (nArrayArray.length <= 0) {
            return false;
         } else {
            HashSet hashSet = null;
            boolean flag = false;
            TextureManager textureManager = Config.getTextureManager();

            for (int i = 0; i < nArrayArray.length; i++) {
               int n = nArrayArray[i][0];
               if (n >= 0 && n < enchantmentProperties.length) {
                  CustomItemProperties[] customItemPropertiesArray = enchantmentProperties[n];
                  if (customItemPropertiesArray != null) {
                     for (int j = 0; j < customItemPropertiesArray.length; j++) {
                        CustomItemProperties customItemProperties = customItemPropertiesArray[j];
                        if (hashSet == null) {
                           hashSet = new HashSet();
                        }

                        if (hashSet.add(n) && matchesProperties(customItemProperties, itemStack, nArrayArray) && customItemProperties.textureLocation != null) {
                           textureManager.bindTexture(customItemProperties.textureLocation);
                           float f8 = customItemProperties.getTextureWidth(textureManager);
                           if (!flag) {
                              flag = true;
                              if (Shaders.shaderPackLoaded) {
                                 Shaders.handleNumber(17);
                              }

                              GlStateManager.enableBlend();
                              GlStateManager.depthFunc(514);
                              GlStateManager.depthMask(false);
                           }

                           Blender.setupBlend(customItemProperties.intValue, 1.0F);
                           GlStateManager.disableLighting();
                           GL11.glMatrixMode(5890);
                           GL11.glLoadIdentity();
                           GL11.glRotatef(customItemProperties.rotation, 0.0F, 0.0F, 1.0F);
                           float f9 = f8 / 8.0F;
                           GL11.glScalef(f9, f9 / 2.0F, f9);
                           float f10 = customItemProperties.speed * (float)(Sys.getTime() * 1000L / Sys.getTimerResolution() % 3000L) / 3000.0F / 8.0F;
                           GL11.glTranslatef(0.0F, f10, 0.0F);
                           GL11.glMatrixMode(5888);
                           modelBase.render(entityLivingBase, f, f2, f4, f5, f6, f7);
                        }
                     }
                  }
               }
            }

            if (flag) {
               GlStateManager.enableAlpha();
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glMatrixMode(5890);
               GL11.glLoadIdentity();
               GL11.glMatrixMode(5888);
               GlStateManager.enableLighting();
               GlStateManager.depthMask(true);
               GlStateManager.depthFunc(515);
               GlStateManager.disableBlend();
               if (Shaders.shaderPackLoaded) {
                  ShadersRender.renderEnchantedGlintEnd();
               }
            }

            return flag;
         }
      }
   }

   public static void updateModels() {
      if (itemProperties != null) {
         for (int i = 0; i < itemProperties.length; i++) {
            CustomItemProperties[] customItemPropertiesArray = itemProperties[i];
            if (customItemPropertiesArray != null) {
               for (int j = 0; j < customItemPropertiesArray.length; j++) {
                  CustomItemProperties customItemProperties = customItemPropertiesArray[j];
                  if (customItemProperties != null && customItemProperties.type == 1) {
                     TextureMap textureMapBlocks = Minecraft.getMinecraft().getTextureMapBlocks();
                     customItemProperties.updateModelTexture(textureMapBlocks, itemModelGenerator);
                  }
               }
            }
         }
      }
   }

   public static IBakedModel createIBakedModel(ItemStack itemStack, IBakedModel iBakedModel, ModelResourceLocation modelResourceLocation) {
      if (iBakedModel.isGui3d()) {
         return iBakedModel;
      } else if (itemProperties == null) {
         return iBakedModel;
      } else {
         CustomItemProperties customItemProperties = getCustomItemProperties(itemStack, 1);
         return customItemProperties == null ? iBakedModel : customItemProperties.computeIBakedModel(modelResourceLocation);
      }
   }

   private static CustomItemProperties[][] propertyListToArray(List list) {
      CustomItemProperties[][] customItemPropertiesArrayArray = new CustomItemProperties[list.size()][];

      for (int i = 0; i < list.size(); i++) {
         List list2 = (List)list.get(i);
         if (list2 != null) {
            CustomItemProperties[] customItemPropertiesArray = (CustomItemProperties[])list2.toArray(new CustomItemProperties[list2.size()]);
            Arrays.sort(customItemPropertiesArray, new CustomItemsComparator());
            customItemPropertiesArrayArray[i] = customItemPropertiesArray;
         }
      }

      return customItemPropertiesArrayArray;
   }

   public static void updateIcons(TextureMap textureMap) {
      itemProperties = (CustomItemProperties[][])null;
      enchantmentProperties = (CustomItemProperties[][])null;
      useGlint = true;
      if (Config.isCustomItems()) {
         readCitProperties("mcpatcher/cit.properties");
         IResourcePack[] resourcePacks = Config.getResourcePacks();

         for (int i = resourcePacks.length - 1; i >= 0; i--) {
            IResourcePack iResourcePack = resourcePacks[i];
            handleTextureMap(textureMap, iResourcePack);
         }

         handleTextureMap(textureMap, Config.getDefaultResourcePack());
         if (itemProperties.length <= 0) {
            itemProperties = (CustomItemProperties[][])null;
         }

         if (enchantmentProperties.length <= 0) {
            enchantmentProperties = (CustomItemProperties[][])null;
         }
      }
   }

   private static Map makeAutoImageProperties(IResourcePack iResourcePack) {
      HashMap hashMap = new HashMap();
      hashMap.putAll(createMap(iResourcePack, false));
      hashMap.putAll(createMap(iResourcePack, true));
      return hashMap;
   }

   private static void readCitProperties(String string) {
      try {
         ResourceLocation resourceLocation = new ResourceLocation(string);
         InputStream inputStream = Config.getResourceStream(resourceLocation);
         if (inputStream == null) {
            return;
         }

         Config.handleText("CustomItems: Loading " + string);
         Properties properties = new Properties();
         properties.load(inputStream);
         inputStream.close();
         useGlint = Config.parseBoolean(properties.getProperty("useGlint"), true);
      } catch (FileNotFoundException fileNotFoundException) {
         return;
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   private static Map getMapPotionIds() {
      if (mapPotionIds == null) {
         mapPotionIds = new LinkedHashMap();
         mapPotionIds.put("water", new int[]{0});
         mapPotionIds.put("awkward", new int[]{16});
         mapPotionIds.put("thick", new int[]{32});
         mapPotionIds.put("potent", new int[]{48});
         mapPotionIds.put("regeneration", getPotionIds(1));
         mapPotionIds.put("moveSpeed", getPotionIds(2));
         mapPotionIds.put("fireResistance", getPotionIds(3));
         mapPotionIds.put("poison", getPotionIds(4));
         mapPotionIds.put("heal", getPotionIds(5));
         mapPotionIds.put("nightVision", getPotionIds(6));
         mapPotionIds.put("clear", getPotionIds(7));
         mapPotionIds.put("bungling", getPotionIds(23));
         mapPotionIds.put("charming", getPotionIds(39));
         mapPotionIds.put("rank", getPotionIds(55));
         mapPotionIds.put("weakness", getPotionIds(8));
         mapPotionIds.put("damageBoost", getPotionIds(9));
         mapPotionIds.put("moveSlowdown", getPotionIds(10));
         mapPotionIds.put("diffuse", getPotionIds(11));
         mapPotionIds.put("smooth", getPotionIds(27));
         mapPotionIds.put("refined", getPotionIds(43));
         mapPotionIds.put("acrid", getPotionIds(59));
         mapPotionIds.put("harm", getPotionIds(12));
         mapPotionIds.put("waterBreathing", getPotionIds(13));
         mapPotionIds.put("invisibility", getPotionIds(14));
         mapPotionIds.put("thin", getPotionIds(15));
         mapPotionIds.put("debonair", getPotionIds(31));
         mapPotionIds.put("sparkling", getPotionIds(47));
         mapPotionIds.put("stinky", getPotionIds(63));
      }

      return mapPotionIds;
   }
}
