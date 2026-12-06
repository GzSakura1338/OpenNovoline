package net.minecraft.client.renderer.block.model;

import net.minecraft.util.EnumFacing;
import org.lwjgl.util.vector.Vector3f;

public class BlockPartRotation {
   public final Vector3f origin;
   public final boolean rescale;
   public final EnumFacing.Axis axis;
   public final float angle;

   public BlockPartRotation(Vector3f origin, EnumFacing.Axis axis, float angle, boolean rescale) {
      this.origin = origin;
      this.axis = axis;
      this.angle = angle;
      this.rescale = rescale;
   }
}
