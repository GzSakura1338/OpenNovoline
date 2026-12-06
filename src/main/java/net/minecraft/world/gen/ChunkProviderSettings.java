package net.minecraft.world.gen;

import cc.novoline.synthetic.ChunkProviderSettingsAccess;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.biome.BiomeGenBase;

public class ChunkProviderSettings {
   public final int lavaLakeChance;
   public final float depthNoiseScaleExponent;
   public final float biomeScaleWeight;
   public final int ironMaxHeight;
   public final int andesiteMinHeight;
   public final boolean useMonuments;
   public final boolean useLavaLakes;
   public final int biomeSize;
   public final float mainNoiseScaleY;
   public final int waterLakeChance;
   public final int gravelMinHeight;
   public final int dioriteMaxHeight;
   public final int redstoneMaxHeight;
   public final int lapisSize;
   public final int diamondCount;
   public final int redstoneMinHeight;
   public final int graniteSize;
   public final int ironSize;
   public final float depthNoiseScaleX;
   public final int gravelMaxHeight;
   public final int graniteMaxHeight;
   public final int graniteCount;
   public final boolean useStrongholds;
   public final int gravelSize;
   public final int ironCount;
   public final int andesiteMaxHeight;
   public final int diamondMaxHeight;
   public final int ironMinHeight;
   public final int fixedBiome;
   public final int dirtCount;
   public final int redstoneCount;
   public final int redstoneSize;
   public final float biomeDepthOffSet;
   public final int diamondMinHeight;
   public final int dirtMinHeight;
   public final float mainNoiseScaleZ;
   public final boolean useCaves;
   public final float lowerLimitScale;
   public final float coordinateScale;
   public final boolean useMineShafts;
   public final int andesiteSize;
   public final float biomeDepthWeight;
   public final int gravelCount;
   public final int coalSize;
   public final boolean useRavines;
   public final int lapisCenterHeight;
   public final int goldMinHeight;
   public final float heightScale;
   public final float stretchY;
   public final int goldCount;
   public final boolean useVillages;
   public final int goldSize;
   public final boolean useWaterLakes;
   public final int graniteMinHeight;
   public final int coalCount;
   public final int andesiteCount;
   public final int dirtMaxHeight;
   public final int dioriteCount;
   public final int goldMaxHeight;
   public final boolean useDungeons;
   public final int lapisCount;
   public final float baseSize;
   public final int riverSize;
   public final int dirtSize;
   public final int dioriteSize;
   public final float depthNoiseScaleZ;
   public final int dungeonChance;
   public final int lapisSpread;
   public final float mainNoiseScaleX;
   public final int seaLevel;
   public final int dioriteMinHeight;
   public final boolean useLavaOceans;
   public final int coalMinHeight;
   public final float biomeScaleOffset;
   public final boolean useTemples;
   public final int diamondSize;
   public final float upperLimitScale;
   public final int coalMaxHeight;

   private ChunkProviderSettings(ChunkProviderSettings.Factory factory) {
      this.coordinateScale = factory.coordinateScale;
      this.heightScale = factory.heightScale;
      this.upperLimitScale = factory.upperLimitScale;
      this.lowerLimitScale = factory.lowerLimitScale;
      this.depthNoiseScaleX = factory.depthNoiseScaleX;
      this.depthNoiseScaleZ = factory.depthNoiseScaleZ;
      this.depthNoiseScaleExponent = factory.depthNoiseScaleExponent;
      this.mainNoiseScaleX = factory.mainNoiseScaleX;
      this.mainNoiseScaleY = factory.mainNoiseScaleY;
      this.mainNoiseScaleZ = factory.mainNoiseScaleZ;
      this.baseSize = factory.baseSize;
      this.stretchY = factory.stretchY;
      this.biomeDepthWeight = factory.biomeDepthWeight;
      this.biomeDepthOffSet = factory.biomeDepthOffset;
      this.biomeScaleWeight = factory.biomeScaleWeight;
      this.biomeScaleOffset = factory.biomeScaleOffset;
      this.seaLevel = factory.seaLevel;
      this.useCaves = factory.useCaves;
      this.useDungeons = factory.useDungeons;
      this.dungeonChance = factory.dungeonChance;
      this.useStrongholds = factory.useStrongholds;
      this.useVillages = factory.useVillages;
      this.useMineShafts = factory.useMineShafts;
      this.useTemples = factory.useTemples;
      this.useMonuments = factory.useMonuments;
      this.useRavines = factory.useRavines;
      this.useWaterLakes = factory.useWaterLakes;
      this.waterLakeChance = factory.waterLakeChance;
      this.useLavaLakes = factory.useLavaLakes;
      this.lavaLakeChance = factory.lavaLakeChance;
      this.useLavaOceans = factory.useLavaOceans;
      this.fixedBiome = factory.fixedBiome;
      this.biomeSize = factory.biomeSize;
      this.riverSize = factory.riverSize;
      this.dirtSize = factory.dirtSize;
      this.dirtCount = factory.dirtCount;
      this.dirtMinHeight = factory.dirtMinHeight;
      this.dirtMaxHeight = factory.dirtMaxHeight;
      this.gravelSize = factory.gravelSize;
      this.gravelCount = factory.gravelCount;
      this.gravelMinHeight = factory.gravelMinHeight;
      this.gravelMaxHeight = factory.gravelMaxHeight;
      this.graniteSize = factory.graniteSize;
      this.graniteCount = factory.graniteCount;
      this.graniteMinHeight = factory.graniteMinHeight;
      this.graniteMaxHeight = factory.graniteMaxHeight;
      this.dioriteSize = factory.dioriteSize;
      this.dioriteCount = factory.dioriteCount;
      this.dioriteMinHeight = factory.dioriteMinHeight;
      this.dioriteMaxHeight = factory.dioriteMaxHeight;
      this.andesiteSize = factory.andesiteSize;
      this.andesiteCount = factory.andesiteCount;
      this.andesiteMinHeight = factory.andesiteMinHeight;
      this.andesiteMaxHeight = factory.andesiteMaxHeight;
      this.coalSize = factory.coalSize;
      this.coalCount = factory.coalCount;
      this.coalMinHeight = factory.coalMinHeight;
      this.coalMaxHeight = factory.coalMaxHeight;
      this.ironSize = factory.ironSize;
      this.ironCount = factory.ironCount;
      this.ironMinHeight = factory.ironMinHeight;
      this.ironMaxHeight = factory.ironMaxHeight;
      this.goldSize = factory.goldSize;
      this.goldCount = factory.goldCount;
      this.goldMinHeight = factory.goldMinHeight;
      this.goldMaxHeight = factory.goldMaxHeight;
      this.redstoneSize = factory.redstoneSize;
      this.redstoneCount = factory.redstoneCount;
      this.redstoneMinHeight = factory.redstoneMinHeight;
      this.redstoneMaxHeight = factory.redstoneMaxHeight;
      this.diamondSize = factory.diamondSize;
      this.diamondCount = factory.diamondCount;
      this.diamondMinHeight = factory.diamondMinHeight;
      this.diamondMaxHeight = factory.diamondMaxHeight;
      this.lapisSize = factory.lapisSize;
      this.lapisCount = factory.lapisCount;
      this.lapisCenterHeight = factory.lapisCenterHeight;
      this.lapisSpread = factory.lapisSpread;
   }

