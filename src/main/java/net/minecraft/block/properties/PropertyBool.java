package net.minecraft.block.properties;

import com.google.common.collect.ImmutableSet;
import java.util.Collection;

public class PropertyBool extends PropertyHelper<Boolean> {
   private final ImmutableSet<Boolean> allowedValues = ImmutableSet.of(Boolean.TRUE, Boolean.FALSE);

   public String getName(Boolean booleanValue) {
      return booleanValue.toString();
   }

   public static PropertyBool create(String string) {
      return new PropertyBool(string);
   }

   @Override
   public Collection<Boolean> getAllowedValues() {
      return this.allowedValues;
   }

   public PropertyBool(String name) {
      super(name, Boolean.class);
   }
}
