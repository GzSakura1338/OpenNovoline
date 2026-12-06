package ninja.leaping.configurate;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList.Builder;
import com.google.common.reflect.TypeToken;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ninja.leaping.configurate.objectmapping.ObjectMappingException;
import ninja.leaping.configurate.objectmapping.serialize.TypeSerializer;

public class SimpleConfigurationNode implements ConfigurationNode {
   private final @NonNull ConfigurationOptions options;
   private volatile @NonNull ConfigValue value;
   private @Nullable SimpleConfigurationNode parent;
   public volatile @Nullable Object key;
   public volatile boolean attached;

   public int hashCode() {
      return Objects.hashCode(this.key) ^ Objects.hashCode(this.value);
   }

   @Override
   public @NonNull ConfigurationNode mergeValuesFrom(@NonNull ConfigurationNode configurationNode) {
      ValueType.createTextArray();
      if (configurationNode.isEnabled4()) {
         synchronized (this) {
            Object object = this.value;
            ConfigValue helper10Holder = this.value;
            if (!(helper10Holder instanceof MapConfigValue)) {
               if (!(helper10Holder instanceof NullConfigValue)) {
                  return this;
               }

               object = new MapConfigValue(this);
            }

            for (Entry entry : configurationNode.getChildrenMap().entrySet()) {
               SimpleConfigurationNode simpleConfigurationNode = ((ConfigValue)object).computeSimpleConfigurationNode(entry.getKey());
               if (simpleConfigurationNode == null || simpleConfigurationNode.getValue2() == null || ((ConfigurationNode)entry.getValue()).getValue2() != null) {
                  SimpleConfigurationNode simpleConfigurationNode2 = this.createNode(entry.getKey());
                  simpleConfigurationNode2.attached = true;
                  simpleConfigurationNode2.setValue(entry.getValue());
                  SimpleConfigurationNode simpleConfigurationNode3 = ((ConfigValue)object).computeSimpleConfigurationNode2(entry.getKey(), simpleConfigurationNode2);
                  if (simpleConfigurationNode3 != null) {
                     simpleConfigurationNode3.mergeValuesFrom((ConfigurationNode)simpleConfigurationNode2);
                  }
               }
            }

            this.value = (ConfigValue)object;
         }
      } else if (configurationNode.getValue2() != null) {
         this.insertNewValue(configurationNode.getValue2(), true);
      }

      return this;
   }

   private <T> T storeDefault(T t) {
      String[] stringArray = ValueType.createTextArray();
      if (t != null && this.getOptions().shouldCopyDefaults()) {
         this.setValue(t);
      }

      return (T)t;
   }

   @Override
   public <T> T computeValue2(@NonNull TypeToken<T> typeToken, T t) throws ObjectMappingException {
      ValueType.createTextArray();
      Object object = this.getValue2();
      if (object == null) {
         return this.computeValue(typeToken, (T)t);
      } else {
         TypeSerializer typeSerializer = this.getOptions().getSerializers().get(typeToken);
         if (typeSerializer == null) {
            return (T)(typeToken.getRawType().isInstance(object) ? typeToken.getRawType().cast(object) : this.computeValue(typeToken, (T)t));
         } else {
            return (T)typeSerializer.deserialize(typeToken, this);
         }
      }
   }

   @Override
   public @Nullable Object getValue() {
      return this.key;
   }

   @Override
   public <T> T getValue(@NonNull TypeToken<T> typeToken, @NonNull Supplier<T> supplier) throws ObjectMappingException {
      ValueType.createTextArray();
      Object object = this.getValue2();
      if (object == null) {
         return this.computeValue(typeToken, (T)supplier.get());
      } else {
         TypeSerializer typeSerializer = this.getOptions().getSerializers().get(typeToken);
         if (typeSerializer == null) {
            return (T)(typeToken.getRawType().isInstance(object) ? typeToken.getRawType().cast(object) : this.computeValue(typeToken, (T)supplier.get()));
         } else {
            return (T)typeSerializer.deserialize(typeToken, this);
         }
      }
   }

   public boolean equals(Object object) {
      String[] stringArray = ValueType.createTextArray();
      if (this == object) {
         return true;
      } else if (!(object instanceof SimpleConfigurationNode)) {
         return false;
      } else {
         SimpleConfigurationNode simpleConfigurationNode = (SimpleConfigurationNode)object;
         return Objects.equals(this.key, simpleConfigurationNode.key) && Objects.equals(this.value, simpleConfigurationNode.value);
      }
   }