   public ChunkProviderSettings(ChunkProviderSettings.Factory factory, ChunkProviderSettingsAccess chunkProviderSettingsAccess) {
      this(factory);
   }

   public static class Factory {
      public static final Gson JSON_ADAPTER = new GsonBuilder()
         .registerTypeAdapter(ChunkProviderSettings.Factory.class, new ChunkProviderSettings.Serializer())
         .create();
      public int dioriteSize;
      public int gravelCount;
      public float biomeScaleWeight;
      public int redstoneMinHeight;
      public int andesiteCount;
      public int redstoneCount;
      public int andesiteMinHeight;
      public float coordinateScale = 684.412F;
      public boolean useLavaOceans;
      public int fixedBiome;
      public int gravelSize;
      public int ironMinHeight;
      public int graniteSize;
      public int ironCount;
      public int redstoneMaxHeight;
      public int coalMinHeight;
      public int dirtSize;
      public int dioriteCount;
      public int graniteMaxHeight;
      public int goldSize;
      public float depthNoiseScaleExponent;
      public float depthNoiseScaleZ;
      public float mainNoiseScaleX;
      public int andesiteMaxHeight;
      public boolean useWaterLakes;
      public int lavaLakeChance;
      public int coalCount;
      public boolean useDungeons;
      public int ironSize;
      public int goldMaxHeight;
      public int graniteMinHeight;
      public int diamondMaxHeight;
      public float biomeDepthWeight;
      public boolean useMonuments;
      public int gravelMinHeight;
      public int dirtMinHeight;
      public int graniteCount;
      public int dioriteMaxHeight;
      public int gravelMaxHeight;
      public float biomeScaleOffset;
      public int lapisCount;
      public int lapisSize;
      public float depthNoiseScaleX;
      public int dirtMaxHeight;
      public int biomeSize;
      public float lowerLimitScale;
      public int waterLakeChance;
      public int redstoneSize;
      public float mainNoiseScaleY;
      public boolean useRavines;
      public float heightScale = 684.412F;
      public float biomeDepthOffset;
      public int riverSize;
      public float baseSize;
      public boolean useLavaLakes;
      public int coalSize;
      public int goldCount;
      public float mainNoiseScaleZ;
      public int andesiteSize;
      public int coalMaxHeight;
      public int dioriteMinHeight;
      public int dungeonChance;
      public int goldMinHeight;
      public int diamondSize;
      public boolean useMineShafts;
      public int ironMaxHeight;
      public int diamondMinHeight;
      public float upperLimitScale = 512.0F;
      public int seaLevel;
      public float stretchY;
      public boolean useVillages;
      public int diamondCount;
      public int lapisSpread;
      public int lapisCenterHeight;
      public int dirtCount;
      public boolean useCaves;
      public boolean useTemples;
      public boolean useStrongholds;

