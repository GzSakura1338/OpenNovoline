package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.util.ResourceLocation;

public abstract class BlockStateBase implements IBlockState {
   private static final Joiner COMMA_JOINER = Joiner.on(',');
   private static final Function MAP_ENTRY_TO_STRING = new Function<Entry, String>() {
      public String apply(Entry entry) {
         if (entry == null) {
            return "<NULL>";
         } else {
            IProperty iProperty = (IProperty)entry.getKey();
            return iProperty.getName() + "=" + iProperty.getName((Comparable)entry.getValue());
         }
      }
   };
   private int blockId = -1;
   private int metadata;
   private ResourceLocation blockLocation;
   private int blockStateId = -1;

   public String toString() {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(Block.blockRegistry.getNameForObject(this.getBlock()));
      if (!this.getProperties().isEmpty()) {
         stringBuilder.append("[");
         COMMA_JOINER.appendTo(stringBuilder, Iterables.transform(this.getProperties().entrySet(), MAP_ENTRY_TO_STRING));
         stringBuilder.append("]");
      }

      return stringBuilder.toString();
   }

   public int getBlockStateId() {
      if (this.blockStateId < 0) {
         this.blockStateId = Block.getStateId(this);
      }

      return this.blockStateId;
   }

   @Override
   public IBlockState cycleProperty(IProperty iProperty) {
      return this.withProperty(iProperty, (Comparable)cyclePropertyValue(iProperty.getAllowedValues(), this.getValue(iProperty)));
   }

   public ImmutableTable<IProperty, Comparable, IBlockState> getPropertyValueTable() {
      return null;
   }

   public ResourceLocation getBlockLocation() {
      if (this.blockLocation == null) {
         this.blockLocation = Block.blockRegistry.getNameForObject(this.getBlock());
      }

      return this.blockLocation;
   }

   public BlockStateBase() {
      this.metadata = -1;
      this.blockLocation = null;
   }

   public int getMetadata() {
      if (this.metadata < 0) {
         this.metadata = this.getBlock().getMetaFromState(this);
      }

      return this.metadata;
   }

   public static Object cyclePropertyValue(Collection collection, Object object) {
      Iterator iterator = collection.iterator();

      while (iterator.hasNext()) {
         if (iterator.next().equals(object)) {
            if (iterator.hasNext()) {
               return iterator.next();
            }

            return collection.iterator().next();
         }
      }

      return iterator.next();
   }

   public int getBlockId() {
      if (this.blockId < 0) {
         this.blockId = Block.getIdFromBlock(this.getBlock());
      }

      return this.blockId;
   }
}
