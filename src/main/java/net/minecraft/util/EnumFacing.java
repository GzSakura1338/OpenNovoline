package net.minecraft.util;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

public enum EnumFacing implements IStringSerializable {
   DOWN("DOWN", 0, 1, -1, "down", EnumFacing.AxisDirection.NEGATIVE, EnumFacing.Axis.Y, new Vec3i(0, -1, 0)),
   UP("UP", 1, 0, -1, "up", EnumFacing.AxisDirection.POSITIVE, EnumFacing.Axis.Y, new Vec3i(0, 1, 0)),
   NORTH("NORTH", 2, 3, 2, "north", EnumFacing.AxisDirection.NEGATIVE, EnumFacing.Axis.Z, new Vec3i(0, 0, -1)),
   SOUTH("SOUTH", 3, 2, 0, "south", EnumFacing.AxisDirection.POSITIVE, EnumFacing.Axis.Z, new Vec3i(0, 0, 1)),
   WEST("WEST", 4, 5, 1, "west", EnumFacing.AxisDirection.NEGATIVE, EnumFacing.Axis.X, new Vec3i(-1, 0, 0)),
   EAST("EAST", 5, 4, 3, "east", EnumFacing.AxisDirection.POSITIVE, EnumFacing.Axis.X, new Vec3i(1, 0, 0));