      public boolean equals(Object object) {
         if (this == object) {
            return true;
         } else if (object != null && this.getClass() == object.getClass()) {
            ChunkProviderSettings.Factory factory = (ChunkProviderSettings.Factory)object;
            return this.andesiteCount == factory.andesiteCount
               && this.andesiteMaxHeight == factory.andesiteMaxHeight
               && this.andesiteMinHeight == factory.andesiteMinHeight
               && this.andesiteSize == factory.andesiteSize
               && Float.compare(factory.baseSize, this.baseSize) == 0
               && Float.compare(factory.biomeDepthOffset, this.biomeDepthOffset) == 0
               && Float.compare(factory.biomeDepthWeight, this.biomeDepthWeight) == 0
               && Float.compare(factory.biomeScaleOffset, this.biomeScaleOffset) == 0
               && Float.compare(factory.biomeScaleWeight, this.biomeScaleWeight) == 0
               && this.biomeSize == factory.biomeSize
               && this.coalCount == factory.coalCount
               && this.coalMaxHeight == factory.coalMaxHeight
               && this.coalMinHeight == factory.coalMinHeight
               && this.coalSize == factory.coalSize
               && Float.compare(factory.coordinateScale, this.coordinateScale) == 0
               && Float.compare(factory.depthNoiseScaleExponent, this.depthNoiseScaleExponent) == 0
               && Float.compare(factory.depthNoiseScaleX, this.depthNoiseScaleX) == 0
               && Float.compare(factory.depthNoiseScaleZ, this.depthNoiseScaleZ) == 0
               && this.diamondCount == factory.diamondCount
               && this.diamondMaxHeight == factory.diamondMaxHeight
               && this.diamondMinHeight == factory.diamondMinHeight
               && this.diamondSize == factory.diamondSize
               && this.dioriteCount == factory.dioriteCount
               && this.dioriteMaxHeight == factory.dioriteMaxHeight
               && this.dioriteMinHeight == factory.dioriteMinHeight
               && this.dioriteSize == factory.dioriteSize
               && this.dirtCount == factory.dirtCount
               && this.dirtMaxHeight == factory.dirtMaxHeight
               && this.dirtMinHeight == factory.dirtMinHeight
               && this.dirtSize == factory.dirtSize
               && this.dungeonChance == factory.dungeonChance
               && this.fixedBiome == factory.fixedBiome
               && this.goldCount == factory.goldCount
               && this.goldMaxHeight == factory.goldMaxHeight
               && this.goldMinHeight == factory.goldMinHeight
               && this.goldSize == factory.goldSize
               && this.graniteCount == factory.graniteCount
               && this.graniteMaxHeight == factory.graniteMaxHeight
               && this.graniteMinHeight == factory.graniteMinHeight
               && this.graniteSize == factory.graniteSize
               && this.gravelCount == factory.gravelCount
               && this.gravelMaxHeight == factory.gravelMaxHeight
               && this.gravelMinHeight == factory.gravelMinHeight
               && this.gravelSize == factory.gravelSize
               && Float.compare(factory.heightScale, this.heightScale) == 0
               && this.ironCount == factory.ironCount
               && this.ironMaxHeight == factory.ironMaxHeight
               && this.ironMinHeight == factory.ironMinHeight
               && this.ironSize == factory.ironSize
               && this.lapisCenterHeight == factory.lapisCenterHeight
               && this.lapisCount == factory.lapisCount
               && this.lapisSize == factory.lapisSize
               && this.lapisSpread == factory.lapisSpread
               && this.lavaLakeChance == factory.lavaLakeChance
               && Float.compare(factory.lowerLimitScale, this.lowerLimitScale) == 0
               && Float.compare(factory.mainNoiseScaleX, this.mainNoiseScaleX) == 0
               && Float.compare(factory.mainNoiseScaleY, this.mainNoiseScaleY) == 0
               && Float.compare(factory.mainNoiseScaleZ, this.mainNoiseScaleZ) == 0
               && this.redstoneCount == factory.redstoneCount
               && this.redstoneMaxHeight == factory.redstoneMaxHeight
               && this.redstoneMinHeight == factory.redstoneMinHeight
               && this.redstoneSize == factory.redstoneSize
               && this.riverSize == factory.riverSize
               && this.seaLevel == factory.seaLevel
               && Float.compare(factory.stretchY, this.stretchY) == 0
               && Float.compare(factory.upperLimitScale, this.upperLimitScale) == 0
               && this.useCaves == factory.useCaves
               && this.useDungeons == factory.useDungeons
               && this.useLavaLakes == factory.useLavaLakes
               && this.useLavaOceans == factory.useLavaOceans
               && this.useMineShafts == factory.useMineShafts
               && this.useRavines == factory.useRavines
               && this.useStrongholds == factory.useStrongholds
               && this.useTemples == factory.useTemples
               && this.useMonuments == factory.useMonuments
               && this.useVillages == factory.useVillages
               && this.useWaterLakes == factory.useWaterLakes
               && this.waterLakeChance == factory.waterLakeChance;
         } else {
            return false;
         }
      }

      public ChunkProviderSettings build() {
         return new ChunkProviderSettings(this, null);
      }

      public static ChunkProviderSettings.Factory jsonToFactory(String string) {
         if (string.isEmpty()) {
            return new ChunkProviderSettings.Factory();
         } else {
            try {
               return JSON_ADAPTER.fromJson(string, ChunkProviderSettings.Factory.class);
            } catch (Exception exception) {
               return new ChunkProviderSettings.Factory();
            }
         }
      }

      public String toString() {
         return JSON_ADAPTER.toJson(this);
      }

