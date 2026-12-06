package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.util.EnumFacing;

public abstract class BlockRotatedPillar extends Block {
   public static final PropertyEnum<EnumFacing.Axis> AXIS = PropertyEnum.create("axis", EnumFacing.Axis.class, Predicates.alwaysTrue());

   public BlockRotatedPillar(Material material) {
      super(material, material.getMaterialMapColor());
   }

   public BlockRotatedPillar(Material material, MapColor blockMapColor) {
      super(material, blockMapColor);
   }
}
