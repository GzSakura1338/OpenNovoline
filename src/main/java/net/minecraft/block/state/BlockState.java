package net.minecraft.block.state;

import net.minecraft.util.MapPopulator;
import net.minecraft.util.Cartesian;
import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.base.Objects;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;

public class BlockState {
   private static final Joiner COMMA_JOINER = Joiner.on(", ");
   private static final Function<IProperty, String> GET_NAME_FUNC = new Function<IProperty, String>() {
      public String apply(IProperty iProperty) {
         return iProperty == null ? "<NULL>" : iProperty.getName();
      }
   };
   private final Block block;
   private final ImmutableList<IBlockState> validStates;
   private final ImmutableList<IProperty> properties;

   public IBlockState getBaseState() {
      return (IBlockState)this.validStates.get(0);
   }

   public BlockState(Block block, IProperty... iPropertyArray) {
      this.block = block;
      Arrays.sort(iPropertyArray, new Comparator<IProperty>() {
         public int compare(IProperty iProperty, IProperty iProperty2) {
            return iProperty.getName().compareTo(iProperty2.getName());
         }
      });
      this.properties = ImmutableList.copyOf(iPropertyArray);
      LinkedHashMap linkedHashMap = Maps.newLinkedHashMap();
      ArrayList arrayList = Lists.newArrayList();

      for (List list : Cartesian.cartesianProduct(this.getAllowedValues())) {
         Map map = MapPopulator.populateMap(this.properties, list, Maps.newLinkedHashMap());
         BlockState.StateImplementation stateImplementation = new BlockState.StateImplementation(block, ImmutableMap.copyOf(map));
         linkedHashMap.put(map, stateImplementation);
         arrayList.add(stateImplementation);
      }

      for (BlockState.StateImplementation stateImplementation2 : (Iterable<BlockState.StateImplementation>) (arrayList)) {
         stateImplementation2.buildPropertyValueTable(linkedHashMap);
      }

      this.validStates = ImmutableList.copyOf(arrayList);
   }

   public Block getBlock() {
      return this.block;
   }

   public ImmutableList<IBlockState> getValidStates() {
      return this.validStates;
   }

   public String toString() {
      return Objects.toStringHelper(this)
         .add("block", Block.blockRegistry.getNameForObject(this.block))
         .add("properties", Iterables.transform(this.properties, GET_NAME_FUNC))
         .toString();
   }

   private List<Iterable<Comparable>> getAllowedValues() {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < this.properties.size(); i++) {
         arrayList.add(((IProperty)this.properties.get(i)).getAllowedValues());
      }

      return arrayList;
   }

   public Collection<IProperty> getProperties() {
      return this.properties;
   }

   public static class StateImplementation extends BlockStateBase {
      private final Block block;
      private final ImmutableMap<IProperty, Comparable> properties;
      private ImmutableTable<IProperty, Comparable, IBlockState> propertyValueTable;

      @Override
      public <T extends Comparable<T>> T getValue(IProperty<T> iProperty) {
         if (!this.properties.containsKey(iProperty)) {
            throw new IllegalArgumentException("Cannot get property " + iProperty + " as it does not exist in " + this.block.getBlockState());
         } else {
            return (T)iProperty.getValueClass().cast(this.properties.get(iProperty));
         }
      }

      @Override
      public Collection<IProperty> getPropertyNames() {
         return Collections.unmodifiableCollection(this.properties.keySet());
      }

      public int hashCode() {
         return this.properties.hashCode();
      }

      public void buildPropertyValueTable(Map<Map<IProperty, Comparable>, BlockState.StateImplementation> map) {
         if (this.propertyValueTable != null) {
            throw new IllegalStateException();
         } else {
            HashBasedTable hashBasedTable = HashBasedTable.create();

            for (IProperty iProperty : this.properties.keySet()) {
               for (Comparable comparable : (Iterable<Comparable>) (iProperty.getAllowedValues())) {
                  if (comparable != this.properties.get(iProperty)) {
                     hashBasedTable.put(iProperty, comparable, map.get(this.getPropertiesWithValue(iProperty, comparable)));
                  }
               }
            }

            this.propertyValueTable = ImmutableTable.copyOf(hashBasedTable);
         }
      }

      public boolean equals(Object object) {
         return this == object;
      }

      public StateImplementation(Block block, ImmutableMap<IProperty, Comparable> properties) {
         this.block = block;
         this.properties = properties;
      }

      @Override
      public ImmutableMap<IProperty, Comparable> getProperties() {
         return this.properties;
      }

      private Map<IProperty, Comparable> getPropertiesWithValue(IProperty iProperty, Comparable comparable) {
         HashMap hashMap = Maps.newHashMap(this.properties);
         hashMap.put(iProperty, comparable);
         return hashMap;
      }

      @Override
      public Block getBlock() {
         return this.block;
      }

      @Override
      public <T extends Comparable<T>, V extends T> IBlockState withProperty(IProperty<T> iProperty, V v) {
         if (!this.properties.containsKey(iProperty)) {
            throw new IllegalArgumentException("Cannot set property " + iProperty + " as it does not exist in " + this.block.getBlockState());
         } else if (!iProperty.getAllowedValues().contains(v)) {
            throw new IllegalArgumentException(
               "Cannot set property " + iProperty + " to " + v + " on block " + Block.blockRegistry.getNameForObject(this.block) + ", it is not an allowed value"
            );
         } else {
            return (IBlockState)(this.properties.get(iProperty) == v ? this : (IBlockState)this.propertyValueTable.get(iProperty, v));
         }
      }
   }
}