      public void setDefaults() {
         this.coordinateScale = 684.412F;
         this.heightScale = 684.412F;
         this.upperLimitScale = 512.0F;
         this.lowerLimitScale = 512.0F;
         this.depthNoiseScaleX = 200.0F;
         this.depthNoiseScaleZ = 200.0F;
         this.depthNoiseScaleExponent = 0.5F;
         this.mainNoiseScaleX = 80.0F;
         this.mainNoiseScaleY = 160.0F;
         this.mainNoiseScaleZ = 80.0F;
         this.baseSize = 8.5F;
         this.stretchY = 12.0F;
         this.biomeDepthWeight = 1.0F;
         this.biomeDepthOffset = 0.0F;
         this.biomeScaleWeight = 1.0F;
         this.biomeScaleOffset = 0.0F;
         this.seaLevel = 63;
         this.useCaves = true;
         this.useDungeons = true;
         this.dungeonChance = 8;
         this.useStrongholds = true;
         this.useVillages = true;
         this.useMineShafts = true;
         this.useTemples = true;
         this.useMonuments = true;
         this.useRavines = true;
         this.useWaterLakes = true;
         this.waterLakeChance = 4;
         this.useLavaLakes = true;
         this.lavaLakeChance = 80;
         this.useLavaOceans = false;
         this.fixedBiome = -1;
         this.biomeSize = 4;
         this.riverSize = 4;
         this.dirtSize = 33;
         this.dirtCount = 10;
         this.dirtMinHeight = 0;
         this.dirtMaxHeight = 256;
         this.gravelSize = 33;
         this.gravelCount = 8;
         this.gravelMinHeight = 0;
         this.gravelMaxHeight = 256;
         this.graniteSize = 33;
         this.graniteCount = 10;
         this.graniteMinHeight = 0;
         this.graniteMaxHeight = 80;
         this.dioriteSize = 33;
         this.dioriteCount = 10;
         this.dioriteMinHeight = 0;
         this.dioriteMaxHeight = 80;
         this.andesiteSize = 33;
         this.andesiteCount = 10;
         this.andesiteMinHeight = 0;
         this.andesiteMaxHeight = 80;
         this.coalSize = 17;
         this.coalCount = 20;
         this.coalMinHeight = 0;
         this.coalMaxHeight = 128;
         this.ironSize = 9;
         this.ironCount = 20;
         this.ironMinHeight = 0;
         this.ironMaxHeight = 64;
         this.goldSize = 9;
         this.goldCount = 2;
         this.goldMinHeight = 0;
         this.goldMaxHeight = 32;
         this.redstoneSize = 8;
         this.redstoneCount = 8;
         this.redstoneMinHeight = 0;
         this.redstoneMaxHeight = 16;
         this.diamondSize = 8;
         this.diamondCount = 1;
         this.diamondMinHeight = 0;
         this.diamondMaxHeight = 16;
         this.lapisSize = 7;
         this.lapisCount = 1;
         this.lapisCenterHeight = 16;
         this.lapisSpread = 16;
      }

      public Factory() {
         this.lowerLimitScale = 512.0F;
         this.depthNoiseScaleX = 200.0F;
         this.depthNoiseScaleZ = 200.0F;
         this.depthNoiseScaleExponent = 0.5F;
         this.mainNoiseScaleX = 80.0F;
         this.mainNoiseScaleY = 160.0F;
         this.mainNoiseScaleZ = 80.0F;
         this.baseSize = 8.5F;
         this.stretchY = 12.0F;
         this.biomeDepthWeight = 1.0F;
         this.biomeDepthOffset = 0.0F;
         this.biomeScaleWeight = 1.0F;
         this.biomeScaleOffset = 0.0F;
         this.seaLevel = 63;
         this.useCaves = true;
         this.useDungeons = true;
         this.dungeonChance = 8;
         this.useStrongholds = true;
         this.useVillages = true;
         this.useMineShafts = true;
         this.useTemples = true;
         this.useMonuments = true;
         this.useRavines = true;
         this.useWaterLakes = true;
         this.waterLakeChance = 4;
         this.useLavaLakes = true;
         this.lavaLakeChance = 80;
         this.useLavaOceans = false;
         this.fixedBiome = -1;
         this.biomeSize = 4;
         this.riverSize = 4;
         this.dirtSize = 33;
         this.dirtCount = 10;
         this.dirtMinHeight = 0;
         this.dirtMaxHeight = 256;
         this.gravelSize = 33;
         this.gravelCount = 8;
         this.gravelMinHeight = 0;
         this.gravelMaxHeight = 256;
         this.graniteSize = 33;
         this.graniteCount = 10;
         this.graniteMinHeight = 0;
         this.graniteMaxHeight = 80;
         this.dioriteSize = 33;
         this.dioriteCount = 10;
         this.dioriteMinHeight = 0;
         this.dioriteMaxHeight = 80;
         this.andesiteSize = 33;
         this.andesiteCount = 10;
         this.andesiteMinHeight = 0;
         this.andesiteMaxHeight = 80;
         this.coalSize = 17;
         this.coalCount = 20;
         this.coalMinHeight = 0;
         this.coalMaxHeight = 128;
         this.ironSize = 9;
         this.ironCount = 20;
         this.ironMinHeight = 0;
         this.ironMaxHeight = 64;
         this.goldSize = 9;
         this.goldCount = 2;
         this.goldMinHeight = 0;
         this.goldMaxHeight = 32;
         this.redstoneSize = 8;
         this.redstoneCount = 8;
         this.redstoneMinHeight = 0;
         this.redstoneMaxHeight = 16;
         this.diamondSize = 8;
         this.diamondCount = 1;
         this.diamondMinHeight = 0;
         this.diamondMaxHeight = 16;
         this.lapisSize = 7;
         this.lapisCount = 1;
         this.lapisCenterHeight = 16;
         this.lapisSpread = 16;
         this.setDefaults();
      }