   public @Nullable SimpleConfigurationNode getAttributedConfigurationNode() {
      return this.parent;
   }

   public @NonNull SimpleConfigurationNode getHelper10() {
      return this.getChild(-1, false);
   }

   @Override
   public <T> List<T> getList(@NonNull TypeToken<List<T>> typeToken, List<T> list) throws ObjectMappingException {
      ValueType.createTextArray();
      List list2 = this.computeValue2(typeToken, list);
      return list2.isEmpty() ? this.storeDefault(list) : list2;
   }

   public SimpleConfigurationNode(@Nullable Object key, @Nullable SimpleConfigurationNode simpleConfigurationNode, @NonNull ConfigurationOptions configurationOptions) {
      super();
      ValueType.createTextArray();
      Objects.requireNonNull(configurationOptions, "options");
      this.key = key;
      this.options = configurationOptions;
      this.parent = simpleConfigurationNode;
      this.value = new NullConfigValue(this);
      if (simpleConfigurationNode == null) {
         this.attached = true;
      }
   }

   @Override
   public <T> @NonNull List<T> getList(Function<Object, T> function) {
      ValueType.createTextArray();
      Builder builder = ImmutableList.builder();
      ConfigValue helper10Holder = this.value;
      if (helper10Holder instanceof ListConfigValue) {
         for (SimpleConfigurationNode simpleConfigurationNode : helper10Holder.getIterable()) {
            Object object = function.apply(simpleConfigurationNode.getValue2());
            if (object != null) {
               builder.add(object);
            }
         }
      } else {
         Object object2 = function.apply(helper10Holder.getValue());
         if (object2 != null) {
            builder.add(object2);
         }
      }

      return builder.build();
   }

   @Override
   public boolean isEnabled2() {
      String[] stringArray = ValueType.createTextArray();
      return !this.attached;
   }

   @Override
   public Object getValue(Object object) {
      ValueType.createTextArray();
      Object object2 = this.value.getValue();
      return object2 == null ? this.storeDefault(object) : object2;
   }

   public static @NonNull SimpleConfigurationNode root(@NonNull ConfigurationOptions configurationOptions) {
      return new SimpleConfigurationNode(null, null, configurationOptions);
   }

   public @NonNull SimpleConfigurationNode computeSimpleConfigurationNode(@Nullable SimpleConfigurationNode simpleConfigurationNode) {
      return new SimpleConfigurationNode(simpleConfigurationNode, this);
   }

   public SimpleConfigurationNode createNode(Object object) {
      return new SimpleConfigurationNode(object, this, this.options);
   }

   @Override
   public <T> T getValue(@NonNull Function<Object, T> function, @NonNull Supplier<T> supplier) {
      ValueType.createTextArray();
      Object object = function.apply(this.getValue2());
      return (T)(object == null ? this.storeDefault((T)supplier.get()) : object);
   }

   public String toString() {
      return "SimpleConfigurationNode{key=" + this.key + ", value=" + this.value + '}';
   }

   public @NonNull SimpleConfigurationNode getNode(@NonNull Object... objectArray) {
      ValueType.createTextArray();
      SimpleConfigurationNode simpleConfigurationNode = this;

      for (Object object : objectArray) {
         simpleConfigurationNode = simpleConfigurationNode.getChild(object, false);
      }

      return simpleConfigurationNode;
   }

   public @NonNull SimpleConfigurationNode getBaseSub9() {
      return this.computeSimpleConfigurationNode((ninja.leaping.configurate.SimpleConfigurationNode) null);
   }

   public SimpleConfigurationNode computeSimpleConfigurationNode2(SimpleConfigurationNode simpleConfigurationNode) {
      return this.attachChild(simpleConfigurationNode, true);
   }

   @Override
   public @NonNull Object[] getPath() {
      LinkedList linkedList = new LinkedList();
      ValueType.createTextArray();
      Object object = this;
      if (this.getAttributedConfigurationNode() == null) {
         return new Object[]{this.getValue()};
      } else {
         do {
            linkedList.addFirst(((ConfigurationNode)object).getValue());
         } while (((ConfigurationNode)(object = ((ConfigurationNode)object).getAttributedConfigurationNode())).getAttributedConfigurationNode() != null);

         return linkedList.toArray();
      }
   }

   private <T> T computeValue(TypeToken<T> typeToken, T t) throws ObjectMappingException {
      String[] stringArray = ValueType.createTextArray();
      if (t != null && this.getOptions().shouldCopyDefaults()) {
         this.setValue(typeToken, t);
      }

      return (T)t;
   }

