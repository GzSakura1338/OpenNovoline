package net.minecraft.block.state.pattern;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class BlockPattern {
   private final int thumbLength;
   private final int palmLength;
   private final Predicate<BlockWorldState>[][][] blockMatches;
   private final int fingerLength;

   public static BlockPos translateOffset(BlockPos blockPos, EnumFacing enumFacing, EnumFacing enumFacing2, int n, int n2, int n3) {
      if (enumFacing != enumFacing2 && enumFacing != enumFacing2.getOpposite()) {
         Vec3i vec3i = new Vec3i(enumFacing.getFrontOffsetX(), enumFacing.getFrontOffsetY(), enumFacing.getFrontOffsetZ());
         Vec3i vec3i2 = new Vec3i(enumFacing2.getFrontOffsetX(), enumFacing2.getFrontOffsetY(), enumFacing2.getFrontOffsetZ());
         Vec3i vec3i3 = vec3i.crossProduct(vec3i2);
         return blockPos.add(
            vec3i2.getX() * -n2 + vec3i3.getX() * n + vec3i.getX() * n3,
            vec3i2.getY() * -n2 + vec3i3.getY() * n + vec3i.getY() * n3,
            vec3i2.getZ() * -n2 + vec3i3.getZ() * n + vec3i.getZ() * n3
         );
      } else {
         throw new IllegalArgumentException("Invalid forwards & up combination");
      }
   }

   public BlockPattern.PatternHelper match(World world, BlockPos blockPos) {
      LoadingCache loadingCache = createLoadingCache(world, false);
      int n = Math.max(Math.max(this.palmLength, this.thumbLength), this.fingerLength);

      for (BlockPos blockPos2 : BlockPos.getAllInBox(blockPos, blockPos.add(n - 1, n - 1, n - 1))) {
         for (EnumFacing enumFacing : EnumFacing.values()) {
            for (EnumFacing enumFacing2 : EnumFacing.values()) {
               if (enumFacing2 != enumFacing && enumFacing2 != enumFacing.getOpposite()) {
                  BlockPattern.PatternHelper patternHelper = this.checkPatternAt(blockPos2, enumFacing, enumFacing2, loadingCache);
                  if (patternHelper != null) {
                     return patternHelper;
                  }
               }
            }
         }
      }

      return null;
   }

   public int getThumbLength() {
      return this.thumbLength;
   }

   public int getPalmLength() {
      return this.palmLength;
   }

   private BlockPattern.PatternHelper checkPatternAt(BlockPos blockPos, EnumFacing enumFacing, EnumFacing enumFacing2, LoadingCache<BlockPos, BlockWorldState> loadingCache) {
      for (int i = 0; i < this.palmLength; i++) {
         for (int j = 0; j < this.thumbLength; j++) {
            for (int k = 0; k < this.fingerLength; k++) {
               if (!this.blockMatches[k][j][i].apply((BlockWorldState)loadingCache.getUnchecked(translateOffset(blockPos, enumFacing, enumFacing2, i, j, k)))) {
                  return null;
               }
            }
         }
      }

      return new BlockPattern.PatternHelper(blockPos, enumFacing, enumFacing2, loadingCache, this.palmLength, this.thumbLength, this.fingerLength);
   }

   public static LoadingCache<BlockPos, BlockWorldState> createLoadingCache(World world, boolean flag) {
      return CacheBuilder.newBuilder().build(new BlockPattern.CacheLoader(world, flag));
   }

   public BlockPattern(Predicate<BlockWorldState>[][][] predicateArrayArrayArray) {
      this.blockMatches = predicateArrayArrayArray;
      this.fingerLength = predicateArrayArrayArray.length;
      if (this.fingerLength > 0) {
         this.thumbLength = predicateArrayArrayArray[0].length;
         if (this.thumbLength > 0) {
            this.palmLength = predicateArrayArrayArray[0][0].length;
         } else {
            this.palmLength = 0;
         }
      } else {
         this.thumbLength = 0;
         this.palmLength = 0;
      }
   }

   public static class CacheLoader extends com.google.common.cache.CacheLoader<BlockPos, BlockWorldState> {
      private final World world;
      private final boolean forceState;

      public BlockWorldState load(BlockPos blockPos) throws Exception {
         return new BlockWorldState(this.world, blockPos, this.forceState);
      }

      public CacheLoader(World world, boolean forceState) {
         this.world = world;
         this.forceState = forceState;
      }
   }

   public static class PatternHelper {
      private final BlockPos pos;
      private final int thumbLength;
      private final LoadingCache<BlockPos, BlockWorldState> lcache;
      private final int palmLength;
      private final EnumFacing thumb;
      private final EnumFacing finger;
      private final int fingerLength;

      public int getPalmLength() {
         return this.palmLength;
      }

      public EnumFacing getFinger() {
         return this.finger;
      }

      public BlockWorldState translateOffset(int n, int n2, int n3) {
         return this.lcache.getUnchecked(BlockPattern.translateOffset(this.pos, this.getFinger(), this.getThumb(), n, n2, n3));
      }

      public BlockPos getPos() {
         return this.pos;
      }

      public PatternHelper(BlockPos pos, EnumFacing finger, EnumFacing thumb, LoadingCache<BlockPos, BlockWorldState> lcache, int palmLength, int thumbLength, int fingerLength) {
         this.pos = pos;
         this.finger = finger;
         this.thumb = thumb;
         this.lcache = lcache;
         this.palmLength = palmLength;
         this.thumbLength = thumbLength;
         this.fingerLength = fingerLength;
      }

      public EnumFacing getThumb() {
         return this.thumb;
      }

      public String toString() {
         return Objects.toStringHelper(this).add("up", this.thumb).add("forwards", this.finger).add("frontTopLeft", this.pos).toString();
      }

      public int getThumbLength() {
         return this.thumbLength;
      }
   }
}