      public int hashCode() {
         int n = this.coordinateScale != 0.0F ? Float.floatToIntBits(this.coordinateScale) : 0;
         n = 31 * n + (this.heightScale != 0.0F ? Float.floatToIntBits(this.heightScale) : 0);
         n = 31 * n + (this.upperLimitScale != 0.0F ? Float.floatToIntBits(this.upperLimitScale) : 0);
         n = 31 * n + (this.lowerLimitScale != 0.0F ? Float.floatToIntBits(this.lowerLimitScale) : 0);
         n = 31 * n + (this.depthNoiseScaleX != 0.0F ? Float.floatToIntBits(this.depthNoiseScaleX) : 0);
         n = 31 * n + (this.depthNoiseScaleZ != 0.0F ? Float.floatToIntBits(this.depthNoiseScaleZ) : 0);
         n = 31 * n + (this.depthNoiseScaleExponent != 0.0F ? Float.floatToIntBits(this.depthNoiseScaleExponent) : 0);
         n = 31 * n + (this.mainNoiseScaleX != 0.0F ? Float.floatToIntBits(this.mainNoiseScaleX) : 0);
         n = 31 * n + (this.mainNoiseScaleY != 0.0F ? Float.floatToIntBits(this.mainNoiseScaleY) : 0);
         n = 31 * n + (this.mainNoiseScaleZ != 0.0F ? Float.floatToIntBits(this.mainNoiseScaleZ) : 0);
         n = 31 * n + (this.baseSize != 0.0F ? Float.floatToIntBits(this.baseSize) : 0);
         n = 31 * n + (this.stretchY != 0.0F ? Float.floatToIntBits(this.stretchY) : 0);
         n = 31 * n + (this.biomeDepthWeight != 0.0F ? Float.floatToIntBits(this.biomeDepthWeight) : 0);
         n = 31 * n + (this.biomeDepthOffset != 0.0F ? Float.floatToIntBits(this.biomeDepthOffset) : 0);
         n = 31 * n + (this.biomeScaleWeight != 0.0F ? Float.floatToIntBits(this.biomeScaleWeight) : 0);
         n = 31 * n + (this.biomeScaleOffset != 0.0F ? Float.floatToIntBits(this.biomeScaleOffset) : 0);
         n = 31 * n + this.seaLevel;
         n = 31 * n + (this.useCaves ? 1 : 0);
         n = 31 * n + (this.useDungeons ? 1 : 0);
         n = 31 * n + this.dungeonChance;
         n = 31 * n + (this.useStrongholds ? 1 : 0);
         n = 31 * n + (this.useVillages ? 1 : 0);
         n = 31 * n + (this.useMineShafts ? 1 : 0);
         n = 31 * n + (this.useTemples ? 1 : 0);
         n = 31 * n + (this.useMonuments ? 1 : 0);
         n = 31 * n + (this.useRavines ? 1 : 0);
         n = 31 * n + (this.useWaterLakes ? 1 : 0);
         n = 31 * n + this.waterLakeChance;
         n = 31 * n + (this.useLavaLakes ? 1 : 0);
         n = 31 * n + this.lavaLakeChance;
         n = 31 * n + (this.useLavaOceans ? 1 : 0);
         n = 31 * n + this.fixedBiome;
         n = 31 * n + this.biomeSize;
         n = 31 * n + this.riverSize;
         n = 31 * n + this.dirtSize;
         n = 31 * n + this.dirtCount;
         n = 31 * n + this.dirtMinHeight;
         n = 31 * n + this.dirtMaxHeight;
         n = 31 * n + this.gravelSize;
         n = 31 * n + this.gravelCount;
         n = 31 * n + this.gravelMinHeight;
         n = 31 * n + this.gravelMaxHeight;
         n = 31 * n + this.graniteSize;
         n = 31 * n + this.graniteCount;
         n = 31 * n + this.graniteMinHeight;
         n = 31 * n + this.graniteMaxHeight;
         n = 31 * n + this.dioriteSize;
         n = 31 * n + this.dioriteCount;
         n = 31 * n + this.dioriteMinHeight;
         n = 31 * n + this.dioriteMaxHeight;
         n = 31 * n + this.andesiteSize;
         n = 31 * n + this.andesiteCount;
         n = 31 * n + this.andesiteMinHeight;
         n = 31 * n + this.andesiteMaxHeight;
         n = 31 * n + this.coalSize;
         n = 31 * n + this.coalCount;
         n = 31 * n + this.coalMinHeight;
         n = 31 * n + this.coalMaxHeight;
         n = 31 * n + this.ironSize;
         n = 31 * n + this.ironCount;
         n = 31 * n + this.ironMinHeight;
         n = 31 * n + this.ironMaxHeight;
         n = 31 * n + this.goldSize;
         n = 31 * n + this.goldCount;
         n = 31 * n + this.goldMinHeight;
         n = 31 * n + this.goldMaxHeight;
         n = 31 * n + this.redstoneSize;
         n = 31 * n + this.redstoneCount;
         n = 31 * n + this.redstoneMinHeight;
         n = 31 * n + this.redstoneMaxHeight;
         n = 31 * n + this.diamondSize;
         n = 31 * n + this.diamondCount;
         n = 31 * n + this.diamondMinHeight;
         n = 31 * n + this.diamondMaxHeight;
         n = 31 * n + this.lapisSize;
         n = 31 * n + this.lapisCount;
         n = 31 * n + this.lapisCenterHeight;
         return 31 * n + this.lapisSpread;
      }
   }

   public static class Serializer implements JsonDeserializer<ChunkProviderSettings.Factory>, JsonSerializer<ChunkProviderSettings.Factory> {
      public ChunkProviderSettings.Factory deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         ChunkProviderSettings.Factory factory = new ChunkProviderSettings.Factory();

