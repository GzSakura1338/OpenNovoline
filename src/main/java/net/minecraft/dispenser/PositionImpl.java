package net.minecraft.dispenser;

public class PositionImpl implements IPosition {
   public final double y;
   public final double x;
   public final double z;

   @Override
   public double getY() {
      return this.y;
   }

   public PositionImpl(double x, double y, double z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   @Override
   public double getX() {
      return this.x;
   }

   @Override
   public double getZ() {
      return this.z;
   }
}
