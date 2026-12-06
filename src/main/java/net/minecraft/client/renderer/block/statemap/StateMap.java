package net.minecraft.client.renderer.block.statemap;

import cc.novoline.synthetic.StateMapAccess;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.model.ModelResourceLocation;

public class StateMap extends StateMapperBase {
   private final IProperty<?> name;
   private final String suffix;
   private final List<IProperty<?>> ignored;

   private StateMap(IProperty<?> name, String suffix, List<IProperty<?>> ignored) {
      this.name = name;
      this.suffix = suffix;
      this.ignored = ignored;
   }

   @Override
   public ModelResourceLocation getModelResourceLocation(IBlockState iBlockState) {
      LinkedHashMap linkedHashMap = Maps.newLinkedHashMap(iBlockState.getProperties());
      String string;
      if (this.name == null) {
         string = Block.blockRegistry.getNameForObject(iBlockState.getBlock()).toString();
      } else {
         string = ((IProperty)this.name).getName((Comparable)linkedHashMap.remove(this.name));
      }

      if (this.suffix != null) {
         string = string + this.suffix;
      }

      for (IProperty iProperty : this.ignored) {
         linkedHashMap.remove(iProperty);
      }

      return new ModelResourceLocation(string, this.getPropertyString(linkedHashMap));
   }

   public StateMap(IProperty name, String suffix, List ignored, StateMapAccess stateMapAccess) {
      this(name, suffix, ignored);
   }

   public static class Builder {
      private String suffix;
      private IProperty<?> name;
      private final List<IProperty<?>> ignored = Lists.<IProperty<?>>newArrayList();

      public StateMap.Builder withSuffix(String string) {
         this.suffix = string;
         return this;
      }

      public StateMap build() {
         return new StateMap(this.name, this.suffix, this.ignored, null);
      }

      public StateMap.Builder ignore(IProperty<?>... iPropertyArray) {
         Collections.addAll(this.ignored, iPropertyArray);
         return this;
      }

      public StateMap.Builder withName(IProperty<?> iProperty) {
         this.name = iProperty;
         return this;
      }
   }
}