         try {
            factory.coordinateScale = JsonUtils.getFloat(asJsonObject, "coordinateScale", factory.coordinateScale);
            factory.heightScale = JsonUtils.getFloat(asJsonObject, "heightScale", factory.heightScale);
            factory.lowerLimitScale = JsonUtils.getFloat(asJsonObject, "lowerLimitScale", factory.lowerLimitScale);
            factory.upperLimitScale = JsonUtils.getFloat(asJsonObject, "upperLimitScale", factory.upperLimitScale);
            factory.depthNoiseScaleX = JsonUtils.getFloat(asJsonObject, "depthNoiseScaleX", factory.depthNoiseScaleX);
            factory.depthNoiseScaleZ = JsonUtils.getFloat(asJsonObject, "depthNoiseScaleZ", factory.depthNoiseScaleZ);
            factory.depthNoiseScaleExponent = JsonUtils.getFloat(asJsonObject, "depthNoiseScaleExponent", factory.depthNoiseScaleExponent);
            factory.mainNoiseScaleX = JsonUtils.getFloat(asJsonObject, "mainNoiseScaleX", factory.mainNoiseScaleX);
            factory.mainNoiseScaleY = JsonUtils.getFloat(asJsonObject, "mainNoiseScaleY", factory.mainNoiseScaleY);
            factory.mainNoiseScaleZ = JsonUtils.getFloat(asJsonObject, "mainNoiseScaleZ", factory.mainNoiseScaleZ);
            factory.baseSize = JsonUtils.getFloat(asJsonObject, "baseSize", factory.baseSize);
            factory.stretchY = JsonUtils.getFloat(asJsonObject, "stretchY", factory.stretchY);
            factory.biomeDepthWeight = JsonUtils.getFloat(asJsonObject, "biomeDepthWeight", factory.biomeDepthWeight);
            factory.biomeDepthOffset = JsonUtils.getFloat(asJsonObject, "biomeDepthOffset", factory.biomeDepthOffset);
            factory.biomeScaleWeight = JsonUtils.getFloat(asJsonObject, "biomeScaleWeight", factory.biomeScaleWeight);
            factory.biomeScaleOffset = JsonUtils.getFloat(asJsonObject, "biomeScaleOffset", factory.biomeScaleOffset);
            factory.seaLevel = JsonUtils.getInt(asJsonObject, "seaLevel", factory.seaLevel);
            factory.useCaves = JsonUtils.getBoolean(asJsonObject, "useCaves", factory.useCaves);
            factory.useDungeons = JsonUtils.getBoolean(asJsonObject, "useDungeons", factory.useDungeons);
            factory.dungeonChance = JsonUtils.getInt(asJsonObject, "dungeonChance", factory.dungeonChance);
            factory.useStrongholds = JsonUtils.getBoolean(asJsonObject, "useStrongholds", factory.useStrongholds);
            factory.useVillages = JsonUtils.getBoolean(asJsonObject, "useVillages", factory.useVillages);
            factory.useMineShafts = JsonUtils.getBoolean(asJsonObject, "useMineShafts", factory.useMineShafts);
            factory.useTemples = JsonUtils.getBoolean(asJsonObject, "useTemples", factory.useTemples);
            factory.useMonuments = JsonUtils.getBoolean(asJsonObject, "useMonuments", factory.useMonuments);
            factory.useRavines = JsonUtils.getBoolean(asJsonObject, "useRavines", factory.useRavines);
            factory.useWaterLakes = JsonUtils.getBoolean(asJsonObject, "useWaterLakes", factory.useWaterLakes);
            factory.waterLakeChance = JsonUtils.getInt(asJsonObject, "waterLakeChance", factory.waterLakeChance);
            factory.useLavaLakes = JsonUtils.getBoolean(asJsonObject, "useLavaLakes", factory.useLavaLakes);
            factory.lavaLakeChance = JsonUtils.getInt(asJsonObject, "lavaLakeChance", factory.lavaLakeChance);
            factory.useLavaOceans = JsonUtils.getBoolean(asJsonObject, "useLavaOceans", factory.useLavaOceans);
            factory.fixedBiome = JsonUtils.getInt(asJsonObject, "fixedBiome", factory.fixedBiome);
            if (factory.fixedBiome >= 38 || factory.fixedBiome < -1) {
               factory.fixedBiome = -1;
            } else if (factory.fixedBiome >= BiomeGenBase.hell.biomeID) {
               factory.fixedBiome += 2;
            }

            factory.biomeSize = JsonUtils.getInt(asJsonObject, "biomeSize", factory.biomeSize);
            factory.riverSize = JsonUtils.getInt(asJsonObject, "riverSize", factory.riverSize);
            factory.dirtSize = JsonUtils.getInt(asJsonObject, "dirtSize", factory.dirtSize);
            factory.dirtCount = JsonUtils.getInt(asJsonObject, "dirtCount", factory.dirtCount);
            factory.dirtMinHeight = JsonUtils.getInt(asJsonObject, "dirtMinHeight", factory.dirtMinHeight);
            factory.dirtMaxHeight = JsonUtils.getInt(asJsonObject, "dirtMaxHeight", factory.dirtMaxHeight);
            factory.gravelSize = JsonUtils.getInt(asJsonObject, "gravelSize", factory.gravelSize);
            factory.gravelCount = JsonUtils.getInt(asJsonObject, "gravelCount", factory.gravelCount);
            factory.gravelMinHeight = JsonUtils.getInt(asJsonObject, "gravelMinHeight", factory.gravelMinHeight);
            factory.gravelMaxHeight = JsonUtils.getInt(asJsonObject, "gravelMaxHeight", factory.gravelMaxHeight);
            factory.graniteSize = JsonUtils.getInt(asJsonObject, "graniteSize", factory.graniteSize);
            factory.graniteCount = JsonUtils.getInt(asJsonObject, "graniteCount", factory.graniteCount);
            factory.graniteMinHeight = JsonUtils.getInt(asJsonObject, "graniteMinHeight", factory.graniteMinHeight);
            factory.graniteMaxHeight = JsonUtils.getInt(asJsonObject, "graniteMaxHeight", factory.graniteMaxHeight);
            factory.dioriteSize = JsonUtils.getInt(asJsonObject, "dioriteSize", factory.dioriteSize);
            factory.dioriteCount = JsonUtils.getInt(asJsonObject, "dioriteCount", factory.dioriteCount);
            factory.dioriteMinHeight = JsonUtils.getInt(asJsonObject, "dioriteMinHeight", factory.dioriteMinHeight);
            factory.dioriteMaxHeight = JsonUtils.getInt(asJsonObject, "dioriteMaxHeight", factory.dioriteMaxHeight);
            factory.andesiteSize = JsonUtils.getInt(asJsonObject, "andesiteSize", factory.andesiteSize);
            factory.andesiteCount = JsonUtils.getInt(asJsonObject, "andesiteCount", factory.andesiteCount);
            factory.andesiteMinHeight = JsonUtils.getInt(asJsonObject, "andesiteMinHeight", factory.andesiteMinHeight);
            factory.andesiteMaxHeight = JsonUtils.getInt(asJsonObject, "andesiteMaxHeight", factory.andesiteMaxHeight);
            factory.coalSize = JsonUtils.getInt(asJsonObject, "coalSize", factory.coalSize);
            factory.coalCount = JsonUtils.getInt(asJsonObject, "coalCount", factory.coalCount);
            factory.coalMinHeight = JsonUtils.getInt(asJsonObject, "coalMinHeight", factory.coalMinHeight);
            factory.coalMaxHeight = JsonUtils.getInt(asJsonObject, "coalMaxHeight", factory.coalMaxHeight);
            factory.ironSize = JsonUtils.getInt(asJsonObject, "ironSize", factory.ironSize);
            factory.ironCount = JsonUtils.getInt(asJsonObject, "ironCount", factory.ironCount);
            factory.ironMinHeight = JsonUtils.getInt(asJsonObject, "ironMinHeight", factory.ironMinHeight);
            factory.ironMaxHeight = JsonUtils.getInt(asJsonObject, "ironMaxHeight", factory.ironMaxHeight);
            factory.goldSize = JsonUtils.getInt(asJsonObject, "goldSize", factory.goldSize);
            factory.goldCount = JsonUtils.getInt(asJsonObject, "goldCount", factory.goldCount);
            factory.goldMinHeight = JsonUtils.getInt(asJsonObject, "goldMinHeight", factory.goldMinHeight);
            factory.goldMaxHeight = JsonUtils.getInt(asJsonObject, "goldMaxHeight", factory.goldMaxHeight);
            factory.redstoneSize = JsonUtils.getInt(asJsonObject, "redstoneSize", factory.redstoneSize);
            factory.redstoneCount = JsonUtils.getInt(asJsonObject, "redstoneCount", factory.redstoneCount);
            factory.redstoneMinHeight = JsonUtils.getInt(asJsonObject, "redstoneMinHeight", factory.redstoneMinHeight);
            factory.redstoneMaxHeight = JsonUtils.getInt(asJsonObject, "redstoneMaxHeight", factory.redstoneMaxHeight);
            factory.diamondSize = JsonUtils.getInt(asJsonObject, "diamondSize", factory.diamondSize);
            factory.diamondCount = JsonUtils.getInt(asJsonObject, "diamondCount", factory.diamondCount);
            factory.diamondMinHeight = JsonUtils.getInt(asJsonObject, "diamondMinHeight", factory.diamondMinHeight);
            factory.diamondMaxHeight = JsonUtils.getInt(asJsonObject, "diamondMaxHeight", factory.diamondMaxHeight);
            factory.lapisSize = JsonUtils.getInt(asJsonObject, "lapisSize", factory.lapisSize);
            factory.lapisCount = JsonUtils.getInt(asJsonObject, "lapisCount", factory.lapisCount);
            factory.lapisCenterHeight = JsonUtils.getInt(asJsonObject, "lapisCenterHeight", factory.lapisCenterHeight);
            factory.lapisSpread = JsonUtils.getInt(asJsonObject, "lapisSpread", factory.lapisSpread);
         } catch (Exception exception) {
         }

