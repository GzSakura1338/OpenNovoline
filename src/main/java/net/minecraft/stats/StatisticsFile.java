package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatisticsFile extends StatFileWriter {
   private static final Logger logger = LogManager.getLogger();
   private final File statsFile;
   private final MinecraftServer mcServer;
   private int lastStatUpdateTick;
   private final Set<StatBase> dirtyStats = Sets.<StatBase>newHashSet();
   private boolean hasAchievementDataChanged;

   public void markAllDirty() {
      this.dirtyStats.addAll(this.statsData.keySet());
   }

   public void saveStatFile() {
      try {
         FileUtils.writeStringToFile(this.statsFile, dumpJson(this.statsData));
      } catch (IOException ioException) {
         logger.error("Couldn't save stats", ioException);
      }
   }

   public boolean hasAchievementDataChanged() {
      return this.hasAchievementDataChanged;
   }

   public StatisticsFile(MinecraftServer mcServer, File statsFile) {
      this.lastStatUpdateTick = -300;
      this.hasAchievementDataChanged = false;
      this.mcServer = mcServer;
      this.statsFile = statsFile;
   }

   public static String dumpJson(Map<StatBase, TupleIntJsonSerializable> map) {
      JsonObject jsonObject = new JsonObject();

      for (Entry entry : map.entrySet()) {
         if (((TupleIntJsonSerializable)entry.getValue()).getJsonSerializableValue() != null) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("value", ((TupleIntJsonSerializable)entry.getValue()).getIntegerValue());

            try {
               jsonObject2.add("progress", ((TupleIntJsonSerializable)entry.getValue()).<IJsonSerializable>getJsonSerializableValue().getSerializableElement());
            } catch (Throwable throwable) {
               logger.warn("Couldn't save statistic " + ((StatBase)entry.getKey()).getStatName() + ": error serializing progress", throwable);
            }

            jsonObject.add(((StatBase)entry.getKey()).statId, jsonObject2);
         } else {
            jsonObject.addProperty(((StatBase)entry.getKey()).statId, ((TupleIntJsonSerializable)entry.getValue()).getIntegerValue());
         }
      }

      return jsonObject.toString();
   }

   public void sendAchievements(EntityPlayerMP entityPlayerMP) {
      HashMap hashMap = Maps.newHashMap();

      for (Achievement achievement : AchievementList.achievementList) {
         if (this.hasAchievementUnlocked(achievement)) {
            hashMap.put(achievement, this.readStat(achievement));
            this.dirtyStats.remove(achievement);
         }
      }

      entityPlayerMP.playerNetServerHandler.sendPacket(new S37PacketStatistics(hashMap));
   }

   public Map<StatBase, TupleIntJsonSerializable> parseJson(String string) {
      JsonElement jsonElement = new JsonParser().parse(string);
      if (!jsonElement.isJsonObject()) {
         return Maps.<StatBase, TupleIntJsonSerializable>newHashMap();
      } else {
         JsonObject jsonObject = jsonElement.getAsJsonObject();
         HashMap hashMap = Maps.newHashMap();

         for (Entry entry : jsonObject.entrySet()) {
            StatBase statBase = StatList.getOneShotStat((String)entry.getKey());
            if (statBase != null) {
               TupleIntJsonSerializable tupleIntJsonSerializable = new TupleIntJsonSerializable();
               if (((JsonElement)entry.getValue()).isJsonPrimitive() && ((JsonElement)entry.getValue()).getAsJsonPrimitive().isNumber()) {
                  tupleIntJsonSerializable.setIntegerValue(((JsonElement)entry.getValue()).getAsInt());
               } else if (((JsonElement)entry.getValue()).isJsonObject()) {
                  JsonObject asJsonObject = ((JsonElement)entry.getValue()).getAsJsonObject();
                  if (asJsonObject.has("value") && asJsonObject.get("value").isJsonPrimitive() && asJsonObject.get("value").getAsJsonPrimitive().isNumber()) {
                     tupleIntJsonSerializable.setIntegerValue(asJsonObject.getAsJsonPrimitive("value").getAsInt());
                  }

                  if (asJsonObject.has("progress") && statBase.getSerializableClass() != null) {
                     try {
                        Constructor constructor = statBase.getSerializableClass().getConstructor();
                        IJsonSerializable iJsonSerializable = (IJsonSerializable)constructor.newInstance();
                        iJsonSerializable.fromJson(asJsonObject.get("progress"));
                        tupleIntJsonSerializable.setJsonSerializableValue(iJsonSerializable);
                     } catch (Throwable throwable) {
                        logger.warn("Invalid statistic progress in " + this.statsFile, throwable);
                     }
                  }
               }

               hashMap.put(statBase, tupleIntJsonSerializable);
            } else {
               logger.warn("Invalid statistic in " + this.statsFile + ": Don't know what " + (String)entry.getKey() + " is");
            }
         }

         return hashMap;
      }
   }

   public void sendStats(EntityPlayerMP entityPlayerMP) {
      int tickCounter = this.mcServer.getTickCounter();
      HashMap hashMap = Maps.newHashMap();
      if (this.hasAchievementDataChanged || tickCounter - this.lastStatUpdateTick > 300) {
         this.lastStatUpdateTick = tickCounter;

         for (StatBase statBase : this.getDirtyStats()) {
            hashMap.put(statBase, this.readStat(statBase));
         }
      }

      entityPlayerMP.playerNetServerHandler.sendPacket(new S37PacketStatistics(hashMap));
   }

   public Set<StatBase> getDirtyStats() {
      HashSet hashSet = Sets.newHashSet(this.dirtyStats);
      this.dirtyStats.clear();
      this.hasAchievementDataChanged = false;
      return hashSet;
   }

   public void readStatFile() {
      if (this.statsFile.isFile()) {
         try {
            this.statsData.clear();
            this.statsData.putAll(this.parseJson(FileUtils.readFileToString(this.statsFile)));
         } catch (IOException ioException) {
            logger.error("Couldn't read statistics file " + this.statsFile, ioException);
         } catch (JsonParseException jsonParseException) {
            logger.error("Couldn't parse statistics file " + this.statsFile, jsonParseException);
         }
      }
   }

   @Override
   public void unlockAchievement(EntityPlayer entityPlayer, StatBase statBase, int n) {
      int n2 = statBase.isAchievement() ? this.readStat(statBase) : 0;
      super.unlockAchievement(entityPlayer, statBase, n);
      this.dirtyStats.add(statBase);
      if (statBase.isAchievement() && n2 == 0 && n > 0) {
         this.hasAchievementDataChanged = true;
         if (this.mcServer.isAnnouncingPlayerAchievements()) {
            this.mcServer
               .getConfigurationManager()
               .sendChatMsg(new ChatComponentTranslation("chat.type.achievement", entityPlayer.getDisplayName(), statBase.createChatComponent()));
         }
      }

      if (statBase.isAchievement() && n2 > 0 && n == 0) {
         this.hasAchievementDataChanged = true;
         if (this.mcServer.isAnnouncingPlayerAchievements()) {
            this.mcServer
               .getConfigurationManager()
               .sendChatMsg(new ChatComponentTranslation("chat.type.achievement.taken", entityPlayer.getDisplayName(), statBase.createChatComponent()));
         }
      }
   }
}
