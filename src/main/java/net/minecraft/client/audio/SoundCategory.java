package net.minecraft.client.audio;

import com.google.common.collect.Maps;
import java.util.Map;

public enum SoundCategory {
   MASTER("master", 0),
   MUSIC("music", 1),
   RECORDS("record", 2),
   WEATHER("weather", 3),
   BLOCKS("block", 4),
   MOBS("hostile", 5),
   ANIMALS("neutral", 6),
   PLAYERS("player", 7),
   AMBIENT("ambient", 8);

   private static final Map<String, SoundCategory> NAME_CATEGORY_MAP = Maps.<String, SoundCategory>newHashMap();
   private static final Map<Integer, SoundCategory> ID_CATEGORY_MAP = Maps.<Integer, SoundCategory>newHashMap();
   private final int categoryId;
   private final String categoryName;

   public String getCategoryName() {
      return this.categoryName;
   }

   public static SoundCategory getCategory(String string) {
      return (SoundCategory)NAME_CATEGORY_MAP.get(string);
   }

   static {
      for (SoundCategory soundCategory : values()) {
         if (NAME_CATEGORY_MAP.containsKey(soundCategory.getCategoryName()) || ID_CATEGORY_MAP.containsKey(soundCategory.getCategoryId())) {
            throw new Error("Clash in Sound Category ID & Name pools! Cannot insert " + soundCategory);
         }

         NAME_CATEGORY_MAP.put(soundCategory.getCategoryName(), soundCategory);
         ID_CATEGORY_MAP.put(soundCategory.getCategoryId(), soundCategory);
      }
   }

   public int getCategoryId() {
      return this.categoryId;
   }

   private SoundCategory(String categoryName, int categoryId) {
      this.categoryName = categoryName;
      this.categoryId = categoryId;
   }
}
