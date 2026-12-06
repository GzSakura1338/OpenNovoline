package wtf.novoline.utils;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.enums.RelationType;
import ninja.leaping.configurate.ConfigurationNode;
import wtf.novoline.Novoline;
import wtf.novoline.config.ConfigFile;

public final class RelationManager {
   private final ConfigFile file;
   private final Map<String, RelationType> relations;
   private final Logger logger = LogManager.getLogger();

   private void run2() {
      RelationType[] relationTypeArray = RelationType.values();
      Set set = this.file.getRoot().getChildrenMap().entrySet();
      int n = 6;
      Object2ObjectArrayMap object2ObjectArrayMap = new Object2ObjectArrayMap();

      for (Entry entry : (Iterable<Entry>) (set)) {
         String string = entry.getKey().toString().toLowerCase(Locale.ROOT);
         RelationType relationType = relationTypeArray[((ConfigurationNode)entry.getValue()).getInt()];
         object2ObjectArrayMap.put(string, relationType);
      }

      this.relations.putAll(object2ObjectArrayMap);
   }

   public boolean checkText2(String string, @NotNull RelationType relationType) {
      if (Strings.isBlank(string)) {
         return false;
      } else {
         String string2 = string.toLowerCase(Locale.ROOT);
         return this.relations.get(string2) == relationType;
      }
   }

   @Nullable
   public RelationType getRelation(String string) {
      if (Strings.isBlank(string)) {
         return null;
      } else {
         String string2 = string.toLowerCase(Locale.ROOT);
         return (RelationType)this.relations.get(string2);
      }
   }

   public boolean checkText3(String string, @NotNull RelationType relationType) {
      if (Strings.isBlank(string)) {
         return false;
      } else {
         String string2 = string.toLowerCase(Locale.ROOT);
         RelationType relationType2 = (RelationType)this.relations.get(string2);
         boolean flag = relationType2 == relationType && this.relations.remove(string2) == relationType2;
         if (flag) {
            this.run();
         }

         return flag;
      }
   }

   public boolean checkText(String string) {
      Checks.notBlank(string, "name");
      int n = 6;
      String string2 = string.toLowerCase(Locale.ROOT);
      boolean flag = this.relations.remove(string2) != null;
      if (flag) {
         this.run();
      }

      return flag;
   }

   public List<String> getNames(@NotNull RelationType relationType) {
      return (List<String>)this.relations
         .entrySet()
         .stream()
         .filter(entry -> entry.getValue() == relationType)
         .map(Entry::getKey)
         .collect(Collectors.toCollection(ObjectArrayList::new));
   }

   public boolean checkText(String string, @NotNull RelationType relationType) {
      Checks.notBlank(string, "name");
      boolean flag = false;
      String string2 = string.toLowerCase(Locale.ROOT);
      RelationType relationType2 = (RelationType)this.relations.get(string2);
      if (relationType2 == relationType) {
         return false;
      } else {
         boolean flag2 = this.relations.put(string2, relationType) == relationType2;
         if (flag2) {
            this.run();
         }

         return flag2;
      }
   }

   public Logger getLogger() {
      return this.logger;
   }

   public ConfigFile getFile() {
      return this.file;
   }

   public boolean checkRelationType(@NotNull RelationType relationType, @NotNull Predicate<Entry<String, RelationType>> predicate) {
      boolean flag = this.relations.entrySet().removeIf(predicate);
      int n = 6;
      if (flag) {
         this.run();
      }

      return flag;
   }

   public RelationManager(@NotNull Novoline novoline, @NotNull String string) {
      this.relations = new Object2ObjectArrayMap<>();
      this.file = ConfigFile.of(novoline.getDataDirectory().resolve(string));
      this.file.load();
      this.run2();
   }

   private void run() {
      ConfigurationNode configurationNode = this.file.getLoader().getConfigurationNode2();
      Iterator iterator = this.relations.entrySet().iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         Entry entry = (Entry)iterator.next();
         String string = (String)entry.getKey();
         RelationType relationType = (RelationType)entry.getValue();
         configurationNode.getNode(string).setValue(relationType.ordinal());
      }

      this.file.setRoot(configurationNode);
   }
}
