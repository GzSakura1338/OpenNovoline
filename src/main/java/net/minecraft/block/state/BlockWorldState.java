package net.minecraft.block.state;

import com.google.common.base.Predicate;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockWorldState {
   private TileEntity tileEntity;
   private final boolean forceLoad;
   private boolean tileEntityInitialized;
   private final BlockPos pos;
   private final World world;
   private IBlockState state;

   public IBlockState getBlockState() {
      if (this.state == null && (this.forceLoad || this.world.isBlockLoaded(this.pos))) {
         this.state = this.world.getBlockState(this.pos);
      }

      return this.state;
   }

   public static Predicate<BlockWorldState> hasState(final Predicate<IBlockState> predicate) {
      return new Predicate<BlockWorldState>() {
         public boolean apply(BlockWorldState blockWorldState) {
            return blockWorldState != null && predicate.apply(blockWorldState.getBlockState());
         }
      };
   }

   public TileEntity getTileEntity() {
      if (this.tileEntity == null && !this.tileEntityInitialized) {
         this.tileEntity = this.world.getTileEntity(this.pos);
         this.tileEntityInitialized = true;
      }

      return this.tileEntity;
   }

   public BlockWorldState(World world, BlockPos pos, boolean forceLoad) {
      this.world = world;
      this.pos = pos;
      this.forceLoad = forceLoad;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
