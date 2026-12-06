package ninja.leaping.configurate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentMap;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class MapConfigValue extends ConfigValue {
   public volatile ConcurrentMap<Object, SimpleConfigurationNode> values = this.newMap();

   @Override
   public @Nullable Object getValue() {
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      ValueType.createTextArray();

      for (Entry entry : this.values.entrySet()) {
         linkedHashMap.put(entry.getKey(), ((SimpleConfigurationNode)entry.getValue()).getValue2());
      }

      return linkedHashMap;
   }

   @Override
   public @NonNull Iterable<SimpleConfigurationNode> getIterable() {
      return this.values.values();
   }

   @Override
   public ValueType getValueType() {
      return ValueType.MAP;
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode2(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      String[] stringArray = ValueType.createTextArray();
      return simpleConfigurationNode == null ? (SimpleConfigurationNode)this.values.remove(object) : (SimpleConfigurationNode)this.values.putIfAbsent(object, simpleConfigurationNode);
   }

   public MapConfigValue(SimpleConfigurationNode simpleConfigurationNode) {
      super(simpleConfigurationNode);
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable Object object) {
      return (SimpleConfigurationNode)this.values.get(object);
   }

   @Override
   public void setValue(@Nullable Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (object instanceof Map) {
         ConcurrentMap concurrentMap = this.newMap();

         for (Entry entry : (Iterable<Entry>) (((Map)object).entrySet())) {
            if (entry.getValue() != null) {
               SimpleConfigurationNode simpleConfigurationNode = this.simpleConfigurationNode.createNode(entry.getKey());
               concurrentMap.put(entry.getKey(), simpleConfigurationNode);
               simpleConfigurationNode.attached = true;
               simpleConfigurationNode.setValue(entry.getValue());
            }
         }

         synchronized (this) {
            ConcurrentMap concurrentMap2 = this.values;
            this.values = concurrentMap;
            detachChildren(concurrentMap2);
         }
      } else {
         throw new IllegalArgumentException("Map configuration values can only be set to values of type Map");
      }
   }

   public String toString() {
      return "MapConfigValue{values=" + this.values + '}';
   }

   private static void detachChildren(Map<Object, SimpleConfigurationNode> map) {
      ValueType.createTextArray();

      for (SimpleConfigurationNode simpleConfigurationNode : map.values()) {
         simpleConfigurationNode.attached = false;
         simpleConfigurationNode.run2();
      }
   }

   @Override
   public @Nullable SimpleConfigurationNode computeSimpleConfigurationNode(@NonNull Object object, @Nullable SimpleConfigurationNode simpleConfigurationNode) {
      String[] stringArray = ValueType.createTextArray();
      return simpleConfigurationNode == null ? (SimpleConfigurationNode)this.values.remove(object) : (SimpleConfigurationNode)this.values.put(object, simpleConfigurationNode);
   }

   @Override
   public void run() {
      synchronized (this) {
         ConcurrentMap concurrentMap = this.values;
         this.values = this.newMap();
         detachChildren(concurrentMap);
      }
   }

   private ConcurrentMap<Object, SimpleConfigurationNode> newMap() {
      return this.simpleConfigurationNode.getOptions().getMapFactory().create();
   }

   public boolean equals(Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MapConfigValue mapConfigValue = (MapConfigValue)object;
         return Objects.equals(this.values, mapConfigValue.values);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.values.hashCode();
   }

   public @NonNull MapConfigValue computeConfigValue(@NonNull SimpleConfigurationNode simpleConfigurationNode) {
      ValueType.createTextArray();
      MapConfigValue mapConfigValue = new MapConfigValue(simpleConfigurationNode);

      for (Entry entry : this.values.entrySet()) {
         mapConfigValue.values.put(entry.getKey(), ((SimpleConfigurationNode)entry.getValue()).computeSimpleConfigurationNode(simpleConfigurationNode));
      }

      return mapConfigValue;
   }
}