   public SimpleConfigurationNode(SimpleConfigurationNode parent, SimpleConfigurationNode simpleConfigurationNode) {
      this.options = simpleConfigurationNode.options;
      this.attached = true;
      this.key = simpleConfigurationNode.key;
      this.parent = parent;
      this.value = simpleConfigurationNode.value.computeConfigValue(this);
   }

   @Override
   public Object getValue(@NonNull Supplier<Object> supplier) {
      ValueType.createTextArray();
      Object object = this.value.getValue();
      return object == null ? this.storeDefault(supplier.get()) : object;
   }

   @Override
   public <T> List<T> getList(@NonNull Function<Object, T> function, List<T> list) {
      ValueType.createTextArray();
      List list2 = this.getList(function);
      return list2.isEmpty() ? this.storeDefault(list) : list2;
   }

   private static SimpleConfigurationNode detachIfNonNull(SimpleConfigurationNode simpleConfigurationNode) {
      String[] stringArray = ValueType.createTextArray();
      if (simpleConfigurationNode != null) {
         simpleConfigurationNode.attached = false;
         simpleConfigurationNode.run2();
      }

      return simpleConfigurationNode;
   }

   @Override
   public <T> T getValue(@NonNull Function<Object, T> function, T t) {
      ValueType.createTextArray();
      Object object = function.apply(this.getValue2());
      return (T)(object == null ? this.storeDefault((T)t) : object);
   }

   private SimpleConfigurationNode attachChild(SimpleConfigurationNode simpleConfigurationNode, boolean flag) {
      ValueType.createTextArray();
      if (this.isEnabled2()) {
         throw new IllegalStateException("This parent is not currently attached. This is an internal state violation.");
      } else if (!simpleConfigurationNode.getParentEnsureAttached().equals(this)) {
         throw new IllegalStateException("Child " + simpleConfigurationNode + " path is not a direct parent of me (" + this + "), cannot attach");
      } else {
         ConfigValue helper10Holder;
         Object object;
         synchronized (this) {
            helper10Holder = this.value;
            object = this.value;
            if (!(helper10Holder instanceof MapConfigValue)) {
               if (simpleConfigurationNode.key instanceof Integer) {
                  if (helper10Holder instanceof NullConfigValue) {
                     object = new ListConfigValue(this);
                  } else if (!(helper10Holder instanceof ListConfigValue)) {
                     object = new ListConfigValue(this, helper10Holder.getValue());
                  }
               } else {
                  object = new MapConfigValue(this);
               }
            }

            if (flag) {
               SimpleConfigurationNode simpleConfigurationNode2 = ((ConfigValue)object).computeSimpleConfigurationNode2(simpleConfigurationNode.key, simpleConfigurationNode);
               if (simpleConfigurationNode2 != null) {
                  return simpleConfigurationNode2;
               }

               this.value = (ConfigValue)object;
            } else {
               detachIfNonNull(((ConfigValue)object).computeSimpleConfigurationNode(simpleConfigurationNode.key, simpleConfigurationNode));
               this.value = (ConfigValue)object;
            }
         }

         if (object != helper10Holder) {
            helper10Holder.run();
         }

         simpleConfigurationNode.attached = true;
         return simpleConfigurationNode;
      }
   }

   @Override
   public <T> List<T> getList(@NonNull TypeToken<List<T>> typeToken, @NonNull Supplier<List<T>> supplier) throws ObjectMappingException {
      ValueType.createTextArray();
      List list = this.getValue(typeToken, supplier);
      return list.isEmpty() ? this.storeDefault((List<T>)supplier.get()) : list;
   }

   @Override
   public @NonNull List<? extends SimpleConfigurationNode> getChildrenList() {
      ValueType.createTextArray();
      ConfigValue helper10Holder = this.value;
      return (List<? extends SimpleConfigurationNode>)(helper10Holder instanceof ListConfigValue
         ? ImmutableList.copyOf((Collection<? extends SimpleConfigurationNode>)((ListConfigValue)helper10Holder).values.get())
         : Collections.emptyList());
   }

   public SimpleConfigurationNode getParentEnsureAttached() {
      ValueType.createTextArray();
      SimpleConfigurationNode simpleConfigurationNode = this.parent;
      if (simpleConfigurationNode.isEnabled2()) {
         simpleConfigurationNode = simpleConfigurationNode.getParentEnsureAttached().computeSimpleConfigurationNode2(simpleConfigurationNode);
      }

      return this.parent = simpleConfigurationNode;
   }