   private static final EnumFacing[] $VALUES2 = new EnumFacing[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   public static final EnumFacing[] VALUES = new EnumFacing[6];
   private static final EnumFacing[] HORIZONTALS = new EnumFacing[4];
   private static final Map NAME_LOOKUP = Maps.newHashMap();
   private final int index;
   private final Vec3i directionVec;
   private final int opposite;
   private final String name2;
   private final EnumFacing.AxisDirection axisDirection;
   private final int horizontalIndex;
   private final EnumFacing.Axis axis;

   public int getFrontOffsetY() {
      return this.axis == EnumFacing.Axis.Y ? this.axisDirection.getOffset() : 0;
   }

   public int getFrontOffsetZ() {
      return this.axis == EnumFacing.Axis.Z ? this.axisDirection.getOffset() : 0;
   }

   public EnumFacing.AxisDirection getAxisDirection() {
      return this.axisDirection;
   }

   public Vec3i getDirectionVec() {
      return this.directionVec;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public EnumFacing rotateY() {
      switch (this) {
         case NORTH:
            return EAST;
         case EAST:
            return SOUTH;
         case SOUTH:
            return WEST;
         case WEST:
            return NORTH;
         default:
            throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
      }
   }

   static {
      for (EnumFacing enumFacing : values()) {
         VALUES[enumFacing.index] = enumFacing;
         if (enumFacing.getAxis().isHorizontal()) {
            HORIZONTALS[enumFacing.horizontalIndex] = enumFacing;
         }

         NAME_LOOKUP.put(enumFacing.getName2().toLowerCase(), enumFacing);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public EnumFacing rotateAround(EnumFacing.Axis axis) {
      switch (axis) {
         case X:
            if (this != WEST && this != EAST) {
               return this.rotateX();
            }

            return this;
         case Y:
            if (this != UP && this != DOWN) {
               return this.rotateY();
            }

            return this;
         case Z:
            if (this != NORTH && this != SOUTH) {
               return this.rotateZ();
            }

            return this;
         default:
            throw new IllegalStateException("Unable to get CW facing for axis " + axis);
      }
   }

   public String getName2() {
      return this.name2;
   }

   public static EnumFacing getHorizontal(int n) {
      return HORIZONTALS[MathHelper.abs_int(n % HORIZONTALS.length)];
   }

   public static EnumFacing getFacingFromVector(float f, float f2, float f3) {
      EnumFacing enumFacing = NORTH;
      float f4 = Float.MIN_VALUE;

      for (EnumFacing enumFacing2 : values()) {
         float f5 = f * enumFacing2.directionVec.getX() + f2 * enumFacing2.directionVec.getY() + f3 * enumFacing2.directionVec.getZ();
         if (f5 > f4) {
            f4 = f5;
            enumFacing = enumFacing2;
         }
      }

      return enumFacing;
   }

   public int getHorizontalIndex() {
      return this.horizontalIndex;
   }

   public int getIndex() {
      return this.index;
   }

   public int getFrontOffsetX() {
      return this.axis == EnumFacing.Axis.X ? this.axisDirection.getOffset() : 0;
   }

   public String toString() {
      return this.name2;
   }

   @Override
   public String getName() {
      return this.name2;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private EnumFacing rotateZ() {
      switch (this) {
         case EAST:
            return DOWN;
         case SOUTH:
         default:
            throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
         case WEST:
            return UP;
         case UP:
            return EAST;
         case DOWN:
            return WEST;
      }
   }

   public EnumFacing getOpposite() {
      return VALUES[this.opposite];
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public EnumFacing rotateYCCW() {
      switch (this) {
         case NORTH:
            return WEST;
         case EAST:
            return NORTH;
         case SOUTH:
            return EAST;
         case WEST:
            return SOUTH;
         default:
            throw new IllegalStateException("Unable to get CCW facing of " + this);
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private EnumFacing rotateX() {
      switch (this) {
         case NORTH:
            return DOWN;
         case EAST:
         case WEST:
         default:
            throw new IllegalStateException("Unable to get X-rotated facing of " + this);
         case SOUTH:
            return UP;
         case UP:
            return NORTH;
         case DOWN:
            return SOUTH;
      }
   }

   public static EnumFacing random(Random random) {
      return values()[random.nextInt(values().length)];
   }

   public static EnumFacing getFront(int n) {
      return VALUES[MathHelper.abs_int(n % VALUES.length)];
   }

   public EnumFacing.Axis getAxis() {
      return this.axis;
   }

   private EnumFacing(String string, int index, int opposite, int horizontalIndex, String name2, EnumFacing.AxisDirection axisDirection, EnumFacing.Axis axis, Vec3i directionVec) {
      this.index = index;
      this.horizontalIndex = horizontalIndex;
      this.opposite = opposite;
      this.name2 = name2;
      this.axis = axis;
      this.axisDirection = axisDirection;
      this.directionVec = directionVec;
   }

   public static EnumFacing byName(String string) {
      return string == null ? null : (EnumFacing)NAME_LOOKUP.get(string.toLowerCase());
   }

   public static EnumFacing getFacingFromAxis(EnumFacing.AxisDirection axisDirection, EnumFacing.Axis axis) {
      for (EnumFacing enumFacing : values()) {
         if (enumFacing.getAxisDirection() == axisDirection && enumFacing.getAxis() == axis) {
            return enumFacing;
         }
      }

      throw new IllegalArgumentException("No such direction: " + axisDirection + " " + axis);
   }

   public static enum Axis implements Predicate<EnumFacing>, IStringSerializable {
      X("X", "x", EnumFacing.Plane.HORIZONTAL),
      Y("Y", "y", EnumFacing.Plane.VERTICAL),
      Z("Z", "z", EnumFacing.Plane.HORIZONTAL);

      private static final EnumFacing.Axis[] $VALUES2 = new EnumFacing.Axis[]{X, Y, Z};
      private static final Map NAME_LOOKUP = Maps.newHashMap();
      private final EnumFacing.Plane plane;
      private final String name2;

      public EnumFacing.Plane getPlane() {
         return this.plane;
      }

      private Axis(String string, String name2, EnumFacing.Plane plane) {
         this.name2 = name2;
         this.plane = plane;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public String getName2() {
         return this.name2;
      }

      public boolean apply(EnumFacing enumFacing) {
         return enumFacing != null && enumFacing.getAxis() == this;
      }

      public String toString() {
         return this.name2;
      }

      public boolean isVertical() {
         return this.plane == EnumFacing.Plane.VERTICAL;
      }

      public static EnumFacing.Axis byName(String string) {
         return string == null ? null : (EnumFacing.Axis)NAME_LOOKUP.get(string.toLowerCase());
      }

      static {
         for (EnumFacing.Axis axis : values()) {
            NAME_LOOKUP.put(axis.getName2().toLowerCase(), axis);
         }
      }

      public boolean isHorizontal() {
         return this.plane == EnumFacing.Plane.HORIZONTAL;
      }
   }

   public static enum AxisDirection {
      POSITIVE("POSITIVE", 1, "Towards positive"),
      NEGATIVE("NEGATIVE", -1, "Towards negative");

      private final String description;
      private final int offset;

      public int getOffset() {
         return this.offset;
      }

      public String toString() {
         return this.description;
      }

      private AxisDirection(String string, int offset, String description) {
         this.offset = offset;
         this.description = description;
      }
   }

   public static enum Plane implements Predicate<EnumFacing>, Iterable {
      HORIZONTAL("HORIZONTAL"),
      VERTICAL("VERTICAL");

      public Iterator iterator() {
         return Iterators.forArray(this.facings());
      }

      private Plane(String string) {
      }

      public EnumFacing[] facings() {
         switch (this) {
            case HORIZONTAL:
               return new EnumFacing[]{EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST};
            case VERTICAL:
               return new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN};
            default:
               throw new Error("Someone's been tampering with the universe!");
         }
      }

      public boolean apply(EnumFacing enumFacing) {
         return enumFacing != null && enumFacing.getAxis().getPlane() == this;
      }

      public EnumFacing random(Random random) {
         EnumFacing[] enumFacingArray = this.facings();
         return enumFacingArray[random.nextInt(enumFacingArray.length)];
      }
   }
}