         return factory;
      }

      public JsonElement serialize(ChunkProviderSettings.Factory factory, Type type, JsonSerializationContext jsonSerializationContext) {
         JsonObject jsonObject = new JsonObject();
         jsonObject.addProperty("coordinateScale", factory.coordinateScale);
         jsonObject.addProperty("heightScale", factory.heightScale);
         jsonObject.addProperty("lowerLimitScale", factory.lowerLimitScale);
         jsonObject.addProperty("upperLimitScale", factory.upperLimitScale);
         jsonObject.addProperty("depthNoiseScaleX", factory.depthNoiseScaleX);
         jsonObject.addProperty("depthNoiseScaleZ", factory.depthNoiseScaleZ);
         jsonObject.addProperty("depthNoiseScaleExponent", factory.depthNoiseScaleExponent);
         jsonObject.addProperty("mainNoiseScaleX", factory.mainNoiseScaleX);
         jsonObject.addProperty("mainNoiseScaleY", factory.mainNoiseScaleY);
         jsonObject.addProperty("mainNoiseScaleZ", factory.mainNoiseScaleZ);
         jsonObject.addProperty("baseSize", factory.baseSize);
         jsonObject.addProperty("stretchY", factory.stretchY);
         jsonObject.addProperty("biomeDepthWeight", factory.biomeDepthWeight);
         jsonObject.addProperty("biomeDepthOffset", factory.biomeDepthOffset);
         jsonObject.addProperty("biomeScaleWeight", factory.biomeScaleWeight);
         jsonObject.addProperty("biomeScaleOffset", factory.biomeScaleOffset);
         jsonObject.addProperty("seaLevel", factory.seaLevel);
         jsonObject.addProperty("useCaves", factory.useCaves);
         jsonObject.addProperty("useDungeons", factory.useDungeons);
         jsonObject.addProperty("dungeonChance", factory.dungeonChance);
         jsonObject.addProperty("useStrongholds", factory.useStrongholds);
         jsonObject.addProperty("useVillages", factory.useVillages);
         jsonObject.addProperty("useMineShafts", factory.useMineShafts);
         jsonObject.addProperty("useTemples", factory.useTemples);
         jsonObject.addProperty("useMonuments", factory.useMonuments);
         jsonObject.addProperty("useRavines", factory.useRavines);
         jsonObject.addProperty("useWaterLakes", factory.useWaterLakes);
         jsonObject.addProperty("waterLakeChance", factory.waterLakeChance);
         jsonObject.addProperty("useLavaLakes", factory.useLavaLakes);
         jsonObject.addProperty("lavaLakeChance", factory.lavaLakeChance);
         jsonObject.addProperty("useLavaOceans", factory.useLavaOceans);
         jsonObject.addProperty("fixedBiome", factory.fixedBiome);
         jsonObject.addProperty("biomeSize", factory.biomeSize);
         jsonObject.addProperty("riverSize", factory.riverSize);
         jsonObject.addProperty("dirtSize", factory.dirtSize);
         jsonObject.addProperty("dirtCount", factory.dirtCount);
         jsonObject.addProperty("dirtMinHeight", factory.dirtMinHeight);
         jsonObject.addProperty("dirtMaxHeight", factory.dirtMaxHeight);
         jsonObject.addProperty("gravelSize", factory.gravelSize);
         jsonObject.addProperty("gravelCount", factory.gravelCount);
         jsonObject.addProperty("gravelMinHeight", factory.gravelMinHeight);
         jsonObject.addProperty("gravelMaxHeight", factory.gravelMaxHeight);
         jsonObject.addProperty("graniteSize", factory.graniteSize);
         jsonObject.addProperty("graniteCount", factory.graniteCount);
         jsonObject.addProperty("graniteMinHeight", factory.graniteMinHeight);
         jsonObject.addProperty("graniteMaxHeight", factory.graniteMaxHeight);
         jsonObject.addProperty("dioriteSize", factory.dioriteSize);
         jsonObject.addProperty("dioriteCount", factory.dioriteCount);
         jsonObject.addProperty("dioriteMinHeight", factory.dioriteMinHeight);
         jsonObject.addProperty("dioriteMaxHeight", factory.dioriteMaxHeight);
         jsonObject.addProperty("andesiteSize", factory.andesiteSize);
         jsonObject.addProperty("andesiteCount", factory.andesiteCount);
         jsonObject.addProperty("andesiteMinHeight", factory.andesiteMinHeight);
         jsonObject.addProperty("andesiteMaxHeight", factory.andesiteMaxHeight);
         jsonObject.addProperty("coalSize", factory.coalSize);
         jsonObject.addProperty("coalCount", factory.coalCount);
         jsonObject.addProperty("coalMinHeight", factory.coalMinHeight);
         jsonObject.addProperty("coalMaxHeight", factory.coalMaxHeight);
         jsonObject.addProperty("ironSize", factory.ironSize);
         jsonObject.addProperty("ironCount", factory.ironCount);
         jsonObject.addProperty("ironMinHeight", factory.ironMinHeight);
         jsonObject.addProperty("ironMaxHeight", factory.ironMaxHeight);
         jsonObject.addProperty("goldSize", factory.goldSize);
         jsonObject.addProperty("goldCount", factory.goldCount);
         jsonObject.addProperty("goldMinHeight", factory.goldMinHeight);
         jsonObject.addProperty("goldMaxHeight", factory.goldMaxHeight);
         jsonObject.addProperty("redstoneSize", factory.redstoneSize);
         jsonObject.addProperty("redstoneCount", factory.redstoneCount);
         jsonObject.addProperty("redstoneMinHeight", factory.redstoneMinHeight);
         jsonObject.addProperty("redstoneMaxHeight", factory.redstoneMaxHeight);
         jsonObject.addProperty("diamondSize", factory.diamondSize);
         jsonObject.addProperty("diamondCount", factory.diamondCount);
         jsonObject.addProperty("diamondMinHeight", factory.diamondMinHeight);
         jsonObject.addProperty("diamondMaxHeight", factory.diamondMaxHeight);
         jsonObject.addProperty("lapisSize", factory.lapisSize);
         jsonObject.addProperty("lapisCount", factory.lapisCount);
         jsonObject.addProperty("lapisCenterHeight", factory.lapisCenterHeight);
         jsonObject.addProperty("lapisSpread", factory.lapisSpread);
         return jsonObject;
      }
   }
}
