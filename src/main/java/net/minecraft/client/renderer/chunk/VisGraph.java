package net.minecraft.client.renderer.chunk;

import wtf.novoline.module.Modules;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IntegerCache;
import wtf.novoline.module.Module;

public class VisGraph {
   private static final int INDEX_X = (int)Math.pow(16.0, 0.0);
   private static final int INDEX_Z = (int)Math.pow(16.0, 1.0);
   private static final int INDEX_Y = (int)Math.pow(16.0, 2.0);
   private static final int[] EDGE_INDICES = new int[1352];
   private final BitSet opaqueBlocks = new BitSet(4096);
   private int emptyBlockCount = 4096;

   public Set getVisibleFacings(BlockPos blockPos) {
      return this.computeVisibleFacings(getIndex(blockPos));
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private int getNeighborIndexAtFace(int n, EnumFacing enumFacing) {
      switch (enumFacing) {
         case DOWN:
            if ((n >> 8 & 15) == 0) {
               return -1;
            }

            return n - INDEX_Y;
         case UP:
            if ((n >> 8 & 15) == 15) {
               return -1;
            }

            return n + INDEX_Y;
         case NORTH:
            if ((n >> 4 & 15) == 0) {
               return -1;
            }

            return n - INDEX_Z;
         case SOUTH:
            if ((n >> 4 & 15) == 15) {
               return -1;
            }

            return n + INDEX_Z;
         case WEST:
            if ((n >> 0 & 15) == 0) {
               return -1;
            }

            return n - INDEX_X;
         case EAST:
            if ((n >> 0 & 15) == 15) {
               return -1;
            }

            return n + INDEX_X;
         default:
            return -1;
      }
   }

   private static int getIndex(int n, int n2, int n3) {
      return n | n2 << 8 | n3 << 4;
   }

   static {
      int n = 0;

      for (int i = 0; i < 16; i++) {
         for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
               if (i == 0 || i == 15 || j == 0 || j == 15 || k == 0 || k == 15) {
                  EDGE_INDICES[n++] = getIndex(i, j, k);
               }
            }
         }
      }
   }

   public void setOpaqueCube(BlockPos blockPos) {
      this.opaqueBlocks.set(getIndex(blockPos), true);
      this.emptyBlockCount--;
   }

   public SetVisibility computeVisibility() {
      SetVisibility setVisibility = new SetVisibility();
      if (Modules.XRAY.<Module>getModule().isEnabled()) {
         setVisibility.setAllVisible(true);
         return setVisibility;
      } else {
         if (4096 - this.emptyBlockCount < 256) {
            setVisibility.setAllVisible(true);
         } else if (this.emptyBlockCount == 0) {
            setVisibility.setAllVisible(false);
         } else {
            for (int n : EDGE_INDICES) {
               if (!this.opaqueBlocks.get(n)) {
                  setVisibility.setManyVisible(this.computeVisibleFacings(n));
               }
            }
         }

         return setVisibility;
      }
   }

   private Set computeVisibleFacings(int n) {
      EnumSet enumSet = EnumSet.noneOf(EnumFacing.class);
      ArrayDeque arrayDeque = new ArrayDeque(384);
      arrayDeque.add(IntegerCache.getInteger(n));
      this.opaqueBlocks.set(n, true);

      while (!arrayDeque.isEmpty()) {
         int n2 = (Integer)arrayDeque.poll();
         this.addEdges(n2, enumSet);

         for (EnumFacing enumFacing : EnumFacing.VALUES) {
            int n3 = this.getNeighborIndexAtFace(n2, enumFacing);
            if (n3 >= 0 && !this.opaqueBlocks.get(n3)) {
               this.opaqueBlocks.set(n3, true);
               arrayDeque.add(IntegerCache.getInteger(n3));
            }
         }
      }

      return enumSet;
   }

   private void addEdges(int n, Set set) {
      int n2 = n & 15;
      if (n2 == 0) {
         set.add(EnumFacing.WEST);
      } else if (n2 == 15) {
         set.add(EnumFacing.EAST);
      }

      int n3 = n >> 8 & 15;
      if (n3 == 0) {
         set.add(EnumFacing.DOWN);
      } else if (n3 == 15) {
         set.add(EnumFacing.UP);
      }

      int n4 = n >> 4 & 15;
      if (n4 == 0) {
         set.add(EnumFacing.NORTH);
      } else if (n4 == 15) {
         set.add(EnumFacing.SOUTH);
      }
   }

   private static int getIndex(BlockPos blockPos) {
      return getIndex(blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15);
   }
}
