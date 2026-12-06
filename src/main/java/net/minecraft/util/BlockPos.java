package net.minecraft.util;

import wtf.novoline.utils.Vec3d;
import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.entity.Entity;

public class BlockPos extends Vec3i {
   public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);
   private static final int NUM_X_BITS = 1 + MathHelper.calculateLogBaseTwo(MathHelper.roundUpToPowerOfTwo(30000000));
   private static final int NUM_Z_BITS = NUM_X_BITS;
   private static final int NUM_Y_BITS = 64 - NUM_X_BITS - NUM_Z_BITS;
   private static final int Y_SHIFT = NUM_Z_BITS;
   private static final int X_SHIFT = Y_SHIFT + NUM_Y_BITS;
   private static final long X_MASK = (1L << NUM_X_BITS) - 1L;
   private static final long Y_MASK = (1L << NUM_Y_BITS) - 1L;
   private static final long Z_MASK = (1L << NUM_Z_BITS) - 1L;

   public BlockPos add(double d, double d2, double d3) {
      return d == 0.0 && d2 == 0.0 && d3 == 0.0 ? this : new BlockPos(this.getX() + d, this.getY() + d2, this.getZ() + d3);
   }

   public BlockPos east() {
      return this.east(1);
   }

   public BlockPos add(Vec3i vec3i) {
      return vec3i.getX() == 0 && vec3i.getY() == 0 && vec3i.getZ() == 0
         ? this
         : new BlockPos(this.getX() + vec3i.getX(), this.getY() + vec3i.getY(), this.getZ() + vec3i.getZ());
   }

   public BlockPos west(int n) {
      return this.offset(EnumFacing.WEST, n);
   }

   public BlockPos up(int n) {
      return this.offset(EnumFacing.UP, n);
   }

   public BlockPos north() {
      return this.north(1);
   }

   public BlockPos down() {
      return this.down(1);
   }

   public static BlockPos fromLong(long l) {
      int n = (int)(l << 64 - X_SHIFT - NUM_X_BITS >> 64 - NUM_X_BITS);
      int n2 = (int)(l << 64 - Y_SHIFT - NUM_Y_BITS >> 64 - NUM_Y_BITS);
      int n3 = (int)(l << 64 - NUM_Z_BITS >> 64 - NUM_Z_BITS);
      return new BlockPos(n, n2, n3);
   }

   public BlockPos south(int n) {
      return this.offset(EnumFacing.SOUTH, n);
   }

   public BlockPos east(int n) {
      return this.offset(EnumFacing.EAST, n);
   }

   public BlockPos(Vec3i vec3i) {
      this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
   }

   public BlockPos(Entity entity) {
      this(entity.posX, entity.posY, entity.posZ);
   }

   public BlockPos crossProduct(Vec3i vec3i) {
      return new BlockPos(
         this.getY() * vec3i.getZ() - this.getZ() * vec3i.getY(),
         this.getZ() * vec3i.getX() - this.getX() * vec3i.getZ(),
         this.getX() * vec3i.getY() - this.getY() * vec3i.getX()
      );
   }

   public static Iterable<BlockPos> getAllInBox(BlockPos blockPos, BlockPos blockPos2) {
      BlockPos blockPos3 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
      BlockPos blockPos4 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
      return new BlockPos.Anon1(blockPos3, blockPos4);
   }

   public BlockPos west() {
      return this.west(1);
   }

   public BlockPos north(int n) {
      return this.offset(EnumFacing.NORTH, n);
   }

   public BlockPos(int x2, int y2, int z2) {
      super(x2, y2, z2);
   }

   public BlockPos up() {
      return this.up(1);
   }

   public BlockPos offset(EnumFacing enumFacing, int n) {
      return n == 0
         ? this
         : new BlockPos(this.getX() + enumFacing.getFrontOffsetX() * n, this.getY() + enumFacing.getFrontOffsetY() * n, this.getZ() + enumFacing.getFrontOffsetZ() * n);
   }

   public BlockPos subtract(Vec3i vec3i) {
      return vec3i.getX() == 0 && vec3i.getY() == 0 && vec3i.getZ() == 0
         ? this
         : new BlockPos(this.getX() - vec3i.getX(), this.getY() - vec3i.getY(), this.getZ() - vec3i.getZ());
   }

   public BlockPos south() {
      return this.south(1);
   }

   public long toLong() {
      return (this.getX() & X_MASK) << X_SHIFT | (this.getY() & Y_MASK) << Y_SHIFT | this.getZ() & Z_MASK;
   }

   public BlockPos down(int n) {
      return this.offset(EnumFacing.DOWN, n);
   }

   public BlockPos add(int n, int n2, int n3) {
      return n == 0 && n2 == 0 && n3 == 0 ? this : new BlockPos(this.getX() + n, this.getY() + n2, this.getZ() + n3);
   }

   public BlockPos(Vec3d vec3d) {
      this(vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2);
   }

   public BlockPos(double d, double d2, double d3) {
      super(d, d2, d3);
   }

   public BlockPos offset(EnumFacing enumFacing) {
      return this.offset(enumFacing, 1);
   }

   public static Iterable<BlockPos.MutableBlockPos> getAllInBoxMutable(BlockPos blockPos, BlockPos blockPos2) {
      BlockPos blockPos3 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
      BlockPos blockPos4 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
      return new BlockPos.Anon2(blockPos3, blockPos4);
   }

   public static final class Anon1 implements Iterable<BlockPos> {
      public final BlockPos val$blockPos;
      public final BlockPos this$0;

      public Iterator<BlockPos> iterator() {
         return new AbstractIterator<BlockPos>() {
            private BlockPos lastReturned = null;

            public BlockPos computeNext() {
               if (this.lastReturned == null) {
                  this.lastReturned = Anon1.this.this$0;
                  return this.lastReturned;
               } else if (this.lastReturned.equals(Anon1.this.val$blockPos)) {
                  return this.endOfData();
               } else {
                  int n = this.lastReturned.getX();
                  int n2 = this.lastReturned.getY();
                  int n3 = this.lastReturned.getZ();
                  if (n < Anon1.this.val$blockPos.getX()) {
                     n++;
                  } else if (n2 < Anon1.this.val$blockPos.getY()) {
                     n = Anon1.this.this$0.getX();
                     n2++;
                  } else if (n3 < Anon1.this.val$blockPos.getZ()) {
                     n = Anon1.this.this$0.getX();
                     n2 = Anon1.this.this$0.getY();
                     n3++;
                  }

                  this.lastReturned = new BlockPos(n, n2, n3);
                  return this.lastReturned;
               }
            }
         };
      }

      public Anon1(BlockPos this$0, BlockPos val$blockPos) {
         this.this$0 = this$0;
         this.val$blockPos = val$blockPos;
      }
   }

   public static final class Anon2 implements Iterable<BlockPos.MutableBlockPos> {
      public final BlockPos this$0;
      public final BlockPos val$blockPos;

      public Anon2(BlockPos this$0, BlockPos val$blockPos) {
         this.this$0 = this$0;
         this.val$blockPos = val$blockPos;
      }

      public Iterator<BlockPos.MutableBlockPos> iterator() {
         return new AbstractIterator<BlockPos.MutableBlockPos>() {
            private BlockPos.MutableBlockPos theBlockPos = null;

            public BlockPos.MutableBlockPos computeNext() {
               if (this.theBlockPos == null) {
                  this.theBlockPos = new BlockPos.MutableBlockPos(Anon2.this.this$0.getX(), Anon2.this.this$0.getY(), Anon2.this.this$0.getZ());
                  return this.theBlockPos;
               } else if (this.theBlockPos.equals(Anon2.this.val$blockPos)) {
                  return this.endOfData();
               } else {
                  int n = this.theBlockPos.getX();
                  int n2 = this.theBlockPos.getY();
                  int n3 = this.theBlockPos.getZ();
                  if (n < Anon2.this.val$blockPos.getX()) {
                     n++;
                  } else if (n2 < Anon2.this.val$blockPos.getY()) {
                     n = Anon2.this.this$0.getX();
                     n2++;
                  } else if (n3 < Anon2.this.val$blockPos.getZ()) {
                     n = Anon2.this.this$0.getX();
                     n2 = Anon2.this.this$0.getY();
                     n3++;
                  }

                  this.theBlockPos.x = n;
                  this.theBlockPos.y = n2;
                  this.theBlockPos.z = n3;
                  return this.theBlockPos;
               }
            }
         };
      }
   }

   public static final class MutableBlockPos extends BlockPos {
      private int z;
      private int y;
      private int x;

      public MutableBlockPos(int x, int y, int z) {
         super(0, 0, 0);
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public BlockPos.MutableBlockPos set(int n, int n2, int n3) {
         this.x = n;
         this.y = n2;
         this.z = n3;
         return this;
      }

      @Override
      public int getZ() {
         return this.z;
      }

      @Override
      public int getY() {
         return this.y;
      }

      @Override
      public int getX() {
         return this.x;
      }

      public MutableBlockPos() {
         this(0, 0, 0);
      }
   }
}