   @Override
   public @NonNull ValueType getValueType() {
      return this.value.getValueType();
   }

   private void attachChild(SimpleConfigurationNode simpleConfigurationNode) {
      this.attachChild(simpleConfigurationNode, false);
   }

   private void insertNewValue(Object object, boolean flag) {
      ValueType.createTextArray();
      this.run();
      synchronized (this) {
         Object object2 = this.value;
         ConfigValue helper10Holder = this.value;
         if (flag && !(helper10Holder instanceof NullConfigValue)) {
            return;
         }

         if (object instanceof Collection) {
            if (!(object2 instanceof ListConfigValue)) {
               object2 = new ListConfigValue(this);
            }
         } else if (object instanceof Map) {
            if (!(object2 instanceof MapConfigValue)) {
               object2 = new MapConfigValue(this);
            }
         } else if (!(object2 instanceof ScalarConfigValue)) {
            object2 = new ScalarConfigValue(this);
         }

         ((ConfigValue)object2).setValue(object);
         this.value = (ConfigValue)object2;
      }
   }

   @Override
   public boolean removeChild(@NonNull Object object) {
      return detachIfNonNull(this.value.computeSimpleConfigurationNode(object, (ninja.leaping.configurate.SimpleConfigurationNode) null)) != null;
   }

   @Override
   public @NonNull ConfigurationOptions getOptions() {
      return this.options;
   }

   @Override
   public @NonNull Map<Object, ? extends SimpleConfigurationNode> getChildrenMap() {
      ValueType.createTextArray();
      ConfigValue helper10Holder = this.value;
      return (Map<Object, ? extends SimpleConfigurationNode>)(helper10Holder instanceof MapConfigValue ? ImmutableMap.copyOf(((MapConfigValue)helper10Holder).values) : Collections.emptyMap());
   }

   public SimpleConfigurationNode getChild(Object object, boolean flag) {
      ValueType.createTextArray();
      SimpleConfigurationNode simpleConfigurationNode = this.value.computeSimpleConfigurationNode(object);
      if (simpleConfigurationNode == null) {
         if (flag) {
            this.run();
            SimpleConfigurationNode simpleConfigurationNode2 = this.value.computeSimpleConfigurationNode2(object, simpleConfigurationNode = this.createNode(object));
            if (simpleConfigurationNode2 != null) {
               simpleConfigurationNode = simpleConfigurationNode2;
            } else {
               this.attachChild(simpleConfigurationNode);
            }
         } else {
            simpleConfigurationNode = this.createNode(object);
         }
      }

      return simpleConfigurationNode;
   }

   @Override
   public <T> List<T> getList(@NonNull Function<Object, T> function, @NonNull Supplier<List<T>> supplier) {
      ValueType.createTextArray();
      List list = this.getList(function);
      return list.isEmpty() ? this.storeDefault((List<T>)supplier.get()) : list;
   }

   public @NonNull SimpleConfigurationNode setValue(@Nullable Object object) {
      ValueType.createTextArray();
      if (object instanceof ConfigurationNode) {
         ConfigurationNode configurationNode = (ConfigurationNode)object;
         if (configurationNode.isEnabled()) {
            this.run();
            ListConfigValue listConfigValue = new ListConfigValue(this);
            synchronized (configurationNode) {
               listConfigValue.setValue(configurationNode.getChildrenList());
            }

            this.value = listConfigValue;
            return this;
         }

         if (configurationNode.isEnabled4()) {
            this.run();
            MapConfigValue mapConfigValue = new MapConfigValue(this);
            synchronized (configurationNode) {
               mapConfigValue.setValue(configurationNode.getChildrenMap());
            }

            this.value = mapConfigValue;
            return this;
         }

         object = configurationNode.getValue2();
      }

      if (object == null) {
         if (this.parent == null) {
            this.run2();
         } else {
            this.parent.removeChild(this.key);
         }

         return this;
      } else {
         this.insertNewValue(object, false);
         return this;
      }
   }

   public void run() {
      String[] stringArray = ValueType.createTextArray();
      if (!this.attached) {
         this.getParentEnsureAttached().attachChild(this);
      }
   }

   public void run2() {
      synchronized (this) {
         ConfigValue helper10Holder = this.value;
         this.value = new NullConfigValue(this);
         helper10Holder.run();
      }
   }
}
